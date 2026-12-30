<template>
  <div>
    <!-- Sidebar -->
    <div
      ref="sidebarRef"
      class="app-sidebar"
      :class="{
        'app-sidebar--dark': $q.dark.isActive,
        'app-sidebar--collapsed': isCollapsed
      }"
      @touchstart="handleTouchStart"
      @touchmove="handleTouchMove"
      @touchend="handleTouchEnd"
    >
      <!-- Top Section: Logo and Expand Arrow -->
      <div class="app-sidebar__top">
        <!-- Logo - Icon Type -->
        <q-btn
          v-if="config.logo.type === 'icon'"
          flat
          dense
          round
          :icon="config.logo.icon"
          class="app-sidebar__logo"
          @click="config.logo.clickEvent"
        >
          <q-tooltip v-if="config.logo.tooltip" anchor="center right" self="center left">
            {{ config.logo.tooltip }}
          </q-tooltip>
        </q-btn>

        <!-- Logo - Image Type -->
        <div
          v-else-if="config.logo.type === 'image'"
          class="app-sidebar__logo app-sidebar__logo--image"
          @click="config.logo.clickEvent"
        >
          <q-avatar size="48px" class="cursor-pointer">
            <img :src="config.logo.image" :alt="config.logo.tooltip || 'logo'">
          </q-avatar>
          <q-tooltip v-if="config.logo.tooltip" anchor="center right" self="center left">
            {{ config.logo.tooltip }}
          </q-tooltip>
        </div>

        <!-- Double Chevron Collapse Button -->
        <q-btn
          flat
          dense
          round
          :icon="isCollapsed ? 'keyboard_double_arrow_right' : 'keyboard_double_arrow_left'"
          class="app-sidebar__collapse"
          @click="toggleSidebar"
        >
          <q-tooltip anchor="center right" self="center left">
            {{ isCollapsed ? 'Expand sidebar' : 'Collapse sidebar' }}
          </q-tooltip>
        </q-btn>
      </div>

      <!-- Middle Section: Main Items -->
      <div class="app-sidebar__middle">
        <template v-for="item in visibleItems" :key="item.id">
          <!-- Separator -->
          <div
            v-if="item.type === 'separator'"
            class="app-sidebar__separator"
          />

          <!-- Icon Item -->
          <q-btn
            v-else-if="item.type === 'icon'"
            flat
            dense
            round
            :icon="item.icon"
            :disable="item.disabled"
            class="app-sidebar__item"
            :class="{ 'app-sidebar__item--disabled': item.disabled }"
            @click="handleItemClick(item)"
          >
            <q-badge
              v-if="item.badge"
              color="red"
              floating
            >
              {{ item.badge }}
            </q-badge>
            <q-tooltip v-if="item.tooltip" anchor="center right" self="center left">
              {{ item.tooltip }}
            </q-tooltip>
          </q-btn>

          <!-- Image Item -->
          <div
            v-else-if="item.type === 'image'"
            class="app-sidebar__item app-sidebar__item--image"
            :class="{ 'app-sidebar__item--disabled': item.disabled }"
            @click="!item.disabled && handleItemClick(item)"
          >
            <q-avatar size="40px" :class="{ 'cursor-pointer': !item.disabled }">
              <img :src="item.src" :alt="item.tooltip || 'sidebar item'">
            </q-avatar>
            <q-badge
              v-if="item.badge"
              color="red"
              floating
            >
              {{ item.badge }}
            </q-badge>
            <q-tooltip v-if="item.tooltip" anchor="center right" self="center left">
              {{ item.tooltip }}
            </q-tooltip>
          </div>
        </template>
      </div>

      <!-- Bottom Section: Module Switcher and Pinned Item -->
      <div class="app-sidebar__bottom">
        <!-- Module Switcher -->
        <ModuleSwitcher />

        <!-- Icon Bottom Item -->
        <q-btn
          v-if="config.bottomItem && !config.bottomItem.hidden && config.bottomItem.type === 'icon'"
          flat
          dense
          round
          :icon="config.bottomItem.icon"
          :disable="config.bottomItem.disabled"
          class="app-sidebar__item"
          :class="{ 'app-sidebar__item--disabled': config.bottomItem.disabled }"
          @click="handleItemClick(config.bottomItem)"
        >
          <q-badge
            v-if="config.bottomItem.badge"
            color="red"
            floating
          >
            {{ config.bottomItem.badge }}
          </q-badge>
          <q-tooltip v-if="config.bottomItem.tooltip" anchor="center right" self="center left">
            {{ config.bottomItem.tooltip }}
          </q-tooltip>
        </q-btn>

        <!-- Image Bottom Item -->
        <div
          v-else-if="config.bottomItem && !config.bottomItem.hidden && config.bottomItem.type === 'image'"
          class="app-sidebar__item app-sidebar__item--image"
          :class="{ 'app-sidebar__item--disabled': config.bottomItem.disabled }"
          @click="!config.bottomItem.disabled && handleItemClick(config.bottomItem)"
        >
          <q-avatar size="40px" :class="{ 'cursor-pointer': !config.bottomItem.disabled }">
            <img :src="config.bottomItem.src" :alt="config.bottomItem.tooltip || 'bottom item'">
          </q-avatar>
          <q-badge
            v-if="config.bottomItem.badge"
            color="red"
            floating
          >
            {{ config.bottomItem.badge }}
          </q-badge>
          <q-tooltip v-if="config.bottomItem.tooltip" anchor="center right" self="center left">
            {{ config.bottomItem.tooltip }}
          </q-tooltip>
        </div>
      </div>
    </div>

    <!-- Vertical Tab (visible only when collapsed) -->
    <div
      v-if="isCollapsed"
      ref="tabRef"
      class="sidebar-tab"
      :class="{ 'sidebar-tab--dark': $q.dark.isActive }"
      @click="toggleSidebar"
      @touchstart="handleTabTouchStart"
      @touchmove="handleTabTouchMove"
      @touchend="handleTabTouchEnd"
    >
      <span class="sidebar-tab__text">Bar</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useQuasar } from 'quasar'
import ModuleSwitcher from './ModuleSwitcher.vue'

const $q = useQuasar()

const props = defineProps({
  config: {
    type: Object,
    required: true,
    validator: (value) => {
      return value.logo && Array.isArray(value.items)
    }
  },
  collapsed: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:collapsed'])

// Refs
const sidebarRef = ref(null)
const tabRef = ref(null)

// State
const isCollapsed = ref(props.collapsed)

// Touch gesture handling
let touchStartX = 0
let touchStartY = 0
let isSwiping = false

// Filter out hidden items
const visibleItems = computed(() => {
  return props.config.items.filter(item => !item.hidden)
})

// Handle item click
const handleItemClick = (item) => {
  if (item.disabled) return
  if (item.clickEvent && typeof item.clickEvent === 'function') {
    item.clickEvent(item)
  }
}

// Toggle sidebar
const toggleSidebar = () => {
  isCollapsed.value = !isCollapsed.value
  emit('update:collapsed', isCollapsed.value)
}

// Sidebar touch handlers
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

  // Swipe left to collapse (when expanded)
  if (diff < -50 && !isCollapsed.value) {
    toggleSidebar()
  }

  touchStartX = 0
  touchStartY = 0
  isSwiping = false
}

// Tab touch handlers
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

  // Swipe right to expand (when collapsed)
  if (diff > 50 && isCollapsed.value) {
    toggleSidebar()
  }

  touchStartX = 0
  touchStartY = 0
  isSwiping = false
}
</script>

<style lang="scss" scoped>
.app-sidebar {
  position: fixed;
  left: 0;
  top: 0;
  z-index: 2000;
  width: 80px;
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #ffffff;
  border-right: 1px solid #e0e0e0;
  transition: transform 0.3s ease, background-color 0.3s ease, border-color 0.3s ease;
  transform: translateX(0);

  &--dark {
    background-color: #1e1e1e;
    border-right-color: #333333;
  }

  &--collapsed {
    transform: translateX(-80px);
  }

  &__top {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 16px 0;
    gap: 8px;
    border-bottom: 1px solid #e0e0e0;

    .app-sidebar--dark & {
      border-bottom-color: #333333;
    }
  }

  &__logo,
  &__collapse {
    width: 48px;
    height: 48px;

    &--image {
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
    }

    .app-sidebar--dark & {
      color: #e0e0e0;
    }
  }

  &__middle {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 16px 0;
    gap: 12px;
    overflow-y: auto;

    /* Custom scrollbar */
    &::-webkit-scrollbar {
      width: 4px;
    }

    &::-webkit-scrollbar-track {
      background: transparent;
    }

    &::-webkit-scrollbar-thumb {
      background: #bdbdbd;
      border-radius: 4px;

      .app-sidebar--dark & {
        background: #555555;
      }
    }
  }

  &__separator {
    width: 48px;
    height: 1px;
    background-color: #e0e0e0;

    .app-sidebar--dark & {
      background-color: #333333;
    }
  }

  &__item {
    width: 48px;
    height: 48px;
    position: relative;

    &--image {
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
    }

    &--disabled {
      opacity: 0.4;
      cursor: not-allowed !important;
      pointer-events: none;
    }

    .app-sidebar--dark & {
      color: #e0e0e0;
    }
  }

  &__bottom {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 16px 0;
    gap: 12px;
    border-top: 1px solid #e0e0e0;

    .app-sidebar--dark & {
      border-top-color: #333333;
    }
  }
}

/* Vertical Tab */
.sidebar-tab {
  position: fixed;
  left: 0;
  top: 20px;
  z-index: 2001;
  width: 20px;
  height: 60px;
  background-color: #ffffff;
  border: 1px solid #e0e0e0;
  border-left: none;
  border-radius: 0 8px 8px 0;
  cursor: pointer;
  transition: background-color 0.3s ease, border-color 0.3s ease;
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

    .sidebar-tab__text {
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

/* Responsive adjustments for mobile */
@media (max-width: 768px) {
  .app-sidebar {
    width: 60px;

    &--collapsed {
      transform: translateX(-60px);
    }

    &__logo,
    &__expand,
    &__item,
    &__separator {
      transform: scale(0.9);
    }
  }
}
</style>
