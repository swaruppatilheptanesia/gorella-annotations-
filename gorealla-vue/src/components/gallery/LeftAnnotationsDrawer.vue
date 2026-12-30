<template>
  <div>
    <!-- Desktop Drawer -->
    <div v-if="!$q.platform.is.mobile" class="left-annotations-drawer-desktop" :class="{ 'drawer-open': drawerOpen }">
      <!-- Toggle Button with Flag (when closed) -->
      <q-btn
        v-if="!drawerOpen"
        round
        color="primary"
        icon="flag"
        class="drawer-toggle-btn"
        @click="toggleDrawer"
      >
        <q-badge v-if="totalAnnotations > 0" color="red" floating>{{ totalAnnotations }}</q-badge>
        <q-tooltip anchor="center right" self="center left">Show Annotations</q-tooltip>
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
            icon="chevron_left"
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
                    color="grey-8"
                    size="sm"
                  />
                  <div
                    v-if="annotation.type === 'pin'"
                    class="color-indicator"
                    :style="{ backgroundColor: getColorHex(annotation.pinColor) }"
                  />
                </div>
              </q-item-section>

              <q-item-section>
                <q-item-label>{{ getAnnotationLabel(annotation) }}</q-item-label>
                <q-item-label caption>{{ formatTimestamp(annotation) }}</q-item-label>
              </q-item-section>

              <q-item-section side>
                <q-badge v-if="annotation.noteCount > 0" color="primary">
                  {{ annotation.noteCount }}
                </q-badge>
              </q-item-section>
            </q-item>
          </q-list>
        </q-scroll-area>

        <!-- Notes Section (when annotation selected) -->
        <div v-if="selectedAnnotation" class="drawer-notes">
          <div class="notes-header">
            <div class="text-subtitle2">Notes</div>
            <q-btn
              flat
              dense
              round
              size="sm"
              icon="close"
              @click="emit('select-annotation', null)"
            >
              <q-tooltip>Clear selection</q-tooltip>
            </q-btn>
          </div>

          <q-separator />

          <div v-if="loadingNotes" class="notes-loading">
            <q-spinner color="primary" size="sm" />
            <div class="text-caption q-mt-sm">Loading notes...</div>
          </div>

          <div v-else-if="annotationNotes.length === 0" class="no-selection">
            <q-icon name="note_add" size="32px" color="grey-5" />
            <div class="text-grey-6 text-caption q-mt-xs">No notes yet</div>
          </div>

          <div v-else>
            <q-scroll-area :style="{ height: notesHeight }">
              <q-list separator>
                <q-item v-for="note in annotationNotes" :key="note.recCode" dense>
                  <q-item-section>
                    <q-item-label>
                      {{ note.subject }}
                      <q-chip
                        v-if="note.isImportant"
                        dense
                        size="sm"
                        color="red"
                        text-color="white"
                        icon="priority_high"
                      >
                        Important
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

    <!-- Mobile Drawer (Full Width) -->
    <div v-else class="left-annotations-drawer-mobile">
      <div
        v-if="drawerOpen"
        class="mobile-drawer"
      >
        <!-- Header -->
        <div class="drawer-header-mobile">
          <div class="text-subtitle1">
            <span v-if="currentPage">Page {{ currentPage }}: </span>
            {{ totalPins }} Pins, {{ totalShapes }} Shapes
          </div>
          <q-btn
            flat
            dense
            round
            icon="close"
            @click="toggleDrawer"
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
              class="annotation-item"
            >
              <q-item-section avatar>
                <div class="annotation-icon">
                  <q-icon
                    :name="getAnnotationIcon(annotation)"
                    color="grey-8"
                    size="sm"
                  />
                  <div
                    v-if="annotation.type === 'pin'"
                    class="color-indicator"
                    :style="{ backgroundColor: getColorHex(annotation.pinColor) }"
                  />
                </div>
              </q-item-section>

              <q-item-section>
                <q-item-label>{{ getAnnotationLabel(annotation) }}</q-item-label>
                <q-item-label caption>{{ formatTimestamp(annotation) }}</q-item-label>
              </q-item-section>

              <q-item-section side>
                <q-badge v-if="annotation.noteCount > 0" color="primary">
                  {{ annotation.noteCount }}
                </q-badge>
              </q-item-section>
            </q-item>
          </q-list>
        </div>

        <!-- Notes Section (when annotation selected) -->
        <div v-if="selectedAnnotation" class="mobile-notes-section">
          <div class="notes-header-mobile">
            <div class="text-subtitle2">Notes</div>
            <q-btn
              flat
              dense
              round
              size="sm"
              icon="close"
              @click="emit('select-annotation', null)"
            />
          </div>

          <q-separator />

          <div v-if="loadingNotes" class="notes-loading">
            <q-spinner color="primary" size="sm" />
            <div class="text-caption q-mt-sm">Loading notes...</div>
          </div>

          <div v-else-if="annotationNotes.length === 0" class="no-selection">
            <q-icon name="note_add" size="32px" color="grey-5" />
            <div class="text-grey-6 text-caption q-mt-xs">No notes yet</div>
          </div>

          <div v-else class="mobile-notes-list">
            <q-list separator>
              <q-item v-for="note in annotationNotes" :key="note.recCode" dense>
                <q-item-section>
                  <q-item-label>
                    {{ note.subject }}
                    <q-chip
                      v-if="note.isImportant"
                      dense
                      size="sm"
                      color="red"
                      text-color="white"
                      icon="priority_high"
                    >
                      Important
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
    default: false
  },
  currentPage: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['select-annotation', 'toggle-drawer'])

// Item refs for scrolling
const itemRefs = ref(new Map())

// Computed
const totalPins = computed(() => {
  return props.annotationsList.filter(a => a.type === 'pin').length
})

const totalShapes = computed(() => {
  return props.annotationsList.filter(a => a.type === 'shape').length
})

const totalAnnotations = computed(() => {
  return props.annotationsList.length
})

const notesHeight = computed(() => {
  return '200px'
})

// Methods
const toggleDrawer = () => {
  emit('toggle-drawer')
}

const selectAnnotation = (annotation) => {
  emit('select-annotation', annotation)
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
/* Desktop Drawer - LEFT SIDE */
.left-annotations-drawer-desktop {
  position: fixed;
  left: 0;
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
    right: -48px;
    top: 50%;
    transform: translateY(-50%);
  }

  .drawer-content {
    width: 100%;
    height: 100%;
    background: white;
    box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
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
.no-selection,
.notes-loading {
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

/* Mobile Drawer - FULL WIDTH */
.left-annotations-drawer-mobile {
  .mobile-drawer {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: white;
    z-index: 1000;
    display: flex;
    flex-direction: column;
    overflow: hidden;
  }

  .drawer-header-mobile {
    padding: 12px 16px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    background: $grey-2;
    flex-shrink: 0;
  }

  .mobile-list-container {
    flex: 1;
    overflow-y: auto;
    min-height: 0;
  }

  .mobile-notes-section {
    max-height: 40%;
    display: flex;
    flex-direction: column;
    background: $grey-1;
    border-top: 1px solid $grey-4;
    flex-shrink: 0;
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

/* Dark mode support */
body.body--dark {
  .left-annotations-drawer-desktop .drawer-content,
  .left-annotations-drawer-mobile .mobile-drawer {
    background: $dark;
  }

  .drawer-header,
  .drawer-header-mobile {
    background: $dark-page;
  }

  .drawer-notes,
  .mobile-notes-section {
    background: $dark-page;
  }

  .annotation-item {
    &:hover {
      background: rgba(255, 255, 255, 0.05);
    }

    &.q-item--active {
      background: rgba($primary, 0.2);
    }
  }
}
</style>
