<template>
  <div class="media-capture-node-selection">
    <!-- Trigger Slot -->
    <slot :open="handleUploadClick">
      <q-btn
        round
        color="primary"
        icon="add_a_photo"
        @click="handleUploadClick"
      />
    </slot>

    <!-- Hidden File Input for Upload -->
    <input
      ref="fileInput"
      type="file"
      multiple
      accept="image/*,video/*,audio/*,.pdf"
      style="display: none"
      @change="handleFileSelection"
    />

    <!-- Camera Options Dialog (Mobile Only) -->
    <q-dialog v-model="showCameraOptions">
      <q-card style="min-width: 300px">
        <q-card-section class="row items-center q-pb-none">
          <div class="text-h6">Media Options</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-separator class="q-mt-md" />

        <q-card-section class="q-pt-none">
          <q-list>
            <q-item clickable v-close-popup @click="captureFromCamera">
              <q-item-section avatar>
                <q-icon name="photo_camera" color="primary" size="28px" />
              </q-item-section>
              <q-item-section>
                <q-item-label>Take Photo</q-item-label>
                <q-item-label caption>Capture a new photo</q-item-label>
              </q-item-section>
            </q-item>

            <q-separator />

            <q-item clickable v-close-popup @click="captureFromGallery">
              <q-item-section avatar>
                <q-icon name="photo_library" color="accent" size="28px" />
              </q-item-section>
              <q-item-section>
                <q-item-label>Photo Library</q-item-label>
                <q-item-label caption>Choose from gallery</q-item-label>
              </q-item-section>
            </q-item>

            <q-separator />

            <q-item clickable v-close-popup @click="triggerFileUpload">
              <q-item-section avatar>
                <q-icon name="cloud_upload" color="primary" size="28px" />
              </q-item-section>
              <q-item-section>
                <q-item-label>Upload Files</q-item-label>
                <q-item-label caption>Choose files to upload</q-item-label>
              </q-item-section>
            </q-item>
          </q-list>
        </q-card-section>
      </q-card>
    </q-dialog>

    <!-- Node Selection Dialog -->
    <q-dialog v-model="showNodeSelectionDialog" persistent>
      <q-card style="min-width: 350px; max-width: 600px; width: 90vw;">
        <q-card-section>
          <div class="text-h6">Select Node</div>
          <div class="text-caption text-grey-7">Search and select the node to attach this media</div>
        </q-card-section>

        <q-card-section class="q-pt-none">
          <!-- Search Keywords as Chips -->
          <q-select
            v-model="searchKeywords"
            use-input
            use-chips
            multiple
            input-debounce="0"
            new-value-mode="add-unique"
            outlined
            dense
            placeholder="Type keywords and press Enter..."
            :loading="isLoadingNodes"
            :max-values="5"
            @update:model-value="handleKeywordsUpdate"
            @new-value="handleNewValue"
          >
            <template v-slot:prepend>
              <q-icon name="search" />
            </template>
            <template v-slot:hint>
              Type search keywords and press Enter to add. Max 5 keywords.
            </template>
          </q-select>

          <!-- Help Text -->
          <div v-if="searchKeywords.length === 0" class="text-caption text-grey-6 q-mt-sm q-mb-md">
            Add search keywords (e.g., "Block A", "Floor 2") and press Enter after each
          </div>

          <!-- Node List -->
          <q-scroll-area v-if="searchKeywords.length > 0" style="height: 300px; margin-top: 16px;">
            <q-list bordered separator>
              <q-item
                v-for="node in filteredNodes"
                :key="node.recCode"
                clickable
                v-ripple
                :active="selectedNode?.recCode === node.recCode"
                @click="selectNode(node)"
              >
                <q-item-section>
                  <q-item-label>{{ node.nodeName }}</q-item-label>
                  <q-item-label caption class="text-grey-7">
                    {{ getNodePath(node) }}
                  </q-item-label>
                  <q-item-label caption class="q-mt-xs">
                    <q-badge :color="getStatusColor(node.status)" :label="node.status || 'No Status'" />
                  </q-item-label>
                </q-item-section>
                <q-item-section side>
                  <q-icon
                    v-if="selectedNode?.recCode === node.recCode"
                    name="check_circle"
                    color="primary"
                  />
                </q-item-section>
              </q-item>

              <q-item v-if="!isLoadingNodes && filteredNodes.length === 0">
                <q-item-section class="text-center text-grey-7">
                  No nodes found matching your search
                </q-item-section>
              </q-item>

              <q-item v-if="isLoadingNodes">
                <q-item-section class="text-center">
                  <q-spinner color="primary" size="24px" />
                  <div class="text-caption q-mt-sm">Searching...</div>
                </q-item-section>
              </q-item>
            </q-list>
          </q-scroll-area>

          <!-- Selected Node Details -->
          <div v-if="selectedNode" class="q-mt-md">
            <q-separator class="q-mb-md" />
            <div class="text-subtitle2 q-mb-sm">Node Details</div>

            <q-select
              v-model="nodeStatus"
              :options="statusOptions"
              label="Status"
              outlined
              dense
              class="q-mb-sm"
            />

            <q-input
              v-model="nodeDescription"
              label="Description"
              outlined
              dense
              type="textarea"
              rows="3"
            />
          </div>
        </q-card-section>

        <q-card-actions align="right">
          <q-btn flat label="Cancel" @click="closeNodeSelection" />
          <q-btn
            unelevated
            label="Continue"
            color="primary"
            :disable="!selectedNode"
            @click="proceedToAnnotation"
          />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- MediaViewer for Annotation -->
    <MediaViewer
      v-if="showMediaViewer"
      v-model="showMediaViewer"
      :item="tempMediaItem"
      :project-users="allProjectUsers"
      @close="handleMediaViewerClose"
    />
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted } from 'vue'
import { Capacitor } from '@capacitor/core'
import { Camera, CameraResultType, CameraSource } from '@capacitor/camera'
import { showError } from 'src/utils/notification'
import MediaViewer from 'src/components/MediaViewer.vue'
import { GALLERY_MEDIA_TYPES, GALLERY_CATEGORIES } from 'src/utils/file'
import userService from 'src/services/api/user.service'
import stakeholderService from 'src/services/api/stakeholder.service'

// Props
const props = defineProps({
  projectId: {
    type: String,
    required: true
  }
})

const emit = defineEmits(['media-saved'])
let searchTimeout = null

// Platform Detection
const isNativePlatform = computed(() => Capacitor.isNativePlatform())

// Refs
const fileInput = ref(null)
const showCameraOptions = ref(false)
const showNodeSelectionDialog = ref(false)
const showMediaViewer = ref(false)

// Node selection
const searchKeywords = ref([])
const nodes = ref([])
const selectedNode = ref(null)
const isLoadingNodes = ref(false)
const nodeStatus = ref('')
const nodeDescription = ref('')

// Temp media item
const tempMediaItem = ref(null)

// Users
const allProjectUsers = ref([])

// Status options
const statusOptions = [
  'Not Started',
  'In Progress',
  'Blocked',
  'Completed',
  'On Hold'
]

// Computed
const filteredNodes = computed(() => nodes.value)

// Upload/Camera Methods
const isPdfFile = (file) => {
  return file.type === 'application/pdf' || file.name.toLowerCase().endsWith('.pdf')
}

const handleUploadClick = () => {
  if (isNativePlatform.value) {
    showCameraOptions.value = true
  } else {
    triggerFileUpload()
  }
}

const triggerFileUpload = () => {
  fileInput.value?.click()
}

const handleFileSelection = (event) => {
  const files = Array.from(event.target.files)
  if (files.length > 0) {
    processFiles(files)
  }
  event.target.value = ''
}

const processFiles = async (files) => {
  const pdfFiles = files.filter(file => isPdfFile(file))
  const imageFiles = files.filter(file => file.type.startsWith('image/'))
  const videoFiles = files.filter(file => file.type.startsWith('video/'))
  const audioFiles = files.filter(file => file.type.startsWith('audio/'))

  // Other files (not pdf, image, video, or audio)
  const otherFiles = files.filter(file =>
    !isPdfFile(file) &&
    !file.type.startsWith('image/') &&
    !file.type.startsWith('video/') &&
    !file.type.startsWith('audio/')
  )

  // Handle PDF files (temp upload)
  if (pdfFiles.length === 1) {
    const pdfFile = pdfFiles[0]

    try {
      const formData = new FormData()
      formData.append('file', pdfFile)

      const { api } = await import('src/boot/axios')
      const { API_ENDPOINTS } = await import('src/constants/api.constants')

      const response = await api.post(API_ENDPOINTS.GALLERY.BASE + '/temp-upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })

      const responseData = response.data.data || response.data

      const tempPdf = {
        isTemporary: true,
        mediaType: GALLERY_MEDIA_TYPES.PDF,
        fileType: 'application/pdf',
        fileUrl: responseData.tempFileUrl,
        file: pdfFile,
        fileName: responseData.fileName,
        tempFileName: responseData.tempFileName,
        originalFileName: pdfFile.name,
        recCode: `temp-pdf-${Date.now()}`,
        title: pdfFile.name,
        description: '',
        caption: '',
        isPublic: true,
        sortOrder: 0,
        tags: [],
        mediaCategory: GALLERY_CATEGORIES.PROGRESS,
        captureSource: 'FileUpload',
        metadata: {
          flags: [],
          pins: [],
          shapes: []
        }
      }

      tempMediaItem.value = tempPdf
      showNodeSelectionDialog.value = true

    } catch (error) {
      console.error('PDF temp upload error:', error)
      showError('Failed to upload PDF to temporary location')
    }

  } else if (pdfFiles.length > 1) {
    showError('Please select one PDF at a time for annotation')
    return
  }

  // Handle image files (FileReader)
  for (const imageFile of imageFiles) {
    const reader = new FileReader()
    reader.onload = (e) => {
      const tempImage = {
        isTemporary: true,
        mediaType: GALLERY_MEDIA_TYPES.IMAGE,
        fileType: imageFile.type,
        fileUrl: e.target.result,
        file: imageFile,
        fileName: imageFile.name,
        originalFileName: imageFile.name,
        imageFormat: imageFile.type.split('/')[1],
        recCode: `temp-image-${Date.now()}`,
        title: imageFile.name,
        description: '',
        caption: '',
        isPublic: true,
        sortOrder: 0,
        tags: [],
        mediaCategory: GALLERY_CATEGORIES.PROGRESS,
        captureSource: 'FileUpload',
        metadata: {
          flags: [],
          pins: [],
          shapes: []
        }
      }

      tempMediaItem.value = tempImage
      showNodeSelectionDialog.value = true
    }
    reader.readAsDataURL(imageFile)
  }

  // Handle video files (FileReader - similar to images)
  for (const videoFile of videoFiles) {
    const reader = new FileReader()
    reader.onload = (e) => {
      const tempVideo = {
        isTemporary: true,
        mediaType: GALLERY_MEDIA_TYPES.VIDEO,
        fileType: videoFile.type,
        mimeType: videoFile.type,
        fileUrl: e.target.result,
        file: videoFile,
        fileName: videoFile.name,
        originalFileName: videoFile.name,
        recCode: `temp-video-${Date.now()}`,
        mediaCategory: GALLERY_CATEGORIES.PROGRESS,
        isPublic: true,
        title: videoFile.name,
        description: '',
        caption: '',
        sortOrder: 0,
        tags: [],
        captureSource: 'FileUpload',
        metadata: {
          flags: [],
          pins: [],
          shapes: []
        }
      }

      tempMediaItem.value = tempVideo
      showNodeSelectionDialog.value = true
    }
    reader.readAsDataURL(videoFile)
  }

  // Handle audio files (direct upload - no viewer needed)
  if (audioFiles.length > 0 || otherFiles.length > 0) {
    // eslint-disable-next-line no-unused-vars
    const filesToUpload = [...audioFiles, ...otherFiles]

    // Audio and other files need node selection first
    showError('Audio and document files upload directly without annotation. Please use the upload feature in the node properties.')
  }
}

// Capacitor Camera Methods
const captureFromCamera = async () => {
  try {
    const image = await Camera.getPhoto({
      quality: 80,
      allowEditing: false,
      resultType: CameraResultType.DataUrl,
      source: CameraSource.Camera
    })

    const tempGalleryItem = {
      recCode: `temp-${Date.now()}`,
      fileUrl: image.dataUrl,
      downloadUrl: image.dataUrl,
      mediaType: GALLERY_MEDIA_TYPES.IMAGE,
      originalFileName: `photo_${Date.now()}.${image.format || 'jpg'}`,
      imageFormat: image.format || 'jpg',
      captureSource: 'camera',
      isTemporary: true,
      title: `photo_${Date.now()}.${image.format || 'jpg'}`,
      description: '',
      caption: '',
      isPublic: true,
      sortOrder: 0,
      tags: [],
      mediaCategory: GALLERY_CATEGORIES.PROGRESS,
      metadata: {
        flags: [],
        pins: [],
        shapes: []
      }
    }

    tempMediaItem.value = tempGalleryItem
    showNodeSelectionDialog.value = true

  } catch (error) {
    console.error('Camera error:', error)
    if (error.message !== 'User cancelled photos app') {
      showError('Failed to capture photo')
    }
  }
}

const captureFromGallery = async () => {
  try {
    const image = await Camera.getPhoto({
      quality: 80,
      allowEditing: false,
      resultType: CameraResultType.DataUrl,
      source: CameraSource.Photos
    })

    const tempGalleryItem = {
      recCode: `temp-${Date.now()}`,
      fileUrl: image.dataUrl,
      downloadUrl: image.dataUrl,
      mediaType: GALLERY_MEDIA_TYPES.IMAGE,
      originalFileName: `photo_${Date.now()}.${image.format || 'jpg'}`,
      imageFormat: image.format || 'jpg',
      captureSource: 'gallery',
      isTemporary: true,
      title: `photo_${Date.now()}.${image.format || 'jpg'}`,
      description: '',
      caption: '',
      isPublic: true,
      sortOrder: 0,
      tags: [],
      mediaCategory: GALLERY_CATEGORIES.PROGRESS,
      metadata: {
        flags: [],
        pins: [],
        shapes: []
      }
    }

    tempMediaItem.value = tempGalleryItem
    showNodeSelectionDialog.value = true

  } catch (error) {
    console.error('Gallery selection error:', error)
    if (error.message !== 'User cancelled photos app') {
      showError('Failed to select photo')
    }
  }
}

// Node Search Methods
const handleKeywordsUpdate = (value) => {
  // Ensure value is always an array and filter out empty strings
  const cleanedValue = Array.isArray(value)
    ? value.filter(v => v && v.trim())
    : (value && value.trim() ? [value.trim()] : [])

  // Limit to 5 keywords
  searchKeywords.value = cleanedValue.slice(0, 5)

  console.log('Keywords updated:', searchKeywords.value)

  if (searchKeywords.value.length > 0) {
    debouncedSearch()
  } else {
    nodes.value = []
  }
}

const handleNewValue = (val, done) => {
  // Trim the value
  const trimmedVal = val.trim()

  if (trimmedVal && searchKeywords.value.length < 5) {
    // Add the value
    done(trimmedVal, 'add-unique')
  } else if (searchKeywords.value.length >= 5) {
    showError('Maximum 5 keywords allowed')
    done()
  } else {
    done()
  }
}

const debouncedSearch = () => {
  clearTimeout(searchTimeout)
  searchTimeout = setTimeout(() => {
    searchNodes()
  }, 500)
}

const searchNodes = async () => {
  // Ensure searchKeywords is always an array
  const keywords = Array.isArray(searchKeywords.value)
    ? searchKeywords.value
    : (searchKeywords.value ? [searchKeywords.value] : [])

  if (keywords.length === 0) {
    nodes.value = []
    return
  }

  isLoadingNodes.value = true
  try {
    const params = {
      page: 0,
      size: 50 // Limit results for performance
    }

    if (props.projectId) {
      params.projectId = props.projectId
    }

    // Import projectService correctly
    const { default: projectService } = await import('src/services/api/project.service')

    const response = await projectService.searchNodesWithPathsArray(keywords, params)

    if (response.success) {
      nodes.value = response.data.content.map(node => {
        // Parse breadcrumb path from treePath
        try {
          if (node.treePath && typeof node.treePath === 'string') {
            const parsed = JSON.parse(node.treePath)
            // Extract node names from objects if necessary
            node.breadcrumbPath = Array.isArray(parsed)
              ? parsed.map(item => typeof item === 'object' ? (item.nodeName || item.name || item) : item)
              : []
          } else if (Array.isArray(node.treePath)) {
            // Extract node names from objects if necessary
            node.breadcrumbPath = node.treePath.map(item =>
              typeof item === 'object' ? (item.nodeName || item.name || item) : item
            )
          } else {
            node.breadcrumbPath = []
          }
        } catch (error) {
          console.error('Error parsing treePath:', error)
          node.breadcrumbPath = []
        }
        return node
      })
    }
  } catch (error) {
    console.error('Failed to search nodes:', error)
    showError('Failed to search nodes')
    nodes.value = []
  } finally {
    isLoadingNodes.value = false
  }
}

const selectNode = (node) => {
  selectedNode.value = node
  nodeStatus.value = node.status || ''
  nodeDescription.value = node.description || ''
}

const getNodePath = (node) => {
  if (node.breadcrumbPath && node.breadcrumbPath.length > 0) {
    // Check if breadcrumbPath contains objects with nodeName property
    const pathArray = node.breadcrumbPath.map(item => {
      if (typeof item === 'object' && item !== null) {
        return item.nodeName || item.name || String(item)
      }
      return String(item)
    })
    return pathArray.join(' > ')
  }
  return node.hierarchyPath || node.path || node.nodeName
}

const getStatusColor = (status) => {
  const colorMap = {
    'Not Started': 'grey',
    'In Progress': 'blue',
    'Blocked': 'red',
    'Completed': 'green',
    'On Hold': 'orange'
  }
  return colorMap[status] || 'grey'
}

const closeNodeSelection = () => {
  if (tempMediaItem.value?.mediaType === GALLERY_MEDIA_TYPES.PDF &&
      tempMediaItem.value?.tempFileName) {
    cleanupTempPdf(tempMediaItem.value.tempFileName)
  }

  showNodeSelectionDialog.value = false
  selectedNode.value = null
  searchKeywords.value = []
  nodes.value = []
  nodeStatus.value = ''
  nodeDescription.value = ''
  tempMediaItem.value = null
}

const proceedToAnnotation = () => {
  if (!selectedNode.value || !tempMediaItem.value) {
    showError('Please select a node before continuing')
    return
  }

  if (!selectedNode.value.recCode) {
    showError('Invalid node selected. Please try again.')
    return
  }

  const mediaItemWithNode = {
    ...tempMediaItem.value,
    nodeId: selectedNode.value.recCode,
    nodeName: selectedNode.value.nodeName,
    nodeStatus: nodeStatus.value,
    nodeDescription: nodeDescription.value,
    mediaCategory: tempMediaItem.value.mediaCategory || GALLERY_CATEGORIES.PROGRESS
  }

  if (!mediaItemWithNode.nodeId) {
    showError('Failed to set node ID. Please try again.')
    return
  }

  tempMediaItem.value = mediaItemWithNode
  showNodeSelectionDialog.value = false

  nextTick(() => {
    showMediaViewer.value = true
  })
}

// MediaViewer Close Handler
const handleMediaViewerClose = () => {
  showMediaViewer.value = false

  if (tempMediaItem.value?.mediaType === GALLERY_MEDIA_TYPES.PDF &&
      tempMediaItem.value?.tempFileName) {
    cleanupTempPdf(tempMediaItem.value.tempFileName)
  }

  tempMediaItem.value = null
  selectedNode.value = null
  emit('media-saved')
}

// Cleanup temp PDF
const cleanupTempPdf = async (tempFileName) => {
  try {
    const { api } = await import('src/boot/axios')
    const { API_ENDPOINTS } = await import('src/constants/api.constants')

    await api.delete(`${API_ENDPOINTS.GALLERY.BASE}/temp-upload/${tempFileName}`)
  } catch (error) {
    console.error('Failed to cleanup temp PDF:', error)
  }
}

// Load project users
const loadProjectUsers = async () => {
  try {
    const [usersResponse, stakeholdersResponse] = await Promise.allSettled([
      userService.getUsersByProject(props.projectId, { page: 0, size: 1000 }),
      stakeholderService.getStakeholdersByProject(props.projectId, { page: 0, size: 1000 })
    ])

    const combinedUsers = []

    if (usersResponse.status === 'fulfilled' && usersResponse.value.success) {
      const users = usersResponse.value.data.content || []
      users.forEach(user => {
        combinedUsers.push({
          recCode: user.recCode,
          name: user.fullName,
          userRole: 'User'
        })
      })
    }

    if (stakeholdersResponse.status === 'fulfilled' && stakeholdersResponse.value.success) {
      const stakeholders = stakeholdersResponse.value.data.content || []
      stakeholders.forEach(stakeholder => {
        combinedUsers.push({
          recCode: stakeholder.recCode,
          name: stakeholder.contactPersonName,
          userRole: 'Stakeholder'
        })
      })
    }

    allProjectUsers.value = combinedUsers
  } catch (error) {
    console.error('Failed to load users and stakeholders:', error)
  }
}

// Lifecycle
onMounted(() => {
  loadProjectUsers()
})
</script>

<style lang="scss" scoped>
// No special styles needed - using Quasar defaults
</style>
