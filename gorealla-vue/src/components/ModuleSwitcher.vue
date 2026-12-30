<template>
  <q-btn-dropdown
    flat
    round
    dense
    icon="apps"
    dropdown-icon="none"
    no-icon-animation
    menu-anchor="bottom middle"
    menu-self="top middle"
    :menu-offset="[0, 8]"
  >
    <template v-slot:default>
      <q-card flat class="module-switcher-container">
        <!-- Header -->
        <q-card-section class="module-switcher-header">
          <div class="text-subtitle2 text-weight-medium">Gorealla Modules</div>
        </q-card-section>

        <q-separator />

        <!-- Modules Grid -->
        <q-card-section class="module-grid-container">
          <div class="module-grid">
            <div
              v-for="module in modules"
              :key="module.id"
              class="module-item"
              @click="navigateToModule(module)"
              v-close-popup
            >
              <div class="module-icon-wrapper">
                <!-- Use image if available, otherwise use icon -->
                <img
                  v-if="module.imageUrl"
                  :src="module.imageUrl"
                  :alt="module.name"
                  class="module-icon"
                  @error="handleImageError($event, module)"
                />
                <q-icon
                  v-else
                  :name="module.icon"
                  size="48px"
                  :style="{ color: module.iconColor }"
                />
              </div>
              <div class="module-name">{{ module.name }}</div>
            </div>
          </div>
        </q-card-section>

        <q-separator />

        <!-- Footer (Optional) -->
        <q-card-section class="module-switcher-footer q-pt-sm q-pb-sm">
          <q-btn
            flat
            dense
            size="sm"
            label="More Apps"
            color="primary"
            @click="showMoreApps"
            v-close-popup
            class="full-width"
          />
        </q-card-section>
      </q-card>
    </template>
  </q-btn-dropdown>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useQuasar } from 'quasar'

// Props
// eslint-disable-next-line no-unused-vars
const props = defineProps({
  modules: {
    type: Array,
    required: true,
    validator: (modules) => {
      return modules.every(module =>
        module.id &&
        module.name &&
        (module.imageUrl || module.icon) &&
        module.route
      )
    }
  }
})

// Emits
const emit = defineEmits(['module-change', 'more-apps-click'])

// Composables
const router = useRouter()
const $q = useQuasar()

// Methods
function navigateToModule(module) {
  console.log('Navigating to module:', module)

  // Emit event before navigation
  emit('module-change', module)

  // Navigate to module route
  router.push(module.route).catch(err => {
    console.error('Navigation error:', err)
    $q.notify({
      type: 'warning',
      message: `Module route not configured: ${module.route}`,
      position: 'top'
    })
  })
}

function handleImageError(event, module) {
  console.warn('Image load failed for module:', module.name)
  // Stop trying to load the image to prevent infinite 404 errors
  event.target.style.display = 'none'
}

function showMoreApps() {
  emit('more-apps-click')

  // Navigate to all apps page or show notification
  $q.notify({
    type: 'info',
    message: 'More apps coming soon',
    position: 'top'
  })
}
</script>

<style scoped>
.module-switcher-container {
  width: 320px;
  max-height: 480px;
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
}

.module-switcher-header {
  padding: 16px 20px 12px;
}

.module-grid-container {
  max-height: 350px;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 8px;
}

.module-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  padding: 8px;
}

.module-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 16px 8px;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.2s ease;
  min-height: 96px;
  background-color: transparent;
}

.module-item:hover {
  background-color: rgba(0, 0, 0, 0.06);
}

.module-item:active {
  background-color: rgba(0, 0, 0, 0.1);
}

.module-icon-wrapper {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
  border-radius: 50%;
  overflow: hidden;
}

.module-icon {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
  border: 2px solid #2e7d32;
}

.module-name {
  font-size: 12px;
  text-align: center;
  line-height: 1.3;
  color: rgba(0, 0, 0, 0.87);
  word-break: break-word;
  max-width: 100%;
}

.module-switcher-footer {
  padding: 8px 12px;
}

/* Scrollbar styling */
.module-grid-container::-webkit-scrollbar {
  width: 8px;
}

.module-grid-container::-webkit-scrollbar-track {
  background: transparent;
}

.module-grid-container::-webkit-scrollbar-thumb {
  background-color: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
}

.module-grid-container::-webkit-scrollbar-thumb:hover {
  background-color: rgba(0, 0, 0, 0.3);
}

/* Dark mode support */
.body--dark .module-item:hover {
  background-color: rgba(255, 255, 255, 0.08);
}

.body--dark .module-item:active {
  background-color: rgba(255, 255, 255, 0.12);
}

.body--dark .module-name {
  color: rgba(255, 255, 255, 0.87);
}

.body--dark .module-grid-container::-webkit-scrollbar-thumb {
  background-color: rgba(255, 255, 255, 0.2);
}

.body--dark .module-grid-container::-webkit-scrollbar-thumb:hover {
  background-color: rgba(255, 255, 255, 0.3);
}

/* Responsive adjustments */
@media (max-width: 600px) {
  .module-switcher-container {
    width: 280px;
    max-height: 400px;
  }

  .module-grid {
    gap: 4px;
    padding: 4px;
  }

  .module-item {
    padding: 8px 4px;
    min-height: 80px;
  }

  .module-icon-wrapper {
    width: 64px;
    height: 64px;
  }

  .module-name {
    font-size: 11px;
  }
}
</style>
