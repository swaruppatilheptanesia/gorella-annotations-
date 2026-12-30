import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import projectService from 'src/services/api/project.service'

export const useNodeListStore = defineStore('nodeList', () => {
  // State
  const nodes = ref([])
  const selectedProjectId = ref(null)
  const currentPage = ref(0)
  const pageSize = ref(50)
  const totalElements = ref(0)
  const totalPages = ref(0)
  const isLoading = ref(false)
  const isLoadingMore = ref(false)
  const hasMore = ref(true)
  const lastFetchTime = ref(null)

  // Cache TTL in milliseconds (5 minutes)
  const CACHE_TTL = 5 * 60 * 1000

  // Storage key for persisting selected project
  const STORAGE_KEY = 'nodeListSelectedProject'

  // Computed
  const isEmpty = computed(() => nodes.value.length === 0 && !isLoading.value)
  const isCacheValid = computed(() => {
    if (!lastFetchTime.value) return false
    return Date.now() - lastFetchTime.value < CACHE_TTL
  })

  // Format node data for display
  const formatNode = (node) => {
    return {
      recCode: node.recCode,
      nodeName: node.nodeName,
      nodeIcon: node.iconName || 'folder',
      iconColor: node.colorCode || 'grey-5',
      nodePath: formatNodePath(node.treePath),
      updateDate: node.updateDate,
      unreadCount: 0, // Dummy for now
      hasChildren: node.hasChildren || false,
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

      return pathArray.map(p => p.nodeName).join(' â€º ')
    } catch (error) {
      console.error('Error formatting tree path:', error)
      return ''
    }
  }

  // Load selected project from storage
  const loadSelectedProject = () => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY)
      if (saved) {
        selectedProjectId.value = saved
        return saved
      }
    } catch (error) {
      console.error('Error loading selected project:', error)
    }
    return null
  }

  // Save selected project to storage
  const saveSelectedProject = (projectId) => {
    try {
      localStorage.setItem(STORAGE_KEY, projectId)
      selectedProjectId.value = projectId
    } catch (error) {
      console.error('Error saving selected project:', error)
    }
  }

  // Fetch nodes with pagination
  const fetchNodes = async (projectId, page = 0, append = false) => {
    if (!projectId) {
      console.warn('No project ID provided')
      return { success: false, error: 'No project ID' }
    }

    // Set loading states
    if (append) {
      isLoadingMore.value = true
    } else {
      isLoading.value = true
    }

    try {
      // Use searchNodesWithPathsArray - pass empty string array to get all nodes
      const response = await projectService.searchNodesWithPathsArray([''], {
        projectId: projectId,
        page: page,
        size: pageSize.value,
        sort: 'updateDate' // Order by last update date descending
      })

      if (response.success && response.data && response.data.content) {
        const formattedNodes = response.data.content.map(formatNode)

        if (append) {
          // Append to existing nodes for pagination
          nodes.value = [...nodes.value, ...formattedNodes]
        } else {
          // Replace nodes for fresh fetch
          nodes.value = formattedNodes
        }

        // Update pagination info
        currentPage.value = response.data.number || page
        totalElements.value = response.data.totalElements || 0
        totalPages.value = response.data.totalPages || 0
        hasMore.value = !response.data.last

        // Update cache time
        lastFetchTime.value = Date.now()

        return { success: true, data: formattedNodes }
      } else {
        return { success: false, error: 'No data returned' }
      }
    } catch (error) {
      console.error('Error fetching nodes:', error)
      return { success: false, error: error.message }
    } finally {
      isLoading.value = false
      isLoadingMore.value = false
    }
  }

  // Initialize with project
  const initialize = async (projectId) => {
    if (!projectId) {
      // Try to load from storage
      projectId = loadSelectedProject()
    }

    if (!projectId) {
      console.warn('No project ID available for initialization')
      return { success: false, error: 'No project ID' }
    }

    // Save the selected project
    saveSelectedProject(projectId)

    // Check if we have valid cached data for this project
    if (selectedProjectId.value === projectId && isCacheValid.value && nodes.value.length > 0) {
      console.log('Using cached node list')
      return { success: true, cached: true }
    }

    // Fetch fresh data
    return await fetchNodes(projectId, 0, false)
  }

  // Load more nodes (for infinite scroll)
  const loadMore = async () => {
    if (!selectedProjectId.value || !hasMore.value || isLoadingMore.value) {
      return { success: false, error: 'Cannot load more' }
    }

    const nextPage = currentPage.value + 1
    return await fetchNodes(selectedProjectId.value, nextPage, true)
  }

  // Refresh current list
  const refresh = async () => {
    if (!selectedProjectId.value) {
      return { success: false, error: 'No project selected' }
    }

    return await fetchNodes(selectedProjectId.value, 0, false)
  }

  // Change project
  const changeProject = async (projectId) => {
    if (projectId === selectedProjectId.value) {
      return { success: true, message: 'Same project' }
    }

    // Clear existing data
    reset()

    // Initialize with new project
    return await initialize(projectId)
  }

  // Reset store state
  const reset = () => {
    nodes.value = []
    currentPage.value = 0
    totalElements.value = 0
    totalPages.value = 0
    hasMore.value = true
    lastFetchTime.value = null
  }

  // Clear cache
  const clearCache = () => {
    lastFetchTime.value = null
  }

  // Update node in list (after property changes)
  const updateNode = (nodeId, updates) => {
    const index = nodes.value.findIndex(n => n.recCode === nodeId)
    if (index !== -1) {
      nodes.value[index] = {
        ...nodes.value[index],
        ...updates
      }
    }
  }

  // Remove node from list
  const removeNode = (nodeId) => {
    const index = nodes.value.findIndex(n => n.recCode === nodeId)
    if (index !== -1) {
      nodes.value.splice(index, 1)
      totalElements.value = Math.max(0, totalElements.value - 1)
    }
  }

  return {
    // State
    nodes,
    selectedProjectId,
    currentPage,
    pageSize,
    totalElements,
    totalPages,
    isLoading,
    isLoadingMore,
    hasMore,

    // Computed
    isEmpty,
    isCacheValid,

    // Actions
    initialize,
    fetchNodes,
    loadMore,
    refresh,
    changeProject,
    reset,
    clearCache,
    updateNode,
    removeNode,
    loadSelectedProject,
    saveSelectedProject
  }
})
