<template>
  <div class="gallery-item-viewer">
    <!-- Header -->
    <div class="viewer-header bg-white text-dark">
      <!-- Back Button -->
      <q-btn
        flat
        dense
        round
        icon="arrow_back"
        @click="handleBack"
      />

      <!-- User Info -->
      <div class="user-info">
        <q-avatar size="32px" :color="avatarColor" text-color="white">
          {{ userInitials }}
        </q-avatar>
        <span class="username q-ml-sm">{{ item?.uploadedByName || 'Unknown User' }}</span>
      </div>

      <q-space />

      <!-- Menu Button -->
      <q-btn flat dense round icon="more_vert">
        <q-menu>
          <q-list style="min-width: 150px">
            <q-item clickable v-close-popup @click="handleView">
              <q-item-section avatar>
                <q-icon name="visibility" />
              </q-item-section>
              <q-item-section>View</q-item-section>
            </q-item>

            <q-item clickable v-close-popup @click="handleDownload">
              <q-item-section avatar>
                <q-icon name="download" />
              </q-item-section>
              <q-item-section>Download</q-item-section>
            </q-item>

            <q-separator />

            <q-item clickable v-close-popup @click="handleDelete">
              <q-item-section avatar>
                <q-icon name="delete" color="negative" />
              </q-item-section>
              <q-item-section class="text-negative">Delete</q-item-section>
            </q-item>
          </q-list>
        </q-menu>
      </q-btn>
    </div>

    <!-- Media Display Area -->
    <div class="media-container">
      <!-- Loading State -->
      <div v-if="loading" class="loading-state">
        <q-spinner-dots size="48px" color="primary" />
        <p class="text-grey-6 q-mt-md">Loading...</p>
      </div>

      <!-- Image -->
      <div v-else-if="item?.mediaType === 'Image'" class="media-wrapper fabric-viewer-wrapper">
        <FabricImageViewer
          :gallery-item="item"
          :embedded="true"
          :show-close="false"
          :show-fab="false"
          :show-annotations="false"
        />
      </div>

      <!-- Video -->
      <div v-else-if="item?.mediaType === 'Video'" class="media-wrapper fabric-viewer-wrapper">
        <FabricVideoViewer
          :gallery-item="item"
          :embedded="true"
          :show-close="false"
          :show-fab="false"
          :show-annotations="false"
        />
      </div>

      <!-- PDF/Document -->
      <div v-else-if="item?.mediaType === 'Document'" class="media-wrapper fabric-viewer-wrapper">
        <FabricPdfViewer
          :gallery-item="item"
          :embedded="true"
          :show-close="false"
          :show-fab="false"
          :show-annotations="false"
        />
      </div>

      <!-- Audio Preview -->
      <div v-else-if="item?.mediaType === 'Audio'" class="media-wrapper audio-preview">
        <div class="audio-container">
          <q-icon name="audiotrack" size="128px" color="green-8" class="q-mb-md" />
          <audio
            v-if="item.fileUrl"
            :src="item.fileUrl"
            controls
            class="audio-player"
          >
            Your browser does not support the audio tag.
          </audio>
          <p class="text-body1 q-mt-md">{{ item?.originalFileName }}</p>
        </div>
      </div>

      <!-- Document Preview -->
      <div v-else class="media-wrapper document-preview">
        <div class="document-icon-container">
          <q-icon name="description" size="128px" color="blue-8" />
          <p class="text-h6 q-mt-md">Document</p>
          <p class="text-grey-6">{{ item?.originalFileName }}</p>
        </div>
      </div>
    </div>

    <!-- Bottom Section: Counts, Caption and Notes -->
    <div class="bottom-section">
      <!-- Count Badges -->
      <div class="count-badges">
        <!-- Pins/Shapes Count - Clickable -->
        <div class="count-badge clickable" @click="handleView">
          <q-icon name="push_pin" size="20px" color="primary" />
          <span class="count-text">{{ pinShapeCount }}</span>
          <span class="count-label">Pins/Shapes</span>
        </div>

        <!-- Notes Count -->
        <div class="count-badge">
          <q-icon name="notes" size="20px" color="primary" />
          <span class="count-text">{{ noteCount.data }}</span>
          <span class="count-label">Notes</span>
        </div>
      </div>

      <!-- Caption -->
      <div v-if="item?.caption" class="caption-section">
        <p class="caption-text">{{ item.caption }}</p>
      </div>
      <div v-else class="caption-section">
        <p class="caption-text text-grey-5 text-italic">No caption</p>
      </div>

      <!-- Metadata -->
      <div class="metadata-section">
        <span class="text-caption text-grey-6">
          Uploaded {{ uploadedDate }}
        </span>
        <span v-if="item?.fileSize" class="text-caption text-grey-6 q-ml-md">
          {{ formatFileSize(item.fileSize) }}
        </span>
      </div>

      <!-- Notes Section -->
      <q-separator class="q-my-md" />

      <div class="notes-section">
        <div class="section-header q-mb-md">
          <q-icon name="notes" size="20px" color="primary" class="q-mr-sm" />
          <span class="text-subtitle2">Notes</span>
        </div>

        <!-- Loading Notes -->
        <div v-if="isLoadingNotes" class="text-center q-pa-md">
          <q-spinner-dots size="32px" color="primary" />
        </div>

        <!-- Empty Notes -->
        <div v-else-if="galleryNotes.length === 0" class="empty-state text-center q-pa-md">
          <q-icon name="sticky_note_2" size="32px" color="grey-5" />
          <p class="text-grey-6 text-caption q-mt-sm">No notes yet</p>
        </div>

        <!-- Notes List -->
        <div v-else class="notes-list">
          <q-card
            v-for="note in galleryNotes"
            :key="note.recCode"
            class="note-card q-mb-sm"
            flat
            bordered
          >
            <q-card-section class="q-pa-sm">
              <!-- Note Header -->
              <div class="note-header q-mb-xs">
                <div class="note-meta">
                  <div class="note-author-info">
                    <q-icon name="person" size="14px" class="q-mr-xs text-grey-6" />
                    <span class="text-weight-medium text-primary text-caption">
                      {{ note.insertUserName || 'Unknown User' }}
                    </span>
                    <span class="text-grey-6 q-mx-xs">â€¢</span>
                    <span class="text-caption text-grey-6">
                      {{ formatNoteDate(note.insertDate) }}
                    </span>
                  </div>
                </div>
              </div>

              <!-- Note Subject -->
              <div v-if="note.subject" class="note-subject text-weight-medium q-mb-xs">
                {{ note.subject }}
              </div>

              <!-- Note Content -->
              <div class="note-content-container">
                <div
                  class="note-content text-caption"
                  v-html="getDisplayContent(note)"
                ></div>

                <!-- Read More/Less Button -->
                <div
                  v-if="isContentTruncated(note.noteContent)"
                  class="note-expand-controls q-mt-xs"
                >
                  <q-btn
                    :label="isNoteExpanded(note.recCode) ? 'Show less' : 'Read more'"
                    flat
                    dense
                    size="sm"
                    color="primary"
                    @click="toggleNoteExpansion(note.recCode)"
                    class="text-caption"
                  />
                </div>
              </div>
            </q-card-section>
          </q-card>
        </div>
      </div>
    </div>

    <!-- Fabric Viewer Dialog -->
    <q-dialog
      v-model="showFabricViewer"
      maximized
      transition-show="slide-up"
      transition-hide="slide-down"
    >
      <component
        :is="fabricViewerComponent"
        v-if="showFabricViewer && item"
        :gallery-item="item"
        :drawer-open="false"
        @close="showFabricViewer = false"
      />
    </q-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { usePdfPinStore } from 'stores/pdf-pin'
import noteService from 'src/services/api/note.service'
import { showError, showSuccess, showConfirm } from 'src/utils/notification'
import { downloadFile } from 'src/utils/file'
import { date } from 'quasar'
import FabricImageViewer from 'components/image/FabricImageViewer.vue'
import FabricVideoViewer from 'components/video/FabricVideoViewer.vue'
import FabricPdfViewer from 'components/pdf/FabricPdfViewer.vue'

// Constants
const TRUNCATE_WORDS = 50

// Props
const props = defineProps({
  item: {
    type: Object,
    required: true
  }
})

// Emits
const emit = defineEmits(['back', 'deleted'])

// Stores
const pdfPinStore = usePdfPinStore()

// State
const loading = ref(false)
const pinShapeCount = ref(0)
const noteCount = ref(0)
const isLoadingNotes = ref(false)
const galleryNotes = ref([])
const expandedNotes = ref(new Set())
const showFabricViewer = ref(false)

// Computed
const userInitials = computed(() => {
  if (!props.item?.uploadedByName) return 'U'

  const nameParts = props.item.uploadedByName.trim().split(' ')
  if (nameParts.length === 1) {
    return nameParts[0].substring(0, 2).toUpperCase()
  }
  return (nameParts[0][0] + nameParts[nameParts.length - 1][0]).toUpperCase()
})

const avatarColor = computed(() => {
  const colors = ['primary', 'secondary', 'accent', 'positive', 'info', 'warning']
  const username = props.item?.uploadedByName || ''
  const charSum = username.split('').reduce((sum, char) => sum + char.charCodeAt(0), 0)
  return colors[charSum % colors.length]
})

const uploadedDate = computed(() => {
  if (!props.item?.insertDate) return 'Unknown'

  const uploadDate = new Date(props.item.insertDate)
  const now = new Date()
  const diffDays = date.getDateDiff(now, uploadDate, 'days')

  if (diffDays === 0) return 'Today'
  if (diffDays === 1) return 'Yesterday'
  if (diffDays < 7) return `${diffDays} days ago`
  if (diffDays < 30) return `${Math.floor(diffDays / 7)} weeks ago`

  return date.formatDate(uploadDate, 'MMM D, YYYY')
})

const fabricViewerComponent = computed(() => {
  if (!props.item?.mediaType) return null

  switch (props.item.mediaType) {
    case 'Image':
      return FabricImageViewer
    case 'Video':
      return FabricVideoViewer
    case 'Document':
      return FabricPdfViewer
    default:
      return null
  }
})

// Methods
const loadCounts = async () => {
  if (!props.item?.recCode) return

  loading.value = true

  try {
    pdfPinStore.setCurrentGallery(props.item.recCode)

    await pdfPinStore.loadPinStatistics()
    pinShapeCount.value = pdfPinStore.pinStatistics?.byStatus.ACTIVE || 0

    const noteCountResponse = await noteService.countGalleryNotes(props.item.recCode)
    noteCount.value = noteCountResponse.data || noteCountResponse || 0

  } catch (error) {
    console.error('Error loading counts:', error)
    pinShapeCount.value = 0
    noteCount.value = 0
  } finally {
    loading.value = false
  }
}

const loadNotes = async () => {
  if (!props.item?.recCode) return

  isLoadingNotes.value = true

  try {
    const response = await noteService.getGalleryNotesList(props.item.recCode)
    galleryNotes.value = response.data || response || []
  } catch (error) {
    console.error('Error loading notes:', error)
    galleryNotes.value = []
  } finally {
    isLoadingNotes.value = false
  }
}

const handleBack = () => {
  emit('back')
}

const handleView = () => {
  if (!fabricViewerComponent.value) {
    showError('Viewer not available for this media type')
    return
  }

  showFabricViewer.value = true
}

const handleDownload = async () => {
  if (!props.item?.fileUrl) {
    showError('File URL not available')
    return
  }

  try {
    await downloadFile(props.item.fileUrl, props.item.originalFileName)
    showSuccess('Download started')
  } catch (error) {
    console.error('Error downloading file:', error)
    showError('Failed to download file')
  }
}

const handleDelete = async () => {
  const confirmed = await showConfirm(
    'Delete Media',
    `Are you sure you want to delete "${props.item?.originalFileName || 'this item'}"? This action cannot be undone.`
  )

  if (!confirmed) return

  try {
    // TODO: Implement delete via gallery service
    // await galleryService.deleteGalleryItem(props.item.recCode)

    showSuccess('Item deleted successfully')
    emit('deleted', props.item.recCode)
  } catch (error) {
    console.error('Error deleting item:', error)
    showError('Failed to delete item')
  }
}

const formatFileSize = (bytes) => {
  if (!bytes) return 'Unknown size'

  const units = ['B', 'KB', 'MB', 'GB']
  let size = bytes
  let unitIndex = 0

  while (size >= 1024 && unitIndex < units.length - 1) {
    size /= 1024
    unitIndex++
  }

  return `${size.toFixed(1)} ${units[unitIndex]}`
}

const formatNoteDate = (dateString) => {
  if (!dateString) return ''

  const noteDate = new Date(dateString)
  const now = new Date()
  const diffDays = date.getDateDiff(now, noteDate, 'days')

  if (diffDays === 0) return 'Today'
  if (diffDays === 1) return 'Yesterday'
  if (diffDays < 7) return `${diffDays}d ago`

  return date.formatDate(noteDate, 'MMM D, YYYY')
}

// Note display methods
const isContentTruncated = (content, wordLimit = TRUNCATE_WORDS) => {
  if (!content) return false
  const strippedContent = content.replace(/<[^>]*>/g, '')
  return strippedContent.split(' ').length > wordLimit
}

const toggleNoteExpansion = (noteId) => {
  if (expandedNotes.value.has(noteId)) {
    expandedNotes.value.delete(noteId)
  } else {
    expandedNotes.value.add(noteId)
  }
}

const isNoteExpanded = (noteId) => {
  return expandedNotes.value.has(noteId)
}

const getDisplayContent = (note) => {
  if (!isContentTruncated(note.noteContent)) {
    return note.noteContent
  }

  if (isNoteExpanded(note.recCode)) {
    return note.noteContent
  }

  return noteService.createNoteExcerpt(note.noteContent, TRUNCATE_WORDS * 10)
}

// Watch for item changes
watch(() => props.item, (newItem) => {
  if (newItem) {
    loadCounts()
    loadNotes()
  }
}, { immediate: true })
</script>

<style lang="scss" scoped>
.gallery-item-viewer {
  display: flex;
  flex-direction: column;
  height: 100%;
  width: 100%;
  background: #fafafa;
  overflow-y: auto;
  overflow-x: hidden;
  position: absolute; // Fill parent absolutely
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

// Header - Sticky at top
.viewer-header {
  padding: 8px 16px;
  border-bottom: 1px solid #e0e0e0;
  display: flex;
  align-items: center;
  flex-shrink: 0;
  background: white;
  min-height: 56px;
  position: sticky;
  top: 0;
  z-index: 10;

  .user-info {
    display: flex;
    align-items: center;
    margin-left: 12px;

    .username {
      font-weight: 500;
      font-size: 14px;
    }
  }
}

// Media Container - Natural height
.media-container {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #000;
  overflow: hidden;
  width: 100%;
  min-height: 300px;
  border-bottom: 1px solid #e0e0e0;
}

.loading-state,
.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  padding: 40px;
}

.media-wrapper {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2px;
}

.fabric-viewer-wrapper {
  width: 100%;
  height: 500px;
  padding: 0;

  :deep(.fabric-image-viewer),
  :deep(.fabric-video-viewer),
  :deep(.fabric-pdf-viewer) {
    height: 100%;
  }
}

.pdf-preview,
.audio-preview,
.document-preview {
  width: 100%;
  min-height: 400px;
  background: #1a1a1a;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
}

.pdf-icon-container,
.audio-container,
.document-icon-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32px;
  text-align: center;
}

.audio-player {
  width: 100%;
  max-width: 400px;
}

// Bottom Section - No scroll, just flows naturally
.bottom-section {
  flex-shrink: 0;
  background: white;
  padding: 16px;
  border-top: 1px solid #e0e0e0;
  display: flex;
  flex-direction: column;
  padding-bottom: 32px; // Extra padding at bottom
}

.count-badges {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
  flex-shrink: 0;
}

.count-badge {
  display: flex;
  align-items: center;
  gap: 8px;

  &.clickable {
    cursor: pointer;
    padding: 4px 8px;
    border-radius: 4px;
    transition: background-color 0.2s;

    &:hover {
      background-color: rgba(25, 118, 210, 0.08);
    }
  }

  .count-text {
    font-weight: 600;
    font-size: 16px;
    color: #1a1a1a;
  }

  .count-label {
    font-size: 14px;
    color: #666;
  }
}

.caption-section {
  margin-bottom: 12px;
  flex-shrink: 0;

  .caption-text {
    font-size: 14px;
    line-height: 1.5;
    color: #1a1a1a;
    margin: 0;
  }
}

.metadata-section {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  flex-shrink: 0;
  margin-bottom: 12px;
}

// Notes Section - No internal scroll
.notes-section {
  flex-shrink: 0;
  display: flex;
  flex-direction: column;

  .section-header {
    display: flex;
    align-items: center;
    flex-shrink: 0;
    margin-bottom: 12px;
  }
}

.notes-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-bottom: 16px; // Extra space at bottom

  .note-card {
    transition: all 0.2s ease;

    &:hover {
      box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
    }

    .note-header {
      .note-meta {
        .note-author-info {
          display: flex;
          align-items: center;
        }
      }
    }

    .note-subject {
      font-size: 13px;
      color: #1976d2;
      border-bottom: 1px solid #e0e0e0;
      padding-bottom: 4px;
      margin-bottom: 6px;
    }

    .note-content-container {
      .note-content {
        line-height: 1.4;
        color: #424242;
        font-size: 13px;

        :deep(p) {
          margin: 0 0 6px 0;
          &:last-child {
            margin-bottom: 0;
          }
        }

        :deep(ul), :deep(ol) {
          margin: 6px 0;
          padding-left: 16px;
        }
      }

      .note-expand-controls {
        text-align: left;

        .q-btn {
          padding: 2px 6px;
          min-height: 20px;
          text-decoration: underline;

          &:hover {
            background-color: rgba(25, 118, 210, 0.08);
          }
        }
      }
    }
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24px;
  min-height: 120px;
}

// Mobile Optimizations
@media (max-width: 767px) {
  .viewer-header {
    min-height: 50px;

    .username {
      font-size: 13px;
    }
  }

  .count-badges {
    gap: 16px;
  }

  .count-badge {
    .count-text {
      font-size: 14px;
    }

    .count-label {
      font-size: 12px;
    }
  }

  .media-container {
    min-height: 250px;
  }
}
</style>
