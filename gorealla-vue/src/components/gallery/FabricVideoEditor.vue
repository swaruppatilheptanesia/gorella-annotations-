<template>
  <div class="fabric-video-editor">
    <!-- Title Bar - Gallery Style -->
    <div class="title-bar">
      <!-- Back Button -->
      <q-btn
        v-if="props.showClose"
        flat
        dense
        round
        icon="arrow_back"
        color="white"
        @click="handleClose"
      >
        <q-tooltip>Back</q-tooltip>
      </q-btn>

      <!-- Center Controls -->
      <div class="title-center-controls">
        <template v-if="isPreview">
          <!-- Video Controls -->
          <q-btn
            flat
            dense
            round
            :icon="isPlaying ? 'pause' : 'play_arrow'"
            color="white"
            @click="togglePlayPause"
          >
            <q-tooltip>{{ isPlaying ? 'Pause' : 'Play' }}</q-tooltip>
          </q-btn>

          <q-btn
            flat
            dense
            round
            :icon="isMuted ? 'volume_off' : 'volume_up'"
            color="white"
            @click="toggleMute"
          >
            <q-tooltip>{{ isMuted ? 'Unmute' : 'Mute' }}</q-tooltip>
          </q-btn>

          <span class="time-display">{{ formatTime(currentTime) }} / {{ formatTime(videoDuration) }}</span>
        </template>

        <template v-else-if="isRecording">
          <!-- Recording Timer -->
          <div class="recording-indicator">
            <q-icon name="fiber_manual_record" color="red" class="recording-dot" />
            <span class="time-display">{{ formatTime(recordingDuration) }}</span>
          </div>
        </template>

        <template v-else>
          <span class="text-white">Ready to Record</span>
        </template>
      </div>

      <!-- Right Actions -->
      <div class="title-right-actions">
        <!-- Save Button (only for temp videos in preview mode) -->
        <q-btn
          v-if="isPreview && isTemporaryVideo && canSaveVideo"
          flat
          dense
          round
          icon="save"
          color="positive"
          @click="saveVideoWithPinsAndShapes"
          :loading="isSaving"
        >
          <q-tooltip>Save Video</q-tooltip>
        </q-btn>
      </div>
    </div>

    <!-- Video Canvas Container -->
    <div class="video-canvas-container" ref="videoCanvasContainer">
      <!-- Recording Mode -->
      <template v-if="!isPreview">
        <video
          ref="videoElement"
          autoplay
          muted
          playsinline
          class="video-preview"
        ></video>

        <canvas
          ref="fabricCanvas"
          class="recording-canvas"
          @contextmenu.prevent
        ></canvas>
      </template>

      <!-- Preview Mode -->
      <template v-else>
        <video
          ref="previewVideoElement"
          :src="recordedVideoUrl"
          class="video-player"
          @loadedmetadata="handleVideoLoaded"
          @timeupdate="handleTimeUpdate"
          @play="handleVideoPlay"
          @pause="handleVideoPause"
        ></video>

        <canvas
          ref="previewFabricCanvas"
          class="preview-canvas"
          :class="{ 'canvas-interactive': interactionMode !== 'pan' }"
          @contextmenu.prevent
        ></canvas>
      </template>

      <!-- Speed Dial for Adding Pins/Shapes (Recording Mode) -->
      <q-fab
        v-if="isRecording && showSpeedDial"
        v-model="showSpeedDial"
        icon="add"
        direction="up"
        color="primary"
        class="centered-speed-dial"
        @hide="hideSpeedDial"
      >
        <!-- Pin Colors -->
        <q-fab-action
          v-for="color in pinColorOptions"
          :key="color.value"
          :style="{ backgroundColor: color.color }"
          icon="push_pin"
          :label="color.label"
          @click="addPinWithColor(color.value)"
          external-label
          label-position="left"
        />

        <!-- Shape Types -->
        <q-fab-action
          v-for="shape in shapeTypeOptions"
          :key="shape.value"
          color="grey-7"
          :icon="shape.icon"
          :label="shape.label"
          @click="startDrawingShapeType(shape.value)"
          external-label
          label-position="left"
        />
      </q-fab>

      <!-- Recording Controls - Bottom Center -->
      <div v-if="!isPreview" class="recording-controls">
        <q-btn
          v-if="!isRecording"
          icon="videocam"
          color="red"
          size="xl"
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
          size="xl"
          round
          @click="stopRecording"
          class="stop-button"
        >
          <q-tooltip>Stop Recording</q-tooltip>
        </q-btn>
      </div>
    </div>

    <!-- Video Timeline (Preview Mode Only) -->
    <div v-if="isPreview" class="video-timeline-container" ref="timelineContainer">
      <div class="timeline-wrapper" @click="seekToTime">
        <div class="timeline-progress" :style="{ width: playbackProgress + '%' }"></div>

        <!-- Pin/Shape markers on timeline -->
        <div
          v-for="item in allTimelineItems"
          :key="item.id"
          class="timeline-marker"
          :style="getTimelineMarkerStyle(item)"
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

    <!-- Left Annotations Drawer (Preview Mode Only) -->
    <LeftAnnotationsDrawer
      v-if="isPreview && props.showAnnotations"
      :annotations-list="annotationsList"
      :selected-annotation="selectedAnnotation"
      :annotation-notes="annotationNotes"
      :loading-notes="loadingNotes"
      :drawer-open="drawerOpen"
      :current-page="1"
      @toggle-drawer="toggleDrawer"
      @select-annotation="handleSelectAnnotation"
    />

    <!-- Pin Notes Editor Dialog (Fullscreen) -->
    <q-dialog v-model="showPinNotesDialog" maximized transition-show="slide-up" transition-hide="slide-down">
      <q-card class="notes-dialog-card">
        <q-card-section class="notes-dialog-header">
          <div class="text-h6">
            {{ selectedAnnotation?.type === 'pin' ? `Pin #${selectedAnnotation.displayOrder}` : getShapeLabel(selectedAnnotation?.shapeType) }} Notes
          </div>
          <div class="text-caption">At {{ formatTime(selectedAnnotation?.timestamp || 0) }}</div>
        </q-card-section>

        <q-card-section class="notes-dialog-content">
          <!-- Existing Notes -->
          <div v-if="annotationNotes.length > 0" class="existing-notes q-mb-lg">
            <div class="section-title">Existing Notes ({{ annotationNotes.length }}):</div>
            <q-list bordered separator class="rounded-borders">
              <q-item v-for="(note, index) in annotationNotes" :key="index" class="note-item">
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
            <div class="section-title">Add New Note:</div>
            <NoteEditor
              v-if="showPinNotesDialog"
              :users="props.projectUsers"
              v-model="newNoteData"
              @save-note="handleNoteSave"
              @cancel-note="closePinNotesDialog"
            />
          </div>
        </q-card-section>

        <q-card-actions align="right">
          <q-btn flat label="Close" color="primary" @click="closePinNotesDialog" />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- Pin Type Dialog -->
    <q-dialog v-model="showPinTypeDialog">
      <q-card style="min-width: 300px">
        <q-card-section>
          <div class="text-h6">Select Pin Type</div>
        </q-card-section>
        <q-card-section>
          <q-list>
            <q-item
              v-for="type in pinTypeOptions"
              :key="type.value"
              clickable
              v-close-popup
              @click="selectedPinType = type.value"
              :active="selectedPinType === type.value"
            >
              <q-item-section>{{ type.label }}</q-item-section>
            </q-item>
          </q-list>
        </q-card-section>
      </q-card>
    </q-dialog>

    <!-- Pin Color Dialog -->
    <q-dialog v-model="showPinColorDialog">
      <q-card style="min-width: 300px">
        <q-card-section>
          <div class="text-h6">Select Pin Color</div>
        </q-card-section>
        <q-card-section>
          <q-list>
            <q-item
              v-for="color in pinColorOptions"
              :key="color.value"
              clickable
              v-close-popup
              @click="selectedPinColor = color.value"
              :active="selectedPinColor === color.value"
            >
              <q-item-section avatar>
                <q-icon name="circle" :style="{ color: color.color }" />
              </q-item-section>
              <q-item-section>{{ color.label }}</q-item-section>
            </q-item>
          </q-list>
        </q-card-section>
      </q-card>
    </q-dialog>

    <!-- Shape Type Dialog -->
    <q-dialog v-model="showShapeTypeDialog">
      <q-card style="min-width: 300px">
        <q-card-section>
          <div class="text-h6">Select Shape</div>
        </q-card-section>
        <q-card-section>
          <q-list>
            <q-item
              v-for="shape in Object.values(SHAPE_TYPES)"
              :key="shape.value"
              clickable
              v-close-popup
              @click="selectedShapeType = shape.value"
              :active="selectedShapeType === shape.value"
            >
              <q-item-section avatar>
                <q-icon :name="shape.icon" />
              </q-item-section>
              <q-item-section>{{ shape.label }}</q-item-section>
            </q-item>
          </q-list>
        </q-card-section>
      </q-card>
    </q-dialog>

    <!-- Fill Dialog -->
    <q-dialog v-model="showFillDialog">
      <q-card style="min-width: 350px">
        <q-card-section>
          <div class="text-h6">Fill Settings</div>
        </q-card-section>
        <q-card-section>
          <q-select
            v-model="selectedFillColor"
            :options="shapeColorOptions"
            label="Color"
            dense
            outlined
            map-options
            emit-value
          >
            <template v-slot:prepend>
              <div :style="{ width: '20px', height: '20px', backgroundColor: selectedFillColor, border: '1px solid #ccc' }"></div>
            </template>
          </q-select>

          <q-select
            v-model="selectedFillPattern"
            :options="fillPatternOptions"
            label="Pattern"
            dense
            outlined
            map-options
            emit-value
            class="q-mt-md"
          />

          <div class="q-mt-md">
            <div class="text-caption q-mb-sm">Opacity: {{ selectedOpacity }}</div>
            <q-slider v-model="selectedOpacity" :min="0" :max="1" :step="0.1" label-always />
          </div>
        </q-card-section>
        <q-card-actions align="right">
          <q-btn flat label="Done" color="primary" v-close-popup />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- Stroke Dialog -->
    <q-dialog v-model="showStrokeDialog">
      <q-card style="min-width: 350px">
        <q-card-section>
          <div class="text-h6">Border Settings</div>
        </q-card-section>
        <q-card-section>
          <q-select
            v-model="selectedStrokeColor"
            :options="shapeColorOptions"
            label="Color"
            dense
            outlined
            map-options
            emit-value
          >
            <template v-slot:prepend>
              <div :style="{ width: '20px', height: '20px', backgroundColor: selectedStrokeColor, border: '1px solid #ccc' }"></div>
            </template>
          </q-select>

          <div class="q-mt-md">
            <div class="text-caption q-mb-sm">Width: {{ selectedStrokeWidth }}px</div>
            <q-slider v-model="selectedStrokeWidth" :min="1" :max="10" :step="1" label-always />
          </div>
        </q-card-section>
        <q-card-actions align="right">
          <q-btn flat label="Done" color="primary" v-close-popup />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- Shape Properties Dialog -->
    <q-dialog v-model="showShapePropertiesDialog">
      <q-card style="min-width: 350px">
        <q-card-section>
          <div class="text-h6">Shape Annotation</div>
        </q-card-section>
        <q-card-section>
          <q-select
            v-model="selectedShapeAnnotationType"
            :options="pinTypeOptions"
            label="Type"
            dense
            outlined
            map-options
            emit-value
          />

          <q-select
            v-model="selectedShapeAnnotationColor"
            :options="pinColorOptions"
            label="Category"
            dense
            outlined
            map-options
            emit-value
            class="q-mt-md"
          >
            <template v-slot:option="scope">
              <q-item v-bind="scope.itemProps">
                <q-item-section avatar>
                  <q-icon name="circle" :style="{ color: scope.opt.color }" />
                </q-item-section>
                <q-item-section>{{ scope.opt.label }}</q-item-section>
              </q-item>
            </template>
          </q-select>
        </q-card-section>
        <q-card-actions align="right">
          <q-btn flat label="Done" color="primary" v-close-popup />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- Main FAB - Bottom Right (Preview Mode Only) -->
    <q-page-sticky v-if="isPreview && props.showFab" position="bottom-right" :offset="[18, 80]" style="z-index: 1000;">
      <q-fab
        v-model="fabOpen"
        icon="menu"
        direction="up"
        color="primary"
        :disable="isInitializing"
      >
        <!-- Mode Options -->
        <q-fab-action
          color="grey-8"
          icon="pan_tool"
          @click="setMode('pan')"
          :class="{ 'active-mode': interactionMode === 'pan' }"
        >
          <q-tooltip anchor="center left" self="center right">Pan Mode</q-tooltip>
        </q-fab-action>

        <q-fab-action
          color="grey-8"
          icon="push_pin"
          @click="setMode('pin')"
          :class="{ 'active-mode': interactionMode === 'pin' }"
        >
          <q-tooltip anchor="center left" self="center right">Pin Mode</q-tooltip>
        </q-fab-action>

        <q-fab-action
          color="grey-8"
          icon="crop_square"
          @click="setMode('shape')"
          :class="{ 'active-mode': interactionMode === 'shape' }"
        >
          <q-tooltip anchor="center left" self="center right">Shape Mode</q-tooltip>
        </q-fab-action>

        <q-fab-action
          color="grey-8"
          icon="touch_app"
          @click="setMode('select')"
          :class="{ 'active-mode': interactionMode === 'select' }"
        >
          <q-tooltip anchor="center left" self="center right">Select Mode</q-tooltip>
        </q-fab-action>
      </q-fab>
    </q-page-sticky>

    <!-- Mode Controls FAB - Bottom Right (when a mode is active in Preview Mode) -->
    <q-page-sticky v-if="isPreview && interactionMode !== 'pan' && props.showFab" position="bottom-right" :offset="[94, 80]" style="z-index: 1000;">
      <q-fab
        v-model="controlsFabOpen"
        icon="settings"
        direction="left"
        color="secondary"
        :disable="isInitializing"
      >
        <!-- Pin Mode Controls -->
        <template v-if="interactionMode === 'pin'">
          <q-fab-action
            color="white"
            text-color="black"
            @click="showPinTypeDialog = true"
          >
            <div class="fab-label-content">
              <q-icon name="label" size="xs" />
              <div class="text-caption">{{ selectedPinTypeObj.label }}</div>
            </div>
            <q-tooltip anchor="center right" self="center left">Pin Type</q-tooltip>
          </q-fab-action>

          <q-fab-action
            :color="PIN_COLOR_MAP[selectedPinColor].color"
            @click="showPinColorDialog = true"
          >
            <q-icon name="palette" />
            <q-tooltip anchor="center right" self="center left">Pin Color</q-tooltip>
          </q-fab-action>
        </template>

        <!-- Shape Mode Controls -->
        <template v-if="interactionMode === 'shape'">
          <q-fab-action
            color="white"
            text-color="black"
            @click="showShapeTypeDialog = true"
          >
            <q-icon :name="getShapeIcon(selectedShapeType)" />
            <q-tooltip anchor="center right" self="center left">Shape Type</q-tooltip>
          </q-fab-action>

          <q-fab-action
            color="white"
            text-color="black"
            @click="showShapePropertiesDialog = true"
          >
            <q-icon name="tune" />
            <q-tooltip anchor="center right" self="center left">Properties</q-tooltip>
          </q-fab-action>

          <q-fab-action
            :color="selectedFillColor"
            @click="showFillDialog = true"
          >
            <q-icon name="format_color_fill" />
            <q-tooltip anchor="center right" self="center left">Fill</q-tooltip>
          </q-fab-action>

          <q-fab-action
            :color="selectedStrokeColor"
            @click="showStrokeDialog = true"
          >
            <q-icon name="border_color" />
            <q-tooltip anchor="center right" self="center left">Border</q-tooltip>
          </q-fab-action>
        </template>
      </q-fab>
    </q-page-sticky>

    <!-- Action Buttons Overlay (Select Mode) -->
    <div v-if="isPreview && interactionMode === 'select' && (selectedPinsCount > 0 || selectedObjectNoteCount > 0)" class="action-buttons-overlay">
      <q-btn
        v-if="selectedPinsCount === 1"
        dense
        round
        color="primary"
        icon="notes"
        @click="viewSelectedPinNotes"
        size="md"
      >
        <q-badge v-if="selectedObjectNoteCount > 0" color="red" floating>{{ selectedObjectNoteCount }}</q-badge>
        <q-tooltip anchor="center left" self="center right">View Notes</q-tooltip>
      </q-btn>

      <q-btn
        v-if="selectedPinsCount > 0"
        dense
        round
        color="negative"
        icon="delete"
        @click="deleteSelectedPins"
        size="md"
        class="q-ml-sm"
      >
        <q-tooltip anchor="center left" self="center right">Delete ({{ selectedPinsCount }})</q-tooltip>
      </q-btn>
    </div>

    <!-- Loading -->
    <q-inner-loading :showing="isInitializing">
      <q-spinner-gears size="50px" color="primary" />
    </q-inner-loading>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { useQuasar } from 'quasar'
import { Canvas, Circle, Group, Text, Rect, Polygon } from 'fabric'
import {
  SHAPE_TYPES,
  SHAPE_COLORS,
  FILL_PATTERNS,
  SHAPE_DEFAULTS,
  PIN_COLORS
} from 'src/constants/pdf-pin.constants'
import { useGalleryStore } from 'stores/gallery'
import { usePdfPinStore } from 'stores/pdf-pin'
import LeftAnnotationsDrawer from 'src/components/gallery/LeftAnnotationsDrawer.vue'
import NoteEditor from 'src/components/NoteEditorOld.vue'
import noteService from 'src/services/api/note.service'
import { getCurrentUserId } from 'src/utils/auth'

// Pin Type and Color Maps
const PIN_TYPE_MAP = {
  NOTE: { value: 'NOTE', label: 'Note', updatesNodeStatus: false, defaultNodeStatus: null },
  ISSUE: { value: 'ISSUE', label: 'Issue', updatesNodeStatus: true, defaultNodeStatus: 'Blocked' },
  IN_PROGRESS: { value: 'IN_PROGRESS', label: 'In Progress', updatesNodeStatus: true, defaultNodeStatus: 'In Progress' },
  COMPLETE: { value: 'COMPLETE', label: 'Complete', updatesNodeStatus: true, defaultNodeStatus: 'Completed' }
}

const PIN_COLOR_MAP = {
  RED: { value: 'RED', label: 'Red', color: PIN_COLORS.RED.hex },
  BLUE: { value: 'BLUE', label: 'Blue', color: PIN_COLORS.BLUE.hex },
  GREEN: { value: 'GREEN', label: 'Green', color: PIN_COLORS.GREEN.hex },
  YELLOW: { value: 'YELLOW', label: 'Yellow', color: PIN_COLORS.YELLOW.hex },
  ORANGE: { value: 'ORANGE', label: 'Orange', color: PIN_COLORS.ORANGE.hex }
}

// Props
const props = defineProps({
  galleryItem: {
    type: Object,
    default: null
  },
  projectUsers: {
    type: Array,
    default: () => []
  },
  showClose: {
    type: Boolean,
    default: true
  },
  showFab: {
    type: Boolean,
    default: true
  },
  showAnnotations: {
    type: Boolean,
    default: true
  },
  tempPins: {
    type: Array,
    default: () => []
  },
  tempShapes: {
    type: Array,
    default: () => []
  }
})

// Emits
const emit = defineEmits(['close', 'save'])

// Composables
const $q = useQuasar()
const galleryStore = useGalleryStore()
const pdfPinStore = usePdfPinStore()

// Refs - Video Elements
const videoElement = ref(null)
const previewVideoElement = ref(null)
const videoCanvasContainer = ref(null)
const fabricCanvas = ref(null)
const previewFabricCanvas = ref(null)
const timelineContainer = ref(null)

// Refs - Canvas
const canvas = ref(null)
const previewCanvas = ref(null)

// State - Recording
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

// State - Video Playback
const videoDuration = ref(0)
const currentTime = ref(0)
const playbackProgress = ref(0)
const isPlaying = ref(false)
const isMuted = ref(false)
// eslint-disable-next-line no-unused-vars
const volume = ref(100)

// State - Video Dimensions
const videoWidth = ref(0)
const videoHeight = ref(0)

// State - Annotations
const pins = ref([])
const shapes = ref([])
const tempPinsData = ref([])
const tempShapesData = ref([])

// State - Preview Canvas Objects
const previewPinObjects = ref(new Map())
const previewShapeObjects = ref(new Map())

// State - Interaction Modes (for preview mode)
const interactionMode = ref('pan')
const fabOpen = ref(false)
const controlsFabOpen = ref(false)
const selectedPinsCount = ref(0)
const selectedPinForNotes = ref(null)
const selectedObjectNoteCount = ref(0)

// State - Pin/Shape Configuration Dialogs
const showPinTypeDialog = ref(false)
const showPinColorDialog = ref(false)
const showShapeTypeDialog = ref(false)
const showFillDialog = ref(false)
const showStrokeDialog = ref(false)
const showShapePropertiesDialog = ref(false)

// State - Selected Pin/Shape Properties
const selectedPinType = ref('NOTE')
const selectedPinColor = ref('RED')
const selectedShapeAnnotationType = ref('NOTE')
const selectedShapeAnnotationColor = ref('RED')

// State - Drawing
const showSpeedDial = ref(false)
const tapPosition = ref({ x: 0, y: 0 })
const isDrawingShape = ref(false)
const drawingShape = ref(null)
const shapeStartPoint = ref(null)
const selectedShapeType = ref(SHAPE_TYPES.RECTANGLE.value)
const selectedShapeColor = ref(PIN_COLORS.RED.value)

// State - Annotations Drawer
const drawerOpen = ref(false)
const selectedAnnotation = ref(null)
const annotationNotes = ref([])
const loadingNotes = ref(false)
const showPinNotesDialog = ref(false)
const newNoteData = ref({
  subject: '',
  noteContent: '',
  mentions: []
})

const shapeTypeOptions = [
  { value: SHAPE_TYPES.RECTANGLE.value, label: 'Rectangle', icon: SHAPE_TYPES.RECTANGLE.icon },
  { value: SHAPE_TYPES.CIRCLE.value, label: 'Circle', icon: SHAPE_TYPES.CIRCLE.icon },
  { value: SHAPE_TYPES.SQUARE.value, label: 'Square', icon: SHAPE_TYPES.SQUARE.icon },
  { value: SHAPE_TYPES.TRIANGLE.value, label: 'Triangle', icon: SHAPE_TYPES.TRIANGLE.icon }
]

// Computed
const isTemporaryVideo = computed(() => {
  return props.galleryItem?.isTemporary === true
})

const canSaveVideo = computed(() => {
  return (tempPinsData.value.length > 0 || tempShapesData.value.length > 0) && recordedVideoUrl.value
})

const selectedPinTypeObj = computed(() => PIN_TYPE_MAP[selectedPinType.value] || PIN_TYPE_MAP.NOTE)

const pinTypeOptions = computed(() => Object.values(PIN_TYPE_MAP))
const pinColorOptions = computed(() => Object.values(PIN_COLOR_MAP))

const shapeColorOptions = computed(() =>
  Object.values(SHAPE_COLORS).map(color => ({ label: color.label, value: color.value }))
)

const fillPatternOptions = computed(() =>
  Object.values(FILL_PATTERNS).map(pattern => ({ label: pattern.label, value: pattern.value }))
)

const annotationsList = computed(() => {
  const list = []

  // Add pins
  pins.value.forEach(pin => {
    list.push({
      id: pin.id,
      type: 'pin',
      displayOrder: pin.displayOrder,
      color: pin.color,
      timestamp: pin.timestamp,
      notes: pin.notes || [],
      position: pin.position
    })
  })

  // Add shapes
  shapes.value.forEach(shape => {
    list.push({
      id: shape.id,
      type: 'shape',
      shapeType: shape.shapeType,
      timestamp: shape.timestamp,
      notes: shape.notes || [],
      coordinates: shape.coordinates,
      style: shape.style
    })
  })

  // Sort by timestamp
  return list.sort((a, b) => a.timestamp - b.timestamp)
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

  return Array.from(items.values()).sort((a, b) => a.timestamp - b.timestamp)
})

// Methods - Initialization
const initializeCamera = async () => {
  isInitializing.value = true
  try {
    const stream = await navigator.mediaDevices.getUserMedia({
      video: { facingMode: 'environment', width: 1920, height: 1080 },
      audio: true
    })

    mediaStream.value = stream

    if (videoElement.value) {
      videoElement.value.srcObject = stream
      await videoElement.value.play()

      await nextTick()

      // Get video dimensions
      videoWidth.value = videoElement.value.videoWidth
      videoHeight.value = videoElement.value.videoHeight

      // Initialize canvas
      initializeRecordingCanvas()
    }
  } catch (error) {
    console.error('Camera initialization error:', error)
    showError('Failed to access camera: ' + error.message)
  } finally {
    isInitializing.value = false
  }
}

const initializeRecordingCanvas = () => {
  if (!fabricCanvas.value || !videoCanvasContainer.value) return

  const container = videoCanvasContainer.value
  const containerRect = container.getBoundingClientRect()

  canvas.value = new Canvas(fabricCanvas.value, {
    width: containerRect.width,
    height: containerRect.height,
    selection: false,
    renderOnAddRemove: false
  })

  // Screen tap handler for pins/shapes
  canvas.value.on('mouse:down', (e) => {
    if (!isRecording.value) return

    if (isDrawingShape.value) {
      startDrawingShape(e.pointer)
    } else {
      handleScreenTap(e)
    }
  })

  canvas.value.on('mouse:move', (e) => {
    if (isDrawingShape.value && drawingShape.value) {
      updateDrawingShape(e.pointer)
    }
  })

  canvas.value.on('mouse:up', () => {
    if (isDrawingShape.value) {
      finishDrawingShape()
    }
  })
}

const initializePreviewCanvas = () => {
  if (!previewFabricCanvas.value || !videoCanvasContainer.value) return

  const container = videoCanvasContainer.value
  const containerRect = container.getBoundingClientRect()

  previewCanvas.value = new Canvas(previewFabricCanvas.value, {
    width: containerRect.width,
    height: containerRect.height,
    selection: true,
    preserveObjectStacking: true,
    enableRetinaScaling: true,
    renderOnAddRemove: false
  })

  console.log('Preview canvas initialized')

  // Set up canvas event handlers for interaction
  setupPreviewCanvasEvents()

  // Set default mode to select for existing videos
  interactionMode.value = 'select'

  // Render all pins and shapes on preview canvas
  renderPreviewAnnotations()

  // Apply mode settings after rendering
  nextTick(() => {
    onModeChange('select')
  })
}

const setupPreviewCanvasEvents = () => {
  if (!previewCanvas.value) return

  console.log('Setting up preview canvas events')

  // Mouse down - create pin or start shape drawing
  previewCanvas.value.on('mouse:down', (event) => {
    console.log('Canvas mouse:down event', {
      mode: interactionMode.value,
      hasTarget: !!event.target,
      pointer: event.pointer
    })

    if (interactionMode.value === 'pin' && !event.target) {
      const pointer = previewCanvas.value.getPointer(event.e)
      console.log('Creating pin at', pointer)
      createPreviewPinAt(pointer.x, pointer.y)
    } else if (interactionMode.value === 'shape' && !event.target) {
      const pointer = previewCanvas.value.getPointer(event.e)
      console.log('Starting shape drawing at', pointer)
      startDrawingPreviewShape(pointer)
    }
  })

  // Mouse move - update shape while drawing
  previewCanvas.value.on('mouse:move', (event) => {
    if (isDrawingShape.value && interactionMode.value === 'shape') {
      const pointer = previewCanvas.value.getPointer(event.e)
      updateDrawingShape(pointer)
    }
  })

  // Mouse up - finish shape drawing
  previewCanvas.value.on('mouse:up', async () => {
    if (isDrawingShape.value && interactionMode.value === 'shape') {
      await finishDrawingShape()
    }
  })

  // Selection events
  previewCanvas.value.on('selection:created', onPreviewSelectionChange)
  previewCanvas.value.on('selection:updated', onPreviewSelectionChange)
  previewCanvas.value.on('selection:cleared', () => {
    selectedPinsCount.value = 0
    selectedPinForNotes.value = null
    selectedObjectNoteCount.value = 0
  })
}

const onPreviewSelectionChange = () => {
  if (!previewCanvas.value) return

  const activeObjects = previewCanvas.value.getActiveObjects()
  selectedPinsCount.value = activeObjects.length

  if (activeObjects.length === 1) {
    selectedPinForNotes.value = activeObjects[0]
    const id = activeObjects[0].pinId || activeObjects[0].shapeId
    if (id) {
      loadNoteCount(id)
    }
  } else {
    selectedPinForNotes.value = null
    selectedObjectNoteCount.value = 0
  }
}

const loadNoteCount = async (objectId) => {
  if (!objectId || !props.galleryItem?.nodeId) {
    selectedObjectNoteCount.value = 0
    return
  }

  try {
    const response = await noteService.getNodeNotes(props.galleryItem.nodeId)
    if (response.success && response.data) {
      const allNotes = response.data.content || response.data
      const objectNotes = Array.isArray(allNotes)
        ? allNotes.filter(note => note.flagId === objectId)
        : []
      selectedObjectNoteCount.value = objectNotes.length
    } else {
      selectedObjectNoteCount.value = 0
    }
  } catch (error) {
    console.error('Failed to load note count:', error)
    selectedObjectNoteCount.value = 0
  }
}

const createPreviewPinAt = async (x, y) => {
  // Similar to createPinAt but for preview mode
  const coordinates = calculateCoordinateSystems(x, y)
  if (!coordinates) return

  coordinates.objectType = 'pin'
  coordinates.timestamp = currentTime.value

  const pinData = {
    nodeGalleryId: props.galleryItem.recCode,
    pdfCoordinates: coordinates,
    pinColor: selectedPinColor.value,
    pinType: selectedPinType.value,
    noteText: '-'
  }

  try {
    const createdPin = await pdfPinStore.createPin(pinData)
    if (createdPin) {
      // Add to local pins array
      pins.value.push({
        id: createdPin.recCode,
        type: 'pin',
        color: createdPin.pinColor,
        timestamp: coordinates.timestamp,
        position: {
          x: coordinates.normalizedX,
          y: coordinates.normalizedY
        },
        displayPosition: {
          x: coordinates.canvasX,
          y: coordinates.canvasY
        },
        displayOrder: createdPin.displayOrder,
        notes: []
      })

      // Re-render to show new pin
      renderPreviewAnnotations()
      showSuccess('Pin created successfully')
    }
  } catch (error) {
    console.error('Error creating pin:', error)
    showError('Failed to create pin')
  }
}

const startDrawingPreviewShape = (pointer) => {
  // Pause video while drawing
  if (previewVideoElement.value && !previewVideoElement.value.paused) {
    previewVideoElement.value.pause()
  }

  startDrawingShape(pointer)
}

const calculateCoordinateSystems = (canvasX, canvasY) => {
  if (!videoCanvasContainer.value) return null

  const containerRect = videoCanvasContainer.value.getBoundingClientRect()
  const containerWidth = containerRect.width
  const containerHeight = containerRect.height

  const normalizedX = canvasX / containerWidth
  const normalizedY = canvasY / containerHeight

  if (normalizedX < 0 || normalizedX > 1 || normalizedY < 0 || normalizedY > 1) {
    return null
  }

  return {
    canvasX: canvasX,
    canvasY: canvasY,
    normalizedX: normalizedX,
    normalizedY: normalizedY,
    percentageX: normalizedX * 100,
    percentageY: normalizedY * 100,
    page: 1,
    imageWidth: Math.round(containerWidth),
    imageHeight: Math.round(containerHeight),
    zoomLevel: 1.0
  }
}

// Methods - Recording
const startRecording = async () => {
  if (!mediaStream.value) return

  try {
    recordedChunks.value = []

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

      // Stop camera
      stopCamera()

      // Switch to preview mode
      isPreview.value = true

      nextTick(() => {
        initializePreviewCanvas()
      })
    }

    mediaRecorder.value.start()
    isRecording.value = true

    // Start recording timer
    recordingDuration.value = 0
    recordingTimer.value = setInterval(() => {
      recordingDuration.value++
    }, 1000)

    showSuccess('Recording started')
  } catch (error) {
    console.error('Recording start error:', error)
    showError('Failed to start recording')
  }
}

const stopRecording = () => {
  if (mediaRecorder.value && isRecording.value) {
    mediaRecorder.value.stop()
    isRecording.value = false

    if (recordingTimer.value) {
      clearInterval(recordingTimer.value)
      recordingTimer.value = null
    }

    showSuccess('Recording stopped')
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

// Methods - Screen Tap & Annotations
const handleScreenTap = (e) => {
  if (!isRecording.value || isDrawingShape.value) return

  const pointer = e.pointer
  tapPosition.value = { x: pointer.x, y: pointer.y }

  showSpeedDial.value = true
}

const hideSpeedDial = () => {
  showSpeedDial.value = false
}

const addPinWithColor = (color) => {
  if (!canvas.value || !videoCanvasContainer.value) return

  const containerRect = videoCanvasContainer.value.getBoundingClientRect()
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
const startDrawingShapeType = (shapeType) => {
  selectedShapeType.value = shapeType
  isDrawingShape.value = true
  hideSpeedDial()
  showSuccess(`Draw ${getShapeLabel(shapeType)} on video`)
}

const startDrawingShape = (pointer) => {
  if (!canvas.value) return

  const { x, y } = pointer
  shapeStartPoint.value = { x, y }

  const fill = SHAPE_COLORS[selectedShapeColor.value]?.value || '#FF0000'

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

  const containerRect = videoCanvasContainer.value.getBoundingClientRect()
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
      fill: drawingShape.value.fill,
      stroke: drawingShape.value.stroke,
      strokeWidth: drawingShape.value.strokeWidth,
      opacity: drawingShape.value.opacity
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

// Methods - Preview Annotations
const renderPreviewAnnotations = () => {
  if (!previewCanvas.value) return

  const containerRect = videoCanvasContainer.value.getBoundingClientRect()
  const containerWidth = containerRect.width
  const containerHeight = containerRect.height

  // Clear canvas and object maps
  previewCanvas.value.clear()
  const pinCanvasObjects = new Map()
  const shapeCanvasObjects = new Map()

  // Render pins
  pins.value.forEach(pin => {
    const x = pin.position.x * containerWidth
    const y = pin.position.y * containerHeight

    const pinCircle = new Circle({
      left: x,
      top: y,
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

    const pinGroup = new Group([pinCircle, pinText], {
      left: x,
      top: y,
      originX: 'center',
      originY: 'center',
      selectable: false,
      evented: true
    })

    pinGroup.pinId = pin.id
    pinGroup.timestamp = pin.timestamp || 0
    previewCanvas.value.add(pinGroup)

    // Store reference
    pinCanvasObjects.set(pin.id, pinGroup)
  })

  // Render shapes
  shapes.value.forEach(shape => {
    const coords = shape.coordinates
    const x = coords.x * containerWidth
    const y = coords.y * containerHeight
    const width = coords.width * containerWidth
    const height = coords.height * containerHeight

    let fabricShape

    switch (shape.shapeType) {
      case SHAPE_TYPES.RECTANGLE.value:
      case SHAPE_TYPES.SQUARE.value:
        fabricShape = new Rect({
          left: x,
          top: y,
          width: width,
          height: height,
          fill: shape.style.fill,
          stroke: shape.style.stroke,
          strokeWidth: shape.style.strokeWidth,
          opacity: shape.style.opacity,
          selectable: false,
          evented: true
        })
        break
      case SHAPE_TYPES.CIRCLE.value:
        fabricShape = new Circle({
          left: coords.centerX * containerWidth,
          top: coords.centerY * containerHeight,
          radius: coords.radius * containerWidth,
          fill: shape.style.fill,
          stroke: shape.style.stroke,
          strokeWidth: shape.style.strokeWidth,
          opacity: shape.style.opacity,
          originX: 'center',
          originY: 'center',
          selectable: false,
          evented: true
        })
        break
      case SHAPE_TYPES.TRIANGLE.value:
        if (coords.points) {
          const points = coords.points.map(p => ({
            x: p.x * containerWidth,
            y: p.y * containerHeight
          }))
          fabricShape = new Polygon(points, {
            fill: shape.style.fill,
            stroke: shape.style.stroke,
            strokeWidth: shape.style.strokeWidth,
            opacity: shape.style.opacity,
            selectable: false,
            evented: true
          })
        }
        break
    }

    if (fabricShape) {
      fabricShape.shapeId = shape.id
      fabricShape.timestamp = shape.timestamp || 0
      fabricShape.defaultOpacity = shape.style.opacity
      previewCanvas.value.add(fabricShape)

      // Store reference
      shapeCanvasObjects.set(shape.id, fabricShape)
    }
  })

  // Store references globally for updateVisibleAnnotations
  previewPinObjects.value = pinCanvasObjects
  previewShapeObjects.value = shapeCanvasObjects

  previewCanvas.value.requestRenderAll()
}

// Methods - Video Playback
const handleVideoLoaded = () => {
  if (previewVideoElement.value) {
    videoDuration.value = previewVideoElement.value.duration
    videoWidth.value = previewVideoElement.value.videoWidth
    videoHeight.value = previewVideoElement.value.videoHeight
  }
}

const handleTimeUpdate = () => {
  if (previewVideoElement.value) {
    currentTime.value = previewVideoElement.value.currentTime
    playbackProgress.value = (currentTime.value / videoDuration.value) * 100

    // Update visible annotations based on current time
    updateVisibleAnnotations()
  }
}

const handleVideoPlay = () => {
  isPlaying.value = true
}

const handleVideoPause = () => {
  isPlaying.value = false
}

const togglePlayPause = () => {
  if (!previewVideoElement.value) return

  if (isPlaying.value) {
    previewVideoElement.value.pause()
  } else {
    previewVideoElement.value.play()
  }
}

const toggleMute = () => {
  if (!previewVideoElement.value) return

  isMuted.value = !isMuted.value
  previewVideoElement.value.muted = isMuted.value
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

const updateVisibleAnnotations = () => {
  if (!previewCanvas.value) return

  const tolerance = 0.5 // Show pins/shapes within 0.5 seconds of their timestamp

  // Update pin visibility
  previewPinObjects.value.forEach((pinObj) => {
    const pinTimestamp = pinObj.timestamp || 0
    const isVisible = Math.abs(currentTime.value - pinTimestamp) <= tolerance
    pinObj.set({ opacity: isVisible ? 1 : 0 })
  })

  // Update shape visibility
  previewShapeObjects.value.forEach((shapeObj) => {
    const shapeTimestamp = shapeObj.timestamp || 0
    const isVisible = Math.abs(currentTime.value - shapeTimestamp) <= tolerance
    const defaultOpacity = shapeObj.defaultOpacity || 0.5
    shapeObj.set({ opacity: isVisible ? defaultOpacity : 0 })
  })

  previewCanvas.value.requestRenderAll()
}

// Methods - Annotations Drawer
const toggleDrawer = () => {
  drawerOpen.value = !drawerOpen.value
}

const handleSelectAnnotation = (annotation) => {
  selectedAnnotation.value = annotation

  // Seek to timestamp
  seekToTimestamp(annotation.timestamp)

  // Load notes from backend
  loadPinNotes(annotation.id)

  // Open notes dialog
  showPinNotesDialog.value = true

  // Set default subject
  newNoteData.value = {
    subject: annotation.type === 'pin'
      ? `Pin #${annotation.displayOrder} Note`
      : `${getShapeLabel(annotation.shapeType)} Note`,
    noteContent: '',
    mentions: []
  }
}

const loadPinNotes = async (pinId) => {
  if (!pinId || !props.galleryItem?.nodeId) {
    annotationNotes.value = []
    return
  }

  loadingNotes.value = true
  try {
    // For saved pins/shapes, load from API
    const response = await noteService.getNodeNotes(props.galleryItem.nodeId)

    if (response.success && response.data) {
      const allNotes = response.data.content || response.data
      annotationNotes.value = Array.isArray(allNotes)
        ? allNotes.filter(note => note.flagId === pinId)
        : []
    } else {
      annotationNotes.value = []
    }
  } catch (error) {
    console.error('Failed to load pin notes:', error)
    annotationNotes.value = []
  } finally {
    loadingNotes.value = false
  }
}

const closePinNotesDialog = () => {
  showPinNotesDialog.value = false
  selectedAnnotation.value = null
  annotationNotes.value = []
  newNoteData.value = {
    subject: '',
    noteContent: '',
    mentions: []
  }
}

const handleNoteSave = async (noteData) => {
  if (!selectedAnnotation.value) return
  if (!noteData.noteContent?.trim()) {
    showError('Note content is required')
    return
  }

  try {
    const currentUserId = getCurrentUserId()
    if (!currentUserId) {
      showError('User not authenticated')
      return
    }

    // Prepare note data for backend
    const apiNoteData = noteService.processNoteForBackend({
      subject: noteData.subject?.trim() || (selectedAnnotation.value.type === 'pin'
        ? `Pin #${selectedAnnotation.value.displayOrder} Note`
        : `${getShapeLabel(selectedAnnotation.value.shapeType)} Note`),
      noteContent: noteData.noteContent,
      noteType: noteData.noteType || 'General',
      isImportant: noteData.isImportant || false,
      isPrivate: noteData.isPrivate || false,
      mentions: noteData.mentions || [],
      nodeId: props.galleryItem.nodeId,
      nodeGalleryId: props.galleryItem.recCode,
      flagId: selectedAnnotation.value.id,
      userId: currentUserId
    })

    // Save note to backend
    const response = await noteService.createNote(apiNoteData)

    if (response.success) {
      // Add to local notes array
      annotationNotes.value.push(response.data)

      // Update local pins/shapes array with note reference
      if (selectedAnnotation.value.type === 'pin') {
        const pin = pins.value.find(p => p.id === selectedAnnotation.value.id)
        if (pin) {
          if (!pin.notes) pin.notes = []
          pin.notes.push(response.data)
        }
      } else {
        const shape = shapes.value.find(s => s.id === selectedAnnotation.value.id)
        if (shape) {
          if (!shape.notes) shape.notes = []
          shape.notes.push(response.data)
        }
      }

      showSuccess('Note added successfully')

      // Reset note form
      newNoteData.value = {
        subject: selectedAnnotation.value.type === 'pin'
          ? `Pin #${selectedAnnotation.value.displayOrder} Note`
          : `${getShapeLabel(selectedAnnotation.value.shapeType)} Note`,
        noteContent: '',
        mentions: []
      }

      // Reload notes to ensure sync
      await loadPinNotes(selectedAnnotation.value.id)
    }
  } catch (error) {
    console.error('Error saving note:', error)
    showError('Failed to save note: ' + (error.response?.data?.message || error.message))
  }
}

const deleteAnnotationNote = async (index) => {
  if (!selectedAnnotation.value || !annotationNotes.value[index]) return

  $q.dialog({
    title: 'Delete Note',
    message: 'Are you sure you want to delete this note?',
    cancel: true,
    persistent: true
  }).onOk(async () => {
    try {
      const noteToDelete = annotationNotes.value[index]

      // Delete from backend
      if (noteToDelete.recCode) {
        await noteService.deleteNote(noteToDelete.recCode)
      }

      // Remove from local array
      annotationNotes.value.splice(index, 1)

      // Update local annotation
      const annotation = annotationsList.value.find(a => a.id === selectedAnnotation.value.id)
      if (annotation && annotation.notes) {
        annotation.notes.splice(index, 1)
      }

      // Update pins/shapes array
      if (selectedAnnotation.value.type === 'pin') {
        const pin = pins.value.find(p => p.id === selectedAnnotation.value.id)
        if (pin && pin.notes) {
          pin.notes.splice(index, 1)
        }
      } else {
        const shape = shapes.value.find(s => s.id === selectedAnnotation.value.id)
        if (shape && shape.notes) {
          shape.notes.splice(index, 1)
        }
      }

      showSuccess('Note deleted successfully')
    } catch (error) {
      console.error('Error deleting note:', error)
      showError('Failed to delete note')
    }
  })
}

// Methods - Save Video
const saveVideoWithPinsAndShapes = async () => {
  if (!canSaveVideo.value) return

  isSaving.value = true
  try {
    // Convert blob to file
    const response = await fetch(recordedVideoUrl.value)
    const blob = await response.blob()
    const fileName = `video_${new Date().toISOString().replace(/[:.]/g, '-')}.webm`
    const file = new File([blob], fileName, { type: 'video/webm' })

    // Prepare upload data
    const uploadData = {
      nodeId: props.galleryItem.nodeId,
      mediaCategory: 'PROGRESS',
      caption: 'Video recording with annotations',
      isPublic: true,
      sortOrder: 0,
      metadata: {
        captureSource: 'camera',
        recordingDuration: recordingDuration.value,
        videoDuration: videoDuration.value,
        videoWidth: videoWidth.value,
        videoHeight: videoHeight.value,
        pinCount: pins.value.length,
        shapeCount: shapes.value.length
      }
    }

    console.log('Uploading video...', uploadData)

    // Upload video
    const uploadResult = await galleryStore.uploadSingleFile(file, uploadData)
    const videoRecCode = uploadResult.results[0].recCode

    console.log('Video uploaded successfully:', videoRecCode)

    // Set current gallery in pdfPinStore
    pdfPinStore.setCurrentGallery(videoRecCode)

    // Create pins
    let successfulPins = 0
    for (const pin of pins.value) {
      try {
        const pinData = {
          nodeGalleryId: videoRecCode,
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
        console.log(`Pin #${pin.displayOrder} created`, createdPin)

        // Create notes for this pin
        if (pin.notes && pin.notes.length > 0) {
          for (const note of pin.notes) {
            await pdfPinStore.createNote({
              pinId: createdPin.recCode,
              subject: note.subject,
              noteContent: note.noteContent,
              mentions: note.mentions || []
            })
          }
        }

        successfulPins++
      } catch (error) {
        console.error(`Error creating pin #${pin.displayOrder}:`, error)
      }
    }

    // Create shapes
    let successfulShapes = 0
    for (const shape of shapes.value) {
      try {
        const shapeData = {
          nodeGalleryId: videoRecCode,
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
        console.log('Shape created', createdShape)

        // Create notes for this shape
        if (shape.notes && shape.notes.length > 0) {
          for (const note of shape.notes) {
            await pdfPinStore.createNote({
              pinId: createdShape.recCode,
              subject: note.subject,
              noteContent: note.noteContent,
              mentions: note.mentions || []
            })
          }
        }

        successfulShapes++
      } catch (error) {
        console.error('Error creating shape:', error)
      }
    }

    console.log(`Save completed: ${successfulPins}/${pins.value.length} pins, ${successfulShapes}/${shapes.value.length} shapes`)

    showSuccess(`Video saved with ${successfulPins} pins and ${successfulShapes} shapes`)

    // Emit save event
    emit('save', {
      videoRecCode,
      pins: successfulPins,
      shapes: successfulShapes
    })

    // Clean up
    cleanup()
  } catch (error) {
    console.error('Error saving video:', error)
    showError('Failed to save video: ' + (error.message || 'Unknown error'))
  } finally {
    isSaving.value = false
  }
}

// Methods - Mode Management and Interaction (Preview Mode)
const setMode = (mode) => {
  console.log('setMode called:', mode)
  interactionMode.value = mode
  fabOpen.value = false
  onModeChange(mode)
}

const getShapeIcon = (shapeType) => {
  const shape = Object.values(SHAPE_TYPES).find(s => s.value === shapeType)
  return shape ? shape.icon : 'crop_square'
}

const onModeChange = (mode) => {
  console.log('onModeChange called:', mode, 'canvas exists:', !!previewCanvas.value)
  if (!previewCanvas.value) return

  previewCanvas.value.discardActiveObject()

  switch (mode) {
    case 'pan':
      console.log('Setting pan mode')
      previewCanvas.value.selection = false
      previewCanvas.value.defaultCursor = 'grab'
      previewCanvas.value.moveCursor = 'grabbing'
      previewCanvas.value.forEachObject(obj => {
        obj.selectable = false
        obj.evented = false
      })
      break

    case 'select':
      console.log('Setting select mode')
      previewCanvas.value.selection = true
      previewCanvas.value.defaultCursor = 'default'
      previewCanvas.value.moveCursor = 'move'
      previewCanvas.value.forEachObject(obj => {
        if (obj.pinId || obj.shapeId) {
          obj.selectable = true
          obj.evented = true
        }
      })
      break

    case 'pin':
    case 'shape':
      console.log('Setting', mode, 'mode')
      previewCanvas.value.selection = false
      previewCanvas.value.defaultCursor = 'crosshair'
      previewCanvas.value.forEachObject(obj => {
        obj.selectable = false
        obj.evented = false
      })
      break
  }

  previewCanvas.value.requestRenderAll()
  console.log('Mode change complete, cursor:', previewCanvas.value.defaultCursor)
}

const viewSelectedPinNotes = () => {
  if (!previewCanvas.value) return

  const activeObjects = previewCanvas.value.getActiveObjects()
  if (activeObjects.length === 1) {
    const obj = activeObjects[0]
    const annotation = annotationsList.value.find(a => a.id === (obj.pinId || obj.shapeId))
    if (annotation) {
      handleSelectAnnotation(annotation)
    }
  }
}

const deleteSelectedPins = async () => {
  if (!previewCanvas.value) return

  const selected = previewCanvas.value.getActiveObjects()
  if (selected.length === 0) return

  try {
    for (const obj of selected) {
      const id = obj.pinId || obj.shapeId
      if (id) {
        // Delete from backend
        await pdfPinStore.deletePin(id)

        // Remove from canvas
        previewCanvas.value.remove(obj)

        // Remove from local arrays
        if (obj.pinId) {
          pins.value = pins.value.filter(p => p.id !== id)
          previewPinObjects.value.delete(id)
        } else if (obj.shapeId) {
          shapes.value = shapes.value.filter(s => s.id !== id)
          previewShapeObjects.value.delete(id)
        }
      }
    }

    previewCanvas.value.discardActiveObject()
    showSuccess('Selected items deleted')
    selectedPinsCount.value = 0
  } catch (error) {
    console.error('Error deleting items:', error)
    showError('Failed to delete items')
  }
}

// Methods - Utility
const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const getPinColorHex = (colorValue) => {
  return PIN_COLORS[colorValue]?.hex || '#FF0000'
}

const getPinColorLabel = (colorValue) => {
  return PIN_COLORS[colorValue]?.label || 'Red'
}

const getShapeLabel = (shapeType) => {
  return SHAPE_TYPES[shapeType]?.label || shapeType
}

const getTimelineMarkerStyle = (item) => {
  return {
    position: 'absolute',
    left: `${(item.timestamp / videoDuration.value) * 100}%`,
    top: '-8px',
    transform: 'translateX(-50%)',
    zIndex: 10
  }
}

const getTimelineMarkerColor = (item) => {
  if (item.type === 'pin') {
    return getPinColorLabel(item.color).toLowerCase()
  }
  return 'grey'
}

const showSuccess = (message) => {
  $q.notify({
    type: 'positive',
    message,
    position: 'top',
    timeout: 2000
  })
}

const showError = (message) => {
  $q.notify({
    type: 'negative',
    message,
    position: 'top',
    timeout: 3000
  })
}

const handleClose = () => {
  cleanup()
  emit('close')
}

const cleanup = () => {
  stopCamera()

  if (recordingTimer.value) {
    clearInterval(recordingTimer.value)
    recordingTimer.value = null
  }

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
  tempPinsData.value = []
  tempShapesData.value = []
}

// Methods - Load Video and Pins
const loadVideo = async () => {
  if (!props.galleryItem) return

  isInitializing.value = true
  try {
    // If temporary video, start camera for recording
    if (isTemporaryVideo.value) {
      await initializeCamera()
    } else if (props.galleryItem?.fileUrl) {
      // If existing video, load in preview mode
      recordedVideoUrl.value = props.galleryItem.fileUrl
      isPreview.value = true

      await nextTick()

      // Ensure video element loads
      if (previewVideoElement.value) {
        previewVideoElement.value.load()
      }

      initializePreviewCanvas()

      // Load existing pins and shapes from backend
      await loadVideoPins()
    }
  } catch (error) {
    console.error('Error loading video:', error)
    showError('Failed to load video')
  } finally {
    isInitializing.value = false
  }
}

const loadVideoPins = async () => {
  try {
    if (props.galleryItem.recCode?.startsWith('temp-')) {
      console.log('Skipping pin load for temporary video')
      return
    }

    // Set current gallery and load pins
    pdfPinStore.setCurrentGallery(props.galleryItem.recCode)
    await pdfPinStore.loadPinsByPage(props.galleryItem.recCode, 1)

    const items = pdfPinStore.currentPagePins
    console.log(`Loading ${items.length} items for video`)

    // Clear existing pins/shapes
    pins.value = []
    shapes.value = []

    // Create pin/shape objects from loaded data
    items.forEach(item => {
      const objectType = item.pdfCoordinates?.objectType
      if (objectType === 'shape') {
        // Add to shapes array
        shapes.value.push({
          id: item.recCode,
          type: 'shape',
          shapeType: item.pdfCoordinates.shapeType,
          timestamp: item.pdfCoordinates.timestamp || 0,
          coordinates: item.pdfCoordinates.shapeCoordinates,
          style: item.pdfCoordinates.shapeStyle || {
            fill: '#FF0000',
            stroke: '#FF0000',
            strokeWidth: 2,
            opacity: 0.5
          },
          notes: []
        })
      } else {
        // Add to pins array
        pins.value.push({
          id: item.recCode,
          type: 'pin',
          color: item.pinColor,
          timestamp: item.pdfCoordinates.timestamp || 0,
          position: {
            x: item.pdfCoordinates.normalizedX,
            y: item.pdfCoordinates.normalizedY
          },
          displayPosition: {
            x: item.pdfCoordinates.canvasX,
            y: item.pdfCoordinates.canvasY
          },
          displayOrder: item.displayOrder,
          notes: []
        })
      }
    })

    console.log(`Loaded ${pins.value.length} pins and ${shapes.value.length} shapes`)

    // Re-render annotations on canvas
    await nextTick()
    renderPreviewAnnotations()

  } catch (error) {
    console.error('Error loading pins and shapes:', error)
    showError('Failed to load annotations')
  }
}

// Lifecycle
onMounted(async () => {
  await nextTick()
  await loadVideo()
})

onUnmounted(() => {
  cleanup()
})

// Watchers
watch(() => props.galleryItem, async (newItem) => {
  if (newItem) {
    await loadVideo()
  }
})

watch(() => pins.value, (newPins) => {
  tempPinsData.value = newPins
}, { deep: true })

watch(() => shapes.value, (newShapes) => {
  tempShapesData.value = newShapes
}, { deep: true })
</script>

<style lang="scss" scoped>
.fabric-video-editor {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #000;
  overflow: hidden;
}

.title-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: $grey-9;
  padding: 8px 16px;
  min-height: 56px;
  flex-shrink: 0;
  gap: 16px;
}

.title-center-controls {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.title-right-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.time-display {
  color: white;
  font-family: monospace;
  font-size: 14px;
}

.recording-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
}

.recording-dot {
  animation: pulse 1s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.video-canvas-container {
  flex: 1;
  position: relative;
  overflow: hidden;
  background: #000;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 0;
}

.video-preview,
.video-player {
  max-width: 100%;
  max-height: 100%;
  width: auto;
  height: auto;
  display: block;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 1;
  pointer-events: none;
}

.recording-canvas,
.preview-canvas {
  display: block;
  width: 100%;
  height: 100%;
  position: absolute;
  top: 0;
  left: 0;
  z-index: 2;
}

.preview-canvas.canvas-interactive {
  pointer-events: auto;
}

/* Fabric.js creates these canvas elements automatically */
:deep(.upper-canvas) {
  z-index: 10 !important;
  pointer-events: auto !important;
}

:deep(.lower-canvas) {
  pointer-events: none !important;
}

.centered-speed-dial {
  position: absolute !important;
  top: 50% !important;
  left: 50% !important;
  transform: translate(-50%, -50%) !important;
  z-index: 9999 !important;
}

.recording-controls {
  position: absolute;
  bottom: 32px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 100;
}

.record-button,
.stop-button {
  width: 80px;
  height: 80px;
}

.video-timeline-container {
  background: rgba(0, 0, 0, 0.8);
  padding: 16px;
  flex-shrink: 0;
}

.timeline-wrapper {
  position: relative;
  height: 6px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 3px;
  cursor: pointer;

  &:hover {
    background: rgba(255, 255, 255, 0.4);
  }
}

.timeline-progress {
  height: 100%;
  background: #1976d2;
  border-radius: 3px;
  transition: width 0.1s ease;
}

.timeline-marker {
  cursor: pointer;
  transition: transform 0.2s ease;

  &:hover {
    transform: translate(-50%, -50%) scale(1.3) !important;
  }
}

/* Action Buttons Overlay */
.action-buttons-overlay {
  position: absolute;
  top: 16px;
  right: 16px;
  z-index: 500;
  display: flex;
  gap: 8px;
  pointer-events: auto;
}

/* FAB Customization */
.active-mode {
  background-color: var(--q-primary) !important;
  color: white !important;
}

.fab-label-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

// Notes Dialog
.notes-dialog-card {
  background: white;
}

.notes-dialog-header {
  background: $grey-9;
  color: white;
}

.notes-dialog-content {
  max-height: 70vh;
  overflow-y: auto;
}

.section-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 16px;
  color: #424242;
}

.existing-notes {
  .note-item {
    background: #fafafa;
    transition: background 0.2s;

    &:hover {
      background: #f0f0f0;
    }
  }
}

.new-note-section {
  background: transparent;
}

// Dark Mode Support
body.body--dark {
  .fabric-video-editor {
    background: $dark-page;
  }

  .title-bar {
    background: $dark-page;
  }

  .notes-dialog-card {
    background: $dark;
  }

  .notes-dialog-header {
    background: $dark-page;
  }

  .section-title {
    color: white;
  }

  .existing-notes {
    .note-item {
      background: rgba(255, 255, 255, 0.05);

      &:hover {
        background: rgba(255, 255, 255, 0.1);
      }
    }
  }
}

// Mobile Responsive
@media (max-width: $breakpoint-sm-max) {
  .title-bar {
    padding: 8px;
    min-height: 48px;
  }

  .time-display {
    font-size: 12px;
  }

  .recording-controls {
    bottom: 24px;
  }

  .record-button,
  .stop-button {
    width: 64px;
    height: 64px;
  }
}
</style>
