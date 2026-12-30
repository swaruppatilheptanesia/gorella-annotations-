<template>
  <q-page class="flex flex-center error-page">
    <div class="error-container text-center">
      <!-- Error Icon -->
      <div class="error-icon-wrapper">
        <q-icon
          name="block"
          size="120px"
          color="negative"
          class="error-icon"
        />
      </div>

      <!-- Error Code -->
      <div class="error-code">
        403
      </div>

      <!-- Error Title -->
      <div class="error-title">
        Access Denied
      </div>

      <!-- Error Message -->
      <div class="error-message">
        <p>Sorry, you don't have permission to access this page.</p>
        <p class="text-grey-7">
          Please contact your administrator if you believe this is a mistake.
        </p>
      </div>

      <!-- Action Buttons -->
      <div class="error-actions">
        <q-btn
          unelevated
          color="primary"
          label="Go to Dashboard"
          icon="dashboard"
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

      <!-- Additional Info -->
      <div class="error-info">
        <q-card flat bordered class="info-card">
          <q-card-section>
            <div class="text-subtitle2 text-weight-medium q-mb-sm">
              Common Reasons for Access Denial:
            </div>
            <q-list dense>
              <q-item>
                <q-item-section avatar>
                  <q-icon name="check_circle" color="grey-6" size="xs" />
                </q-item-section>
                <q-item-section>
                  <q-item-label caption>Your user role doesn't have access to this module</q-item-label>
                </q-item-section>
              </q-item>
              <q-item>
                <q-item-section avatar>
                  <q-icon name="check_circle" color="grey-6" size="xs" />
                </q-item-section>
                <q-item-section>
                  <q-item-label caption>You need specific permissions to view this page</q-item-label>
                </q-item-section>
              </q-item>
              <q-item>
                <q-item-section avatar>
                  <q-icon name="check_circle" color="grey-6" size="xs" />
                </q-item-section>
                <q-item-section>
                  <q-item-label caption>Your account may have restricted access</q-item-label>
                </q-item-section>
              </q-item>
            </q-list>
          </q-card-section>
        </q-card>
      </div>

      <!-- Contact Support -->
      <div class="error-support">
        <q-btn
          flat
          dense
          color="primary"
          label="Contact Support"
          icon="support_agent"
          @click="contactSupport"
        />
      </div>
    </div>
  </q-page>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useQuasar } from 'quasar'

const router = useRouter()
const $q = useQuasar()

function goToDashboard() {
  router.push({ name: 'dashboard' }).catch(() => {
    // If dashboard route fails, go to root
    router.push('/')
  })
}

function goBack() {
  // Check if there's history to go back to
  if (window.history.length > 1) {
    router.go(-1)
  } else {
    goToDashboard()
  }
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
      window.location.href = 'mailto:support@gorealla.com?subject=Access Denied Issue'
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
  animation: shake 0.5s ease-in-out;
}

.error-icon {
  filter: drop-shadow(0 4px 8px rgba(0, 0, 0, 0.1));
}

.error-code {
  font-size: 120px;
  font-weight: 800;
  line-height: 1;
  color: #f44336;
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

.error-info {
  margin-bottom: 30px;
  animation: fadeIn 1.2s ease-out;
}

.info-card {
  text-align: left;
  background: white;
  border-radius: 12px;
}

.error-support {
  animation: fadeIn 1.4s ease-out;
}

/* Animations */
@keyframes shake {
  0%, 100% {
    transform: translateX(0);
  }
  10%, 30%, 50%, 70%, 90% {
    transform: translateX(-5px);
  }
  20%, 40%, 60%, 80% {
    transform: translateX(5px);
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

.body--dark .info-card {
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
}
</style>
