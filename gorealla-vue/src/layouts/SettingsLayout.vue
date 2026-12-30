<template>
  <q-layout view="lHh Lpr lFf">
    <q-header elevated>
      <q-toolbar>
        <q-btn flat dense round icon="menu" aria-label="Menu" @click="toggleLeftDrawer" />
        <q-toolbar-title>Settings</q-toolbar-title>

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
        <q-item-label header>Settings Module</q-item-label>

        <q-item clickable :active="$route.path === '/settings/dashboard'" active-class="text-primary bg-blue-1" @click="navigateTo('/settings/dashboard')">
          <q-item-section avatar><q-icon name="dashboard" /></q-item-section>
          <q-item-section>
            <q-item-label>Dashboard</q-item-label>
            <q-item-label caption>Settings overview</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>User & Access</q-item-label>

        <q-item clickable :active="$route.path === '/settings/users'" active-class="text-primary bg-blue-1" @click="navigateTo('/settings/users')">
          <q-item-section avatar><q-icon name="people" /></q-item-section>
          <q-item-section>
            <q-item-label>User Management</q-item-label>
            <q-item-label caption>Manage users</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/settings/roles'" active-class="text-primary bg-blue-1" @click="navigateTo('/settings/roles')">
          <q-item-section avatar><q-icon name="admin_panel_settings" /></q-item-section>
          <q-item-section>
            <q-item-label>Roles & Permissions</q-item-label>
            <q-item-label caption>Access control</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>Organization</q-item-label>

        <q-item clickable :active="$route.path === '/settings/company'" active-class="text-primary bg-blue-1" @click="navigateTo('/settings/company')">
          <q-item-section avatar><q-icon name="business" /></q-item-section>
          <q-item-section>
            <q-item-label>Company Profile</q-item-label>
            <q-item-label caption>Company details</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/settings/departments'" active-class="text-primary bg-blue-1" @click="navigateTo('/settings/departments')">
          <q-item-section avatar><q-icon name="corporate_fare" /></q-item-section>
          <q-item-section>
            <q-item-label>Departments</q-item-label>
            <q-item-label caption>Manage departments</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>System</q-item-label>

        <q-item clickable :active="$route.path === '/settings/configuration'" active-class="text-primary bg-blue-1" @click="navigateTo('/settings/configuration')">
          <q-item-section avatar><q-icon name="tune" /></q-item-section>
          <q-item-section>
            <q-item-label>System Configuration</q-item-label>
            <q-item-label caption>System settings</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/settings/integrations'" active-class="text-primary bg-blue-1" @click="navigateTo('/settings/integrations')">
          <q-item-section avatar><q-icon name="extension" /></q-item-section>
          <q-item-section>
            <q-item-label>Integrations</q-item-label>
            <q-item-label caption>Third-party apps</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/settings/notifications'" active-class="text-primary bg-blue-1" @click="navigateTo('/settings/notifications')">
          <q-item-section avatar><q-icon name="notifications" /></q-item-section>
          <q-item-section>
            <q-item-label>Notifications</q-item-label>
            <q-item-label caption>Notification settings</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/settings/security'" active-class="text-primary bg-blue-1" @click="navigateTo('/settings/security')">
          <q-item-section avatar><q-icon name="security" /></q-item-section>
          <q-item-section>
            <q-item-label>Security</q-item-label>
            <q-item-label caption>Security settings</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/settings/backup'" active-class="text-primary bg-blue-1" @click="navigateTo('/settings/backup')">
          <q-item-section avatar><q-icon name="backup" /></q-item-section>
          <q-item-section>
            <q-item-label>Backup & Restore</q-item-label>
            <q-item-label caption>Data backup</q-item-label>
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
</script>

<style scoped>
.q-toolbar-title { font-weight: 600; letter-spacing: 0.5px; }
.q-item { border-radius: 8px; margin: 2px 8px; }
.q-item:hover { background-color: rgba(0, 0, 0, 0.04); }
.body--dark .q-item:hover { background-color: rgba(255, 255, 255, 0.1); }
</style>
