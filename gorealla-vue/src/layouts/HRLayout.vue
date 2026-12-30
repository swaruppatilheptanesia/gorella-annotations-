<template>
  <q-layout view="lHh Lpr lFf">
    <q-header elevated>
      <q-toolbar>
        <q-btn flat dense round icon="menu" aria-label="Menu" @click="toggleLeftDrawer" />
        <q-toolbar-title>Human Resources</q-toolbar-title>

        <div class="row items-center q-gutter-sm">
          <ModuleSwitcher :modules="enabledModules" @module-change="handleModuleChange" @more-apps-click="handleMoreAppsClick" />
          <q-btn flat round dense icon="notifications">
            <q-badge v-if="unreadCount > 0" color="negative" floating rounded>{{ unreadCount > 99 ? '99+' : unreadCount }}</q-badge>
            <q-tooltip>Notifications</q-tooltip>
          </q-btn>
          <q-btn-dropdown flat round dense no-icon-animation>
            <template v-slot:label>
              <q-avatar size="32px" color="primary" text-color="white">
                <span>{{ userInitials }}</span>
              </q-avatar>
            </template>
            <q-list style="min-width: 280px">
              <q-item>
                <q-item-section avatar>
                  <q-avatar size="48px" color="primary" text-color="white">
                    <span>{{ userInitials }}</span>
                  </q-avatar>
                </q-item-section>
                <q-item-section>
                  <q-item-label class="text-weight-medium">{{ user?.fullName || 'User' }}</q-item-label>
                  <q-item-label caption>{{ user?.email }}</q-item-label>
                </q-item-section>
              </q-item>
              <q-separator />
              <q-item clickable v-close-popup @click="handleLogout">
                <q-item-section avatar><q-icon name="logout" color="negative" /></q-item-section>
                <q-item-section><q-item-label class="text-negative">Sign Out</q-item-label></q-item-section>
              </q-item>
            </q-list>
          </q-btn-dropdown>
        </div>
      </q-toolbar>
    </q-header>

    <q-drawer v-model="leftDrawerOpen" show-if-above bordered>
      <q-list>
        <q-item-label header>HR Module</q-item-label>

        <q-item clickable :active="$route.path === '/hr/dashboard'" active-class="text-primary bg-blue-1" @click="navigateTo('/hr/dashboard')">
          <q-item-section avatar><q-icon name="dashboard" /></q-item-section>
          <q-item-section>
            <q-item-label>Dashboard</q-item-label>
            <q-item-label caption>HR overview</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>Employee Management</q-item-label>

        <q-item clickable :active="$route.path === '/hr/employees'" active-class="text-primary bg-blue-1" @click="navigateTo('/hr/employees')">
          <q-item-section avatar><q-icon name="people" /></q-item-section>
          <q-item-section>
            <q-item-label>Employees</q-item-label>
            <q-item-label caption>Employee directory</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/hr/recruitment'" active-class="text-primary bg-blue-1" @click="navigateTo('/hr/recruitment')">
          <q-item-section avatar><q-icon name="work" /></q-item-section>
          <q-item-section>
            <q-item-label>Recruitment</q-item-label>
            <q-item-label caption>Hiring & onboarding</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/hr/organization'" active-class="text-primary bg-blue-1" @click="navigateTo('/hr/organization')">
          <q-item-section avatar><q-icon name="account_tree" /></q-item-section>
          <q-item-section>
            <q-item-label>Organization</q-item-label>
            <q-item-label caption>Org structure</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>Attendance & Leave</q-item-label>

        <q-item clickable :active="$route.path === '/hr/attendance'" active-class="text-primary bg-blue-1" @click="navigateTo('/hr/attendance')">
          <q-item-section avatar><q-icon name="schedule" /></q-item-section>
          <q-item-section>
            <q-item-label>Attendance</q-item-label>
            <q-item-label caption>Time tracking</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/hr/leave'" active-class="text-primary bg-blue-1" @click="navigateTo('/hr/leave')">
          <q-item-section avatar><q-icon name="beach_access" /></q-item-section>
          <q-item-section>
            <q-item-label>Leave Management</q-item-label>
            <q-item-label caption>Leave requests</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/hr/timesheet'" active-class="text-primary bg-blue-1" @click="navigateTo('/hr/timesheet')">
          <q-item-section avatar><q-icon name="access_time" /></q-item-section>
          <q-item-section>
            <q-item-label>Timesheets</q-item-label>
            <q-item-label caption>Work hours</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>Payroll & Benefits</q-item-label>

        <q-item clickable :active="$route.path === '/hr/payroll'" active-class="text-primary bg-blue-1" @click="navigateTo('/hr/payroll')">
          <q-item-section avatar><q-icon name="attach_money" /></q-item-section>
          <q-item-section>
            <q-item-label>Payroll</q-item-label>
            <q-item-label caption>Salary processing</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/hr/benefits'" active-class="text-primary bg-blue-1" @click="navigateTo('/hr/benefits')">
          <q-item-section avatar><q-icon name="card_giftcard" /></q-item-section>
          <q-item-section>
            <q-item-label>Benefits</q-item-label>
            <q-item-label caption>Employee benefits</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>Performance</q-item-label>

        <q-item clickable :active="$route.path === '/hr/performance'" active-class="text-primary bg-blue-1" @click="navigateTo('/hr/performance')">
          <q-item-section avatar><q-icon name="stars" /></q-item-section>
          <q-item-section>
            <q-item-label>Performance</q-item-label>
            <q-item-label caption>Reviews & appraisals</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/hr/training'" active-class="text-primary bg-blue-1" @click="navigateTo('/hr/training')">
          <q-item-section avatar><q-icon name="school" /></q-item-section>
          <q-item-section>
            <q-item-label>Training</q-item-label>
            <q-item-label caption>Learning & development</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/hr/reports'" active-class="text-primary bg-blue-1" @click="navigateTo('/hr/reports')">
          <q-item-section avatar><q-icon name="analytics" /></q-item-section>
          <q-item-section>
            <q-item-label>HR Reports</q-item-label>
            <q-item-label caption>Analytics</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>Quick Actions</q-item-label>

        <q-item clickable @click="addEmployee">
          <q-item-section avatar><q-icon name="person_add" color="positive" /></q-item-section>
          <q-item-section>
            <q-item-label>Add Employee</q-item-label>
            <q-item-label caption>New hire</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable @click="approveLeave">
          <q-item-section avatar><q-icon name="check_circle" color="secondary" /></q-item-section>
          <q-item-section>
            <q-item-label>Approve Leave</q-item-label>
            <q-item-label caption>Leave requests</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable @click="processPayroll">
          <q-item-section avatar><q-icon name="payment" color="info" /></q-item-section>
          <q-item-section>
            <q-item-label>Process Payroll</q-item-label>
            <q-item-label caption>Run payroll</q-item-label>
          </q-item-section>
        </q-item>
      </q-list>
    </q-drawer>

    <q-page-container>
      <router-view />
    </q-page-container>

    <q-dialog v-model="logoutDialog" persistent>
      <q-card style="min-width: 350px">
        <q-card-section class="row items-center q-pb-none">
          <div class="text-h6">Sign Out</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>
        <q-card-section><div class="text-body2">Are you sure you want to sign out?</div></q-card-section>
        <q-card-actions align="right">
          <q-btn flat label="Cancel" color="primary" v-close-popup />
          <q-btn flat label="Sign Out" color="negative" @click="confirmLogout" />
        </q-card-actions>
      </q-card>
    </q-dialog>
  </q-layout>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from 'stores/auth'
import { useQuasar } from 'quasar'
import ModuleSwitcher from 'components/ModuleSwitcher.vue'
import { getEnabledModules } from 'src/config/modules'

const router = useRouter()
const authStore = useAuthStore()
const $q = useQuasar()

const leftDrawerOpen = ref(false)
const logoutDialog = ref(false)
const unreadCount = ref(0)

const user = computed(() => authStore.user)
const userInitials = computed(() => {
  if (!user.value?.fullName) return 'U'
  const names = user.value.fullName.split(' ')
  return names.length >= 2 ? (names[0][0] + names[names.length - 1][0]).toUpperCase() : names[0][0].toUpperCase()
})
const enabledModules = computed(() => getEnabledModules())

function toggleLeftDrawer() { leftDrawerOpen.value = !leftDrawerOpen.value }
function navigateTo(path) {
  router.push(path)
  if ($q.screen.lt.md) leftDrawerOpen.value = false
}
function handleModuleChange(module) {
  $q.notify({ type: 'info', message: `Switching to ${module.name}`, position: 'top', timeout: 1000 })
}
function handleMoreAppsClick() { console.log('More apps clicked') }
function handleLogout() { logoutDialog.value = true }

async function confirmLogout() {
  try {
    $q.loading.show({ message: 'Signing out...' })
    await authStore.logout()
    $q.notify({ type: 'positive', message: 'Signed out successfully', position: 'top' })
    router.push({ name: 'login' })
  } catch (error) {
    $q.notify({ type: 'negative', message: error.message || 'Sign out failed', position: 'top' })
  } finally {
    $q.loading.hide()
    logoutDialog.value = false
  }
}

function addEmployee() { $q.notify({ type: 'info', message: 'Add employee feature coming soon', position: 'top' }) }
function approveLeave() { $q.notify({ type: 'info', message: 'Approve leave feature coming soon', position: 'top' }) }
function processPayroll() { $q.notify({ type: 'info', message: 'Process payroll feature coming soon', position: 'top' }) }
</script>

<style scoped>
.q-toolbar-title { font-weight: 600; letter-spacing: 0.5px; }
.q-item { border-radius: 8px; margin: 2px 8px; }
.q-item:hover { background-color: rgba(0, 0, 0, 0.04); }
.body--dark .q-item:hover { background-color: rgba(255, 255, 255, 0.1); }
</style>
