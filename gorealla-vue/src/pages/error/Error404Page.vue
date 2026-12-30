<template>
  <q-page class="flex flex-center error-page">
    <div class="error-container text-center">
      <!-- Error Icon -->
      <div class="error-icon-wrapper">
        <q-icon
          name="search_off"
          size="120px"
          color="warning"
          class="error-icon"
        />
      </div>

      <!-- Error Code -->
      <div class="error-code">
        404
      </div>

      <!-- Error Title -->
      <div class="error-title">
        Page Not Found
      </div>

      <!-- Error Message -->
      <div class="error-message">
        <p>Oops! The page you're looking for doesn't exist.</p>
        <p class="text-grey-7">
          It might have been moved, deleted, or the URL might be incorrect.
        </p>
      </div>

      <!-- Action Buttons -->
      <div class="error-actions">
        <q-btn
          unelevated
          color="primary"
          label="Go to Dashboard"
          icon="home"
          @click="goToDashboard"
          class="q-mr-sm"
        />
        <q-btn
          outline
          color="primary"
          label="Go Back"
          icon="arrow_back"
          @click="goBack"
        />
      </div>

      <!-- Search Functionality -->
      <div class="error-search">
        <q-card flat bordered class="search-card">
          <q-card-section>
            <div class="text-subtitle2 text-weight-medium q-mb-md">
              Looking for something specific?
            </div>
            <q-input
              v-model="searchQuery"
              outlined
              placeholder="Search pages, modules, or features..."
              dense
              @keyup.enter="performSearch"
            >
              <template v-slot:prepend>
                <q-icon name="search" />
              </template>
              <template v-slot:append>
                <q-btn
                  flat
                  dense
                  color="primary"
                  label="Search"
                  @click="performSearch"
                  :disable="!searchQuery"
                />
              </template>
            </q-input>
          </q-card-section>
        </q-card>
      </div>

      <!-- Quick Links -->
      <div class="error-quick-links">
        <q-card flat bordered class="quick-links-card">
          <q-card-section>
            <div class="text-subtitle2 text-weight-medium q-mb-md">
              Quick Links
            </div>
            <div class="quick-links-grid">
              <q-btn
                flat
                dense
                no-caps
                align="left"
                icon="dashboard"
                label="Dashboard"
                @click="navigateTo('/dashboard')"
                class="quick-link-btn"
              />
              <q-btn
                flat
                dense
                no-caps
                align="left"
                icon="folder_open"
                label="Projects"
                @click="navigateTo('/projects/dashboard')"
                class="quick-link-btn"
              />
              <q-btn
                flat
                dense
                no-caps
                align="left"
                icon="shopping_cart"
                label="Purchase"
                @click="navigateTo('/purchase/dashboard')"
                class="quick-link-btn"
              />
              <q-btn
                flat
                dense
                no-caps
                align="left"
                icon="point_of_sale"
                label="Sales"
                @click="navigateTo('/sales/dashboard')"
                class="quick-link-btn"
              />
              <q-btn
                flat
                dense
                no-caps
                align="left"
                icon="inventory"
                label="Inventory"
                @click="navigateTo('/inventory/dashboard')"
                class="quick-link-btn"
              />
              <q-btn
                flat
                dense
                no-caps
                align="left"
                icon="settings"
                label="Settings"
                @click="navigateTo('/settings/dashboard')"
                class="quick-link-btn"
              />
            </div>
          </q-card-section>
        </q-card>
      </div>

      <!-- Help Text -->
      <div class="error-help">
        <p class="text-grey-7 text-caption">
          If you continue to experience issues, please
          <a href="#" @click.prevent="contactSupport" class="text-primary">contact support</a>
        </p>
      </div>
    </div>
  </q-page>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useQuasar } from 'quasar'

const router = useRouter()
const $q = useQuasar()

const searchQuery = ref('')

function goToDashboard() {
  router.push({ name: 'dashboard' }).catch(() => {
    router.push('/')
  })
}

function goBack() {
  if (window.history.length > 1) {
    router.go(-1)
  } else {
    goToDashboard()
  }
}

function performSearch() {
  if (!searchQuery.value) return

  $q.notify({
    type: 'info',
    message: `Searching for: ${searchQuery.value}`,
    position: 'top',
    timeout: 2000
  })

  // TODO: Implement actual search functionality
  // For now, redirect to dashboard with search query
  router.push({
    name: 'dashboard',
    query: { search: searchQuery.value }
  })
}

function navigateTo(path) {
  router.push(path).catch(err => {
    console.error('Navigation error:', err)
    $q.notify({
      type: 'warning',
      message: 'This page is not available yet',
      position: 'top'
    })
  })
}

function contactSupport() {
  $q.dialog({
    title: 'Contact Support',
    message: 'How would you like to contact support?',
    options: {
      type: 'radio',
      model: 'email',
      items: [
        { label: 'Send Email', value: 'email' },
        { label: 'Call Support', value: 'phone' },
        { label: 'Open Help Center', value: 'help' }
      ]
    },
    cancel: true,
    persistent: false
  }).onOk(data => {
    if (data === 'email') {
      window.location.href = 'mailto:support@gorealla.com?subject=404 Page Not Found'
    } else if (data === 'phone') {
      $q.notify({
        type: 'info',
        message: 'Support: +1 (800) 123-4567',
        position: 'top',
        actions: [
          { label: 'Dismiss', color: 'white' }
        ]
      })
    } else if (data === 'help') {
      window.open('https://support.gorealla.com', '_blank')
    }
  })
}
</script>

<style scoped>
.error-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
}

.error-container {
  max-width: 600px;
  width: 100%;
}

.error-icon-wrapper {
  margin-bottom: 30px;
  animation: bounce 1s ease-in-out infinite;
}

.error-icon {
  filter: drop-shadow(0 4px 8px rgba(0, 0, 0, 0.1));
}

.error-code {
  font-size: 120px;
  font-weight: 800;
  line-height: 1;
  color: #ff9800;
  margin-bottom: 20px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
  animation: fadeInDown 0.6s ease-out;
}

.error-title {
  font-size: 32px;
  font-weight: 600;
  color: #37474f;
  margin-bottom: 20px;
  animation: fadeInUp 0.6s ease-out;
}

.error-message {
  font-size: 16px;
  color: #546e7a;
  margin-bottom: 40px;
  line-height: 1.6;
  animation: fadeIn 0.8s ease-out;
}

.error-message p {
  margin: 10px 0;
}

.error-actions {
  margin-bottom: 40px;
  animation: fadeIn 1s ease-out;
}

.error-search {
  margin-bottom: 30px;
  animation: fadeIn 1.2s ease-out;
}

.search-card {
  text-align: left;
  background: white;
  border-radius: 12px;
}

.error-quick-links {
  margin-bottom: 30px;
  animation: fadeIn 1.4s ease-out;
}

.quick-links-card {
  text-align: left;
  background: white;
  border-radius: 12px;
}

.quick-links-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.quick-link-btn {
  width: 100%;
  justify-content: flex-start;
}

.error-help {
  margin-top: 20px;
  animation: fadeIn 1.6s ease-out;
}

/* Animations */
@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

/* Dark mode support */
.body--dark .error-page {
  background: linear-gradient(135deg, #1a1a1a 0%, #2c3e50 100%);
}

.body--dark .error-title {
  color: #eceff1;
}

.body--dark .error-message {
  color: #b0bec5;
}

.body--dark .search-card,
.body--dark .quick-links-card {
  background: #263238;
  border-color: #37474f;
}

/* Responsive */
@media (max-width: 600px) {
  .error-code {
    font-size: 80px;
  }

  .error-title {
    font-size: 24px;
  }

  .error-message {
    font-size: 14px;
  }

  .error-icon-wrapper .error-icon {
    font-size: 80px !important;
  }

  .error-actions {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  .error-actions .q-btn {
    width: 100%;
    margin: 0 !important;
  }

  .quick-links-grid {
    grid-template-columns: 1fr;
  }
}
</style>
