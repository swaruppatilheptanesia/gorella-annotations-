<template>
  <div class="fabric-video-viewer">
    <!-- Minimal Top Bar with Video Controls -->
    <div class="top-bar bg-grey-9 text-white">
      <!-- Info Row -->
      <div class="q-pa-sm">
        <div class="row items-center justify-between">
          <div class="text-caption">
            {{ formatTime(currentTime) }} / {{ formatTime(videoDuration) }} | {{ currentVideoPinCount }} pins | {{ currentVideoShapeCount }} shapes | {{ selectedPinsCount }} selected
          </div>

          <q-btn
            icon="close"
            flat
            round
            dense
            color="white"
            @click="handleClose"
            v-if="props.showClose"
          >
            <q-tooltip>Close</q-tooltip>
          </q-btn>
        </div>
      </div>

      <!-- Video Controls Row -->
      <div class="video-controls-bar q-px-sm q-pb-sm">
        <div class="row items-center justify-center q-gutter-sm">
          <q-btn
            dense
            flat
            :icon="isPlaying ? 'pause' : 'play_arrow'"
            @click="togglePlayPause"
            color="white"
            size="md"
          >
            <q-tooltip>{{ isPlaying ? 'Pause' : 'Play' }}</q-tooltip>
          </q-btn>

          <q-btn
            dense
            flat
            :icon="isMuted ? 'volume_off' : 'volume_up'"
            @click="toggleMute"
            color="white"
            size="sm"
          >
            <q-tooltip>{{ isMuted ? 'Unmute' : 'Mute' }}</q-tooltip>
          </q-btn>

          <q-slider
            v-model="volume"
            :min="0"
            :max="100"
            @update:model-value="updateVolume"
            style="width: 100px"
            dense
            color="white"
          />

          <q-btn
            icon="fullscreen"
            flat
            dense
            color="white"
            @click="toggleFullscreen"
            size="sm"
          >
            <q-tooltip>Fullscreen</q-tooltip>
          </q-btn>
        </div>
      </div>
    </div>

    <!-- Video Canvas Container -->
    <div class="video-canvas-container" ref="videoCanvasContainer">
      <!-- Fabric Canvas Overlay -->
      <canvas
        ref="fabricCanvas"
        class="video-canvas"
        :class="{ 'canvas-interactive': interactionMode !== 'pan' }"
        @contextmenu.prevent
      ></canvas>
      <!-- Video Element -->
      <video
        ref="videoElement"
        class="video-player"
        @loadedmetadata="handleVideoLoaded"
        @timeupdate="handleTimeUpdate"
        @play="handleVideoPlay"
        @pause="handleVideoPause"
        crossorigin="anonymous"
      ></video>

      <!-- Action Buttons - Top Right (when in select mode) -->
      <div v-if="interactionMode === 'select' && (selectedPinsCount > 0 || selectedObjectNoteCount > 0)" class="action-buttons-overlay">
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

      <!-- Save Button Overlay - Top Right (for temporary videos) -->
      <div v-if="isTemporaryVideo && canSaveVideo" class="save-button-overlay">
        <q-btn
          color="positive"
          icon="save"
          :label="`Save (${tempPinsData.length}p, ${tempShapesData.length}s)`"
          @click="saveVideoWithPinsAndShapes"
          :loading="isSavingVideo"
          rounded
        >
          <q-tooltip>Save Video</q-tooltip>
        </q-btn>
      </div>
    </div>

    <!-- Video Timeline with Pin Markers -->
    <div class="video-timeline-container" ref="timelineContainer">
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

    <!-- Main FAB - Bottom Right -->
    <q-page-sticky position="bottom-right" :offset="[18, 80]" style="z-index: 1000;" v-if="props.showFab">
      <q-fab
        v-model="fabOpen"
        icon="menu"
        direction="up"
        color="primary"
        :disable="loading"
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

    <!-- Mode Controls FAB - Bottom Right (when a mode is active) -->
    <q-page-sticky v-if="interactionMode !== 'pan' && props.showFab" position="bottom-right" :offset="[94, 80]" style="z-index: 1000;">
      <q-fab
        v-model="controlsFabOpen"
        icon="settings"
        direction="left"
        color="secondary"
        :disable="loading"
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

    <!-- Loading -->
    <q-inner-loading :showing="loading">
      <q-spinner-gears size="50px" color="primary" />
    </q-inner-loading>

    <!-- Error Banner -->
    <q-banner v-if="errorMessage" class="bg-negative text-white">
      <template v-slot:avatar>
        <q-icon name="error" />
      </template>
      {{ errorMessage }}
      <template v-slot:action>
        <q-btn flat label="Retry" @click="retryLoad" />
      </template>
    </q-banner>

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

    <!-- Pin Note Dialog with NoteEditor (KEEP EXISTING) -->
    <q-dialog v-model="showPinDialog" persistent maximized>
      <q-card>
        <q-card-section class="row items-center q-pb-none">
          <div class="text-h6">
            {{ editingPin ? (editingPin.isPin ? 'Edit Pin Note' : 'Edit Shape Note') : (interactionMode === 'pin' ? 'Add Pin Note' : 'Add Shape Note') }}
          </div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-card-section>
          <NoteEditor
            v-model:subject="pinNoteData.subject"
            v-model:noteContent="pinNoteData.noteContent"
            v-model:mentions="pinNoteData.mentions"
            v-model:noteType="pinNoteData.noteType"
            v-model:isImportant="pinNoteData.isImportant"
            v-model:isPrivate="pinNoteData.isPrivate"
            :projectUsers="props.projectUsers"
          />
        </q-card-section>

        <q-card-actions align="right">
          <q-btn flat label="Cancel" color="grey" v-close-popup @click="cancelPinNote" />
          <q-btn flat label="Save" color="primary" @click="savePinNote" :loading="loadingAction" />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- Pin Notes List Dialog (KEEP EXISTING) -->
    <q-dialog v-model="showPinNotesDialog" persistent maximized>
      <q-card>
        <q-card-section class="row items-center q-pb-none">
          <div class="text-h6">Notes ({{ pinNotes.length }})</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-card-section>
          <q-inner-loading :showing="loadingPinNotes">
            <q-spinner-gears size="50px" color="primary" />
          </q-inner-loading>

          <div v-if="!loadingPinNotes && pinNotes.length === 0" class="text-center text-grey-6 q-pa-md">
            No notes yet. Click "Add Note" to create one.
          </div>

          <div v-if="!loadingPinNotes && pinNotes.length > 0" class="existing-notes">
            <q-list separator>
              <q-item v-for="note in pinNotes" :key="note.tempRecCode || note.recCode" class="note-item">
                <q-item-section>
                  <q-item-label class="text-weight-medium">
                    {{ note.subject }}
                    <q-chip v-if="note.isImportant" dense size="sm" color="red" text-color="white" icon="priority_high">
                      Important
                    </q-chip>
                    <q-chip v-if="note.isPrivate" dense size="sm" color="grey" text-color="white" icon="lock">
                      Private
                    </q-chip>
                  </q-item-label>
                  <q-item-label caption>{{ note.noteType }}</q-item-label>
                  <q-item-label caption class="q-mt-sm"><span v-html="note.noteContent"></span></q-item-label>
                  <q-item-label caption class="q-mt-xs text-grey-6">
                    {{ note.insertDate ? new Date(note.insertDate).toLocaleString() : 'Just now' }}
                  </q-item-label>
                </q-item-section>
                <q-item-section side>
                  <div class="row q-gutter-xs">
                    <q-btn size="sm" flat round icon="edit" color="primary" @click="editExistingNote(note)" />
                    <q-btn size="sm" flat round icon="delete" color="negative" @click="deleteNoteConfirm(note)" />
                  </div>
                </q-item-section>
              </q-item>
            </q-list>
          </div>

          <div class="new-note-section q-mt-md">
            <q-card flat bordered>
              <q-card-section>
                <div class="text-subtitle2 q-mb-md">Add New Note</div>
                <NoteEditor
                  v-model:subject="pinNoteData.subject"
                  v-model:noteContent="pinNoteData.noteContent"
                  v-model:mentions="pinNoteData.mentions"
                  v-model:noteType="pinNoteData.noteType"
                  v-model:isImportant="pinNoteData.isImportant"
                  v-model:isPrivate="pinNoteData.isPrivate"
                  :projectUsers="props.projectUsers"
                />
              </q-card-section>
              <q-card-actions align="right">
                <q-btn flat label="Cancel" color="grey" @click="cancelAddNote" />
                <q-btn flat label="Add Note" color="primary" @click="saveNewNote" :loading="loadingAction" />
              </q-card-actions>
            </q-card>
          </div>
        </q-card-section>
      </q-card>
    </q-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { Rect, Canvas, Circle, Group, Text, Polygon, Pattern } from 'fabric'
import { usePdfPinStore } from 'src/stores/pdf-pin'
import NoteEditor from 'src/components/NoteEditorOld.vue'
import noteService from 'src/services/api/note.service'
import { getCurrentUserId } from 'src/utils/auth'
import { useGalleryStore } from 'stores/gallery'

import {
  SHAPE_TYPES,
  FILL_PATTERNS,
  SHAPE_COLORS,
  SHAPE_DEFAULTS,
  PIN_COLORS
} from 'src/constants/pdf-pin.constants'

// Pin enums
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

const props = defineProps({
  galleryItem: {
    type: Object,
    required: true
  },
  projectUsers: {
    type: Array,
    default: () => []
  },
  tempPins: {
    type: Array,
    default: () => []
  },
  tempShapes: {
    type: Array,
    default: () => []
  },
  embedded: {
    type: Boolean,
    default: false
  },
  showClose: {
    type: Boolean,
    default: true
  },
  showFab: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['close'])

const isMuted = ref(false)
const volume = ref(100)

// Stores
const pdfPinStore = usePdfPinStore()
const galleryStore = useGalleryStore()

// Refs
const videoCanvasContainer = ref(null)
const videoElement = ref(null)
const fabricCanvas = ref(null)
const canvas = ref(null)
const timelineContainer = ref(null)
const loading = ref(false)
const loadingAction = ref(false)
const errorMessage = ref('')
const interactionMode = ref('pan')

// Video state
const videoDuration = ref(0)
const currentTime = ref(0)
const playbackProgress = ref(0)
const isPlaying = ref(false)

// Pin creation/editing
const showPinDialog = ref(false)
const pinNoteData = ref({
  subject: '',
  noteContent: '',
  mentions: [],
  noteType: 'General',
  isImportant: false,
  isPrivate: false
})
const editingPin = ref(null)
const selectedPinType = ref(PIN_TYPE_MAP.NOTE.value)
const selectedPinColor = ref(PIN_COLOR_MAP.RED.value)
const updateNodeStatus = ref(false)
const selectedNodeId = ref(null)
const targetNodeStatus = ref('')

const loadingPinNotes = ref(false)
const pinNotes = ref([])
const selectedPinsCount = ref(0)
const selectedPinForNotes = ref(null)

// Note editing state
const editingNoteId = ref(null)
const editingNoteData = ref(null)
const selectedObjectNoteCount = ref(0)

// Canvas and video overlay state
const pinObjects = ref(new Map())
const shapeObjects = ref(new Map())
const selectableNodes = ref([])

// Shape state
const selectedShapeType = ref(SHAPE_TYPES.RECTANGLE.value)
const selectedFillColor = ref(SHAPE_DEFAULTS.FILL_COLOR)
const selectedFillPattern = ref(SHAPE_DEFAULTS.FILL_PATTERN)
const selectedStrokeColor = ref(SHAPE_DEFAULTS.STROKE_COLOR)
const selectedStrokeWidth = ref(SHAPE_DEFAULTS.STROKE_WIDTH)
const selectedOpacity = ref(SHAPE_DEFAULTS.OPACITY)

const isDrawingShape = ref(false)
const drawingShape = ref(null)
const shapeStartPoint = ref(null)

const selectedShapeAnnotationType = ref(PIN_TYPE_MAP.NOTE.value)
const selectedShapeAnnotationColor = ref(PIN_COLOR_MAP.RED.value)

// Temp video state
const isSavingVideo = ref(false)
const tempPinsData = ref([])
const tempShapesData = ref([])
const tempNotesData = ref([])  // Store temp note data

// Video dimensions
const videoWidth = ref(0)
const videoHeight = ref(0)

// Add after existing refs (search for similar refs in your existing code)
const fabOpen = ref(false)
const controlsFabOpen = ref(false)
const showPinTypeDialog = ref(false)
const showPinColorDialog = ref(false)
const showShapeTypeDialog = ref(false)
const showFillDialog = ref(false)
const showStrokeDialog = ref(false)
const showShapePropertiesDialog = ref(false)

// Add this method after existing methods
const setMode = (mode) => {
  interactionMode.value = mode
  fabOpen.value = false
  onModeChange(mode)
}

// Helper method to get shape icon
const getShapeIcon = (shapeType) => {
  const shape = Object.values(SHAPE_TYPES).find(s => s.value === shapeType)
  return shape ? shape.icon : 'crop_square'
}

// Computed
const selectedPinTypeObj = computed(() => PIN_TYPE_MAP[selectedPinType.value] || PIN_TYPE_MAP.NOTE)
const currentVideoPinCount = computed(() => pinObjects.value.size)
const currentVideoShapeCount = computed(() => shapeObjects.value.size)
const pinTypeOptions = computed(() => Object.values(PIN_TYPE_MAP))
const pinColorOptions = computed(() => Object.values(PIN_COLOR_MAP))
const isTemporaryVideo = computed(() => props.galleryItem?.isTemporary === true)
const canSaveVideo = computed(() => {
  return isTemporaryVideo.value
})

const shapeColorOptions = computed(() =>
  Object.values(SHAPE_COLORS).map(color => ({ label: color.label, value: color.value }))
)

const fillPatternOptions = computed(() =>
  Object.values(FILL_PATTERNS).map(pattern => ({ label: pattern.label, value: pattern.value }))
)

const videoUrl = computed(() => {
  const url = props.galleryItem?.isTemporary
    ? props.galleryItem.fileUrl
    : (props.galleryItem?.fileUrl || props.galleryItem?.downloadUrl || '')
  return url
})

// Timeline items (pins + shapes grouped by timestamp)
const allTimelineItems = computed(() => {
  const items = new Map()

  pinObjects.value.forEach((pinObj, pinId) => {
    const timestamp = pinObj.pinData?.pdfCoordinates?.timestamp || 0
    const key = Math.round(timestamp * 10) / 10

    if (!items.has(key)) {
      items.set(key, {
        id: `timeline-${key}`,
        timestamp: key,
        type: 'pin',
        color: pinObj.pinData?.pinColor || 'RED',
        count: 1,
        items: [pinId]
      })
    } else {
      const item = items.get(key)
      item.count++
      item.items.push(pinId)
    }
  })

  shapeObjects.value.forEach((shapeObj, shapeId) => {
    const timestamp = shapeObj.shapeData?.pdfCoordinates?.timestamp || 0
    const key = Math.round(timestamp * 10) / 10

    if (!items.has(key)) {
      items.set(key, {
        id: `timeline-${key}`,
        timestamp: key,
        type: 'shape',
        color: shapeObj.shapeData?.pinColor || 'RED',
        count: 1,
        items: [shapeId]
      })
    } else {
      const item = items.get(key)
      item.count++
      item.items.push(shapeId)
    }
  })

  return Array.from(items.values())
})

// Methods
const handleClose = () => {
  if (videoElement.value) {
    videoElement.value.pause()
  }
  emit('close')
}

const initializeCanvas = () => {
  if (!fabricCanvas.value) {
    console.error('fabricCanvas ref not available')
    return
  }

  canvas.value = new Canvas(fabricCanvas.value, {
    backgroundColor: 'transparent',
    selection: true,
    preserveObjectStacking: true,
    enableRetinaScaling: true
  })

  console.log('Canvas initialized')
  resizeCanvas()
  setupCanvasEvents()
  // ADD THIS TEST:
  const upperCanvas = canvas.value.upperCanvasEl
  console.log('🔍 Upper canvas element:', upperCanvas)
  console.log('🔍 Upper canvas pointer-events:', window.getComputedStyle(upperCanvas).pointerEvents)
  console.log('🔍 Upper canvas position:', window.getComputedStyle(upperCanvas).position)
  console.log('🔍 Upper canvas z-index:', window.getComputedStyle(upperCanvas).zIndex)
}

const resizeCanvas = () => {
  if (!canvas.value || !videoCanvasContainer.value || !videoElement.value) return

  const container = videoCanvasContainer.value
  const containerWidth = container.clientWidth
  const containerHeight = container.clientHeight

  // Set canvas to fill container
  canvas.value.setDimensions({
    width: containerWidth,
    height: containerHeight
  })

  // Calculate video display size (handles letterboxing)
  if (videoWidth.value && videoHeight.value) {
    const videoAspect = videoWidth.value / videoHeight.value
    const containerAspect = containerWidth / containerHeight

    let displayWidth, displayHeight, offsetX, offsetY

    if (videoAspect > containerAspect) {
      displayWidth = containerWidth
      displayHeight = containerWidth / videoAspect
      offsetX = 0
      offsetY = (containerHeight - displayHeight) / 2
    } else {
      displayHeight = containerHeight
      displayWidth = containerHeight * videoAspect
      offsetX = (containerWidth - displayWidth) / 2
      offsetY = 0
    }

    canvas.value.videoDisplayBounds = {
      left: offsetX,
      top: offsetY,
      width: displayWidth,
      height: displayHeight
    }

    repositionPins()
    repositionShapes()
  }

  canvas.value.requestRenderAll()
}

const setupCanvasEvents = () => {
  if (!canvas.value) return

  let isVideoPanning = false
  let lastPosX = 0
  let lastPosY = 0

  canvas.value.on('mouse:down', (event) => {
    if (interactionMode.value === 'pin' && !event.target) {
      const pointer = canvas.value.getPointer(event.e)
      createPinAt(pointer.x, pointer.y)
    } else if (interactionMode.value === 'shape' && !event.target) {
      const pointer = canvas.value.getPointer(event.e)
      startDrawingShape(pointer)
    } else if (interactionMode.value === 'pan' && !event.target) {
      isVideoPanning = true
      const pointer = canvas.value.getPointer(event.e)
      lastPosX = pointer.x
      lastPosY = pointer.y
      canvas.value.defaultCursor = 'grabbing'
    }
  })

  canvas.value.on('mouse:move', (event) => {
    if (isVideoPanning && interactionMode.value === 'pan') {
      const pointer = canvas.value.getPointer(event.e)
      const deltaX = pointer.x - lastPosX
      const deltaY = pointer.y - lastPosY

      if (canvas.value.videoDisplayBounds) {
        canvas.value.videoDisplayBounds.left += deltaX
        canvas.value.videoDisplayBounds.top += deltaY
      }

      repositionPins()
      repositionShapes()
      lastPosX = pointer.x
      lastPosY = pointer.y
      canvas.value.requestRenderAll()
    }

    if (isDrawingShape.value && interactionMode.value === 'shape') {
      const pointer = canvas.value.getPointer(event.e)
      updateDrawingShape(pointer)
    }
  })

  canvas.value.on('mouse:up', async () => {
    if (isVideoPanning) {
      isVideoPanning = false
      canvas.value.defaultCursor = interactionMode.value === 'pan' ? 'grab' : 'default'
      updateAllPinCoords()
      updateAllShapeCoords()
    }

    if (isDrawingShape.value && interactionMode.value === 'shape') {
      await finishDrawingShape()
    }
  })

  canvas.value.on('selection:created', onSelectionChange)
  canvas.value.on('selection:updated', onSelectionChange)
  canvas.value.on('selection:cleared', () => {
    selectedPinsCount.value = 0
    selectedPinForNotes.value = null
    selectedObjectNoteCount.value = 0
    canvas.value.requestRenderAll()
  })

  canvas.value.on('object:modified', (event) => {
    if (event.target && event.target.isPin && interactionMode.value === 'select') {
      updatePinPosition(event.target)
    } else if (event.target && event.target.isShape && interactionMode.value === 'select') {
      updateShapePosition(event.target)
    }
  })
}

const calculateCoordinateSystems = (canvasX, canvasY) => {
  if (!canvas.value.videoDisplayBounds) return null

  const bounds = canvas.value.videoDisplayBounds
  const relativeX = canvasX - bounds.left
  const relativeY = canvasY - bounds.top

  const normalizedX = relativeX / bounds.width
  const normalizedY = relativeY / bounds.height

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
    imageWidth: Math.round(bounds.width),
    imageHeight: Math.round(bounds.height),
    zoomLevel: 1.0
  }
}

const createPinAt = async (x, y) => {
  const coordinates = calculateCoordinateSystems(x, y)
  if (!coordinates) return

  coordinates.objectType = 'pin'
  coordinates.timestamp = currentTime.value

  if (isTemporaryVideo.value) {
    const tempPinId = `temp-pin-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`
    const tempPinData = {
      recCode: tempPinId,
      displayOrder: tempPinsData.value.length + 1,
      pdfCoordinates: coordinates,
      pinColor: selectedPinColor.value,
      pinType: selectedPinType.value,
      noteText: '-',
      isTemporary: true
    }
    tempPinsData.value.push(tempPinData)
    createPinObject(tempPinData)
    showSuccess('Pin added (will be saved with video)')
    return
  }

  const pinData = {
    nodeGalleryId: props.galleryItem.recCode,
    pdfCoordinates: coordinates,
    pinColor: selectedPinColor.value,
    pinType: selectedPinType.value,
    noteText: '-',
    affectedNodeId: null,
    updateNodeStatus: false,
    targetNodeStatus: null
  }

  try {
    const createdPin = await pdfPinStore.createPin(pinData)
    if (createdPin) {
      createPinObject(createdPin)
      showSuccess('Pin created successfully')
    }
  } catch (error) {
    console.error('Error creating pin:', error)
    showError('Failed to create pin')
  }
}

const createPinObject = (pinData) => {
  if (!canvas.value || !canvas.value.videoDisplayBounds) return

  const bounds = canvas.value.videoDisplayBounds
  const pinX = bounds.left + (pinData.pdfCoordinates.normalizedX * bounds.width)
  const pinY = bounds.top + (pinData.pdfCoordinates.normalizedY * bounds.height)

  const pin = new Circle({
    left: pinX,
    top: pinY,
    radius: 12,
    fill: getPinColor(pinData.pinColor),
    stroke: 'white',
    strokeWidth: 2,
    shadow: 'rgba(0,0,0,0.3) 2px 2px 4px',
    selectable: true,
    hasControls: false,
    hasBorders: true,
    lockScalingX: true,
    lockScalingY: true,
    lockRotation: true,
    originX: 'center',
    originY: 'center'
  })

  const pinText = new Text(pinData.displayOrder?.toString() || '1', {
    left: pinX,
    top: pinY,
    fontSize: 10,
    fill: 'white',
    fontWeight: 'bold',
    textAlign: 'center',
    originX: 'center',
    originY: 'center',
    selectable: false,
    evented: false,
    excludeFromExport: true
  })

  const pinGroup = new Group([pin, pinText], {
    left: pinX,
    top: pinY,
    originX: 'center',
    originY: 'center',
    hasControls: false,
    lockScalingX: true,
    lockScalingY: true,
    lockRotation: true
  })

  pinGroup.isPin = true
  pinGroup.pinId = pinData.recCode
  pinGroup.pinData = pinData
  pinGroup.normalizedX = pinData.pdfCoordinates.normalizedX
  pinGroup.normalizedY = pinData.pdfCoordinates.normalizedY
  pinGroup.timestamp = pinData.pdfCoordinates.timestamp
  pinGroup.selectable = (interactionMode.value === 'select')
  pinGroup.evented = (interactionMode.value === 'select')

  canvas.value.add(pinGroup)
  pinObjects.value.set(pinData.recCode, pinGroup)
}

const getPinColor = (colorName) => {
  return PIN_COLORS[colorName]?.hex || '#FF0000'
}

const repositionPins = () => {
  if (!canvas.value.videoDisplayBounds) return

  const bounds = canvas.value.videoDisplayBounds

  pinObjects.value.forEach((pinGroup) => {
    if (pinGroup.normalizedX !== undefined && pinGroup.normalizedY !== undefined) {
      const newX = bounds.left + (pinGroup.normalizedX * bounds.width)
      const newY = bounds.top + (pinGroup.normalizedY * bounds.height)
      pinGroup.set({ left: newX, top: newY })
      pinGroup.setCoords()
    }
  })

  canvas.value.requestRenderAll()
}

// Shape methods
const createPatternFill = (patternType, color) => {
  if (patternType === FILL_PATTERNS.NONE.value || patternType === 'none') return 'transparent'
  if (patternType === FILL_PATTERNS.SOLID.value || patternType === 'solid') return color

  const patternCanvas = document.createElement('canvas')
  const ctx = patternCanvas.getContext('2d')

  if (patternType === FILL_PATTERNS.STRIPED.value || patternType === 'striped') {
    patternCanvas.width = 10
    patternCanvas.height = 10
    ctx.fillStyle = color
    ctx.fillRect(0, 0, 5, 10)
  } else if (patternType === FILL_PATTERNS.DOTTED.value || patternType === 'dotted') {
    patternCanvas.width = 10
    patternCanvas.height = 10
    ctx.fillStyle = color
    ctx.beginPath()
    ctx.arc(5, 5, 2, 0, 2 * Math.PI)
    ctx.fill()
  }

  return new Pattern({ source: patternCanvas, repeat: 'repeat' })
}

const startDrawingShape = (pointer) => {
  if (!canvas.value.videoDisplayBounds) return

  const bounds = canvas.value.videoDisplayBounds
  const { x, y } = pointer

  if (x < bounds.left || x > bounds.left + bounds.width ||
      y < bounds.top || y > bounds.top + bounds.height) {
    return
  }

  if (videoElement.value && !videoElement.value.paused) {
    videoElement.value.pause()
  }

  shapeStartPoint.value = { x, y }
  const fill = createPatternFill(selectedFillPattern.value, selectedFillColor.value)

  const commonProps = {
    fill: fill,
    stroke: selectedStrokeColor.value,
    strokeWidth: selectedStrokeWidth.value,
    opacity: selectedOpacity.value,
    selectable: false,
    evented: false,
    lockRotation: true,
    lockScalingX: true,
    lockScalingY: true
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
    drawingShape.value.isShape = true
    drawingShape.value.pageNumber = 1
    canvas.value.add(drawingShape.value)
    isDrawingShape.value = true
  }
}

const updateDrawingShape = (pointer) => {
  if (!drawingShape.value || !shapeStartPoint.value || !canvas.value.videoDisplayBounds) return

  const bounds = canvas.value.videoDisplayBounds
  const { x, y } = pointer
  const startX = shapeStartPoint.value.x
  const startY = shapeStartPoint.value.y

  const constrainedX = Math.max(bounds.left, Math.min(x, bounds.left + bounds.width))
  const constrainedY = Math.max(bounds.top, Math.min(y, bounds.top + bounds.height))

  const width = Math.abs(constrainedX - startX)
  const height = Math.abs(constrainedY - startY)
  const left = Math.min(startX, constrainedX)
  const top = Math.min(startY, constrainedY)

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
      const radius = Math.sqrt(Math.pow(constrainedX - startX, 2) + Math.pow(constrainedY - startY, 2)) / 2
      const cX = (startX + constrainedX) / 2
      const centerY = (startY + constrainedY) / 2
      drawingShape.value.set({ radius: radius, left: cX, top: centerY })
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
  if (!drawingShape.value || !canvas.value.videoDisplayBounds) {
    isDrawingShape.value = false
    shapeStartPoint.value = null
    return
  }

  const bounds = drawingShape.value.getBoundingRect()
  if (bounds.width < SHAPE_DEFAULTS.MIN_SIZE || bounds.height < SHAPE_DEFAULTS.MIN_SIZE) {
    canvas.value.remove(drawingShape.value)
    drawingShape.value = null
    isDrawingShape.value = false
    shapeStartPoint.value = null
    return
  }

  const coordinates = calculateShapeCoordinates(drawingShape.value)
  if (!coordinates) {
    canvas.value.remove(drawingShape.value)
    drawingShape.value = null
    isDrawingShape.value = false
    shapeStartPoint.value = null
    return
  }

  coordinates.timestamp = currentTime.value

  const videoBounds = canvas.value.videoDisplayBounds

  drawingShape.value.set({
    selectable: false,
    evented: false,
    hasControls: false,
    hasBorders: false,
    lockRotation: true,
    lockScalingX: true,
    lockScalingY: true
  })

  if (isTemporaryVideo.value) {
    const tempShapeId = `temp-shape-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`
    const tempShapeData = {
      recCode: tempShapeId,
      pageNumber: 1,
      pinType: selectedShapeAnnotationType.value,
      pinColor: selectedShapeAnnotationColor.value,
      pdfCoordinates: {
        normalizedX: coordinates.x,
        normalizedY: coordinates.y,
        percentageX: coordinates.x * 100,
        percentageY: coordinates.y * 100,
        page: 1,
        canvasX: bounds.left,
        canvasY: bounds.top,
        imageWidth: Math.round(videoBounds.width),
        imageHeight: Math.round(videoBounds.height),
        zoomLevel: 1.0,
        objectType: 'shape',
        shapeType: selectedShapeType.value,
        shapeCoordinates: coordinates,
        timestamp: currentTime.value,
        shapeStyle: {
          fill: selectedFillColor.value,
          fillPattern: selectedFillPattern.value,
          stroke: selectedStrokeColor.value,
          strokeWidth: selectedStrokeWidth.value,
          opacity: selectedOpacity.value
        }
      },
      isTemporary: true
    }

    tempShapesData.value.push(tempShapeData)

    drawingShape.value.isShape = true
    drawingShape.value.shapeId = tempShapeId
    drawingShape.value.shapeData = tempShapeData
    drawingShape.value.normalizedCoords = coordinates
    drawingShape.value.pageNumber = 1
    drawingShape.value.timestamp = currentTime.value
    drawingShape.value.shapeType = selectedShapeType.value
    drawingShape.value.shapeStyle = tempShapeData.pdfCoordinates.shapeStyle

    shapeObjects.value.set(tempShapeId, drawingShape.value)
    showSuccess('Shape added (will be saved with video)')

    drawingShape.value = null
    isDrawingShape.value = false
    shapeStartPoint.value = null
    return
  }

  const shapeData = {
    nodeGalleryId: props.galleryItem.recCode,
    pageNumber: 1,
    pinType: selectedShapeAnnotationType.value,
    pinColor: selectedShapeAnnotationColor.value,
    pdfCoordinates: {
      normalizedX: coordinates.x,
      normalizedY: coordinates.y,
      percentageX: coordinates.x * 100,
      percentageY: coordinates.y * 100,
      page: 1,
      canvasX: bounds.left,
      canvasY: bounds.top,
      imageWidth: Math.round(videoBounds.width),
      imageHeight: Math.round(videoBounds.height),
      zoomLevel: 1.0,
      objectType: 'shape',
      shapeType: selectedShapeType.value,
      shapeCoordinates: coordinates,
      timestamp: currentTime.value,
      shapeStyle: {
        fill: selectedFillColor.value,
        fillPattern: selectedFillPattern.value,
        stroke: selectedStrokeColor.value,
        strokeWidth: selectedStrokeWidth.value,
        opacity: selectedOpacity.value
      }
    }
  }

  try {
    const createdShape = await pdfPinStore.createPin(shapeData)
    if (createdShape) {
      drawingShape.value.isShape = true
      drawingShape.value.shapeId = createdShape.recCode
      drawingShape.value.shapeData = createdShape
      drawingShape.value.normalizedCoords = coordinates
      drawingShape.value.pageNumber = 1
      drawingShape.value.timestamp = currentTime.value
      drawingShape.value.shapeType = selectedShapeType.value
      drawingShape.value.shapeStyle = shapeData.pdfCoordinates.shapeStyle

      shapeObjects.value.set(createdShape.recCode, drawingShape.value)
      showSuccess('Shape created successfully')
    }
  } catch (error) {
    console.error('Error saving shape:', error)
    canvas.value.remove(drawingShape.value)
    showError('Failed to create shape')
  }

  drawingShape.value = null
  isDrawingShape.value = false
  shapeStartPoint.value = null
}

const calculateShapeCoordinates = (shape) => {
  if (!canvas.value.videoDisplayBounds) return null

  const bounds = canvas.value.videoDisplayBounds
  const normalize = (val, max) => Math.max(0, Math.min(1, val / max))
  const shapeBounds = shape.getBoundingRect()

  const coords = {
    x: normalize(shapeBounds.left - bounds.left, bounds.width),
    y: normalize(shapeBounds.top - bounds.top, bounds.height),
    width: normalize(shapeBounds.width, bounds.width),
    height: normalize(shapeBounds.height, bounds.height)
  }

  if (selectedShapeType.value === SHAPE_TYPES.CIRCLE.value) {
    coords.centerX = normalize(shape.left - bounds.left, bounds.width)
    coords.centerY = normalize(shape.top - bounds.top, bounds.height)
    coords.radius = normalize(shape.radius * (shape.scaleX || 1), bounds.width)
  }

  if (selectedShapeType.value === SHAPE_TYPES.TRIANGLE.value) {
    coords.points = shape.points.map(point => ({
      x: normalize((point.x * (shape.scaleX || 1)) + shapeBounds.left - bounds.left, bounds.width),
      y: normalize((point.y * (shape.scaleY || 1)) + shapeBounds.top - bounds.top, bounds.height)
    }))
  }

  return coords
}

const createShapeObject = (shapeData) => {
  if (!canvas.value || !canvas.value.videoDisplayBounds) return

  const bounds = canvas.value.videoDisplayBounds
  const denormalize = (val, max) => val * max

  const coords = shapeData.pdfCoordinates
  const shapeType = coords.shapeType
  const shapeCoords = coords.shapeCoordinates
  const shapeStyle = coords.shapeStyle

  if (!shapeType || !shapeCoords || !shapeStyle) {
    console.error('Invalid shape data, missing required fields')
    return
  }

  const fill = createPatternFill(shapeStyle.fillPattern, shapeStyle.fill)

  const commonProps = {
    fill: fill,
    stroke: shapeStyle.stroke,
    strokeWidth: shapeStyle.strokeWidth,
    opacity: shapeStyle.opacity,
    selectable: false,
    evented: false,
    hasControls: false,
    hasBorders: false,
    lockRotation: true,
    lockScalingX: true,
    lockScalingY: true
  }

  let fabricShape

  const useOriginal = shapeCoords.originalWidth !== undefined

  switch (shapeType) {
    case SHAPE_TYPES.RECTANGLE.value:
    case SHAPE_TYPES.SQUARE.value: {
      const width = useOriginal
        ? denormalize(shapeCoords.originalWidth, bounds.width)
        : denormalize(shapeCoords.width, bounds.width)
      const height = useOriginal
        ? denormalize(shapeCoords.originalHeight, bounds.height)
        : denormalize(shapeCoords.height, bounds.height)

      fabricShape = new Rect({
        left: bounds.left + denormalize(shapeCoords.x, bounds.width),
        top: bounds.top + denormalize(shapeCoords.y, bounds.height),
        width: width,
        height: height,
        ...commonProps
      })
      break
    }

    case SHAPE_TYPES.CIRCLE.value: {
      const radius = useOriginal
        ? denormalize(shapeCoords.originalRadius || shapeCoords.radius, bounds.width)
        : denormalize(shapeCoords.radius, bounds.width)

      fabricShape = new Circle({
        left: bounds.left + denormalize(shapeCoords.centerX, bounds.width),
        top: bounds.top + denormalize(shapeCoords.centerY, bounds.height),
        radius: radius,
        originX: 'center',
        originY: 'center',
        ...commonProps
      })
      break
    }

    case SHAPE_TYPES.TRIANGLE.value: {
      if (!shapeCoords.points || shapeCoords.points.length !== 3) {
        console.error('Invalid triangle points')
        return
      }

      const points = shapeCoords.points.map(pt => ({
        x: denormalize(pt.x, bounds.width),
        y: denormalize(pt.y, bounds.height)
      }))

      const minX = Math.min(...points.map(p => p.x))
      const minY = Math.min(...points.map(p => p.y))

      const adjustedPoints = points.map(pt => ({
        x: pt.x - minX,
        y: pt.y - minY
      }))

      fabricShape = new Polygon(adjustedPoints, {
        left: bounds.left + minX,
        top: bounds.top + minY,
        ...commonProps
      })
      break
    }

    default:
      console.error('Unknown shape type:', shapeType)
      return
  }

  if (fabricShape) {
    fabricShape.isShape = true
    fabricShape.shapeId = shapeData.recCode
    fabricShape.shapeData = shapeData
    fabricShape.pageNumber = 1
    fabricShape.timestamp = coords.timestamp
    fabricShape.normalizedCoords = shapeCoords
    fabricShape.shapeType = shapeType
    fabricShape.shapeStyle = shapeStyle

    if (coords.scaleX && coords.scaleX !== 1) {
      fabricShape.scaleX = coords.scaleX
    }
    if (coords.scaleY && coords.scaleY !== 1) {
      fabricShape.scaleY = coords.scaleY
    }

    if (coords.rotation) {
      fabricShape.rotate(coords.rotation)
    }

    fabricShape.setCoords()
    canvas.value.add(fabricShape)
    shapeObjects.value.set(shapeData.recCode, fabricShape)
  }
}

const repositionShapes = () => {
  if (!canvas.value.videoDisplayBounds) return

  const bounds = canvas.value.videoDisplayBounds
  const denormalize = (val, max) => val * max

  shapeObjects.value.forEach((shapeObj) => {
    if (!shapeObj.normalizedCoords) return

    const coords = shapeObj.normalizedCoords
    const shapeType = shapeObj.shapeType

    const currentScaleX = shapeObj.scaleX
    const currentScaleY = shapeObj.scaleY
    const currentAngle = shapeObj.angle

    switch (shapeType) {
      case SHAPE_TYPES.RECTANGLE.value:
      case SHAPE_TYPES.SQUARE.value: {
        const useOriginal = coords.originalWidth !== undefined
        const width = useOriginal
          ? denormalize(coords.originalWidth, bounds.width)
          : denormalize(coords.width, bounds.width)
        const height = useOriginal
          ? denormalize(coords.originalHeight, bounds.height)
          : denormalize(coords.height, bounds.height)

        shapeObj.set({
          left: bounds.left + denormalize(coords.x, bounds.width),
          top: bounds.top + denormalize(coords.y, bounds.height),
          width: width,
          height: height,
          scaleX: currentScaleX,
          scaleY: currentScaleY,
          angle: currentAngle
        })
        break
      }

      case SHAPE_TYPES.CIRCLE.value: {
        const useOriginal = coords.originalRadius !== undefined
        const radius = useOriginal
          ? denormalize(coords.originalRadius, bounds.width)
          : denormalize(coords.radius, bounds.width)

        shapeObj.set({
          left: bounds.left + denormalize(coords.centerX, bounds.width),
          top: bounds.top + denormalize(coords.centerY, bounds.height),
          radius: radius,
          scaleX: currentScaleX,
          scaleY: currentScaleY,
          angle: currentAngle
        })
        break
      }

      case SHAPE_TYPES.TRIANGLE.value: {
        if (!coords.points || coords.points.length !== 3) return

        const points = coords.points.map(pt => ({
          x: denormalize(pt.x, bounds.width),
          y: denormalize(pt.y, bounds.height)
        }))

        const minX = Math.min(...points.map(p => p.x))
        const minY = Math.min(...points.map(p => p.y))

        const adjustedPoints = points.map(pt => ({
          x: pt.x - minX,
          y: pt.y - minY
        }))

        shapeObj.set({
          points: adjustedPoints,
          left: bounds.left + minX,
          top: bounds.top + minY,
          scaleX: currentScaleX,
          scaleY: currentScaleY,
          angle: currentAngle
        })
        break
      }
    }

    shapeObj.setCoords()
  })

  canvas.value.requestRenderAll()
}

// Video control methods
const togglePlayPause = () => {
  if (!videoElement.value) return
  if (videoElement.value.paused) {
    videoElement.value.play()
  } else {
    videoElement.value.pause()
  }
}

const toggleMute = () => {
  if (!videoElement.value) return
  videoElement.value.muted = !videoElement.value.muted
  isMuted.value = videoElement.value.muted
}

const updateVolume = (val) => {
  if (!videoElement.value) return
  videoElement.value.volume = val / 100
}

const toggleFullscreen = () => {
  if (!videoCanvasContainer.value) return
  if (!document.fullscreenElement) {
    videoCanvasContainer.value.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}

const handleVideoLoaded = () => {
  if (!videoElement.value) return

  videoDuration.value = videoElement.value.duration
  videoWidth.value = videoElement.value.videoWidth
  videoHeight.value = videoElement.value.videoHeight

  console.log('Video loaded:', {
    duration: videoDuration.value,
    width: videoWidth.value,
    height: videoHeight.value
  })

  nextTick(() => {
    resizeCanvas()
  })
}

const handleTimeUpdate = () => {
  if (!videoElement.value) return

  currentTime.value = videoElement.value.currentTime
  playbackProgress.value = (currentTime.value / videoDuration.value) * 100

  updatePinShapeVisibility()
}

const updatePinShapeVisibility = () => {
  const tolerance = 0.5

  pinObjects.value.forEach((pinObj) => {
    const pinTimestamp = pinObj.timestamp || 0
    const isVisible = Math.abs(currentTime.value - pinTimestamp) <= tolerance
    pinObj.set({ opacity: isVisible ? 1 : 0 })
  })

  shapeObjects.value.forEach((shapeObj) => {
    const shapeTimestamp = shapeObj.timestamp || 0
    const isVisible = Math.abs(currentTime.value - shapeTimestamp) <= tolerance
    shapeObj.set({ opacity: isVisible ? shapeObj.shapeStyle?.opacity || 1 : 0 })
  })

  canvas.value.requestRenderAll()
}

const handleVideoPlay = () => {
  isPlaying.value = true
}

const handleVideoPause = () => {
  isPlaying.value = false
}

// Timeline methods
const seekToTime = (event) => {
  if (!timelineContainer.value || !videoElement.value) return

  const rect = timelineContainer.value.querySelector('.timeline-wrapper').getBoundingClientRect()
  const clickX = event.clientX - rect.left
  const percentage = clickX / rect.width
  const seekTime = percentage * videoDuration.value

  videoElement.value.currentTime = seekTime
}

const seekToTimestamp = (timestamp) => {
  if (!videoElement.value) return
  videoElement.value.currentTime = timestamp
}

const getTimelineMarkerStyle = (item) => {
  if (videoDuration.value === 0) return { display: 'none' }

  const percentage = (item.timestamp / videoDuration.value) * 100

  return {
    position: 'absolute',
    left: `${percentage}%`,
    top: '50%',
    transform: 'translate(-50%, -50%)',
    zIndex: 1000
  }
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

// Load video and pins
const loadVideo = async () => {
  if (!videoElement.value) return

  loading.value = true
  errorMessage.value = ''

  try {
    console.log('Loading video from URL:', videoUrl.value)

    videoElement.value.src = videoUrl.value

    // await new Promise((resolve, reject) => {
    //  videoElement.value.onloadedmetadata = resolve
    //  videoElement.value.onerror = reject
    // })

    await new Promise((resolve, reject) => {
      videoElement.value.onloadedmetadata = () => {
        videoWidth.value = videoElement.value.videoWidth
        videoHeight.value = videoElement.value.videoHeight
        resolve()
      }
      videoElement.value.onerror = reject
    })

    await nextTick()
    resizeCanvas()

    if (isTemporaryVideo.value) {
      tempPinsData.value = props.tempPins || []
      tempShapesData.value = props.tempShapes || []

      tempPinsData.value.forEach(pin => createPinObject(pin))
      tempShapesData.value.forEach(shape => createShapeObject(shape))
    } else {
      await loadVideoPins()
    }

  } catch (error) {
    console.error('Error loading video:', error)
    errorMessage.value = 'Failed to load video: ' + error.message
  } finally {
    loading.value = false
  }
}

const loadVideoPins = async () => {
  try {
    if (props.galleryItem.recCode?.startsWith('temp-')) {
      console.log('Skipping pin load for temporary video')
      return
    }

    pdfPinStore.setCurrentGallery(props.galleryItem.recCode)
    await pdfPinStore.loadPinsByPage(props.galleryItem.recCode, 1)

    const items = pdfPinStore.currentPagePins
    console.log(`Loading ${items.length} items for video`)

    items.forEach(item => {
      const objectType = item.pdfCoordinates?.objectType
      if (objectType === 'shape') {
        createShapeObject(item)
      } else {
        createPinObject(item)
      }
    })

    await nextTick()
    updateAllPinCoords()
    updateAllShapeCoords()

  } catch (error) {
    console.error('Error loading pins and shapes:', error)
  }
}

// Save temporary video with pins/shapes
const saveVideoWithPinsAndShapes = async () => {
  if (!isTemporaryVideo.value) {
    showError('This video is already saved')
    return
  }

  isSavingVideo.value = true

  try {
    const response = await fetch(props.galleryItem.fileUrl)
    const blob = await response.blob()
    const file = new File(
      [blob],
      props.galleryItem.originalFileName || 'video.webm',
      { type: props.galleryItem.mimeType || 'video/webm' }
    )

    // Set the current node id
    if (props.galleryItem.nodeId) {
      galleryStore.setCurrentNode(props.galleryItem.nodeId)
    }

    // Step 1: Upload video
    const uploadData = {
      nodeId: props.galleryItem.nodeId,
      mediaCategory: props.galleryItem.mediaCategory || 'Progress',
      isPublic: props.galleryItem.isPublic !== undefined ? props.galleryItem.isPublic : true,
      sortOrder: 0,
      caption: props.galleryItem.caption || 'Video recording with annotations',
      metadata: {
        captureSource: props.galleryItem.captureSource,
        recordingDuration: props.galleryItem.recordingDuration,
        pinCount: tempPinsData.value.length,
        shapeCount: tempShapesData.value.length,
        noteCount: tempNotesData.value.length,
        videoDuration: videoDuration.value,
        videoWidth: videoWidth.value,
        videoHeight: videoHeight.value
      }
    }

    const uploadResult = await galleryStore.uploadSingleFile(file, uploadData)
    const savedVideo = uploadResult.results[0]

    console.log('Video uploaded:', savedVideo.recCode)

    if (savedVideo.recCode) {
      pdfPinStore.setCurrentGallery(savedVideo.recCode)
    } else {
      throw new Error('Uploaded video missing recCode')
    }

    // Step 2: Create all pins and track ID mapping
    const pinIdMapping = {}
    let successfulPins = 0

    for (const tempPin of tempPinsData.value) {
      try {
        const pinData = {
          nodeGalleryId: savedVideo.recCode,
          pdfCoordinates: tempPin.pdfCoordinates,
          pinColor: tempPin.pinColor,
          pinType: tempPin.pinType,
          noteText: '-'
        }

        const createdPin = await pdfPinStore.createPin(pinData)

        if (createdPin && createdPin.recCode) {
          pinIdMapping[tempPin.recCode] = createdPin.recCode
          successfulPins++
        }
      } catch (error) {
        console.error('Failed to create pin:', error)
      }
    }

    // Step 3: Create all shapes and track ID mapping
    const shapeIdMapping = {}
    let successfulShapes = 0

    for (const tempShape of tempShapesData.value) {
      try {
        const shapeData = {
          nodeGalleryId: savedVideo.recCode,
          pageNumber: 1,
          pinType: tempShape.pinType,
          pinColor: tempShape.pinColor,
          pdfCoordinates: tempShape.pdfCoordinates
        }

        const createdShape = await pdfPinStore.createPin(shapeData)

        if (createdShape && createdShape.recCode) {
          shapeIdMapping[tempShape.recCode] = createdShape.recCode
          successfulShapes++
        }
      } catch (error) {
        console.error('Failed to create shape:', error)
      }
    }

    // Step 4: Create all notes with real pin/shape IDs
    let successfulNotes = 0
    const allIdMapping = { ...pinIdMapping, ...shapeIdMapping }

    for (const tempNote of tempNotesData.value) {
      try {
        const realFlagId = allIdMapping[tempNote.flagId]

        if (!realFlagId) {
          console.warn('No real ID found for temp ID:', tempNote.flagId)
          continue
        }

        const apiNoteData = noteService.processNoteForBackend({
          subject: tempNote.subject,
          noteContent: tempNote.noteContent,
          noteType: tempNote.noteType,
          isImportant: tempNote.isImportant,
          isPrivate: tempNote.isPrivate,
          mentions: tempNote.mentions,
          nodeId: props.galleryItem.nodeId,
          nodeGalleryId: savedVideo.recCode,
          flagId: realFlagId,
          userId: tempNote.userId
        })

        await noteService.createNote(apiNoteData)
        successfulNotes++
      } catch (error) {
        console.error('Failed to create note:', error)
      }
    }

    showSuccess(`Video saved with ${successfulPins} pins, ${successfulShapes} shapes, and ${successfulNotes} notes`)

    await galleryStore.refreshGallery()

    handleClose()

  } catch (error) {
    console.error('Error saving video:', error)
    showError('Failed to save video: ' + (error.message || 'Unknown error'))
  } finally {
    isSavingVideo.value = false
  }
}

// Pin/Shape management
const updatePinPosition = async (pinObject) => {
  try {
    const coordinates = calculateCoordinateSystems(pinObject.left, pinObject.top)
    if (!coordinates) return

    coordinates.timestamp = pinObject.timestamp

    if (pinObject.pinId.startsWith('temp-pin-')) {
      pinObject.pinData.pdfCoordinates = coordinates

      const tempIndex = tempPinsData.value.findIndex(p => p.recCode === pinObject.pinId)
      if (tempIndex >= 0) {
        tempPinsData.value[tempIndex].pdfCoordinates = coordinates
      }
      return
    }

    await pdfPinStore.updatePinPosition(pinObject.pinId, {
      pdfCoordinates: coordinates
    })

    pinObject.pinData.pdfCoordinates = coordinates
  } catch (error) {
    console.error('Error updating pin position:', error)
  }
}

const updateShapePosition = async (shapeObject) => {
  try {
    if (!canvas.value.videoDisplayBounds) return

    const bounds = canvas.value.videoDisplayBounds
    const normalize = (val, max) => Math.max(0, Math.min(1, val / max))
    const shapeBounds = shapeObject.getBoundingRect()

    let originalWidth, originalHeight, actualWidth, actualHeight, centerX, centerY

    if (shapeObject.shapeType === SHAPE_TYPES.CIRCLE.value) {
      originalWidth = shapeObject.radius * 2
      originalHeight = shapeObject.radius * 2
      actualWidth = originalWidth * (shapeObject.scaleX || 1)
      actualHeight = originalHeight * (shapeObject.scaleY || 1)
      centerX = shapeObject.left
      centerY = shapeObject.top
    } else {
      originalWidth = shapeObject.width
      originalHeight = shapeObject.height
      actualWidth = originalWidth * (shapeObject.scaleX || 1)
      actualHeight = originalHeight * (shapeObject.scaleY || 1)

      centerX = shapeObject.left + actualWidth / 2
      centerY = shapeObject.top + actualHeight / 2
    }

    const newCoords = {
      x: normalize(shapeBounds.left - bounds.left, bounds.width),
      y: normalize(shapeBounds.top - bounds.top, bounds.height),
      width: normalize(actualWidth, bounds.width),
      height: normalize(actualHeight, bounds.height),
      centerX: normalize(centerX - bounds.left, bounds.width),
      centerY: normalize(centerY - bounds.top, bounds.height),
      originalWidth: normalize(originalWidth, bounds.width),
      originalHeight: normalize(originalHeight, bounds.height)
    }

    if (shapeObject.shapeType === SHAPE_TYPES.CIRCLE.value) {
      newCoords.radius = normalize(shapeObject.radius, bounds.width)
      newCoords.originalRadius = normalize(shapeObject.radius, bounds.width)
    }

    if (shapeObject.shapeType === SHAPE_TYPES.TRIANGLE.value && shapeObject.points) {
      const objLeft = shapeObject.left
      const objTop = shapeObject.top

      newCoords.points = shapeObject.points.map(point => ({
        x: normalize((point.x * (shapeObject.scaleX || 1)) + objLeft - bounds.left, bounds.width),
        y: normalize((point.y * (shapeObject.scaleY || 1)) + objTop - bounds.top, bounds.height)
      }))
    }

    const updatedPdfCoordinates = {
      ...shapeObject.shapeData.pdfCoordinates,
      normalizedX: newCoords.x,
      normalizedY: newCoords.y,
      percentageX: newCoords.x * 100,
      percentageY: newCoords.y * 100,
      canvasX: shapeBounds.left,
      canvasY: shapeBounds.top,
      shapeCoordinates: newCoords,
      rotation: shapeObject.angle || 0,
      scaleX: shapeObject.scaleX || 1,
      scaleY: shapeObject.scaleY || 1,
      timestamp: shapeObject.timestamp
    }

    if (shapeObject.shapeId.startsWith('temp-shape-')) {
      shapeObject.shapeData.pdfCoordinates = updatedPdfCoordinates
      shapeObject.normalizedCoords = newCoords

      const tempIndex = tempShapesData.value.findIndex(s => s.recCode === shapeObject.shapeId)
      if (tempIndex >= 0) {
        tempShapesData.value[tempIndex].pdfCoordinates = updatedPdfCoordinates
      }

      console.log('Temporary shape position/rotation updated locally:', shapeObject.shapeId)
      return
    }

    await pdfPinStore.updatePin(shapeObject.shapeId, {
      pdfCoordinates: updatedPdfCoordinates
    })

    shapeObject.shapeData.pdfCoordinates = updatedPdfCoordinates
    shapeObject.normalizedCoords = newCoords

    console.log('Shape position/rotation updated:', shapeObject.shapeId)
  } catch (error) {
    console.error('Error updating shape position:', error)
    showError('Failed to update shape position')
  }
}

const deleteSelectedPins = async () => {
  const selected = canvas.value.getActiveObjects()
  if (selected.length === 0) return

  try {
    for (const obj of selected) {
      if (obj.isPin) {
        if (isTemporaryVideo.value) {
          tempPinsData.value = tempPinsData.value.filter(p => p.recCode !== obj.pinId)
          canvas.value.remove(obj)
          pinObjects.value.delete(obj.pinId)
        } else {
          await pdfPinStore.deletePin(obj.pinId)
          canvas.value.remove(obj)
          pinObjects.value.delete(obj.pinId)
        }
      } else if (obj.isShape) {
        if (isTemporaryVideo.value) {
          tempShapesData.value = tempShapesData.value.filter(s => s.recCode !== obj.shapeId)
          canvas.value.remove(obj)
          shapeObjects.value.delete(obj.shapeId)
        } else {
          await pdfPinStore.deletePin(obj.shapeId)
          canvas.value.remove(obj)
          shapeObjects.value.delete(obj.shapeId)
        }
      }
    }
    canvas.value.discardActiveObject()
    showSuccess('Selected items deleted')
  } catch (error) {
    console.error('Error deleting items:', error)
    errorMessage.value = 'Failed to delete items'
  }
}

// Note management
const viewSelectedPinNotes = () => {
  if (!canvas.value) return

  const activeObjects = canvas.value.getActiveObjects()
  console.log('Active objects:', activeObjects)

  if (activeObjects.length === 1) {
    const obj = activeObjects[0]
    if (obj.isPin) {
      console.log('Opening notes for pin:', obj.pinId)
      editPinOrShape(obj)
    } else if (obj.isShape) {
      console.log('Opening notes for shape:', obj.shapeId)
      editPinOrShape(obj)
    } else {
      console.error('Selected object is neither pin nor shape')
    }
  } else {
    console.error('No single object selected')
  }
}

const editPinOrShape = async (object) => {
  const isPin = object.isPin
  const isShape = object.isShape

  if (!isPin && !isShape) {
    console.error('Object is neither pin nor shape')
    return
  }

  editingPin.value = object

  pinNoteData.value = {
    subject: isPin ? 'Pin Note' : 'Shape Note',
    noteContent: '',
    mentions: [],
    noteType: 'General',
    isImportant: false,
    isPrivate: false
  }

  showPinDialog.value = true

  const objectId = isPin ? object.pinId : object.shapeId
  await loadPinNotes(objectId)
}

const loadPinNotes = async (pinId) => {
  if (!pinId || !props.galleryItem?.nodeId) return

  loadingPinNotes.value = true
  try {
    // For temporary pins/shapes, load from tempNotesData
    if (pinId.startsWith('temp-')) {
      pinNotes.value = tempNotesData.value.filter(note => note.flagId === pinId)
      return
    }

    // For saved pins/shapes, load from API
    const response = await noteService.getNodeNotes(props.galleryItem.nodeId)

    if (response.success && response.data) {
      const allNotes = response.data.content || response.data
      pinNotes.value = Array.isArray(allNotes)
        ? allNotes.filter(note => note.flagId === pinId)
        : []
    } else {
      pinNotes.value = []
    }
  } catch (error) {
    console.error('Failed to load pin notes:', error)
    pinNotes.value = []
  } finally {
    loadingPinNotes.value = false
  }
}

const savePinNote = async (noteData) => {
  if (!noteData.noteContent?.trim()) {
    console.error('Note content is required')
    return
  }

  loadingAction.value = true
  try {
    const currentUserId = getCurrentUserId()
    if (!currentUserId) {
      errorMessage.value = 'User not authenticated'
      return
    }

    // CASE 1: Editing an existing note
    if (editingNoteId.value) {
      // Check if it's a temporary note
      if (editingNoteId.value.startsWith('temp-note-')) {
        const tempNoteIndex = tempNotesData.value.findIndex(n => n.tempRecCode === editingNoteId.value)
        if (tempNoteIndex >= 0) {
          // Update temporary note
          tempNotesData.value[tempNoteIndex] = {
            ...tempNotesData.value[tempNoteIndex],
            subject: noteData.subject?.trim() || '',
            noteContent: noteData.noteContent,
            noteType: noteData.noteType || 'General',
            isImportant: noteData.isImportant || false,
            isPrivate: noteData.isPrivate || false,
            mentions: noteData.mentions || []
          }

          // Update in display list
          const displayNoteIndex = pinNotes.value.findIndex(n => n.tempRecCode === editingNoteId.value)
          if (displayNoteIndex >= 0) {
            pinNotes.value[displayNoteIndex] = tempNotesData.value[tempNoteIndex]
          }

          showSuccess('Note updated (will be saved with media)')
        }
      } else {
        // Update saved note via API
        const updateData = {
          subject: noteData.subject?.trim() || '',
          noteContent: noteData.noteContent,
          noteType: noteData.noteType || 'General',
          isImportant: noteData.isImportant || false,
          isPrivate: noteData.isPrivate || false,
          mentions: noteData.mentions || []
        }

        const response = await noteService.updateNote(editingNoteId.value, updateData)

        if (response.success) {
          const noteIndex = pinNotes.value.findIndex(n => n.recCode === editingNoteId.value)
          if (noteIndex >= 0) {
            pinNotes.value[noteIndex] = response.data
          }
          showSuccess('Note updated successfully')
        }
      }

      editingNoteId.value = null
      editingNoteData.value = null

      pinNoteData.value = {
        subject: editingPin.value?.isPin ? 'Pin Note' : 'Shape Note',
        noteContent: '',
        mentions: [],
        noteType: 'General',
        isImportant: false,
        isPrivate: false
      }
    }
    // CASE 2: Adding note to TEMPORARY pin/shape
    else if (editingPin.value && (editingPin.value.pinId?.startsWith('temp-') || editingPin.value.shapeId?.startsWith('temp-'))) {
      const tempObjectId = editingPin.value.isPin
        ? editingPin.value.pinId
        : editingPin.value.shapeId

      // Store note temporarily
      const tempNote = {
        tempRecCode: `temp-note-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`,
        flagId: tempObjectId,
        subject: noteData.subject?.trim() || (editingPin.value.isPin ? 'Pin Note' : 'Shape Note'),
        noteContent: noteData.noteContent,
        noteType: noteData.noteType || 'General',
        isImportant: noteData.isImportant || false,
        isPrivate: noteData.isPrivate || false,
        mentions: noteData.mentions || [],
        userId: currentUserId,
        insertDate: new Date().toISOString(),
        insertUser: currentUserId
      }

      tempNotesData.value.push(tempNote)
      pinNotes.value.push(tempNote)
      showSuccess('Note will be saved with media')

      pinNoteData.value = {
        subject: editingPin.value.isPin ? 'Pin Note' : 'Shape Note',
        noteContent: '',
        mentions: [],
        noteType: 'General',
        isImportant: false,
        isPrivate: false
      }
    }
    // CASE 3: Adding note to SAVED pin/shape
    else if (editingPin.value) {
      const objectId = editingPin.value.isPin
        ? editingPin.value.pinId
        : editingPin.value.shapeId

      const apiNoteData = noteService.processNoteForBackend({
        ...noteData,
        nodeId: props.galleryItem.nodeId,
        nodeGalleryId: props.galleryItem.recCode,
        flagId: objectId,
        userId: currentUserId
      })

      const response = await noteService.createNote(apiNoteData)

      if (response.success) {
        pinNotes.value.push(response.data)
        showSuccess('Note added successfully')

        pinNoteData.value = {
          subject: editingPin.value.isPin ? 'Pin Note' : 'Shape Note',
          noteContent: '',
          mentions: [],
          noteType: 'General',
          isImportant: false,
          isPrivate: false
        }

        await loadPinNotes(objectId)
      }
    }

  } catch (error) {
    console.error('Error saving pin/note:', error)
    errorMessage.value = 'Failed to save pin/note: ' + (error.response?.data?.message || error.message)
  } finally {
    loadingAction.value = false
  }
}

const editExistingNote = (note) => {
  editingNoteId.value = note.tempRecCode || note.recCode
  editingNoteData.value = note
  pinNoteData.value = {
    subject: note.subject || '',
    noteContent: note.noteContent || '',
    mentions: note.mentions || [],
    noteType: note.noteType || 'General',
    isImportant: note.isImportant || false,
    isPrivate: note.isPrivate || false
  }
}

const deleteNoteConfirm = async (note) => {
  const confirmed = confirm('Are you sure you want to delete this note?')
  if (confirmed) {
    try {
      // Check if it's a temporary note
      if (note.tempRecCode) {
        tempNotesData.value = tempNotesData.value.filter(n => n.tempRecCode !== note.tempRecCode)
        pinNotes.value = pinNotes.value.filter(n => n.tempRecCode !== note.tempRecCode)
        showSuccess('Note removed')
      } else {
        await noteService.deleteNote(note.recCode)
        pinNotes.value = pinNotes.value.filter(n => n.recCode !== note.recCode)
        showSuccess('Note deleted successfully')
      }
    } catch (error) {
      console.error('Failed to delete note:', error)
      errorMessage.value = 'Failed to delete note'
    }
  }
}

// Selection management
const onSelectionChange = async () => {
  if (!canvas.value) return

  const activeObjects = canvas.value.getActiveObjects()

  const pinCount = activeObjects.filter(obj => obj && obj.isPin).length
  const shapeCount = activeObjects.filter(obj => obj && obj.isShape).length

  console.log('Selection changed, active objects:', activeObjects.length, 'pins:', pinCount, 'shapes:', shapeCount)

  selectedPinsCount.value = pinCount + shapeCount

  if (pinCount === 1 && shapeCount === 0 && activeObjects[0].isPin) {
    selectedPinForNotes.value = activeObjects[0]
    console.log('Selected pin for notes:', selectedPinForNotes.value.pinId)
    await loadNoteCount(selectedPinForNotes.value.pinId)
  } else if (shapeCount === 1 && pinCount === 0 && activeObjects[0].isShape) {
    selectedPinForNotes.value = activeObjects[0]
    console.log('Selected shape for notes:', selectedPinForNotes.value.shapeId)
    await loadNoteCount(selectedPinForNotes.value.shapeId)
  } else {
    selectedPinForNotes.value = null
    selectedObjectNoteCount.value = 0
  }

  canvas.value.requestRenderAll()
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

// Mode change handler
const onModeChange = (mode) => {
  if (!canvas.value) return

  console.log('Mode changed to:', mode)

  canvas.value.discardActiveObject()

  switch (mode) {
    case 'pan':
      canvas.value.selection = false
      canvas.value.defaultCursor = 'grab'
      canvas.value.moveCursor = 'grabbing'
      canvas.value.allowTouchScrolling = true

      canvas.value.forEachObject(obj => {
        obj.selectable = false
        obj.evented = false
      })
      break

    case 'select':
      canvas.value.selection = true
      canvas.value.defaultCursor = 'default'
      canvas.value.moveCursor = 'move'
      canvas.value.allowTouchScrolling = false

      canvas.value.forEachObject(obj => {
        if (obj.isPin) {
          obj.selectable = true
          obj.evented = true
          obj.hasControls = false
          obj.hasBorders = true
          obj.lockScalingX = false
          obj.lockScalingY = false
          obj.lockRotation = false
          obj.setCoords()
        } else if (obj.isShape) {
          obj.selectable = true
          obj.evented = true
          obj.hasControls = true
          obj.hasBorders = true
          obj.lockScalingX = false
          obj.lockScalingY = false
          obj.lockRotation = false
          obj.setCoords()
        } else {
          obj.selectable = false
          obj.evented = false
        }
      })
      break

    case 'pin':
      canvas.value.selection = false
      canvas.value.defaultCursor = 'crosshair'
      canvas.value.allowTouchScrolling = false

      canvas.value.forEachObject(obj => {
        obj.selectable = false
        obj.evented = false
      })
      break

    case 'shape':
      canvas.value.selection = false
      canvas.value.defaultCursor = 'crosshair'
      canvas.value.allowTouchScrolling = false

      canvas.value.forEachObject(obj => {
        obj.selectable = false
        obj.evented = false
      })
      break
  }

  canvas.value.requestRenderAll()
}

const updateAllPinCoords = () => {
  if (!canvas.value) return
  canvas.value.forEachObject(obj => {
    if (obj.isPin) obj.setCoords()
  })
}

const updateAllShapeCoords = () => {
  if (!canvas.value) return
  canvas.value.forEachObject(obj => {
    if (obj.isShape) obj.setCoords()
  })
}

// Utility methods
const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const showSuccess = (message) => {
  console.log('SUCCESS:', message)
}

const showError = (message) => {
  console.error('ERROR:', message)
  errorMessage.value = message
}

const retryLoad = () => {
  errorMessage.value = ''
  loadVideo()
}

const loadSelectableNodes = async () => {
  try {
    if (props.galleryItem.recCode?.startsWith('temp-')) {
      console.log('Skipping selectable nodes for temporary video')
      selectableNodes.value = []
      return
    }

    pdfPinStore.setCurrentGallery(props.galleryItem.recCode)
    await pdfPinStore.loadSelectableNodes()
    selectableNodes.value = pdfPinStore.selectableNodes
  } catch (error) {
    console.error('Error loading selectable nodes:', error)
    selectableNodes.value = []
  }
}

// Lifecycle
onMounted(async () => {
  await nextTick()
  initializeCanvas()

  if (props.galleryItem) {
    await loadSelectableNodes()
    await loadVideo()
  }

  window.addEventListener('resize', resizeCanvas)
})

onUnmounted(() => {
  if (canvas.value) {
    canvas.value.dispose()
  }
  if (videoElement.value) {
    videoElement.value.pause()
    videoElement.value.src = ''
  }
  window.removeEventListener('resize', resizeCanvas)
})

// Watchers
watch(() => props.galleryItem, async (newItem) => {
  if (newItem) {
    await loadSelectableNodes()
    await loadVideo()
  }
})

watch(selectedPinType, (newType) => {
  if (newType.updatesNodeStatus) {
    targetNodeStatus.value = newType.defaultNodeStatus || ''
  } else {
    updateNodeStatus.value = false
    selectedNodeId.value = null
    targetNodeStatus.value = ''
  }
})
</script>

<style lang="scss" scoped>
.fabric-video-viewer {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #000;
  overflow: hidden;
}

.top-bar {
  flex-shrink: 0;
  z-index: 100;
}

.video-controls-bar {
  border-top: 1px solid rgba(255, 255, 255, 0.1);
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

.video-canvas {
  display: block;
  width: 100%;
  height: 100%;
  position: absolute;
  top: 0;
  left: 0;
  z-index: 2;
}

.video-canvas.canvas-interactive {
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

/* Overlay Controls - REMOVED, now in top bar */

.action-buttons-overlay {
  position: absolute;
  top: 16px;
  right: 16px;
  z-index: 500;
  display: flex;
  gap: 8px;
  pointer-events: auto;
}

.save-button-overlay {
  position: absolute;
  top: 16px;
  right: 16px;
  z-index: 500;
  pointer-events: auto;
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

/* Existing Styles - KEEP AS-IS */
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

  .q-card {
    background: white;
  }
}

/* Mobile Responsive */
@media (max-width: $breakpoint-sm-max) {
  .video-controls-bar {
    .row {
      gap: 4px;
    }

    .q-slider {
      width: 60px !important;
    }
  }

  .action-buttons-overlay,
  .save-button-overlay {
    top: 8px;
    right: 8px;
  }
}
</style>
