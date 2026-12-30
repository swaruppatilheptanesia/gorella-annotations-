<template>
  <div class="forgot-password-page">
    <div class="forgot-password-container">
      <div class="forgot-card">
        <!-- Logo -->
        <!-- Logo -->
        <div class="logo-section">
          <img src="~/assets/gorealla-logo.png" alt="Gorealla Logo" class="logo-image" />
          <div class="seperator"></div>
          <h2 class="logo-text">Gorealla Developer</h2>
        </div>

        <!-- Step 1: Identifier Input -->
        <div v-if="currentStep === 1" class="step-container">
          <div class="step-header">
            <h2 class="step-title">Account recovery</h2>
            <p class="step-subtitle">Enter your email or phone to get started</p>
          </div>

          <q-form @submit.prevent="handleSendOTP" class="forgot-form" greedy>
            <div class="form-group">
              <q-input
                v-model="forgotForm.identifier"
                label="Email or phone"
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
                label="Sign in instead"
                @click="handleBackToLogin"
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
                :disable="isLoading || !forgotForm.identifier"
                class="next-btn"
              />
            </div>
          </q-form>
        </div>

        <!-- Step 2: OTP Verification -->
        <div v-if="currentStep === 2" class="step-container">
          <div class="step-header">
            <h2 class="step-title">Verify it's you</h2>
            <div class="user-identifier">
              <span class="identifier-text">{{ forgotForm.identifier }}</span>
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

          <q-form @submit.prevent="handleVerifyOTP" class="forgot-form" greedy>
            <div class="form-group">
              <q-input
                v-model="forgotForm.otp"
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
                @click="handleBackToLogin"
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
                :disable="isLoading || !forgotForm.otp || forgotForm.otp.length !== 6"
                class="next-btn"
              />
            </div>
          </q-form>
        </div>

        <!-- Step 3: New Password -->
        <div v-if="currentStep === 3" class="step-container">
          <div class="step-header">
            <h2 class="step-title">Create a strong password</h2>
            <div class="user-identifier">
              <span class="identifier-text">{{ forgotForm.identifier }}</span>
            </div>
            <p class="step-subtitle q-mt-md">
              Create a strong password with a mix of letters, numbers and symbols
            </p>
          </div>

          <q-form @submit.prevent="handleResetPassword" class="forgot-form" greedy>
            <div class="form-group">
              <q-input
                v-model="forgotForm.newPassword"
                label="New password"
                :type="showPassword ? 'text' : 'password'"
                outlined
                :rules="passwordRules"
                :loading="isLoading"
                lazy-rules
                autofocus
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

            <div class="form-group">
              <q-input
                v-model="forgotForm.confirmPassword"
                label="Confirm password"
                :type="showConfirmPassword ? 'text' : 'password'"
                outlined
                :rules="confirmPasswordRules"
                :loading="isLoading"
                lazy-rules
                @keyup.enter.prevent="handleResetPassword"
              >
                <template v-slot:append>
                  <q-icon
                    :name="showConfirmPassword ? 'visibility' : 'visibility_off'"
                    class="cursor-pointer"
                    @click="showConfirmPassword = !showConfirmPassword"
                  />
                </template>
              </q-input>
            </div>

            <!-- Password strength indicator -->
            <div class="password-info">
              <div class="info-item">
                <q-icon
                  :name="forgotForm.newPassword.length >= 6 ? 'check_circle' : 'radio_button_unchecked'"
                  :color="forgotForm.newPassword.length >= 6 ? 'positive' : 'grey-6'"
                  size="18px"
                />
                <span :class="forgotForm.newPassword.length >= 6 ? 'text-positive' : 'text-grey-7'">
                  At least 6 characters
                </span>
              </div>
              <div class="info-item">
                <q-icon
                  :name="hasNumber(forgotForm.newPassword) ? 'check_circle' : 'radio_button_unchecked'"
                  :color="hasNumber(forgotForm.newPassword) ? 'positive' : 'grey-6'"
                  size="18px"
                />
                <span :class="hasNumber(forgotForm.newPassword) ? 'text-positive' : 'text-grey-7'">
                  Contains a number
                </span>
              </div>
              <div class="info-item">
                <q-icon
                  :name="hasUpperCase(forgotForm.newPassword) ? 'check_circle' : 'radio_button_unchecked'"
                  :color="hasUpperCase(forgotForm.newPassword) ? 'positive' : 'grey-6'"
                  size="18px"
                />
                <span :class="hasUpperCase(forgotForm.newPassword) ? 'text-positive' : 'text-grey-7'">
                  Contains uppercase letter
                </span>
              </div>
              <div class="info-item">
                <q-icon
                  :name="hasSpecialChar(forgotForm.newPassword) ? 'check_circle' : 'radio_button_unchecked'"
                  :color="hasSpecialChar(forgotForm.newPassword) ? 'positive' : 'grey-6'"
                  size="18px"
                />
                <span :class="hasSpecialChar(forgotForm.newPassword) ? 'text-positive' : 'text-grey-7'">
                  Contains special character
                </span>
              </div>
            </div>

            <div class="form-footer">
              <q-btn
                flat
                dense
                no-caps
                color="primary"
                label="Sign in instead"
                @click="handleBackToLogin"
                class="text-weight-medium"
                type="button"
              />

              <q-btn
                type="submit"
                label="Change password"
                color="primary"
                unelevated
                no-caps
                :loading="isLoading"
                :disable="isLoading || !isPasswordValid()"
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
import { required, minLength, emailOrMobile, detectInputType } from 'src/utils/validation'
import { USER_TYPES } from 'src/constants/api.constants'
import authService from 'src/services/api/auth.service'

export default {
  name: 'ForgotPasswordPage',

  setup() {
    const router = useRouter()
    const route = useRoute()
    const authStore = useAuthStore()

    // Step management (1: identifier, 2: otp, 3: password)
    const currentStep = ref(1)

    // Detected user type (Internal User or Stakeholder)
    const detectedUserType = ref(null)

    // Form data
    const forgotForm = ref({
      identifier: '',
      otp: '',
      newPassword: '',
      confirmPassword: ''
    })

    // UI state
    const showPassword = ref(false)
    const showConfirmPassword = ref(false)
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

    const passwordRules = [
      required('Password is required'),
      minLength(6, 'Password must be at least 6 characters'),
      val => /[0-9]/.test(val) || 'Password must contain at least one number',
      val => /[A-Z]/.test(val) || 'Password must contain at least one uppercase letter',
      val => /[!@#$%^&*(),.?":{}|<>]/.test(val) || 'Password must contain at least one special character'
    ]

    const confirmPasswordRules = [
      required('Please confirm your password'),
      val => val === forgotForm.value.newPassword || 'Passwords do not match'
    ]

    // Password validation helpers
    const hasNumber = (password) => /[0-9]/.test(password)
    const hasUpperCase = (password) => /[A-Z]/.test(password)
    const hasSpecialChar = (password) => /[!@#$%^&*(),.?":{}|<>]/.test(password)

    const isPasswordValid = () => {
      return forgotForm.value.newPassword.length >= 6 &&
             hasNumber(forgotForm.value.newPassword) &&
             hasUpperCase(forgotForm.value.newPassword) &&
             hasSpecialChar(forgotForm.value.newPassword) &&
             forgotForm.value.newPassword === forgotForm.value.confirmPassword
    }

    // Get OTP delivery method based on identifier
    const getOTPDeliveryMethod = () => {
      const inputType = detectInputType(forgotForm.value.identifier)
      return inputType === 'email' ? 'Email' : 'SMS'
    }

    // Initialize
    onMounted(async () => {
      // Pre-fill identifier if passed from login page
      if (route.query.emailOrPhone) {
        forgotForm.value.identifier = route.query.emailOrPhone
      }
      if (route.query.mobile) {
        forgotForm.value.identifier = route.query.mobile
      }
      if (route.query.email) {
        forgotForm.value.identifier = route.query.email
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
      if (!forgotForm.value.identifier) {
        showError('Please enter your email or phone number')
        return
      }

      try {
        // Try Internal User first
        let result = await authStore.unifiedForgotPassword({
          userType: USER_TYPES.USER,
          identifier: forgotForm.value.identifier
        })

        // If Internal User fails, try Stakeholder
        if (!result.success) {
          result = await authStore.unifiedForgotPassword({
            userType: USER_TYPES.STAKEHOLDER,
            identifier: forgotForm.value.identifier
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
          showError(result.message || 'Email or phone not found. Please check and try again.')
        }
      } catch (error) {
        console.error('Send OTP error:', error)
        showError('An error occurred. Please try again.')
      }
    }

    // Go back to Step 1
    const goBackToStep1 = () => {
      currentStep.value = 1
      forgotForm.value.otp = ''
      forgotForm.value.newPassword = ''
      forgotForm.value.confirmPassword = ''
      detectedUserType.value = null
      if (timerInterval) {
        clearInterval(timerInterval)
        timerInterval = null
      }
      resendTimer.value = 0
    }

    // Handle verify OTP (Step 2)
    const handleVerifyOTP = async () => {
      if (!forgotForm.value.otp || forgotForm.value.otp.length !== 6) {
        showError('Please enter the 6-digit code')
        return
      }

      // Move to password step (we'll verify OTP during password reset)
      currentStep.value = 3
      showInfo('Now create your new password')
    }

    // Handle reset password (Step 3)
    const handleResetPassword = async () => {
      if (!isPasswordValid()) {
        showError('Please ensure your password meets all requirements')
        return
      }

      try {
        const result = await authStore.unifiedResetPassword({
          userType: detectedUserType.value,
          identifier: forgotForm.value.identifier,
          otp: forgotForm.value.otp,
          newPassword: forgotForm.value.newPassword
        })

        if (result.success) {
          showSuccess('Password changed successfully! Redirecting to sign in...')

          // Small delay for better UX
          setTimeout(() => {
            const inputType = detectInputType(forgotForm.value.identifier)
            const queryParams = {
              passwordReset: 'true'
            }

            if (inputType === 'email') {
              queryParams.email = forgotForm.value.identifier
            } else {
              queryParams.mobile = forgotForm.value.identifier
            }

            router.push({
              name: 'login',
              query: queryParams
            })
          }, 1500)
        } else {
          showError(result.message || 'Wrong code. Try again or resend the code.')
        }
      } catch (error) {
        console.error('Reset password error:', error)
        showError('An error occurred. Please try again.')
      }
    }

    // Handle resend OTP
    const handleResendOTP = async () => {
      if (resendTimer.value > 0) return

      try {
        const result = await authStore.unifiedForgotPassword({
          userType: detectedUserType.value,
          identifier: forgotForm.value.identifier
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

    // Handle back to login
    const handleBackToLogin = () => {
      const queryParams = {}

      if (forgotForm.value.identifier) {
        const inputType = detectInputType(forgotForm.value.identifier)
        if (inputType === 'email') {
          queryParams.email = forgotForm.value.identifier
        } else {
          queryParams.mobile = forgotForm.value.identifier
        }
      }

      router.push({
        name: 'login',
        query: queryParams
      })
    }

    return {
      currentStep,
      forgotForm,
      showPassword,
      showConfirmPassword,
      isLoading,
      resendTimer,
      identifierRules,
      otpRules,
      passwordRules,
      confirmPasswordRules,
      hasNumber,
      hasUpperCase,
      hasSpecialChar,
      isPasswordValid,
      getOTPDeliveryMethod,
      handleSendOTP,
      goBackToStep1,
      handleVerifyOTP,
      handleResetPassword,
      handleResendOTP,
      handleBackToLogin
    }
  }
}
</script>

<style scoped>
.forgot-password-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fff;
}

.forgot-password-container {
  width: 100%;
  max-width: 450px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  min-height: 100vh;
  justify-content: center;
}

.forgot-card {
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
.forgot-form {
  margin-top: 24px;
}

.form-group {
  margin-bottom: 24px;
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

/* Password Info */
.password-info {
  margin-top: -8px;
  margin-bottom: 24px;
  padding: 16px;
  background-color: #f8f9fa;
  border-radius: 8px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 14px;
}

.info-item:last-child {
  margin-bottom: 0;
}

/* Page Footer */
.page-footer {
  margin-top: 32px;
  width: 100%;
  max-width: 450px;
}

/* Responsive Design */
@media (max-width: 600px) {
  .forgot-card {
    border: none;
    padding: 24px 20px;
  }

  .forgot-password-container {
    padding: 0;
  }
}

/* Quasar Input Overrides */
.forgot-form :deep(.q-field__control) {
  height: 56px;
}

.forgot-form :deep(.q-field__label) {
  font-size: 16px;
  color: #5f6368;
}

.forgot-form :deep(.q-field__native) {
  font-size: 16px;
  color: #202124;
}

.forgot-form :deep(.q-field--outlined .q-field__control:hover:before) {
  border-color: #dadce0;
}

.forgot-form :deep(.q-field--outlined .q-field__control:before) {
  border-color: #dadce0;
}

.forgot-form :deep(.q-field--focused .q-field__control:before),
.forgot-form :deep(.q-field--focused .q-field__control:after) {
  border-color: #1a73e8;
}

/* Button Styles */
.forgot-form :deep(.q-btn) {
  text-transform: none;
  font-weight: 500;
}

.forgot-form :deep(.q-btn--flat) {
  color: #1a73e8;
}

.forgot-form :deep(.q-btn--unelevated) {
  background-color: #1a73e8;
}
</style>
