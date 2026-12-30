<template>
  <div class="module-switcher">
    <q-btn
      flat
      dense
      round
      icon="apps"
      class="module-switcher__trigger"
    >
      <q-tooltip anchor="center right" self="center left">
        Gorealla Modules
      </q-tooltip>

      <q-menu
        anchor="center right"
        self="center left"
        :offset="[8, 0]"
        class="module-switcher__menu"
      >
        <div
          class="module-switcher__content"
          :class="{ 'module-switcher__content--dark': $q.dark.isActive }"
        >
          <!-- Header -->
          <div class="module-switcher__header">
            <span class="module-switcher__title">Gorealla Modules</span>
          </div>

          <!-- Module Grid -->
          <div class="module-switcher__grid">
            <div
              v-for="module in enabledModules"
              :key="module.id"
              class="module-switcher__item"
              @click="handleModuleClick(module)"
            >
              <div class="module-switcher__icon-wrapper">
                <img
                  :src="module.imageUrl"
                  :alt="module.name"
                  class="module-switcher__icon"
                />
              </div>
              <span class="module-switcher__name">{{ module.name }}</span>
            </div>
          </div>
        </div>
      </q-menu>
    </q-btn>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useQuasar } from 'quasar'
import { getEnabledModules } from 'src/config/modules.js'

const $q = useQuasar()
const router = useRouter()

// Get enabled modules from config
const enabledModules = computed(() => getEnabledModules())

// Handle module click
const handleModuleClick = (module) => {
  if (module.route) {
    router.push(module.route)
  }
}
</script>

<style lang="scss" scoped>
.module-switcher {
  position: relative;

  &__trigger {
    width: 48px;
    height: 48px;

    .app-sidebar--dark & {
      color: #e0e0e0;
    }
  }

  &__menu {
    .q-menu {
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
      border-radius: 8px;
    }
  }

  &__content {
    width: 320px;
    background-color: #ffffff;
    border-radius: 8px;
    padding: 16px;

    &--dark {
      background-color: #1e1e1e;
      color: #e0e0e0;
    }
  }

  &__header {
    padding-bottom: 16px;
    border-bottom: 1px solid #e0e0e0;
    margin-bottom: 16px;

    .module-switcher__content--dark & {
      border-bottom-color: #333333;
    }
  }

  &__title {
    font-size: 16px;
    font-weight: 600;
    color: #212121;

    .module-switcher__content--dark & {
      color: #e0e0e0;
    }
  }

  &__grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 20px;
  }

  &__item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    padding: 8px;
    border-radius: 8px;
    transition: background-color 0.2s ease;

    &:hover {
      background-color: #f5f5f5;

      .module-switcher__content--dark & {
        background-color: #2a2a2a;
      }
    }

    &:active {
      background-color: #e0e0e0;

      .module-switcher__content--dark & {
        background-color: #333333;
      }
    }
  }

  &__icon-wrapper {
    width: 64px;
    height: 64px;
    border-radius: 50%;
    overflow: hidden;
    display: flex;
    align-items: center;
    justify-content: center;
    border: 2px solid #e0e0e0;

    .module-switcher__content--dark & {
      border-color: #333333;
    }
  }

  &__icon {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  &__name {
    font-size: 13px;
    font-weight: 500;
    color: #424242;
    text-align: center;

    .module-switcher__content--dark & {
      color: #e0e0e0;
    }
  }
}
</style>
