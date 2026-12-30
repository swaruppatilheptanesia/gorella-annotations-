<!-- src/components/pdf/PdfViewer.vue -->
<template>
  <div class="pdf-viewer-container">
    <!-- PDF Viewer Controls -->
    <div class="pdf-controls q-pa-md bg-grey-1">
      <div class="row items-center q-gutter-md">
        <!-- Page Navigation -->
        <div class="row items-center q-gutter-sm">
          <q-btn
            dense
            flat
            icon="keyboard_arrow_left"
            @click="previousPage"
            :disable="currentPage <= 1"
          />
          <span class="text-body2">
            Page {{ currentPage }} of {{ totalPages }}
          </span>
          <q-btn
            dense
            flat
            icon="keyboard_arrow_right"
            @click="nextPage"
            :disable="currentPage >= totalPages"
          />
        </div>

        <!-- Zoom Controls -->
        <div class="row items-center q-gutter-sm">
          <q-btn
            dense
            flat
            icon="zoom_out"
            @click="zoomOut"
            :disable="scale <= PDF_VIEWER.MIN_SCALE"
          />
          <span class="text-body2 min-width-60 text-center">
            {{ Math.round(scale * 100) }}%
          </span>
          <q-btn
            dense
            flat
            icon="zoom_in"
            @click="zoomIn"
            :disable="scale >= PDF_VIEWER.MAX_SCALE"
          />
          <q-btn
            dense
            flat
            label="Fit"
            @click="fitToPage"
          />
        </div>

        <!-- Pin Mode Toggle -->
        <q-separator vertical />
        <q-btn-toggle
          v-model="currentMode"
          toggle-color="primary"
          :options="[
            { label: 'View', value: 'view', icon: 'visibility' },
            { label: 'Pin', value: 'pin', icon: 'push_pin' }
          ]"
          @update:model-value="onModeChange"
        />

        <!-- Pin Creation Controls (shown in pin mode) -->
        <template v-if="isPinMode">
          <q-separator vertical />

          <!-- Pin Color -->
          <q-select
            v-model="selectedColor"
            :options="colorOptions"
            label="Color"
            dense
            style="min-width: 100px"
            map-options
            emit-value
          >
            <template v-slot:option="scope">
              <q-item v-bind="scope.itemProps">
                <q-item-section avatar>
                  <q-icon
                    name="circle"
                    :color="scope.opt.value.hex"
                    size="sm"
                  />
                </q-item-section>
                <q-item-section>
                  <q-item-label>{{ scope.opt.label }}</q-item-label>
                </q-item-section>
              </q-item>
            </template>
            <template v-slot:selected>
              <div class="row items-center q-gutter-xs">
                <q-icon
                  name="circle"
                  :style="{ color: selectedColor.hex }"
                  size="sm"
                />
                <span>{{ selectedColor.display }}</span>
              </div>
            </template>
          </q-select>

          <!-- Pin Type -->
          <q-select
            v-model="selectedType"
            :options="typeOptions"
            label="Type"
            dense
            style="min-width: 120px"
            map-options
            emit-value
          />
        </template>

        <q-space />

        <!-- Pin Statistics -->
        <div class="text-caption text-grey-6">
          {{ currentPagePins.length }} pins on this page
        </div>
      </div>
    </div>

    <!-- PDF Viewer Container -->
    <div class="pdf-viewer-wrapper" ref="viewerWrapper">
      <div
        class="pdf-viewer-canvas-container"
        ref="canvasContainer"
        @click="onCanvasClick"
        @touchend="onCanvasTouchEnd"
        @touchstart="onCanvasTouchStart"
        :style="{
          cursor: isPinMode ? 'crosshair' : 'default',
          transform: `scale(${scale})`,
          transformOrigin: 'top left'
        }"
      >
        <!-- PDF Canvas -->
        <canvas
          ref="pdfCanvas"
          class="pdf-canvas"
        ></canvas>

        <!-- Pin Overlay -->
        <div class="pin-overlay">
          <div
            v-for="pin in currentPagePins"
            :key="pin.recCode"
            class="pdf-pin"
            :class="{
              'pin-selected': selectedPinId === pin.recCode,
              'pin-highlighted': hoveredPinId === pin.recCode
            }"
            :style="{
              left: pin.pdfCoordinates.x + 'px',
              top: pin.pdfCoordinates.y + 'px',
              backgroundColor: PIN_COLORS[pin.pinColor]?.hex || '#FF0000',
              width: PIN_DEFAULTS.SIZE + 'px',
              height: PIN_DEFAULTS.SIZE + 'px'
            }"
            @click.stop="onPinClick(pin)"
            @touchend.stop="onPinTouchEnd(pin)"
            @touchstart.stop="onPinTouchStart(pin)"
            @mouseenter="hoveredPinId = pin.recCode"
            @mouseleave="hoveredPinId = null"
          >
            <span class="pin-number">{{ pin.displayOrder }}</span>

            <!-- Pin tooltip -->
            <q-tooltip
              class="bg-dark text-white"
              anchor="top middle"
              self="bottom middle"
              :offset="[0, 10]"
            >
              <div class="q-pa-sm">
                <div class="text-weight-bold">{{ PIN_TYPES[pin.pinType]?.display || pin.pinType }}</div>
                <div class="text-caption">{{ pin.notes?.[0]?.noteText || 'No notes' }}</div>
                <div class="text-caption text-grey-4">
                  Created by {{ pin.insertUserName || pin.insertUser }}
                </div>
              </div>
            </q-tooltip>
          </div>
        </div>
      </div>
    </div>

    <!-- Loading Overlay -->
    <q-inner-loading :showing="loading">
      <q-spinner-gears size="50px" color="primary" />
    </q-inner-loading>

    <!-- Note Creation Dialog -->
    <q-dialog
      v-model="showNoteDialog"
      persistent
      maximized
      transition-show="slide-up"
      transition-hide="slide-down"
    >
      <q-card class="note-dialog-card">
        <q-card-section class="row items-center q-pb-none">
          <div class="text-h6">Add Note to Pin</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-card-section>
          <q-input
            v-model="newNoteText"
            type="textarea"
            label="Note Text"
            rows="4"
            :maxlength="NOTE_CONSTANTS.MAX_LENGTH"
            counter
            outlined
            autofocus
            :placeholder="NOTE_CONSTANTS.PLACEHOLDER"
          />

          <!-- Node Status Update Options (if applicable) -->
          <div v-if="selectedType.updatesNodeStatus" class="q-mt-md">
            <q-separator class="q-mb-md" />
            <div class="text-subtitle2 q-mb-sm">Node Status Update</div>

            <q-checkbox
              v-model="updateNodeStatus"
              label="Update related node status"
              class="q-mb-sm"
            />

            <div v-if="updateNodeStatus" class="q-ml-lg">
              <q-select
                v-model="selectedNodeId"
                :options="selectableNodes"
                option-label="nodeName"
                option-value="recCode"
                label="Select Node"
                emit-value
                map-options
                outlined
                dense
                class="q-mb-sm"
              />

              <q-input
                v-model="targetNodeStatus"
                label="Target Status"
                outlined
                dense
                :placeholder="selectedType.defaultNodeStatus"
              />
            </div>
          </div>
        </q-card-section>

        <q-card-actions align="right">
          <q-btn flat label="Cancel" v-close-popup />
          <q-btn
            color="primary"
            label="Create Pin"
            @click="createPinWithNote"
            :loading="loadingAction"
            :disable="!newNoteText.trim()"
          />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- Note Modal Component -->
    <PdfPinNoteModal />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { usePdfPinStore } from 'src/stores/pdf-pin'
import PdfPinNoteModal from './PdfPinNoteModal.vue'
import {
  PIN_COLORS,
  PIN_TYPES,
  PIN_DEFAULTS,
  PDF_VIEWER,
  NOTE_CONSTANTS,
  INTERACTION_MODES
} from 'src/constants/pdf-pin.constants'
import { API_BASE_URL } from 'src/constants/api.constants'

// PDF.js worker setup - updated for v3.11+
// import * as pdfjsLib from 'pdfjs-dist'
// pdfjsLib.GlobalWorkerOptions.workerSrc = `//cdnjs.cloudflare.com/ajax/libs/pdf.js/2.16.105/pdf.worker.min.js`

const props = defineProps({
  galleryItem: {
    type: Object,
    required: true
  }
})

// Stores
const pdfPinStore = usePdfPinStore()

// Reactive refs
const viewerWrapper = ref(null)
const canvasContainer = ref(null)
const pdfCanvas = ref(null)
const pdfDocument = ref(null)
const currentPage = ref(1)
const totalPages = ref(0)
const scale = ref(PDF_VIEWER.DEFAULT_SCALE)
const loading = ref(false)
const loadingAction = ref(false)

// Interaction state
const currentMode = ref(INTERACTION_MODES.VIEW)
const hoveredPinId = ref(null)
const longPressTimer = ref(null)
const touchStartPos = ref(null)

// Pin creation state
const showNoteDialog = ref(false)
const newNoteText = ref('')
const pendingPinCoordinates = ref(null)
const selectedColor = ref(PIN_COLORS.RED)
const selectedType = ref(PIN_TYPES.NOTE)
const updateNodeStatus = ref(false)
const selectedNodeId = ref(null)
const targetNodeStatus = ref('')

// Computed
const isPinMode = computed(() => currentMode.value === INTERACTION_MODES.PIN)
const currentPagePins = computed(() => pdfPinStore.currentPagePins)
const selectedPinId = computed(() => pdfPinStore.selectedPinId)
const selectableNodes = computed(() => pdfPinStore.selectableNodes)

const colorOptions = computed(() => {
  return Object.values(PIN_COLORS).map(color => ({
    label: color.display,
    value: color
  }))
})

const typeOptions = computed(() => {
  return Object.values(PIN_TYPES).map(type => ({
    label: type.display,
    value: type
  }))
})

const loadPdfJs = () => {
  return new Promise((resolve, reject) => {
    if (window.pdfjsLib) {
      resolve(window.pdfjsLib)
      return
    }

    // Use a more recent stable version
    const script = document.createElement('script')
    script.src = 'https://cdnjs.cloudflare.com/ajax/libs/pdf.js/2.16.105/pdf.min.js'

    script.onload = () => {
      // Set worker source for the newer version
      window.pdfjsLib.GlobalWorkerOptions.workerSrc =
        'https://cdnjs.cloudflare.com/ajax/libs/pdf.js/2.16.105/pdf.worker.min.js'

      console.log('PDF.js loaded successfully, version:', window.pdfjsLib.version)
      resolve(window.pdfjsLib)
    }

    script.onerror = (error) => {
      console.error('Failed to load PDF.js:', error)
      reject(error)
    }

    document.head.appendChild(script)
  })
}

// Methods
const loadPdfDocument = async () => {
  if (!props.galleryItem) return

  loading.value = true
  try {
    // Load PDF.js library
    const pdfjsLib = await loadPdfJs()
    const pdfUrl = `${API_BASE_URL}/gallery/media/${props.galleryItem.recCode}/pdf`

    console.log('Loading PDF from:', pdfUrl)

    // Create loading task with proper configuration
    const loadingTask = pdfjsLib.getDocument({
      url: pdfUrl,
      // Add these options to prevent loading issues
      isEvalSupported: false,
      disableFontFace: false,
      disableRange: false,
      disableStream: false
    })

    // Add progress tracking (optional)
    loadingTask.onProgress = (progressData) => {
      const progress = (progressData.loaded / progressData.total) * 100
      console.log('Loading progress:', Math.round(progress) + '%')
    }

    const pdf = await loadingTask.promise

    pdfDocument.value = pdf
    totalPages.value = pdf.numPages

    console.log('PDF loaded successfully, total pages:', totalPages.value)

    // Set current gallery in pin store
    pdfPinStore.setCurrentGallery(props.galleryItem.recCode)

    // Render first page
    await renderPage(1)

    // Load pins for current page
    await pdfPinStore.loadPinsByPage(1)

  } catch (error) {
    console.error('Error loading PDF:', error)

    // Provide more specific error information
    if (error.name === 'InvalidPDFException') {
      console.error('Invalid PDF file')
    } else if (error.name === 'MissingPDFException') {
      console.error('PDF file not found')
    } else if (error.name === 'UnexpectedResponseException') {
      console.error('Network error loading PDF')
    }

    // You might want to show an error message to the user here
    // For example: showErrorNotification('Failed to load PDF document')

  } finally {
    loading.value = false
  }
}

const renderPage = async (pageNumber) => {
  if (!pdfDocument.value || !pdfCanvas.value) {
    console.error('PDF document or canvas not available')
    return
  }

  try {
    // Add a small delay to ensure DOM is ready
    await nextTick()

    const page = await pdfDocument.value.getPage(pageNumber)
    const canvas = pdfCanvas.value
    const context = canvas.getContext('2d')

    // Clear previous content
    context.clearRect(0, 0, canvas.width, canvas.height)

    // Calculate viewport with higher DPI for better quality
    const devicePixelRatio = window.devicePixelRatio || 1
    const viewport = page.getViewport({ scale: 1.0 })

    // Set canvas dimensions with device pixel ratio
    canvas.width = viewport.width * devicePixelRatio
    canvas.height = viewport.height * devicePixelRatio

    // Set CSS dimensions
    canvas.style.width = viewport.width + 'px'
    canvas.style.height = viewport.height + 'px'

    // Scale the context for high DPI displays
    context.scale(devicePixelRatio, devicePixelRatio)

    // Update container size for pin positioning
    if (canvasContainer.value) {
      canvasContainer.value.style.width = viewport.width + 'px'
      canvasContainer.value.style.height = viewport.height + 'px'
    }

    // Create render context
    const renderContext = {
      canvasContext: context,
      viewport: viewport
    }

    // Render page
    await page.render(renderContext).promise

    currentPage.value = pageNumber
    pdfPinStore.setCurrentPage(pageNumber)

    console.log(`Page ${pageNumber} rendered successfully`)

  } catch (error) {
    console.error('Error rendering page:', error)

    // Provide specific error information
    if (error.name === 'RenderingCancelledException') {
      console.log('Rendering was cancelled (likely due to new page request)')
    } else {
      console.error('Unexpected rendering error:', error.message)
    }
  }
}

const previousPage = async () => {
  if (currentPage.value > 1) {
    await renderPage(currentPage.value - 1)
    await pdfPinStore.loadPinsByPage(currentPage.value)
  }
}

const nextPage = async () => {
  if (currentPage.value < totalPages.value) {
    await renderPage(currentPage.value + 1)
    await pdfPinStore.loadPinsByPage(currentPage.value)
  }
}

const zoomIn = () => {
  if (scale.value < PDF_VIEWER.MAX_SCALE) {
    scale.value = Math.min(scale.value + PDF_VIEWER.SCALE_STEP, PDF_VIEWER.MAX_SCALE)
  }
}

const zoomOut = () => {
  if (scale.value > PDF_VIEWER.MIN_SCALE) {
    scale.value = Math.max(scale.value - PDF_VIEWER.SCALE_STEP, PDF_VIEWER.MIN_SCALE)
  }
}

const fitToPage = () => {
  if (!viewerWrapper.value || !pdfCanvas.value) return

  const wrapperRect = viewerWrapper.value.getBoundingClientRect()
  const canvasRect = pdfCanvas.value.getBoundingClientRect()

  const scaleX = (wrapperRect.width - 40) / canvasRect.width
  const scaleY = (wrapperRect.height - 40) / canvasRect.height

  scale.value = Math.min(scaleX, scaleY, PDF_VIEWER.MAX_SCALE)
}

const onModeChange = (mode) => {
  pdfPinStore.setInteractionMode(mode)
  if (mode !== INTERACTION_MODES.PIN) {
    // Reset pin creation state
    newNoteText.value = ''
    pendingPinCoordinates.value = null
  }
}

const getCanvasCoordinates = (event) => {
  if (!pdfCanvas.value) return null

  const canvas = pdfCanvas.value
  const rect = canvas.getBoundingClientRect()

  // Account for current scale
  const x = (event.clientX - rect.left) / scale.value
  const y = (event.clientY - rect.top) / scale.value

  return { x, y }
}

const onCanvasClick = (event) => {
  if (!isPinMode.value) return

  const coordinates = getCanvasCoordinates(event)
  if (!coordinates) return

  // Store coordinates and show note dialog
  pendingPinCoordinates.value = coordinates
  showNoteDialog.value = true

  // Reset form
  newNoteText.value = ''
  updateNodeStatus.value = false
  selectedNodeId.value = null
  targetNodeStatus.value = selectedType.value.defaultNodeStatus || ''
}

const onCanvasTouchStart = (event) => {
  if (!isPinMode.value) return

  const touch = event.touches[0]
  touchStartPos.value = { x: touch.clientX, y: touch.clientY }
}

const onCanvasTouchEnd = (event) => {
  if (!isPinMode.value || !touchStartPos.value) return

  const touch = event.changedTouches[0]
  const deltaX = Math.abs(touch.clientX - touchStartPos.value.x)
  const deltaY = Math.abs(touch.clientY - touchStartPos.value.y)

  // If touch moved too much, ignore (was a drag)
  if (deltaX > 10 || deltaY > 10) {
    touchStartPos.value = null
    return
  }

  // Treat as click
  const coordinates = getCanvasCoordinates(touch)
  if (coordinates) {
    pendingPinCoordinates.value = coordinates
    showNoteDialog.value = true
  }

  touchStartPos.value = null
}

const onPinClick = (pin) => {
  if (isPinMode.value) return

  // Select pin for editing
  pdfPinStore.selectPin(pin.recCode)
}

const onPinTouchStart = (pin) => {
  if (isPinMode.value) return

  // Start long press timer
  longPressTimer.value = setTimeout(() => {
    // Open note modal for long press
    pdfPinStore.openNoteModal(pin.recCode)
    longPressTimer.value = null
  }, PIN_DEFAULTS.LONG_PRESS_DURATION)
}

const onPinTouchEnd = (pin) => {
  if (longPressTimer.value) {
    clearTimeout(longPressTimer.value)
    longPressTimer.value = null

    // Was a tap, not long press
    if (!isPinMode.value) {
      pdfPinStore.selectPin(pin.recCode)
    }
  }
}

const createPinWithNote = async () => {
  if (!pendingPinCoordinates.value || !newNoteText.value.trim()) return

  loadingAction.value = true
  try {
    // Set pin creation data
    pdfPinStore.setPinCreationData({
      color: selectedColor.value,
      type: selectedType.value,
      affectedNodeId: updateNodeStatus.value ? selectedNodeId.value : null,
      updateNodeStatus: updateNodeStatus.value,
      targetNodeStatus: updateNodeStatus.value ? targetNodeStatus.value : null
    })

    // Create pin
    const createdPin = await pdfPinStore.createPin(
      pendingPinCoordinates.value,
      newNoteText.value.trim()
    )

    if (createdPin) {
      // Close dialog and reset state
      showNoteDialog.value = false
      newNoteText.value = ''
      pendingPinCoordinates.value = null
      updateNodeStatus.value = false
      selectedNodeId.value = null
      targetNodeStatus.value = ''
    }

  } catch (error) {
    console.error('Error creating pin:', error)
  } finally {
    loadingAction.value = false
  }
}

// Watchers
watch(() => props.galleryItem, (newItem) => {
  if (newItem) {
    loadPdfDocument()
  }
}, { immediate: true })

watch(selectedType, (newType) => {
  if (newType.updatesNodeStatus) {
    targetNodeStatus.value = newType.defaultNodeStatus || ''
  } else {
    updateNodeStatus.value = false
    selectedNodeId.value = null
    targetNodeStatus.value = ''
  }
})

// Lifecycle
onMounted(() => {
  // Load PDF when component mounts
  if (props.galleryItem) {
    nextTick(() => {
      loadPdfDocument()
    })
  }
})

onUnmounted(() => {
  // Clean up timers
  if (longPressTimer.value) {
    clearTimeout(longPressTimer.value)
  }
})
</script>

<style lang="scss" scoped>
.pdf-viewer-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.pdf-controls {
  border-bottom: 1px solid $grey-4;
  flex-shrink: 0;
}

.pdf-viewer-wrapper {
  flex: 1;
  overflow: auto;
  position: relative;
  background: $grey-2;
}

.pdf-viewer-canvas-container {
  position: relative;
  margin: 20px auto;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  background: white;
  transform-origin: top left;
}

.pdf-canvas {
  display: block;
  max-width: 100%;
}

.pin-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.pdf-pin {
  position: absolute;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  color: white;
  cursor: pointer;
  pointer-events: all;
  transition: all 0.2s ease;
  transform: translate(-50%, -50%);
  z-index: 10;

  .pin-number {
    text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
  }

  &:hover,
  &.pin-highlighted {
    transform: translate(-50%, -50%) scale(1.2);
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.4);
    z-index: 20;
  }

  &.pin-selected {
    border-color: $primary;
    border-width: 3px;
    transform: translate(-50%, -50%) scale(1.3);
    z-index: 30;
  }
}

.note-dialog-card {
  width: 100%;
  max-width: 600px;
}

.min-width-60 {
  min-width: 60px;
}

// Mobile responsive
@media (max-width: $breakpoint-sm-max) {
  .pdf-controls {
    .row {
      flex-wrap: wrap;
      gap: 8px;
    }
  }

  .pdf-pin {
    width: 44px !important;
    height: 44px !important;
    font-size: 14px;
  }
}
</style>
