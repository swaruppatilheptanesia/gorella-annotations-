<template>
  <div>
    <!-- Drawer -->
    <div
      v-if="modelValue"
      ref="drawerRef"
      class="app-drawer"
      :class="{ 'app-drawer--dark': $q.dark.isActive }"
      :style="drawerStyle"
      @touchstart="handleTouchStart"
      @touchmove="handleTouchMove"
      @touchend="handleTouchEnd"
    >
      <div class="drawer-content">
      <!-- Header -->
        <div class="drawer-header">
          <slot name="header">
            <div class="row items-center justify-between full-width">
              <div class="text-h6">Navigation</div>
              <q-btn
                flat
                dense
                round
                icon="chevron_left"
                @click="closeDrawer"
              >
                <q-tooltip>Close drawer</q-tooltip>
              </q-btn>
            </div>
          </slot>
        </div>

        <!-- Content with scroll -->
        <q-scroll-area class="drawer-body">
          <slot>
            <!-- Default content if no slot provided -->
            <div class="q-pa-md text-grey-7">
              Drawer content goes here
            </div>
          </slot>
        </q-scroll-area>

        <!-- Footer (optional) -->
        <div v-if="$slots.footer || bottomTabs.length > 0" class="drawer-footer">
          <!-- Slot footer content -->
          <div v-if="$slots.footer" class="drawer-footer-slot">
            <slot name="footer"></slot>
          </div>

          <!-- Bottom tabs -->
          <div v-if="bottomTabs.length > 0" class="drawer-tabs">
            <q-tabs
              v-model="activeTabModel"
              dense
              active-color="primary"
              indicator-color="transparent"
              class="drawer-tabs-container"
            >
              <q-tab
                v-for="tab in bottomTabs"
                :key="tab.value"
                :name="tab.value"
                :icon="tab.icon"
                :label="tab.label"
                :disable="tab.disabled"
                :class="{ 'tab-with-badge': tab.badge }"
                @click="handleTabClick(tab)"
              >
                <q-badge
                  v-if="tab.badge"
                  color="red"
                  floating
                  rounded
                >
                  {{ tab.badge }}
                </q-badge>
              </q-tab>
            </q-tabs>
          </div>
        </div>
      </div>
    </div>

    <!-- Drawer File Tab (always visible, opens drawer when closed) -->
    <div
      ref="drawerTabRef"
      class="drawer-tab"
      :class="{ 'drawer-tab--dark': $q.dark.isActive }"
      :style="drawerTabStyle"
      @click="!modelValue && openDrawer()"
      @touchstart="handleTabTouchStart"
      @touchmove="handleTabTouchMove"
      @touchend="handleTabTouchEnd"
    >
      <span class="drawer-tab__text">Menu</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useQuasar } from 'quasar'

const $q = useQuasar()

const props = defineProps({
  modelValue: {
    type: Boolean,
    required: true
  },
  width: {
    type: Number,
    default: 280
  },
  bottomTabs: {
    type: Array,
    default: () => []
  },
  activeTab: {
    type: String,
    default: null
  },
  sidebarCollapsed: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'tab-click', 'update:activeTab'])

// Refs
const drawerRef = ref(null)
const drawerTabRef = ref(null)

// Touch gesture handling
let touchStartX = 0
let touchStartY = 0
let isSwiping = false

const drawerStyle = computed(() => {
  const leftPosition = props.sidebarCollapsed ? '0px' : 'var(--sidebar-width, 80px)'
  return {
    width: `${props.width}px`,
    left: leftPosition
  }
})

const drawerTabStyle = computed(() => {
  const leftPosition = props.sidebarCollapsed ? '0px' : 'var(--sidebar-width, 80px)'
  return {
    left: leftPosition
  }
})

// Computed property for active tab with getter/setter
const activeTabModel = computed({
  get: () => props.activeTab,
  set: (value) => emit('update:activeTab', value)
})

const handleTabClick = (tab) => {
  if (!tab.disabled) {
    emit('tab-click', tab)
  }
}

const closeDrawer = () => {
  emit('update:modelValue', false)
}

const openDrawer = () => {
  emit('update:modelValue', true)
}

// Drawer touch handlers (swipe left to close)
const handleTouchStart = (e) => {
  touchStartX = e.touches[0].clientX
  touchStartY = e.touches[0].clientY
  isSwiping = false
}

const handleTouchMove = (e) => {
  if (!touchStartX) return

  const touchX = e.touches[0].clientX
  const touchY = e.touches[0].clientY
  const diffX = touchX - touchStartX
  const diffY = touchY - touchStartY

  // Check if horizontal swipe (not vertical scroll)
  if (Math.abs(diffX) > Math.abs(diffY) && Math.abs(diffX) > 10) {
    isSwiping = true
  }
}

const handleTouchEnd = (e) => {
  if (!isSwiping) {
    touchStartX = 0
    touchStartY = 0
    return
  }

  const touchEndX = e.changedTouches[0].clientX
  const diff = touchEndX - touchStartX

  // Swipe left to close (when drawer is open)
  if (diff < -50 && props.modelValue) {
    closeDrawer()
  }

  touchStartX = 0
  touchStartY = 0
  isSwiping = false
}

// Tab touch handlers (swipe right to open)
const handleTabTouchStart = (e) => {
  touchStartX = e.touches[0].clientX
  touchStartY = e.touches[0].clientY
  isSwiping = false
}

const handleTabTouchMove = (e) => {
  if (!touchStartX) return

  const touchX = e.touches[0].clientX
  const touchY = e.touches[0].clientY
  const diffX = touchX - touchStartX
  const diffY = touchY - touchStartY

  // Check if horizontal swipe
  if (Math.abs(diffX) > Math.abs(diffY) && Math.abs(diffX) > 10) {
    isSwiping = true
  }
}

const handleTabTouchEnd = (e) => {
  if (!isSwiping) {
    touchStartX = 0
    touchStartY = 0
    return
  }

  const touchEndX = e.changedTouches[0].clientX
  const diff = touchEndX - touchStartX

  // Swipe right to open (when drawer is closed)
  if (diff > 50 && !props.modelValue) {
    openDrawer()
  }

  touchStartX = 0
  touchStartY = 0
  isSwiping = false
}
</script>

<style lang="scss" scoped>
.app-drawer {
  position: fixed;
  top: 0;
  bottom: 0;
  z-index: 1999; // Below sidebar (2000) but above content
  background-color: #ffffff;
  border-right: 1px solid #e0e0e0;
  transition: background-color 0.3s ease, border-color 0.3s ease, left 0.3s ease, width 0.3s ease;
  overflow: hidden;

  &--dark {
    background-color: #1e1e1e;
    border-right-color: #333333;
  }
}

.drawer-content {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
}

.drawer-header {
  padding: 16px 20px;
  border-bottom: 1px solid #e0e0e0;
  background-color: #ffffff;
  display: flex;
  align-items: center;
  overflow: visible;
  flex-shrink: 0;

  .app-drawer--dark & {
    background-color: #1e1e1e;
    border-bottom-color: #333333;
    color: #ffffff;
  }
}

.drawer-body {
  flex: 1;
  height: 100%;
}

.drawer-footer {
  border-top: 1px solid #e0e0e0;
  background-color: #ffffff;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;

  .app-drawer--dark & {
    background-color: #1e1e1e;
    border-top-color: #333333;
  }
}

.drawer-footer-slot {
  padding: 16px;
}

.drawer-tabs {
  width: 100%;
}

.drawer-tabs-container {
  width: 100%;

  :deep(.q-tabs__content) {
    justify-content: space-around;
  }

  :deep(.q-tab) {
    flex: 1;
    min-width: 0;
    padding: 12px 8px;
  }

  :deep(.q-tab__label) {
    font-size: 12px;
    font-weight: 500;
  }

  :deep(.q-tab__icon) {
    font-size: 24px;
    margin-bottom: 4px;
  }

  :deep(.q-tab--active) {
    .q-tab__label {
      font-weight: 600;
    }
  }

  .tab-with-badge {
    position: relative;
  }
}

/* Drawer File Tab */
.drawer-tab {
  position: fixed;
  top: 90px; /* 20px (sidebar tab top) + 60px (sidebar tab height) + 10px (gap) */
  z-index: 1998;
  width: 20px;
  height: 60px;
  background-color: #ffffff;
  border: 1px solid #e0e0e0;
  border-left: none;
  border-radius: 0 8px 8px 0;
  cursor: pointer;
  transition: background-color 0.3s ease, border-color 0.3s ease, left 0.3s ease;
  box-shadow: 2px 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;

  &__text {
    writing-mode: vertical-rl;
    text-orientation: mixed;
    font-size: 12px;
    font-weight: 500;
    color: #424242;
    letter-spacing: 1px;
  }

  &:hover {
    background-color: #f5f5f5;
  }

  &:active {
    background-color: #e0e0e0;
  }

  &--dark {
    background-color: #1e1e1e;
    border-color: #333333;

    .drawer-tab__text {
      color: #e0e0e0;
    }

    &:hover {
      background-color: #2a2a2a;
    }

    &:active {
      background-color: #333333;
    }
  }
}
</style>
