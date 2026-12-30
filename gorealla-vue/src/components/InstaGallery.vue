<template>
  <div class="insta-gallery-wrapper">
    <!-- Gallery Grid -->
    <div ref="galleryContainer" class="insta-gallery" @scroll="handleScroll">
      <!-- Search Bar -->
      <div class="search-container">
        <q-input
          v-model="searchQuery"
          placeholder="Search files..."
          dense
          outlined
          class="search-input"
          @update:model-value="handleSearchDebounced"
        >
          <template v-slot:prepend>
            <q-icon name="search" />
          </template>
          <template v-slot:append>
            <q-icon
              v-if="searchQuery"
              name="clear"
              class="cursor-pointer"
              @click="clearSearch"
            />
          </template>
        </q-input>
      </div>

      <!-- Media Type Filter Chips -->
      <div class="filter-chips-container">
        <q-chip
          v-for="filter in mediaFilters"
          :key="filter.value"
          :selected="selectedFilter === filter.value"
          clickable
          :color="selectedFilter === filter.value ? 'primary' : 'grey-3'"
          :text-color="selectedFilter === filter.value ? 'white' : 'grey-8'"
          @click="selectFilter(filter.value)"
          class="filter-chip"
        >
          <q-icon :name="filter.icon" size="18px" class="q-mr-xs" />
          {{ filter.label }}
        </q-chip>
      </div>

      <!-- Content Area -->
      <div class="gallery-content">
        <!-- Loading State (Initial) -->
        <div v-if="galleryStore.loading && !isLoadingMore" class="loading-container">
          <q-spinner-dots size="48px" color="primary" />
          <p class="text-grey-6 q-mt-md">Loading gallery...</p>
        </div>

        <!-- Empty State -->
        <div v-else-if="filteredItems.length === 0" class="empty-container">
          <q-icon name="photo_library" size="64px" color="grey-5" />
          <p class="text-grey-6 q-mt-md">No media found</p>
          <p class="text-grey-5 text-caption">
            {{ searchQuery || selectedFilter ? 'Try adjusting your search or filters' : 'Upload some files to get started' }}
          </p>
        </div>

        <!-- Grid + Load More Section -->
        <div v-else>
          <!-- Media Grid -->
          <div class="media-grid" :style="gridStyle">
            <div
              v-for="item in filteredItems"
              :key="item.recCode"
              class="grid-item"
              @click="handleItemClick(item)"
            >
              <!-- Image Thumbnail -->
              <q-img
                v-if="item.mediaType === 'Image'"
                :src="item.thumbnailUrl || item.fileUrl"
                :ratio="1"
                class="grid-thumbnail"
                loading="lazy"
              >
                <template v-slot:loading>
                  <div class="absolute-full flex flex-center bg-grey-3">
                    <q-spinner-dots color="primary" size="32px" />
                  </div>
                </template>
                <template v-slot:error>
                  <div class="absolute-full flex flex-center bg-grey-3">
                    <q-icon name="broken_image" size="32px" color="grey-6" />
                  </div>
                </template>
              </q-img>

              <!-- Video Thumbnail -->
              <div
                v-else-if="item.mediaType === 'Video'"
                class="grid-thumbnail video-thumbnail"
              >
                <q-img
                  v-if="item.thumbnailUrl"
                  :src="item.thumbnailUrl"
                  :ratio="1"
                  class="grid-thumbnail"
                  loading="lazy"
                >
                  <div class="video-overlay">
                    <q-icon name="play_circle_filled" size="48px" color="white" />
                  </div>
                </q-img>
                <div v-else class="icon-placeholder" :style="{ backgroundColor: '#f44336' }">
                  <q-icon name="videocam" size="48px" color="white" />
                  <div class="video-overlay">
                    <q-icon name="play_circle_filled" size="48px" color="white" />
                  </div>
                </div>
              </div>

              <!-- PDF Thumbnail -->
              <div
                v-else-if="item.mediaType === 'PDF'"
                class="grid-thumbnail icon-placeholder"
                :style="{ backgroundColor: '#ff572220' }"
              >
                <q-icon name="picture_as_pdf" size="48px" color="red-8" />
              </div>

              <!-- Audio Thumbnail -->
              <div
                v-else-if="item.mediaType === 'Audio'"
                class="grid-thumbnail icon-placeholder"
                :style="{ backgroundColor: '#4caf5020' }"
              >
                <q-icon name="audiotrack" size="48px" color="green-8" />
              </div>

              <!-- Document Thumbnail -->
              <div
                v-else
                class="grid-thumbnail icon-placeholder"
                :style="{ backgroundColor: '#2196f320' }"
              >
                <q-icon name="description" size="48px" color="blue-8" />
              </div>

              <!-- Item Overlay Info (shows on hover on desktop) -->
              <div class="grid-item-overlay">
                <div class="overlay-content">
                  <div class="overlay-info">
                    <q-icon name="visibility" size="16px" class="q-mr-xs" />
                    <span class="text-caption">View</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Item Count Info -->
          <div v-if="totalItemCount > 0" class="item-count-info">
            <span class="text-caption text-grey-6">
              Showing {{ currentItemCount }} of {{ totalItemCount }} items
            </span>
          </div>

          <!-- Loading More Indicator (Infinite Scroll) -->
          <div v-if="isLoadingMore" class="loading-more">
            <q-linear-progress indeterminate color="primary" class="q-mb-sm" />
            <span class="text-caption text-grey-6">Loading more items...</span>
          </div>

          <!-- Manual Load More Button (Fallback) -->
          <div v-else-if="hasMoreItems && !autoLoadFailed" class="load-more-container">
            <q-btn
              color="primary"
              flat
              :label="`Load More (${remainingItemCount} remaining)`"
              icon="keyboard_arrow_down"
              @click="loadMore"
              class="full-width"
            />
          </div>

          <!-- End of Results Message -->
          <div v-else-if="!hasMoreItems && currentItemCount > 0" class="end-message">
            <q-icon name="check_circle" color="positive" size="20px" />
            <span class="text-caption text-grey-6 q-ml-sm">
              All items loaded
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- Gallery Item Viewer - Slides up -->
    <transition name="slide-up">
      <div v-if="selectedItem" class="viewer-overlay">
        <GalleryItemViewer
          :item="selectedItem"
          @back="closeViewer"
          @deleted="handleItemDeleted"
        />
      </div>
    </transition>
    <div style="height: 2000px;"></div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { useGalleryStore } from 'stores/gallery'
import { GALLERY_MEDIA_TYPES } from 'src/utils/file'
import { showError } from 'src/utils/notification'
import GalleryItemViewer from 'components/GalleryItemViewer.vue'

// Props
const props = defineProps({
  nodeId: {
    type: String,
    required: true
  },
  columns: {
    type: Number,
    default: 3,
    validator: (value) => value >= 1 && value <= 10
  },
  gap: {
    type: Number,
    default: 2,
    validator: (value) => value >= 0 && value <= 20
  }
})

// Store
const galleryStore = useGalleryStore()

// Refs
const galleryContainer = ref(null)
const searchQuery = ref('')
const selectedFilter = ref(null)
const searchTimeout = ref(null)
const isLoadingMore = ref(false)
const autoLoadFailed = ref(false)
const scrollThreshold = 300
const selectedItem = ref(null)

// Media Filter Options
const mediaFilters = [
  { label: 'All', value: null, icon: 'grid_view' },
  { label: 'Images', value: GALLERY_MEDIA_TYPES.IMAGE, icon: 'image' },
  { label: 'Videos', value: GALLERY_MEDIA_TYPES.VIDEO, icon: 'videocam' },
  { label: 'PDFs', value: GALLERY_MEDIA_TYPES.PDF, icon: 'picture_as_pdf' },
  { label: 'Audio', value: GALLERY_MEDIA_TYPES.AUDIO, icon: 'audiotrack' },
  { label: 'Docs', value: GALLERY_MEDIA_TYPES.DOCUMENT, icon: 'description' }
]

// Computed
const gridStyle = computed(() => ({
  gridTemplateColumns: `repeat(${props.columns}, 1fr)`,
  gap: `${props.gap}px`
}))

const filteredItems = computed(() => {
  let items = galleryStore.filteredItems

  if (selectedFilter.value) {
    items = items.filter(item => item.mediaType === selectedFilter.value)
  }

  return items
})

const hasMoreItems = computed(() => galleryStore.pagination.hasNext)
const currentItemCount = computed(() => filteredItems.value.length)
const totalItemCount = computed(() => galleryStore.pagination.totalElements || 0)
const remainingItemCount = computed(() => {
  return Math.max(0, totalItemCount.value - currentItemCount.value)
})

// Methods
const handleSearchDebounced = (value) => {
  if (searchTimeout.value) {
    clearTimeout(searchTimeout.value)
  }

  searchTimeout.value = setTimeout(async () => {
    autoLoadFailed.value = false

    if (value && value.trim()) {
      await galleryStore.searchGallery(value.trim())
    } else {
      await galleryStore.loadGallery(props.nodeId, { page: 0 })
    }

    scrollToTop()
  }, 500)
}

const clearSearch = async () => {
  searchQuery.value = ''
  autoLoadFailed.value = false
  await galleryStore.loadGallery(props.nodeId, { page: 0 })
  scrollToTop()
}

const selectFilter = async (filterValue) => {
  selectedFilter.value = filterValue
  autoLoadFailed.value = false

  if (filterValue) {
    galleryStore.setFilter('mediaType', filterValue)
  } else {
    galleryStore.setFilter('mediaType', null)
  }

  await galleryStore.loadGallery(props.nodeId, { page: 0 })
  scrollToTop()
}

const handleItemClick = (item) => {
  selectedItem.value = item
}

const closeViewer = () => {
  selectedItem.value = null
}

const handleItemDeleted = (itemId) => {
  console.log('Item deleted:', itemId)
  selectedItem.value = null
  // Refresh gallery
  galleryStore.loadGallery(props.nodeId, { page: 0 })
}

const loadMore = async () => {
  if (isLoadingMore.value || !hasMoreItems.value) return

  isLoadingMore.value = true

  try {
    await galleryStore.loadNextPage()
    autoLoadFailed.value = false
  } catch (error) {
    console.error('Error loading more items:', error)
    showError('Failed to load more items')
    autoLoadFailed.value = true
  } finally {
    isLoadingMore.value = false
  }
}

const handleScroll = () => {
  if (!galleryContainer.value || isLoadingMore.value || !hasMoreItems.value || autoLoadFailed.value) {
    return
  }

  const container = galleryContainer.value
  const scrollPosition = container.scrollTop + container.clientHeight
  const scrollHeight = container.scrollHeight

  if (scrollHeight - scrollPosition < scrollThreshold) {
    loadMore()
  }
}

const scrollToTop = () => {
  nextTick(() => {
    if (galleryContainer.value) {
      galleryContainer.value.scrollTo({
        top: 0,
        behavior: 'smooth'
      })
    }
  })
}

// Lifecycle
onMounted(async () => {
  galleryStore.setCurrentNode(props.nodeId)
  await galleryStore.loadGallery(props.nodeId, { page: 0 })

  if (galleryContainer.value) {
    galleryContainer.value.addEventListener('scroll', handleScroll, { passive: true })
  }
})

onUnmounted(() => {
  if (galleryContainer.value) {
    galleryContainer.value.removeEventListener('scroll', handleScroll)
  }

  if (searchTimeout.value) {
    clearTimeout(searchTimeout.value)
  }
})

// Watch for node changes
watch(() => props.nodeId, async (newNodeId) => {
  if (newNodeId) {
    searchQuery.value = ''
    selectedFilter.value = null
    autoLoadFailed.value = false
    selectedItem.value = null

    galleryStore.setCurrentNode(newNodeId)
    await galleryStore.loadGallery(newNodeId, { page: 0 })
    scrollToTop()
  }
})
</script>

<style lang="scss" scoped>
.insta-gallery-wrapper {
  position: relative;
  height: 100%;
  width: 100%;
  overflow: hidden;
}

.insta-gallery {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #fafafa;
  overflow-y: auto;
  overflow-x: hidden;
}

// Search Container
.search-container {
  padding: 12px 16px;
  background: white;
  border-bottom: 1px solid #e0e0e0;
  position: sticky;
  top: 0;
  z-index: 10;

  .search-input {
    border-radius: 8px;

    :deep(.q-field__control) {
      border-radius: 8px;
      background: #f5f5f5;
    }
  }
}

// Filter Chips
.filter-chips-container {
  display: flex;
  gap: 8px;
  padding: 12px 16px;
  overflow-x: auto;
  background: white;
  border-bottom: 1px solid #e0e0e0;
  position: sticky;
  top: 60px;
  z-index: 9;

  scrollbar-width: none;
  -ms-overflow-style: none;

  &::-webkit-scrollbar {
    display: none;
  }

  .filter-chip {
    flex-shrink: 0;
    font-size: 13px;
    font-weight: 500;
  }
}

// Content Area
.gallery-content {
  flex: 1;
  background: white;
}

// Loading & Empty States
.loading-container,
.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  padding: 32px 16px;
  text-align: center;
}

// Media Grid
.media-grid {
  display: grid;
  background: white;
}

.grid-item {
  position: relative;
  aspect-ratio: 1;
  overflow: hidden;
  cursor: pointer;
  background: #f5f5f5;
  transition: opacity 0.2s ease;

  &:hover .grid-item-overlay {
    opacity: 1;
  }
}

.grid-thumbnail {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.icon-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.video-thumbnail {
  position: relative;

  .video-overlay {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    z-index: 2;
    opacity: 0.9;
    pointer-events: none;
  }
}

.grid-item-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s ease;

  .overlay-content {
    color: white;
    text-align: center;
  }

  .overlay-info {
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 500;
  }
}

// Item Count Info
.item-count-info {
  text-align: center;
  padding: 16px;
  background: white;
  border-top: 1px solid #e0e0e0;
}

// Loading More Indicator
.loading-more {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 16px;
  background: white;
  border-top: 1px solid #e0e0e0;
}

// Load More Button
.load-more-container {
  padding: 16px;
  background: white;
  border-top: 1px solid #e0e0e0;
}

// End Message
.end-message {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px 16px;
  background: white;
  border-top: 1px solid #e0e0e0;
}

// Viewer Overlay
.viewer-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: white;
  z-index: 1000;
  padding: 2px;
  overflow: hidden; // Prevent double scrolling
}

// Slide Up Transition
.slide-up-enter-active,
.slide-up-leave-active {
  transition: transform 0.3s ease-out;
}

.slide-up-enter-from {
  transform: translateY(100%);
}

.slide-up-leave-to {
  transform: translateY(100%);
}

.slide-up-enter-to,
.slide-up-leave-from {
  transform: translateY(0);
}

// Mobile specific adjustments
@media (max-width: 767px) {
  .grid-item-overlay {
    display: none;
  }

  .search-container {
    top: 0;
  }

  .filter-chips-container {
    top: 56px;
  }
}

// Touch feedback for mobile
@media (hover: none) {
  .grid-item:active {
    opacity: 0.7;
  }
}

// Smooth scrolling
.insta-gallery {
  scroll-behavior: smooth;
}

// Animation for new items
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.grid-item {
  animation: fadeInUp 0.3s ease-out;
}
</style>
