<template>
  <q-dialog
    v-model="isOpen"
    persistent
    maximized
    transition-show="slide-up"
    transition-hide="slide-down"
    class="video-recording-dialog"
  >
    <q-card class="recording-dialog-card">
      <!-- Header -->
      <q-card-section class="dialog-header">
        <div class="header-content">
          <div class="header-left">
            <q-icon name="videocam" size="24px" class="q-mr-sm" />
            <div>
              <div class="text-h6">
                {{ isRecording ? 'Recording Video' : isPreview ? 'Video Preview' : 'Record Video' }}
              </div>
              <div class="text-caption text-grey-6">
                {{ isRecording ? 'Tap screen to add pins/shapes' : isPreview ? 'Review and add metadata' : 'Tap to start recording' }}
              </div>
            </div>
          </div>

          <div class="header-right">
            <q-btn
              v-if="!isRecording"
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

      <!-- Recording Interface -->
      <q-card-section v-if="!isPreview" class="recording-interface">
        <div class="video-container" ref="videoContainer" @click="handleScreenTap" @touchend.prevent="handleScreenTap">
          <!-- Video Element -->
          <video
            ref="videoElement"
            :srcObject="mediaStream"
            autoplay
            muted
            playsinline
            class="video-preview"
          ></video>

          <!-- Fabric Canvas Overlay -->
          <canvas ref="fabricCanvas" class="recording-canvas" @contextmenu.prevent></canvas>

          <!-- Recording Timer -->
          <div v-if="isRecording" class="recording-timer">
            <q-icon name="fiber_manual_record" color="red" class="recording-dot" />
            <span class="timer-text">{{ formatTime(recordingDuration) }}</span>
          </div>

          <q-fab
            v-if="showSpeedDial"
            v-model="showSpeedDial"
            icon="add"
            direction="up"
            vertical-actions-align="center"
            color="primary"
            class="centered-speed-dial"
            @hide="hideSpeedDial"
            @click.stop
            @touchend.stop
          >
            <!-- Combined actions in a single list -->
            <q-fab-action
              v-for="color in pinColorOptions"
              :key="color.value"
              :style="{ backgroundColor: color.color }"
              icon="push_pin"
              :label="color.label"
              @click.stop="addPinWithColor(color.value, $event)"
              @touchend.stop
              external-label
              label-position="left"
            />

            <q-fab-action
              v-for="shape in shapeTypeOptions"
              :key="shape.value"
              color="grey-7"
              :icon="shape.icon"
              :label="shape.label"
              @click.stop="startDrawingShapeType(shape.value, $event)"
              @touchend.stop
              external-label
              label-position="left"
            />
          </q-fab>

          <!-- Pin/Shape Speed Dial (Centered) -->
          <!-- <q-fab
            v-if="showSpeedDial"
            v-model="showSpeedDial"
            icon="add"
            direction="up"
            color="primary"
            class="centered-speed-dial"
            @hide="hideSpeedDial"
            @click.stop
            @touchend.stop
          >
            <q-fab-action
              v-for="color in pinColorOptions"
              :key="color.value"
              :style="{ backgroundColor: color.color }"
              icon="push_pin"
              :label="color.label"
              @click.stop="addPinWithColor(color.value)"
            />

            <q-separator />

            <q-fab-action
              v-for="shape in shapeTypeOptions"
              :key="shape.value"
              color="grey-7"
              :icon="shape.icon"
              :label="shape.label"
              @click.stop="startDrawingShapeType(shape.value)"
            />
          </q-fab> -->
        </div>

        <!-- Recording Controls -->
        <div class="recording-controls">
          <q-btn
            v-if="!isRecording"
            icon="videocam"
            color="red"
            size="lg"
            round
            @click="startRecording"
            :loading="isInitializing"
            class="record-button"
          >
            <q-tooltip>Start Recording</q-tooltip>
          </q-btn>

          <q-btn
            v-else
            icon="stop"
            color="red"
            size="lg"
            round
            @click="stopRecording"
            class="stop-button"
          >
            <q-tooltip>Stop Recording</q-tooltip>
          </q-btn>
        </div>
      </q-card-section>

      <!-- Preview Interface -->
      <q-card-section v-else class="preview-interface">
        <div class="preview-container">
          <!-- Video Preview with Pins/Shapes -->
          <div class="video-preview-section">
            <div class="video-wrapper" ref="videoWrapper">
              <video
                ref="previewVideoElement"
                :src="recordedVideoUrl"
                controls
                class="preview-video"
                @loadedmetadata="handleVideoLoaded"
                @timeupdate="handleTimeUpdate"
              ></video>

              <!-- Fabric Canvas Overlay for Preview -->
              <canvas ref="previewFabricCanvas" class="preview-canvas"></canvas>
            </div>

            <!-- Video Timeline with Pin/Shape Markers -->
            <div class="video-timeline">
              <div class="timeline-container" ref="timelineContainer">
                <div class="timeline-bar" @click="seekToTime">
                  <div class="timeline-progress" :style="{ width: `${playbackProgress}%` }"></div>

                  <!-- Pin/Shape markers on timeline -->
                  <div
                    v-for="item in allTimelineItems"
                    :key="item.id"
                    class="timeline-marker"
                    :style="{ left: `${(item.timestamp / videoDuration) * 100}%` }"
                    @click.stop="seekToTimestamp(item.timestamp)"
                  >
                    <q-icon
                      :name="item.type === 'pin' ? 'push_pin' : 'crop_square'"
                      :color="getTimelineMarkerColor(item)"
                      size="12px"
                    />
                    <q-tooltip>
                      {{ item.count > 1 ? `${item.count} items` : (item.type === 'pin' ? 'Pin' : 'Shape') }} at {{ formatTime(item.timestamp) }}
                    </q-tooltip>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Form Section -->
          <div class="form-section">
            <!-- Pins/Shapes List -->
            <div class="annotations-list" v-if="pins.length > 0 || shapes.length > 0">
              <div class="section-title">
                <q-icon name="flag" class="q-mr-sm" />
                Annotations ({{ pins.length }} pins, {{ shapes.length }} shapes)
              </div>
              <div class="annotation-items">
                <!-- Pins -->
                <q-item
                  v-for="pin in pins"
                  :key="pin.id"
                  class="annotation-item"
                  clickable
                  @click="openAnnotationNotes(pin)"
                >
                  <q-item-section avatar>
                    <q-icon name="push_pin" :style="{ color: getPinColorHex(pin.color) }" />
                  </q-item-section>
                  <q-item-section>
                    <q-item-label>Pin #{{ pin.displayOrder }}</q-item-label>
                    <q-item-label caption>
                      {{ formatTime(pin.timestamp) }}
                      <span v-if="pin.notes && pin.notes.length > 0"> - {{ pin.notes.length }} notes</span>
                    </q-item-label>
                  </q-item-section>
                  <q-item-section side>
                    <q-btn
                      icon="delete"
                      flat
                      dense
                      round
                      size="sm"
                      @click.stop="removeAnnotation(pin.id, 'pin')"
                    />
                  </q-item-section>
                </q-item>

                <!-- Shapes -->
                <q-item
                  v-for="shape in shapes"
                  :key="shape.id"
                  class="annotation-item"
                  clickable
                  @click="openAnnotationNotes(shape)"
                >
                  <q-item-section avatar>
                    <q-icon name="crop_square" :style="{ color: shape.style.stroke }" />
                  </q-item-section>
                  <q-item-section>
                    <q-item-label>{{ getShapeLabel(shape.shapeType) }}</q-item-label>
                    <q-item-label caption>
                      {{ formatTime(shape.timestamp) }}
                      <span v-if="shape.notes && shape.notes.length > 0"> - {{ shape.notes.length }} notes</span>
                    </q-item-label>
                  </q-item-section>
                  <q-item-section side>
                    <q-btn
                      icon="delete"
                      flat
                      dense
                      round
                      size="sm"
                      @click.stop="removeAnnotation(shape.id, 'shape')"
                    />
                  </q-item-section>
                </q-item>
              </div>
            </div>

            <!-- Video Form -->
            <q-form @submit="handleSave" class="video-form">
              <div class="form-group">
                <q-input
                  v-model="videoData.title"
                  label="Title *"
                  outlined
                  dense
                  :rules="[val => !!val || 'Title is required']"
                />
              </div>

              <div class="form-group">
                <q-input
                  v-model="videoData.description"
                  label="Description"
                  type="textarea"
                  outlined
                  rows="3"
                  dense
                />
              </div>

              <div class="form-group">
                <q-select
                  v-model="videoData.category"
                  label="Category"
                  :options="categoryOptions"
                  emit-value
                  map-options
                  outlined
                  dense
                />
              </div>

              <div class="form-group">
                <q-input
                  v-model="videoData.tags"
                  label="Tags (comma-separated)"
                  outlined
                  dense
                  placeholder="tag1, tag2, tag3"
                />
              </div>

              <div class="form-group">
                <div class="form-label">Visibility</div>
                <div class="visibility-options">
                  <q-radio
                    v-model="videoData.isPublic"
                    :val="true"
                    label="Public"
                    color="primary"
                  />
                  <q-radio
                    v-model="videoData.isPublic"
                    :val="false"
                    label="Private"
                    color="primary"
                  />
                </div>
              </div>

              <!-- Form Actions -->
              <div class="form-actions">
                <q-btn
                  label="Retake"
                  icon="videocam"
                  flat
                  @click="retakeVideo"
                  class="q-mr-sm"
                />
                <q-btn
                  label="Cancel"
                  flat
                  @click="handleClose"
                  class="q-mr-sm"
                />
                <q-btn
                  label="Save Video"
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
      </q-card-section>
    </q-card>

    <!-- Annotation Notes Modal -->
    <q-dialog v-model="showAnnotationNotesModal" persistent>
      <q-card style="min-width: 400px; max-width: 600px;">
        <q-card-section>
          <div class="text-h6">
            {{ selectedAnnotation?.type === 'pin' ? `Pin #${selectedAnnotation.displayOrder}` : getShapeLabel(selectedAnnotation?.shapeType) }} Notes
          </div>
          <div class="text-caption text-grey-6">
            At {{ formatTime(selectedAnnotation?.timestamp) }}
          </div>
        </q-card-section>

        <q-separator />

        <q-card-section style="max-height: 60vh" class="scroll">
          <!-- Existing Notes -->
          <div v-if="selectedAnnotation?.notes && selectedAnnotation.notes.length > 0" class="existing-notes q-mb-lg">
            <div class="text-subtitle2 text-weight-medium q-mb-sm">Existing Notes ({{ selectedAnnotation.notes.length }}):</div>
            <q-list bordered separator class="rounded-borders">
              <q-item v-for="(note, index) in selectedAnnotation.notes" :key="index" class="note-item">
                <q-item-section>
                  <q-item-label class="text-weight-medium">{{ note.subject || 'Untitled Note' }}</q-item-label>
                  <q-item-label caption class="q-mt-xs">
                    <div v-html="note.noteContent"></div>
                  </q-item-label>
                </q-item-section>
                <q-item-section side>
                  <q-btn
                    icon="delete"
                    flat
                    dense
                    round
                    size="sm"
                    color="negative"
                    @click="deleteAnnotationNote(index)"
                  />
                </q-item-section>
              </q-item>
            </q-list>
          </div>

          <!-- Add New Note -->
          <div class="new-note-section">
            <div class="text-subtitle2 text-weight-medium q-mb-sm">Add New Note:</div>
            <NoteEditor
              v-if="showAnnotationNotesModal"
              :users="projectUsers"
              v-model="annotationNoteData"
              @save-note="handleAnnotationNoteSave"
              @cancel-note="closeAnnotationNotes"
            />
          </div>
        </q-card-section>
      </q-card>
    </q-dialog>
  </q-dialog>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { useGalleryStore } from 'stores/gallery'
import { GALLERY_CATEGORIES } from 'src/utils/file'
import { showError, showSuccess } from 'src/utils/notification'
import NoteEditor from './NoteEditorOld.vue'
import { Canvas, Circle, Group, Text, Rect, Polygon, Pattern } from 'fabric'
import {
  SHAPE_TYPES,
  FILL_PATTERNS,
  SHAPE_COLORS,
  SHAPE_DEFAULTS,
  PIN_COLORS
} from 'src/constants/pdf-pin.constants'
import { usePdfPinStore } from 'src/stores/pdf-pin'

// Props
const props = defineProps({
  nodeId: {
    type: String,
    required: true
  },
  modelValue: {
    type: Boolean,
    default: false
  },
  projectUsers: {
    type: Array,
    default: () => []
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'saved', 'close'])

// Store
const galleryStore = useGalleryStore()
const pdfPinStore = usePdfPinStore()

// Refs - Video
const videoElement = ref(null)
const previewVideoElement = ref(null)
const videoContainer = ref(null)
const videoWrapper = ref(null)
const timelineContainer = ref(null)

// Refs - Canvas
const fabricCanvas = ref(null)
const previewFabricCanvas = ref(null)
const canvas = ref(null)
const previewCanvas = ref(null)

// State - Recording
const isOpen = ref(false)
const isInitializing = ref(false)
const isRecording = ref(false)
const isPreview = ref(false)
const isSaving = ref(false)
const mediaStream = ref(null)
const mediaRecorder = ref(null)
const recordedChunks = ref([])
const recordedVideoUrl = ref(null)
const recordingDuration = ref(0)
const recordingTimer = ref(null)
const videoDuration = ref(0)
const playbackProgress = ref(0)

// State - Annotations
const pins = ref([])
const shapes = ref([])
const showSpeedDial = ref(false)
const tapPosition = ref({ x: 0, y: 0 })
const isDrawingShape = ref(false)
const drawingShape = ref(null)
const shapeStartPoint = ref(null)
const selectedShapeType = ref(SHAPE_TYPES.RECTANGLE.value)
const selectedShapeColor = ref(PIN_COLORS.RED.value)

// State - Notes
const showAnnotationNotesModal = ref(false)
const selectedAnnotation = ref(null)
const annotationNoteData = ref({
  subject: '',
  noteContent: '',
  mentions: []
})

// Video dimensions
const videoWidth = ref(0)
const videoHeight = ref(0)

// Video form data
const videoData = ref({
  title: '',
  description: '',
  category: GALLERY_CATEGORIES.PROGRESS,
  tags: '',
  isPublic: true
})

// Pin/Shape Options
const pinColorOptions = [
  { value: 'RED', label: 'Red', color: PIN_COLORS.RED.hex },
  { value: 'BLUE', label: 'Blue', color: PIN_COLORS.BLUE.hex },
  { value: 'GREEN', label: 'Green', color: PIN_COLORS.GREEN.hex },
  { value: 'YELLOW', label: 'Yellow', color: PIN_COLORS.YELLOW.hex },
  { value: 'ORANGE', label: 'Orange', color: PIN_COLORS.ORANGE.hex }
]

const shapeTypeOptions = [
  { value: SHAPE_TYPES.RECTANGLE.value, label: 'Rectangle', icon: SHAPE_TYPES.RECTANGLE.icon },
  { value: SHAPE_TYPES.CIRCLE.value, label: 'Circle', icon: SHAPE_TYPES.CIRCLE.icon },
  { value: SHAPE_TYPES.SQUARE.value, label: 'Square', icon: SHAPE_TYPES.SQUARE.icon },
  { value: SHAPE_TYPES.TRIANGLE.value, label: 'Triangle', icon: SHAPE_TYPES.TRIANGLE.icon }
]

// Category options
const categoryOptions = [
  { label: 'Progress', value: GALLERY_CATEGORIES.PROGRESS },
  { label: 'Issues', value: GALLERY_CATEGORIES.ISSUE },
  { label: 'Before', value: GALLERY_CATEGORIES.BEFORE },
  { label: 'After', value: GALLERY_CATEGORIES.AFTER },
  { label: 'Blueprint', value: GALLERY_CATEGORIES.BLUEPRINT }
]

// Computed
const canSave = computed(() => {
  return videoData.value.title.trim() && recordedVideoUrl.value
})

const allTimelineItems = computed(() => {
  const items = new Map()

  // Add pins
  pins.value.forEach(pin => {
    const key = Math.round(pin.timestamp * 10) / 10
    if (!items.has(key)) {
      items.set(key, {
        id: `timeline-${key}`,
        timestamp: key,
        type: 'pin',
        color: pin.color,
        count: 1,
        items: [pin.id]
      })
    } else {
      const item = items.get(key)
      item.count++
      item.items.push(pin.id)
    }
  })

  // Add shapes
  shapes.value.forEach(shape => {
    const key = Math.round(shape.timestamp * 10) / 10
    if (!items.has(key)) {
      items.set(key, {
        id: `timeline-${key}`,
        timestamp: key,
        type: 'shape',
        color: selectedShapeColor.value,
        count: 1,
        items: [shape.id]
      })
    } else {
      const item = items.get(key)
      item.count++
      item.items.push(shape.id)
    }
  })

  return Array.from(items.values())
})

// Methods - Camera/Recording
const initializeCamera = async () => {
  isInitializing.value = true
  try {
    const stream = await navigator.mediaDevices.getUserMedia({
      video: {
        facingMode: 'environment',
        width: { ideal: 1920 },
        height: { ideal: 1080 }
      },
      audio: true
    })

    mediaStream.value = stream

    if (videoElement.value) {
      videoElement.value.srcObject = stream
    }

    // Initialize canvas after video stream
    await nextTick()
    initializeRecordingCanvas()
  } catch (error) {
    console.error('Error accessing camera:', error)
    showError('Failed to access camera')
  } finally {
    isInitializing.value = false
  }
}

const initializeRecordingCanvas = () => {
  if (!fabricCanvas.value || !videoContainer.value) return

  canvas.value = new Canvas(fabricCanvas.value, {
    backgroundColor: 'transparent',
    selection: false,
    preserveObjectStacking: true,
    enableRetinaScaling: true
  })

  resizeRecordingCanvas()
  setupRecordingCanvasEvents()
}

const resizeRecordingCanvas = () => {
  if (!canvas.value || !videoContainer.value) return

  const container = videoContainer.value
  const containerWidth = container.clientWidth
  const containerHeight = container.clientHeight

  canvas.value.setDimensions({
    width: containerWidth,
    height: containerHeight
  })

  canvas.value.requestRenderAll()
}

const setupRecordingCanvasEvents = () => {
  if (!canvas.value) return

  canvas.value.on('mouse:down', (event) => {
    if (isDrawingShape.value && !event.target) {
      const pointer = canvas.value.getPointer(event.e)
      if (!shapeStartPoint.value) {
        startDrawingShape(pointer)
      }
    }
  })

  canvas.value.on('mouse:move', (event) => {
    if (isDrawingShape.value && shapeStartPoint.value) {
      const pointer = canvas.value.getPointer(event.e)
      updateDrawingShape(pointer)
    }
  })

  canvas.value.on('mouse:up', async () => {
    if (isDrawingShape.value && shapeStartPoint.value) {
      await finishDrawingShape()
    }
  })
}

const startRecording = async () => {
  if (!mediaStream.value) return

  try {
    recordedChunks.value = []
    pins.value = []
    shapes.value = []
    recordingDuration.value = 0

    mediaRecorder.value = new MediaRecorder(mediaStream.value, {
      mimeType: 'video/webm;codecs=vp9'
    })

    mediaRecorder.value.ondataavailable = (event) => {
      if (event.data.size > 0) {
        recordedChunks.value.push(event.data)
      }
    }

    mediaRecorder.value.onstop = () => {
      const blob = new Blob(recordedChunks.value, { type: 'video/webm' })
      recordedVideoUrl.value = URL.createObjectURL(blob)
      isPreview.value = true
      isRecording.value = false
      stopCamera()

      // Set default title with timestamp
      const now = new Date()
      videoData.value.title = `Video Recording ${now.toLocaleDateString()} ${now.toLocaleTimeString()}`

      // Initialize preview canvas
      nextTick(() => {
        initializePreviewCanvas()
      })
    }

    mediaRecorder.value.start()
    isRecording.value = true

    // Start timer
    recordingTimer.value = setInterval(() => {
      recordingDuration.value += 1
    }, 1000)

  } catch (error) {
    console.error('Error starting recording:', error)
    showError('Failed to start recording')
  }
}

const stopRecording = () => {
  if (mediaRecorder.value && isRecording.value) {
    mediaRecorder.value.stop()

    if (recordingTimer.value) {
      clearInterval(recordingTimer.value)
      recordingTimer.value = null
    }
  }
}

const stopCamera = () => {
  if (mediaStream.value) {
    mediaStream.value.getTracks().forEach(track => track.stop())
    mediaStream.value = null
  }

  if (canvas.value) {
    canvas.value.dispose()
    canvas.value = null
  }
}

// Methods - Screen Tap & Speed Dial
const handleScreenTap = (event) => {
  if (!isRecording.value || isDrawingShape.value) return

  // Prevent default behavior on touch devices
  if (event.type === 'touchend') {
    event.preventDefault()
  }

  const container = videoContainer.value
  const containerRect = container.getBoundingClientRect()

  // Handle both touch and mouse events
  let clientX, clientY

  if (event.type === 'touchend' && event.changedTouches && event.changedTouches.length > 0) {
    // Touch event
    clientX = event.changedTouches[0].clientX
    clientY = event.changedTouches[0].clientY
  } else {
    // Mouse event
    clientX = event.clientX
    clientY = event.clientY
  }

  tapPosition.value = {
    x: clientX - containerRect.left,
    y: clientY - containerRect.top
  }

  console.log('Tap detected at:', tapPosition.value) // Debug log
  showSpeedDial.value = true
}

const hideSpeedDial = () => {
  showSpeedDial.value = false
}

const addPinWithColor = (color, event) => {
  // Stop event propagation to prevent triggering handleScreenTap
  if (event) {
    event.stopPropagation()
    event.preventDefault()
  }

  if (!canvas.value || !videoContainer.value) return

  const containerRect = videoContainer.value.getBoundingClientRect()
  const containerWidth = containerRect.width
  const containerHeight = containerRect.height

  // Calculate relative position (0-1 scale)
  const relativeX = tapPosition.value.x / containerWidth
  const relativeY = tapPosition.value.y / containerHeight

  const pinId = `pin-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`
  const displayOrder = pins.value.length + 1

  const pin = {
    id: pinId,
    type: 'pin',
    color: color,
    timestamp: recordingDuration.value,
    position: {
      x: relativeX,
      y: relativeY
    },
    displayPosition: {
      x: tapPosition.value.x,
      y: tapPosition.value.y
    },
    displayOrder: displayOrder,
    notes: []
  }

  pins.value.push(pin)
  createPinOnCanvas(pin)
  hideSpeedDial()
  showSuccess(`${getPinColorLabel(color)} pin #${displayOrder} added`)
}

const startDrawingShapeType = (shapeType, event) => {
  // Stop event propagation to prevent triggering handleScreenTap
  if (event) {
    event.stopPropagation()
    event.preventDefault()
  }

  selectedShapeType.value = shapeType
  isDrawingShape.value = true
  hideSpeedDial()

  // Pause video during drawing
  if (videoElement.value && !videoElement.value.paused) {
    videoElement.value.pause()
  }

  showSuccess(`Draw ${getShapeLabel(shapeType)} on video`)
}

const createPinOnCanvas = (pinData) => {
  if (!canvas.value) return

  const pinCircle = new Circle({
    left: pinData.displayPosition.x,
    top: pinData.displayPosition.y,
    radius: 12,
    fill: getPinColorHex(pinData.color),
    stroke: 'white',
    strokeWidth: 2,
    shadow: 'rgba(0,0,0,0.3) 2px 2px 4px',
    selectable: false,
    evented: false,
    originX: 'center',
    originY: 'center'
  })

  const pinText = new Text(pinData.displayOrder.toString(), {
    left: pinData.displayPosition.x,
    top: pinData.displayPosition.y,
    fontSize: 10,
    fill: 'white',
    fontWeight: 'bold',
    textAlign: 'center',
    originX: 'center',
    originY: 'center',
    selectable: false,
    evented: false
  })

  const pinGroup = new Group([pinCircle, pinText], {
    left: pinData.displayPosition.x,
    top: pinData.displayPosition.y,
    originX: 'center',
    originY: 'center',
    selectable: false,
    evented: false
  })

  pinGroup.pinId = pinData.id
  canvas.value.add(pinGroup)
  canvas.value.requestRenderAll()
}

// Methods - Shape Drawing
/* const startDrawingShapeType = (shapeType) => {
  selectedShapeType.value = shapeType
  isDrawingShape.value = true
  hideSpeedDial()

  // Pause video during drawing
  if (videoElement.value && !videoElement.value.paused) {
    videoElement.value.pause()
  }

  showSuccess(`Draw ${getShapeLabel(shapeType)} on video`)
} */

const startDrawingShape = (pointer) => {
  if (!canvas.value) return

  const { x, y } = pointer
  shapeStartPoint.value = { x, y }

  const fill = createPatternFill(FILL_PATTERNS.SOLID.value, SHAPE_COLORS[selectedShapeColor.value]?.value || '#FF0000')

  const commonProps = {
    fill: fill,
    stroke: SHAPE_COLORS[selectedShapeColor.value]?.value || '#FF0000',
    strokeWidth: SHAPE_DEFAULTS.STROKE_WIDTH,
    opacity: SHAPE_DEFAULTS.OPACITY,
    selectable: false,
    evented: false
  }

  switch (selectedShapeType.value) {
    case SHAPE_TYPES.RECTANGLE.value:
      drawingShape.value = new Rect({ left: x, top: y, width: 0, height: 0, ...commonProps })
      break
    case SHAPE_TYPES.SQUARE.value:
      drawingShape.value = new Rect({ left: x, top: y, width: 0, height: 0, ...commonProps })
      break
    case SHAPE_TYPES.CIRCLE.value:
      drawingShape.value = new Circle({ left: x, top: y, radius: 0, originX: 'center', originY: 'center', ...commonProps })
      break
    case SHAPE_TYPES.TRIANGLE.value:
      drawingShape.value = new Polygon([{ x: 0, y: 0 }, { x: 0, y: 0 }, { x: 0, y: 0 }], { left: x, top: y, ...commonProps })
      break
  }

  if (drawingShape.value) {
    canvas.value.add(drawingShape.value)
  }
}

const updateDrawingShape = (pointer) => {
  if (!drawingShape.value || !shapeStartPoint.value) return

  const { x, y } = pointer
  const startX = shapeStartPoint.value.x
  const startY = shapeStartPoint.value.y

  const width = Math.abs(x - startX)
  const height = Math.abs(y - startY)
  const left = Math.min(startX, x)
  const top = Math.min(startY, y)

  switch (selectedShapeType.value) {
    case SHAPE_TYPES.RECTANGLE.value:
      drawingShape.value.set({ left: left, top: top, width: width, height: height })
      break
    case SHAPE_TYPES.SQUARE.value: {
      const size = Math.min(width, height)
      drawingShape.value.set({ left: left, top: top, width: size, height: size })
      break
    }
    case SHAPE_TYPES.CIRCLE.value: {
      const radius = Math.sqrt(Math.pow(x - startX, 2) + Math.pow(y - startY, 2)) / 2
      const cX = (startX + x) / 2
      const cY = (startY + y) / 2
      drawingShape.value.set({ radius: radius, left: cX, top: cY })
      break
    }
    case SHAPE_TYPES.TRIANGLE.value: {
      const triWidth = width
      const triHeight = height
      drawingShape.value.set({
        points: [
          { x: triWidth / 2, y: 0 },
          { x: 0, y: triHeight },
          { x: triWidth, y: triHeight }
        ],
        left: left,
        top: top
      })
      break
    }
  }

  drawingShape.value.setCoords()
  canvas.value.requestRenderAll()
}

const finishDrawingShape = async () => {
  if (!drawingShape.value || !canvas.value) {
    isDrawingShape.value = false
    shapeStartPoint.value = null
    drawingShape.value = null
    return
  }

  const bounds = drawingShape.value.getBoundingRect()
  if (bounds.width < SHAPE_DEFAULTS.MIN_SIZE || bounds.height < SHAPE_DEFAULTS.MIN_SIZE) {
    canvas.value.remove(drawingShape.value)
    drawingShape.value = null
    isDrawingShape.value = false
    shapeStartPoint.value = null
    showError('Shape too small, please draw again')
    return
  }

  const containerRect = videoContainer.value.getBoundingClientRect()
  const containerWidth = containerRect.width
  const containerHeight = containerRect.height

  // Calculate normalized coordinates
  const normalize = (val, max) => Math.max(0, Math.min(1, val / max))

  const coords = {
    x: normalize(bounds.left, containerWidth),
    y: normalize(bounds.top, containerHeight),
    width: normalize(bounds.width, containerWidth),
    height: normalize(bounds.height, containerHeight)
  }

  if (selectedShapeType.value === SHAPE_TYPES.CIRCLE.value) {
    coords.centerX = normalize(drawingShape.value.left, containerWidth)
    coords.centerY = normalize(drawingShape.value.top, containerHeight)
    coords.radius = normalize(drawingShape.value.radius, containerWidth)
  }

  if (selectedShapeType.value === SHAPE_TYPES.TRIANGLE.value) {
    coords.points = drawingShape.value.points.map(point => ({
      x: normalize((point.x * (drawingShape.value.scaleX || 1)) + bounds.left, containerWidth),
      y: normalize((point.y * (drawingShape.value.scaleY || 1)) + bounds.top, containerHeight)
    }))
  }

  const shapeId = `shape-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`

  const shape = {
    id: shapeId,
    type: 'shape',
    shapeType: selectedShapeType.value,
    timestamp: recordingDuration.value,
    coordinates: coords,
    style: {
      fill: SHAPE_COLORS[selectedShapeColor.value]?.value || '#FF0000',
      fillPattern: FILL_PATTERNS.SOLID.value,
      stroke: SHAPE_COLORS[selectedShapeColor.value]?.value || '#FF0000',
      strokeWidth: SHAPE_DEFAULTS.STROKE_WIDTH,
      opacity: SHAPE_DEFAULTS.OPACITY
    },
    notes: []
  }

  shapes.value.push(shape)
  drawingShape.value.shapeId = shapeId

  isDrawingShape.value = false
  shapeStartPoint.value = null
  drawingShape.value = null

  showSuccess(`${getShapeLabel(selectedShapeType.value)} added`)
}

const createPatternFill = (patternType, color) => {
  if (patternType === FILL_PATTERNS.NONE.value) return 'transparent'
  if (patternType === FILL_PATTERNS.SOLID.value) return color

  const patternCanvas = document.createElement('canvas')
  const ctx = patternCanvas.getContext('2d')

  if (patternType === FILL_PATTERNS.STRIPED.value) {
    patternCanvas.width = 10
    patternCanvas.height = 10
    ctx.fillStyle = color
    ctx.fillRect(0, 0, 5, 10)
  } else if (patternType === FILL_PATTERNS.DOTTED.value) {
    patternCanvas.width = 10
    patternCanvas.height = 10
    ctx.fillStyle = color
    ctx.beginPath()
    ctx.arc(5, 5, 2, 0, 2 * Math.PI)
    ctx.fill()
  }

  return new Pattern({ source: patternCanvas, repeat: 'repeat' })
}

// Methods - Preview
const initializePreviewCanvas = () => {
  if (!previewFabricCanvas.value || !videoWrapper.value) return

  previewCanvas.value = new Canvas(previewFabricCanvas.value, {
    backgroundColor: 'transparent',
    selection: false,
    preserveObjectStacking: true,
    enableRetinaScaling: true
  })

  resizePreviewCanvas()
  renderPreviewAnnotations()
}

const resizePreviewCanvas = () => {
  if (!previewCanvas.value || !videoWrapper.value) return

  const container = videoWrapper.value
  const containerWidth = container.clientWidth
  const containerHeight = container.clientHeight

  previewCanvas.value.setDimensions({
    width: containerWidth,
    height: containerHeight
  })

  previewCanvas.value.requestRenderAll()
}

const renderPreviewAnnotations = () => {
  if (!previewCanvas.value) return

  const container = videoWrapper.value
  const containerRect = container.getBoundingClientRect()
  const containerWidth = containerRect.width
  const containerHeight = containerRect.height

  // Clear canvas
  previewCanvas.value.clear()

  // Render pins
  pins.value.forEach(pin => {
    const displayX = pin.position.x * containerWidth
    const displayY = pin.position.y * containerHeight

    const pinCircle = new Circle({
      left: displayX,
      top: displayY,
      radius: 12,
      fill: getPinColorHex(pin.color),
      stroke: 'white',
      strokeWidth: 2,
      shadow: 'rgba(0,0,0,0.3) 2px 2px 4px',
      selectable: false,
      evented: true,
      originX: 'center',
      originY: 'center'
    })

    const pinText = new Text(pin.displayOrder.toString(), {
      left: displayX,
      top: displayY,
      fontSize: 10,
      fill: 'white',
      fontWeight: 'bold',
      textAlign: 'center',
      originX: 'center',
      originY: 'center',
      selectable: false,
      evented: false
    })

    const pinGroup = new Group([pinCircle, pinText], {
      left: displayX,
      top: displayY,
      originX: 'center',
      originY: 'center',
      selectable: false,
      evented: true
    })

    pinGroup.on('mousedown', () => {
      openAnnotationNotes(pin)
    })

    previewCanvas.value.add(pinGroup)
  })

  // Render shapes
  shapes.value.forEach(shape => {
    const denormalize = (val, max) => val * max
    const coords = shape.coordinates
    const fill = createPatternFill(shape.style.fillPattern, shape.style.fill)

    const commonProps = {
      fill: fill,
      stroke: shape.style.stroke,
      strokeWidth: shape.style.strokeWidth,
      opacity: shape.style.opacity,
      selectable: false,
      evented: true
    }

    let fabricShape

    switch (shape.shapeType) {
      case SHAPE_TYPES.RECTANGLE.value:
      case SHAPE_TYPES.SQUARE.value: {
        fabricShape = new Rect({
          left: denormalize(coords.x, containerWidth),
          top: denormalize(coords.y, containerHeight),
          width: denormalize(coords.width, containerWidth),
          height: denormalize(coords.height, containerHeight),
          ...commonProps
        })
        break
      }
      case SHAPE_TYPES.CIRCLE.value: {
        fabricShape = new Circle({
          left: denormalize(coords.centerX, containerWidth),
          top: denormalize(coords.centerY, containerHeight),
          radius: denormalize(coords.radius, containerWidth),
          originX: 'center',
          originY: 'center',
          ...commonProps
        })
        break
      }
      case SHAPE_TYPES.TRIANGLE.value: {
        const points = coords.points.map(pt => ({
          x: denormalize(pt.x, containerWidth),
          y: denormalize(pt.y, containerHeight)
        }))
        const minX = Math.min(...points.map(p => p.x))
        const minY = Math.min(...points.map(p => p.y))
        const adjustedPoints = points.map(pt => ({
          x: pt.x - minX,
          y: pt.y - minY
        }))
        fabricShape = new Polygon(adjustedPoints, {
          left: minX,
          top: minY,
          ...commonProps
        })
        break
      }
    }

    if (fabricShape) {
      fabricShape.on('mousedown', () => {
        openAnnotationNotes(shape)
      })
      previewCanvas.value.add(fabricShape)
    }
  })

  previewCanvas.value.requestRenderAll()
}

const handleVideoLoaded = () => {
  if (!previewVideoElement.value) return
  videoDuration.value = previewVideoElement.value.duration
  videoWidth.value = previewVideoElement.value.videoWidth
  videoHeight.value = previewVideoElement.value.videoHeight
}

const handleTimeUpdate = () => {
  if (!previewVideoElement.value) return
  const currentTime = previewVideoElement.value.currentTime
  playbackProgress.value = (currentTime / videoDuration.value) * 100
}

const seekToTime = (event) => {
  if (!previewVideoElement.value || !timelineContainer.value) return

  const rect = timelineContainer.value.getBoundingClientRect()
  const clickX = event.clientX - rect.left
  const percentage = clickX / rect.width
  const seekTime = percentage * videoDuration.value

  previewVideoElement.value.currentTime = seekTime
}

const seekToTimestamp = (timestamp) => {
  if (!previewVideoElement.value) return
  previewVideoElement.value.currentTime = timestamp
}

// Methods - Annotation Management
const removeAnnotation = (id, type) => {
  if (type === 'pin') {
    pins.value = pins.value.filter(p => p.id !== id)

    // Update display orders
    pins.value.forEach((pin, index) => {
      pin.displayOrder = index + 1
    })
  } else if (type === 'shape') {
    shapes.value = shapes.value.filter(s => s.id !== id)
  }

  if (previewCanvas.value) {
    renderPreviewAnnotations()
  }

  showSuccess('Annotation removed')
}

const openAnnotationNotes = (annotation) => {
  selectedAnnotation.value = annotation
  annotationNoteData.value = {
    subject: annotation.type === 'pin' ? `Pin #${annotation.displayOrder} Note` : `${getShapeLabel(annotation.shapeType)} Note`,
    noteContent: '',
    mentions: []
  }
  showAnnotationNotesModal.value = true

  // Pause video if playing
  if (previewVideoElement.value && !previewVideoElement.value.paused) {
    previewVideoElement.value.pause()
  }
}

const closeAnnotationNotes = () => {
  showAnnotationNotesModal.value = false
  selectedAnnotation.value = null
  annotationNoteData.value = {
    subject: '',
    noteContent: '',
    mentions: []
  }
}

const handleAnnotationNoteSave = (noteData) => {
  if (!selectedAnnotation.value) return

  if (!selectedAnnotation.value.notes) {
    selectedAnnotation.value.notes = []
  }

  selectedAnnotation.value.notes.push({
    subject: noteData.subject,
    noteContent: noteData.noteContent,
    mentions: noteData.mentions || []
  })

  showSuccess('Note added')

  annotationNoteData.value = {
    subject: selectedAnnotation.value.type === 'pin' ? `Pin #${selectedAnnotation.value.displayOrder} Note` : `${getShapeLabel(selectedAnnotation.value.shapeType)} Note`,
    noteContent: '',
    mentions: []
  }
}

const deleteAnnotationNote = (index) => {
  if (!selectedAnnotation.value || !selectedAnnotation.value.notes) return

  const confirmed = confirm('Are you sure you want to delete this note?')
  if (confirmed) {
    selectedAnnotation.value.notes.splice(index, 1)
    showSuccess('Note deleted')
  }
}

// Methods - Save Video
const handleSave = async () => {
  if (!canSave.value) return

  isSaving.value = true
  try {
    // Convert blob to file
    const response = await fetch(recordedVideoUrl.value)
    const blob = await response.blob()
    const file = new File([blob], `${videoData.value.title}.webm`, { type: 'video/webm' })

    // Prepare upload data
    const uploadData = {
      nodeId: props.nodeId,
      mediaCategory: videoData.value.category,
      caption: videoData.value.description,
      isPublic: videoData.value.isPublic,
      sortOrder: 0,
      metadata: {
        title: videoData.value.title,
        tags: videoData.value.tags,
        captureSource: 'camera',
        captureDevice: 'mobile_camera',
        recordingDuration: recordingDuration.value,
        videoDuration: videoDuration.value,
        videoWidth: videoWidth.value,
        videoHeight: videoHeight.value,
        pinCount: pins.value.length,
        shapeCount: shapes.value.length
      }
    }

    // Upload video
    const uploadResult = await galleryStore.uploadSingleFile(file, uploadData)
    const videoRecCode = uploadResult.results[0].recCode

    console.log('Video uploaded successfully:', videoRecCode)

    // **IMPORTANT: Set the current gallery in pdfPinStore**
    pdfPinStore.setCurrentGallery(videoRecCode)

    // Create pins using pdfPinStore
    let successfulPins = 0
    for (const pin of pins.value) {
      try {
        const pinData = {
          nodeGalleryId: videoRecCode, // Using the uploaded video's recCode
          pdfCoordinates: {
            normalizedX: pin.position.x,
            normalizedY: pin.position.y,
            percentageX: pin.position.x * 100,
            percentageY: pin.position.y * 100,
            page: 1,
            canvasX: pin.displayPosition.x,
            canvasY: pin.displayPosition.y,
            imageWidth: videoWidth.value,
            imageHeight: videoHeight.value,
            zoomLevel: 1.0,
            objectType: 'pin',
            timestamp: pin.timestamp
          },
          pinColor: pin.color,
          pinType: 'NOTE',
          noteText: '-'
        }

        const createdPin = await pdfPinStore.createPin(pinData)
        successfulPins++
        console.log(`Pin #${pin.displayOrder} created successfully`, createdPin)
      } catch (error) {
        console.error(`Error creating pin #${pin.displayOrder}:`, error)
        // Continue with other pins even if one fails
      }
    }

    // Create shapes using pdfPinStore
    let successfulShapes = 0
    for (const shape of shapes.value) {
      try {
        const shapeData = {
          nodeGalleryId: videoRecCode, // Using the uploaded video's recCode
          pageNumber: 1,
          pinType: 'NOTE',
          pinColor: 'RED',
          pdfCoordinates: {
            normalizedX: shape.coordinates.x,
            normalizedY: shape.coordinates.y,
            percentageX: shape.coordinates.x * 100,
            percentageY: shape.coordinates.y * 100,
            page: 1,
            canvasX: shape.coordinates.x * videoWidth.value,
            canvasY: shape.coordinates.y * videoHeight.value,
            imageWidth: videoWidth.value,
            imageHeight: videoHeight.value,
            zoomLevel: 1.0,
            objectType: 'shape',
            shapeType: shape.shapeType,
            shapeCoordinates: shape.coordinates,
            timestamp: shape.timestamp,
            shapeStyle: shape.style
          }
        }

        const createdShape = await pdfPinStore.createPin(shapeData)
        successfulShapes++
        console.log(`Shape created successfully`, createdShape)
      } catch (error) {
        console.error('Error creating shape:', error)
        // Continue with other shapes even if one fails
      }
    }

    console.log(`Save completed: ${successfulPins}/${pins.value.length} pins, ${successfulShapes}/${shapes.value.length} shapes`)

    if (successfulPins === pins.value.length && successfulShapes === shapes.value.length) {
      showSuccess(`Video saved successfully with ${successfulPins} pins and ${successfulShapes} shapes`)
    } else {
      showSuccess(`Video saved with ${successfulPins}/${pins.value.length} pins and ${successfulShapes}/${shapes.value.length} shapes`)
    }

    // Refresh gallery to show the new video
    await galleryStore.refreshGallery()

    emit('saved')
    handleClose()
  } catch (error) {
    console.error('Error saving video:', error)
    showError('Failed to save video: ' + (error.message || 'Unknown error'))
  } finally {
    isSaving.value = false
  }
}

const retakeVideo = () => {
  // Clean up previous recording
  if (recordedVideoUrl.value) {
    URL.revokeObjectURL(recordedVideoUrl.value)
    recordedVideoUrl.value = null
  }

  if (previewCanvas.value) {
    previewCanvas.value.dispose()
    previewCanvas.value = null
  }

  pins.value = []
  shapes.value = []
  recordingDuration.value = 0
  isPreview.value = false

  // Restart camera
  initializeCamera()
}

const handleClose = () => {
  stopCamera()

  if (recordingTimer.value) {
    clearInterval(recordingTimer.value)
    recordingTimer.value = null
  }

  if (recordedVideoUrl.value) {
    URL.revokeObjectURL(recordedVideoUrl.value)
  }

  if (previewCanvas.value) {
    previewCanvas.value.dispose()
  }

  emit('close')
}

// Utility functions
const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const getPinColorHex = (colorValue) => {
  return PIN_COLORS[colorValue]?.hex || '#FF0000'
}

const getPinColorLabel = (colorValue) => {
  const color = pinColorOptions.find(c => c.value === colorValue)
  return color ? color.label : colorValue
}

const getShapeLabel = (shapeType) => {
  const shape = shapeTypeOptions.find(s => s.value === shapeType)
  return shape ? shape.label : shapeType
}

const getTimelineMarkerColor = (item) => {
  const colorMap = {
    'RED': 'red',
    'BLUE': 'blue',
    'GREEN': 'green',
    'YELLOW': 'amber',
    'ORANGE': 'orange'
  }
  return colorMap[item.color] || 'grey'
}

// Watchers
watch(() => props.modelValue, (newValue) => {
  isOpen.value = newValue
  if (newValue) {
    nextTick(() => {
      initializeCamera()
    })
  }
})

watch(isOpen, (newValue) => {
  emit('update:modelValue', newValue)
  if (!newValue) {
    handleClose()
  }
})

// Lifecycle
onMounted(() => {
  if (props.modelValue) {
    isOpen.value = true
    initializeCamera()
  }
})

onUnmounted(() => {
  stopCamera()

  if (recordingTimer.value) {
    clearInterval(recordingTimer.value)
  }

  if (recordedVideoUrl.value) {
    URL.revokeObjectURL(recordedVideoUrl.value)
  }

  if (previewCanvas.value) {
    previewCanvas.value.dispose()
  }
})
</script>

<style lang="scss" scoped>
.video-recording-dialog {
  .recording-dialog-card {
    height: 100vh;
    display: flex;
    flex-direction: column;
  }
}

.dialog-header {
  background: linear-gradient(135deg, #e91e63 0%, #c2185b 100%);
  color: white;
  padding: 24px;
  flex-shrink: 0;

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

.recording-interface {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 0;
}

.video-container {
  position: relative;
  flex: 1;
  background: #000;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;

  .video-preview {
    width: 100%;
    height: 100%;
    object-fit: cover;
    position: absolute;
    top: 0;
    left: 0;
    z-index: 1;
    pointer-events: none;
  }

  .recording-canvas {
    display: block;
    width: 100%;
    height: 100%;
    position: absolute;
    top: 0;
    left: 0;
  }

  .recording-canvas.upper-canvas {
    z-index: 3;
    pointer-events: all;
  }

  .recording-canvas.lower-canvas {
    pointer-events: none;
    z-index: 2;
  }

  .recording-timer {
    position: absolute;
    top: 20px;
    right: 20px;
    background: rgba(0, 0, 0, 0.7);
    color: white;
    padding: 8px 16px;
    border-radius: 20px;
    display: flex;
    align-items: center;
    font-family: monospace;
    font-size: 16px;
    z-index: 10;

    .recording-dot {
      animation: pulse 1s infinite;
      margin-right: 8px;
    }
  }

  .centered-speed-dial {
    position: absolute !important;
    top: 50% !important;
    left: 50% !important;
    transform: translate(-50%, -50%) !important;
    z-index: 9999 !important;
    touch-action: manipulation; // Add this line
  }
}

.recording-controls {
  padding: 24px;
  display: flex;
  justify-content: center;
  background: white;

  .record-button,
  .stop-button {
    width: 80px;
    height: 80px;
  }
}

.preview-interface {
  flex: 1;
  padding: 0;
}

.preview-container {
  display: grid;
  grid-template-columns: 2fr 1fr;
  height: 100%;
  gap: 0;
}

.video-preview-section {
  background: #000;
  display: flex;
  flex-direction: column;
}

.video-wrapper {
  position: relative;
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;

  .preview-video {
    width: 100%;
    height: 100%;
    object-fit: contain;
    position: absolute;
    top: 0;
    left: 0;
    z-index: 1;
    pointer-events: none;
  }

  .preview-canvas {
    display: block;
    width: 100%;
    height: 100%;
    position: absolute;
    top: 0;
    left: 0;
    z-index: 2;
  }

  .preview-canvas.lower-canvas {
    pointer-events: none;
  }

  .preview-canvas.upper-canvas {
    z-index: 3;
    pointer-events: all;
  }
}

.video-timeline {
  background: rgba(0, 0, 0, 0.8);
  padding: 16px;

  .timeline-container {
    position: relative;
    height: 6px;
    background: rgba(255, 255, 255, 0.3);
    border-radius: 3px;
    cursor: pointer;

    .timeline-bar {
      position: relative;
      width: 100%;
      height: 100%;
    }

    .timeline-progress {
      height: 100%;
      background: #e91e63;
      border-radius: 3px;
      transition: width 0.1s ease;
      position: absolute;
      top: 0;
      left: 0;
    }

    .timeline-marker {
      position: absolute;
      top: -8px;
      transform: translateX(-50%);
      cursor: pointer;
      transition: transform 0.2s ease;
      z-index: 10;

      &:hover {
        transform: translateX(-50%) scale(1.2);
      }
    }
  }
}

.form-section {
  background: #f8f9fa;
  padding: 24px;
  overflow-y: auto;
}

.annotations-list {
  margin-bottom: 32px;

  .section-title {
    font-size: 16px;
    font-weight: 500;
    margin-bottom: 16px;
    display: flex;
    align-items: center;
    color: #424242;
  }

  .annotation-items {
    background: white;
    border-radius: 8px;
    max-height: 300px;
    overflow-y: auto;
  }

  .annotation-item {
    border-bottom: 1px solid #e0e0e0;

    &:last-child {
      border-bottom: none;
    }

    &:hover {
      background: #f5f5f5;
    }
  }
}

.video-form {
  .form-group {
    margin-bottom: 24px;
  }

  .form-label {
    font-weight: 500;
    margin-bottom: 8px;
    color: #424242;
  }

  .visibility-options {
    display: flex;
    gap: 16px;
    margin-top: 8px;
  }

  .form-actions {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
    margin-top: 32px;
    padding-top: 24px;
    border-top: 1px solid #e0e0e0;
  }
}

.existing-notes {
  .note-item {
    background: #fafafa;
    padding: 12px;
    margin-bottom: 8px;
    border-radius: 4px;

    &:hover {
      background: #f0f0f0;
    }
  }
}

.new-note-section {
  margin-top: 16px;
}

// Animations
@keyframes pulse {
  0% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
  100% {
    opacity: 1;
  }
}

// Responsive design
@media (max-width: 768px) {
  .preview-container {
    grid-template-columns: 1fr;
    grid-template-rows: 2fr auto;
  }

  .form-section {
    max-height: 40vh;
  }

  .annotations-list {
    margin-bottom: 16px;

    .annotation-items {
      max-height: 150px;
    }
  }
}

@media (max-width: 480px) {
  .dialog-header {
    padding: 16px;
  }

  .recording-controls {
    padding: 16px;
  }

  .form-section {
    padding: 16px;
  }

  .video-form .form-actions {
    flex-direction: column;
    gap: 12px;
  }
}
</style>
