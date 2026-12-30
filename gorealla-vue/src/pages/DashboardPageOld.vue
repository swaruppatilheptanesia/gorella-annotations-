<template>
  <q-page class="dashboard-page">
    <div class="dashboard-container">
      <div class="module-cards-grid">
        <div
          v-for="module in enabledModules"
          :key="module.id"
          class="module-card"
          :style="{ backgroundImage: `url(${module.cardImage})` }"
          @click="navigateToModule(module)"
        >
          <div class="module-card-content">
            <!-- <h2 class="module-title">{{ module.title }}</h2> -->
            <h2 class="module-title">{{ module.subtitle }}</h2>
            <!-- <p class="module-description">{{ module.description }}</p> -->
          </div>
        </div>
      </div>
    </div>
  </q-page>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { getEnabledModules } from 'src/config/modules'

const router = useRouter()

const enabledModules = computed(() => getEnabledModules())

function navigateToModule(module) {
  router.push(module.route)
}
</script>

<style scoped>
.dashboard-page {
  background-color: #1a5f4f;
  min-height: 100vh;
  padding: 40px 20px;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
}

.dashboard-container {
  max-width: 1400px;
  margin: 0 auto;
  padding-bottom: 40px;
}

.module-cards-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.module-card {
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  border-radius: 16px;
  aspect-ratio: 3 / 4;
  cursor: pointer;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  position: relative;
  overflow: hidden;
}

/* .module-card::before {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 50%;
  background: rgba(255, 255, 255, 0.5);
  z-index: 1;
  transition: background 0.3s ease;
}

.module-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
}

.module-card:hover::before {
  background: rgba(255, 255, 255, 0.7);
} */

.module-card-content {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  z-index: 2;
  padding: 42px 24px;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
}

.module-title {
  font-size: 32px;
  font-weight: 700;
  color: white;
  margin: 0 0 8px 0;
}

.module-subtitle {
  font-size: 18px;
  font-weight: 600;
  color: wheat;
  font-style: italic;
  margin: 0 0 16px 0;
}

.module-description {
  font-size: 18px;
  font-weight: 400;
  line-height: 1.6;
  color: #5a0863;
  margin: 0;
}

/* Responsive Design */
@media (max-width: 1200px) {
  .module-cards-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
  }
}

@media (max-width: 768px) {
  .dashboard-page {
    padding: 20px 16px;
  }

  .dashboard-container {
    padding-bottom: 60px;
  }

  .module-cards-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .module-card-content {
    padding: 24px 20px;
  }

  .module-title {
    font-size: 28px;
  }

  .module-subtitle {
    font-size: 16px;
  }

  .module-description {
    font-size: 14px;
  }
}
</style>
