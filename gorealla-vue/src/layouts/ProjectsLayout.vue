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

          <!-- Project Dropdown -->
          <div class="project-selector q-mb-md">
            <q-select
              v-model="selectedProject"
              :options="projectOptions"
              option-label="nodeName"
              option-value="recCode"
              label="Select Project"
              outlined
              dense
              emit-value
              map-options
              :loading="isLoadingProjects"
              @update:model-value="handleProjectChange"
              :bg-color="$q.dark.isActive ? 'grey-9' : 'grey-2'"
            >
              <template v-slot:prepend>
                <q-icon name="business" />
              </template>
              <template v-slot:no-option>
                <q-item>
                  <q-item-section class="text-grey">
                    No projects available
                  </q-item-section>
                </q-item>
              </template>
            </q-select>
          </div>

          <!-- Search Chips -->
          <div class="search-chips-container">
            <SearchChips
              placeholder="Search nodes..."
              @search="handleSearch"
              @chips-updated="handleChipsUpdated"
              :max-chips="5"
            />
          </div>
        </div>
      </template>

      <!-- Content slot -->
      <div v-if="activeTab === 'chats'">
        <!-- Loading State -->
        <div v-if="isLoadingNodes && nodes.length === 0" class="loading-container">
          <q-spinner-dots size="48px" color="primary" />
          <p class="text-grey-6 q-mt-md">Loading nodes...</p>
        </div>

        <!-- Empty State -->
        <div v-else-if="nodes.length === 0 && !isLoadingNodes" class="empty-container">
          <q-icon name="folder_open" size="64px" color="grey-5" />
          <p class="text-grey-6 q-mt-md">No nodes found</p>
          <p class="text-grey-5 text-caption">
            {{ selectedProject ? 'Try adjusting your search' : 'Select a project to view nodes' }}
          </p>
        </div>

        <!-- Node List -->
        <q-list v-else padding>
          <list-item-node
            v-for="node in nodes"
            :key="node.recCode"
            :node-id="node.recCode"
            :node-name="node.nodeName"
            :node-path="node.nodePath"
            :node-icon="node.nodeIcon"
            :icon-color="node.iconColor"
            :unread-count="node.unreadCount"
            :update-date="node.updateDate"
            @node-click="handleNodeClick"
          />

          <!-- Load More Indicator -->
          <div v-if="isLoadingMore" class="load-more-container">
            <q-spinner-dots size="32px" color="primary" />
          </div>

          <!-- End of List -->
          <div v-if="!hasMore && nodes.length > 0" class="end-of-list">
            <q-separator class="q-mb-sm" />
            <p class="text-grey-6 text-center text-caption">No more nodes</p>
          </div>
        </q-list>
      </div>

      <!-- Other Tabs Content -->
      <div v-else>
        <q-list padding>
          <q-item-label header>{{ activeTab.toUpperCase() }}</q-item-label>
          <q-item>
            <q-item-section>
              <q-item-label>Content for {{ activeTab }} tab</q-item-label>
              <q-item-label caption>To be implemented</q-item-label>
            </q-item-section>
          </q-item>
        </q-list>
      </div>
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
import AppDrawer from 'src/components/navigation/AppDrawerProjects.vue'
import ListItemNode from 'src/components/nodes/ListItemNode.vue'
import SearchChips from 'src/components/SearchChips.vue'
import { useProjectStore } from 'stores/project'
import projectService from 'src/services/api/project.service'
import { showSuccess, showError } from 'src/utils/notification'

const $q = useQuasar()
const router = useRouter()
const projectStore = useProjectStore()

// State
const drawerOpen = ref(true)
const activeTab = ref('chats')
const sidebarCollapsed = ref(false)

// Project selection
const selectedProject = ref(null)
const projectOptions = ref([])
const isLoadingProjects = ref(false)

// Nodes state
const nodes = ref([])
const isLoadingNodes = ref(false)
const isLoadingMore = ref(false)
const currentPageNumber = ref(0)
const pageSize = ref(50)
const hasMore = ref(true)
const totalElements = ref(0)

// Search state
const searchKeywords = ref([])
const isSearching = ref(false)

onMounted(async () => {
  $q.dark.set(true)

  // Load node types first for icon mapping
  await loadNodeTypes()

  // Load projects
  await loadProjects()

  // Try to load last selected project from localStorage
  const savedProjectId = localStorage.getItem('selectedProjectId')
  if (savedProjectId && projectOptions.value.find(p => p.recCode === savedProjectId)) {
    selectedProject.value = savedProjectId
    await fetchNodes()
  } else if (projectOptions.value.length > 0) {
    // Select first project by default
    selectedProject.value = projectOptions.value[0].recCode
    await fetchNodes()
  }
})

// Node types cache
const nodeTypesMap = ref({})

// Load node types for icon mapping
const loadNodeTypes = async () => {
  try {
    await projectStore.fetchNodeTypes()
    // Create a map for quick lookup
    projectStore.nodeTypes.forEach(type => {
      nodeTypesMap.value[type.recCode] = {
        icon: type.iconName || 'folder',
        color: type.colorCode || 'grey-5'
      }
    })
  } catch (error) {
    console.error('Failed to load node types:', error)
  }
}

// Format node data for display
const formatNode = (node) => {
  // Get icon and color from node type
  const nodeTypeInfo = nodeTypesMap.value[node.nodeTypeId] || {
    icon: 'folder',
    color: 'grey-5'
  }

  return {
    recCode: node.recCode,
    nodeName: node.nodeName,
    nodeIcon: nodeTypeInfo.icon,
    iconColor: nodeTypeInfo.color,
    nodePath: formatNodePath(node.treePath),
    updateDate: node.updateDate,
    unreadCount: 0, // Placeholder
    hasChildren: node.childCount > 0,
    nodeTypeId: node.nodeTypeId,
    nodeType: node.nodeTypeName
  }
}

// Format tree path for display
const formatNodePath = (treePath) => {
  if (!treePath) return ''

  try {
    let pathArray = []

    if (typeof treePath === 'string') {
      pathArray = JSON.parse(treePath)
    } else if (Array.isArray(treePath)) {
      pathArray = treePath
    }

    return pathArray.map(p => p.nodeName).join(' › ')
  } catch (error) {
    console.error('Error formatting tree path:', error)
    return ''
  }
}

// Load all projects
const loadProjects = async () => {
  isLoadingProjects.value = true
  try {
    const response = await projectService.getAllProjects()
    if (response.success && response.data && response.data.content) {
      projectOptions.value = response.data.content.filter(p => p.activeFlag)
    } else {
      projectOptions.value = []
    }
  } catch (error) {
    showError('Failed to load projects')
    console.error('Load projects error:', error)
    projectOptions.value = []
  } finally {
    isLoadingProjects.value = false
  }
}

// Fetch nodes using searchNodesWithPathsArray (same as EnhancedProjectColumnViewDD)
const fetchNodes = async (page = 0, append = false) => {
  if (!selectedProject.value) {
    console.warn('No project selected')
    return
  }

  console.log('Fetching nodes for project:', selectedProject.value, 'page:', page)

  // Set loading states
  if (append) {
    isLoadingMore.value = true
  } else {
    isLoadingNodes.value = true
  }

  try {
    // Use searchNodesWithPathsArray with keywords (same pattern as EnhancedProjectColumnViewDD)
    const keywords = searchKeywords.value.length > 0 ? searchKeywords.value : ['']

    console.log('Search keywords:', keywords)

    const response = await projectService.searchNodesWithPathsArray(keywords, {
      projectId: selectedProject.value,
      page: page,
      size: pageSize.value,
      sort: 'updateDate'
    })

    console.log('API Response:', response)

    if (response.success && response.data && response.data.content) {
      console.log('Raw nodes from API:', response.data.content.length)

      const formattedNodes = response.data.content.map(formatNode)

      console.log('Formatted nodes:', formattedNodes)

      if (append) {
        // Append for pagination
        nodes.value = [...nodes.value, ...formattedNodes]
      } else {
        // Replace for fresh fetch
        nodes.value = formattedNodes
      }

      console.log('Nodes array after update:', nodes.value.length)

      // Debug: Log first few nodes
      console.log('First 3 nodes:', nodes.value.slice(0, 3))

      // Update pagination info
      currentPageNumber.value = response.data.number || page
      totalElements.value = response.data.totalElements || 0
      hasMore.value = !response.data.last
    } else {
      console.warn('No data in response')
      if (!append) {
        nodes.value = []
      }
    }
  } catch (error) {
    console.error('Error fetching nodes:', error)
    showError('Failed to load nodes')
    if (!append) {
      nodes.value = []
    }
  } finally {
    isLoadingNodes.value = false
    isLoadingMore.value = false
    isSearching.value = false
    console.log('Final state - isLoadingNodes:', isLoadingNodes.value, 'nodes.length:', nodes.value.length)
  }
}

// Handle project change
const handleProjectChange = async (projectId) => {
  // Save to localStorage
  localStorage.setItem('selectedProjectId', projectId)

  // Reset search and pagination
  searchKeywords.value = []
  currentPageNumber.value = 0
  nodes.value = []

  // Fetch nodes for new project
  await fetchNodes()

  if (!isLoadingNodes.value && nodes.value.length > 0) {
    showSuccess('Project changed')
  }
}

// Handle search from SearchChips component (same as EnhancedProjectColumnViewDD)
const handleSearch = async (keywords) => {
  console.log('Search triggered via event:', keywords)

  if (!selectedProject.value) {
    showError('Please select a project first')
    return
  }

  // Reset pagination
  currentPageNumber.value = 0
  isSearching.value = true

  // Fetch with keywords
  await fetchNodes(0, false)
}

// Handle chips updates (same as EnhancedProjectColumnViewDD)
const handleChipsUpdated = (keywords) => {
  console.log('Keywords updated:', keywords)
  searchKeywords.value = keywords
  handleSearch(keywords)
}

// Load more nodes (pagination) - will be triggered by scroll observer or button
// eslint-disable-next-line no-unused-vars
const loadMoreNodes = async () => {
  if (!hasMore.value || isLoadingMore.value) return

  const nextPage = currentPageNumber.value + 1
  await fetchNodes(nextPage, true)
}

// Handle node click - navigate to dashboard
const handleNodeClick = ({ nodeId }) => {
  // Close drawer on mobile
  if ($q.screen.lt.md) {
    drawerOpen.value = false
  }

  // Navigate to dashboard page with node data
  router.push({
    name: 'nodeChat',
    params: {
      nodeId
    }
  })
}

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

// Bottom tabs configuration
const bottomTabs = [
  {
    value: 'chats',
    label: 'Chats',
    icon: 'chat',
    badge: computed(() => {
      const unreadCount = nodes.value.filter(n => n.unreadCount > 0).length
      return unreadCount > 0 ? (unreadCount > 99 ? '99+' : unreadCount.toString()) : null
    }).value,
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

// Sidebar Configuration
const sidebarConfig = computed(() => ({
  logo: {
    type: 'image',
    image: require('src/assets/gorilla-face.jpg'),
    tooltip: 'Logo',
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
      clickEvent: (item) => {
        console.log('Windows clicked', item)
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

.project-selector {
  width: 100%;

  :deep(.q-field__control) {
    border-radius: 8px;
  }
}

.search-chips-container {
  width: 100%;
  margin-bottom: 8px;
}

.loading-container,
.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 200px;
  padding: 32px 16px;
  text-align: center;
}

.load-more-container {
  display: flex;
  justify-content: center;
  padding: 16px;
}

.end-of-list {
  padding: 16px;

  p {
    margin: 0;
  }
}
</style>
