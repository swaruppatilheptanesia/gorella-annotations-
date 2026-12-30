<template>
  <div class="fabric-image-viewer">
    <!-- Minimal Top Bar - Only Essential Info -->
    <div class="top-bar q-pa-sm bg-grey-9 text-white">
      <div class="row items-center justify-between">
        <div class="text-caption">
          {{ currentImagePinCount }} pins | {{ currentImageShapeCount }} shapes | {{ selectedPinsCount }} selected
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

    <div class="content-with-drawer">
    <!-- Canvas Container -->
      <div class="canvas-container" ref="canvasContainer">
        <canvas ref="fabricCanvas" class="image-canvas" @contextmenu.prevent></canvas>

        <!-- Zoom Controls Overlay - Top Left -->
        <div class="zoom-overlay">
          <q-btn-group vertical>
            <q-btn icon="zoom_in" @click="zoomIn" color="grey-8" size="md">
              <q-tooltip anchor="center right" self="center left">Zoom In</q-tooltip>
            </q-btn>
            <q-btn flat :label="Math.round(currentZoom * 100) + '%'" color="grey-8" size="md" disable />
            <q-btn icon="zoom_out" @click="zoomOut" color="grey-8" size="sm">
              <q-tooltip anchor="center right" self="center left">Zoom Out</q-tooltip>
            </q-btn>
            <q-btn icon="fit_screen" @click="fitToViewportWithDebug" color="grey-8" size="md">
              <q-tooltip anchor="center right" self="center left">Fit</q-tooltip>
            </q-btn>
            <q-btn label="100%" @click="resetZoom" color="grey-8" size="md">
              <q-tooltip anchor="center right" self="center left">Reset</q-tooltip>
            </q-btn>
          </q-btn-group>
        </div>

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

        <!-- Save Button Overlay - Top Right (for temporary images) -->
        <div v-if="isTemporaryImage && canSaveImage" class="save-button-overlay">
          <q-btn
            color="positive"
            icon="save"
            :label="`Save (${tempPinsData.length}p, ${tempShapesData.length}s)`"
            @click="saveImageWithPinsAndShapes"
            :loading="isSavingImage"
            rounded
          >
            <q-tooltip v-if="!canSaveImage">Add at least one pin or shape</q-tooltip>
          </q-btn>
        </div>
      </div>
      <!-- ADD: Annotations Drawer -->
      <AnnotationsDrawer
        :annotations-list="annotationsList"
        :selected-annotation="selectedAnnotation"
        :annotation-notes="annotationNotes"
        :loading-notes="loadingAnnotationNotes"
        :drawer-open="drawerOpen"
        :current-page="null"
        @select-annotation="selectAnnotationFromList"
        @toggle-drawer="toggleDrawer"
        v-if="props.showAnnotations"
      />
    </div>

    <!-- Main FAB - Bottom Right -->
    <q-page-sticky position="bottom-right" :offset="[18, 18]" v-if="props.showFab">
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
    <q-page-sticky v-if="interactionMode !== 'pan' && props.showFab" position="bottom-right" :offset="[94, 18]">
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
            :color="PIN_COLORS[selectedPinColor].color"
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
                  <q-item-label caption class="q-mt-sm"><div v-html="note.noteContent"></div></q-item-label>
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
console.log('🟢 FABRICIMAGEVIEWER: Component loaded')
/* console.log('Props received:', {
  galleryItem: props.galleryItem,
  isTemporary: props.galleryItem?.isTemporary,
  fileUrl: props.galleryItem?.fileUrl?.substring(0, 100),
  fileUrlLength: props.galleryItem?.fileUrl?.length
}) */

import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { Rect, Canvas, Circle, Group, FabricImage, Text, Polygon, Pattern } from 'fabric'
import { usePdfPinStore } from 'src/stores/pdf-pin'
import NoteEditor from 'src/components/NoteEditorOld.vue'
import noteService from 'src/services/api/note.service'
import { getCurrentUserId } from 'src/utils/auth'
import { useGalleryStore } from 'stores/gallery'
import AnnotationsDrawer from 'src/components/AnnotationsDrawer.vue'
import { useAnnotationsList } from 'src/composables/useAnnotationsList'

import {
  SHAPE_TYPES,
  FILL_PATTERNS,
  SHAPE_COLORS,
  SHAPE_DEFAULTS
} from 'src/constants/pdf-pin.constants'

// Pin enums
const PIN_TYPES = {
  NOTE: { value: 'NOTE', label: 'Note', updatesNodeStatus: false, defaultNodeStatus: null },
  ISSUE: { value: 'ISSUE', label: 'Issue', updatesNodeStatus: true, defaultNodeStatus: 'Blocked' },
  IN_PROGRESS: { value: 'IN_PROGRESS', label: 'In Progress', updatesNodeStatus: true, defaultNodeStatus: 'In Progress' },
  COMPLETE: { value: 'COMPLETE', label: 'Complete', updatesNodeStatus: true, defaultNodeStatus: 'Completed' }
}

const PIN_COLORS = {
  RED: { value: 'RED', label: 'Red', color: '#FF0000' },
  BLUE: { value: 'BLUE', label: 'Blue', color: '#0000FF' },
  GREEN: { value: 'GREEN', label: 'Green', color: '#008000' },
  YELLOW: { value: 'YELLOW', label: 'Yellow', color: '#FFFF00' },
  ORANGE: { value: 'ORANGE', label: 'Orange', color: '#FFA500' }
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
  },
  showAnnotations: {
    type: Boolean,
    default: true
  },
  drawerOpen: {
    type: Boolean,
    default: true
  }
})

// Store
const pdfPinStore = usePdfPinStore()
const galleryStore = useGalleryStore()

// Refs
const canvasContainer = ref(null)
const fabricCanvas = ref(null)
const canvas = ref(null)
const loading = ref(false)
const loadingAction = ref(false)
const errorMessage = ref('')
const interactionMode = ref('pan')
const currentZoom = ref(1)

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
const pendingPinCoords = ref(null)
const selectedPinType = ref(PIN_TYPES.NOTE.value)
const selectedPinColor = ref(PIN_COLORS.RED.value)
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

// Canvas state
const imageObject = ref(null)
const pinObjects = ref(new Map())
const selectableNodes = ref([])

// Shape state
const selectedShapeType = ref(SHAPE_TYPES.RECTANGLE.value)
const selectedFillColor = ref(SHAPE_DEFAULTS.FILL_COLOR)
const selectedFillPattern = ref(SHAPE_DEFAULTS.FILL_PATTERN)
const selectedStrokeColor = ref(SHAPE_DEFAULTS.STROKE_COLOR)
const selectedStrokeWidth = ref(SHAPE_DEFAULTS.STROKE_WIDTH)
const selectedOpacity = ref(SHAPE_DEFAULTS.OPACITY)

const shapeObjects = ref(new Map())
const isDrawingShape = ref(false)
const drawingShape = ref(null)
const shapeStartPoint = ref(null)

const selectedShapeAnnotationType = ref(PIN_TYPES.NOTE.value)
const selectedShapeAnnotationColor = ref(PIN_COLORS.RED.value)

// Add after existing refs
const isSavingImage = ref(false)
const tempPinsData = ref([]) // Store temp pin data
const tempShapesData = ref([]) // Store temp shape data
const tempNotesData = ref([])  // Store temp note data

const fabOpen = ref(false)
const controlsFabOpen = ref(false)
const showPinTypeDialog = ref(false)
const showPinColorDialog = ref(false)
const showShapeTypeDialog = ref(false)
const showFillDialog = ref(false)
const showStrokeDialog = ref(false)
const showShapePropertiesDialog = ref(false)

const {
  annotationsList,
  selectedAnnotation,
  annotationNotes,
  loadingNotes: loadingAnnotationNotes,
  drawerOpen,
  selectAnnotation: selectAnnotationFromList,
  loadNoteCounts,
  setupSelectionSync,
  toggleDrawer
} = useAnnotationsList(props, canvas, pinObjects, shapeObjects, null)

const setMode = (mode) => {
  interactionMode.value = mode
  fabOpen.value = false
  console.log("MODE "+ mode + " ACTIVATED")
  onModeChange(mode)
}

window.__fabricViewerSetMode = setMode
window.__fabricViewerTempNotes = tempNotesData

// Helper method to get shape icon
const getShapeIcon = (shapeType) => {
  const shape = Object.values(SHAPE_TYPES).find(s => s.value === shapeType)
  return shape ? shape.icon : 'crop_square'
}

// Computed
const selectedPinTypeObj = computed(() => PIN_TYPES[selectedPinType.value] || PIN_TYPES.NOTE)
const currentImagePinCount = computed(() => pinObjects.value.size)
const pinTypeOptions = computed(() => Object.values(PIN_TYPES))
const pinColorOptions = computed(() => Object.values(PIN_COLORS))
const isTemporaryImage = computed(() => props.galleryItem?.isTemporary === true)
const canSaveImage = computed(() => {
  return true
  // return isTemporaryImage.value && (tempPinsData.value.length > 0 || tempShapesData.value.length > 0)
})

const shapeColorOptions = computed(() =>
  Object.values(SHAPE_COLORS).map(color => ({ label: color.label, value: color.value }))
)

const fillPatternOptions = computed(() =>
  Object.values(FILL_PATTERNS).map(pattern => ({ label: pattern.label, value: pattern.value }))
)

const currentImageShapeCount = computed(() => shapeObjects.value.size)

const imageUrl = computed(() => {
  const url = props.galleryItem?.isTemporary
    ? props.galleryItem.fileUrl
    : (props.galleryItem?.fileUrl || props.galleryItem?.downloadUrl || '')

  console.log('🟢 FABRICIMAGEVIEWER: imageUrl computed:', {
    isTemporary: props.galleryItem?.isTemporary,
    urlType: url?.substring(0, 30),
    urlLength: url?.length
  })

  return url
})

// Methods
const initializeCanvas = () => {
  if (!fabricCanvas.value) return

  canvas.value = new Canvas(fabricCanvas.value, {
    backgroundColor: '#f5f5f5',
    selection: true,
    preserveObjectStacking: true,
    enableRetinaScaling: true
  })

  resizeCanvas()
  setupCanvasEvents()
}

const emit = defineEmits(['close'])
const handleClose = () => {
  // Emit event to parent (MediaViewer) to close
  emit('close')
}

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
  if (!imageObject.value) return

  const { x, y } = pointer
  const imgLeft = imageObject.value.left
  const imgTop = imageObject.value.top
  const imgWidth = imageObject.value.width * imageObject.value.scaleX
  const imgHeight = imageObject.value.height * imageObject.value.scaleY

  if (x < imgLeft || x > imgLeft + imgWidth || y < imgTop || y > imgTop + imgHeight) {
    console.log('Click outside image bounds, ignoring')
    return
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
    console.log('Started drawing shape:', selectedShapeType.value)
  }
}

const updateDrawingShape = (pointer) => {
  if (!drawingShape.value || !shapeStartPoint.value || !imageObject.value) return

  const { x, y } = pointer
  const startX = shapeStartPoint.value.x
  const startY = shapeStartPoint.value.y

  const imgLeft = imageObject.value.left
  const imgTop = imageObject.value.top
  const imgWidth = imageObject.value.width * imageObject.value.scaleX
  const imgHeight = imageObject.value.height * imageObject.value.scaleY

  const constrainedX = Math.max(imgLeft, Math.min(x, imgLeft + imgWidth))
  const constrainedY = Math.max(imgTop, Math.min(y, imgTop + imgHeight))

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
  if (!drawingShape.value || !imageObject.value) {
    isDrawingShape.value = false
    shapeStartPoint.value = null
    return
  }

  const bounds = drawingShape.value.getBoundingRect()
  if (bounds.width < SHAPE_DEFAULTS.MIN_SIZE || bounds.height < SHAPE_DEFAULTS.MIN_SIZE) {
    console.log('Shape too small, removing')
    canvas.value.remove(drawingShape.value)
    drawingShape.value = null
    isDrawingShape.value = false
    shapeStartPoint.value = null
    return
  }

  const coordinates = calculateShapeCoordinates(drawingShape.value)
  if (!coordinates) {
    console.error('Failed to calculate shape coordinates')
    canvas.value.remove(drawingShape.value)
    drawingShape.value = null
    isDrawingShape.value = false
    shapeStartPoint.value = null
    return
  }

  const imgScaleX = imageObject.value.scaleX
  const imgScaleY = imageObject.value.scaleY
  const imgWidth = imageObject.value.width * imgScaleX
  const imgHeight = imageObject.value.height * imgScaleY

  drawingShape.value.set({
    selectable: false,
    evented: false,
    hasControls: false,
    hasBorders: false,
    lockRotation: true,
    lockScalingX: true,
    lockScalingY: true
  })

  // If temporary image, store shape data locally
  if (isTemporaryImage.value) {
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
        imageWidth: Math.round(imgWidth),
        imageHeight: Math.round(imgHeight),
        zoomLevel: Number(imgScaleX.toFixed(2)),
        objectType: 'shape',
        shapeType: selectedShapeType.value,
        shapeCoordinates: coordinates,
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
    drawingShape.value.shapeType = selectedShapeType.value
    drawingShape.value.shapeStyle = tempShapeData.pdfCoordinates.shapeStyle

    shapeObjects.value.set(tempShapeId, drawingShape.value)
    showSuccess('Shape added (will be saved with image)')

    drawingShape.value = null
    isDrawingShape.value = false
    shapeStartPoint.value = null
    return
  }

  // Normal flow for saved images (existing code)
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
      imageWidth: Math.round(imgWidth),
      imageHeight: Math.round(imgHeight),
      zoomLevel: Number(imgScaleX.toFixed(2)),
      objectType: 'shape',
      shapeType: selectedShapeType.value,
      shapeCoordinates: coordinates,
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

const saveImageWithPinsAndShapes = async () => {
  if (!isTemporaryImage.value) {
    showError('This image is already saved')
    return
  }

  isSavingImage.value = true

  try {
    const response = await fetch(props.galleryItem.fileUrl)
    const blob = await response.blob()
    const file = new File(
      [blob],
      props.galleryItem.originalFileName || 'image.jpg',
      { type: props.galleryItem.mimeType || 'image/jpeg' }
    )

    // Set the current node id
    if (props.galleryItem.nodeId) {
      galleryStore.setCurrentNode(props.galleryItem.nodeId)
    }

    // Step 1: Upload image
    const uploadData = {
      nodeId: props.galleryItem.nodeId,
      mediaCategory: props.galleryItem.mediaCategory || 'Progress',
      isPublic: props.galleryItem.isPublic !== undefined ? props.galleryItem.isPublic : true,
      sortOrder: 0,
      caption: props.galleryItem.caption || 'Image with annotations',
      metadata: {
        captureSource: props.galleryItem.captureSource,
        pinCount: tempPinsData.value.length,
        shapeCount: tempShapesData.value.length,
        noteCount: tempNotesData.value.length
      }
    }

    const uploadResult = await galleryStore.uploadSingleFile(file, uploadData)
    const savedImage = uploadResult.results[0]

    console.log('Image uploaded:', savedImage.recCode)

    if (savedImage.recCode) {
      pdfPinStore.setCurrentGallery(savedImage.recCode)
    } else {
      throw new Error('Uploaded image missing recCode')
    }

    // Step 2: Create all pins and track ID mapping
    const pinIdMapping = {}
    let successfulPins = 0

    for (const tempPin of tempPinsData.value) {
      try {
        const pinData = {
          nodeGalleryId: savedImage.recCode,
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
          nodeGalleryId: savedImage.recCode,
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
          nodeGalleryId: savedImage.recCode,
          flagId: realFlagId,
          userId: tempNote.userId
        })

        await noteService.createNote(apiNoteData)
        successfulNotes++
      } catch (error) {
        console.error('Failed to create note:', error)
      }
    }

    showSuccess(`Image saved with ${successfulPins} pins, ${successfulShapes} shapes, and ${successfulNotes} notes`)

    await galleryStore.refreshGallery()

    handleClose()

  } catch (error) {
    console.error('Error saving image:', error)
    showError('Failed to save image: ' + (error.message || 'Unknown error'))
  } finally {
    isSavingImage.value = false
  }
}

const calculateShapeCoordinates = (shape) => {
  if (!imageObject.value) return null

  const imgLeft = imageObject.value.left
  const imgTop = imageObject.value.top
  const imgWidth = imageObject.value.width * imageObject.value.scaleX
  const imgHeight = imageObject.value.height * imageObject.value.scaleY

  const normalize = (val, max) => Math.max(0, Math.min(1, val / max))
  const bounds = shape.getBoundingRect()

  const coords = {
    x: normalize(bounds.left - imgLeft, imgWidth),
    y: normalize(bounds.top - imgTop, imgHeight),
    width: normalize(bounds.width, imgWidth),
    height: normalize(bounds.height, imgHeight)
  }

  if (selectedShapeType.value === SHAPE_TYPES.CIRCLE.value) {
    coords.centerX = normalize(shape.left - imgLeft, imgWidth)
    coords.centerY = normalize(shape.top - imgTop, imgHeight)
    coords.radius = normalize(shape.radius * (shape.scaleX || 1), imgWidth)
  }

  if (selectedShapeType.value === SHAPE_TYPES.TRIANGLE.value) {
    coords.points = shape.points.map(point => ({
      x: normalize((point.x * (shape.scaleX || 1)) + bounds.left - imgLeft, imgWidth),
      y: normalize((point.y * (shape.scaleY || 1)) + bounds.top - imgTop, imgHeight)
    }))
  }

  console.log('Calculated normalized coordinates:', coords)
  return coords
}

const setupCanvasEvents = () => {
  if (!canvas.value) return

  let isImagePanning = false
  let lastPosX = 0
  let lastPosY = 0

  console.log('Setting up canvas events')
  canvas.value.on('mouse:down', (event) => {
    if (interactionMode.value === 'pin' && !event.target) {
      const pointer = canvas.value.getPointer(event.e)
      createPinAt(pointer.x, pointer.y)
    } else if (interactionMode.value === 'shape' && !event.target) {
      const pointer = canvas.value.getPointer(event.e)
      startDrawingShape(pointer)
    } else if (interactionMode.value === 'pan' && !event.target) {
      isImagePanning = true
      const pointer = canvas.value.getPointer(event.e)
      lastPosX = pointer.x
      lastPosY = pointer.y
      canvas.value.defaultCursor = 'grabbing'
    }
  })

  canvas.value.on('mouse:move', (event) => {
    if (isImagePanning && interactionMode.value === 'pan' && imageObject.value) {
      const pointer = canvas.value.getPointer(event.e)
      const deltaX = pointer.x - lastPosX
      const deltaY = pointer.y - lastPosY

      imageObject.value.set({
        left: imageObject.value.left + deltaX,
        top: imageObject.value.top + deltaY
      })

      repositionPins()
      lastPosX = pointer.x
      lastPosY = pointer.y
      canvas.value.requestRenderAll()
    }

    if (isDrawingShape.value && interactionMode.value === 'shape') {
      const pointer = canvas.value.getPointer(event.e)
      updateDrawingShape(pointer)
    }
  })

  // eslint-disable-next-line no-unused-vars
  canvas.value.on('mouse:up', async (event) => {
    if (isImagePanning) {
      isImagePanning = false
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
    console.log('Selection cleared')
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

  canvas.value.on('mouse:wheel', (opt) => {
    if (!opt.e.ctrlKey && !opt.e.metaKey) return

    const delta = opt.e.deltaY
    let newScale = imageObject.value.scaleX
    newScale *= 0.999 ** delta

    if (newScale > 5) newScale = 5
    if (newScale < 0.1) newScale = 0.1

    // eslint-disable-next-line no-unused-vars
    const pointer = canvas.value.getPointer(opt.e)
    const imageCenterX = imageObject.value.left + (imageObject.value.width * imageObject.value.scaleX) / 2
    const imageCenterY = imageObject.value.top + (imageObject.value.height * imageObject.value.scaleY) / 2

    imageObject.value.set({ scaleX: newScale, scaleY: newScale })

    const newImageCenterX = imageObject.value.left + (imageObject.value.width * newScale) / 2
    const newImageCenterY = imageObject.value.top + (imageObject.value.height * newScale) / 2

    imageObject.value.set({
      left: imageObject.value.left - (newImageCenterX - imageCenterX),
      top: imageObject.value.top - (newImageCenterY - imageCenterY)
    })

    currentZoom.value = newScale
    repositionPins()
    updateAllPinCoords()
    updateAllShapeCoords()

    opt.e.preventDefault()
    opt.e.stopPropagation()
    canvas.value.requestRenderAll()
  })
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

const resizeCanvas = () => {
  if (!canvas.value || !canvasContainer.value) return

  const container = canvasContainer.value
  const newWidth = container.clientWidth
  const newHeight = container.clientHeight

  console.log('Resizing canvas to:', newWidth, 'x', newHeight)

  canvas.value.setDimensions({ width: newWidth, height: newHeight })

  if (imageObject.value) {
    setTimeout(() => {
      fitToViewportWithDebug()
    }, 100)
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

// eslint-disable-next-line no-unused-vars
const canEditNote = (note) => {
  const currentUserId = getCurrentUserId()
  // Temporary notes can always be edited
  if (note.tempRecCode) return true
  return note.insertUser === currentUserId
}

// eslint-disable-next-line no-unused-vars
const canDeleteNote = (note) => {
  const currentUserId = getCurrentUserId()
  // Temporary notes can always be deleted
  if (note.tempRecCode) return true
  return note.insertUser === currentUserId
}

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

const loadImage = async () => {
  if (!canvas.value) {
    console.error('Canvas not available')
    return
  }

  loading.value = true
  errorMessage.value = ''

  try {
    console.log('Starting image load...')
    console.log('Current image URL:', imageUrl.value)

    clearCanvas()

    const imgElement = await loadImageWithDebug(imageUrl.value)
    console.log('Image loaded successfully:', imgElement.width, 'x', imgElement.height)

    const fabricImage = new FabricImage(imgElement, {
      selectable: false,
      evented: false,
      lockMovementX: true,
      lockMovementY: true,
      left: 0,
      top: 0
    })

    console.log('Fabric image created:', fabricImage.width, 'x', fabricImage.height)

    canvas.value.add(fabricImage)
    imageObject.value = fabricImage

    console.log('Image added to canvas')
    canvas.value.requestRenderAll()

    await loadImagePins()

    setTimeout(() => {
      fitToViewportWithDebug()
    }, 100)

  } catch (error) {
    console.error('Error loading image:', error)
    errorMessage.value = 'Failed to load image: ' + error.message
  } finally {
    loading.value = false
  }
}

const loadImageWithDebug = (url) => {
  return new Promise((resolve, reject) => {
    console.log('Loading image from URL:', url)
    const img = new Image()
    img.crossOrigin = 'anonymous'

    img.onload = () => {
      console.log('Image onload fired:', img.width, 'x', img.height)
      resolve(img)
    }

    img.onerror = (error) => {
      console.error('Image load error:', error)
      console.error('Failed URL:', url)
      reject(new Error('Failed to load image from: ' + url))
    }

    img.src = url
  })
}

const fitToViewportWithDebug = () => {
  if (!canvas.value || !imageObject.value) {
    console.error('Canvas or image not available for fitToViewport')
    return
  }

  console.log('Fitting to viewport...')

  const canvasWidth = canvas.value.getWidth()
  const canvasHeight = canvas.value.getHeight()
  const imgWidth = imageObject.value.width
  const imgHeight = imageObject.value.height

  if (imgWidth === 0 || imgHeight === 0) {
    console.error('Image has zero dimensions!')
    return
  }

  const padding = 40
  const availableWidth = canvasWidth - padding
  const availableHeight = canvasHeight - padding
  const scaleX = availableWidth / imgWidth
  const scaleY = availableHeight / imgHeight
  const scale = Math.min(scaleX, scaleY, 1)

  canvas.value.setZoom(1)
  canvas.value.absolutePan({ x: 0, y: 0 })

  imageObject.value.set({ left: 0, top: 0, scaleX: 1, scaleY: 1 })

  const scaledWidth = imgWidth * scale
  const scaledHeight = imgHeight * scale
  const centerX = (canvasWidth - scaledWidth) / 2
  const centerY = (canvasHeight - scaledHeight) / 2

  imageObject.value.set({ left: centerX, top: centerY, scaleX: scale, scaleY: scale })
  currentZoom.value = scale

  repositionPins()
  updateAllPinCoords()
  updateAllShapeCoords()
  canvas.value.requestRenderAll()
}

const clearCanvas = () => {
  if (!canvas.value) return
  canvas.value.clear()
  pinObjects.value.clear()
  shapeObjects.value.clear()
  imageObject.value = null
}

const loadImagePins = async () => {
  try {
    // Skip loading pins for temporary images
    if (props.galleryItem.recCode?.startsWith('temp-image-')) {
      console.log('Skipping pin load for temporary image')
      return
    }

    pdfPinStore.setCurrentGallery(props.galleryItem.recCode)
    await pdfPinStore.loadPinsByPage(props.galleryItem.recCode, 1)

    const items = pdfPinStore.currentPagePins
    console.log(`Loading ${items.length} items for image`)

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

const calculateCoordinateSystems = (canvasX, canvasY) => {
  if (!imageObject.value) return null

  console.log('=== CALCULATING COORDINATES ===')
  console.log('Canvas click position:', canvasX, canvasY)

  const imgLeft = imageObject.value.left
  const imgTop = imageObject.value.top
  const imgWidth = imageObject.value.width
  const imgHeight = imageObject.value.height
  const imgScaleX = imageObject.value.scaleX
  const imgScaleY = imageObject.value.scaleY

  console.log('Image position:', imgLeft, imgTop)
  console.log('Image original size:', imgWidth, 'x', imgHeight)
  console.log('Image scale:', imgScaleX, imgScaleY)
  console.log('Image current size:', imgWidth * imgScaleX, 'x', imgHeight * imgScaleY)

  const relativeX = canvasX - imgLeft
  const relativeY = canvasY - imgTop

  console.log('Relative to image origin:', relativeX, relativeY)

  const currentImgWidth = imgWidth * imgScaleX
  const currentImgHeight = imgHeight * imgScaleY

  const normalizedX = relativeX / currentImgWidth
  const normalizedY = relativeY / currentImgHeight

  console.log('Normalized coordinates:', normalizedX, normalizedY)

  const percentageX = normalizedX * 100
  const percentageY = normalizedY * 100

  const result = {
    canvasX: canvasX,
    canvasY: canvasY,
    normalizedX: normalizedX,
    normalizedY: normalizedY,
    percentageX: percentageX,
    percentageY: percentageY,
    page: 1,
    imageWidth: Math.round(currentImgWidth),
    imageHeight: Math.round(currentImgHeight),
    zoomLevel: imgScaleX
  }

  console.log('Final coordinates:', result)
  console.log('=== END CALCULATION ===')

  return result
}

const createPinObject = (pinData) => {
  if (!canvas.value || !imageObject.value) return

  console.log('=== CREATING PIN ===')
  console.log('Pin data coordinates:', pinData.pdfCoordinates)

  const imgLeft = imageObject.value.left
  const imgTop = imageObject.value.top
  const imgWidth = imageObject.value.width
  const imgHeight = imageObject.value.height
  const imgScaleX = imageObject.value.scaleX
  const imgScaleY = imageObject.value.scaleY

  console.log('Current image state:')
  console.log('  Position:', imgLeft, imgTop)
  console.log('  Original size:', imgWidth, 'x', imgHeight)
  console.log('  Scale:', imgScaleX, imgScaleY)
  console.log('  Current size:', imgWidth * imgScaleX, 'x', imgHeight * imgScaleY)

  const currentImgWidth = imgWidth * imgScaleX
  const currentImgHeight = imgHeight * imgScaleY

  const pinX = imgLeft + (pinData.pdfCoordinates.normalizedX * currentImgWidth)
  const pinY = imgTop + (pinData.pdfCoordinates.normalizedY * currentImgHeight)

  console.log('Calculated pin position:', pinX, pinY)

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
  pinGroup.selectable = (interactionMode.value === 'select')
  pinGroup.evented = (interactionMode.value === 'select')
  pinGroup.hasControls = false
  pinGroup.hasBorders = true
  pinGroup.lockScalingX = true
  pinGroup.lockScalingY = true
  pinGroup.lockRotation = true

  console.log('Pin created with normalized coords:', pinGroup.normalizedX, pinGroup.normalizedY)
  console.log('=== END PIN CREATION ===')

  canvas.value.add(pinGroup)
  pinObjects.value.set(pinData.recCode, pinGroup)
}

const createShapeObject = (shapeData) => {
  if (!canvas.value || !imageObject.value) return

  console.log('=== CREATING SHAPE ===')
  console.log('Shape data:', shapeData)

  const imgLeft = imageObject.value.left
  const imgTop = imageObject.value.top
  const imgWidth = imageObject.value.width
  const imgHeight = imageObject.value.height
  const imgScaleX = imageObject.value.scaleX
  const imgScaleY = imageObject.value.scaleY

  const currentImgWidth = imgWidth * imgScaleX
  const currentImgHeight = imgHeight * imgScaleY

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
        ? denormalize(shapeCoords.originalWidth, currentImgWidth)
        : denormalize(shapeCoords.width, currentImgWidth)
      const height = useOriginal
        ? denormalize(shapeCoords.originalHeight, currentImgHeight)
        : denormalize(shapeCoords.height, currentImgHeight)

      fabricShape = new Rect({
        left: imgLeft + denormalize(shapeCoords.x, currentImgWidth),
        top: imgTop + denormalize(shapeCoords.y, currentImgHeight),
        width: width,
        height: height,
        ...commonProps
      })
      break
    }

    case SHAPE_TYPES.CIRCLE.value: {
      const radius = useOriginal
        ? denormalize(shapeCoords.originalRadius || shapeCoords.radius, currentImgWidth)
        : denormalize(shapeCoords.radius, currentImgWidth)

      fabricShape = new Circle({
        left: imgLeft + denormalize(shapeCoords.centerX, currentImgWidth),
        top: imgTop + denormalize(shapeCoords.centerY, currentImgHeight),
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
        x: denormalize(pt.x, currentImgWidth),
        y: denormalize(pt.y, currentImgHeight)
      }))

      const minX = Math.min(...points.map(p => p.x))
      const minY = Math.min(...points.map(p => p.y))

      const adjustedPoints = points.map(pt => ({
        x: pt.x - minX,
        y: pt.y - minY
      }))

      fabricShape = new Polygon(adjustedPoints, {
        left: imgLeft + minX,
        top: imgTop + minY,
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
    console.log('LOADED shape properties:', {
      type: fabricShape.type,
      hasControls: fabricShape.hasControls,
      lockScalingX: fabricShape.lockScalingX,
      objectCaching: fabricShape.objectCaching,
      cornerSize: fabricShape.cornerSize,
      transparentCorners: fabricShape.transparentCorners
    })
    shapeObjects.value.set(shapeData.recCode, fabricShape)

    console.log('Shape created successfully:', shapeData.recCode)
  }

  console.log('=== END SHAPE CREATION ===')
}

const repositionPins = () => {
  if (!imageObject.value) return

  console.log('=== REPOSITIONING PINS ===')

  const imgLeft = imageObject.value.left
  const imgTop = imageObject.value.top
  const imgWidth = imageObject.value.width
  const imgHeight = imageObject.value.height
  const imgScaleX = imageObject.value.scaleX
  const imgScaleY = imageObject.value.scaleY

  console.log('Current image state for repositioning:')
  console.log('  Position:', imgLeft, imgTop)
  console.log('  Original size:', imgWidth, 'x', imgHeight)
  console.log('  Scale:', imgScaleX, imgScaleY)
  console.log('  Current size:', imgWidth * imgScaleX, 'x', imgHeight * imgScaleY)

  const currentImgWidth = imgWidth * imgScaleX
  const currentImgHeight = imgHeight * imgScaleY

  pinObjects.value.forEach((pinGroup, pinId) => {
    if (pinGroup.normalizedX !== undefined && pinGroup.normalizedY !== undefined) {
      const oldX = pinGroup.left
      const oldY = pinGroup.top

      const newX = imgLeft + (pinGroup.normalizedX * currentImgWidth)
      const newY = imgTop + (pinGroup.normalizedY * currentImgHeight)

      console.log(`Pin ${pinId}:`)
      console.log(`  Normalized: ${pinGroup.normalizedX}, ${pinGroup.normalizedY}`)
      console.log(`  Old position: ${oldX}, ${oldY}`)
      console.log(`  New position: ${newX}, ${newY}`)

      pinGroup.set({ left: newX, top: newY })
    }
  })

  console.log('=== END REPOSITIONING ===')
  repositionShapes()
  canvas.value.requestRenderAll()
}

const repositionShapes = () => {
  if (!imageObject.value) return

  console.log('=== REPOSITIONING SHAPES ===')

  const imgLeft = imageObject.value.left
  const imgTop = imageObject.value.top
  const imgWidth = imageObject.value.width
  const imgHeight = imageObject.value.height
  const imgScaleX = imageObject.value.scaleX
  const imgScaleY = imageObject.value.scaleY

  const currentImgWidth = imgWidth * imgScaleX
  const currentImgHeight = imgHeight * imgScaleY

  const denormalize = (val, max) => val * max

  shapeObjects.value.forEach((shapeObj, shapeId) => {
    if (!shapeObj.normalizedCoords) return

    const coords = shapeObj.normalizedCoords
    const shapeType = shapeObj.shapeType

    console.log(`Repositioning shape ${shapeId} (${shapeType})`)

    const currentScaleX = shapeObj.scaleX
    const currentScaleY = shapeObj.scaleY
    const currentAngle = shapeObj.angle

    switch (shapeType) {
      case SHAPE_TYPES.RECTANGLE.value:
      case SHAPE_TYPES.SQUARE.value: {
        const useOriginal = coords.originalWidth !== undefined
        const width = useOriginal
          ? denormalize(coords.originalWidth, currentImgWidth)
          : denormalize(coords.width, currentImgWidth)
        const height = useOriginal
          ? denormalize(coords.originalHeight, currentImgHeight)
          : denormalize(coords.height, currentImgHeight)

        shapeObj.set({
          left: imgLeft + denormalize(coords.x, currentImgWidth),
          top: imgTop + denormalize(coords.y, currentImgHeight),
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
          ? denormalize(coords.originalRadius, currentImgWidth)
          : denormalize(coords.radius, currentImgWidth)

        shapeObj.set({
          left: imgLeft + denormalize(coords.centerX, currentImgWidth),
          top: imgTop + denormalize(coords.centerY, currentImgHeight),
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
          x: denormalize(pt.x, currentImgWidth),
          y: denormalize(pt.y, currentImgHeight)
        }))

        const minX = Math.min(...points.map(p => p.x))
        const minY = Math.min(...points.map(p => p.y))

        const adjustedPoints = points.map(pt => ({
          x: pt.x - minX,
          y: pt.y - minY
        }))

        shapeObj.set({
          points: adjustedPoints,
          left: imgLeft + minX,
          top: imgTop + minY,
          scaleX: currentScaleX,
          scaleY: currentScaleY,
          angle: currentAngle
        })
        break
      }
    }

    shapeObj.setCoords()
  })

  console.log('=== END REPOSITIONING SHAPES ===')
  canvas.value.requestRenderAll()
}

const getPinColor = (colorName) => {
  const colorMap = {
    'RED': '#FF0000',
    'BLUE': '#0000FF',
    'GREEN': '#008000',
    'YELLOW': '#FFFF00',
    'ORANGE': '#FFA500'
  }
  return colorMap[colorName] || '#FF0000'
}

const createPinAt = async (x, y) => {
  const coordinates = calculateCoordinateSystems(x, y)
  if (!coordinates) return

  coordinates.objectType = 'pin'

  // If temporary image, store pin data locally
  if (isTemporaryImage.value) {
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
    showSuccess('Pin added (will be saved with image)')
    return
  }

  // Normal flow for saved images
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

const showSuccess = (message) => {
  console.log('SUCCESS:', message)
}

const showError = (message) => {
  console.error('ERROR:', message)
  errorMessage.value = message
}

// eslint-disable-next-line no-unused-vars
const formatNoteDate = (dateString) => {
  return new Date(dateString).toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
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

const updatePinPosition = async (pinObject) => {
  try {
    const coordinates = calculateCoordinateSystems(pinObject.left, pinObject.top)
    if (!coordinates) return

    // Check if it's a temporary pin
    if (pinObject.pinId.startsWith('temp-pin-')) {
      // Just update local data, don't call API
      pinObject.pinData.pdfCoordinates = coordinates

      // Update in tempPinsData array
      const tempIndex = tempPinsData.value.findIndex(p => p.recCode === pinObject.pinId)
      if (tempIndex >= 0) {
        tempPinsData.value[tempIndex].pdfCoordinates = coordinates
      }
      return
    }

    // Only call API for saved pins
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
    if (!imageObject.value) return

    const imgLeft = imageObject.value.left
    const imgTop = imageObject.value.top
    const imgWidth = imageObject.value.width * imageObject.value.scaleX
    const imgHeight = imageObject.value.height * imageObject.value.scaleY

    const normalize = (val, max) => Math.max(0, Math.min(1, val / max))

    const bounds = shapeObject.getBoundingRect()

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
      x: normalize(bounds.left - imgLeft, imgWidth),
      y: normalize(bounds.top - imgTop, imgHeight),
      width: normalize(actualWidth, imgWidth),
      height: normalize(actualHeight, imgHeight),
      centerX: normalize(centerX - imgLeft, imgWidth),
      centerY: normalize(centerY - imgTop, imgHeight),
      originalWidth: normalize(originalWidth, imgWidth),
      originalHeight: normalize(originalHeight, imgHeight)
    }

    if (shapeObject.shapeType === SHAPE_TYPES.CIRCLE.value) {
      newCoords.radius = normalize(shapeObject.radius, imgWidth)
      newCoords.originalRadius = normalize(shapeObject.radius, imgWidth)
    }

    if (shapeObject.shapeType === SHAPE_TYPES.TRIANGLE.value && shapeObject.points) {
      const objLeft = shapeObject.left
      const objTop = shapeObject.top

      newCoords.points = shapeObject.points.map(point => ({
        x: normalize((point.x * (shapeObject.scaleX || 1)) + objLeft - imgLeft, imgWidth),
        y: normalize((point.y * (shapeObject.scaleY || 1)) + objTop - imgTop, imgHeight)
      }))
    }

    const updatedPdfCoordinates = {
      ...shapeObject.shapeData.pdfCoordinates,
      normalizedX: newCoords.x,
      normalizedY: newCoords.y,
      percentageX: newCoords.x * 100,
      percentageY: newCoords.y * 100,
      canvasX: bounds.left,
      canvasY: bounds.top,
      shapeCoordinates: newCoords,
      rotation: shapeObject.angle || 0,
      scaleX: shapeObject.scaleX || 1,
      scaleY: shapeObject.scaleY || 1
    }

    // Check if it's a temporary shape
    if (shapeObject.shapeId.startsWith('temp-shape-')) {
      // Just update local data, don't call API
      shapeObject.shapeData.pdfCoordinates = updatedPdfCoordinates
      shapeObject.normalizedCoords = newCoords

      // Update in tempShapesData array
      const tempIndex = tempShapesData.value.findIndex(s => s.recCode === shapeObject.shapeId)
      if (tempIndex >= 0) {
        tempShapesData.value[tempIndex].pdfCoordinates = updatedPdfCoordinates
      }

      console.log('Temporary shape position/rotation updated locally:', shapeObject.shapeId, 'angle:', shapeObject.angle)
      return
    }

    // Only call API for saved shapes
    await pdfPinStore.updatePin(shapeObject.shapeId, {
      pdfCoordinates: updatedPdfCoordinates
    })

    shapeObject.shapeData.pdfCoordinates = updatedPdfCoordinates
    shapeObject.normalizedCoords = newCoords

    console.log('Shape position/rotation updated:', shapeObject.shapeId, 'angle:', shapeObject.angle)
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
        // If temporary, just remove from local arrays
        if (isTemporaryImage.value) {
          tempPinsData.value = tempPinsData.value.filter(p => p.recCode !== obj.pinId)
          canvas.value.remove(obj)
          pinObjects.value.delete(obj.pinId)
        } else {
          await pdfPinStore.deletePin(obj.pinId)
          canvas.value.remove(obj)
          pinObjects.value.delete(obj.pinId)
        }
      } else if (obj.isShape) {
        // If temporary, just remove from local arrays
        if (isTemporaryImage.value) {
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

// eslint-disable-next-line no-unused-vars
const cancelPinEdit = () => {
  showPinDialog.value = false
  resetPinDialog()
}

const resetPinDialog = () => {
  editingPin.value = null
  pendingPinCoords.value = null
  editingNoteId.value = null
  editingNoteData.value = null
  pinNoteData.value = {
    subject: '',
    noteContent: '',
    mentions: [],
    noteType: 'General',
    isImportant: false,
    isPrivate: false
  }
  pinNotes.value = []
  updateNodeStatus.value = false
  selectedNodeId.value = null
  targetNodeStatus.value = ''
}

const onSelectionChange = async () => {
  if (!canvas.value) return

  const activeObjects = canvas.value.getActiveObjects()

  if (activeObjects.length > 0 && activeObjects[0].isShape) {
    console.log('Selected shape properties:', {
      lockScalingX: activeObjects[0].lockScalingX,
      lockScalingY: activeObjects[0].lockScalingY,
      lockRotation: activeObjects[0].lockRotation,
      hasControls: activeObjects[0].hasControls,
      selectable: activeObjects[0].selectable
    })
  }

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
          console.log('After unlock:', obj.shapeId, {
            type: obj.type,
            hasControls: obj.hasControls,
            lockScalingX: obj.lockScalingX,
            objectCaching: obj.objectCaching,
            cornerSize: obj.cornerSize,
            controls: Object.keys(obj.controls || {})
          })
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

const zoomIn = () => {
  if (!canvas.value || !imageObject.value) return

  const currentScale = imageObject.value.scaleX
  const newScale = Math.min(currentScale * 1.25, 5)

  imageObject.value.set({ scaleX: newScale, scaleY: newScale })

  currentZoom.value = newScale
  repositionPins()
  updateAllPinCoords()
  updateAllShapeCoords()
  canvas.value.requestRenderAll()
}

const zoomOut = () => {
  if (!canvas.value || !imageObject.value) return

  const currentScale = imageObject.value.scaleX
  const newScale = Math.max(currentScale / 1.25, 0.1)

  imageObject.value.set({ scaleX: newScale, scaleY: newScale })

  currentZoom.value = newScale
  repositionPins()
  updateAllPinCoords()
  updateAllShapeCoords()
  canvas.value.requestRenderAll()
}

const resetZoom = () => {
  if (!canvas.value || !imageObject.value) return

  const canvasWidth = canvas.value.getWidth()
  const canvasHeight = canvas.value.getHeight()
  const imgWidth = imageObject.value.width
  const imgHeight = imageObject.value.height

  imageObject.value.set({
    scaleX: 1,
    scaleY: 1,
    left: (canvasWidth - imgWidth) / 2,
    top: (canvasHeight - imgHeight) / 2
  })

  currentZoom.value = 1
  repositionPins()
  updateAllPinCoords()
  updateAllShapeCoords()
  canvas.value.requestRenderAll()
}

const retryLoad = () => {
  errorMessage.value = ''
  loadImage()
}

const loadSelectableNodes = async () => {
  try {
    // Skip loading selectable nodes for temporary images
    if (props.galleryItem.recCode?.startsWith('temp-image-')) {
      console.log('Skipping selectable nodes for temporary image')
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
    await loadImage()
  }

  window.addEventListener('resize', resizeCanvas)
  setupSelectionSync()
  await loadNoteCounts()
})

onUnmounted(() => {
  if (canvas.value) {
    canvas.value.dispose()
  }
  window.removeEventListener('resize', resizeCanvas)
  delete window.__fabricViewerSetMode
  delete window.__fabricViewerTempNotes
})

// Watchers
watch(() => props.galleryItem, async (newItem) => {
  if (newItem) {
    await loadSelectableNodes()
    await loadImage()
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
.fabric-image-viewer {
  height: 100vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.content-with-drawer {
  flex: 1;
  position: relative;
  display: flex;
  overflow: hidden;
}

.canvas-container {
  flex: 1;
  position: relative;
  overflow: hidden;
  background: $grey-2;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 0;
  transition: margin-right 0.3s ease;
}

.top-bar {
  flex-shrink: 0;
  min-height: 48px;
}

.canvas-container {
  flex: 1;
  position: relative;
  overflow: hidden;
  background: $grey-2;
}

.image-canvas {
  display: block;
  width: 100%;
  height: 100%;
}

/* Overlay Controls */
.zoom-overlay {
  position: absolute;
  top: 16px;
  left: 16px;
  z-index: 100;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.action-buttons-overlay {
  position: absolute;
  top: 16px;
  right: 16px;
  z-index: 500;
  display: flex;
  gap: 8px;
}

.save-button-overlay {
  position: absolute;
  top: 16px;
  right: 16px;
  z-index: 100;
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
  .zoom-overlay {
    top: 8px;
    left: 8px;
  }

  .action-buttons-overlay,
  .save-button-overlay {
    top: 8px;
    right: 8px;
  }
}
</style>
