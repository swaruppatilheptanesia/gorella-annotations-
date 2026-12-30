<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-card">
        <!-- Logo -->
        <div class="logo-section">
          <img src="~/assets/gorealla-logo.png" alt="Gorealla Logo" class="logo-image" />
          <div class="seperator"></div>
          <h2 class="logo-text">For the People who build the World</h2>
        </div>

        <!-- Step 1: Identifier Input -->
        <div v-if="currentStep === 1" class="step-container">
          <div class="step-header">
            <h2 class="step-title">Sign in</h2>
            <p class="step-subtitle">to continue to Gorealla</p>
          </div>

          <q-form @submit="handleIdentifierSubmit" class="login-form" greedy>
            <div class="form-group">
              <q-input
                v-model="loginForm.identifier"
                label="Mobile"
                type="text"
                outlined
                :rules="identifierRules"
                :loading="isLoading"
                lazy-rules
                autofocus
                @keyup.enter="handleIdentifierSubmit"
              />
            </div>

            <div class="form-footer">
              <q-btn
                flat
                dense
                no-caps
                color="primary"
                label="Login with OTP"
                @click="handleLoginWithOTP"
                class="text-weight-medium"
              />

              <q-btn
                type="submit"
                label="Next"
                color="primary"
                unelevated
                no-caps
                :loading="isLoading"
                :disable="isLoading || !loginForm.identifier"
                class="next-btn"
              />
            </div>
          </q-form>
        </div>

        <!-- Step 2: Password Input -->
        <div v-if="currentStep === 2" class="step-container">
          <div class="step-header">
            <h2 class="step-title">Welcome</h2>
            <div class="user-identifier">
              <span class="identifier-text">{{ loginForm.identifier }}</span>
              <q-btn
                flat
                dense
                no-caps
                color="primary"
                icon="edit"
                size="sm"
                @click="goBackToStep1"
                class="edit-btn"
              >
                <q-tooltip>Change identifier</q-tooltip>
              </q-btn>
            </div>
          </div>

          <q-form @submit="handlePasswordSubmit" class="login-form" greedy>
            <div class="form-group">
              <q-input
                v-model="loginForm.password"
                label="Enter your password"
                :type="showPassword ? 'text' : 'password'"
                outlined
                :rules="passwordRules"
                :loading="isLoading"
                lazy-rules
                autofocus
                @keyup.enter="handlePasswordSubmit"
              >
                <template v-slot:append>
                  <q-icon
                    :name="showPassword ? 'visibility' : 'visibility_off'"
                    class="cursor-pointer"
                    @click="showPassword = !showPassword"
                  />
                </template>
              </q-input>
            </div>

            <div class="form-options">
              <q-checkbox
                v-model="loginForm.rememberMe"
                label="Remember me"
                color="primary"
                dense
                class="remember-checkbox"
              />
            </div>

            <div class="form-footer">
              <q-btn
                flat
                dense
                no-caps
                color="primary"
                label="Forgot password?"
                @click="handleForgotPassword"
                class="text-weight-medium"
              />

              <q-btn
                type="submit"
                label="Sign in"
                color="primary"
                unelevated
                no-caps
                :loading="isLoading"
                :disable="isLoading || !loginForm.password"
                class="next-btn"
              />
            </div>
          </q-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from 'stores/auth'
import { showSuccess, showError, showWarning } from 'src/utils/notification.js'
import { required, minLength, emailOrMobile } from 'src/utils/validation.js'
import { USER_TYPES } from 'src/constants/api.constants'
import authService from 'src/services/api/auth.service.js'

export default {
  name: 'LoginPage',

  setup() {
    const router = useRouter()
    const authStore = useAuthStore()

    // Step management
    const currentStep = ref(1)

    // Form data
    const loginForm = ref({
      identifier: '',
      password: '',
      rememberMe: false
    })

    // UI state
    const showPassword = ref(false)
    const isLoading = computed(() => authStore.isLoading)

    // Validation rules
    const identifierRules = [
      required('Email or phone is required'),
      emailOrMobile('Please enter a valid email address or mobile number')
    ]

    const passwordRules = [
      required('Password is required'),
      minLength(6, 'Password must be at least 6 characters')
    ]

    // Check if user is redirected from another page
    const redirectPath = computed(() => {
      return router.currentRoute.value.query.redirect || '/dashboard'
    })

    // Initialize
    onMounted(async () => {
      // If already authenticated, redirect
      if (authStore.isAuthenticated) {
        router.push(redirectPath.value)
        return
      }

      // Pre-fill identifier if passed from other pages
      if (router.currentRoute.value.query.mobile) {
        loginForm.value.identifier = router.currentRoute.value.query.mobile
      }
      if (router.currentRoute.value.query.email) {
        loginForm.value.identifier = router.currentRoute.value.query.email
      }

      // Show warning if redirected due to session expiry
      if (router.currentRoute.value.query.sessionExpired) {
        showWarning('Your session has expired. Please login again.')
      }

      // Store device info for tracking
      await authService.storeDeviceInfo()
    })

    // Handle identifier submission (Step 1)
    const handleIdentifierSubmit = () => {
      if (!loginForm.value.identifier) {
        showWarning('Please enter your email or phone number')
        return
      }

      // Move to step 2
      currentStep.value = 2
    }

    // Go back to Step 1
    const goBackToStep1 = () => {
      currentStep.value = 1
      loginForm.value.password = ''
      showPassword.value = false
    }

    // Handle password submission (Step 2)
    const handlePasswordSubmit = async () => {
      if (!loginForm.value.password) {
        showWarning('Please enter your password')
        return
      }

      try {
        // Try Internal User first
        let result = await authStore.unifiedLogin({
          userType: USER_TYPES.USER,
          identifier: loginForm.value.identifier,
          password: loginForm.value.password,
          rememberMe: loginForm.value.rememberMe
        })

        // If Internal User login fails, try Stakeholder
        if (!result.success) {
          result = await authStore.unifiedLogin({
            userType: USER_TYPES.STAKEHOLDER,
            identifier: loginForm.value.identifier,
            password: loginForm.value.password,
            rememberMe: loginForm.value.rememberMe
          })
        }

        if (result.success) {
          showSuccess('Login successful! Redirecting...')

          // Small delay for better UX
          setTimeout(() => {
            router.push(redirectPath.value)
          }, 500)
        } else {
          showError(result.message || 'Wrong password. Try again or click Forgot password to reset it.')
        }
      } catch (error) {
        console.error('Login error:', error)
        showError('An error occurred during login. Please try again.')
      }
    }

    // Handle forgot password
    const handleForgotPassword = () => {
      router.push({
        name: 'forgot-password',
        query: {
          emailOrPhone: loginForm.value.identifier
        }
      })
    }

    // Handle login with OTP
    const handleLoginWithOTP = () => {
      const queryParams = {}

      if (loginForm.value.identifier) {
        queryParams.emailOrPhone = loginForm.value.identifier
      }

      router.push({
        name: 'login-otp',
        query: queryParams
      })
    }

    return {
      currentStep,
      loginForm,
      showPassword,
      isLoading,
      identifierRules,
      passwordRules,
      handleIdentifierSubmit,
      goBackToStep1,
      handlePasswordSubmit,
      handleForgotPassword,
      handleLoginWithOTP
    }
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fff;
}

.login-container {
  width: 100%;
  max-width: 450px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  min-height: 100vh;
  justify-content: center;
}

.login-card {
  width: 100%;
  padding: 48px 40px 36px;
  border: 1px solid #dadce0;
  border-radius: 8px;
  background: white;
}

/* Logo Section */
.logo-section {
  text-align: center;
}

.logo-image {
  width: auto;
  max-width: 200px;
  height: auto;
  max-height: 60px;
  display: block;
  margin-left: auto;
  margin-right: auto;
}

.seperator {
  height: 1px;
  background-color: #262728;
  margin: 16px 0;
}

.logo-text {
  font-size: 18px;
  font-weight: 400;
  color: #202124;
  margin: 0;
  letter-spacing: 2;
}

/* Step Container */
.step-container {
  width: 100%;
}

.step-header {
  text-align: center;
  margin-bottom: 24px;
}

.step-title {
  font-size: 24px;
  font-weight: 400;
  color: #202124;
  margin: 0 0 8px 0;
}

.step-subtitle {
  font-size: 16px;
  font-weight: 400;
  color: #5f6368;
  margin: 0;
}

.user-identifier {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 8px;
  padding: 8px 16px;
  border: 1px solid #dadce0;
  border-radius: 16px;
  background-color: #f8f9fa;
  width: fit-content;
  margin-left: auto;
  margin-right: auto;
}

.identifier-text {
  font-size: 14px;
  color: #5f6368;
  font-weight: 500;
}

.edit-btn {
  min-height: 24px;
  padding: 0 4px;
}

/* Form */
.login-form {
  margin-top: 24px;
}

.form-group {
  margin-bottom: 24px;
}

.form-options {
  margin-bottom: 24px;
}

.remember-checkbox {
  font-size: 14px;
}

.form-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 32px;
}

.next-btn {
  height: 36px;
  padding: 0 24px;
  font-size: 14px;
  font-weight: 500;
  text-transform: none;
}

/* Page Footer */
.page-footer {
  margin-top: 32px;
  width: 100%;
  max-width: 450px;
}

/* Responsive Design */
@media (max-width: 600px) {
  .login-card {
    border: none;
    padding: 24px 20px;
  }

  .login-container {
    padding: 0;
  }
}

/* Quasar Input Overrides */
.login-form :deep(.q-field__control) {
  height: 56px;
}

.login-form :deep(.q-field__label) {
  font-size: 16px;
  color: #5f6368;
}

.login-form :deep(.q-field__native) {
  font-size: 16px;
  color: #202124;
}

.login-form :deep(.q-field--outlined .q-field__control:hover:before) {
  border-color: #dadce0;
}

.login-form :deep(.q-field--outlined .q-field__control:before) {
  border-color: #dadce0;
}

.login-form :deep(.q-field--focused .q-field__control:before),
.login-form :deep(.q-field--focused .q-field__control:after) {
  border-color: #1a73e8;
}

/* Button Styles */
.login-form :deep(.q-btn) {
  text-transform: none;
  font-weight: 500;
}

.login-form :deep(.q-btn--flat) {
  color: #1a73e8;
}

.login-form :deep(.q-btn--unelevated) {
  background-color: #1a73e8;
}

/* Checkbox Styles */
.remember-checkbox :deep(.q-checkbox__label) {
  color: #5f6368;
  font-size: 14px;
}
</style>
