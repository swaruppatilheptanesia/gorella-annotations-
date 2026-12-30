<template>
  <q-layout view="lHh Lpr lFf" :style="layoutStyle">
    <!-- Sidebar -->
    <app-sidebar
      :config="sidebarConfig"
      :collapsed="sidebarCollapsed"
      @update:collapsed="handleSidebarCollapse"
    />

    <!-- Drawer (opens on sidebar arrow click) -->
    <app-drawer
      v-model="drawerOpen"
      :width="drawerWidth"
      :bottom-tabs="bottomTabs"
      :active-tab="activeTab"
      :sidebar-collapsed="sidebarCollapsed"
      @tab-click="handleTabClick"
      @update:activeTab="activeTab = $event"
    >
      <!-- Header slot -->
      <template #header>
        <div class="drawer-header-content">
          <!-- Logo, Chevron, and Menu Row -->
          <div class="row items-center justify-between q-mb-md">
            <div class="row items-center q-gutter-sm">
              <q-btn
                flat
                dense
                round
                icon="chevron_left"
                @click="drawerOpen = false"
              >
                <q-tooltip>Close drawer</q-tooltip>
              </q-btn>
              <img
                src="~assets/gorealla-logo.png"
                alt="Gorealla"
                class="drawer-logo"
              />
            </div>
            <q-btn
              flat
              dense
              round
              icon="more_vert"
              @click="showMenu"
            >
              <q-menu>
                <q-list style="min-width: 200px">
                  <q-item clickable v-close-popup>
                    <q-item-section>New group</q-item-section>
                  </q-item>
                  <q-item clickable v-close-popup>
                    <q-item-section>New community</q-item-section>
                  </q-item>
                  <q-item clickable v-close-popup>
                    <q-item-section>Starred messages</q-item-section>
                  </q-item>
                  <q-item clickable v-close-popup>
                    <q-item-section>Select chats</q-item-section>
                  </q-item>
                  <q-separator />
                  <q-item clickable v-close-popup>
                    <q-item-section>Settings</q-item-section>
                  </q-item>
                </q-list>
              </q-menu>
              <q-tooltip>Menu</q-tooltip>
            </q-btn>
          </div>

          <!-- Search Bar -->
          <div class="search-bar q-mb-md">
            <q-input
              v-model="searchQuery"
              dense
              outlined
              placeholder="Search or start a new chat"
              class="search-input"
              :bg-color="$q.dark.isActive ? 'grey-9' : 'grey-2'"
            >
              <template v-slot:prepend>
                <q-icon name="search" />
              </template>
            </q-input>
          </div>

          <!-- Filter Chips -->
          <div class="filter-chips">
            <q-chip
              v-for="filter in filters"
              :key="filter.value"
              :selected="activeFilter === filter.value"
              clickable
              @click="activeFilter = filter.value"
              :color="activeFilter === filter.value ? 'primary' : ($q.dark.isActive ? 'grey-8' : 'grey-3')"
              :text-color="activeFilter === filter.value ? 'white' : ($q.dark.isActive ? 'grey-3' : 'grey-8')"
              class="filter-chip"
            >
              {{ filter.label }}
            </q-chip>
          </div>
        </div>
      </template>

      <!-- Content slot -->
      <q-list padding>
        <q-item-label header>Navigation</q-item-label>

        <q-item clickable v-ripple>
          <q-item-section avatar>
            <q-icon name="dashboard" />
          </q-item-section>
          <q-item-section>
            <q-item-label>Dashboard</q-item-label>
            <q-item-label caption>Main overview</q-item-label>
          </q-item-section>
        </q-item>

        <q-item clickable v-ripple>
          <q-item-section avatar>
            <q-icon name="folder" />
          </q-item-section>
          <q-item-section>
            <q-item-label>Projects</q-item-label>
            <q-item-label caption>All projects</q-item-label>
          </q-item-section>
        </q-item>

        <q-separator class="q-my-md" />

        <q-item-label header>Recent</q-item-label>

        <q-item clickable v-ripple>
          <q-item-section avatar>
            <q-icon name="history" />
          </q-item-section>
          <q-item-section>
            <q-item-label>Recent Items</q-item-label>
          </q-item-section>
        </q-item>
      </q-list>
    </app-drawer>

    <!-- Page Container - adjusts margin based on drawer state -->
    <q-page-container :style="pageContainerStyle">
      <router-view />
    </q-page-container>
  </q-layout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useQuasar } from 'quasar'
import { useRouter } from 'vue-router'
import AppSidebar from 'src/components/navigation/AppSidebar.vue'
import AppDrawer from 'src/components/navigation/AppDrawer.vue'

const $q = useQuasar()
const router = useRouter()

// State
const drawerOpen = ref(true)
const currentPage = ref('Dashboard')
const searchQuery = ref('')
const activeFilter = ref('all')
const activeTab = ref('chats')
const sidebarCollapsed = ref(false)

// Filter options
const filters = [
  { label: 'All', value: 'all' },
  { label: 'Unread', value: 'unread' },
  { label: 'Favorites', value: 'favorites' },
  { label: 'Groups', value: 'groups' }
]

// Bottom tabs configuration
const bottomTabs = [
  {
    value: 'chats',
    label: 'Chats',
    icon: 'chat',
    badge: '99+',
    disabled: false
  },
  {
    value: 'updates',
    label: 'Updates',
    icon: 'update',
    badge: null,
    disabled: false
  },
  {
    value: 'communities',
    label: 'Communities',
    icon: 'groups',
    badge: '3',
    disabled: false
  },
  {
    value: 'calls',
    label: 'Calls',
    icon: 'call',
    badge: null,
    disabled: false
  }
]

onMounted(async () => {
  $q.dark.isActive = false
})

// Menu handler (placeholder)
const showMenu = () => {
  // Menu will open via q-menu
}

// Handle tab click
const handleTabClick = (tab) => {
  console.log('Tab clicked:', tab)
  activeTab.value = tab.value
}

// Handle sidebar collapse
const handleSidebarCollapse = (collapsed) => {
  sidebarCollapsed.value = collapsed
}

// Responsive widths
const sidebarWidth = computed(() => {
  if (sidebarCollapsed.value) return 0
  return $q.screen.lt.md ? 60 : 80
})
const drawerWidth = computed(() => {
  if (!drawerOpen.value) return 0
  if ($q.screen.lt.md) {
    // Mobile: full width minus sidebar
    return $q.screen.width - sidebarWidth.value
  }
  // Desktop: fixed 360px
  return 360
})

// Layout style with CSS variable for sidebar width
const layoutStyle = computed(() => {
  return `--sidebar-width: ${sidebarWidth.value}px;`
})

// Page container style - adjusts based on drawer state and screen size
const pageContainerStyle = computed(() => {
  const totalMargin = sidebarWidth.value + drawerWidth.value

  return `margin-left: ${totalMargin}px; transition: margin-left 0.3s ease;`
})

// Sidebar Configuration
const sidebarConfig = computed(() => ({
  logo: {
    type: 'image',
    image: require('src/assets/squirrel-face.jpg'),
    tooltip: 'Purchase and Work Orders',
    clickEvent: () => {
      console.log('Logo clicked')
    }
  },

  items: [
    {
      id: 'windows',
      type: 'icon',
      icon: 'window',
      tooltip: 'Main Dashboard',
      disabled: false,
      hidden: false,
      route: '/dashboard',
      clickEvent: (item) => {
        currentPage.value = 'Main Dashboard'
        if (item.route) {
          router.push(item.route)
        }
      }
    },
    {
      id: 'home',
      type: 'icon',
      icon: 'home',
      tooltip: 'Module Home',
      disabled: false,
      hidden: false,
      clickEvent: (item) => {
        console.log('Home clicked', item)
        currentPage.value = 'Module Home'
      }
    },
    {
      id: 'separator-1',
      type: 'separator'
    }
  ],

  bottomItem: {
    id: 'help',
    type: 'icon',
    icon: 'help_outline',
    tooltip: 'Help & Support',
    disabled: false,
    hidden: false,
    clickEvent: (item) => {
      console.log('Help clicked', item)
    }
  }
}))
</script>

<style lang="scss" scoped>
.drawer-header-content {
  width: 100%;
}

.drawer-logo {
  height: 32px;
  width: auto;
  object-fit: contain;
}

.search-bar {
  .search-input {
    border-radius: 8px;

    :deep(.q-field__control) {
      border-radius: 8px;
    }
  }
}

.filter-chips {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  overflow-y: hidden;
  white-space: nowrap;

  /* Hide scrollbar but keep functionality */
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE and Edge */

  &::-webkit-scrollbar {
    display: none; /* Chrome, Safari, Opera */
  }
}

.filter-chip {
  font-size: 13px;
  height: 32px;
}
</style>
