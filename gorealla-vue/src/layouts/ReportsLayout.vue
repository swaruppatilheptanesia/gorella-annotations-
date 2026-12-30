<template>
  <q-layout view="lHh Lpr lFf">
    <q-header elevated>
      <q-toolbar>
        <q-btn flat dense round icon="menu" aria-label="Menu" @click="toggleLeftDrawer" />
        <q-toolbar-title>Reports & Analytics</q-toolbar-title>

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
        <q-item-label header>Reports Module</q-item-label>

        <q-item clickable :active="$route.path === '/reports/dashboard'" active-class="text-primary bg-blue-1" @click="navigateTo('/reports/dashboard')">
          <q-item-section avatar><q-icon name="dashboard" /></q-item-section>
          <q-item-section>
            <q-item-label>Dashboard</q-item-label>
            <q-item-label caption>Reports overview</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>Project Reports</q-item-label>

        <q-item clickable :active="$route.path === '/reports/project-status'" active-class="text-primary bg-blue-1" @click="navigateTo('/reports/project-status')">
          <q-item-section avatar><q-icon name="assessment" /></q-item-section>
          <q-item-section>
            <q-item-label>Project Status</q-item-label>
            <q-item-label caption>Progress tracking</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/reports/project-cost'" active-class="text-primary bg-blue-1" @click="navigateTo('/reports/project-cost')">
          <q-item-section avatar><q-icon name="monetization_on" /></q-item-section>
          <q-item-section>
            <q-item-label>Project Costs</q-item-label>
            <q-item-label caption>Budget analysis</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/reports/resource-utilization'" active-class="text-primary bg-blue-1" @click="navigateTo('/reports/resource-utilization')">
          <q-item-section avatar><q-icon name="people_alt" /></q-item-section>
          <q-item-section>
            <q-item-label>Resource Utilization</q-item-label>
            <q-item-label caption>Team allocation</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>Financial Reports</q-item-label>

        <q-item clickable :active="$route.path === '/reports/profit-loss'" active-class="text-primary bg-blue-1" @click="navigateTo('/reports/profit-loss')">
          <q-item-section avatar><q-icon name="trending_up" /></q-item-section>
          <q-item-section>
            <q-item-label>Profit & Loss</q-item-label>
            <q-item-label caption>P&L statement</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/reports/balance-sheet'" active-class="text-primary bg-blue-1" @click="navigateTo('/reports/balance-sheet')">
          <q-item-section avatar><q-icon name="account_balance" /></q-item-section>
          <q-item-section>
            <q-item-label>Balance Sheet</q-item-label>
            <q-item-label caption>Financial position</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/reports/cash-flow'" active-class="text-primary bg-blue-1" @click="navigateTo('/reports/cash-flow')">
          <q-item-section avatar><q-icon name="payments" /></q-item-section>
          <q-item-section>
            <q-item-label>Cash Flow</q-item-label>
            <q-item-label caption>Cash management</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>Sales & Marketing</q-item-label>

        <q-item clickable :active="$route.path === '/reports/sales-performance'" active-class="text-primary bg-blue-1" @click="navigateTo('/reports/sales-performance')">
          <q-item-section avatar><q-icon name="bar_chart" /></q-item-section>
          <q-item-section>
            <q-item-label>Sales Performance</q-item-label>
            <q-item-label caption>Sales metrics</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/reports/customer-analytics'" active-class="text-primary bg-blue-1" @click="navigateTo('/reports/customer-analytics')">
          <q-item-section avatar><q-icon name="groups" /></q-item-section>
          <q-item-section>
            <q-item-label>Customer Analytics</q-item-label>
            <q-item-label caption>Customer insights</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/reports/marketing-roi'" active-class="text-primary bg-blue-1" @click="navigateTo('/reports/marketing-roi')">
          <q-item-section avatar><q-icon name="campaign" /></q-item-section>
          <q-item-section>
            <q-item-label>Marketing ROI</q-item-label>
            <q-item-label caption>Campaign performance</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>Operations</q-item-label>

        <q-item clickable :active="$route.path === '/reports/inventory-analysis'" active-class="text-primary bg-blue-1" @click="navigateTo('/reports/inventory-analysis')">
          <q-item-section avatar><q-icon name="inventory_2" /></q-item-section>
          <q-item-section>
            <q-item-label>Inventory Analysis</q-item-label>
            <q-item-label caption>Stock reports</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/reports/purchase-analytics'" active-class="text-primary bg-blue-1" @click="navigateTo('/reports/purchase-analytics')">
          <q-item-section avatar><q-icon name="shopping_cart" /></q-item-section>
          <q-item-section>
            <q-item-label>Purchase Analytics</q-item-label>
            <q-item-label caption>Procurement insights</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>Custom Reports</q-item-label>

        <q-item clickable :active="$route.path === '/reports/custom'" active-class="text-primary bg-blue-1" @click="navigateTo('/reports/custom')">
          <q-item-section avatar><q-icon name="build" /></q-item-section>
          <q-item-section>
            <q-item-label>Custom Reports</q-item-label>
            <q-item-label caption>Build your own</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable :active="$route.path === '/reports/scheduled'" active-class="text-primary bg-blue-1" @click="navigateTo('/reports/scheduled')">
          <q-item-section avatar><q-icon name="schedule" /></q-item-section>
          <q-item-section>
            <q-item-label>Scheduled Reports</q-item-label>
            <q-item-label caption>Automated reports</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>Quick Actions</q-item-label>

        <q-item clickable @click="generateReport">
          <q-item-section avatar><q-icon name="add_circle" color="positive" /></q-item-section>
          <q-item-section>
            <q-item-label>Generate Report</q-item-label>
            <q-item-label caption>Create new report</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable @click="exportData">
          <q-item-section avatar><q-icon name="file_download" color="secondary" /></q-item-section>
          <q-item-section>
            <q-item-label>Export Data</q-item-label>
            <q-item-label caption>Download reports</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable @click="scheduleReport">
          <q-item-section avatar><q-icon name="event" color="info" /></q-item-section>
          <q-item-section>
            <q-item-label>Schedule Report</q-item-label>
            <q-item-label caption>Automate delivery</q-item-label>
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

function generateReport() { $q.notify({ type: 'info', message: 'Generate report feature coming soon', position: 'top' }) }
function exportData() { $q.notify({ type: 'info', message: 'Export data feature coming soon', position: 'top' }) }
function scheduleReport() { $q.notify({ type: 'info', message: 'Schedule report feature coming soon', position: 'top' }) }
</script>

<style scoped>
.q-toolbar-title { font-weight: 600; letter-spacing: 0.5px; }
.q-item { border-radius: 8px; margin: 2px 8px; }
.q-item:hover { background-color: rgba(0, 0, 0, 0.04); }
.body--dark .q-item:hover { background-color: rgba(255, 255, 255, 0.1); }
</style>
