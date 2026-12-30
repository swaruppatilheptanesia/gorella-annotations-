<template>
  <q-dialog
    v-model="isOpen"
    persistent
    maximized
    transition-show="slide-up"
    transition-hide="slide-down"
    class="camera-capture-dialog"
  >
    <q-card class="capture-dialog-card">
      <!-- Header -->
      <q-card-section class="dialog-header">
        <div class="header-content">
          <div class="header-left">
            <q-icon name="photo_camera" size="24px" class="q-mr-sm" />
            <div>
              <div class="text-h6">Add Photo</div>
              <div class="text-caption text-grey-6">
                {{ getSourceDescription() }}
                <!-- ✅ CHANGED: Show pin count instead of flag count -->
                <span v-if="pins.length > 0"> • {{ pins.length }} pin(s) added</span>
              </div>
            </div>
          </div>

          <div class="header-right">
            <q-btn
              icon="close"
              flat
              round
              dense
              v-close-popup
              @click="handleClose"
            />
          </div>
        </div>
      </q-card-section>

      <!-- Main Content -->
      <q-card-section class="dialog-content">
        <div class="capture-container">
          <!-- Photo Preview Section with Fabric Canvas -->
          <div class="photo-preview-section">
            <!-- ✅ NEW: Canvas container for Fabric.js -->
            <div class="preview-canvas-container" ref="canvasContainer">
              <!-- Hidden image for Fabric to render -->
              <img
                v-if="imageData?.dataUrl"
                ref="hiddenImage"
                :src="imageData.dataUrl"
                style="display: none;"
                @load="handleImageLoad"
              />

              <!-- Fabric Canvas -->
              <canvas
                ref="fabricCanvas"
                class="fabric-canvas"
              ></canvas>

              <!-- ✅ NEW: Tap instruction -->
              <div v-if="!pins.length && imageData?.dataUrl && !isLoadingCanvas" class="tap-instruction">
                <q-icon name="touch_app" size="24px" />
                <span>Tap anywhere to add pins</span>
              </div>

              <!-- Loading state -->
              <div v-if="isLoadingCanvas" class="canvas-loading">
                <q-spinner color="primary" size="md" />
              </div>

              <!-- Placeholder when no image -->
              <div v-if="!imageData?.dataUrl" class="preview-placeholder">
                <q-icon name="image" size="64px" color="grey-5" />
                <p class="text-grey-6 q-mt-md">No image to preview</p>
              </div>
            </div>
          </div>

          <!-- Content Section -->
          <div class="content-section">
            <!-- Photo Info Card -->
            <q-card v-if="imageData" class="photo-info-card">
              <q-card-section>
                <div class="row items-center no-wrap">
                  <div class="col">
                    <div class="text-subtitle2">Photo Information</div>
                    <div class="text-caption text-grey-6">
                      Source: {{ getSourceDescription() }}
                    </div>
                  </div>
                  <div class="col-auto">
                    <q-btn
                      flat
                      round
                      icon="info"
                      size="sm"
                      color="primary"
                    >
                      <q-tooltip>
                        <div>
                          <div><strong>Source:</strong> {{ getSourceDescription() }}</div>
                          <div><strong>Captured:</strong> {{ formatDateTime(new Date()) }}</div>
                          <div v-if="getEstimatedFileSize(imageData.dataUrl)">
                            <strong>Size:</strong> ~{{ getEstimatedFileSize(imageData.dataUrl).kb }} KB
                          </div>
                        </div>
                      </q-tooltip>
                    </q-btn>
                  </div>
                </div>
              </q-card-section>
            </q-card>

            <!-- Form Section -->
            <div class="form-section">
              <q-form @submit="handleSave" class="capture-form">
                <!-- Quick Action Chips -->
                <div class="quick-actions">
                  <div class="section-title">
                    <q-icon name="flash_on" class="q-mr-sm" />
                    Quick Setup
                  </div>
                  <div class="action-chips">
                    <q-chip
                      clickable
                      @click="applyQuickSettings('progress')"
                      color="primary"
                      text-color="white"
                      icon="timeline"
                    >
                      Progress Photo
                    </q-chip>
                    <q-chip
                      clickable
                      @click="applyQuickSettings('issue')"
                      color="negative"
                      text-color="white"
                      icon="report_problem"
                    >
                      Issue Found
                    </q-chip>
                    <q-chip
                      clickable
                      @click="applyQuickSettings('before')"
                      color="info"
                      text-color="white"
                      icon="schedule"
                    >
                      Before Work
                    </q-chip>
                    <q-chip
                      clickable
                      @click="applyQuickSettings('after')"
                      color="positive"
                      text-color="white"
                      icon="check_circle"
                    >
                      After Work
                    </q-chip>
                  </div>
                </div>

                <!-- ✅ NEW: Pins List (replaces flags list) -->
                <div class="pins-list" v-if="pins.length > 0">
                  <div class="section-title">
                    <q-icon name="push_pin" class="q-mr-sm" />
                    Pins ({{ pins.length }})
                  </div>
                  <div class="pin-items">
                    <q-list dense>
                      <q-item
                        v-for="pin in pins"
                        :key="pin.id"
                        class="pin-item"
                      >
                        <q-item-section avatar>
                          <div class="pin-color-indicator" :style="{ backgroundColor: getPinColorHex(pin.color) }">
                            {{ pin.displayOrder }}
                          </div>
                        </q-item-section>
                        <q-item-section>
                          <q-item-label>{{ formatPinColor(pin.color) }} Pin #{{ pin.displayOrder }}</q-item-label>
                          <q-item-label caption>
                            Position: {{ Math.round(pin.position.normalizedX * 100) }}%, {{ Math.round(pin.position.normalizedY * 100) }}%
                          </q-item-label>
                        </q-item-section>
                        <q-item-section side>
                          <q-btn
                            icon="delete"
                            flat
                            round
                            dense
                            size="sm"
                            @click="removePin(pin.id)"
                            color="negative"
                          >
                            <q-tooltip>Remove Pin</q-tooltip>
                          </q-btn>
                        </q-item-section>
                      </q-item>
                    </q-list>
                  </div>
                </div>

                <!-- Title -->
                <div class="form-group">
                  <q-input
                    v-model="formData.title"
                    label="Title *"
                    placeholder="Enter a title for this photo..."
                    outlined
                    maxlength="100"
                    counter
                    :rules="[val => !!val.trim() || 'Title is required']"
                    class="q-mb-md"
                  >
                    <template v-slot:prepend>
                      <q-icon name="title" />
                    </template>
                  </q-input>
                </div>

                <!-- Description -->
                <div class="form-group">
                  <q-input
                    v-model="formData.description"
                    label="Description"
                    placeholder="Add a description or notes about this photo..."
                    outlined
                    type="textarea"
                    rows="3"
                    counter
                    maxlength="500"
                    class="q-mb-md"
                  >
                    <template v-slot:prepend>
                      <q-icon name="subject" />
                    </template>
                  </q-input>
                </div>

                <!-- Category -->
                <div class="form-group">
                  <q-select
                    v-model="formData.mediaCategory"
                    :options="categoryOptions"
                    label="Category"
                    outlined
                    emit-value
                    map-options
                    class="q-mb-md"
                  >
                    <template v-slot:prepend>
                      <q-icon name="folder" />
                    </template>
                  </q-select>
                </div>

                <!-- Tags -->
                <div class="form-group">
                  <q-input
                    v-model="tagsInput"
                    label="Tags"
                    placeholder="Add tags separated by commas..."
                    outlined
                    class="q-mb-md"
                    @blur="processTags"
                    @keyup.enter="processTags"
                  >
                    <template v-slot:prepend>
                      <q-icon name="local_offer" />
                    </template>
                  </q-input>

                  <div v-if="formData.tags.length > 0" class="tags-display">
                    <q-chip
                      v-for="(tag, index) in formData.tags"
                      :key="tag"
                      removable
                      @remove="removeTag(index)"
                      color="primary"
                      text-color="white"
                      size="sm"
                    >
                      {{ tag }}
                    </q-chip>
                  </div>
                </div>

                <!-- Visibility -->
                <div class="form-group">
                  <div class="section-title">Visibility</div>
                  <div class="visibility-options">
                    <q-radio
                      v-model="formData.isPublic"
                      :val="true"
                      label="Public"
                      color="primary"
                    />
                    <q-radio
                      v-model="formData.isPublic"
                      :val="false"
                      label="Private"
                      color="primary"
                    />
                  </div>
                  <div class="visibility-description">
                    <q-icon
                      :name="formData.isPublic ? 'public' : 'lock'"
                      size="20px"
                      :color="formData.isPublic ? 'positive' : 'warning'"
                      class="q-mr-sm"
                    />
                    <span class="text-caption">
                      {{ formData.isPublic ? 'Visible to all team members' : 'Only visible to you and project admins' }}
                    </span>
                  </div>
                </div>

                <!-- Form Actions -->
                <div class="form-actions">
                  <q-btn
                    label="Retake"
                    icon="camera_alt"
                    flat
                    @click="handleRetake"
                  />
                  <q-btn
                    label="Cancel"
                    flat
                    @click="handleClose"
                  />
                  <q-btn
                    label="Save Photo"
                    type="submit"
                    color="primary"
                    icon="save"
                    :loading="isSaving"
                    :disable="!canSave"
                  />
                </div>
              </q-form>
            </div>
          </div>
        </div>
      </q-card-section>
    </q-card>

    <!-- ✅ NEW: Pin Color Speed Dial (shown on canvas tap) -->
    <q-fab
      v-if="showPinSpeedDial"
      v-model="showPinSpeedDial"
      icon="push_pin"
      direction="up"
      color="primary"
      :style="speedDialStyle"
      class="pin-speed-dial"
      @hide="hidePinSpeedDial"
    >
      <q-fab-action
        v-for="color in PIN_COLOR_OPTIONS"
        :key="color.value"
        :color="color.fabricColor"
        icon="push_pin"
        :label="color.label"
        @click="addPin(color.value)"
      />
    </q-fab>
  </q-dialog>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { Canvas, Circle, Group, FabricImage, Text } from 'fabric' // ✅ NEW: Import Fabric
import { useGalleryStore } from 'stores/gallery'
import { usePdfPinStore } from 'stores/pdf-pin' // ✅ NEW: Import pin store
import { GALLERY_CATEGORIES } from 'src/utils/file'
import { showError, showSuccess } from 'src/utils/notification'
import { PIN_COLORS } from 'src/constants/pdf-pin.constants' // ✅ NEW: Import pin constants

// Props
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  imageData: {
    type: Object,
    required: true
  },
  nodeId: {
    type: String,
    required: true
  }
})

// Emits
const emit = defineEmits([
  'update:modelValue',
  'saved',
  'close',
  'retake'
])

// Stores
const galleryStore = useGalleryStore()
const pdfPinStore = usePdfPinStore() // ✅ NEW

// Refs
const canvasContainer = ref(null) // ✅ NEW
const fabricCanvas = ref(null) // ✅ NEW
const hiddenImage = ref(null) // ✅ NEW
const canvas = ref(null) // ✅ NEW: Fabric canvas instance

// State
const isOpen = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const isSaving = ref(false)
const isLoadingCanvas = ref(false) // ✅ NEW

// ✅ NEW: Pin functionality
const pins = ref([])
const showPinSpeedDial = ref(false)
const speedDialPosition = ref({ x: 0, y: 0 })
const imageObject = ref(null) // Fabric image object
const pinCounter = ref(0) // For display order numbering

// ✅ NEW: Pin color options (5 colors as specified)
const PIN_COLOR_OPTIONS = [
  { value: 'RED', label: 'Red', fabricColor: 'red', hex: PIN_COLORS.RED.hex },
  { value: 'BLUE', label: 'Blue', fabricColor: 'blue', hex: PIN_COLORS.BLUE.hex },
  { value: 'GREEN', label: 'Green', fabricColor: 'green', hex: PIN_COLORS.GREEN.hex },
  { value: 'YELLOW', label: 'Yellow', fabricColor: 'yellow', hex: PIN_COLORS.YELLOW.hex },
  { value: 'ORANGE', label: 'Orange', fabricColor: 'orange', hex: PIN_COLORS.ORANGE.hex }
]

// Form data
const formData = ref({
  title: '',
  description: '',
  mediaCategory: GALLERY_CATEGORIES.PROGRESS,
  isPublic: true,
  sortOrder: 0,
  tags: []
})

const tagsInput = ref('')

// Options
const categoryOptions = [
  {
    label: 'Progress',
    value: GALLERY_CATEGORIES.PROGRESS,
    icon: 'timeline',
    color: 'primary',
    description: 'Construction progress photos'
  },
  {
    label: 'Issues',
    value: GALLERY_CATEGORIES.ISSUE,
    icon: 'report_problem',
    color: 'negative',
    description: 'Problems and defects'
  },
  {
    label: 'Before',
    value: GALLERY_CATEGORIES.BEFORE,
    icon: 'schedule',
    color: 'info',
    description: 'Before work starts'
  },
  {
    label: 'After',
    value: GALLERY_CATEGORIES.AFTER,
    icon: 'check_circle',
    color: 'positive',
    description: 'After work completion'
  },
  {
    label: 'Blueprint',
    value: GALLERY_CATEGORIES.BLUEPRINT,
    icon: 'architecture',
    color: 'secondary',
    description: 'Plans and blueprints'
  }
]

// Computed
const canSave = computed(() => {
  return formData.value.title.trim() && props.imageData?.dataUrl && !isSaving.value
})

// ✅ NEW: Speed dial positioning
const speedDialStyle = computed(() => ({
  position: 'fixed',
  left: `${speedDialPosition.value.x}px`,
  top: `${speedDialPosition.value.y}px`,
  zIndex: 9999
}))

// ✅ NEW: Initialize Fabric Canvas
const initializeCanvas = async () => {
  if (!fabricCanvas.value || !props.imageData?.dataUrl) return

  isLoadingCanvas.value = true

  try {
    // Create Fabric canvas
    canvas.value = new Canvas(fabricCanvas.value, {
      selection: false, // Disable multi-select
      preserveObjectStacking: true,
      enableRetinaScaling: true
    })

    // Load image
    await loadImageToCanvas()

    // Setup canvas events
    setupCanvasEvents()

  } catch (error) {
    console.error('Error initializing canvas:', error)
    showError('Failed to initialize canvas')
  } finally {
    isLoadingCanvas.value = false
  }
}

// ✅ NEW: Load image to canvas
const loadImageToCanvas = async () => {
  return new Promise((resolve, reject) => {
    const imgElement = hiddenImage.value

    if (!imgElement || !imgElement.complete) {
      reject(new Error('Image not loaded'))
      return
    }

    try {
      const fabricImage = new FabricImage(imgElement, {
        selectable: false,
        evented: false,
        left: 0,
        top: 0
      })

      canvas.value.add(fabricImage)
      imageObject.value = fabricImage

      // Fit canvas to container
      nextTick(() => {
        fitCanvasToContainer()
        resolve()
      })
    } catch (error) {
      reject(error)
    }
  })
}

// ✅ NEW: Fit canvas to container
const fitCanvasToContainer = () => {
  if (!canvas.value || !canvasContainer.value || !imageObject.value) return

  const container = canvasContainer.value
  const containerWidth = container.clientWidth
  const containerHeight = container.clientHeight
  const imgWidth = imageObject.value.width
  const imgHeight = imageObject.value.height

  // Calculate scale to fit
  const scaleX = containerWidth / imgWidth
  const scaleY = containerHeight / imgHeight
  const scale = Math.min(scaleX, scaleY, 1) // Don't scale up

  // Set canvas dimensions
  canvas.value.setDimensions({
    width: containerWidth,
    height: containerHeight
  })

  // Scale and center image
  imageObject.value.set({
    scaleX: scale,
    scaleY: scale,
    left: (containerWidth - (imgWidth * scale)) / 2,
    top: (containerHeight - (imgHeight * scale)) / 2
  })

  canvas.value.requestRenderAll()
}

// ✅ NEW: Setup canvas events
const setupCanvasEvents = () => {
  if (!canvas.value) return

  canvas.value.on('mouse:down', (event) => {
    if (!event.target || event.target === imageObject.value) {
      // Clicked on empty space or image
      const pointer = canvas.value.getPointer(event.e)
      handleCanvasTap(pointer.x, pointer.y, event.e.clientX, event.e.clientY)
    }
  })
}

// ✅ NEW: Handle canvas tap
const handleCanvasTap = (canvasX, canvasY, screenX, screenY) => {
  if (!imageObject.value) return

  // Check if tap is within image bounds
  const imgLeft = imageObject.value.left
  const imgTop = imageObject.value.top
  const imgWidth = imageObject.value.width * imageObject.value.scaleX
  const imgHeight = imageObject.value.height * imageObject.value.scaleY

  if (canvasX < imgLeft || canvasX > imgLeft + imgWidth ||
      canvasY < imgTop || canvasY > imgTop + imgHeight) {
    return // Tap outside image
  }

  // Store tap position for speed dial
  speedDialPosition.value = { x: screenX, y: screenY }
  showPinSpeedDial.value = true
}

// ✅ NEW: Add pin
const addPin = (colorValue) => {
  if (!imageObject.value || !canvas.value) return

  const imgLeft = imageObject.value.left
  const imgTop = imageObject.value.top
  const imgWidth = imageObject.value.width * imageObject.value.scaleX
  const imgHeight = imageObject.value.height * imageObject.value.scaleY

  // Get tap position on canvas
  const pointer = canvas.value.getPointer({ clientX: speedDialPosition.value.x, clientY: speedDialPosition.value.y })

  // Calculate normalized position (0-1 scale)
  const normalizedX = (pointer.x - imgLeft) / imgWidth
  const normalizedY = (pointer.y - imgTop) / imgHeight

  // Validate bounds
  if (normalizedX < 0 || normalizedX > 1 || normalizedY < 0 || normalizedY > 1) {
    showError('Pin placement out of bounds')
    hidePinSpeedDial()
    return
  }

  // Create pin data
  pinCounter.value++
  const pin = {
    id: `temp-pin-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`,
    color: colorValue,
    displayOrder: pinCounter.value,
    position: {
      normalizedX,
      normalizedY
    }
  }

  pins.value.push(pin)

  // Create pin visual on canvas
  createPinVisual(pin, pointer.x, pointer.y, colorValue)

  hidePinSpeedDial()
  showSuccess(`${formatPinColor(colorValue)} pin added`)
}

// ✅ NEW: Create pin visual on canvas
const createPinVisual = (pin, x, y, colorValue) => {
  const colorOption = PIN_COLOR_OPTIONS.find(c => c.value === colorValue)
  if (!colorOption) return

  // Create pin circle
  const pinCircle = new Circle({
    left: x,
    top: y,
    radius: 12,
    fill: colorOption.hex,
    stroke: 'white',
    strokeWidth: 2,
    shadow: 'rgba(0,0,0,0.3) 2px 2px 4px',
    selectable: false,
    evented: false,
    originX: 'center',
    originY: 'center'
  })

  // Create pin number text
  const pinText = new Text(pin.displayOrder.toString(), {
    left: x,
    top: y,
    fontSize: 10,
    fill: 'white',
    fontWeight: 'bold',
    textAlign: 'center',
    originX: 'center',
    originY: 'center',
    selectable: false,
    evented: false
  })

  // Group pin and text
  const pinGroup = new Group([pinCircle, pinText], {
    left: x,
    top: y,
    originX: 'center',
    originY: 'center',
    selectable: false,
    evented: false
  })

  pinGroup.pinId = pin.id

  canvas.value.add(pinGroup)
  canvas.value.requestRenderAll()
}

// ✅ NEW: Remove pin
const removePin = (pinId) => {
  // Remove from pins array
  const index = pins.value.findIndex(p => p.id === pinId)
  if (index > -1) {
    pins.value.splice(index, 1)
  }

  // Remove from canvas
  const objects = canvas.value.getObjects()
  const pinObject = objects.find(obj => obj.pinId === pinId)
  if (pinObject) {
    canvas.value.remove(pinObject)
    canvas.value.requestRenderAll()
  }

  showSuccess('Pin removed')
}

// ✅ NEW: Hide speed dial
const hidePinSpeedDial = () => {
  showPinSpeedDial.value = false
}

// Form methods
const initializeForm = () => {
  const now = new Date()
  formData.value = {
    title: `Photo ${now.toLocaleDateString()} ${now.toLocaleTimeString()}`,
    description: '',
    mediaCategory: GALLERY_CATEGORIES.PROGRESS,
    isPublic: true,
    sortOrder: 0,
    tags: []
  }

  // ✅ CHANGED: Reset pins instead of flags
  pins.value = []
  pinCounter.value = 0
  tagsInput.value = ''
}

const applyQuickSettings = (type) => {
  switch (type) {
    case 'progress':
      formData.value.mediaCategory = GALLERY_CATEGORIES.PROGRESS
      formData.value.title = `Progress Photo ${new Date().toLocaleDateString()}`
      formData.value.tags = ['progress', 'construction']
      break
    case 'issue':
      formData.value.mediaCategory = GALLERY_CATEGORIES.ISSUE
      formData.value.title = `Issue Found ${new Date().toLocaleDateString()}`
      formData.value.tags = ['issue', 'problem']
      formData.value.isPublic = false
      break
    case 'before':
      formData.value.mediaCategory = GALLERY_CATEGORIES.BEFORE
      formData.value.title = `Before Work ${new Date().toLocaleDateString()}`
      formData.value.tags = ['before', 'baseline']
      break
    case 'after':
      formData.value.mediaCategory = GALLERY_CATEGORIES.AFTER
      formData.value.title = `After Work ${new Date().toLocaleDateString()}`
      formData.value.tags = ['after', 'completed']
      break
  }

  tagsInput.value = formData.value.tags.join(', ')
}

const processTags = () => {
  if (tagsInput.value.trim()) {
    formData.value.tags = tagsInput.value
      .split(',')
      .map(tag => tag.trim())
      .filter(tag => tag.length > 0)
      .filter((tag, index, arr) => arr.indexOf(tag) === index)
  }
}

const removeTag = (index) => {
  formData.value.tags.splice(index, 1)
  tagsInput.value = formData.value.tags.join(', ')
}

// ✅ MODIFIED: Handle save with pin creation
const handleSave = async () => {
  try {
    isSaving.value = true

    // Convert image data to blob and file
    const response = await fetch(props.imageData.dataUrl)
    const blob = await response.blob()
    const extension = props.imageData.format === 'png' ? 'png' : 'jpg'
    const fileName = `${formData.value.title.replace(/[^a-zA-Z0-9]/g, '_')}.${extension}`
    const file = new File([blob], fileName, { type: `image/${props.imageData.format}` })

    // Prepare upload data
    const uploadData = {
      nodeId: props.nodeId,
      mediaCategory: formData.value.mediaCategory,
      caption: formData.value.description,
      isPublic: formData.value.isPublic,
      sortOrder: formData.value.sortOrder,
      metadata: {
        title: formData.value.title,
        tags: formData.value.tags.join(','),
        captureSource: props.imageData.source,
        captureDirection: props.imageData.direction,
        capturedAt: new Date().toISOString(),
        pinCount: pins.value.length // Store pin count in metadata
      }
    }

    // 1. Upload the image
    const uploadResult = await galleryStore.uploadSingleFile(file, uploadData)
    const imageRecCode = uploadResult.results[0].recCode

    // 2. Create pins (if any)
    let failedPinCount = 0
    for (const pin of pins.value) {
      try {
        const pinData = {
          nodeGalleryId: imageRecCode,
          pinColor: pin.color,
          pinType: 'NOTE', // Always NOTE for on-the-fly pins
          pdfCoordinates: {
            normalizedX: pin.position.normalizedX,
            normalizedY: pin.position.normalizedY,
            percentageX: pin.position.normalizedX * 100,
            percentageY: pin.position.normalizedY * 100,
            page: 1, // Always 1 for images
            objectType: 'pin'
          }
        }

        await pdfPinStore.createPin(pinData)
      } catch (error) {
        console.error(`Failed to create pin ${pin.displayOrder}:`, error)
        failedPinCount++
      }
    }

    // Show appropriate success/error message
    if (failedPinCount === 0) {
      showSuccess('Photo and pins saved successfully')
    } else if (failedPinCount < pins.value.length) {
      showError(`Photo saved, but ${failedPinCount} pin(s) failed to save`)
    } else if (pins.value.length > 0) {
      showError('Photo saved, but all pins failed to save')
    } else {
      showSuccess('Photo saved successfully')
    }

    emit('saved')
  } catch (error) {
    console.error('Error saving photo:', error)
    showError('Failed to save photo')
  } finally {
    isSaving.value = false
  }
}

const handleRetake = () => {
  emit('retake')
  handleClose()
}

const handleClose = () => {
  // Dispose canvas
  if (canvas.value) {
    canvas.value.dispose()
    canvas.value = null
  }
  emit('close')
}

// Utility methods
const getEstimatedFileSize = (dataUrl) => {
  if (!dataUrl) return null
  const base64 = dataUrl.split(',')[1]
  const sizeInBytes = (base64.length * 3) / 4
  return {
    bytes: Math.round(sizeInBytes),
    kb: Math.round(sizeInBytes / 1024),
    mb: Math.round((sizeInBytes / 1024 / 1024) * 100) / 100
  }
}

const getSourceDescription = () => {
  if (!props.imageData) return 'Unknown'

  if (props.imageData.source === 'camera') {
    const direction = props.imageData.direction === 'front' ? 'Front' : 'Back'
    return `${direction} Camera`
  } else if (props.imageData.source === 'gallery') {
    return 'Photo Library'
  }

  return 'Camera'
}

const formatDateTime = (date) => {
  return date.toLocaleString()
}

// ✅ NEW: Format pin color
const formatPinColor = (colorValue) => {
  const colorOption = PIN_COLOR_OPTIONS.find(c => c.value === colorValue)
  return colorOption?.label || colorValue
}

// ✅ NEW: Get pin color hex
const getPinColorHex = (colorValue) => {
  const colorOption = PIN_COLOR_OPTIONS.find(c => c.value === colorValue)
  return colorOption?.hex || '#FF0000'
}

// ✅ NEW: Handle image load
const handleImageLoad = async () => {
  console.log('=== IMAGE LOAD STARTED ===')
  console.log('Image data:', props.imageData)
  console.log('Fabric Canvas available?', !!Canvas)

  try {
    await nextTick()
    console.log('After nextTick')
    await initializeCanvas()
    console.log('Canvas initialized successfully')
  } catch (error) {
    console.error('Canvas initialization failed:', error)
  }
}

// Watchers
watch(() => props.modelValue, (newValue) => {
  if (newValue) {
    initializeForm()
  }
})

// Lifecycle
onMounted(() => {
  if (props.modelValue) {
    initializeForm()
  }

  // Handle window resize
  window.addEventListener('resize', fitCanvasToContainer)
})

onUnmounted(() => {
  if (canvas.value) {
    canvas.value.dispose()
  }
  window.removeEventListener('resize', fitCanvasToContainer)
})
</script>

<style lang="scss" scoped>
// ✅ MODIFIED: Canvas-specific styles
.camera-capture-dialog {
  .capture-dialog-card {
    height: 100vh;
    display: flex;
    flex-direction: column;
    overflow: hidden;
  }
}

.dialog-header {
  background: linear-gradient(135deg, #26a69a 0%, #00897b 100%);
  color: white;
  padding: 24px;
  flex-shrink: 0;
  z-index: 10;

  .header-content {
    display: flex;
    align-items: center;
    justify-content: space-between;

    .header-left {
      display: flex;
      align-items: center;
    }
  }
}

.dialog-content {
  flex: 1;
  overflow: hidden;
  padding: 0;
  display: flex;
  flex-direction: column;
}

.capture-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
}

.photo-preview-section {
  background: #f8f9fa;
  border-bottom: 1px solid #e0e0e0;
  flex-shrink: 0;
  overflow: hidden;
}

// ✅ NEW: Canvas container styles
.preview-canvas-container {
  position: relative;
  padding: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 300px;
  max-height: 50vh;
  background: white;
  margin: 24px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;

  .fabric-canvas {
    max-width: 100%;
    max-height: 100%;
  }

  .canvas-loading {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    text-align: center;
  }

  .preview-placeholder {
    text-align: center;
    color: #999;
  }

  .tap-instruction {
    position: absolute;
    bottom: 16px;
    left: 50%;
    transform: translateX(-50%);
    background: rgba(0, 0, 0, 0.7);
    color: white;
    padding: 8px 16px;
    border-radius: 20px;
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    animation: fadeInOut 3s ease-in-out infinite;
    z-index: 50;
    pointer-events: none;
  }
}

.content-section {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.photo-info-card {
  margin: 24px 24px 0;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  flex-shrink: 0;
  overflow: hidden;
}

.form-section {
  padding: 24px;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

.capture-form {
  max-width: 600px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

// ✅ NEW: Pins list styles (replaces flags-list)
.pins-list {
  margin-bottom: 32px;
  flex-shrink: 0;

  .section-title {
    font-size: 16px;
    font-weight: 500;
    margin-bottom: 16px;
    display: flex;
    align-items: center;
    color: #424242;
  }

  .pin-items {
    background: white;
    border-radius: 8px;
    max-height: 200px;
    overflow-y: auto;
    border: 1px solid #e0e0e0;
  }

  .pin-item {
    border-bottom: 1px solid #e0e0e0;

    &:last-child {
      border-bottom: none;
    }

    &:hover {
      background: #f5f5f5;
    }

    .pin-color-indicator {
      width: 24px;
      height: 24px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-weight: bold;
      font-size: 10px;
      border: 2px solid white;
      box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
    }
  }
}

.form-group {
  transition: margin-bottom 0.3s ease;
  margin-bottom: 24px;

  &:last-child {
    margin-bottom: 0;
  }
}

.section-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  color: #424242;
}

.quick-actions {
  margin-bottom: 32px;
  flex-shrink: 0;

  .action-chips {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
}

.tags-display {
  margin-top: 8px;
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.form-actions {
  display: flex;
  gap: 12px;
  align-items: center;
  justify-content: flex-end;
  padding-top: 24px;
  border-top: 1px solid #e0e0e0;
  margin-top: 32px;
  flex-shrink: 0;
  position: sticky;
  bottom: 0;
  background: white;
  z-index: 5;
}

.visibility-options {
  display: flex;
  gap: 24px;
  padding: 8px 0;
  flex-wrap: wrap;
}

.visibility-description {
  display: flex;
  align-items: center;
  margin-top: 8px;
  padding: 8px 12px;
  background: #f5f5f5;
  border-radius: 4px;
}

// ✅ NEW: Pin speed dial (positioned over canvas)
.pin-speed-dial {
  z-index: 9999 !important;
}

// Animations
@keyframes fadeInOut {
  0%, 100% {
    opacity: 0.7;
  }
  50% {
    opacity: 1;
  }
}

// Responsive design
@media (max-width: 768px) {
  .preview-canvas-container {
    margin: 16px;
    padding: 16px;
    max-height: 40vh;
    min-height: 250px;
  }

  .photo-info-card {
    margin: 16px 16px 0;
  }

  .form-section {
    padding: 16px;
  }

  .capture-form {
    max-width: 100%;
    gap: 20px;
  }

  .action-chips {
    flex-direction: column;

    .q-chip {
      justify-content: flex-start;
    }
  }

  .form-actions {
    flex-direction: column-reverse;
    gap: 8px;

    .q-btn {
      width: 100%;
    }
  }

  .visibility-options {
    gap: 16px;
    flex-direction: column;
  }

  .pins-list {
    .pin-items {
      max-height: 150px;
    }
  }
}

@media (max-width: 480px) {
  .dialog-header {
    padding: 16px;
  }

  .preview-canvas-container {
    margin: 12px;
    padding: 12px;
    min-height: 200px;
  }

  .form-section {
    padding: 12px;
  }

  .capture-form {
    gap: 16px;
  }

  .quick-actions {
    .action-chips {
      .q-chip {
        font-size: 12px;
        padding: 6px 12px;
      }
    }
  }

  .pins-list {
    margin-bottom: 20px;

    .pin-items {
      max-height: 120px;
    }
  }
}
</style>
