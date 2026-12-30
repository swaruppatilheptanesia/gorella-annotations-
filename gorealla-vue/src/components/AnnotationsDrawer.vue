<template>
  <div>
    <!-- Desktop Drawer -->
    <div v-if="!$q.platform.is.mobile" class="annotations-drawer-desktop" :class="{ 'drawer-open': drawerOpen }">
      <!-- Toggle Button (when closed) -->
      <q-btn
        v-if="!drawerOpen"
        round
        color="primary"
        icon="chevron_left"
        class="drawer-toggle-btn"
        @click="toggleDrawer"
      >
        <q-tooltip>Show Annotations</q-tooltip>
      </q-btn>

      <!-- Drawer Content -->
      <div v-if="drawerOpen" class="drawer-content">
        <!-- Header -->
        <div class="drawer-header">
          <div class="text-subtitle1">
            <span v-if="currentPage">Page {{ currentPage }}: </span>
            {{ totalPins }} {{ totalPins === 1 ? 'Pin' : 'Pins' }},
            {{ totalShapes }} {{ totalShapes === 1 ? 'Shape' : 'Shapes' }}
          </div>
          <q-btn
            flat
            dense
            round
            icon="chevron_right"
            @click="toggleDrawer"
          >
            <q-tooltip>Hide Annotations</q-tooltip>
          </q-btn>
        </div>

        <q-separator />

        <!-- Annotations List -->
        <q-scroll-area class="drawer-list">
          <div v-if="annotationsList.length === 0" class="no-annotations">
            <q-icon name="info" size="48px" color="grey-5" />
            <div class="text-grey-6 q-mt-sm">No pins or shapes</div>
          </div>

          <q-list v-else separator>
            <q-item
              v-for="annotation in annotationsList"
              :key="annotation.id"
              :ref="el => setItemRef(annotation.id, el)"
              clickable
              :active="selectedAnnotation?.id === annotation.id"
              @click="selectAnnotation(annotation)"
              class="annotation-item"
            >
              <q-item-section avatar>
                <div class="annotation-icon">
                  <q-icon
                    :name="getAnnotationIcon(annotation)"
                    :color="getAnnotationColor(annotation)"
                    size="24px"
                  />
                  <div
                    class="color-indicator"
                    :style="{ backgroundColor: getColorHex(annotation.color) }"
                  />
                </div>
              </q-item-section>

              <q-item-section>
                <q-item-label>
                  {{ getAnnotationLabel(annotation) }}
                </q-item-label>
                <q-item-label caption>
                  {{ formatTimestamp(annotation) }}
                </q-item-label>
              </q-item-section>

              <q-item-section side>
                <q-badge
                  v-if="annotation.noteCount > 0"
                  color="primary"
                  :label="annotation.noteCount"
                />
              </q-item-section>
            </q-item>
          </q-list>
        </q-scroll-area>

        <q-separator />

        <!-- Notes Section -->
        <div class="drawer-notes">
          <div v-if="!selectedAnnotation" class="no-selection">
            <q-icon name="sticky_note_2" size="32px" color="grey-5" />
            <div class="text-grey-6 text-caption q-mt-xs">
              Select a pin or shape to view notes
            </div>
          </div>

          <div v-else>
            <div class="notes-header">
              <div class="text-subtitle2">Notes</div>
              <q-badge v-if="annotationNotes.length > 0" color="primary">
                {{ annotationNotes.length }}
              </q-badge>
            </div>

            <q-inner-loading :showing="loadingNotes" />

            <q-scroll-area
              v-if="!loadingNotes"
              class="notes-list"
              :style="{ height: notesHeight }"
            >
              <div v-if="annotationNotes.length === 0" class="text-grey-6 text-center q-pa-md">
                No notes for this {{ selectedAnnotation.type }}
              </div>

              <q-list v-else separator dense>
                <q-item v-for="note in annotationNotes" :key="note.recCode || note.tempRecCode">
                  <q-item-section>
                    <q-item-label class="text-weight-medium">
                      {{ note.subject }}
                      <q-chip v-if="note.isImportant" dense size="sm" color="red" text-color="white">
                        !
                      </q-chip>
                    </q-item-label>
                    <q-item-label caption>{{ note.noteType }}</q-item-label>
                    <q-item-label caption class="q-mt-xs note-content">
                      <div v-html="note.noteContent"></div>
                    </q-item-label>
                  </q-item-section>
                </q-item>
              </q-list>
            </q-scroll-area>
          </div>
        </div>
      </div>
    </div>

    <!-- Mobile Bottom Sheet -->
    <div v-else class="annotations-drawer-mobile">
      <div
        class="mobile-drawer"
        :class="mobileDrawerClass"
        @touchstart="handleTouchStart"
        @touchmove="handleTouchMove"
        @touchend="handleTouchEnd"
      >
        <!-- Drag Handle -->
        <div class="drag-handle">
          <div class="handle-bar"></div>
        </div>

        <!-- Peek View Header -->
        <div v-if="mobileDrawerState === 'peek'" class="peek-header" @click="expandToHalf">
          <q-icon name="expand_less" />
          <span class="text-subtitle2">
            <span v-if="currentPage">Page {{ currentPage }}: </span>
            {{ totalPins }} {{ totalPins === 1 ? 'Pin' : 'Pins' }},
            {{ totalShapes }} {{ totalShapes === 1 ? 'Shape' : 'Shapes' }}
          </span>
        </div>

        <!-- Half/Full View Content -->
        <div v-if="mobileDrawerState !== 'peek'" class="mobile-drawer-content">
          <div class="drawer-header-mobile">
            <div class="text-subtitle1">
              <span v-if="currentPage">Page {{ currentPage }}: </span>
              {{ totalPins }} Pins, {{ totalShapes }} Shapes
            </div>
            <q-btn
              flat
              dense
              round
              icon="expand_more"
              @click="collapseTopeek"
            />
          </div>

          <q-separator />

          <!-- Annotations List -->
          <div class="mobile-list-container">
            <div v-if="annotationsList.length === 0" class="no-annotations">
              <q-icon name="info" size="48px" color="grey-5" />
              <div class="text-grey-6 q-mt-sm">No pins or shapes</div>
            </div>

            <q-list v-else separator>
              <q-item
                v-for="annotation in annotationsList"
                :key="annotation.id"
                :ref="el => setItemRef(annotation.id, el)"
                clickable
                :active="selectedAnnotation?.id === annotation.id"
                @click="selectAnnotation(annotation)"
              >
                <q-item-section avatar>
                  <div class="annotation-icon">
                    <q-icon
                      :name="getAnnotationIcon(annotation)"
                      :color="getAnnotationColor(annotation)"
                      size="24px"
                    />
                    <div
                      class="color-indicator"
                      :style="{ backgroundColor: getColorHex(annotation.color) }"
                    />
                  </div>
                </q-item-section>

                <q-item-section>
                  <q-item-label>
                    {{ getAnnotationLabel(annotation) }}
                  </q-item-label>
                  <q-item-label caption>
                    {{ formatTimestamp(annotation) }}
                  </q-item-label>
                </q-item-section>

                <q-item-section side>
                  <q-badge
                    v-if="annotation.noteCount > 0"
                    color="primary"
                    :label="annotation.noteCount"
                  />
                </q-item-section>
              </q-item>
            </q-list>
          </div>

          <!-- Notes Section (Full View Only) -->
          <div v-if="mobileDrawerState === 'full' && selectedAnnotation" class="mobile-notes-section">
            <q-separator />
            <div class="notes-header-mobile">
              <div class="text-subtitle2">Notes</div>
              <q-badge v-if="annotationNotes.length > 0" color="primary">
                {{ annotationNotes.length }}
              </q-badge>
            </div>

            <q-inner-loading :showing="loadingNotes" />

            <div v-if="!loadingNotes" class="mobile-notes-list">
              <div v-if="annotationNotes.length === 0" class="text-grey-6 text-center q-pa-md">
                No notes for this {{ selectedAnnotation.type }}
              </div>

              <q-list v-else separator dense>
                <q-item v-for="note in annotationNotes" :key="note.recCode || note.tempRecCode">
                  <q-item-section>
                    <q-item-label class="text-weight-medium">
                      {{ note.subject }}
                      <q-chip v-if="note.isImportant" dense size="sm" color="red" text-color="white">
                        !
                      </q-chip>
                    </q-item-label>
                    <q-item-label caption>{{ note.noteType }}</q-item-label>
                    <q-item-label caption class="q-mt-xs note-content">
                      <div v-html="note.noteContent"></div>
                    </q-item-label>
                  </q-item-section>
                </q-item>
              </q-list>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useQuasar } from 'quasar'

const $q = useQuasar()

const props = defineProps({
  annotationsList: {
    type: Array,
    required: true
  },
  selectedAnnotation: {
    type: Object,
    default: null
  },
  annotationNotes: {
    type: Array,
    default: () => []
  },
  loadingNotes: {
    type: Boolean,
    default: false
  },
  drawerOpen: {
    type: Boolean,
    default: true
  },
  currentPage: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['select-annotation', 'toggle-drawer'])

// Mobile drawer state
const mobileDrawerState = ref('peek') // 'peek', 'half', 'full'
const touchStartY = ref(0)
const touchCurrentY = ref(0)
const isDragging = ref(false)

// Item refs for scrolling
const itemRefs = ref(new Map())

// Computed
const totalPins = computed(() => {
  return props.annotationsList.filter(a => a.type === 'pin').length
})

const totalShapes = computed(() => {
  return props.annotationsList.filter(a => a.type === 'shape').length
})

const mobileDrawerClass = computed(() => {
  return {
    'drawer-peek': mobileDrawerState.value === 'peek',
    'drawer-half': mobileDrawerState.value === 'half',
    'drawer-full': mobileDrawerState.value === 'full'
  }
})

const notesHeight = computed(() => {
  // Calculate available height for notes
  return '200px'
})

// Methods
const toggleDrawer = () => {
  emit('toggle-drawer')
}

const selectAnnotation = (annotation) => {
  emit('select-annotation', annotation)

  // On mobile, expand to full view when annotation is selected
  if ($q.platform.is.mobile && mobileDrawerState.value !== 'full') {
    mobileDrawerState.value = 'full'
  }
}

const setItemRef = (id, el) => {
  if (el) {
    itemRefs.value.set(id, el)
  } else {
    itemRefs.value.delete(id)
  }
}

const scrollToAnnotation = (annotationId) => {
  nextTick(() => {
    const el = itemRefs.value.get(annotationId)
    if (el && el.$el) {
      el.$el.scrollIntoView({ behavior: 'smooth', block: 'nearest' })
    }
  })
}

// Mobile touch handlers
const handleTouchStart = (e) => {
  touchStartY.value = e.touches[0].clientY
  isDragging.value = true
}

const handleTouchMove = (e) => {
  if (!isDragging.value) return
  touchCurrentY.value = e.touches[0].clientY
}

const handleTouchEnd = () => {
  if (!isDragging.value) return

  const deltaY = touchStartY.value - touchCurrentY.value
  const threshold = 50

  if (Math.abs(deltaY) < threshold) {
    isDragging.value = false
    return
  }

  if (deltaY > 0) {
    // Swiped up
    if (mobileDrawerState.value === 'peek') {
      mobileDrawerState.value = 'half'
    } else if (mobileDrawerState.value === 'half') {
      mobileDrawerState.value = 'full'
    }
  } else {
    // Swiped down
    if (mobileDrawerState.value === 'full') {
      mobileDrawerState.value = 'half'
    } else if (mobileDrawerState.value === 'half') {
      mobileDrawerState.value = 'peek'
    }
  }

  isDragging.value = false
}

const expandToHalf = () => {
  mobileDrawerState.value = 'half'
}

// eslint-disable-next-line no-unused-vars
const collapseToPeek = () => {
  mobileDrawerState.value = 'peek'
}

// Icon and color helpers
const getAnnotationIcon = (annotation) => {
  if (annotation.type === 'pin') {
    return 'push_pin'
  }

  // Shape icons
  const shapeIcons = {
    RECTANGLE: 'crop_square',
    CIRCLE: 'circle',
    TRIANGLE: 'change_history',
    LINE: 'remove',
    ARROW: 'arrow_forward'
  }

  return shapeIcons[annotation.shapeType] || 'crop_square'
}

// eslint-disable-next-line no-unused-vars
const getAnnotationColor = (annotation) => {
  // Return color name for Quasar color prop
  return 'grey-8'
}

const getColorHex = (colorName) => {
  const colorMap = {
    RED: '#FF0000',
    BLUE: '#0000FF',
    GREEN: '#008000',
    YELLOW: '#FFFF00',
    ORANGE: '#FFA500'
  }
  return colorMap[colorName] || '#FF0000'
}

const getAnnotationLabel = (annotation) => {
  const typeLabels = {
    NOTE: 'Note',
    ISSUE: 'Issue',
    IN_PROGRESS: 'In Progress',
    COMPLETE: 'Complete'
  }

  const prefix = annotation.type === 'pin' ? 'Pin' : 'Shape'
  const typeLabel = typeLabels[annotation.objectType] || 'Note'

  return `${prefix} - ${typeLabel}`
}

const formatTimestamp = (annotation) => {
  // For video, show time
  if (annotation.videoTime !== undefined && annotation.videoTime !== null) {
    return formatVideoTime(annotation.videoTime)
  }

  // For others, show date if available
  if (annotation.timestamp) {
    return new Date(annotation.timestamp).toLocaleDateString()
  }

  return 'Just now'
}

const formatVideoTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

// Listen for scroll events from composable
const handleScrollEvent = (event) => {
  const { annotationId } = event.detail
  scrollToAnnotation(annotationId)
}

onMounted(() => {
  window.addEventListener('scroll-to-annotation', handleScrollEvent)
})

onUnmounted(() => {
  window.removeEventListener('scroll-to-annotation', handleScrollEvent)
})
</script>

<style lang="scss" scoped>
/* Desktop Drawer */
.annotations-drawer-desktop {
  position: fixed;
  right: 0;
  top: 0;
  height: 100vh;
  z-index: 1000;
  transition: all 0.3s ease;

  &:not(.drawer-open) {
    width: 0;
  }

  &.drawer-open {
    width: 320px;
  }

  .drawer-toggle-btn {
    position: absolute;
    left: -48px;
    top: 50%;
    transform: translateY(-50%);
  }

  .drawer-content {
    width: 100%;
    height: 100%;
    background: white;
    box-shadow: -2px 0 8px rgba(0, 0, 0, 0.1);
    display: flex;
    flex-direction: column;
  }

  .drawer-header {
    padding: 16px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    background: $grey-2;
  }

  .drawer-list {
    flex: 1;
    min-height: 0;
  }

  .drawer-notes {
    height: 300px;
    background: $grey-1;
    padding: 12px;
    overflow: hidden;
    display: flex;
    flex-direction: column;
  }

  .notes-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 8px;
  }

  .notes-list {
    flex: 1;
  }
}

.no-annotations,
.no-selection {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32px;
  text-align: center;
  min-height: 150px;
}

.annotation-item {
  &:hover {
    background: $grey-2;
  }

  &.q-item--active {
    background: rgba($primary, 0.1);
  }
}

.annotation-icon {
  position: relative;

  .color-indicator {
    position: absolute;
    bottom: -2px;
    right: -2px;
    width: 12px;
    height: 12px;
    border-radius: 50%;
    border: 2px solid white;
  }
}

.note-content {
  max-height: 60px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

/* Mobile Drawer */
.annotations-drawer-mobile {
  .mobile-drawer {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    background: white;
    box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.1);
    transition: height 0.3s ease;
    z-index: 1000;
    display: flex;
    flex-direction: column;
    border-radius: 16px 16px 0 0;

    &.drawer-peek {
      height: 80px;
    }

    &.drawer-half {
      height: 40vh;
    }

    &.drawer-full {
      height: 90vh;
    }
  }

  .drag-handle {
    padding: 8px;
    display: flex;
    justify-content: center;
    cursor: grab;

    &:active {
      cursor: grabbing;
    }

    .handle-bar {
      width: 40px;
      height: 4px;
      background: $grey-5;
      border-radius: 2px;
    }
  }

  .peek-header {
    padding: 12px 16px;
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;

    &:hover {
      background: $grey-2;
    }
  }

  .mobile-drawer-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;
  }

  .drawer-header-mobile {
    padding: 12px 16px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .mobile-list-container {
    flex: 1;
    overflow-y: auto;
  }

  .mobile-notes-section {
    max-height: 40%;
    display: flex;
    flex-direction: column;
    background: $grey-1;
  }

  .notes-header-mobile {
    padding: 12px 16px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .mobile-notes-list {
    flex: 1;
    overflow-y: auto;
    padding: 8px;
  }
}
</style>
