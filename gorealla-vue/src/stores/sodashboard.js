// src/stores/soDashboard.js
import { defineStore } from 'pinia'
import soDashboardService from '/src/services/api/soDashboard.service.js'
import { showSuccess, showError } from 'src/utils/notification'

export const useSODashboardStore = defineStore('soDashboard', {
  state: () => ({
    // Project context
    currentProjectId: null,
    currentProjectName: null,

    // Dashboard data
    dashboardData: null,
    kpiSummary: null,
    progressDistribution: null,
    budgetAnalysis: null,
    riskAssessment: null,
    activityTimeline: null,
    detailedReport: null,
    insights: null,
    executiveSummary: null,

    // Filters
    filters: null,
    defaultFilters: null,
    appliedFilters: null,

    // Loading states
    isLoading: false,
    isLoadingKPI: false,
    isLoadingProgress: false,
    isLoadingBudget: false,
    isLoadingRisk: false,
    isLoadingActivity: false,
    isLoadingReport: false,
    isLoadingInsights: false,

    // Error state
    error: null,

    // Refresh tracking
    lastRefresh: null,
    autoRefreshInterval: null,
    autoRefreshEnabled: false,

    // Pagination
    activityPage: 0,
    activitySize: 50,
    activityTotalPages: 0,
    activityTotalElements: 0,

    reportPage: 0,
    reportSize: 20,
    reportTotalPages: 0,
    reportTotalElements: 0,

    // Cache
    cache: new Map(),
    cacheExpiry: 5 * 60 * 1000 // 5 minutes
  }),

  getters: {
    /**
     * Check if dashboard has data
     */
    hasDashboardData: (state) => !!state.dashboardData,

    /**
     * Get KPI metrics
     */
    kpiMetrics: (state) => state.kpiSummary || state.dashboardData?.kpiSummary,

    /**
     * Get progress data for charts
     */
    progressData: (state) => state.progressDistribution || state.dashboardData?.progressDistribution,

    /**
     * Get budget data for charts
     */
    budgetData: (state) => state.budgetAnalysis || state.dashboardData?.budgetAnalysis,

    /**
     * Get risk data for charts
     */
    riskData: (state) => state.riskAssessment || state.dashboardData?.riskAssessment,

    /**
     * Get activity items
     */
    activityItems: (state) => {
      if (state.activityTimeline?.content) {
        return state.activityTimeline.content
      }
      return state.dashboardData?.recentActivity?.content || []
    },

    /**
     * Get report items
     */
    reportItems: (state) => {
      if (state.detailedReport?.content) {
        return state.detailedReport.content
      }
      return state.dashboardData?.detailedReport?.content || []
    },

    /**
     * Get insights data
     */
    insightsData: (state) => state.insights || state.dashboardData?.insights,

    /**
     * Check if any data is loading
     */
    isAnyLoading: (state) => {
      return state.isLoading ||
        state.isLoadingKPI ||
        state.isLoadingProgress ||
        state.isLoadingBudget ||
        state.isLoadingRisk ||
        state.isLoadingActivity ||
        state.isLoadingReport ||
        state.isLoadingInsights
    },

    /**
     * Get active filters count
     */
    activeFiltersCount: (state) => {
      if (!state.appliedFilters) return 0

      let count = 0
      const filters = state.appliedFilters

      if (filters.dateRangePreset && filters.dateRangePreset !== 'LAST_30_DAYS') count++
      if (filters.hierarchyLevels?.length > 0) count++
      if (filters.statuses?.length > 0) count++
      if (filters.priorities?.length > 0) count++
      if (filters.riskLevels?.length > 0) count++
      if (filters.budgetStatus && filters.budgetStatus !== 'All') count++
      if (filters.timelineStatus && filters.timelineStatus !== 'All') count++
      if (filters.nodeTypes?.length > 0) count++
      if (filters.searchTerm) count++
      if (filters.criticalOnly) count++
      if (filters.problemNodesOnly) count++
      if (filters.delayedOnly) count++
      if (filters.overBudgetOnly) count++

      return count
    },

    /**
     * Check if filters are applied
     */
    hasFilters: (state) => {
      return state.appliedFilters &&
        JSON.stringify(state.appliedFilters) !== JSON.stringify(state.defaultFilters)
    },

    /**
     * Get formatted last refresh time
     */
    lastRefreshTime: (state) => {
      if (!state.lastRefresh) return null
      return new Date(state.lastRefresh).toLocaleTimeString()
    },

    /**
     * Check if cache is valid
     */
    isCacheValid: (state) => (key) => {
      const cached = state.cache.get(key)
      if (!cached) return false

      const now = Date.now()
      return (now - cached.timestamp) < state.cacheExpiry
    }
  },

  actions: {
    /**
     * Initialize dashboard for project
     */
    async initializeDashboard(projectId, projectName = null) {
      this.currentProjectId = projectId
      this.currentProjectName = projectName

      // Initialize filters
      await this.loadDefaultFilters()

      // Load dashboard data
      await this.fetchCompleteDashboard()
    },

    /**
     * Fetch complete dashboard with all sections
     */
    async fetchCompleteDashboard(useFilters = false) {
      if (!this.currentProjectId) {
        showError('No project selected')
        return
      }

      this.isLoading = true
      this.error = null

      try {
        let response

        if (useFilters && this.appliedFilters) {
          response = await soDashboardService.searchDashboard(
            this.currentProjectId,
            this.appliedFilters
          )
        } else {
          response = await soDashboardService.getProjectDashboard(this.currentProjectId)
        }

        if (response.success) {
          this.dashboardData = response.data
          this.kpiSummary = response.data.kpiSummary
          this.progressDistribution = response.data.progressDistribution
          this.budgetAnalysis = response.data.budgetAnalysis
          this.riskAssessment = response.data.riskAssessment
          this.insights = response.data.insights

          // Update pagination info for activity
          if (response.data.recentActivity) {
            this.activityTotalElements = response.data.recentActivity.totalElements
            this.activityTotalPages = response.data.recentActivity.totalPages
          }

          // Update pagination info for report
          if (response.data.detailedReport) {
            this.reportTotalElements = response.data.detailedReport.totalElements
            this.reportTotalPages = response.data.detailedReport.totalPages
          }

          this.lastRefresh = Date.now()
          this.cacheData('dashboard', response.data)
        }

        return response
      } catch (error) {
        this.error = error.message || 'Failed to load dashboard'
        showError('Failed to load dashboard data')
        console.error('Dashboard fetch error:', error)
        throw error
      } finally {
        this.isLoading = false
      }
    },

    /**
     * Fetch KPI summary
     */
    async fetchKPISummary(preset = null) {
      if (!this.currentProjectId) return

      this.isLoadingKPI = true

      try {
        let response

        if (preset) {
          response = await soDashboardService.getKPIByPreset(this.currentProjectId, preset)
        } else {
          const dateRange = this.getDateRangeFromFilters()
          response = await soDashboardService.getKPISummary(this.currentProjectId, dateRange)
        }

        if (response.success) {
          this.kpiSummary = response.data
          this.cacheData('kpi', response.data)
        }

        return response
      } catch (error) {
        showError('Failed to load KPI data')
        console.error('KPI fetch error:', error)
        throw error
      } finally {
        this.isLoadingKPI = false
      }
    },

    /**
     * Fetch progress distribution
     */
    async fetchProgressDistribution() {
      if (!this.currentProjectId) return

      this.isLoadingProgress = true

      try {
        const response = await soDashboardService.getProgressDistribution(
          this.currentProjectId,
          this.appliedFilters
        )

        if (response.success) {
          this.progressDistribution = response.data
          this.cacheData('progress', response.data)
        }

        return response
      } catch (error) {
        showError('Failed to load progress data')
        console.error('Progress fetch error:', error)
        throw error
      } finally {
        this.isLoadingProgress = false
      }
    },

    /**
     * Fetch budget analysis
     */
    async fetchBudgetAnalysis() {
      if (!this.currentProjectId) return

      this.isLoadingBudget = true

      try {
        const response = await soDashboardService.getBudgetAnalysis(
          this.currentProjectId,
          this.appliedFilters
        )

        if (response.success) {
          this.budgetAnalysis = response.data
          this.cacheData('budget', response.data)
        }

        return response
      } catch (error) {
        showError('Failed to load budget data')
        console.error('Budget fetch error:', error)
        throw error
      } finally {
        this.isLoadingBudget = false
      }
    },

    /**
     * Fetch risk assessment
     */
    async fetchRiskAssessment() {
      if (!this.currentProjectId) return

      this.isLoadingRisk = true

      try {
        const response = await soDashboardService.getRiskAssessment(
          this.currentProjectId,
          this.appliedFilters
        )

        if (response.success) {
          this.riskAssessment = response.data
          this.cacheData('risk', response.data)
        }

        return response
      } catch (error) {
        showError('Failed to load risk data')
        console.error('Risk fetch error:', error)
        throw error
      } finally {
        this.isLoadingRisk = false
      }
    },

    /**
     * Fetch activity timeline
     */
    async fetchActivity(page = 0, size = 50) {
      if (!this.currentProjectId) return

      this.isLoadingActivity = true
      this.activityPage = page
      this.activitySize = size

      try {
        const response = await soDashboardService.getActivity(
          this.currentProjectId,
          this.appliedFilters,
          page,
          size
        )

        if (response.success) {
          this.activityTimeline = response.data
          this.activityTotalElements = response.data.totalElements
          this.activityTotalPages = response.data.totalPages
        }

        return response
      } catch (error) {
        showError('Failed to load activity data')
        console.error('Activity fetch error:', error)
        throw error
      } finally {
        this.isLoadingActivity = false
      }
    },

    /**
     * Fetch detailed report
     */
    async fetchDetailedReport(page = 0, size = 20) {
      if (!this.currentProjectId) return

      this.isLoadingReport = true
      this.reportPage = page
      this.reportSize = size

      try {
        const response = await soDashboardService.getDetailedReport(
          this.currentProjectId,
          this.appliedFilters,
          page,
          size
        )

        if (response.success) {
          this.detailedReport = response.data
          this.reportTotalElements = response.data.totalElements
          this.reportTotalPages = response.data.totalPages
        }

        return response
      } catch (error) {
        showError('Failed to load detailed report')
        console.error('Report fetch error:', error)
        throw error
      } finally {
        this.isLoadingReport = false
      }
    },

    /**
     * Fetch insights
     */
    async fetchInsights() {
      if (!this.currentProjectId) return

      this.isLoadingInsights = true

      try {
        const response = await soDashboardService.getInsights(
          this.currentProjectId,
          this.appliedFilters
        )

        if (response.success) {
          this.insights = response.data
          this.cacheData('insights', response.data)
        }

        return response
      } catch (error) {
        showError('Failed to load insights')
        console.error('Insights fetch error:', error)
        throw error
      } finally {
        this.isLoadingInsights = false
      }
    },

    /**
     * Fetch executive summary
     */
    async fetchExecutiveSummary() {
      if (!this.currentProjectId) return

      try {
        const response = await soDashboardService.getExecutiveSummary(
          this.currentProjectId,
          this.appliedFilters
        )

        if (response.success) {
          this.executiveSummary = response.data
        }

        return response
      } catch (error) {
        showError('Failed to load executive summary')
        console.error('Executive summary fetch error:', error)
        throw error
      }
    },

    /**
     * Load default filters
     */
    async loadDefaultFilters() {
      try {
        const response = await soDashboardService.getDefaultFilters()

        if (response.success) {
          this.defaultFilters = response.data
          this.filters = { ...response.data }
          this.appliedFilters = { ...response.data }
        } else {
          // Fallback to service default
          const defaultFilters = soDashboardService.buildDefaultFilters()
          this.defaultFilters = defaultFilters
          this.filters = { ...defaultFilters }
          this.appliedFilters = { ...defaultFilters }
        }
      } catch (error) {
        console.error('Failed to load default filters:', error)
        // Use service default on error
        const defaultFilters = soDashboardService.buildDefaultFilters()
        this.defaultFilters = defaultFilters
        this.filters = { ...defaultFilters }
        this.appliedFilters = { ...defaultFilters }
      }
    },

    /**
     * Apply filters
     */
    async applyFilters(filters) {
      this.appliedFilters = { ...filters }
      this.filters = { ...filters }

      // Clear cache when filters change
      this.clearCache()

      // Reload dashboard with new filters
      await this.fetchCompleteDashboard(true)

      showSuccess('Filters applied successfully')
    },

    /**
     * Reset filters to default
     */
    async resetFilters() {
      this.filters = { ...this.defaultFilters }
      this.appliedFilters = { ...this.defaultFilters }

      // Clear cache
      this.clearCache()

      // Reload dashboard
      await this.fetchCompleteDashboard(false)

      showSuccess('Filters reset to default')
    },

    /**
     * Set quick filter
     */
    async setQuickFilter(filterType) {
      const quickFilters = { ...this.defaultFilters }

      switch (filterType) {
        case 'critical':
          quickFilters.criticalOnly = true
          break
        case 'delayed':
          quickFilters.delayedOnly = true
          quickFilters.timelineStatus = 'Delayed'
          break
        case 'overBudget':
          quickFilters.overBudgetOnly = true
          quickFilters.budgetStatus = 'Over Budget'
          break
        case 'highRisk':
          quickFilters.riskLevels = ['High', 'Critical']
          break
        case 'problems':
          quickFilters.problemNodesOnly = true
          break
        default:
          break
      }

      await this.applyFilters(quickFilters)
    },

    /**
     * Update date range preset
     */
    async updateDateRangePreset(preset) {
      const filters = { ...this.appliedFilters }
      filters.dateRangePreset = preset

      // Clear custom date range
      filters.startDate = null
      filters.endDate = null

      await this.applyFilters(filters)
    },

    /**
     * Refresh dashboard
     */
    async refreshDashboard() {
      this.clearCache()
      await this.fetchCompleteDashboard(!!this.appliedFilters)
      showSuccess('Dashboard refreshed')
    },

    /**
     * Refresh specific section
     */
    async refreshSection(section) {
      switch (section) {
        case 'kpi':
          await this.fetchKPISummary()
          break
        case 'progress':
          await this.fetchProgressDistribution()
          break
        case 'budget':
          await this.fetchBudgetAnalysis()
          break
        case 'risk':
          await this.fetchRiskAssessment()
          break
        case 'activity':
          await this.fetchActivity(this.activityPage, this.activitySize)
          break
        case 'report':
          await this.fetchDetailedReport(this.reportPage, this.reportSize)
          break
        case 'insights':
          await this.fetchInsights()
          break
        default:
          break
      }
    },

    /**
     * Enable auto-refresh
     */
    enableAutoRefresh(intervalMinutes = 5) {
      if (this.autoRefreshInterval) {
        clearInterval(this.autoRefreshInterval)
      }

      this.autoRefreshEnabled = true
      this.autoRefreshInterval = setInterval(() => {
        this.refreshDashboard()
      }, intervalMinutes * 60 * 1000)
    },

    /**
     * Disable auto-refresh
     */
    disableAutoRefresh() {
      if (this.autoRefreshInterval) {
        clearInterval(this.autoRefreshInterval)
        this.autoRefreshInterval = null
      }
      this.autoRefreshEnabled = false
    },

    /**
     * Export to PDF
     */
    async exportToPDF() {
      if (!this.currentProjectId) return

      try {
        const response = await soDashboardService.exportToPDF(
          this.currentProjectId,
          this.appliedFilters
        )

        if (response.data) {
          // Create download link
          const url = window.URL.createObjectURL(new Blob([response.data]))
          const link = document.createElement('a')
          link.href = url
          link.setAttribute('download', `SO-Dashboard-${this.currentProjectId}-${Date.now()}.pdf`)
          document.body.appendChild(link)
          link.click()
          link.remove()
          window.URL.revokeObjectURL(url)

          showSuccess('PDF downloaded successfully')
        }
      } catch (error) {
        showError('Failed to export PDF')
        console.error('PDF export error:', error)
      }
    },

    /**
     * Export to Excel
     */
    async exportToExcel() {
      if (!this.currentProjectId) return

      try {
        const response = await soDashboardService.exportToExcel(
          this.currentProjectId,
          this.appliedFilters
        )

        if (response.data) {
          // Create download link
          const url = window.URL.createObjectURL(new Blob([response.data]))
          const link = document.createElement('a')
          link.href = url
          link.setAttribute('download', `SO-Dashboard-${this.currentProjectId}-${Date.now()}.xlsx`)
          document.body.appendChild(link)
          link.click()
          link.remove()
          window.URL.revokeObjectURL(url)

          showSuccess('Excel downloaded successfully')
        }
      } catch (error) {
        showError('Failed to export Excel')
        console.error('Excel export error:', error)
      }
    },

    /**
     * Cache data
     */
    cacheData(key, data) {
      this.cache.set(key, {
        data,
        timestamp: Date.now()
      })
    },

    /**
     * Get cached data
     */
    getCachedData(key) {
      const cached = this.cache.get(key)
      if (!cached) return null

      const now = Date.now()
      if ((now - cached.timestamp) > this.cacheExpiry) {
        this.cache.delete(key)
        return null
      }

      return cached.data
    },

    /**
     * Clear cache
     */
    clearCache() {
      this.cache.clear()
    },

    /**
     * Get date range from filters
     */
    getDateRangeFromFilters() {
      if (this.appliedFilters?.startDate && this.appliedFilters?.endDate) {
        return {
          startDate: this.appliedFilters.startDate,
          endDate: this.appliedFilters.endDate
        }
      }

      if (this.appliedFilters?.dateRangePreset) {
        return soDashboardService.getDateRangeForPreset(this.appliedFilters.dateRangePreset)
      }

      return {}
    },

    /**
     * Reset store
     */
    resetStore() {
      this.$reset()
      this.disableAutoRefresh()
      this.clearCache()
    }
  }
})
