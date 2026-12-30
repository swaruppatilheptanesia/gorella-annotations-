<template>
  <q-dialog
    :model-value="modelValue"
    @update:model-value="handleDialogUpdate"
    maximized
    transition-show="fade"
    transition-hide="fade"
    class="media-viewer-dialog"
  >
    <q-card class="media-viewer-card">
      <!-- Header -->
      <div class="viewer-header" v-if="!isImage && !isPdf && !isVideo">
        <div class="header-content">
          <div class="header-left">
            <q-icon
              :name="getMediaIcon()"
              size="md"
              class="q-mr-md"
            />
            <div>
              <div class="text-h6">{{ props.item?.caption || props.item?.originalFileName || 'Media Viewer' }}</div>
              <div class="text-subtitle2 text-grey-4">
                {{ formatFileSize(props.item?.fileSize) }} •
                {{ formatDate(props.item?.insertDate) }}
                <span v-if="isVideo && videoDuration">
                  • {{ formatTime(videoDuration) }}
                </span>
                <span v-if="isPdf && totalPages">
                  • {{ totalPages }} pages
                </span>
              </div>
            </div>
          </div>

          <div class="header-right">
            <q-btn
              icon="edit"
              flat
              round
              @click="handleEdit"
              v-if="canEdit"
            >
              <q-tooltip>Edit</q-tooltip>
            </q-btn>

            <q-btn
              icon="download"
              flat
              round
              @click="handleDownload"
            >
              <q-tooltip>Download</q-tooltip>
            </q-btn>

            <q-btn
              icon="delete"
              flat
              round
              @click="handleDelete"
              v-if="canDelete"
            >
              <q-tooltip>Delete</q-tooltip>
            </q-btn>

            <q-btn
              icon="close"
              flat
              round
              @click="handleClose"
            >
              <q-tooltip>Close</q-tooltip>
            </q-btn>
          </div>
        </div>
      </div>

      <!-- Media Content -->
      <!-- Media Content -->
      <div class="viewer-content">
        <!-- New Layout Container: Media Left, Flags Sidebar Right -->
        <div class="viewer-layout">
          <!-- Media Section (Left) -->
          <div class="media-section">
            <!-- Image Viewer with Fabric Pin Editor -->
            <div
              v-if="isImage"
              class="media-container image-container"
              ref="imageContainer"
            >
              <FabricImageViewer
                :gallery-item="processedItem"
                :project-users="projectUsers"
                class="image-pin-viewer"
              />
            </div>

            <!-- Video Viewer -->
            <div
              v-else-if="isVideo"
              class="media-container video-container"
            >
              <FabricVideoViewer
                :gallery-item="processedItem"
                :project-users="projectUsers"
                :temp-pins="processedItem?.tempPins || []"
                :temp-shapes="processedItem?.tempShapes || []"
                class="video-pin-viewer"
                @close="handleClose"
              />
            </div>

            <!-- Audio Viewer -->
            <div
              v-else-if="isAudio"
              class="media-container audio-container"
            >
              <div class="audio-player">
                <q-icon name="audiotrack" size="4em" class="audio-icon" />
                <audio
                  :src="mediaUrl"
                  controls
                  class="audio-element"
                />
              </div>
            </div>

            <!-- PDF Viewer -->
            <div
              v-else-if="isPdf"
              class="media-container pdf-container"
              ref="pdfContainer"
            >
              <div v-if="isPdf && !props.item?.isTemporary" class="pdf-viewer-section">
                <div v-if="loading" class="pdf-loading text-center q-pa-lg">
                  <q-spinner color="primary" size="3em" />
                  <div class="q-mt-md">Loading PDF...</div>
                </div>

                <div v-else-if="pdfError" class="pdf-error text-center q-pa-lg">
                  <q-icon name="error" color="negative" size="3em" />
                  <div class="q-mt-md text-negative">{{ pdfError }}</div>
                </div>

                <FabricPdfViewer
                  v-else
                  :gallery-item="processedItem"
                  :project-users="projectUsers"
                  class="pdf-pin-viewer"
                />
              </div>
              <div v-if="isPdf && props.item?.isTemporary" class="fabric-pdf-container">
                <FabricPdfViewer
                  :gallery-item="props.item"
                  :project-users="projectUsers"
                  @pdf-saved="handlePdfSaved"
                  @close="handleClose"
                />
              </div>
            </div>

            <!-- Unsupported File Type -->
            <div
              v-else
              class="media-container unsupported-container"
            >
              <div class="unsupported-content">
                <q-icon name="description" size="4em" class="text-grey-6" />
                <div class="q-mt-md text-grey-6">Preview not available</div>
                <q-btn
                  color="primary"
                  outline
                  @click="handleDownload"
                  class="q-mt-md"
                >
                  Download File
                </q-btn>
              </div>
            </div>
          </div>

          <!-- Flags Sidebar (Right) - Only if flags exist -->
          <div v-if="flags.length > 0" class="flags-sidebar">
            <div class="flags-header">
              <q-icon name="flag" class="q-mr-sm" />
              <span>Flags ({{ flags.length }})</span>
            </div>

            <div class="flags-list">
              <div
                v-for="flag in flags"
                :key="flag.id"
                class="flag-item"
                @click="openFlagNotes(flag)"
              >
                <q-icon
                  :name="'flag'"
                  :color="getFlagColor(flag.type)"
                  size="16px"
                  class="flag-item-icon"
                />

                <div class="flag-item-content">
                  <div class="flag-item-title">{{ formatFlagType(flag.type) }} Flag</div>
                  <!-- <div v-if="flag.note" class="flag-item-note">{{ flag.note }}</div> -->
                  <div class="flag-item-meta">
                    <span v-if="flag.timestamp !== undefined && isVideo">
                      Time: {{ formatTime(flag.timestamp) }}
                    </span>
                    <span v-if="flag.page && isPdf">
                      Page: {{ flag.page }}
                    </span>
                    <span v-if="flag.createdBy" class="flag-date">
                      By: {{ getUserDisplayName(flag.createdBy) }}
                    </span>
                  </div>
                </div>

                <q-btn
                  icon="notes"
                  flat
                  round
                  dense
                  size="sm"
                  @click.stop="openFlagNotes(flag)"
                  class="flag-item-action"
                >
                  <q-tooltip>View Notes</q-tooltip>
                </q-btn>
                <q-btn
                  icon="delete"
                  flat
                  round
                  dense
                  size="sm"
                  color="red-5"
                  @click.stop="deleteFlag(flag)"
                  class="flag-item-action"
                >
                  <q-tooltip>Delete Flag</q-tooltip>
                </q-btn>
              </div>
            </div>
          </div>
        </div>
      </div>
    </q-card>
    <!-- Flag Notes Modal with NoteEditor -->
    <!-- Flag Notes Modal with NoteEditor - ONLY THIS ONE -->
    <q-dialog v-model="showFlagNotesModal" persistent maximized>
      <q-card>
        <q-card-section class="row items-center q-pb-none">
          <div class="text-h6">
            {{ formatFlagType(selectedFlag?.type) }} Pin Notes
          </div>
          <q-space />
          <q-btn icon="close" flat round dense @click="closeFlagNotes" />
        </q-card-section>

        <q-separator />

        <q-card-section class="q-pt-md" style="max-height: 80vh; overflow-y: auto;">
          <div class="text-subtitle2 text-grey-7 q-mb-md">
            <span v-if="isVideo && selectedFlag?.timestamp !== undefined">
              At {{ formatTime(selectedFlag.timestamp) }}
            </span>
            <span v-else-if="isPdf && selectedFlag?.page">
              Page {{ selectedFlag.page }}
            </span>
            <span v-else>Pin Note</span>
            <span class="q-ml-sm" v-if="flagNotes.length > 0">
              ({{ flagNotes.length }} existing notes)
            </span>
          </div>

          <!-- Loading State -->
          <div v-if="isLoadingFlagNotes" class="text-center q-pa-lg">
            <q-spinner color="primary" size="3em" />
            <div class="q-mt-md">Loading notes...</div>
          </div>

          <!-- Content when not loading -->
          <div v-else>
            <!-- Existing Notes List -->
            <div v-if="flagNotes.length > 0" class="existing-notes q-mb-lg">
              <div class="text-subtitle1 text-weight-bold q-mb-md">Existing Notes ({{ flagNotes.length }}):</div>
              <q-list bordered separator class="rounded-borders">
                <q-item v-for="note in flagNotes" :key="note.recCode" class="note-item q-pa-md">
                  <q-item-section>
                    <q-item-label class="text-weight-medium text-h6">
                      {{ note.subject || 'Untitled Note' }}
                    </q-item-label>
                    <q-item-label caption class="text-grey-7 q-mt-xs">
                      By {{ note.insertUserName || 'Unknown' }} •
                      {{ formatNoteDate(note.insertDate) }}
                    </q-item-label>
                    <q-item-label class="q-mt-md">
                      <div v-html="note.noteContent"></div>
                    </q-item-label>
                    <q-item-label v-if="note.mentions && note.mentions.length > 0" caption class="q-mt-sm">
                      <div class="row q-gutter-xs">
                        <q-chip
                          v-for="mention in note.mentions"
                          :key="mention.recCode"
                          size="sm"
                          color="primary"
                          text-color="white"
                          icon="alternate_email"
                        >
                          {{ mention.name }}
                        </q-chip>
                      </div>
                    </q-item-label>
                  </q-item-section>
                  <q-item-section side top>
                    <div class="column q-gutter-xs">
                      <q-btn
                        v-if="canEditNote(note)"
                        icon="edit"
                        flat
                        round
                        dense
                        size="sm"
                        color="primary"
                        @click="editNote(note)"
                      >
                        <q-tooltip>Edit Note</q-tooltip>
                      </q-btn>
                      <q-btn
                        v-if="canDeleteNote(note)"
                        icon="delete"
                        flat
                        round
                        dense
                        size="sm"
                        color="negative"
                        @click="deleteNoteConfirm(note)"
                      >
                        <q-tooltip>Delete Note</q-tooltip>
                      </q-btn>
                    </div>
                  </q-item-section>
                </q-item>
              </q-list>
            </div>

            <!-- No Notes Message -->
            <div v-else class="text-center q-pa-lg">
              <q-icon name="note_alt" size="3em" color="grey-5" />
              <div class="q-mt-sm text-grey-6">No notes for this pin yet</div>
            </div>

            <!-- Add New Note Section -->
            <div class="new-note-section q-mt-lg">
              <div class="text-subtitle1 text-weight-bold q-mb-md">
                {{ editingNote ? 'Edit Note:' : 'Add New Note:' }}
              </div>
              <q-card flat bordered class="q-pa-md">
                <NoteEditor
                  v-model="newNoteData"
                  :users="projectUsers"
                  :existing-note="editingNote"
                  @save-note="handleSaveNewNote"
                  @cancel-note="closeFlagNotes"
                />
              </q-card>
            </div>
          </div>
        </q-card-section>
      </q-card>
    </q-dialog>
  </q-dialog>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { GALLERY_MEDIA_TYPES } from 'src/utils/file'
import { showSuccess, showConfirm, showError } from 'src/utils/notification'
import NoteEditor from './NoteEditorOld.vue'
import noteService from 'src/services/api/note.service'
import { getCurrentUserId } from 'src/utils/auth'
import galleryService from 'src/services/api/gallery.service'
import FabricImageViewer from 'src/components/image/FabricImageViewer.vue'
import FabricPdfViewer from 'src/components/pdf/FabricPdfViewer.vue' // ADD THIS
import FabricVideoViewer from 'src/components/video/FabricVideoViewer.vue'

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  item: {
    type: Object,
    default: null
  },
  projectUsers: {
    type: Array,
    default: () => []
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'edit', 'delete', 'download', 'flag-updated'])

// eslint-disable-next-line no-unused-vars
const components = {
  NoteEditor,
  FabricPdfViewer,
  FabricImageViewer,
  FabricVideoViewer
}

// Refs
const imageContainer = ref(null)
const videoContainer = ref(null)
const videoElement = ref(null)
const timelineWrapper = ref(null)
const pdfContainer = ref(null)

// State
const isOpen = ref(false)
const flags = ref([])

// NEW: Enhanced flag notes data (ADDED - no existing functionality removed)
// Replace existing flag notes state with:
const flagNotes = ref([])
const showFlagNotesModal = ref(false)
const selectedFlag = ref(null)
const isLoadingFlagNotes = ref(false)
const newNoteData = ref({
  subject: '',
  noteContent: '',
  mentions: [],
  noteType: 'General',
  isImportant: false,
  isPrivate: false
})
const editingNote = ref(null)

// Video state
const videoDuration = ref(0)
const currentTime = ref(0)
const playbackProgress = ref(0)
const isVideoPlaying = ref(false)

// Computed
const mediaUrl = computed(() => {
  return props.item?.fileUrl || props.item?.downloadUrl || null
})

const isImage = computed(() => {
  return props.item?.mediaType === GALLERY_MEDIA_TYPES.IMAGE
})

const isVideo = computed(() => {
  return props.item?.mediaType === GALLERY_MEDIA_TYPES.VIDEO
})

const isAudio = computed(() => {
  return props.item?.mediaType === GALLERY_MEDIA_TYPES.AUDIO
})

const isPdf = computed(() => {
  return props.item?.mediaType === GALLERY_MEDIA_TYPES.PDF ||
         props.item?.originalFileName?.toLowerCase().endsWith('.pdf') ||
         props.item?.mimeType === 'application/pdf'
})

const canEdit = computed(() => {
  // Add your edit permission logic here
  return true
})

const canDelete = computed(() => {
  // Add your delete permission logic here
  return true
})

const processedItem = computed(() => {
  if (!props.item) return null

  // For temporary images, ensure URLs are preserved
  if (props.item.isTemporary) {
    return {
      ...props.item,
      fileUrl: props.item.fileUrl, // Keep the dataUrl as-is
      downloadUrl: props.item.downloadUrl || props.item.fileUrl
    }
  }

  // For saved images, use the computed mediaUrl or original URLs
  return {
    ...props.item,
    fileUrl: mediaUrl.value || props.item.fileUrl,
    downloadUrl: mediaUrl.value || props.item.downloadUrl
  }
})

// NEW: Load notes by flagId function (ADDED - preserves all existing)
const loadFlagNotes = async (flagId) => {
  if (!flagId || !props.item?.nodeId) return

  isLoadingFlagNotes.value = true
  try {
    const response = await noteService.getNodeNotes(props.item.nodeId)

    if (response.success && response.data) {
      const allNotes = response.data.content || response.data
      // Filter notes by flagId
      flagNotes.value = Array.isArray(allNotes)
        ? allNotes.filter(note => note.flagId === flagId)
        : []
    } else {
      flagNotes.value = []
    }
  } catch (error) {
    console.error('Failed to load flag notes:', error)
    flagNotes.value = []
    showError('Failed to load notes')
  } finally {
    isLoadingFlagNotes.value = false
  }
}

// Methods (ALL EXISTING PRESERVED)
const handlePdfSaved = async () => {
  // Refresh gallery after PDF is saved
  emit('flag-updated')
  showSuccess('PDF saved successfully')
  handleClose()
}

const handleClose = () => {
  emit('update:modelValue', false)
  emit('close')
}

const handleDialogUpdate = (value) => {
  emit('update:modelValue', value)
}

const loadFlags = () => {
  console.log('Loading flags for item:', props.item?.id)

  if (props.item?.metadata?.flags) {
    // Ensure flags is an array
    flags.value = Array.isArray(props.item.metadata.flags) ? props.item.metadata.flags : []
    console.log('MediaViewer flags loaded:', flags.value.length, flags.value)
  } else {
    flags.value = []
    console.log('No flags found in item metadata')
  }
}

const getMediaIcon = () => {
  if (isImage.value) return 'image'
  if (isVideo.value) return 'videocam'
  if (isAudio.value) return 'audiotrack'
  if (isPdf.value) return 'picture_as_pdf'
  return 'description'
}

const formatFileSize = (bytes) => {
  if (!bytes || bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const formatFlagType = (type) => {
  return type?.charAt(0).toUpperCase() + type?.slice(1) || 'Unknown'
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('en-GB', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric'
  })
}

// const getFlagIcon = (type) => {
//   const icons = {
//     issue: 'error',
//     progress: 'check_circle',
//     concern: 'warning',
//     note: 'note',
//     defect: 'bug_report',
//     rework: 'refresh'
//   }
//   return icons[type] || 'flag'
// }

const getFlagColor = (flagType) => {
  const colorMap = {
    'red': 'red',
    'yellow': 'amber',
    'green': 'green',
    'grey': 'grey'
  }
  return colorMap[flagType] || 'grey'
}

const deleteFlag = async (flagToDelete) => {
  try {
    console.log('Deleting flag:', flagToDelete)
    console.log('Flag to delete ID:', flagToDelete.id, 'FlagId:', flagToDelete.flagId)
    console.log('Current flags before deletion:', flags.value.length)
    console.log('All current flags:', flags.value.map(f => ({ id: f.id, flagId: f.flagId, type: f.type })))

    if (!props.item?.metadata) {
      console.error('No metadata found on item')
      showError('Unable to delete flag: No metadata found')
      return
    }

    // Create updated metadata by removing the flag with matching flagId
    const updatedMetadata = { ...props.item.metadata }

    if (updatedMetadata.flags && Array.isArray(updatedMetadata.flags)) {
      console.log('Original metadata flags:', updatedMetadata.flags.length)
      console.log('Metadata flags details:', updatedMetadata.flags.map(f => ({ id: f.id, flagId: f.flagId, type: f.type })))

      // More robust flag identification - check multiple possible ID fields
      const flagToDeleteId = flagToDelete.id || flagToDelete.flagId

      // Remove the flag by filtering out the one with matching identifier
      const filteredMetadataFlags = updatedMetadata.flags.filter(flag => {
        const flagId = flag.id || flag.flagId
        const shouldKeep = flagId !== flagToDeleteId
        console.log(`Flag ${flagId}: ${shouldKeep ? 'KEEP' : 'DELETE'}`)
        return shouldKeep
      })

      updatedMetadata.flags = filteredMetadataFlags

      console.log('Filtered metadata flags:', filteredMetadataFlags.length)
      console.log('Metadata after filtering:', filteredMetadataFlags.map(f => ({ id: f.id, flagId: f.flagId, type: f.type })))

      // Call the API to update metadata
      await galleryService.updateMediaMetadata(props.item.recCode, updatedMetadata)

      // Update local flags array using the same logic
        const filteredLocalFlags = flags.value.filter(flag => {
          const flagId = flag.id || flag.flagId
          const shouldKeep = flagId !== flagToDeleteId
          console.log(`Local flag ${flagId}: ${shouldKeep ? 'KEEP' : 'DELETE'}`)
          return shouldKeep
        })

        console.log('Filtered local flags:', filteredLocalFlags.length)
        console.log('Local flags after filtering:', filteredLocalFlags.map(f => ({ id: f.id, flagId: f.flagId, type: f.type })))

        // Update the reactive array
        flags.value = [...filteredLocalFlags]

        console.log('Final flags.value length:', flags.value.length)
        console.log('Flag deleted successfully')
        showSuccess('Flag deleted successfully')

        // Emit event to parent
        emit('flag-deleted', {
          deletedFlag: flagToDelete,
          remainingFlagsCount: flags.value.length,
          item: props.item
        })
    } else {
      console.error('No flags array found in metadata')
      showError('No flags found to delete')
    }
  } catch (error) {
    console.error('Error deleting flag:', error)
    showError('An error occurred while deleting the flag')
  }
}

// Flag visibility functions (ALL EXISTING PRESERVED)
const shouldShowFlag = (flag) => {
  if (!isVideo.value || flag.timestamp === undefined || flag.timestamp === null) {
    return true
  }

  const tolerance = 0.5
  return Math.abs(currentTime.value - flag.timestamp) <= tolerance
}

// const isCurrentFlag = (flag) => {
//   if (!isVideo.value || flag.timestamp === undefined || flag.timestamp === null) {
//     return false
//   }

//   const tolerance = 0.2
//   return Math.abs(currentTime.value - flag.timestamp) <= tolerance
// }

// Video handling methods (ALL EXISTING PRESERVED)
// eslint-disable-next-line no-unused-vars
const handleVideoLoaded = () => {
  console.log('MediaViewer video loaded')
  if (videoElement.value) {
    videoDuration.value = videoElement.value.duration
    nextTick(() => {
      if (flags.value.length > 0) {
        flags.value = [...flags.value]
      }
    })
  }
}

// eslint-disable-next-line no-unused-vars
const handleTimeUpdate = () => {
  if (videoElement.value) {
    currentTime.value = videoElement.value.currentTime
    playbackProgress.value = (currentTime.value / videoDuration.value) * 100
  }
}

// eslint-disable-next-line no-unused-vars
const handleVideoPlay = () => {
  isVideoPlaying.value = true
}

// eslint-disable-next-line no-unused-vars
const handleVideoPause = () => {
  isVideoPlaying.value = false
}

// eslint-disable-next-line no-unused-vars
const seekToTime = (event) => {
  if (!videoElement.value || !timelineWrapper.value) return

  const rect = timelineWrapper.value.getBoundingClientRect()
  const clickX = event.clientX - rect.left
  const percentage = clickX / rect.width
  const seekTime = percentage * videoDuration.value

  videoElement.value.currentTime = seekTime
}

// eslint-disable-next-line no-unused-vars
const seekToFlag = (flag) => {
  if (isVideo.value && videoElement.value && flag.timestamp !== undefined) {
    videoElement.value.currentTime = flag.timestamp
  }
}

// eslint-disable-next-line no-unused-vars
const getVideoFlagStyle = (flag) => {
  if (!flag.position || !videoElement.value || !videoContainer.value) {
    return { display: 'none' }
  }

  const video = videoElement.value
  const container = videoContainer.value

  if (!video.videoWidth || !video.videoHeight) {
    return { display: 'none' }
  }

  const containerRect = container.getBoundingClientRect()
  const videoAspectRatio = video.videoWidth / video.videoHeight
  const containerAspectRatio = containerRect.width / containerRect.height

  let videoDisplayWidth, videoDisplayHeight
  let offsetX = 0, offsetY = 0

  if (videoAspectRatio > containerAspectRatio) {
    videoDisplayWidth = containerRect.width
    videoDisplayHeight = containerRect.width / videoAspectRatio
    offsetY = (containerRect.height - videoDisplayHeight) / 2
  } else {
    videoDisplayHeight = containerRect.height
    videoDisplayWidth = containerRect.height * videoAspectRatio
    offsetX = (containerRect.width - videoDisplayWidth) / 2
  }

  const displayX = (flag.position.x * videoDisplayWidth) + offsetX
  const displayY = (flag.position.y * videoDisplayHeight) + offsetY

  const isVisible = shouldShowFlag(flag)
  const opacity = isVisible ? 1 : 0

  return {
    position: 'absolute',
    left: `${displayX}px`,
    top: `${displayY}px`,
    zIndex: 999,
    opacity: opacity,
    transition: 'opacity 0.3s ease',
    pointerEvents: isVisible ? 'auto' : 'none'
  }
}

// eslint-disable-next-line no-unused-vars
const getVideoTimelineStyle = (flag) => {
  if (!flag.timestamp || videoDuration.value === 0) {
    return { display: 'none' }
  }

  const percentage = (flag.timestamp / videoDuration.value) * 100

  return {
    position: 'absolute',
    left: `${percentage}%`,
    top: '50%',
    transform: 'translate(-50%, -50%)',
    zIndex: 1000
  }
}

// Open flag notes modal
const openFlagNotes = async (flag) => {
  selectedFlag.value = flag
  newNoteData.value = {
    subject: `${formatFlagType(flag.type)} Pin Note`,
    noteContent: '',
    mentions: [],
    noteType: 'General',
    isImportant: false,
    isPrivate: false
  }
  showFlagNotesModal.value = true

  if (videoElement.value && !videoElement.value.paused) {
    videoElement.value.pause()
  }

  // Load existing notes for this flag
  await loadFlagNotes(flag.id)
}

// Close flag notes modal
const closeFlagNotes = () => {
  showFlagNotesModal.value = false
  selectedFlag.value = null
  editingNote.value = null
  flagNotes.value = []
  newNoteData.value = {
    subject: '',
    noteContent: '',
    mentions: [],
    noteType: 'General',
    isImportant: false,
    isPrivate: false
  }
}

// Save new note
const handleSaveNewNote = async (noteData) => {
  try {
    if (!selectedFlag.value || !props.item) return

    const currentUserId = getCurrentUserId()
    if (!currentUserId) {
      showError('User not authenticated')
      return
    }

    // Prepare note data for backend
    const apiNoteData = noteService.processNoteForBackend({
      ...noteData,
      nodeId: props.item.nodeId,              // Required: Project node
      nodeGalleryId: props.item.recCode,      // Gallery item ID
      flagId: selectedFlag.value.id,          // Pin ID
      userId: currentUserId
    })

    const response = await noteService.createNote(apiNoteData)

    if (response.success) {
      // Add to local list
      flagNotes.value.push(response.data)

      // Update flag note count in metadata
      updateFlagNoteCount(selectedFlag.value.id, flagNotes.value.length)

      showSuccess('Note saved successfully')

      // Reset form
      newNoteData.value = {
        subject: `${formatFlagType(selectedFlag.value.type)} Pin Note`,
        noteContent: '',
        mentions: [],
        noteType: 'General',
        isImportant: false,
        isPrivate: false
      }

      // Reload notes to get complete data
      await loadFlagNotes(selectedFlag.value.id)
    }
  } catch (error) {
    console.error('Failed to save note:', error)
    showError('Failed to save note')
  }
}

// Edit existing note
const editNote = (note) => {
  editingNote.value = note
  newNoteData.value = {
    subject: note.subject || '',
    noteContent: note.noteContent || '',
    mentions: note.mentions || [],
    noteType: note.noteType || 'General',
    isImportant: note.isImportant || false,
    isPrivate: note.isPrivate || false
  }
}

// Delete note with confirmation
const deleteNoteConfirm = async (note) => {
  const confirmed = await showConfirm(
    'Delete Note',
    'Are you sure you want to delete this note?',
    'Delete'
  )

  if (confirmed) {
    try {
      await noteService.deleteNote(note.recCode)

      // Remove from local list
      flagNotes.value = flagNotes.value.filter(n => n.recCode !== note.recCode)

      // Update flag note count
      updateFlagNoteCount(selectedFlag.value.id, flagNotes.value.length)

      showSuccess('Note deleted successfully')
    } catch (error) {
      console.error('Failed to delete note:', error)
      showError('Failed to delete note')
    }
  }
}

// Update flag note count in metadata
const updateFlagNoteCount = (flagId, count) => {
  const flagIndex = flags.value.findIndex(f => f.id === flagId)
  if (flagIndex !== -1) {
    flags.value[flagIndex].noteCount = count
  }
}

// Check if user can edit note
const canEditNote = (note) => {
  const currentUserId = getCurrentUserId()
  return note.insertUser === currentUserId
}

// Check if user can delete note
const canDeleteNote = (note) => {
  const currentUserId = getCurrentUserId()
  return note.insertUser === currentUserId
}

// Format note date
const formatNoteDate = (dateString) => {
  return new Date(dateString).toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// Get user display name
const getUserDisplayName = (userId) => {
  const user = props.projectUsers.find(u => u.recCode === userId)
  return user ? user.name : 'Unknown User'
}

// Action handlers (ALL EXISTING PRESERVED)
const handleEdit = () => {
  emit('edit', props.item)
}

const handleDelete = async () => {
  const confirmed = await showConfirm(
    'Delete Media',
    'Are you sure you want to delete this media file? This action cannot be undone.',
    'Delete'
  )

  if (confirmed) {
    emit('delete', props.item)
  }
}

const handleDownload = () => {
  if (mediaUrl.value) {
    const link = document.createElement('a')
    link.href = mediaUrl.value
    link.download = props.item?.originalFileName || 'download'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
  }
  emit('download', props.item)
}

// Window resize handler (ALL EXISTING PRESERVED)
const handleResize = () => {
  if (flags.value.length > 0) {
    nextTick(() => {
      flags.value = [...flags.value]
    })
  }
}


// Watchers (ALL EXISTING PRESERVED - CRITICAL: Missing watcher was the issue!)
watch(() => props.modelValue, (newValue) => {
  isOpen.value = newValue
  if (newValue && props.item) {
    loadFlags()
  }
})

// Replace the existing watch for props.item with this enhanced version
watch(() => props.item, (newItem) => {
  console.log('🔵 MEDIAVIEWER: Item changed')
  console.log('Item:', {
    recCode: newItem?.recCode,
    isTemporary: newItem?.isTemporary,
    mediaType: newItem?.mediaType,
    fileUrl: newItem?.fileUrl?.substring(0, 100),
    fileUrlLength: newItem?.fileUrl?.length
  })

  if (newItem) {
    loadFlags()
    videoDuration.value = 0
    currentTime.value = 0
    playbackProgress.value = 0
    isVideoPlaying.value = false
  }
}, { immediate: true })

watch(() => props.modelValue, (newValue) => {
  if (newValue) {
    console.log('MediaViewer opened, loading flags...')
    nextTick(() => {
      loadFlags()
    })
  }
})

watch(() => props.item, (newItem) => {
  if (newItem) {
    loadFlags()

    // Reset states
    videoDuration.value = 0
    currentTime.value = 0
    playbackProgress.value = 0
    isVideoPlaying.value = false
  }
}, { immediate: true })


const refreshFlags = () => {
  loadFlags()
}

defineExpose({
  refreshFlags
})

// Lifecycle (ALL EXISTING PRESERVED)
onMounted(() => {
  window.addEventListener('resize', handleResize)

  if (props.item) {
    loadFlags()
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (videoElement.value && !videoElement.value.paused) {
    videoElement.value.pause()
  }
})
</script>

<style lang="scss" scoped>
.media-viewer-dialog {
  .media-viewer-card {
    height: 100vh;
    display: flex;
    flex-direction: column;
    background: #000;
    color: white;
  }
}

.pdf-viewer-section {
  width: 100%;
  height: 100%; // ✅ ADD THIS
  display: flex;
  flex-direction: column;
}

.fabric-pdf-container {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.viewer-header {
  background: rgba(0, 0, 0, 0.9);
  color: white;
  padding: 16px 24px;
  flex-shrink: 0;

  .header-content {
    display: flex;
    align-items: center;
    justify-content: space-between;

    .header-left {
      display: flex;
      align-items: center;
    }

    .header-right {
      display: flex;
      align-items: center;
    }
  }
}

/* NEW LAYOUT STYLES - Media Left, Flags Sidebar Right */
.viewer-content {
  flex: 1;
  overflow: hidden;
  position: relative;
  display: flex;
  flex-direction: row;
}

.viewer-layout {
  display: flex;
  width: 100%;
  height: 100%;
}

/* Media Section (Left Side) */
.media-section {
  flex: 1;
  position: relative;
  background: #000;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* Flags Sidebar (Right Side) - Only when flags exist */
.flags-sidebar {
  width: 300px;
  background: rgba(0, 0, 0, 0.95);
  color: white;
  display: flex;
  flex-direction: column;
  border-left: 1px solid rgba(255, 255, 255, 0.1);
  overflow-y: auto;

  .flags-header {
    padding: 16px;
    display: flex;
    align-items: center;
    font-weight: 500;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    flex-shrink: 0;
    color: #fff;
    font-size: 0.95em;
  }

  .flags-list {
    flex: 1;
    padding: 8px 0;

    .flag-item {
      display: flex;
      align-items: flex-start;
      gap: 10px;
      padding: 12px 16px;
      cursor: pointer;
      border-bottom: 1px solid rgba(255, 255, 255, 0.05);
      transition: background 0.2s;

      &:hover {
        background: rgba(255, 255, 255, 0.1);
      }

      &:last-child {
        border-bottom: none;
      }

      .flag-item-icon {
        margin-top: 2px;
        flex-shrink: 0;
      }

      .flag-item-content {
        flex: 1;
        min-width: 0;

        .flag-item-title {
          font-weight: 500;
          font-size: 0.85em;
          margin-bottom: 2px;
          color: #fff;
        }

        .flag-item-note {
          color: #ccc;
          font-size: 0.8em;
          margin-bottom: 4px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .flag-item-meta {
          color: #999;
          font-size: 0.75em;
          display: flex;
          flex-direction: column;
          gap: 2px;

          .flag-date {
            font-size: 0.7em;
          }
        }
      }

      .flag-item-action {
        color: rgba(255, 255, 255, 0.7);
        flex-shrink: 0;

        &:hover {
          color: white;
        }
      }
    }
  }
}

/* Media Container Styles */
.media-container {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  background: #000;

  &.image-container,
  &.video-container {
    .media-image,
    .media-video {
      max-width: 100%;
      max-height: 100%;
      object-fit: contain;
    }
  }

  &.audio-container {
    .audio-player {
      display: flex;
      flex-direction: column;
      align-items: center;
      color: white;

      .audio-icon {
        margin-bottom: 24px;
        color: #666;
      }

      .audio-element {
        width: 400px;
        max-width: 90%;
      }
    }
  }



  &.unsupported-container {
    .unsupported-content {
      text-align: center;
      color: #666;
    }
  }
}

/* Flag Marker Styles */
.flag-marker {
  position: absolute;
  z-index: 999;
  cursor: pointer;

  .flag-icon {
    filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.5));
    transition: transform 0.2s ease;

    &:hover {
      transform: scale(1.2);
    }

    &.clickable {
      cursor: pointer;
    }
  }

  &.flag-marker-pdf .flag-icon {
    filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.5));
  }
}

/* Video Timeline Styles */
.video-timeline {
  position: absolute;
  bottom: 60px;
  left: 20px;
  right: 20px;
  height: 40px;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 4px;
  cursor: pointer;
  overflow: hidden;

  .timeline-progress {
    height: 100%;
    background: #1976d2;
    transition: width 0.1s;
  }

  .timeline-flag {
    position: absolute;
    cursor: pointer;

    .flag-icon {
      filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.5));
    }
  }
}

.flags-panel {
  background: rgba(0, 0, 0, 0.9);
  color: white;
  max-height: 300px;
  min-width: 250px;
  overflow-y: auto;
  border-radius: 8px;

  .flags-expansion {
    background: transparent;
    color: inherit;
  }

  .flags-list {
    padding: 8px 0;

    .flag-item {
      display: flex;
      align-items: flex-start;
      padding: 12px 16px;
      cursor: pointer;
      border-bottom: 1px solid rgba(255, 255, 255, 0.1);
      transition: background 0.2s;

      &:hover {
        background: rgba(255, 255, 255, 0.1);
      }

      &:last-child {
        border-bottom: none;
      }

      .flag-item-icon {
        margin-right: 12px;
        margin-top: 2px;
        flex-shrink: 0;
      }

      .flag-item-content {
        flex: 1;
        min-width: 0;

        .flag-item-title {
          font-weight: 500;
          font-size: 0.9em;
          margin-bottom: 2px;
        }

        .flag-item-note {
          color: #ccc;
          font-size: 0.8em;
          margin-bottom: 4px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .flag-item-meta {
          color: #999;
          font-size: 0.75em;
          display: flex;
          flex-direction: column;
          gap: 2px;

          .flag-date {
            font-size: 0.7em;
          }
        }
      }

      .flag-item-actions {
  display: flex;
  flex-direction: row;
  gap: 4px;
  flex-shrink: 0;
  margin-left: 8px;
}
    }
  }
}

.pdf-pin-viewer {
  width: 100%;
  height: 100%; // ✅ ADD THIS
  flex: 1; // ✅ ADD THIS
  display: flex;
  flex-direction: column;
}

.existing-notes {
  .note-item {
    background: #f5f5f5;
    border-radius: 4px;
    margin-bottom: 8px;
  }
}

.new-note-section {
  background: white;
  border-radius: 4px;
  padding: 16px;
}

.viewer-content {
  &:has(.image-container) {
    height: 100vh;
    padding: 0;
  }
}

.image-container {
  width: 100%;
  height: 100%;

  .image-pin-viewer {
    width: 100%;
    height: 100%;
  }
}

/* Responsive Design */
@media (max-width: 1024px) {
  .flags-sidebar {
    width: 250px;
  }
}

@media (max-width: 768px) {
  .viewer-layout {
    flex-direction: column;
  }

  .media-section {
    height: 70vh;
  }

  .flags-sidebar {
    width: 100%;
    height: 30vh;
    border-left: none;
    border-top: 1px solid rgba(255, 255, 255, 0.1);
  }

  .video-timeline {
    bottom: 40px;
    left: 10px;
    right: 10px;
    height: 30px;
  }

  .pdf-pin-viewer {
  width: 100%;
  height: 100%; // ✅ ADD THIS
  flex: 1; // ✅ ADD THIS
  display: flex;
  flex-direction: column;
}
}
</style>
