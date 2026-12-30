<template>
  <q-page class="google-photos-page">
    <!-- Top Header Bar -->
    <div class="top-header" :class="{ 'header-elevated': isScrolled }">
      <div class="header-content">
        <!-- Project Selector -->
        <div class="header-left">
          <q-select
            v-model="selectedProject"
            :options="projectOptions"
            option-label="nodeName"
            option-value="recCode"
            label="Project"
            dense
            outlined
            emit-value
            map-options
            class="project-selector"
            @update:model-value="onProjectChange"
          >
            <template v-slot:prepend>
              <q-icon name="business" />
            </template>
          </q-select>
        </div>

        <!-- Search -->
        <div class="header-center">
          <q-input
            v-model="searchQuery"
            placeholder="Search media files..."
            dense
            outlined
            debounce="500"
            class="search-input"
            @update:model-value="onSearchChange"
          >
            <template v-slot:prepend>
              <q-icon name="search" />
            </template>
            <template v-slot:append>
              <q-icon
                v-if="searchQuery"
                name="close"
                class="cursor-pointer"
                @click="clearSearch"
              />
            </template>
          </q-input>
        </div>

        <!-- Actions -->
        <div class="header-right">
          <!-- Selection Mode Toggle -->
          <q-btn
            v-if="!isSelectionMode"
            flat
            round
            dense
            icon="check_circle"
            @click="enterSelectionMode"
          >
            <q-tooltip>Select items</q-tooltip>
          </q-btn>

          <!-- More Options -->
          <q-btn
            flat
            round
            dense
            icon="more_vert"
            @click="showOptionsMenu = true"
          >
            <q-tooltip>More options</q-tooltip>
          </q-btn>

          <q-menu v-model="showOptionsMenu">
            <q-list style="min-width: 200px">
              <q-item clickable v-close-popup @click="refreshData">
                <q-item-section avatar>
                  <q-icon name="refresh" />
                </q-item-section>
                <q-item-section>Refresh</q-item-section>
              </q-item>
              <q-item clickable v-close-popup @click="showSortDialog = true">
                <q-item-section avatar>
                  <q-icon name="sort" />
                </q-item-section>
                <q-item-section>Sort & Filter</q-item-section>
              </q-item>
            </q-list>
          </q-menu>
        </div>
      </div>

      <!-- Media Type Filter Bar -->
      <div class="filter-bar">
        <q-chip
          v-for="type in mediaTypes"
          :key="type.value"
          :selected="selectedMediaType === type.value"
          clickable
          :icon="type.icon"
          :label="type.label"
          :color="selectedMediaType === type.value ? 'primary' : 'grey-3'"
          :text-color="selectedMediaType === type.value ? 'white' : 'grey-8'"
          class="filter-chip"
          @click="onMediaTypeChange(type.value)"
        >
          <q-badge
            v-if="type.count > 0"
            :color="selectedMediaType === type.value ? 'white' : 'primary'"
            :text-color="selectedMediaType === type.value ? 'primary' : 'white'"
            floating
          >
            {{ type.count }}
          </q-badge>
        </q-chip>
      </div>

      <!-- Selection Mode Toolbar -->
      <div v-if="isSelectionMode" class="selection-toolbar">
        <div class="selection-info">
          <q-checkbox
            :model-value="isAllSelected"
            :indeterminate="selectedItems.size > 0 && !isAllSelected"
            @update:model-value="toggleSelectAll"
          />
          <span class="selection-count">
            {{ selectedItems.size }} selected
          </span>
        </div>

        <div class="selection-actions">
          <q-btn
            flat
            dense
            icon="download"
            label="Download"
            :disable="selectedItems.size === 0"
            @click="downloadSelected"
          />
          <q-btn
            flat
            dense
            icon="share"
            label="Share"
            :disable="selectedItems.size === 0"
            @click="shareSelected"
          />
          <q-btn
            flat
            dense
            icon="label"
            label="Tag"
            :disable="selectedItems.size === 0"
            @click="tagSelected"
          />
          <q-btn
            flat
            dense
            icon="delete"
            label="Delete"
            color="negative"
            :disable="selectedItems.size === 0"
            @click="deleteSelected"
          />
          <q-separator vertical class="q-mx-sm" />
          <q-btn
            flat
            dense
            label="Cancel"
            @click="exitSelectionMode"
          />
        </div>
      </div>
    </div>

    <!-- Main Content Area -->
    <div class="main-content" @scroll="handleScroll">
      <!-- Loading State -->
      <div v-if="isInitialLoading" class="loading-state">
        <q-spinner-ios color="primary" size="60px" />
        <div class="loading-text">Loading media...</div>
      </div>

      <!-- No Project Selected -->
      <div v-else-if="!selectedProject" class="empty-state">
        <q-icon name="business" size="120px" color="grey-4" />
        <div class="empty-title">Select a project</div>
        <div class="empty-subtitle">Choose a project to view its media files</div>
      </div>

      <!-- No Media Found -->
      <div v-else-if="groupedMedia.length === 0 && !isInitialLoading" class="empty-state">
        <q-icon :name="getCurrentMediaTypeIcon()" size="120px" color="grey-4" />
        <div class="empty-title">No {{ selectedMediaType.toLowerCase() }} found</div>
        <div class="empty-subtitle">
          {{ searchQuery ? 'Try adjusting your search query' : 'Upload some files to get started' }}
        </div>
      </div>

      <!-- Media Gallery -->
      <div v-else class="media-gallery-container">
        <div class="media-gallery">
          <!-- Date Groups -->
          <div
            v-for="group in groupedMedia"
            :key="group.dateKey"
            :data-date-key="group.dateKey"
            class="date-group"
            :ref="el => setDateGroupRef(el, group.dateKey)"
          >
            <!-- Date Header -->
            <div class="date-header">
              <h2 class="date-title">{{ group.dateLabel }}</h2>
              <div class="date-meta">
                {{ group.items.length }} {{ pluralize('item', group.items.length) }}
              </div>
            </div>

            <!-- Media Grid -->
            <div class="media-grid" :style="gridStyle">
              <div
                v-for="media in group.items"
                :key="media.recCode"
                class="media-item"
                :class="{ 'selected': selectedItems.has(media.recCode) }"
                @click="handleMediaClick(media)"
                @contextmenu.prevent="handleContextMenu($event, media)"
              >
                <!-- Selection Checkbox -->
                <div
                  v-if="isSelectionMode"
                  class="selection-checkbox"
                  @click.stop="toggleSelection(media.recCode)"
                >
                  <q-checkbox
                    :model-value="selectedItems.has(media.recCode)"
                    dense
                  />
                </div>

                <!-- Hover Checkbox (Non-selection mode) -->
                <div
                  v-else
                  class="hover-checkbox"
                  @click.stop="toggleSelection(media.recCode)"
                >
                  <q-checkbox
                    :model-value="selectedItems.has(media.recCode)"
                    dense
                  />
                </div>

                <!-- Media Preview -->
                <div class="media-preview">
                  <!-- Image -->
                  <q-img
                    v-if="media.mediaType === 'Image'"
                    :src="media.thumbnailUrl || media.fileUrl"
                    :alt="media.originalFileName"
                    fit="cover"
                    loading="lazy"
                    class="media-image"
                  >
                    <template v-slot:loading>
                      <div class="loading-placeholder">
                        <q-spinner-ios size="24px" />
                      </div>
                    </template>
                    <template v-slot:error>
                      <div class="error-placeholder">
                        <q-icon name="broken_image" size="32px" />
                      </div>
                    </template>
                  </q-img>

                  <!-- Video -->
                  <div v-else-if="media.mediaType === 'Video'" class="video-preview">
                    <q-img
                      v-if="media.thumbnailUrl"
                      :src="media.thumbnailUrl"
                      fit="cover"
                      class="video-thumbnail"
                    />
                    <div v-else class="video-placeholder">
                      <q-icon name="videocam" size="48px" color="white" />
                    </div>
                    <div class="video-overlay">
                      <div class="play-button">
                        <q-icon name="play_arrow" size="32px" color="white" />
                      </div>
                      <div v-if="media.duration" class="video-duration">
                        {{ formatDuration(media.duration) }}
                      </div>
                    </div>
                  </div>

                  <!-- Audio -->
                  <div v-else-if="media.mediaType === 'Audio'" class="audio-preview">
                    <div class="audio-icon">
                      <q-icon name="audiotrack" size="48px" color="primary" />
                    </div>
                    <div class="audio-info">
                      <div class="audio-filename">{{ media.originalFileName }}</div>
                      <div v-if="media.duration" class="audio-duration">
                        {{ formatDuration(media.duration) }}
                      </div>
                    </div>
                    <!-- Mini Audio Player -->
                    <div class="audio-player" @click.stop>
                      <audio
                        :ref="el => setAudioRef(el, media.recCode)"
                        :src="media.fileUrl"
                        @loadedmetadata="handleAudioLoaded(media.recCode)"
                        @timeupdate="handleAudioTimeUpdate(media.recCode)"
                        @ended="handleAudioEnded(media.recCode)"
                      ></audio>
                      <q-btn
                        flat
                        round
                        dense
                        :icon="isAudioPlaying(media.recCode) ? 'pause' : 'play_arrow'"
                        color="primary"
                        size="sm"
                        @click.stop="toggleAudioPlay(media.recCode)"
                      />
                    </div>
                  </div>

                  <!-- Document/PDF -->
                  <div v-else class="document-preview">
                    <div class="document-icon">
                      <q-icon :name="getDocumentIcon(media)" size="48px" color="primary" />
                    </div>
                    <div class="document-info">
                      <div class="document-filename">{{ media.originalFileName }}</div>
                      <div class="document-size">{{ formatFileSize(media.fileSize) }}</div>
                    </div>
                  </div>
                </div>

                <!-- Media Info Overlay -->
                <div class="media-overlay">
                  <div class="overlay-top">
                    <q-chip
                      dense
                      size="sm"
                      color="rgba(0,0,0,0.7)"
                      text-color="white"
                      class="node-chip"
                    >
                      {{ media.nodeName }}
                    </q-chip>
                  </div>
                  <div class="overlay-bottom">
                    <div class="media-filename">{{ media.originalFileName }}</div>
                    <div class="media-meta">
                      {{ formatRelativeDate(media.uploadedDate) }}
                    </div>
                  </div>
                </div>

                <!-- Quick Actions (Hover) -->
                <div class="quick-actions">
                  <q-btn
                    flat
                    round
                    dense
                    icon="share"
                    size="sm"
                    color="white"
                    @click.stop="shareMedia(media)"
                  >
                    <q-tooltip>Share</q-tooltip>
                  </q-btn>
                  <q-btn
                    flat
                    round
                    dense
                    icon="more_vert"
                    size="sm"
                    color="white"
                    @click.stop="showMediaOptions($event, media)"
                  >
                    <q-tooltip>More</q-tooltip>
                  </q-btn>
                </div>
              </div>
            </div>
          </div>

          <!-- Infinite Scroll Loader -->
          <div v-if="hasMoreItems && !isLoadingMore" class="scroll-loader">
            <q-intersection
              @visibility-change="onIntersection"
              :threshold="0.5"
            >
              <div class="loader-trigger"></div>
            </q-intersection>
          </div>

          <!-- Loading More Indicator -->
          <div v-if="isLoadingMore" class="loading-more">
            <q-spinner-dots color="primary" size="32px" />
            <div class="loading-more-text">Loading more...</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Timeline Sidebar (Right) -->
    <div v-if="groupedMedia.length > 0" class="timeline-sidebar" :class="{ 'timeline-visible': showTimeline }">
      <div class="timeline-content">
        <div
          v-for="yearGroup in timelineData"
          :key="yearGroup.year"
          class="timeline-year-group"
        >
          <div class="timeline-year">{{ yearGroup.year }}</div>
          <div
            v-for="month in yearGroup.months"
            :key="month.key"
            class="timeline-month"
            :class="{ 'active': month.key === activeTimelineKey }"
            @click="scrollToDate(month.key)"
          >
            <div class="timeline-month-name">{{ month.name }}</div>
            <div class="timeline-month-count">{{ month.count }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Floating Date Indicator -->
    <transition name="fade">
      <div v-if="showFloatingDate" class="floating-date-indicator">
        {{ currentFloatingDate }}
      </div>
    </transition>

    <!-- Context Menu -->
    <q-menu
      v-model="showContextMenu"
      :target="contextMenuTarget"
      anchor="top left"
      self="top left"
      auto-close
    >
      <q-list style="min-width: 200px">
        <q-item clickable v-close-popup @click="openMediaViewer(contextMenuItem)">
          <q-item-section avatar>
            <q-icon name="visibility" />
          </q-item-section>
          <q-item-section>View</q-item-section>
        </q-item>
        <q-item clickable v-close-popup @click="shareMedia(contextMenuItem)">
          <q-item-section avatar>
            <q-icon name="share" />
          </q-item-section>
          <q-item-section>Share</q-item-section>
        </q-item>
        <q-item clickable v-close-popup @click="downloadMedia(contextMenuItem)">
          <q-item-section avatar>
            <q-icon name="download" />
          </q-item-section>
          <q-item-section>Download</q-item-section>
        </q-item>
        <q-item clickable v-close-popup @click="tagMedia(contextMenuItem)">
          <q-item-section avatar>
            <q-icon name="label" />
          </q-item-section>
          <q-item-section>Add Tags</q-item-section>
        </q-item>
        <q-separator />
        <q-item clickable v-close-popup @click="openNodeProperties(contextMenuItem)">
          <q-item-section avatar>
            <q-icon name="settings" />
          </q-item-section>
          <q-item-section>
            <q-item-label>Node Properties</q-item-label>
            <q-item-label caption>{{ contextMenuItem?.nodeName }}</q-item-label>
          </q-item-section>
        </q-item>
        <q-separator />
        <q-item clickable v-close-popup @click="deleteMedia(contextMenuItem)">
          <q-item-section avatar>
            <q-icon name="delete" color="negative" />
          </q-item-section>
          <q-item-section>
            <q-item-label class="text-negative">Delete</q-item-label>
          </q-item-section>
        </q-item>
      </q-list>
    </q-menu>

    <!-- Sort & Filter Dialog -->
    <q-dialog v-model="showSortDialog">
      <q-card style="min-width: 400px">
        <q-card-section>
          <div class="text-h6">Sort & Filter Options</div>
        </q-card-section>

        <q-separator />

        <q-card-section>
          <!-- Sort Options -->
          <div class="q-mb-md">
            <div class="text-subtitle2 q-mb-sm">Sort By</div>
            <q-option-group
              v-model="sortBy"
              :options="sortOptions"
              type="radio"
              @update:model-value="applySortFilter"
            />
          </div>

          <!-- Sort Direction -->
          <div class="q-mb-md">
            <div class="text-subtitle2 q-mb-sm">Direction</div>
            <q-option-group
              v-model="sortDirection"
              :options="directionOptions"
              type="radio"
              @update:model-value="applySortFilter"
            />
          </div>

          <!-- File Size Filter -->
          <div class="q-mb-md">
            <div class="text-subtitle2 q-mb-sm">File Size</div>
            <q-select
              v-model="fileSizeFilter"
              :options="fileSizeOptions"
              emit-value
              map-options
              outlined
              dense
              @update:model-value="applySortFilter"
            />
          </div>

          <!-- Node Filter -->
          <div v-if="nodeFilterOptions.length > 0">
            <div class="text-subtitle2 q-mb-sm">Filter by Node</div>
            <q-select
              v-model="selectedNodeFilter"
              :options="nodeFilterOptions"
              option-label="nodeName"
              option-value="recCode"
              emit-value
              map-options
              outlined
              dense
              clearable
              @update:model-value="applySortFilter"
            />
          </div>
        </q-card-section>

        <q-separator />

        <q-card-actions align="right">
          <q-btn flat label="Reset" @click="resetFilters" />
          <q-btn flat label="Close" color="primary" v-close-popup />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- Share Dialog -->
    <q-dialog v-model="showShareDialog">
      <q-card style="min-width: 400px">
        <q-card-section>
          <div class="text-h6">Share Media</div>
        </q-card-section>

        <q-separator />

        <q-card-section>
          <div class="text-body2 q-mb-md">
            {{ shareItems.length === 1 ? 'Share 1 item' : `Share ${shareItems.length} items` }}
          </div>

          <q-input
            :model-value="shareLink"
            label="Share Link"
            outlined
            readonly
            dense
          >
            <template v-slot:append>
              <q-btn
                flat
                dense
                icon="content_copy"
                @click="copyShareLink"
              >
                <q-tooltip>Copy link</q-tooltip>
              </q-btn>
            </template>
          </q-input>

          <div class="q-mt-md text-caption text-grey-6">
            Anyone with this link can view the selected media files.
          </div>
        </q-card-section>

        <q-separator />

        <q-card-actions align="right">
          <q-btn flat label="Close" color="primary" v-close-popup />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- Tag Dialog (UI Prepared for future implementation) -->
    <q-dialog v-model="showTagDialog">
      <q-card style="min-width: 400px">
        <q-card-section>
          <div class="text-h6">Add Tags</div>
        </q-card-section>

        <q-separator />

        <q-card-section>
          <div class="text-body2 q-mb-md">
            {{ tagItems.length === 1 ? 'Tag 1 item' : `Tag ${tagItems.length} items` }}
          </div>

          <q-select
            v-model="selectedTags"
            :options="availableTags"
            label="Tags"
            outlined
            multiple
            use-chips
            use-input
            new-value-mode="add-unique"
            dense
            hint="Type and press Enter to create new tags"
          />
        </q-card-section>

        <q-separator />

        <q-card-actions align="right">
          <q-btn flat label="Cancel" v-close-popup />
          <q-btn flat label="Apply Tags" color="primary" @click="applyTags" />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- Media Viewer (Existing) -->
    <MediaViewer
      v-if="showMediaViewer"
      v-model="showMediaViewer"
      :item="selectedMediaItem"
      :project-users="projectUsers"
      @navigate="handleViewerNavigate"
      @close="handleViewerClose"
      @delete="handleMediaDelete"
      @edit="handleMediaEdit"
    />

    <!-- Node Properties Drawer -->
    <ProjectNodeProperties
      v-model="showPropertiesDrawer"
      :node-id="selectedNodeId"
      :node-name="selectedNodeName"
      :node-type="selectedNodeType"
      :node-type-id="selectedNodeTypeId"
      :node-icon="selectedNodeIcon"
      :icon-color="selectedNodeIconColor"
      :completion-percentage="selectedNodeCompletion"
      :project-users="projectUsers"
      initial-tab="gallery"
      @node-updated="handleNodeUpdated"
    />
  </q-page>
</template>

<script>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useQuasar, copyToClipboard } from 'quasar'
import galleryService from 'src/services/api/gallery.service'
import projectService from 'src/services/api/project.service'
import { showSuccess, showError } from 'src/utils/notification'
import { formatFileSize as utilFormatFileSize } from 'src/utils/file'
import MediaViewer from 'src/components/MediaViewer.vue'
import ProjectNodeProperties from 'src/components/ProjectNodeProperties.vue'

export default {
  name: 'AllMediaPage',

  components: {
    MediaViewer,
    ProjectNodeProperties
  },

  setup() {
    const $q = useQuasar()

    // State
    const selectedProject = ref(null)
    const projectOptions = ref([])
    const searchQuery = ref('')
    const selectedMediaType = ref('All')
    const isInitialLoading = ref(false)
    const isLoadingMore = ref(false)
    const isScrolled = ref(false)
    const showTimeline = ref(true)
    const showFloatingDate = ref(false)
    const currentFloatingDate = ref('')
    const activeTimelineKey = ref('')

    // Selection Mode
    const isSelectionMode = ref(false)
    const selectedItems = ref(new Set())

    // Media Data
    const allMediaItems = ref([])
    const currentPage = ref(0)
    const pageSize = ref(50)
    const totalElements = ref(0)
    const hasMoreItems = ref(false)

    // Dialogs
    const showOptionsMenu = ref(false)
    const showSortDialog = ref(false)
    const showShareDialog = ref(false)
    const showTagDialog = ref(false)
    const showContextMenu = ref(false)
    const showMediaViewer = ref(false)
    const showPropertiesDrawer = ref(false)

    // Context Menu
    const contextMenuTarget = ref(null)
    const contextMenuItem = ref(null)

    // Share
    const shareItems = ref([])
    const shareLink = ref('')

    // Tags (UI prepared for future)
    const tagItems = ref([])
    const selectedTags = ref([])
    const availableTags = ref([
      'Progress',
      'Issue',
      'Defect',
      'Inspection',
      'Before',
      'After',
      'Site Visit'
    ])

    // Sort & Filter
    const sortBy = ref('uploadedDate')
    const sortDirection = ref('desc')
    const fileSizeFilter = ref('all')
    const selectedNodeFilter = ref(null)
    const nodeFilterOptions = ref([])

    const sortOptions = [
      { label: 'Date Uploaded', value: 'uploadedDate' },
      { label: 'File Name', value: 'originalFileName' },
      { label: 'File Size', value: 'fileSize' },
      { label: 'Node Name', value: 'nodeName' }
    ]

    const directionOptions = [
      { label: 'Newest First', value: 'desc' },
      { label: 'Oldest First', value: 'asc' }
    ]

    const fileSizeOptions = [
      { label: 'All Sizes', value: 'all' },
      { label: 'Small (< 1MB)', value: 'small' },
      { label: 'Medium (1-10MB)', value: 'medium' },
      { label: 'Large (> 10MB)', value: 'large' }
    ]

    // Media Viewer
    const selectedMediaItem = ref(null)
    const projectUsers = ref([])

    // Node Properties
    const selectedNodeId = ref(null)
    const selectedNodeName = ref('')
    const selectedNodeType = ref('')
    const selectedNodeTypeId = ref(null)
    const selectedNodeIcon = ref('folder')
    const selectedNodeIconColor = ref('primary')
    const selectedNodeCompletion = ref(null)

    // Refs for date groups
    const dateGroupRefs = ref(new Map())
    const audioRefs = ref(new Map())
    const playingAudio = ref(new Set())

    // Media Types
    const mediaTypes = computed(() => [
      {
        value: 'All',
        label: 'All',
        icon: 'apps',
        count: getTotalCountByType('All')
      },
      {
        value: 'Image',
        label: 'Images',
        icon: 'image',
        count: getTotalCountByType('Image')
      },
      {
        value: 'Video',
        label: 'Videos',
        icon: 'videocam',
        count: getTotalCountByType('Video')
      },
      {
        value: 'Audio',
        label: 'Audio',
        icon: 'audiotrack',
        count: getTotalCountByType('Audio')
      },
      {
        value: 'Document',
        label: 'Documents',
        icon: 'description',
        count: getTotalCountByType('Document')
      }
    ])

    // Computed
    const groupedMedia = computed(() => {
      if (!allMediaItems.value.length) return []

      const groups = new Map()

      let filteredItems = [...allMediaItems.value]

      // Apply file size filter
      if (fileSizeFilter.value !== 'all') {
        filteredItems = filteredItems.filter(item => {
          const sizeMB = (item.fileSize || 0) / (1024 * 1024)
          if (fileSizeFilter.value === 'small') return sizeMB < 1
          if (fileSizeFilter.value === 'medium') return sizeMB >= 1 && sizeMB <= 10
          if (fileSizeFilter.value === 'large') return sizeMB > 10
          return true
        })
      }

      // Apply node filter
      if (selectedNodeFilter.value) {
        filteredItems = filteredItems.filter(item => item.nodeId === selectedNodeFilter.value)
      }

      // Group by date
      filteredItems.forEach(item => {
        const date = new Date(item.uploadedDate)
        const year = date.getFullYear()
        const month = date.getMonth()
        const dateKey = `${year}-${String(month + 1).padStart(2, '0')}`

        if (!groups.has(dateKey)) {
          groups.set(dateKey, {
            dateKey,
            year,
            month,
            dateLabel: formatDateGroupLabel(date),
            items: [],
            nodeIds: new Set()
          })
        }

        const group = groups.get(dateKey)
        group.items.push(item)
        group.nodeIds.add(item.nodeId)
      })

      // Convert to array and sort by date (newest first if desc)
      const result = Array.from(groups.values()).map(group => ({
        ...group,
        uniqueNodes: group.nodeIds.size
      }))

      result.sort((a, b) => {
        if (sortDirection.value === 'desc') {
          return b.year - a.year || b.month - a.month
        } else {
          return a.year - b.year || a.month - b.month
        }
      })

      return result
    })

    const timelineData = computed(() => {
      const timeline = new Map()

      groupedMedia.value.forEach(group => {
        if (!timeline.has(group.year)) {
          timeline.set(group.year, {
            year: group.year,
            months: []
          })
        }

        const yearData = timeline.get(group.year)
        yearData.months.push({
          key: group.dateKey,
          name: getMonthName(group.month),
          count: group.items.length
        })
      })

      return Array.from(timeline.values())
    })

    const isAllSelected = computed(() => {
      const currentItems = groupedMedia.value.flatMap(g => g.items)
      return currentItems.length > 0 && currentItems.every(item => selectedItems.value.has(item.recCode))
    })

    const gridStyle = computed(() => {
      const cols = $q.screen.xs ? 3 : $q.screen.sm ? 4 : $q.screen.md ? 5 : 6
      return {
        gridTemplateColumns: `repeat(${cols}, 1fr)`
      }
    })

    // Methods
    function getTotalCountByType(type) {
      if (type === 'All') return allMediaItems.value.length
      return allMediaItems.value.filter(item => item.mediaType === type).length
    }

    function getCurrentMediaTypeIcon() {
      const type = mediaTypes.value.find(t => t.value === selectedMediaType.value)
      return type ? type.icon : 'apps'
    }

    async function loadProjects() {
      try {
        const response = await projectService.getAllProjects({ size: 1000 })
        if (response.success) {
          projectOptions.value = response.data.content || []
        }
      } catch (error) {
        console.error('Failed to load projects:', error)
        showError('Failed to load projects')
      }
    }

    async function loadMediaData(append = false) {
      if (!selectedProject.value) return

      try {
        if (!append) {
          isInitialLoading.value = true
          currentPage.value = 0
          allMediaItems.value = []
        } else {
          isLoadingMore.value = true
        }

        const params = {
          page: currentPage.value,
          size: pageSize.value,
          sort: sortBy.value,
          direction: sortDirection.value
        }

        if (selectedMediaType.value !== 'All') {
          params.mediaType = selectedMediaType.value
        }

        const response = await galleryService.getNodeHierarchicalGallery(
          selectedProject.value,
          params
        )

        if (response.success) {
          const newItems = response.data.content || []

          if (append) {
            allMediaItems.value = [...allMediaItems.value, ...newItems]
          } else {
            allMediaItems.value = newItems
          }

          totalElements.value = response.data.totalElements || 0
          hasMoreItems.value = !response.data.last

          // Extract unique nodes for filter
          extractNodeFilters()
        }
      } catch (error) {
        console.error('Failed to load media:', error)
        showError('Failed to load media')
      } finally {
        isInitialLoading.value = false
        isLoadingMore.value = false
      }
    }

    function extractNodeFilters() {
      const nodeMap = new Map()
      allMediaItems.value.forEach(item => {
        if (item.nodeId && !nodeMap.has(item.nodeId)) {
          nodeMap.set(item.nodeId, {
            recCode: item.nodeId,
            nodeName: item.nodeName
          })
        }
      })
      nodeFilterOptions.value = Array.from(nodeMap.values())
    }

    async function onProjectChange() {
      await loadMediaData(false)
    }

    async function onMediaTypeChange(type) {
      selectedMediaType.value = type
      await loadMediaData(false)
    }

    async function onSearchChange() {
      // Implement search logic
      // For now, this would require backend search support
      if (searchQuery.value.length > 2) {
        // TODO: Implement search API call
        console.log('Search:', searchQuery.value)
      } else if (searchQuery.value.length === 0) {
        await loadMediaData(false)
      }
    }

    function clearSearch() {
      searchQuery.value = ''
      loadMediaData(false)
    }

    async function refreshData() {
      await loadMediaData(false)
      showSuccess('Data refreshed')
    }

    async function applySortFilter() {
      await loadMediaData(false)
    }

    function resetFilters() {
      sortBy.value = 'uploadedDate'
      sortDirection.value = 'desc'
      fileSizeFilter.value = 'all'
      selectedNodeFilter.value = null
      loadMediaData(false)
    }

    // Selection Mode
    function enterSelectionMode() {
      isSelectionMode.value = true
    }

    function exitSelectionMode() {
      isSelectionMode.value = false
      selectedItems.value.clear()
    }

    function toggleSelection(recCode) {
      if (selectedItems.value.has(recCode)) {
        selectedItems.value.delete(recCode)
      } else {
        selectedItems.value.add(recCode)
      }
      // Force reactivity
      selectedItems.value = new Set(selectedItems.value)

      // Auto-enter selection mode
      if (selectedItems.value.size > 0 && !isSelectionMode.value) {
        enterSelectionMode()
      }
    }

    function toggleSelectAll() {
      const currentItems = groupedMedia.value.flatMap(g => g.items)
      if (isAllSelected.value) {
        selectedItems.value.clear()
      } else {
        currentItems.forEach(item => selectedItems.value.add(item.recCode))
      }
      selectedItems.value = new Set(selectedItems.value)
    }

    // Bulk Actions
    async function downloadSelected() {
      const items = Array.from(selectedItems.value).map(recCode =>
        allMediaItems.value.find(item => item.recCode === recCode)
      ).filter(Boolean)

      showSuccess(`Downloading ${items.length} file(s)...`)

      for (const item of items) {
        await downloadMedia(item)
      }

      exitSelectionMode()
    }

    async function shareSelected() {
      shareItems.value = Array.from(selectedItems.value).map(recCode =>
        allMediaItems.value.find(item => item.recCode === recCode)
      ).filter(Boolean)

      generateShareLink()
      showShareDialog.value = true
    }

    async function tagSelected() {
      tagItems.value = Array.from(selectedItems.value).map(recCode =>
        allMediaItems.value.find(item => item.recCode === recCode)
      ).filter(Boolean)

      selectedTags.value = []
      showTagDialog.value = true
    }

    async function deleteSelected() {
      const items = Array.from(selectedItems.value).map(recCode =>
        allMediaItems.value.find(item => item.recCode === recCode)
      ).filter(Boolean)

      $q.dialog({
        title: 'Delete Media',
        message: `Are you sure you want to delete ${items.length} file(s)?`,
        cancel: true,
        persistent: true,
        ok: {
          label: 'Delete',
          color: 'negative'
        }
      }).onOk(async () => {
        try {
          for (const item of items) {
            await galleryService.deleteMedia(item.recCode)
          }

          showSuccess(`${items.length} file(s) deleted`)
          await loadMediaData(false)
          exitSelectionMode()
        // eslint-disable-next-line no-unused-vars
        } catch (error) {
          showError('Failed to delete some files')
        }
      })
    }

    // Media Actions
    function handleMediaClick(media) {
      if (isSelectionMode.value) {
        toggleSelection(media.recCode)
      } else {
        openMediaViewer(media)
      }
    }

    function handleContextMenu(event, media) {
      contextMenuTarget.value = event.target
      contextMenuItem.value = media
      showContextMenu.value = true
    }

    function openMediaViewer(media) {
      selectedMediaItem.value = media
      showMediaViewer.value = true
    }

    function handleViewerNavigate(direction) {
      const currentGroup = groupedMedia.value.find(g =>
        g.items.some(item => item.recCode === selectedMediaItem.value?.recCode)
      )

      if (!currentGroup) return

      const currentIndex = currentGroup.items.findIndex(
        item => item.recCode === selectedMediaItem.value.recCode
      )

      let newIndex
      if (direction === 'next') {
        newIndex = (currentIndex + 1) % currentGroup.items.length
      } else {
        newIndex = currentIndex - 1 < 0 ? currentGroup.items.length - 1 : currentIndex - 1
      }

      selectedMediaItem.value = currentGroup.items[newIndex]
    }

    function handleViewerClose() {
      showMediaViewer.value = false
      selectedMediaItem.value = null
    }

    async function handleMediaDelete(media) {
      try {
        await galleryService.deleteMedia(media.recCode)
        showSuccess('Media deleted')
        await loadMediaData(false)
        showMediaViewer.value = false
        // eslint-disable-next-line no-unused-vars
      } catch (error) {
        showError('Failed to delete media')
      }
    }

    function handleMediaEdit(media) {
      // Edit functionality
      console.log('Edit media:', media)
    }

    async function downloadMedia(media) {
      try {
        await galleryService.downloadMedia(media.recCode, media.originalFileName)
        // eslint-disable-next-line no-unused-vars
      } catch (error) {
        showError('Failed to download file')
      }
    }

    function shareMedia(media) {
      shareItems.value = [media]
      generateShareLink()
      showShareDialog.value = true
    }

    function generateShareLink() {
      const baseUrl = window.location.origin
      const ids = shareItems.value.map(item => item.recCode).join(',')
      shareLink.value = `${baseUrl}/shared/media?ids=${ids}`
    }

    function copyShareLink() {
      copyToClipboard(shareLink.value)
        .then(() => {
          showSuccess('Link copied to clipboard')
        })
        .catch(() => {
          showError('Failed to copy link')
        })
    }

    function tagMedia(media) {
      tagItems.value = [media]
      selectedTags.value = []
      showTagDialog.value = true
    }

    async function applyTags() {
      // TODO: Implement tag API
      console.log('Apply tags:', selectedTags.value, 'to items:', tagItems.value)
      showSuccess('Tags applied')
      showTagDialog.value = false
    }

    async function deleteMedia(media) {
      $q.dialog({
        title: 'Delete Media',
        message: `Are you sure you want to delete "${media.originalFileName}"?`,
        cancel: true,
        persistent: true,
        ok: {
          label: 'Delete',
          color: 'negative'
        }
      }).onOk(async () => {
        try {
          await galleryService.deleteMedia(media.recCode)
          showSuccess('Media deleted')
          await loadMediaData(false)
          // eslint-disable-next-line no-unused-vars
        } catch (error) {
          showError('Failed to delete media')
        }
      })
    }

    function showMediaOptions(event, media) {
      handleContextMenu(event, media)
    }

    function openNodeProperties(media) {
      selectedNodeId.value = media.nodeId
      selectedNodeName.value = media.nodeName
      selectedNodeType.value = media.nodeType || ''
      selectedNodeTypeId.value = media.nodeTypeId || null
      selectedNodeIcon.value = 'folder'
      selectedNodeIconColor.value = 'primary'
      selectedNodeCompletion.value = null
      showPropertiesDrawer.value = true
    }

    function handleNodeUpdated() {
      loadMediaData(false)
    }

    // Scroll Handling
    function handleScroll(event) {
      const target = event.target
      isScrolled.value = target.scrollTop > 50

      // Update floating date
      updateFloatingDate()
    }

    function updateFloatingDate() {
      const scrollContainer = document.querySelector('.main-content')
      if (!scrollContainer) return

      const scrollTop = scrollContainer.scrollTop
      const visibleGroups = groupedMedia.value.filter(group => {
        const element = dateGroupRefs.value.get(group.dateKey)
        if (!element) return false

        const rect = element.getBoundingClientRect()
        return rect.top < 200 && rect.bottom > 0
      })

      if (visibleGroups.length > 0) {
        const topGroup = visibleGroups[0]
        currentFloatingDate.value = topGroup.dateLabel
        activeTimelineKey.value = topGroup.dateKey
        showFloatingDate.value = scrollTop > 300
      } else {
        showFloatingDate.value = false
      }
    }

    function scrollToDate(dateKey) {
      const element = dateGroupRefs.value.get(dateKey)
      if (element) {
        element.scrollIntoView({ behavior: 'smooth', block: 'start' })
      }
    }

    // Infinite Scroll
    function onIntersection(entry) {
      if (entry.isIntersecting && hasMoreItems.value && !isLoadingMore.value) {
        loadMoreItems()
      }
    }

    async function loadMoreItems() {
      currentPage.value++
      await loadMediaData(true)
    }

    // Audio Player
    function setAudioRef(el, recCode) {
      if (el) {
        audioRefs.value.set(recCode, el)
      }
    }

    function isAudioPlaying(recCode) {
      return playingAudio.value.has(recCode)
    }

    function toggleAudioPlay(recCode) {
      const audio = audioRefs.value.get(recCode)
      if (!audio) return

      if (playingAudio.value.has(recCode)) {
        audio.pause()
        playingAudio.value.delete(recCode)
      } else {
        // Pause all other audio
        audioRefs.value.forEach((audioEl, key) => {
          if (key !== recCode) {
            audioEl.pause()
            playingAudio.value.delete(key)
          }
        })

        audio.play()
        playingAudio.value.add(recCode)
      }
      playingAudio.value = new Set(playingAudio.value)
    }

    function handleAudioLoaded(recCode) {
      // Audio metadata loaded
      console.log('Audio loaded:', recCode)
    }

    // eslint-disable-next-line no-unused-vars
    function handleAudioTimeUpdate(recCode) {
      // Audio time update
    }

    function handleAudioEnded(recCode) {
      playingAudio.value.delete(recCode)
      playingAudio.value = new Set(playingAudio.value)
    }

    // Utility Functions
    function setDateGroupRef(el, dateKey) {
      if (el) {
        dateGroupRefs.value.set(dateKey, el)
      }
    }

    function formatDateGroupLabel(date) {
      const options = { year: 'numeric', month: 'long' }
      return date.toLocaleDateString('en-US', options)
    }

    function getMonthName(monthIndex) {
      const months = [
        'January', 'February', 'March', 'April', 'May', 'June',
        'July', 'August', 'September', 'October', 'November', 'December'
      ]
      return months[monthIndex]
    }

    function formatRelativeDate(dateString) {
      if (!dateString) return ''

      const date = new Date(dateString)
      const now = new Date()
      const diffMs = now - date
      const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24))

      if (diffDays === 0) return 'Today'
      if (diffDays === 1) return 'Yesterday'
      if (diffDays < 7) return `${diffDays} days ago`
      if (diffDays < 30) return `${Math.floor(diffDays / 7)} weeks ago`
      if (diffDays < 365) return `${Math.floor(diffDays / 30)} months ago`
      return `${Math.floor(diffDays / 365)} years ago`
    }

    function formatFileSize(bytes) {
      return utilFormatFileSize(bytes)
    }

    function formatDuration(seconds) {
      if (!seconds) return ''
      const mins = Math.floor(seconds / 60)
      const secs = Math.floor(seconds % 60)
      return `${mins}:${secs.toString().padStart(2, '0')}`
    }

    function getDocumentIcon(media) {
      const extension = media.originalFileName?.split('.').pop()?.toLowerCase()
      const iconMap = {
        pdf: 'picture_as_pdf',
        doc: 'description',
        docx: 'description',
        xls: 'table_chart',
        xlsx: 'table_chart',
        ppt: 'slideshow',
        pptx: 'slideshow',
        txt: 'text_snippet',
        zip: 'folder_zip',
        rar: 'folder_zip'
      }
      return iconMap[extension] || 'description'
    }

    function pluralize(word, count) {
      return count === 1 ? word : `${word}s`
    }

    // Keyboard Navigation
    function handleKeydown(event) {
      if (showMediaViewer.value) {
        if (event.key === 'ArrowRight') {
          handleViewerNavigate('next')
        } else if (event.key === 'ArrowLeft') {
          handleViewerNavigate('prev')
        } else if (event.key === 'Escape') {
          showMediaViewer.value = false
        }
      }
    }

    // Lifecycle
    onMounted(async () => {
      await loadProjects()
      window.addEventListener('keydown', handleKeydown)
    })

    onBeforeUnmount(() => {
      window.removeEventListener('keydown', handleKeydown)

      // Stop all playing audio
      audioRefs.value.forEach(audio => {
        audio.pause()
      })
    })

    return {
      // State
      selectedProject,
      projectOptions,
      searchQuery,
      selectedMediaType,
      mediaTypes,
      isInitialLoading,
      isLoadingMore,
      isScrolled,
      showTimeline,
      showFloatingDate,
      currentFloatingDate,
      activeTimelineKey,
      isSelectionMode,
      selectedItems,
      isAllSelected,
      groupedMedia,
      timelineData,
      totalElements,
      hasMoreItems,
      gridStyle,

      // Dialogs
      showOptionsMenu,
      showSortDialog,
      showShareDialog,
      showTagDialog,
      showContextMenu,
      showMediaViewer,
      showPropertiesDrawer,

      // Context Menu
      contextMenuTarget,
      contextMenuItem,

      // Share
      shareItems,
      shareLink,

      // Tags
      tagItems,
      selectedTags,
      availableTags,

      // Sort & Filter
      sortBy,
      sortDirection,
      fileSizeFilter,
      selectedNodeFilter,
      nodeFilterOptions,
      sortOptions,
      directionOptions,
      fileSizeOptions,

      // Media Viewer
      selectedMediaItem,
      projectUsers,

      // Node Properties
      selectedNodeId,
      selectedNodeName,
      selectedNodeType,
      selectedNodeTypeId,
      selectedNodeIcon,
      selectedNodeIconColor,
      selectedNodeCompletion,

      // Methods
      onProjectChange,
      onMediaTypeChange,
      onSearchChange,
      clearSearch,
      refreshData,
      applySortFilter,
      resetFilters,
      getCurrentMediaTypeIcon,
      enterSelectionMode,
      exitSelectionMode,
      toggleSelection,
      toggleSelectAll,
      downloadSelected,
      shareSelected,
      tagSelected,
      deleteSelected,
      handleMediaClick,
      handleContextMenu,
      openMediaViewer,
      handleViewerNavigate,
      handleViewerClose,
      handleMediaDelete,
      handleMediaEdit,
      downloadMedia,
      shareMedia,
      generateShareLink,
      copyShareLink,
      tagMedia,
      applyTags,
      deleteMedia,
      showMediaOptions,
      openNodeProperties,
      handleNodeUpdated,
      handleScroll,
      scrollToDate,
      onIntersection,
      setDateGroupRef,
      setAudioRef,
      isAudioPlaying,
      toggleAudioPlay,
      handleAudioLoaded,
      handleAudioTimeUpdate,
      handleAudioEnded,
      formatDateGroupLabel,
      formatRelativeDate,
      formatFileSize,
      formatDuration,
      getDocumentIcon,
      pluralize
    }
  }
}
</script>

<style lang="scss" scoped>
.google-photos-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #fff;
}

// Top Header
.top-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: white;
  transition: box-shadow 0.3s ease;

  &.header-elevated {
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }
}

.header-content {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 24px;
  border-bottom: 1px solid #e0e0e0;
  flex-wrap: nowrap; // Force single line
}

.header-left {
  flex-shrink: 0;
  min-width: 300px;

  .project-selector {
    width: 100%;
    min-width: 200px;
    max-width: 300px;
  }
}

.header-center {
  flex: 1;
  min-width: 200px; // Minimum width before it shrinks too much

  .search-input {
    width: 100%;

    :deep(.q-field__control) {
      border-radius: 24px;
    }
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

// Filter Bar
.filter-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  overflow-x: auto;
  border-bottom: 1px solid #e0e0e0;

  &::-webkit-scrollbar {
    height: 4px;
  }

  &::-webkit-scrollbar-thumb {
    background: #ccc;
    border-radius: 2px;
  }

  .filter-chip {
    flex-shrink: 0;
    font-weight: 500;
  }
}

// Selection Toolbar
.selection-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 24px;
  background: #f8f9fa;
  border-bottom: 1px solid #e0e0e0;

  .selection-info {
    display: flex;
    align-items: center;
    gap: 12px;

    .selection-count {
      font-weight: 500;
      color: #1976d2;
    }
  }

  .selection-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

// Main Content
.main-content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  position: relative;

  &::-webkit-scrollbar {
    width: 12px;
  }

  &::-webkit-scrollbar-track {
    background: #f1f1f1;
  }

  &::-webkit-scrollbar-thumb {
    background: #888;
    border-radius: 6px;

    &:hover {
      background: #555;
    }
  }
}

// States
.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  padding: 48px 24px;

  .loading-text {
    margin-top: 16px;
    color: #5f6368;
    font-size: 16px;
  }

  .empty-title {
    margin-top: 24px;
    font-size: 22px;
    font-weight: 500;
    color: #202124;
  }

  .empty-subtitle {
    margin-top: 8px;
    font-size: 14px;
    color: #5f6368;
  }
}

// Media Gallery
.media-gallery-container {
  padding: 24px 200px 24px 24px; // Space for timeline on right only
}

.media-gallery {
  max-width: 100%;
  margin: 0;
}

.date-group {
  margin-bottom: 48px;

  .date-header {
    margin-bottom: 16px;
    padding-bottom: 8px;
    border-bottom: 1px solid #e0e0e0;

    .date-title {
      font-size: 24px;
      font-weight: 500;
      color: #202124;
      margin: 0 0 4px 0;
    }

    .date-meta {
      font-size: 14px;
      color: #5f6368;
    }
  }
}

// Media Grid
.media-grid {
  display: grid;
  gap: 8px;

  @media (max-width: 599px) {
    gap: 4px;
  }
}

.media-item {
  position: relative;
  aspect-ratio: 1;
  border-radius: 8px;
  overflow: hidden;
  background: #f1f3f4;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    transform: scale(1.02);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    z-index: 10;

    .media-overlay {
      opacity: 1;
    }

    .quick-actions {
      opacity: 1;
    }

    .hover-checkbox {
      opacity: 1;
    }
  }

  &.selected {
    outline: 3px solid #1976d2;
    outline-offset: -3px;

    .selection-checkbox {
      opacity: 1;
    }
  }
}

// Selection Checkboxes
.selection-checkbox,
.hover-checkbox {
  position: absolute;
  top: 8px;
  left: 8px;
  z-index: 20;
  background: white;
  border-radius: 50%;
  padding: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.hover-checkbox {
  opacity: 0;
  transition: opacity 0.2s ease;
}

.selection-checkbox {
  opacity: 1;
}

// Media Preview
.media-preview {
  width: 100%;
  height: 100%;
  position: relative;
}

.media-image {
  width: 100%;
  height: 100%;
}

.loading-placeholder,
.error-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #f1f3f4;
}

// Video Preview
.video-preview {
  position: relative;
  width: 100%;
  height: 100%;

  .video-thumbnail {
    width: 100%;
    height: 100%;
  }

  .video-placeholder {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }

  .video-overlay {
    position: absolute;
    inset: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(0, 0, 0, 0.3);

    .play-button {
      width: 56px;
      height: 56px;
      border-radius: 50%;
      background: rgba(0, 0, 0, 0.7);
      display: flex;
      align-items: center;
      justify-content: center;
      backdrop-filter: blur(4px);
    }

    .video-duration {
      position: absolute;
      bottom: 8px;
      right: 8px;
      background: rgba(0, 0, 0, 0.8);
      color: white;
      padding: 2px 6px;
      border-radius: 4px;
      font-size: 11px;
      font-weight: 500;
    }
  }
}

// Audio Preview
.audio-preview {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 16px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  gap: 12px;

  .audio-icon {
    margin-bottom: 8px;
  }

  .audio-info {
    text-align: center;
    color: white;
    width: 100%;

    .audio-filename {
      font-size: 12px;
      font-weight: 500;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      margin-bottom: 4px;
    }

    .audio-duration {
      font-size: 11px;
      opacity: 0.9;
    }
  }

  .audio-player {
    margin-top: auto;
  }
}

// Document Preview
.document-preview {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);

  .document-icon {
    margin-bottom: 12px;
  }

  .document-info {
    text-align: center;
    width: 100%;

    .document-filename {
      font-size: 12px;
      color: #202124;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      line-height: 1.3;
      margin-bottom: 4px;
    }

    .document-size {
      font-size: 11px;
      color: #5f6368;
    }
  }
}

// Media Overlay
.media-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    to bottom,
    rgba(0, 0, 0, 0.5) 0%,
    transparent 30%,
    transparent 70%,
    rgba(0, 0, 0, 0.7) 100%
  );
  opacity: 0;
  transition: opacity 0.2s ease;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 8px;
  color: white;

  .overlay-top {
    display: flex;
    justify-content: flex-end;

    .node-chip {
      font-size: 10px;
      max-width: calc(100% - 80px);

      :deep(.q-chip__content) {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }
  }

  .overlay-bottom {
    .media-filename {
      font-size: 12px;
      font-weight: 500;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      margin-bottom: 2px;
    }

    .media-meta {
      font-size: 11px;
      opacity: 0.9;
    }
  }
}

// Quick Actions
.quick-actions {
  position: absolute;
  top: 8px;
  right: 8px;
  z-index: 15;
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.2s ease;

  .q-btn {
    background: rgba(0, 0, 0, 0.6);
    backdrop-filter: blur(4px);

    &:hover {
      background: rgba(0, 0, 0, 0.8);
    }
  }
}

// Timeline Sidebar
.timeline-sidebar {
  position: fixed;
  top: 120px;
  right: 24px;
  width: 160px;
  max-height: calc(100vh - 150px);
  overflow-y: auto;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 12px;
  z-index: 50;

  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-thumb {
    background: #ccc;
    border-radius: 3px;
  }

  .timeline-year-group {
    margin-bottom: 16px;

    &:last-child {
      margin-bottom: 0;
    }
  }

  .timeline-year {
    font-size: 16px;
    font-weight: 600;
    color: #202124;
    margin-bottom: 8px;
    padding-bottom: 4px;
    border-bottom: 2px solid #e0e0e0;
  }

  .timeline-month {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 6px 8px;
    margin-bottom: 4px;
    border-radius: 4px;
    cursor: pointer;
    transition: all 0.2s ease;

    &:hover {
      background: #f1f3f4;
    }

    &.active {
      background: #e8f0fe;
      color: #1967d2;
      font-weight: 500;
    }

    .timeline-month-name {
      font-size: 13px;
    }

    .timeline-month-count {
      font-size: 11px;
      color: #5f6368;
      background: #f1f3f4;
      padding: 2px 6px;
      border-radius: 10px;
    }

    &.active .timeline-month-count {
      background: #1967d2;
      color: white;
    }
  }
}

// Floating Date Indicator
.floating-date-indicator {
  position: fixed;
  top: 70px;
  right: 220px;
  background: rgba(0, 0, 0, 0.85);
  color: white;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  z-index: 1000;
  backdrop-filter: blur(10px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

// Loading More
.scroll-loader {
  height: 100px;

  .loader-trigger {
    height: 1px;
  }
}

.loading-more {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32px;

  .loading-more-text {
    margin-top: 8px;
    color: #5f6368;
    font-size: 14px;
  }
}

// Responsive Design
@media (max-width: 1024px) {
  .media-gallery-container {
    padding: 24px;
  }

  .timeline-sidebar {
    display: none;
  }

  .floating-date-indicator {
    right: 24px;
  }
}

@media (max-width: 768px) {
  .header-content {
    padding: 12px 16px;
    gap: 12px;
  }

  .header-left {
    min-width: 150px;

    .project-selector {
      min-width: 150px;
      max-width: 200px;
    }
  }

  .header-center {
    min-width: 150px; // Allow more shrinking on mobile
  }

  .header-right {
    gap: 4px;
  }

  .filter-bar {
    padding: 8px 16px;
  }

  .media-gallery-container {
    padding: 16px;
  }

  .date-group {
    margin-bottom: 32px;

    .date-header {
      .date-title {
        font-size: 20px;
      }

      .date-meta {
        font-size: 13px;
      }
    }
  }

  .selection-toolbar {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
    padding: 12px 16px;

    .selection-info {
      justify-content: center;
    }

    .selection-actions {
      flex-wrap: wrap;
      justify-content: center;
    }
  }

  .quick-actions {
    opacity: 1; // Always show on mobile
  }

  .hover-checkbox {
    display: none; // Don't show hover checkbox on mobile
  }
}

@media (max-width: 480px) {
  .header-content {
    gap: 8px;
    padding: 8px 12px;
  }

  .header-left {
    min-width: 120px;

    .project-selector {
      min-width: 120px;
      max-width: 150px;
    }
  }

  .header-center {
    min-width: 100px;
  }

  .date-group {
    .date-header {
      .date-title {
        font-size: 18px;
      }
    }
  }

  .media-item {
    border-radius: 4px;
  }

  .node-chip {
    font-size: 9px !important;
  }
}

// Touch devices
@media (hover: none) {
  .media-item {
    .media-overlay {
      opacity: 1;
    }

    .quick-actions {
      opacity: 1;
    }
  }
}

// Print styles
@media print {
  .top-header,
  .timeline-sidebar,
  .floating-date-indicator,
  .quick-actions,
  .selection-checkbox,
  .hover-checkbox {
    display: none !important;
  }

  .media-gallery-container {
    padding-right: 24px;
  }
}
</style>
