<template>
  <div class="fabric-pdf-viewer">
    <!-- Minimal Top Bar with Page Navigation and Zoom -->
    <div class="top-bar">
      <q-btn
        flat
        dense
        round
        icon="arrow_back"
        color="white"
        @click="$emit('close')"
      />

      <!-- Page Controls -->
      <div class="page-controls">
        <q-btn
          flat
          dense
          round
          icon="chevron_left"
          color="white"
          :disable="currentPage <= 1"
          @click="previousPage"
        />
        <span class="page-display">
          {{ currentPage }} / {{ totalPages }}
        </span>
        <q-btn
          flat
          dense
          round
          icon="chevron_right"
          color="white"
          :disable="currentPage >= totalPages"
          @click="nextPage"
        />
      </div>

      <!-- Zoom Controls -->
      <div class="zoom-controls">
        <q-btn
          flat
          dense
          round
          icon="remove"
          color="white"
          @click="zoomOut"
          :disable="currentZoom <= 0.1"
        />
        <span class="zoom-percentage">{{ Math.round(currentZoom * 100) }}%</span>
        <q-btn
          flat
          dense
          round
          icon="add"
          color="white"
          @click="zoomIn"
          :disable="currentZoom >= 5"
        />
        <q-btn
          flat
          dense
          round
          icon="fit_screen"
          color="white"
          @click="fitToViewportWithDebug"
        />
      </div>

      <q-space />

      <div v-if="isTemporaryPdf" class="save-button-overlay">
        <q-btn
          flat
          dense
          round
          icon="save"
          color="white"
          @click="savePdfWithPinsAndShapes"
          :loading="loading"
        />
      </div>
    </div>

    <div class="content-with-drawer">
      <!-- Canvas Container -->
      <div class="canvas-container" ref="canvasContainer">
        <canvas
          ref="fabricCanvas"
          class="pdf-canvas"
          :class="{ 'canvas-interactive': interactionMode !== 'pan' }"
          @contextmenu.prevent
        ></canvas>
      </div>

      <!-- Left Annotations Drawer -->
      <LeftAnnotationsDrawer
        :annotations-list="annotationsList"
        :selected-annotation="selectedAnnotation"
        :annotation-notes="annotationNotes"
        :loading-notes="loadingAnnotationNotes"
        :drawer-open="drawerOpen"
        :current-page="currentPage"
        @select-annotation="selectAnnotationFromList"
        @toggle-drawer="toggleDrawer"
      />
    </div>

    <!-- Main FAB - Bottom Right -->
    <q-page-sticky position="bottom-right" :offset="[18, 18]" style="z-index: 1000;" v-if="props.showFab">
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
    <q-page-sticky v-if="interactionMode !== 'pan' && props.showFab" position="bottom-right" :offset="[94, 18]" style="z-index: 1000;">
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
                  <q-item-label caption class="q-mt-sm"><span>v-html="note.noteContent"</span></q-item-label>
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
import { Rect, Canvas, Circle, Group, FabricImage, Text, Polygon, Pattern } from 'fabric'
import { usePdfPinStore } from 'src/stores/pdf-pin'
import { useGalleryStore } from 'src/stores/gallery'
import { api } from 'src/boot/axios' // ADD THIS
import { API_ENDPOINTS, API_BASE_URL } from 'src/constants/api.constants'
import NoteEditor from 'src/components/NoteEditorOld.vue'
import noteService from 'src/services/api/note.service'
import LeftAnnotationsDrawer from 'src/components/gallery/LeftAnnotationsDrawer.vue'
import { useAnnotationsList } from 'src/composables/useAnnotationsList'
import { getCurrentUserId } from 'src/utils/auth'
import { GALLERY_CATEGORIES } from 'src/utils/file'
import {
  SHAPE_TYPES,
  FILL_PATTERNS,
  SHAPE_COLORS,
  SHAPE_DEFAULTS,
  // eslint-disable-next-line no-unused-vars
  INTERACTION_MODES
} from 'src/constants/pdf-pin.constants'

// Pin enums to match backend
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
  }
})

const emit = defineEmits(['pdf-saved', 'close'])

// Stores
const pdfPinStore = usePdfPinStore()
const galleryStore = useGalleryStore()

// Reactive refs
const canvasContainer = ref(null)
const fabricCanvas = ref(null)
const canvas = ref(null)
const currentPage = ref(1)
const totalPages = ref(0)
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
const pdfImageObject = ref(null)
const pinObjects = ref(new Map()) // Map of pin ID to fabric object
const selectableNodes = ref([])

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
const isTemporaryPdf = computed(() => {
  return props.galleryItem?.isTemporary === true
})

const selectedPinTypeObj = computed(() => {
  return PIN_TYPES[selectedPinType.value] || PIN_TYPES.NOTE
})

// eslint-disable-next-line no-unused-vars
const currentPagePinCount = computed(() => {
  return pinObjects.value.size
})

/* const selectedPinsCount = computed(() => {
  if (!canvas.value) return 0
  return canvas.value.getActiveObjects().filter(obj => obj.isPin).length
}) */

const pinTypeOptions = computed(() => Object.values(PIN_TYPES))
const pinColorOptions = computed(() => Object.values(PIN_COLORS))

// Shape creation state
const selectedShapeType = ref(SHAPE_TYPES.RECTANGLE.value)
const selectedFillColor = ref(SHAPE_DEFAULTS.FILL_COLOR)
const selectedFillPattern = ref(SHAPE_DEFAULTS.FILL_PATTERN)
const selectedStrokeColor = ref(SHAPE_DEFAULTS.STROKE_COLOR)
const selectedStrokeWidth = ref(SHAPE_DEFAULTS.STROKE_WIDTH)
const selectedOpacity = ref(SHAPE_DEFAULTS.OPACITY)

// Shape drawing state
const shapeObjects = ref(new Map()) // Map of shape ID to fabric object
const isDrawingShape = ref(false)
const drawingShape = ref(null)
const shapeStartPoint = ref(null)

// Shape annotation type and color (similar to pins)
const selectedShapeAnnotationType = ref(PIN_TYPES.NOTE.value)
const selectedShapeAnnotationColor = ref(PIN_COLORS.RED.value)

// LeftAnnotationsDrawer integration using composable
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
} = useAnnotationsList(props, canvas, pinObjects, shapeObjects, currentPage)

// Computed for shape annotation type object
// const selectedShapeAnnotationTypeObj = computed(() => {
//  return PIN_TYPES[selectedShapeAnnotationType.value] || PIN_TYPES.NOTE
// })

// Computed options for dropdowns
const shapeColorOptions = computed(() =>
  Object.values(SHAPE_COLORS).map(color => ({
    label: color.label,
    value: color.value
  }))
)

const fillPatternOptions = computed(() =>
  Object.values(FILL_PATTERNS).map(pattern => ({
    label: pattern.label,
    value: pattern.value
  }))
)

// eslint-disable-next-line no-unused-vars
const currentPageShapeCount = computed(() => {
  return Array.from(shapeObjects.value.values())
    .filter(shape => shape.pageNumber === currentPage.value)
    .length
})

const currentPageImageUrl = computed(() => {
  if (!props.galleryItem) return ''

  return isTemporaryPdf.value
  ? `${API_BASE_URL}${API_ENDPOINTS.GALLERY.TEMP_PDF_PAGE_IMAGE(props.galleryItem.tempFileName, currentPage.value)}?width=2400&height=3200`
  : `${API_BASE_URL}${API_ENDPOINTS.GALLERY.PDF_PAGE_IMAGE(props.galleryItem.recCode, currentPage.value)}?width=2400&height=3200`

  // For temporary PDFs, use temp endpoint
  /* if (isTemporaryPdf.value) {
    return `${API_BASE_URL}${API_ENDPOINTS.GALLERY.BASE}/temp/${props.galleryItem.tempFileName}/page/${currentPage.value}/image?width=2400&height=3200`
  }

  // For permanent PDFs, use existing endpoint
  return `${API_BASE_URL}${API_ENDPOINTS.GALLERY.BY_ID(props.galleryItem.recCode)}/pdf/page/${currentPage.value}/image?width=2400&height=3200`*/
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

  // Set canvas size to container
  resizeCanvas()

  // Event listeners
  setupCanvasEvents()
}

// Create pattern fill for shapes
const createPatternFill = (patternType, color) => {
  if (patternType === FILL_PATTERNS.NONE.value || patternType === 'none') {
    return 'transparent'
  }

  if (patternType === FILL_PATTERNS.SOLID.value || patternType === 'solid') {
    return color
  }

  // Create pattern canvas for striped/dotted
  const patternCanvas = document.createElement('canvas')
  const ctx = patternCanvas.getContext('2d')

  if (patternType === FILL_PATTERNS.STRIPED.value || patternType === 'striped') {
    patternCanvas.width = 10
    patternCanvas.height = 10
    ctx.fillStyle = color
    ctx.fillRect(0, 0, 5, 10) // Vertical stripes
  } else if (patternType === FILL_PATTERNS.DOTTED.value || patternType === 'dotted') {
    patternCanvas.width = 10
    patternCanvas.height = 10
    ctx.fillStyle = color
    ctx.beginPath()
    ctx.arc(5, 5, 2, 0, 2 * Math.PI)
    ctx.fill()
  }

  return new Pattern({
    source: patternCanvas,
    repeat: 'repeat'
  })
}

// Start drawing shape
const startDrawingShape = (pointer) => {
  if (!pdfImageObject.value) return

  const { x, y } = pointer

  // Check if click is within PDF bounds
  const imgLeft = pdfImageObject.value.left
  const imgTop = pdfImageObject.value.top
  const imgWidth = pdfImageObject.value.width * pdfImageObject.value.scaleX
  const imgHeight = pdfImageObject.value.height * pdfImageObject.value.scaleY

  if (x < imgLeft || x > imgLeft + imgWidth || y < imgTop || y > imgTop + imgHeight) {
    console.log('Click outside PDF bounds, ignoring')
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
    lockScalingX: true,   // ✅ Locked by default (will be unlocked in SELECT mode)
    lockScalingY: true
  }

  switch (selectedShapeType.value) {
    case SHAPE_TYPES.RECTANGLE.value:
      drawingShape.value = new Rect({
        left: x,
        top: y,
        width: 0,
        height: 0,
        ...commonProps
      })
      break

    case SHAPE_TYPES.SQUARE.value:
      drawingShape.value = new Rect({
        left: x,
        top: y,
        width: 0,
        height: 0,
        ...commonProps
      })
      break

    case SHAPE_TYPES.CIRCLE.value:
      drawingShape.value = new Circle({
        left: x,
        top: y,
        radius: 0,
        originX: 'center',
        originY: 'center',
        ...commonProps
      })
      break

    case SHAPE_TYPES.TRIANGLE.value:
      drawingShape.value = new Polygon([
        { x: 0, y: 0 },
        { x: 0, y: 0 },
        { x: 0, y: 0 }
      ], {
        left: x,
        top: y,
        ...commonProps
      })
      break
  }

  if (drawingShape.value) {
    drawingShape.value.isShape = true
    drawingShape.value.pageNumber = currentPage.value
    canvas.value.add(drawingShape.value)
    isDrawingShape.value = true
    console.log('Started drawing shape:', selectedShapeType.value)
  }
}

// Update shape while drawing
const updateDrawingShape = (pointer) => {
  if (!drawingShape.value || !shapeStartPoint.value || !pdfImageObject.value) return

  const { x, y } = pointer
  const startX = shapeStartPoint.value.x
  const startY = shapeStartPoint.value.y

  // Constrain to PDF bounds
  const imgLeft = pdfImageObject.value.left
  const imgTop = pdfImageObject.value.top
  const imgWidth = pdfImageObject.value.width * pdfImageObject.value.scaleX
  const imgHeight = pdfImageObject.value.height * pdfImageObject.value.scaleY

  const constrainedX = Math.max(imgLeft, Math.min(x, imgLeft + imgWidth))
  const constrainedY = Math.max(imgTop, Math.min(y, imgTop + imgHeight))

  const width = Math.abs(constrainedX - startX)
  const height = Math.abs(constrainedY - startY)
  const left = Math.min(startX, constrainedX)
  const top = Math.min(startY, constrainedY)

  switch (selectedShapeType.value) {
    case SHAPE_TYPES.RECTANGLE.value: {
      drawingShape.value.set({
        left: left,
        top: top,
        width: width,
        height: height
      })
      break
    }

    case SHAPE_TYPES.SQUARE.value: {
      // Keep it square - use smallest dimension
      const size = Math.min(width, height)
      drawingShape.value.set({
        left: left,
        top: top,
        width: size,
        height: size
      })
      break
    }

    case SHAPE_TYPES.CIRCLE.value: {
      const radius = Math.sqrt(Math.pow(constrainedX - startX, 2) + Math.pow(constrainedY - startY, 2)) / 2
      const cX = (startX + constrainedX) / 2
      const centerY = (startY + constrainedY) / 2
      drawingShape.value.set({
        radius: radius,
        left: cX,
        top: centerY
      })
      break
    }

    case SHAPE_TYPES.TRIANGLE.value: {
      // Equilateral triangle pointing up
      // const centerX = (startX + constrainedX) / 2
      const triWidth = width
      const triHeight = height

      drawingShape.value.set({
        points: [
          { x: triWidth / 2, y: 0 },           // Top point
          { x: 0, y: triHeight },              // Bottom left
          { x: triWidth, y: triHeight }        // Bottom right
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

// Finish drawing shape

const finishDrawingShape = async () => {
  if (!drawingShape.value || !pdfImageObject.value) {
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

  const imgScaleX = pdfImageObject.value.scaleX
  const imgScaleY = pdfImageObject.value.scaleY
  const imgWidth = pdfImageObject.value.width * imgScaleX
  const imgHeight = pdfImageObject.value.height * imgScaleY

  drawingShape.value.set({
    selectable: false,
    evented: false,
    hasControls: false,
    hasBorders: false,
    lockRotation: true,
    lockScalingX: true,
    lockScalingY: true
  })

  // ✅ If temporary PDF, store shape locally
  if (isTemporaryPdf.value) {
    const tempShapeId = `temp-shape-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`

    const tempShapeData = {
      recCode: tempShapeId,
      pageNumber: currentPage.value,
      pinType: selectedShapeAnnotationType.value,
      pinColor: selectedShapeAnnotationColor.value,
      pdfCoordinates: {
        normalizedX: coordinates.x,
        normalizedY: coordinates.y,
        percentageX: coordinates.x * 100,
        percentageY: coordinates.y * 100,
        page: currentPage.value,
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
    drawingShape.value.pageNumber = currentPage.value
    drawingShape.value.shapeType = selectedShapeType.value
    drawingShape.value.shapeStyle = tempShapeData.pdfCoordinates.shapeStyle

    shapeObjects.value.set(tempShapeId, drawingShape.value)

    // Force reactivity for drawer
    shapeObjects.value = new Map(shapeObjects.value)
    await nextTick()
    await loadNoteCounts()

    showSuccess('Shape added (will be saved with PDF)')

    drawingShape.value = null
    isDrawingShape.value = false
    shapeStartPoint.value = null
    return
  }

  // ✅ Normal flow for saved PDFs (existing code)
  const shapeData = {
    nodeGalleryId: props.galleryItem.recCode,
    pageNumber: currentPage.value,
    pinType: selectedShapeAnnotationType.value,
    pinColor: selectedShapeAnnotationColor.value,
    pdfCoordinates: {
      normalizedX: coordinates.x,
      normalizedY: coordinates.y,
      percentageX: coordinates.x * 100,
      percentageY: coordinates.y * 100,
      page: currentPage.value,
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
      drawingShape.value.pageNumber = currentPage.value
      drawingShape.value.shapeType = selectedShapeType.value
      drawingShape.value.shapeStyle = shapeData.pdfCoordinates.shapeStyle

      shapeObjects.value.set(createdShape.recCode, drawingShape.value)

      // Force reactivity for drawer
      shapeObjects.value = new Map(shapeObjects.value)
      await nextTick()
      await loadNoteCounts()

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

// Calculate normalized shape coordinates
const calculateShapeCoordinates = (shape) => {
  if (!pdfImageObject.value) return null

  const imgLeft = pdfImageObject.value.left
  const imgTop = pdfImageObject.value.top
  const imgWidth = pdfImageObject.value.width * pdfImageObject.value.scaleX
  const imgHeight = pdfImageObject.value.height * pdfImageObject.value.scaleY

  const normalize = (val, max) => Math.max(0, Math.min(1, val / max))

  const bounds = shape.getBoundingRect()

  const coords = {
    x: normalize(bounds.left - imgLeft, imgWidth),
    y: normalize(bounds.top - imgTop, imgHeight),
    width: normalize(bounds.width, imgWidth),
    height: normalize(bounds.height, imgHeight)
  }

  // For circle, also store center and radius
  if (selectedShapeType.value === SHAPE_TYPES.CIRCLE.value) {
    coords.centerX = normalize(shape.left - imgLeft, imgWidth)
    coords.centerY = normalize(shape.top - imgTop, imgHeight)
    coords.radius = normalize(shape.radius * (shape.scaleX || 1), imgWidth)
  }

  // For triangle, store normalized points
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

  // Canvas mouse down
  canvas.value.on('mouse:down', (event) => {
    if (interactionMode.value === 'pin' && !event.target) {
      const pointer = canvas.value.getPointer(event.e)
      createPinAt(pointer.x, pointer.y)
    }
    // NEW: Shape drawing
    else if (interactionMode.value === 'shape' && !event.target) {
      const pointer = canvas.value.getPointer(event.e)
      startDrawingShape(pointer)
    }
    else if (interactionMode.value === 'pan' && !event.target) {
      isImagePanning = true
      const pointer = canvas.value.getPointer(event.e)
      lastPosX = pointer.x
      lastPosY = pointer.y
      canvas.value.defaultCursor = 'grabbing'
    }
    /* else if (interactionMode.value === 'select' && event.target && event.target.isPin) {
      // Handle pin selection (existing code)
      const now = Date.now()
      if (event.target.lastClickTime && (now - event.target.lastClickTime) < 300) {
        console.log('Double click detected on pin:', event.target.pinId)
        editPinOrShape(event.target)
        event.target.lastClickTime = null
      } else {
        event.target.lastClickTime = now
        console.log('Single click on pin, waiting for double click...')
      }
    } */
  })

  // Canvas mouse move
  canvas.value.on('mouse:move', (event) => {
    // Existing pan logic
    if (isImagePanning && interactionMode.value === 'pan' && pdfImageObject.value) {
      const pointer = canvas.value.getPointer(event.e)
      const deltaX = pointer.x - lastPosX
      const deltaY = pointer.y - lastPosY

      pdfImageObject.value.set({
        left: pdfImageObject.value.left + deltaX,
        top: pdfImageObject.value.top + deltaY
      })

      repositionPins()

      lastPosX = pointer.x
      lastPosY = pointer.y
      canvas.value.requestRenderAll()
    }

    // NEW: Shape drawing
    if (isDrawingShape.value && interactionMode.value === 'shape') {
      const pointer = canvas.value.getPointer(event.e)
      updateDrawingShape(pointer)
    }
  })

  // Canvas mouse up
  canvas.value.on('mouse:up', async (event) => {
    // Existing pan logic
    if (isImagePanning) {
      isImagePanning = false
      canvas.value.defaultCursor = interactionMode.value === 'pan' ? 'grab' : 'default'
      updateAllPinCoords()
      updateAllShapeCoords()
    }

    // NEW: Shape drawing
    if (isDrawingShape.value && interactionMode.value === 'shape') {
      const pointer = canvas.value.getPointer(event.e)
      await finishDrawingShape(pointer)
    }
  })

  // Pin selection
  canvas.value.on('selection:created', onSelectionChange)
  canvas.value.on('selection:updated', onSelectionChange)
  canvas.value.on('selection:cleared', () => {
    console.log('Selection cleared')
    selectedPinsCount.value = 0
    selectedPinForNotes.value = null
    selectedObjectNoteCount.value = 0
    canvas.value.requestRenderAll()
  })

  // Pin double-click for editing
  /* canvas.value.on('mouse:dblclick', (event) => {
    console.log('Double click event:', event)
    console.log('Event target:', event.target)

    // In Fabric.js, the clicked object might be in event.target or event.e.target
    const fabricObject = event.target

    if (fabricObject && fabricObject.isPin) {
      console.log('Double clicked on pin:', fabricObject.pinId)
      editPin(fabricObject)
    } else {
      console.log('Double click but no pin target found')
    }
  }) */
  canvas.value.on('selection:created', (event) => {
    console.log('Selection created:', event)
    if (event.selected && event.selected.length === 1) {
      const obj = event.selected[0]
      if (obj.isPin) {
        console.log('Pin selected:', obj.pinId)
        // Show info about the pin, but don't open modal yet
      }
    }
  })

  // Pin movement (only in select mode)
  canvas.value.on('object:modified', (event) => {
    if (event.target && event.target.isPin && interactionMode.value === 'select') {
      updatePinPosition(event.target)
    }
    else if (event.target && event.target.isShape && interactionMode.value === 'select') {
      updateShapePosition(event.target)
    }
  })

  // Zoom with mouse wheel (works in all modes)
  canvas.value.on('mouse:wheel', (opt) => {
    if (!opt.e.ctrlKey && !opt.e.metaKey) return

    const delta = opt.e.deltaY
    let newScale = pdfImageObject.value.scaleX
    newScale *= 0.999 ** delta

    if (newScale > 5) newScale = 5
    if (newScale < 0.1) newScale = 0.1

    // Get pointer position relative to image center
    const pointer = canvas.value.getPointer(opt.e)
    const imageCenterX = pdfImageObject.value.left + (pdfImageObject.value.width * pdfImageObject.value.scaleX) / 2
    const imageCenterY = pdfImageObject.value.top + (pdfImageObject.value.height * pdfImageObject.value.scaleY) / 2

    // Calculate offset from center
    // eslint-disable-next-line no-unused-vars
    const offsetX = pointer.x - imageCenterX
    // eslint-disable-next-line no-unused-vars
    const offsetY = pointer.y - imageCenterY

    // Scale the image
    pdfImageObject.value.set({
      scaleX: newScale,
      scaleY: newScale
    })

    // Adjust position to zoom towards pointer
    const newImageCenterX = pdfImageObject.value.left + (pdfImageObject.value.width * newScale) / 2
    const newImageCenterY = pdfImageObject.value.top + (pdfImageObject.value.height * newScale) / 2

    pdfImageObject.value.set({
      left: pdfImageObject.value.left - (newImageCenterX - imageCenterX),
      top: pdfImageObject.value.top - (newImageCenterY - imageCenterY)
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

// Helper function to update all pin coordinates
const updateAllPinCoords = () => {
  if (!canvas.value) return

  canvas.value.forEachObject(obj => {
    if (obj.isPin) {
      obj.setCoords()
    }
  })
}

// Update all shape coordinates
const updateAllShapeCoords = () => {
  if (!canvas.value) return

  canvas.value.forEachObject(obj => {
    if (obj.isShape) {
      obj.setCoords()
    }
  })
}

const resizeCanvas = () => {
  if (!canvas.value || !canvasContainer.value) return

  const container = canvasContainer.value
  const newWidth = container.clientWidth
  const newHeight = container.clientHeight

  console.log('Resizing canvas to:', newWidth, 'x', newHeight)

  canvas.value.setDimensions({
    width: newWidth,
    height: newHeight
  })

  // Re-fit after resize if image is loaded
  if (pdfImageObject.value) {
    setTimeout(() => {
      fitToViewportWithDebug()
    }, 100)
  }
}

// Edit existing note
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

// Delete note with confirmation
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

const loadPdfPage = async () => {
  if (!canvas.value) {
    console.error('Canvas not available')
    return
  }

  loading.value = true
  errorMessage.value = ''

  try {
    clearCanvas()

    const imageUrl = currentPageImageUrl.value

    const imgElement = await loadImageWithDebug(imageUrl)

    const fabricImage = new FabricImage(imgElement, {
      selectable: false,
      evented: false,
      lockMovementX: true,
      lockMovementY: true,
      left: 0,
      top: 0
    })

    canvas.value.add(fabricImage)
    pdfImageObject.value = fabricImage
    canvas.value.requestRenderAll()

    // Only load existing pins/shapes for non-temporary PDFs
    if (!isTemporaryPdf.value) {
      await loadPagePins()
    } else {
      // For temporary PDFs, restore temp pins and shapes for current page
      await restoreTempAnnotationsForPage()
    }

    setTimeout(() => {
      fitToViewportWithDebug()
    }, 100)

  } catch (error) {
    console.error('Error loading PDF page:', error)
    errorMessage.value = 'Failed to load PDF page'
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
  if (!canvas.value || !pdfImageObject.value) {
    console.error('Canvas or PDF image not available for fitToViewport')
    return
  }

  console.log('Fitting to viewport...')

  const canvasWidth = canvas.value.getWidth()
  const canvasHeight = canvas.value.getHeight()
  const imgWidth = pdfImageObject.value.width
  const imgHeight = pdfImageObject.value.height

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

  pdfImageObject.value.set({
    left: 0,
    top: 0,
    scaleX: 1,
    scaleY: 1
  })

  const scaledWidth = imgWidth * scale
  const scaledHeight = imgHeight * scale
  const centerX = (canvasWidth - scaledWidth) / 2
  const centerY = (canvasHeight - scaledHeight) / 2

  pdfImageObject.value.set({
    left: centerX,
    top: centerY,
    scaleX: scale,
    scaleY: scale
  })

  currentZoom.value = scale

  // Reposition pins after image moves
  repositionPins()
  updateAllPinCoords()
  updateAllShapeCoords()

  canvas.value.requestRenderAll()
}


// eslint-disable-next-line no-unused-vars
const loadImage = (url) => {
  return new Promise((resolve, reject) => {
    const img = new Image()
    img.crossOrigin = 'anonymous'
    img.onload = () => resolve(img)
    img.onerror = () => reject(new Error('Failed to load image'))
    img.src = url
  })
}

const clearCanvas = () => {
  if (!canvas.value) return

  canvas.value.clear()
  pinObjects.value.clear()
  shapeObjects.value.clear() // NEW: Clear shapes
  pdfImageObject.value = null
}

const loadPagePins = async () => {
  try {
    // ✅ Skip loading pins for temporary PDFs
    if (props.galleryItem.recCode?.startsWith('temp-pdf-')) {
      console.log('Skipping pin load for temporary PDF')
      return
    }

    pdfPinStore.setCurrentGallery(props.galleryItem.recCode)
    await pdfPinStore.loadPinsByPage(props.galleryItem.recCode, currentPage.value)

    const items = pdfPinStore.currentPagePins

    console.log(`Loading ${items.length} items for page ${currentPage.value}`)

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

const restoreTempAnnotationsForPage = async () => {
  console.log(`Restoring temp annotations for page ${currentPage.value}`)

  // Restore temp pins for current page
  const pagePins = tempPinsData.value.filter(pin => pin.pageNumber === currentPage.value)
  console.log(`Found ${pagePins.length} temp pins for page ${currentPage.value}`)

  pagePins.forEach(pinData => {
    createPinObject(pinData)
  })

  // Restore temp shapes for current page
  const pageShapes = tempShapesData.value.filter(shape => shape.pageNumber === currentPage.value)
  console.log(`Found ${pageShapes.length} temp shapes for page ${currentPage.value}`)

  pageShapes.forEach(shapeData => {
    createShapeObject(shapeData)
  })

  await nextTick()
  updateAllPinCoords()
  updateAllShapeCoords()

  // Force reactivity for drawer
  pinObjects.value = new Map(pinObjects.value)
  shapeObjects.value = new Map(shapeObjects.value)
  await nextTick()
  await loadNoteCounts()

  console.log(`Restored ${pagePins.length} pins and ${pageShapes.length} shapes for page ${currentPage.value}`)
}

// Debug version of calculateCoordinateSystems
const calculateCoordinateSystems = (canvasX, canvasY) => {
  if (!pdfImageObject.value) return null

  console.log('=== CALCULATING COORDINATES ===')
  console.log('Canvas click position:', canvasX, canvasY)

  const imgLeft = pdfImageObject.value.left
  const imgTop = pdfImageObject.value.top
  const imgWidth = pdfImageObject.value.width
  const imgHeight = pdfImageObject.value.height
  const imgScaleX = pdfImageObject.value.scaleX
  const imgScaleY = pdfImageObject.value.scaleY

  console.log('Image position:', imgLeft, imgTop)
  console.log('Image original size:', imgWidth, 'x', imgHeight)
  console.log('Image scale:', imgScaleX, imgScaleY)
  console.log('Image current size:', imgWidth * imgScaleX, 'x', imgHeight * imgScaleY)

  // Calculate position relative to image origin
  const relativeX = canvasX - imgLeft
  const relativeY = canvasY - imgTop

  console.log('Relative to image origin:', relativeX, relativeY)

  // Convert to normalized coordinates (0-1 range) based on SCALED size
  const currentImgWidth = imgWidth * imgScaleX
  const currentImgHeight = imgHeight * imgScaleY

  const normalizedX = relativeX / currentImgWidth
  const normalizedY = relativeY / currentImgHeight

  console.log('Normalized coordinates:', normalizedX, normalizedY)

  // Calculate percentages
  const percentageX = normalizedX * 100
  const percentageY = normalizedY * 100

  const result = {
    canvasX: canvasX,
    canvasY: canvasY,
    normalizedX: normalizedX,
    normalizedY: normalizedY,
    percentageX: percentageX,
    percentageY: percentageY,
    page: currentPage.value,
    imageWidth: Math.round(currentImgWidth),
    imageHeight: Math.round(currentImgHeight),
    zoomLevel: imgScaleX
  }

  console.log('Final coordinates:', result)
  console.log('=== END CALCULATION ===')

  return result
}

// Debug version of createPinObject
const createPinObject = (pinData) => {
  if (!canvas.value || !pdfImageObject.value) return

  console.log('=== CREATING PIN ===')
  console.log('Pin data coordinates:', pinData.pdfCoordinates)

  const imgLeft = pdfImageObject.value.left
  const imgTop = pdfImageObject.value.top
  const imgWidth = pdfImageObject.value.width
  const imgHeight = pdfImageObject.value.height
  const imgScaleX = pdfImageObject.value.scaleX
  const imgScaleY = pdfImageObject.value.scaleY

  console.log('Current image state:')
  console.log('  Position:', imgLeft, imgTop)
  console.log('  Original size:', imgWidth, 'x', imgHeight)
  console.log('  Scale:', imgScaleX, imgScaleY)
  console.log('  Current size:', imgWidth * imgScaleX, 'x', imgHeight * imgScaleY)

  // Calculate pin position using current image dimensions
  const currentImgWidth = imgWidth * imgScaleX
  const currentImgHeight = imgHeight * imgScaleY

  const pinX = imgLeft + (pinData.pdfCoordinates.normalizedX * currentImgWidth)
  const pinY = imgTop + (pinData.pdfCoordinates.normalizedY * currentImgHeight)

  console.log('Calculated pin position:', pinX, pinY)

  // Create pin circle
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

  // Create pin number text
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

  // Group pin and text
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

  // Add custom properties
  pinGroup.isPin = true
  pinGroup.pinId = pinData.recCode
  pinGroup.pinData = pinData

  // Store normalized coordinates for repositioning
  pinGroup.normalizedX = pinData.pdfCoordinates.normalizedX
  pinGroup.normalizedY = pinData.pdfCoordinates.normalizedY

  // ✅ NEW: Set page number and pin properties for composable
  pinGroup.pageNumber = pinData.pageNumber || currentPage.value
  pinGroup.pinType = pinData.pinType
  pinGroup.pinColor = pinData.pinColor

  // IMPORTANT: Make sure selectable properties are set correctly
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

// Create shape object from saved data
const createShapeObject = (shapeData) => {
  if (!canvas.value || !pdfImageObject.value) return

  console.log('=== CREATING SHAPE ===')
  console.log('Shape data:', shapeData)

  const imgLeft = pdfImageObject.value.left
  const imgTop = pdfImageObject.value.top
  const imgWidth = pdfImageObject.value.width
  const imgHeight = pdfImageObject.value.height
  const imgScaleX = pdfImageObject.value.scaleX
  const imgScaleY = pdfImageObject.value.scaleY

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

  // ✅ Use originalWidth/Height if available, otherwise fall back to width/height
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
    fabricShape.pageNumber = shapeData.pageNumber

    fabricShape.normalizedCoords = shapeCoords
    fabricShape.shapeType = shapeType
    fabricShape.shapeStyle = shapeStyle

    // ✅ CRITICAL FIX: Apply transforms then normalize
    if (coords.scaleX && coords.scaleX !== 1) {
      fabricShape.scaleX = coords.scaleX
    }
    if (coords.scaleY && coords.scaleY !== 1) {
      fabricShape.scaleY = coords.scaleY
    }

    if (coords.rotation) {
      fabricShape.rotate(coords.rotation)
    }

    // ✅ ADD: Force recalculation of control matrix
    fabricShape.setCoords()

    // ✅ ADD: If scale was applied, normalize the object
    /* if ((coords.scaleX && coords.scaleX !== 1) || (coords.scaleY && coords.scaleY !== 1)) {
      // Get current dimensions
      const currentWidth = fabricShape.width * fabricShape.scaleX
      const currentHeight = fabricShape.height * fabricShape.scaleY

      // Reset to normalized form for circles
      if (fabricShape.type === 'circle') {
        const currentRadius = fabricShape.radius * fabricShape.scaleX
        fabricShape.set({
          radius: currentRadius,
          scaleX: 1,
          scaleY: 1
        })
      } else {
        // For rectangles/squares/triangles - normalize width/height
        fabricShape.set({
          width: currentWidth,
          height: currentHeight,
          scaleX: 1,
          scaleY: 1
        })
      }

      fabricShape.setCoords()
    } */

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
// Debug version of repositionPins
const repositionPins = () => {
  if (!pdfImageObject.value) return

  console.log('=== REPOSITIONING PINS ===')

  const imgLeft = pdfImageObject.value.left
  const imgTop = pdfImageObject.value.top
  const imgWidth = pdfImageObject.value.width
  const imgHeight = pdfImageObject.value.height
  const imgScaleX = pdfImageObject.value.scaleX
  const imgScaleY = pdfImageObject.value.scaleY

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

      pinGroup.set({
        left: newX,
        top: newY
      })
    }
  })

  console.log('=== END REPOSITIONING ===')
  repositionShapes()
  canvas.value.requestRenderAll()
}

// Reposition shapes when PDF moves/zooms
const repositionShapes = () => {
  if (!pdfImageObject.value) return

  console.log('=== REPOSITIONING SHAPES ===')

  const imgLeft = pdfImageObject.value.left
  const imgTop = pdfImageObject.value.top
  const imgWidth = pdfImageObject.value.width
  const imgHeight = pdfImageObject.value.height
  const imgScaleX = pdfImageObject.value.scaleX
  const imgScaleY = pdfImageObject.value.scaleY

  const currentImgWidth = imgWidth * imgScaleX
  const currentImgHeight = imgHeight * imgScaleY

  const denormalize = (val, max) => val * max

  shapeObjects.value.forEach((shapeObj, shapeId) => {
    if (!shapeObj.normalizedCoords) return

    const coords = shapeObj.normalizedCoords
    const shapeType = shapeObj.shapeType

    console.log(`Repositioning shape ${shapeId} (${shapeType})`)

    // ✅ Store current scale and rotation to preserve them
    const currentScaleX = shapeObj.scaleX
    const currentScaleY = shapeObj.scaleY
    const currentAngle = shapeObj.angle

    switch (shapeType) {
      case SHAPE_TYPES.RECTANGLE.value:
      case SHAPE_TYPES.SQUARE.value: {
        // Use original dimensions if available, otherwise use stored width/height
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
          scaleX: currentScaleX,  // ✅ PRESERVE user scale
          scaleY: currentScaleY,  // ✅ PRESERVE user scale
          angle: currentAngle     // ✅ PRESERVE rotation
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
          scaleX: currentScaleX,  // ✅ PRESERVE user scale
          scaleY: currentScaleY,  // ✅ PRESERVE user scale
          angle: currentAngle     // ✅ PRESERVE rotation
        })
        break
      }

      case SHAPE_TYPES.TRIANGLE.value: {
        if (!coords.points || coords.points.length !== 3) return

        // Denormalize triangle points
        const points = coords.points.map(pt => ({
          x: denormalize(pt.x, currentImgWidth),
          y: denormalize(pt.y, currentImgHeight)
        }))

        // Calculate bounds
        const minX = Math.min(...points.map(p => p.x))
        const minY = Math.min(...points.map(p => p.y))

        // Adjust points relative to top-left corner
        const adjustedPoints = points.map(pt => ({
          x: pt.x - minX,
          y: pt.y - minY
        }))

        shapeObj.set({
          points: adjustedPoints,
          left: imgLeft + minX,
          top: imgTop + minY,
          scaleX: currentScaleX,  // ✅ PRESERVE user scale
          scaleY: currentScaleY,  // ✅ PRESERVE user scale
          angle: currentAngle     // ✅ PRESERVE rotation
        })
        break
      }
    }

    shapeObj.setCoords()
  })

  console.log('=== END REPOSITIONING SHAPES ===')
  canvas.value.requestRenderAll()
}

// Helper function to get pin color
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

  // ✅ If temporary PDF, store locally
  if (isTemporaryPdf.value) {
    const tempPinId = `temp-pin-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`

    const tempPinData = {
      recCode: tempPinId,
      displayOrder: tempPinsData.value.length + 1,
      pdfCoordinates: coordinates,
      pinColor: selectedPinColor.value,
      pinType: selectedPinType.value,
      noteText: '-',
      pageNumber: currentPage.value,
      isTemporary: true
    }

    tempPinsData.value.push(tempPinData)
    createPinObject(tempPinData)
    pinObjects.value = new Map(pinObjects.value)
    await nextTick()
    await loadNoteCounts()

    // After loadNoteCounts() in createPin or restoreTempAnnotationsForPage
    console.log('pinObjects size:', pinObjects.value.size)
    console.log('annotationsList:', annotationsList.value)
    annotationsList.value.forEach(a => {
      console.log('Annotation:', a.id, 'type:', a.type)
    })
    showSuccess('Pin added (will be saved with PDF)')
    return
  }

  // ✅ Normal flow for saved PDFs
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
      // Force reactivity for drawer
      pinObjects.value = new Map(pinObjects.value)
      await nextTick()
      await loadNoteCounts()

      showSuccess('Pin created successfully')
    }
  } catch (error) {
    console.error('Error creating pin:', error)
    showError('Failed to create pin')
  }
}

const savePdfWithPinsAndShapes = async () => {
  if (!isTemporaryPdf.value) {
    showError('This PDF is already saved')
    return
  }

  if (tempPinsData.value.length === 0 && tempShapesData.value.length === 0) {
    showError('Please add at least one pin or shape before saving')
    return
  }

  try {
    loading.value = true

    // To set the current node id
    if (props.galleryItem.nodeId) {
      galleryStore.setCurrentNode(props.galleryItem.nodeId)
    }

    // Step 1: Upload PDF file
    const uploadData = {
      nodeId: props.galleryItem.nodeId,
      mediaCategory: GALLERY_CATEGORIES.PROGRESS,
      isPublic: true,
      sortOrder: 0,
      caption: 'PDF with annotations',
      metadata: {
        pinCount: tempPinsData.value.length,
        shapeCount: tempShapesData.value.length,
        noteCount: tempNotesData.value.length
      }
    }

    const uploadResult = await galleryStore.uploadSingleFile(
      props.galleryItem.file,
      uploadData
    )
    const pdfRecCode = uploadResult.results[0].recCode

    if (pdfRecCode) {
      pdfPinStore.setCurrentGallery(pdfRecCode)
    } else {
      throw new Error('Uploaded pdf missing recCode')
    }

    // Step 2: Create all pins with new galleryId and track ID mapping
    const pinIdMapping = {} // Map temp pin ID to real pin ID
    let successfulPins = 0

    for (const tempPin of tempPinsData.value) {
      try {
        const pinData = {
          nodeGalleryId: pdfRecCode,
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

    // Step 3: Create all shapes with new galleryId and track ID mapping
    const shapeIdMapping = {} // Map temp shape ID to real shape ID
    let successfulShapes = 0

    for (const tempShape of tempShapesData.value) {
      try {
        const shapeData = {
          nodeGalleryId: pdfRecCode,
          pageNumber: tempShape.pageNumber,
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
          nodeGalleryId: pdfRecCode,
          flagId: realFlagId,
          userId: tempNote.userId
        })

        await noteService.createNote(apiNoteData)
        successfulNotes++
      } catch (error) {
        console.error('Failed to create note:', error)
      }
    }

    // Step 5: Cleanup temp file
    try {
      await api.delete(`${API_ENDPOINTS.GALLERY.BASE}/temp-upload/${props.galleryItem.tempFileName}`)
    } catch (error) {
      console.error('Temp file cleanup error:', error)
    }

    showSuccess(`PDF saved with ${successfulPins} pins, ${successfulShapes} shapes, and ${successfulNotes} notes`)

    // Refresh gallery
    await galleryStore.refreshGallery()

    emit('pdf-saved')

  } catch (error) {
    console.error('Error saving PDF:', error)
    showError('Failed to save PDF: ' + (error.message || 'Unknown error'))
  } finally {
    loading.value = false
  }
}

// eslint-disable-next-line no-unused-vars
const handleCloseViewer = async () => {
  // Cleanup temp file if closing without saving
  if (isTemporaryPdf.value && props.galleryItem.tempFileName) {
    try {
      await api.delete(`${API_ENDPOINTS.GALLERY.BASE}/temp-upload/${props.galleryItem.tempFileName}`)
    } catch (error) {
      console.error('Error cleaning up temp file:', error)
    }
  }

  emit('close')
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

// Load notes for a pin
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
  // TODO: Integrate with your notification system (Quasar Notify)
  // Example: Notify.create({ type: 'positive', message })
}

const showError = (message) => {
  console.error('ERROR:', message)
  errorMessage.value = message
  // TODO: Integrate with your notification system
  // Example: Notify.create({ type: 'negative', message })
}

// eslint-disable-next-line no-unused-vars
const editPinOrShape = async (object) => {
  // Determine if it's a pin or shape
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

  // Load existing notes for this pin or shape
  const objectId = isPin ? object.pinId : object.shapeId
  await loadPinNotes(objectId)
}

const updatePinPosition = async (pinObject) => {
  try {
    const coordinates = calculateCoordinateSystems(pinObject.left, pinObject.top)
    if (!coordinates) return

    // ✅ Check if it's a temporary pin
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

    // ✅ Only call API for saved pins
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
    if (!pdfImageObject.value) return

    const imgLeft = pdfImageObject.value.left
    const imgTop = pdfImageObject.value.top
    const imgWidth = pdfImageObject.value.width * pdfImageObject.value.scaleX
    const imgHeight = pdfImageObject.value.height * pdfImageObject.value.scaleY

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

    // ✅ Check if it's a temporary shape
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

    // ✅ Only call API for saved shapes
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

// eslint-disable-next-line no-unused-vars
const deleteSelectedPins = async () => {
  const selected = canvas.value.getActiveObjects()
  if (selected.length === 0) return

  try {
    for (const obj of selected) {
      if (obj.isPin) {
        // ✅ If temporary, just remove from local arrays
        if (isTemporaryPdf.value || obj.pinId.startsWith('temp-pin-')) {
          tempPinsData.value = tempPinsData.value.filter(p => p.recCode !== obj.pinId)
          canvas.value.remove(obj)
          pinObjects.value.delete(obj.pinId)
        } else {
          // Delete from backend
          await pdfPinStore.deletePin(obj.pinId)
          canvas.value.remove(obj)
          pinObjects.value.delete(obj.pinId)
        }
      } else if (obj.isShape) {
        // ✅ If temporary, just remove from local arrays
        if (isTemporaryPdf.value || obj.shapeId.startsWith('temp-shape-')) {
          tempShapesData.value = tempShapesData.value.filter(s => s.recCode !== obj.shapeId)
          canvas.value.remove(obj)
          shapeObjects.value.delete(obj.shapeId)
        } else {
          // Delete from backend
          await pdfPinStore.deletePin(obj.shapeId)
          canvas.value.remove(obj)
          shapeObjects.value.delete(obj.shapeId)
        }
      }
    }
    canvas.value.discardActiveObject()

    // Force reactivity for drawer
    pinObjects.value = new Map(pinObjects.value)
    shapeObjects.value = new Map(shapeObjects.value)
    await nextTick()
    await loadNoteCounts()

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
  console.log(canvas.value.getActiveObject())

  // Update the selected count (pins + shapes)
  selectedPinsCount.value = pinCount + shapeCount

  if (pinCount === 1 && shapeCount === 0 && activeObjects[0].isPin) {
    selectedPinForNotes.value = activeObjects[0]
    console.log('Selected pin for notes:', selectedPinForNotes.value.pinId)
    // Load note count for this pin
    await loadNoteCount(selectedPinForNotes.value.pinId)
  } else if (shapeCount === 1 && pinCount === 0 && activeObjects[0].isShape) {
    selectedPinForNotes.value = activeObjects[0]
    console.log('Selected shape for notes:', selectedPinForNotes.value.shapeId)
    // Load note count for this shape
    await loadNoteCount(selectedPinForNotes.value.shapeId)
  } else {
    selectedPinForNotes.value = null
    selectedObjectNoteCount.value = 0
  }

  canvas.value.requestRenderAll()
}

// Load note count for a pin or shape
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

  // Clear selections when changing modes
  canvas.value.discardActiveObject()

  // Configure canvas based on mode
  switch (mode) {
    case 'pan':
      canvas.value.selection = false
      canvas.value.defaultCursor = 'grab'
      canvas.value.moveCursor = 'grabbing'
      canvas.value.allowTouchScrolling = true

      // Disable all object selection/interaction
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

      // Enable pin and shape selection and movement
      canvas.value.forEachObject(obj => {
        if (obj.isPin) {
          obj.selectable = true
          obj.evented = true
          obj.hasControls = false // Don't show resize/rotate controls for pins
          obj.hasBorders = true
          obj.lockScalingX = false
          obj.lockScalingY = false
          obj.lockRotation = false
          obj.setCoords()
        } else if (obj.isShape) {
          // Shapes can be selected, moved, and resized
          obj.selectable = true
          obj.evented = true
          obj.hasControls = true // Show resize controls for shapes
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
            controls: Object.keys(obj.controls || {})  // Show which controls exist
          })

        } else {
          // PDF image should not be selectable
          obj.selectable = false
          obj.evented = false
        }
      })
      break

    case 'pin':
      canvas.value.selection = false
      canvas.value.defaultCursor = 'crosshair'
      canvas.value.allowTouchScrolling = false

      // Disable all object selection/interaction
      canvas.value.forEachObject(obj => {
        obj.selectable = false
        obj.evented = false
      })
      break

    case 'shape':
      canvas.value.selection = false
      canvas.value.defaultCursor = 'crosshair'
      canvas.value.allowTouchScrolling = false

      // Disable all object selection/interaction
      canvas.value.forEachObject(obj => {
        obj.selectable = false
        obj.evented = false
      })
      break
  }

  canvas.value.requestRenderAll()
}

// Zoom controls
const zoomIn = () => {
  if (!canvas.value || !pdfImageObject.value) return

  const currentScale = pdfImageObject.value.scaleX
  const newScale = Math.min(currentScale * 1.25, 5)

  pdfImageObject.value.set({
    scaleX: newScale,
    scaleY: newScale
  })

  currentZoom.value = newScale
  repositionPins() // Reposition pins after zoom
  updateAllPinCoords()
  updateAllShapeCoords()
  canvas.value.requestRenderAll()
}

const zoomOut = () => {
  if (!canvas.value || !pdfImageObject.value) return

  const currentScale = pdfImageObject.value.scaleX
  const newScale = Math.max(currentScale / 1.25, 0.1)

  pdfImageObject.value.set({
    scaleX: newScale,
    scaleY: newScale
  })

  currentZoom.value = newScale
  repositionPins() // Reposition pins after zoom
  updateAllPinCoords
  updateAllShapeCoords()
  canvas.value.requestRenderAll()
}

// eslint-disable-next-line no-unused-vars
const resetZoom = () => {
  if (!canvas.value || !pdfImageObject.value) return

  // Reset to original size and center
  const canvasWidth = canvas.value.getWidth()
  const canvasHeight = canvas.value.getHeight()
  const imgWidth = pdfImageObject.value.width
  const imgHeight = pdfImageObject.value.height

  pdfImageObject.value.set({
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



// eslint-disable-next-line no-unused-vars
const fitToViewport = () => {
  if (!canvas.value || !pdfImageObject.value) return

  const canvasWidth = canvas.value.getWidth()
  const canvasHeight = canvas.value.getHeight()

  // Get the actual image dimensions (not scaled)
  const imgWidth = pdfImageObject.value.width
  const imgHeight = pdfImageObject.value.height

  // Calculate scale to fit with padding
  const padding = 40 // 20px padding on each side
  const availableWidth = canvasWidth - padding
  const availableHeight = canvasHeight - padding

  const scaleX = availableWidth / imgWidth
  const scaleY = availableHeight / imgHeight
  const scale = Math.min(scaleX, scaleY, 1) // Don't scale up beyond 100%

  // Apply zoom
  canvas.value.setZoom(scale)
  currentZoom.value = scale

  // Center the image in the canvas
  const scaledWidth = imgWidth * scale
  const scaledHeight = imgHeight * scale

  const centerX = canvasWidth / 2
  const centerY = canvasHeight / 2

  canvas.value.absolutePan({
    x: centerX - (scaledWidth / 2),
    y: centerY - (scaledHeight / 2)
  })
  updateAllPinCoords()
  updateAllShapeCoords()
  canvas.value.requestRenderAll()
}

// Page navigation
const previousPage = async () => {
  if (currentPage.value > 1) {
    currentPage.value--
    await loadPdfPage()
  }
}

const nextPage = async () => {
  if (currentPage.value < totalPages.value) {
    currentPage.value++
    await loadPdfPage()
  }
}

const retryLoad = () => {
  errorMessage.value = ''
  loadPdfPage()
}

const loadSelectableNodes = async () => {
  try {
    // ✅ Skip loading selectable nodes for temporary PDFs
    if (props.galleryItem.recCode?.startsWith('temp-pdf-')) {
      console.log('Skipping selectable nodes for temporary PDF')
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
  // ✅ ADD THESE DEBUG LOGS
  console.log('🔍 Container heights:')
  console.log('canvasContainer:', canvasContainer.value?.clientHeight)
  console.log('canvas dimensions:', canvas.value?.getWidth(), canvas.value?.getHeight())
  console.log('Parent chain:')
  let el = canvasContainer.value?.parentElement
  let depth = 0
  while (el && depth < 5) {
    console.log(`  Level ${depth}:`, el.className, el.clientHeight, el.style.height)
    el = el.parentElement
    depth++
  }

  if (props.galleryItem) {
    // For temporary PDFs, we need to get PDF info from temp location
    if (isTemporaryPdf.value) {
      // For now, assume single page or get page count from backend
      // totalPages.value = props.galleryItem.totalPages || 1
      const response = await fetch(`${API_BASE_URL}${API_ENDPOINTS.GALLERY.TEMP_PDF_INFO(props.galleryItem.tempFileName)}`)
      const pdfInfo = await response.json()
      totalPages.value = pdfInfo.totalPages
      await loadPdfPage()
    } else {
      // Load PDF info for permanent PDFs
      try {
        // const response = await fetch(`${API_BASE_URL}${API_ENDPOINTS.GALLERY.BY_ID(props.galleryItem.recCode)}/pdf/info`)
        const response = await fetch(`${API_BASE_URL}${API_ENDPOINTS.GALLERY.PDF_INFO(props.galleryItem.recCode)}`)
        const pdfInfo = await response.json()
        totalPages.value = pdfInfo.totalPages

        // Load selectable nodes
        await loadSelectableNodes()

        // Load first page
        await loadPdfPage()
      } catch (error) {
        console.error('Error loading PDF info:', error)
        errorMessage.value = 'Failed to load PDF information'
      }
    }
  }

  // Handle window resize
  window.addEventListener('resize', resizeCanvas)
  // Setup annotations drawer
  setupSelectionSync()
  await loadNoteCounts()
})

onUnmounted(() => {
  if (canvas.value) {
    canvas.value.dispose()
  }
  window.removeEventListener('resize', resizeCanvas)
})

// Watchers
watch(() => props.galleryItem, async (newItem) => {
  if (newItem) {
    currentPage.value = 1
    await loadSelectableNodes()
    await loadPdfPage()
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
.fabric-pdf-viewer {
  height: 100vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.top-bar {
  flex-shrink: 0;
  min-height: 56px;
  padding: 8px 16px;
  background: $grey-9;
  color: white;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  z-index: 100;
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

.zoom-controls-bar {
  display: flex;
  align-items: center;
  gap: 4px;
}

.zoom-percentage {
  min-width: 50px;
  font-size: 12px;
  color: white;
  text-align: center;
}

.controls-bar {
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.canvas-container {
  flex: 1;
  position: relative;
  overflow: hidden;
  background: $grey-2;
  min-height: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: margin-left 0.3s ease;
}

.pdf-canvas {
  display: block;
  width: 100%;
  height: 100%;
}

.pdf-canvas.canvas-interactive {
  pointer-events: auto;
}

/* Fabric.js canvas layers */
:deep(.upper-canvas) {
  z-index: 10 !important;
  pointer-events: auto !important;
}

:deep(.lower-canvas) {
  pointer-events: none !important;
}

/* Overlay Controls */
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
  .controls-bar {
    .row {
      flex-wrap: wrap;
      gap: 4px;
    }
  }

  .action-buttons-overlay,
  .save-button-overlay {
    top: 8px;
    right: 8px;
  }
}

/* Dark Mode Support */
body.body--dark {
  .fabric-pdf-viewer {
    background: $dark;
  }

  .top-bar {
    background: $dark-page !important;
    color: white;
  }

  .canvas-container {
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

  .new-note-section {
    .q-card {
      background: $dark-page;
    }
  }
}
/* Content with drawer wrapper */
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
  min-height: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: margin-left 0.3s ease;
}

/* Dark mode for drawer wrapper */
body.body--dark {
  .content-with-drawer {
    background: $dark;
  }
}
</style>
