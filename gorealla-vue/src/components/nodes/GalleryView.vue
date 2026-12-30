<template>
  <div class="gallery-view">
    <!-- Title Bar with Back Button -->
    <div class="view-title-bar">
      <q-btn
        flat
        dense
        round
        icon="arrow_back"
        @click="handleBack"
      >
        <q-tooltip>Back</q-tooltip>
      </q-btn>
      <div class="title-content">
        <q-icon name="collections" size="24px" class="q-mr-sm" />
        <div>
          <h6 class="title-text">Gallery</h6>
          <p class="subtitle-text">{{ currentNode?.nodeName || 'Media files' }}</p>
        </div>
      </div>

      <!-- Selection Mode Actions -->
      <div v-if="isSelectionMode" class="title-actions">
        <q-btn
          flat
          round
          dense
          icon="share"
          @click="handleShare"
          :disable="selectedItems.length === 0"
        >
          <q-tooltip>Share</q-tooltip>
        </q-btn>
        <q-btn
          flat
          round
          dense
          icon="delete"
          color="negative"
          @click="handleDeleteSelected"
          :disable="selectedItems.length === 0"
        >
          <q-tooltip>Delete</q-tooltip>
        </q-btn>
        <q-btn
          flat
          dense
          label="Cancel"
          @click="exitSelectionMode"
        />
      </div>

      <!-- Normal Mode Actions -->
      <div v-else class="title-actions">
        <q-btn
          flat
          round
          dense
          icon="photo_camera"
          @click="handleCamera"
        >
          <q-tooltip>Camera</q-tooltip>
        </q-btn>
        <q-btn
          flat
          round
          dense
          icon="refresh"
          @click="refreshGallery"
          :loading="isLoading"
        >
          <q-tooltip>Refresh</q-tooltip>
        </q-btn>
        <q-btn
          flat
          round
          dense
          :icon="viewMode === 'grid' ? 'view_list' : 'grid_view'"
          @click="toggleViewMode"
        >
          <q-tooltip>{{ viewMode === 'grid' ? 'List View' : 'Grid View' }}</q-tooltip>
        </q-btn>
      </div>
    </div>

    <!-- WhatsApp-style Tab Navigation -->
    <div class="media-tabs">
      <div
        v-for="tab in mediaTabs"
        :key="tab.value"
        class="media-tab"
        :class="{ 'media-tab--active': selectedTab === tab.value }"
        @click="selectTab(tab.value)"
      >
        <q-icon :name="tab.icon" size="20px" />
        <span class="tab-label">{{ tab.label }}</span>
      </div>
    </div>

    <!-- Content Area -->
    <div class="view-content" @scroll="handleScroll">
      <!-- Loading State -->
      <div v-if="isLoading && galleryItems.length === 0" class="loading-state">
        <q-spinner-dots color="primary" size="40px" />
        <p class="text-caption q-mt-md">Loading gallery...</p>
      </div>

      <!-- Empty State -->
      <div v-else-if="filteredItems.length === 0" class="empty-state">
        <q-icon name="photo_library" size="48px" color="grey-5" />
        <p class="text-subtitle2 q-mt-sm">No media found</p>
        <p class="text-caption text-grey-6">Upload files to get started</p>
      </div>

      <!-- Timeline-Grouped Media -->
      <div v-else class="gallery-content">
        <div
          v-for="(items, timeline) in groupedByTimeline"
          :key="timeline"
          class="timeline-group"
        >
          <!-- Timeline Header -->
          <div class="timeline-header">
            <span class="timeline-text">{{ timeline }}</span>
          </div>

          <!-- Grid View -->
          <div v-if="viewMode === 'grid'" class="media-grid">
            <div
              v-for="item in items"
              :key="item.recCode"
              class="grid-item"
              :class="{ 'grid-item--selected': isSelected(item.recCode) }"
              @click="handleItemClick(item)"
              @contextmenu.prevent="handleItemLongPress(item)"
            >
              <!-- Selection Checkbox (Desktop) -->
              <div v-if="!$q.platform.is.mobile" class="item-checkbox">
                <q-checkbox
                  :model-value="isSelected(item.recCode)"
                  @update:model-value="toggleSelection(item.recCode)"
                  @click.stop
                  dense
                  color="primary"
                />
              </div>

              <!-- Media Thumbnail -->
              <div class="item-thumbnail">
                <!-- Image -->
                <q-img
                  v-if="item.mediaType === 'Image'"
                  :src="item.fileUrl"
                  :ratio="1"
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

                <!-- Video -->
                <div v-else-if="item.mediaType === 'Video'" class="video-thumbnail">
                  <q-img
                    v-if="item.thumbnailUrl"
                    :src="item.thumbnailUrl"
                    :ratio="1"
                    loading="lazy"
                  >
                    <div class="video-overlay">
                      <q-icon name="play_circle_filled" size="48px" color="white" />
                    </div>
                  </q-img>
                  <div v-else class="icon-placeholder" style="background-color: #f44336;">
                    <q-icon name="videocam" size="48px" color="white" />
                    <div class="video-overlay">
                      <q-icon name="play_circle_filled" size="48px" color="white" />
                    </div>
                  </div>
                </div>

                <!-- PDF -->
                <div
                  v-else-if="item.mediaType === 'PDF'"
                  class="icon-placeholder"
                  style="background-color: #ff572220;"
                >
                  <q-icon name="picture_as_pdf" size="48px" color="red-8" />
                </div>

                <!-- Audio -->
                <div
                  v-else-if="item.mediaType === 'Audio'"
                  class="icon-placeholder"
                  style="background-color: #4caf5020;"
                >
                  <q-icon name="audiotrack" size="48px" color="green-8" />
                </div>

                <!-- Document -->
                <div
                  v-else
                  class="icon-placeholder"
                  style="background-color: #2196f320;"
                >
                  <q-icon name="description" size="48px" color="blue-8" />
                </div>
              </div>

              <!-- Selection Overlay (Mobile) -->
              <div v-if="isSelectionMode && isSelected(item.recCode) && $q.platform.is.mobile" class="selection-overlay">
                <q-icon name="check_circle" size="32px" color="primary" />
              </div>
            </div>
          </div>

          <!-- List View -->
          <div v-else class="media-list">
            <q-card
              v-for="item in items"
              :key="item.recCode"
              flat
              bordered
              class="list-item"
              :class="{ 'list-item--selected': isSelected(item.recCode) }"
              @click="handleItemClick(item)"
            >
              <q-card-section class="list-item-content">
                <!-- Checkbox (Desktop) -->
                <q-checkbox
                  v-if="!$q.platform.is.mobile"
                  :model-value="isSelected(item.recCode)"
                  @update:model-value="toggleSelection(item.recCode)"
                  @click.stop
                  dense
                  color="primary"
                  class="q-mr-sm"
                />

                <!-- Icon -->
                <div class="list-item-icon">
                  <q-icon
                    :name="getMediaIcon(item.mediaType)"
                    size="32px"
                    :color="getMediaColor(item.mediaType)"
                  />
                </div>

                <!-- Info -->
                <div class="list-item-info">
                  <div class="list-item-name">{{ item.originalFileName }}</div>
                  <div class="list-item-meta">
                    <span>{{ formatFileSize(item.fileSize) }}</span>
                    <span class="q-mx-xs">â€¢</span>
                    <span>{{ item.mediaType }}</span>
                    <span v-if="item.caption" class="q-mx-xs">â€¢</span>
                    <span v-if="item.caption">{{ item.caption }}</span>
                  </div>
                </div>

                <!-- Date -->
                <div class="list-item-date">
                  {{ formatDate(item.uploadedDate) }}
                </div>

                <!-- Selection Icon (Mobile) -->
                <q-icon
                  v-if="$q.platform.is.mobile && isSelected(item.recCode)"
                  name="check_circle"
                  size="24px"
                  color="primary"
                />
              </q-card-section>
            </q-card>
          </div>
        </div>

        <!-- Loading More Indicator -->
        <div v-if="isLoadingMore" class="loading-more">
          <q-linear-progress indeterminate color="primary" class="q-mb-sm" />
          <span class="text-caption text-grey-6">Loading more...</span>
        </div>
      </div>
    </div>

    <!-- Camera/Upload Sheet -->
    <q-dialog
      v-model="showCameraSheet"
      position="bottom"
      class="camera-sheet-dialog"
    >
      <q-card class="camera-sheet-card">
        <q-card-section class="camera-sheet-content">
          <div class="camera-options-grid">
            <!-- Camera Photo -->
            <div class="camera-option" @click="handleCameraPhoto">
              <div class="camera-option-icon camera-icon-photo">
                <q-icon name="photo_camera" size="28px" />
              </div>
              <div class="camera-option-label">Camera</div>
            </div>

            <!-- Video -->
            <div class="camera-option" @click="handleVideoRecord">
              <div class="camera-option-icon camera-icon-video">
                <q-icon name="videocam" size="28px" />
              </div>
              <div class="camera-option-label">Video</div>
            </div>

            <!-- Audio -->
            <div class="camera-option" @click="handleAudioRecord">
              <div class="camera-option-icon camera-icon-audio">
                <q-icon name="mic" size="28px" />
              </div>
              <div class="camera-option-label">Audio</div>
            </div>

            <!-- PDF -->
            <div class="camera-option" @click="handleGalleryPDF">
              <div class="camera-option-icon camera-icon-pdf">
                <q-icon name="picture_as_pdf" size="28px" />
              </div>
              <div class="camera-option-label">PDF</div>
            </div>

            <!-- Upload -->
            <div class="camera-option" @click="handleGalleryAllFiles">
              <div class="camera-option-icon camera-icon-upload">
                <q-icon name="upload_file" size="28px" />
              </div>
              <div class="camera-option-label">Upload</div>
            </div>
          </div>
        </q-card-section>
      </q-card>
    </q-dialog>

    <!-- Image Editor Dialog -->
    <q-dialog
      v-model="showImageEditor"
      full-width
      full-height
      maximized
      transition-show="slide-up"
      transition-hide="slide-down"
    >
      <FabricImageEditor
        v-if="tempImageItem"
        :gallery-item="tempImageItem"
        :project-users="[]"
        :show-close="true"
        :show-fab="true"
        :show-annotations="true"
        @close="handleEditorClose"
        @save="handleEditorSave"
      />
    </q-dialog>

    <!-- Video Editor Dialog -->
    <q-dialog
      v-model="showVideoEditor"
      full-width
      full-height
      maximized
      transition-show="slide-up"
      transition-hide="slide-down"
    >
      <FabricVideoEditor
        v-if="tempVideoItem"
        :gallery-item="tempVideoItem"
        :project-users="[]"
        :show-close="true"
        :show-fab="true"
        :show-annotations="true"
        @close="handleVideoEditorClose"
        @save="handleVideoEditorSave"
      />
    </q-dialog>

    <!-- PDF Editor Dialog -->
    <q-dialog
      v-model="showPdfEditor"
      full-width
      full-height
      maximized
      transition-show="slide-up"
      transition-hide="slide-down"
    >
      <FabricPdfEditor
        v-if="tempPdfItem"
        :gallery-item="tempPdfItem"
        :project-users="[]"
        :show-close="true"
        :show-fab="true"
        :show-annotations="true"
        @close="handlePdfEditorClose"
        @save="handlePdfEditorSave"
      />
    </q-dialog>

    <!-- Audio Editor Dialog -->
    <q-dialog
      v-model="showAudioEditor"
      full-width
      full-height
      maximized
      transition-show="slide-up"
      transition-hide="slide-down"
    >
      <FabricAudioEditor
        v-if="tempAudioItem"
        :gallery-item="tempAudioItem"
        :show-close="true"
        @close="handleAudioEditorClose"
        @save="handleAudioEditorSave"
      />
    </q-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useQuasar, date } from 'quasar'
import { useProjectStore } from 'stores/project'
import { useGalleryStore } from 'stores/gallery'
import { useAuthStore } from 'stores/auth'
import { GALLERY_MEDIA_TYPES } from 'src/utils/file'
import { showSuccess, showError } from 'src/utils/notification'
import { Capacitor } from '@capacitor/core'
import { Camera, CameraResultType, CameraSource } from '@capacitor/camera'
import FabricImageEditor from 'src/components/gallery/FabricImageEditor.vue'
import FabricVideoEditor from 'src/components/gallery/FabricVideoEditor.vue'
import FabricPdfEditor from 'src/components/gallery/FabricPdfEditor.vue'
import FabricAudioEditor from 'src/components/gallery/FabricAudioEditor.vue'
import { api } from 'src/boot/axios'
import { API_ENDPOINTS } from 'src/constants/api.constants'

// Composables
const $q = useQuasar()
const projectStore = useProjectStore()
const galleryStore = useGalleryStore()
const authStore = useAuthStore()

// Emits
const emit = defineEmits(['back'])

// Props
const props = defineProps({
  nodeId: {
    type: String,
    required: true
  }
})

// State
const selectedTab = ref(null)
const viewMode = ref('grid')
const isLoading = ref(false)
const isLoadingMore = ref(false)
const isSelectionMode = ref(false)
const selectedItems = ref([])
const selectedViewItem = ref(null)
const longPressTimer = ref(null)
const showCameraSheet = ref(false)
const showImageEditor = ref(false)
const tempImageItem = ref(null)
const showVideoEditor = ref(false)
const tempVideoItem = ref(null)
const showPdfEditor = ref(false)
const tempPdfItem = ref(null)
const selectedPdfFile = ref(null)
const showAudioEditor = ref(false)
const tempAudioItem = ref(null)

// Media tabs configuration
const mediaTabs = [
  { label: 'All', value: null, icon: 'grid_view' },
  { label: 'Images', value: GALLERY_MEDIA_TYPES.IMAGE, icon: 'image' },
  { label: 'Videos', value: GALLERY_MEDIA_TYPES.VIDEO, icon: 'videocam' },
  { label: 'Docs', value: GALLERY_MEDIA_TYPES.DOCUMENT, icon: 'description' },
  { label: 'Audio', value: GALLERY_MEDIA_TYPES.AUDIO, icon: 'audiotrack' }
]

// Computed
const currentNode = computed(() => projectStore.currentNode)
const galleryItems = computed(() => galleryStore.galleryItems)

const filteredItems = computed(() => {
  let items = [...galleryItems.value]

  if (selectedTab.value) {
    items = items.filter(item => item.mediaType === selectedTab.value)
  }

  return items
})

const groupedByTimeline = computed(() => {
  const grouped = {}

  filteredItems.value.forEach(item => {
    const uploadDate = new Date(item.uploadedDate)
    const monthYear = date.formatDate(uploadDate, 'MMMM YYYY').toUpperCase()

    if (!grouped[monthYear]) {
      grouped[monthYear] = []
    }

    grouped[monthYear].push(item)
  })

  // Sort timeline keys in descending order
  const sortedKeys = Object.keys(grouped).sort((a, b) => {
    const dateA = new Date(a)
    const dateB = new Date(b)
    return dateB - dateA
  })

  const sortedGrouped = {}
  sortedKeys.forEach(key => {
    sortedGrouped[key] = grouped[key]
  })

  return sortedGrouped
})

// Methods
const handleBack = () => {
  emit('back')
}

const selectTab = (tabValue) => {
  selectedTab.value = tabValue
  exitSelectionMode()
}

const toggleViewMode = () => {
  viewMode.value = viewMode.value === 'grid' ? 'list' : 'grid'
}

const handleCamera = () => {
  showCameraSheet.value = true
}

// Camera sheet option handlers
const handleCameraPhoto = async () => {
  showCameraSheet.value = false

  try {
    // Check if camera is available
    if (!Capacitor.isPluginAvailable('Camera')) {
      showError('Camera not available on this device')
      return
    }

    // Capture photo
    const photo = await Camera.getPhoto({
      quality: 90,
      allowEditing: false,
      resultType: CameraResultType.DataUrl,
      source: CameraSource.Camera
    })

    // Create temporary gallery item
    tempImageItem.value = {
      isTemporary: true,
      recCode: `temp-image-${Date.now()}`,
      nodeId: props.nodeId,
      fileUrl: photo.dataUrl,
      mediaType: GALLERY_MEDIA_TYPES.IMAGE,
      originalFileName: `photo_${new Date().toISOString()}.jpg`,
      captureSource: 'camera',
      uploadedDate: new Date().toISOString()
    }

    // Open editor
    showImageEditor.value = true
  } catch (error) {
    if (error.message !== 'User cancelled photos app') {
      console.error('Camera error:', error)
      showError('Failed to capture photo: ' + error.message)
    }
  }
}

const handleVideoRecord = () => {
  showCameraSheet.value = false

  // Create temporary video item
  tempVideoItem.value = {
    isTemporary: true,
    recCode: `temp-video-${Date.now()}`,
    nodeId: props.nodeId,
    mediaType: GALLERY_MEDIA_TYPES.VIDEO,
    captureSource: 'camera'
  }

  // Open video editor
  showVideoEditor.value = true
}

const handleAudioRecord = () => {
  showCameraSheet.value = false

  // Create temporary audio item
  tempAudioItem.value = {
    isTemporary: true,
    mediaType: GALLERY_MEDIA_TYPES.AUDIO,
    fileType: 'audio/webm',
    nodeId: props.nodeId,
    originalFileName: 'New Audio Recording'
  }

  // Open audio editor
  showAudioEditor.value = true
}

const handleGalleryPDF = () => {
  showCameraSheet.value = false

  // Create file input element
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = 'application/pdf'

  input.onchange = async (e) => {
    const file = e.target.files?.[0]
    if (!file) return

    if (file.type !== 'application/pdf') {
      showError('Please select a PDF file')
      return
    }

    try {
      // Create FormData for temp upload
      const formData = new FormData()
      formData.append('file', file)

      // Upload to temp location using API_ENDPOINTS
      const response = await api.post(API_ENDPOINTS.GALLERY.BASE + '/temp-upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })

      // Create temporary PDF object similar to GalleryTab
      tempPdfItem.value = {
        isTemporary: true,
        mediaType: GALLERY_MEDIA_TYPES.PDF,
        fileType: 'application/pdf',
        fileUrl: response.data.tempFileUrl,
        file: file,
        fileName: response.data.fileName,
        tempFileName: response.data.tempFileName,
        nodeId: props.nodeId,
        originalFileName: file.name,
        recCode: `temp-pdf-${Date.now()}`,
        captureSource: 'upload'
      }

      // Store file reference (can be removed if not needed elsewhere)
      selectedPdfFile.value = file

      // Open PDF editor
      showPdfEditor.value = true

    } catch (error) {
      console.error('PDF temp upload error:', error)
      showError('Failed to upload PDF to temporary location')
    }
  }

  input.click()
}

const handleGalleryAllFiles = () => {
  showCameraSheet.value = false
  $q.notify({
    type: 'info',
    message: 'All files upload - Coming next',
    icon: 'upload_file'
  })
}

// Image Editor handlers
const handleEditorClose = () => {
  showImageEditor.value = false
  tempImageItem.value = null
}

// eslint-disable-next-line no-unused-vars
const handleEditorSave = async (savedData) => {
  try {
    showSuccess('Image saved successfully')
    showImageEditor.value = false
    tempImageItem.value = null

    // Refresh gallery to show new item
    await loadGallery()
  } catch (error) {
    console.error('Error handling editor save:', error)
    showError('Failed to process saved image')
  }
}

// Video Editor handlers
const handleVideoEditorClose = () => {
  showVideoEditor.value = false
  tempVideoItem.value = null
}

// eslint-disable-next-line no-unused-vars
const handleVideoEditorSave = async (savedData) => {
  try {
    showSuccess('Video saved successfully')
    showVideoEditor.value = false
    tempVideoItem.value = null

    // Refresh gallery to show new item
    await loadGallery()
  } catch (error) {
    console.error('Error handling video editor save:', error)
    showError('Failed to process saved video')
  }
}

// PDF Editor handlers
const handlePdfEditorClose = () => {
  showPdfEditor.value = false
  tempPdfItem.value = null
  selectedPdfFile.value = null
}

// eslint-disable-next-line no-unused-vars
const handlePdfEditorSave = async (savedData) => {
  try {
    showSuccess('PDF saved successfully')
    showPdfEditor.value = false
    tempPdfItem.value = null
    selectedPdfFile.value = null

    // Refresh gallery to show new item
    await loadGallery()
  } catch (error) {
    console.error('Error handling PDF editor save:', error)
    showError('Failed to process saved PDF')
  }
}

// Audio Editor handlers
const handleAudioEditorClose = () => {
  showAudioEditor.value = false
  tempAudioItem.value = null
}

// eslint-disable-next-line no-unused-vars
const handleAudioEditorSave = async (savedData) => {
  try {
    showSuccess('Audio saved successfully')
    showAudioEditor.value = false
    tempAudioItem.value = null

    // Refresh gallery to show new item
    await loadGallery()
  } catch (error) {
    console.error('Error handling audio editor save:', error)
    showError('Failed to process saved audio')
  }
}

const loadGallery = async () => {
  if (!props.nodeId) return

  isLoading.value = true
  try {
    await galleryStore.loadGallery(props.nodeId, { page: 0 })
  } catch (error) {
    console.error('Load gallery error:', error)
    showError('Failed to load gallery')
  } finally {
    isLoading.value = false
  }
}

const refreshGallery = async () => {
  await loadGallery()
  showSuccess('Gallery refreshed')
}

const handleScroll = (event) => {
  const container = event.target
  const scrollPosition = container.scrollTop + container.clientHeight
  const scrollHeight = container.scrollHeight

  if (scrollHeight - scrollPosition < 300 && !isLoadingMore.value && galleryStore.pagination.hasNext) {
    loadMoreItems()
  }
}

const loadMoreItems = async () => {
  if (isLoadingMore.value) return

  isLoadingMore.value = true
  try {
    await galleryStore.loadNextPage()
  } catch (error) {
    console.error('Load more error:', error)
  } finally {
    isLoadingMore.value = false
  }
}

// Selection methods
const isSelected = (itemId) => {
  return selectedItems.value.includes(itemId)
}

const toggleSelection = (itemId) => {
  const index = selectedItems.value.indexOf(itemId)
  if (index > -1) {
    selectedItems.value.splice(index, 1)
    if (selectedItems.value.length === 0) {
      isSelectionMode.value = false
    }
  } else {
    selectedItems.value.push(itemId)
    isSelectionMode.value = true
  }
}

const exitSelectionMode = () => {
  isSelectionMode.value = false
  selectedItems.value = []
}

// Item interaction
const handleItemClick = (item) => {
  if (isSelectionMode.value) {
    toggleSelection(item.recCode)
  } else {
    openViewer(item)
  }
}

const handleItemLongPress = (item) => {
  if ($q.platform.is.mobile) {
    longPressTimer.value = setTimeout(() => {
      toggleSelection(item.recCode)
      $q.platform.is.capacitor && navigator.vibrate?.(50)
    }, 500)
  }
}

const openViewer = (item) => {
  selectedViewItem.value = item

  // Route to appropriate editor based on media type
  switch (item.mediaType) {
    case GALLERY_MEDIA_TYPES.IMAGE:
      tempImageItem.value = { ...item, isTemporary: false }
      showImageEditor.value = true
      break

    case GALLERY_MEDIA_TYPES.VIDEO:
      tempVideoItem.value = { ...item, isTemporary: false }
      showVideoEditor.value = true
      break

    case GALLERY_MEDIA_TYPES.DOCUMENT:
      tempPdfItem.value = { ...item, isTemporary: false }
      showPdfEditor.value = true
      break

    case GALLERY_MEDIA_TYPES.AUDIO:
      tempAudioItem.value = { ...item, isTemporary: false }
      showAudioEditor.value = true
      break

    default:
      // Unsupported media type
      showError(`Viewer for ${item.mediaType} not yet implemented`)
      break
  }
}

// Actions
const handleShare = async () => {
  const items = galleryItems.value.filter(item => selectedItems.value.includes(item.recCode))

  if ($q.platform.is.capacitor && navigator.share) {
    try {
      // Native share for mobile
      const files = items.map(item => item.fileUrl)
      await navigator.share({
        title: 'Shared from Gallery',
        text: `Sharing ${items.length} file(s)`,
        files: files
      })
      showSuccess('Shared successfully')
      exitSelectionMode()
    } catch (error) {
      if (error.name !== 'AbortError') {
        showError('Failed to share')
      }
    }
  } else {
    // Web share or download
    showError('Share not supported on this platform')
  }
}

const handleDeleteSelected = async () => {
  const items = galleryItems.value.filter(item => selectedItems.value.includes(item.recCode))

  // Check permissions
  const canDelete = items.every(item => {
    return item.insertUser === authStore.user?.recCode || authStore.user?.userRole === 'Admin'
  })

  if (!canDelete) {
    showError('You can only delete your own files')
    return
  }

  $q.dialog({
    title: 'Delete Files',
    message: `Delete ${items.length} file(s)? This cannot be undone.`,
    cancel: true,
    persistent: true,
    color: 'negative'
  }).onOk(async () => {
    try {
      for (const itemId of selectedItems.value) {
        await galleryStore.removeGalleryItem(itemId)
      }
      showSuccess(`${items.length} file(s) deleted`)
      exitSelectionMode()
    } catch (error) {
      console.error('Delete error:', error)
      showError('Failed to delete files')
    }
  })
}

// Utility methods
const getMediaIcon = (mediaType) => {
  const iconMap = {
    'Image': 'image',
    'Video': 'videocam',
    'PDF': 'picture_as_pdf',
    'Audio': 'audiotrack',
    'Document': 'description'
  }
  return iconMap[mediaType] || 'insert_drive_file'
}

const getMediaColor = (mediaType) => {
  const colorMap = {
    'Image': 'primary',
    'Video': 'negative',
    'PDF': 'red-8',
    'Audio': 'green-8',
    'Document': 'blue-8'
  }
  return colorMap[mediaType] || 'grey-8'
}

const formatFileSize = (bytes) => {
  if (!bytes) return 'N/A'
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(1024))
  return Math.round(bytes / Math.pow(1024, i) * 100) / 100 + ' ' + sizes[i]
}

const formatDate = (dateValue) => {
  if (!dateValue) return 'N/A'
  try {
    return date.formatDate(dateValue, 'MMM DD, YYYY HH:MM')
  // eslint-disable-next-line no-unused-vars
  } catch (error) {
    return 'Invalid'
  }
}

// Lifecycle
onMounted(async () => {
  galleryStore.setCurrentNode(props.nodeId)
  await loadGallery()
})

watch(() => props.nodeId, async (newNodeId) => {
  if (newNodeId) {
    exitSelectionMode()
    galleryStore.setCurrentNode(newNodeId)
    await loadGallery()
  }
})
</script>

<style lang="scss" scoped>
.gallery-view {
  display: flex;
  flex-direction: column;
  height: 100%;
  background-color: var(--q-background);
}

.view-title-bar {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid var(--q-border-color);
  gap: 8px;

  .title-content {
    display: flex;
    align-items: center;
    flex: 1;

    .title-text {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
      line-height: 1.2;
    }

    .subtitle-text {
      margin: 0;
      font-size: 11px;
      opacity: 0.7;
      line-height: 1.2;
    }
  }

  .title-actions {
    display: flex;
    gap: 4px;
  }
}

.media-tabs {
  display: flex;
  border-bottom: 2px solid var(--q-border-color);
  background-color: var(--q-background);
  position: sticky;
  top: 0;
  z-index: 10;
}

.media-tab {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border-bottom: 2px solid transparent;
  margin-bottom: -2px;
  gap: 4px;

  .tab-label {
    font-size: 11px;
    font-weight: 500;
    text-transform: uppercase;
  }

  &:hover {
    background-color: rgba(0, 0, 0, 0.05);
  }

  &--active {
    color: var(--q-primary);
    border-bottom-color: var(--q-primary);

    .tab-label {
      font-weight: 600;
    }
  }
}

.view-content {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  text-align: center;
  padding: 24px;
}

.gallery-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.timeline-group {
  .timeline-header {
    padding: 8px 0;
    margin-bottom: 12px;
    border-bottom: 1px solid var(--q-border-color);

    .timeline-text {
      font-size: 13px;
      font-weight: 600;
      color: var(--q-text-secondary);
      text-transform: uppercase;
      letter-spacing: 0.5px;
    }
  }
}

.media-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 8px;

  @media (max-width: 599px) {
    grid-template-columns: repeat(3, 1fr);
  }
}

.grid-item {
  position: relative;
  aspect-ratio: 1;
  overflow: hidden;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.2s ease;

  &:hover {
    transform: scale(1.02);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }

  &--selected {
    outline: 3px solid var(--q-primary);
    outline-offset: -3px;
  }

  .item-checkbox {
    position: absolute;
    top: 8px;
    left: 8px;
    z-index: 10;
    background: rgba(255, 255, 255, 0.9);
    border-radius: 4px;
  }

  .item-thumbnail {
    width: 100%;
    height: 100%;
  }

  .icon-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    position: relative;
  }

  .video-overlay {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    z-index: 2;
    opacity: 0.9;
    pointer-events: none;
  }

  .selection-overlay {
    position: absolute;
    top: 8px;
    right: 8px;
    z-index: 10;
    background: rgba(255, 255, 255, 0.9);
    border-radius: 50%;
  }
}

.media-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.list-item {
  transition: all 0.2s ease;
  cursor: pointer;

  &:hover {
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }

  &--selected {
    border-left: 3px solid var(--q-primary);
    background-color: rgba(var(--q-primary-rgb), 0.05);
  }

  .list-item-content {
    display: flex;
    align-items: center;
    padding: 12px !important;
    gap: 12px;
  }

  .list-item-icon {
    flex-shrink: 0;
  }

  .list-item-info {
    flex: 1;
    min-width: 0;

    .list-item-name {
      font-size: 14px;
      font-weight: 500;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .list-item-meta {
      font-size: 12px;
      color: var(--q-text-secondary);
      margin-top: 4px;
    }
  }

  .list-item-date {
    font-size: 11px;
    color: var(--q-text-secondary);
    flex-shrink: 0;
  }
}

.loading-more {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 16px;
}

// Dark mode
body.body--dark {
  .media-tab:hover {
    background-color: rgba(255, 255, 255, 0.05);
  }

  .grid-item {
    &:hover {
      box-shadow: 0 4px 12px rgba(255, 255, 255, 0.1);
    }
  }

  .list-item {
    &:hover {
      box-shadow: 0 2px 8px rgba(255, 255, 255, 0.1);
    }
  }
}

// Responsive
@media (max-width: 599px) {
  .media-tabs {
    .media-tab {
      padding: 10px 6px;

      .tab-label {
        font-size: 10px;
      }
    }
  }

  .media-grid {
    gap: 4px;
  }
}

/* Camera Sheet Dialog - Right Positioned */
.camera-sheet-dialog {
  :deep(.q-dialog__backdrop) {
    background: rgba(0, 0, 0, 0.4);
  }

  :deep(.q-dialog__inner) {
    padding: 0;
    align-items: flex-end;
    justify-content: flex-end;
  }
}

.camera-sheet-card {
  background: var(--q-background);
  border-radius: 12px 12px 0 0;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.15);
  width: 100%;
  max-width: 420px;
  margin: 0;
}

.camera-sheet-content {
  padding: 24px 16px 32px;
}

.camera-options-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12px;
  justify-items: center;
}

.camera-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px;
  border-radius: 8px;
  transition: all 0.2s ease;
  width: 100%;
  max-width: 70px;

  &:active {
    transform: scale(0.95);
  }

  &:hover {
    background-color: rgba(0, 0, 0, 0.05);
  }
}

.camera-option-icon {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.2s ease;

  .q-icon {
    color: white;
  }

  .camera-option:active & {
    transform: scale(0.9);
  }
}

.camera-icon-photo {
  background: #8B5CF6;
}

.camera-icon-video {
  background: #EC4899;
}

.camera-icon-audio {
  background: #10B981;
}

.camera-icon-pdf {
  background: #EF4444;
}

.camera-icon-upload {
  background: #3B82F6;
}

.camera-option-label {
  font-size: 12px;
  font-weight: 500;
  color: var(--q-text-color);
  text-align: center;
  line-height: 1.2;
}

/* Dark mode */
.body--dark {
  .camera-sheet-card {
    background: #1E1E1E;
    box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.4);
  }

  .camera-option:hover {
    background-color: rgba(255, 255, 255, 0.05);
  }

  .camera-option-label {
    color: rgba(255, 255, 255, 0.9);
  }
}

/* Mobile - Full width at bottom */
@media (max-width: $breakpoint-xs-max) {
  .camera-sheet-card {
    max-width: 100%;
    border-radius: 16px 16px 0 0;
  }

  .camera-sheet-content {
    padding: 28px 20px 36px;
  }

  .camera-options-grid {
    gap: 16px;
  }

  .camera-option {
    max-width: none;
  }

  .camera-option-icon {
    width: 60px;
    height: 60px;

    .q-icon {
      font-size: 30px;
    }
  }

  .camera-option-label {
    font-size: 13px;
  }
}

/* Desktop - Right-aligned within drawer */
@media (min-width: $breakpoint-sm-min) {
  .camera-sheet-dialog {
    :deep(.q-dialog__inner) {
      padding-right: 0;
      padding-bottom: 0;
    }
  }

  .camera-sheet-card {
    border-radius: 12px 0 0 0;
  }
}
</style>
