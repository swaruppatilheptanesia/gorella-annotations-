<template>
  <div class="login-otp-page">
    <div class="login-otp-container">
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
            <h2 class="step-title">Sign in with OTP</h2>
            <p class="step-subtitle">to continue to Gorealla</p>
          </div>

          <q-form @submit.prevent="handleSendOTP" class="login-form" greedy>
            <div class="form-group">
              <q-input
                v-model="otpForm.identifier"
                label="Mobile"
                type="text"
                outlined
                :rules="identifierRules"
                :loading="isLoading"
                lazy-rules
                autofocus
                @keyup.enter.prevent="handleSendOTP"
              />
            </div>

            <div class="form-footer">
              <q-btn
                flat
                dense
                no-caps
                color="primary"
                label="Sign in with password"
                @click="handlePasswordLogin"
                class="text-weight-medium"
                type="button"
              />

              <q-btn
                type="submit"
                label="Next"
                color="primary"
                unelevated
                no-caps
                :loading="isLoading"
                :disable="isLoading || !otpForm.identifier"
                class="next-btn"
              />
            </div>
          </q-form>
        </div>

        <!-- Step 2: OTP Input -->
        <div v-if="currentStep === 2" class="step-container">
          <div class="step-header">
            <h2 class="step-title">Enter verification code</h2>
            <div class="user-identifier">
              <span class="identifier-text">{{ otpForm.identifier }}</span>
              <q-btn
                flat
                dense
                no-caps
                color="primary"
                icon="edit"
                size="sm"
                @click="goBackToStep1"
                class="edit-btn"
                type="button"
              >
                <q-tooltip>Change identifier</q-tooltip>
              </q-btn>
            </div>
            <p class="step-subtitle q-mt-md">
              Check your {{ getOTPDeliveryMethod().toLowerCase() }} for a verification code
            </p>
          </div>

          <q-form @submit.prevent="handleVerifyOTP" class="login-form" greedy>
            <div class="form-group">
              <q-input
                v-model="otpForm.otp"
                label="Enter code"
                type="text"
                outlined
                :rules="otpRules"
                mask="######"
                :loading="isLoading"
                lazy-rules
                autofocus
                @keyup.enter.prevent="handleVerifyOTP"
              />
            </div>

            <div class="form-options">
              <q-checkbox
                v-model="otpForm.rememberMe"
                label="Remember me"
                color="primary"
                dense
                class="remember-checkbox"
              />
            </div>

            <div class="resend-section">
              <q-btn
                flat
                dense
                no-caps
                color="primary"
                label="Resend code"
                @click="handleResendOTP"
                :disable="resendTimer > 0 || isLoading"
                class="text-weight-medium"
                type="button"
              />
              <span v-if="resendTimer > 0" class="timer-text">
                ({{ resendTimer }}s)
              </span>
            </div>

            <div class="form-footer">
              <q-btn
                flat
                dense
                no-caps
                color="primary"
                label="Try another way"
                @click="handlePasswordLogin"
                class="text-weight-medium"
                type="button"
              />

              <q-btn
                type="submit"
                label="Verify"
                color="primary"
                unelevated
                no-caps
                :loading="isLoading"
                :disable="isLoading || !otpForm.otp || otpForm.otp.length !== 6"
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
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from 'stores/auth'
import { showSuccess, showError, showInfo } from 'src/utils/notification'
import { required, emailOrMobile, detectInputType } from 'src/utils/validation'
import { USER_TYPES } from 'src/constants/api.constants'
import authService from 'src/services/api/auth.service'

export default {
  name: 'LoginOTPPage',

  setup() {
    const router = useRouter()
    const route = useRoute()
    const authStore = useAuthStore()

    // Step management
    const currentStep = ref(1)

    // Detected user type (Internal User or Stakeholder)
    const detectedUserType = ref(null)

    // Form data
    const otpForm = ref({
      identifier: '',
      otp: '',
      rememberMe: false
    })

    // UI state
    const isLoading = computed(() => authStore.isLoading)
    const resendTimer = ref(0)
    let timerInterval = null

    // Validation rules
    const identifierRules = [
      required('Email or phone is required'),
      emailOrMobile('Please enter a valid email address or mobile number')
    ]

    const otpRules = [
      required('Code is required'),
      val => (val && val.length === 6) || 'Code must be 6 digits'
    ]

    // Check if user is redirected from another page
    const redirectPath = computed(() => {
      return route.query.redirect || '/dashboard'
    })

    // Get OTP delivery method based on identifier
    const getOTPDeliveryMethod = () => {
      const inputType = detectInputType(otpForm.value.identifier)
      return inputType === 'email' ? 'Email' : 'SMS'
    }

    // Initialize
    onMounted(async () => {
      // If already authenticated, redirect
      if (authStore.isAuthenticated) {
        router.push(redirectPath.value)
        return
      }

      // Pre-fill identifier if passed from login page
      if (route.query.emailOrPhone) {
        otpForm.value.identifier = route.query.emailOrPhone
      }
      if (route.query.mobile) {
        otpForm.value.identifier = route.query.mobile
      }
      if (route.query.email) {
        otpForm.value.identifier = route.query.email
      }

      // Store device info for tracking
      await authService.storeDeviceInfo()
    })

    // Cleanup timer
    onUnmounted(() => {
      if (timerInterval) {
        clearInterval(timerInterval)
      }
    })

    // Start resend timer
    const startResendTimer = () => {
      resendTimer.value = 60 // 60 seconds
      timerInterval = setInterval(() => {
        resendTimer.value--
        if (resendTimer.value <= 0) {
          clearInterval(timerInterval)
          timerInterval = null
        }
      }, 1000)
    }

    // Handle send OTP (Step 1)
    const handleSendOTP = async () => {
      if (!otpForm.value.identifier) {
        showError('Please enter your email or phone number')
        return
      }

      try {
        // Try Internal User first
        let result = await authStore.unifiedGenerateOTP({
          userType: USER_TYPES.USER,
          identifier: otpForm.value.identifier
        })

        // If Internal User fails, try Stakeholder
        if (!result.success) {
          result = await authStore.unifiedGenerateOTP({
            userType: USER_TYPES.STAKEHOLDER,
            identifier: otpForm.value.identifier
          })

          if (result.success) {
            detectedUserType.value = USER_TYPES.STAKEHOLDER
          }
        } else {
          detectedUserType.value = USER_TYPES.USER
        }

        if (result.success) {
          const deliveryMethod = getOTPDeliveryMethod()
          showSuccess(`Code sent to your ${deliveryMethod.toLowerCase()}`)
          currentStep.value = 2
          startResendTimer()
        } else {
          showError(result.message || 'Email or phone not registered. Please check and try again.')
        }
      } catch (error) {
        console.error('Send OTP error:', error)
        showError('An error occurred. Please try again.')
      }
    }

    // Go back to Step 1
    const goBackToStep1 = () => {
      currentStep.value = 1
      otpForm.value.otp = ''
      detectedUserType.value = null
      if (timerInterval) {
        clearInterval(timerInterval)
        timerInterval = null
      }
      resendTimer.value = 0
    }

    // Handle verify OTP and login (Step 2)
    const handleVerifyOTP = async () => {
      if (!otpForm.value.otp || otpForm.value.otp.length !== 6) {
        showError('Please enter the 6-digit code')
        return
      }

      try {
        // Use the detected user type from OTP generation
        const result = await authStore.unifiedOTPLogin({
          userType: detectedUserType.value,
          identifier: otpForm.value.identifier,
          otp: otpForm.value.otp,
          rememberMe: otpForm.value.rememberMe
        })

        if (result.success) {
          showSuccess('Login successful! Redirecting...')

          // Small delay for better UX
          setTimeout(() => {
            router.push(redirectPath.value)
          }, 500)
        } else {
          showError(result.message || 'Wrong code. Try again or resend the code.')
        }
      } catch (error) {
        console.error('OTP login error:', error)
        showError('An error occurred during login. Please try again.')
      }
    }

    // Handle resend OTP
    const handleResendOTP = async () => {
      if (resendTimer.value > 0) return

      try {
        const result = await authStore.unifiedGenerateOTP({
          userType: detectedUserType.value,
          identifier: otpForm.value.identifier
        })

        if (result.success) {
          showInfo('Code resent successfully')
          startResendTimer()
        } else {
          showError('Failed to resend code. Please try again.')
        }
      } catch (error) {
        console.error('Resend OTP error:', error)
        showError('An error occurred. Please try again.')
      }
    }

    // Handle password login
    const handlePasswordLogin = () => {
      const queryParams = {}

      if (otpForm.value.identifier) {
        const inputType = detectInputType(otpForm.value.identifier)
        if (inputType === 'email') {
          queryParams.email = otpForm.value.identifier
        } else {
          queryParams.mobile = otpForm.value.identifier
        }
      }

      router.push({
        name: 'login',
        query: queryParams
      })
    }

    return {
      currentStep,
      otpForm,
      isLoading,
      resendTimer,
      identifierRules,
      otpRules,
      getOTPDeliveryMethod,
      handleSendOTP,
      goBackToStep1,
      handleVerifyOTP,
      handleResendOTP,
      handlePasswordLogin
    }
  }
}
</script>

<style scoped>
.login-otp-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fff;
}

.login-otp-container {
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
  margin-bottom: 16px;
}

.remember-checkbox {
  font-size: 14px;
}

.resend-section {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 8px;
  margin-bottom: 24px;
}

.timer-text {
  font-size: 14px;
  color: #5f6368;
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

  .login-otp-container {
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
