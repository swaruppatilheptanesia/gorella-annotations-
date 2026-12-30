// src/services/api/soDashboard.service.js
import { api } from 'boot/axios'
import { API_ENDPOINTS } from 'src/constants/api.constants'

class SODashboardService {
  /**
   * Get complete project dashboard with default filters
   * @param {string} projectId - Project ID
   * @returns {Promise<Object>} Dashboard data
   */
  async getProjectDashboard(projectId) {
    // return await api.get(API_ENDPOINTS.SO_DASHBOARD.BASE(projectId))
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.PROJECT(projectId))
  }

  /**
   * Get dashboard with custom filters
   * @param {string} projectId - Project ID
   * @param {Object} filters - Filter criteria
   * @returns {Promise<Object>} Filtered dashboard data
   */
  async searchDashboard(projectId, filters) {
    return await api.post(API_ENDPOINTS.SO_DASHBOARD.SEARCH(projectId), filters)
  }

  /**
   * Get KPI summary with optional date range
   * @param {string} projectId - Project ID
   * @param {Object} params - Query parameters (startDate, endDate)
   * @returns {Promise<Object>} KPI summary
   */
  async getKPISummary(projectId, params = {}) {
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.KPI(projectId), { params })
  }

  /**
   * Get KPI by preset date range
   * @param {string} projectId - Project ID
   * @param {string} preset - Date range preset (LAST_7_DAYS, LAST_30_DAYS, etc.)
   * @returns {Promise<Object>} KPI summary
   */
  async getKPIByPreset(projectId, preset) {
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.KPI_PRESET(projectId, preset))
  }

  /**
   * Get progress distribution
   * @param {string} projectId - Project ID
   * @param {Object} filters - Filter criteria
   * @returns {Promise<Object>} Progress distribution data
   */
  async getProgressDistribution(projectId, filters = null) {
    return await api.post(API_ENDPOINTS.SO_DASHBOARD.PROGRESS(projectId), filters)
  }

  /**
   * Get progress trend over time
   * @param {string} projectId - Project ID
   * @param {Object} params - Query parameters (startDate, endDate, interval)
   * @returns {Promise<Object>} Progress trend data
   */
  async getProgressTrend(projectId, params = {}) {
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.PROGRESS_TREND(projectId), { params })
  }

  /**
   * Get budget analysis
   * @param {string} projectId - Project ID
   * @param {Object} filters - Filter criteria
   * @returns {Promise<Object>} Budget analysis data
   */
  async getBudgetAnalysis(projectId, filters = null) {
    return await api.post(API_ENDPOINTS.SO_DASHBOARD.BUDGET(projectId), filters)
  }

  /**
   * Get spending trend over time
   * @param {string} projectId - Project ID
   * @param {Object} params - Query parameters (startDate, endDate, interval)
   * @returns {Promise<Object>} Spending trend data
   */
  async getBudgetTrend(projectId, params = {}) {
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.BUDGET_TREND(projectId), { params })
  }

  /**
   * Get over-budget nodes
   * @param {string} projectId - Project ID
   * @param {Object} params - Query parameters (minVariancePercentage, limit)
   * @returns {Promise<Array>} Over-budget nodes
   */
  async getOverBudgetNodes(projectId, params = {}) {
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.BUDGET_OVER(projectId), { params })
  }

  /**
   * Get critical over-budget nodes
   * @param {string} projectId - Project ID
   * @returns {Promise<Array>} Critical over-budget nodes
   */
  async getCriticalOverBudgetNodes(projectId) {
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.BUDGET_CRITICAL(projectId))
  }

  /**
   * Get risk assessment
   * @param {string} projectId - Project ID
   * @param {Object} filters - Filter criteria
   * @returns {Promise<Object>} Risk assessment data
   */
  async getRiskAssessment(projectId, filters = null) {
    return await api.post(API_ENDPOINTS.SO_DASHBOARD.RISK(projectId), filters)
  }

  /**
   * Calculate risk level for specific node
   * @param {string} nodeId - Node ID
   * @returns {Promise<Object>} Node risk level
   */
  async getNodeRiskLevel(nodeId) {
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.RISK_NODE(nodeId))
  }

  /**
   * Get high-risk nodes
   * @param {string} projectId - Project ID
   * @param {Object} params - Query parameters (limit)
   * @returns {Promise<Array>} High-risk nodes
   */
  async getHighRiskNodes(projectId, params = {}) {
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.RISK_HIGH(projectId), { params })
  }

  /**
   * Get critical-risk nodes
   * @param {string} projectId - Project ID
   * @returns {Promise<Array>} Critical-risk nodes
   */
  async getCriticalRiskNodes(projectId) {
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.RISK_CRITICAL(projectId))
  }

  /**
   * Get recent activity timeline
   * @param {string} projectId - Project ID
   * @param {Object} filters - Filter criteria
   * @param {number} page - Page number
   * @param {number} size - Page size
   * @returns {Promise<Object>} Activity timeline (paginated)
   */
  async getActivity(projectId, filters = null, page = 0, size = 50) {
    return await api.post(
      `${API_ENDPOINTS.SO_DASHBOARD.ACTIVITY(projectId)}?page=${page}&size=${size}`,
      filters
    )
  }

  /**
   * Get activity by date range
   * @param {string} projectId - Project ID
   * @param {Object} params - Query parameters (startDate, endDate, page, size)
   * @returns {Promise<Object>} Activity timeline (paginated)
   */
  async getActivityByDateRange(projectId, params = {}) {
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.ACTIVITY_DATE_RANGE(projectId), { params })
  }

  /**
   * Get detailed node report
   * @param {string} projectId - Project ID
   * @param {Object} filters - Filter criteria
   * @param {number} page - Page number
   * @param {number} size - Page size
   * @returns {Promise<Object>} Detailed node report (paginated)
   */
  async getDetailedReport(projectId, filters = null, page = 0, size = 20) {
    return await api.post(
      `${API_ENDPOINTS.SO_DASHBOARD.NODES(projectId)}?page=${page}&size=${size}`,
      filters
    )
  }

  /**
   * Get problem nodes
   * @param {string} projectId - Project ID
   * @param {Object} params - Query parameters (page, size)
   * @returns {Promise<Object>} Problem nodes (paginated)
   */
  async getProblemNodes(projectId, params = {}) {
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.NODES_PROBLEMS(projectId), { params })
  }

  /**
   * Get critical nodes
   * @param {string} projectId - Project ID
   * @param {Object} params - Query parameters (page, size)
   * @returns {Promise<Object>} Critical nodes (paginated)
   */
  async getCriticalNodes(projectId, params = {}) {
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.NODES_CRITICAL(projectId), { params })
  }

  /**
   * Get delayed nodes
   * @param {string} projectId - Project ID
   * @param {Object} params - Query parameters (minDelayDays, page, size)
   * @returns {Promise<Object>} Delayed nodes (paginated)
   */
  async getDelayedNodes(projectId, params = {}) {
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.NODES_DELAYED(projectId), { params })
  }

  /**
   * Generate executive summary
   * @param {string} projectId - Project ID
   * @param {Object} filters - Filter criteria
   * @returns {Promise<string>} Executive summary text
   */
  async getExecutiveSummary(projectId, filters = null) {
    return await api.post(API_ENDPOINTS.SO_DASHBOARD.SUMMARY(projectId), filters)
  }

  /**
   * Get dashboard insights
   * @param {string} projectId - Project ID
   * @param {Object} filters - Filter criteria
   * @returns {Promise<Object>} Dashboard insights
   */
  async getInsights(projectId, filters = null) {
    return await api.post(API_ENDPOINTS.SO_DASHBOARD.INSIGHTS(projectId), filters)
  }

  /**
   * Export dashboard to PDF
   * @param {string} projectId - Project ID
   * @param {Object} filters - Filter criteria
   * @returns {Promise<Blob>} PDF file blob
   */
  async exportToPDF(projectId, filters = null) {
    return await api.post(API_ENDPOINTS.SO_DASHBOARD.EXPORT_PDF(projectId), filters, {
      responseType: 'blob'
    })
  }

  /**
   * Export dashboard to Excel
   * @param {string} projectId - Project ID
   * @param {Object} filters - Filter criteria
   * @returns {Promise<Blob>} Excel file blob
   */
  async exportToExcel(projectId, filters = null) {
    return await api.post(API_ENDPOINTS.SO_DASHBOARD.EXPORT_EXCEL(projectId), filters, {
      responseType: 'blob'
    })
  }

  /**
   * Get default filter configuration
   * @returns {Promise<Object>} Default filters
   */
  async getDefaultFilters() {
    return await api.get(API_ENDPOINTS.SO_DASHBOARD.FILTERS_DEFAULT)
  }

  /**
   * Validate filter request
   * @param {Object} filters - Filter criteria to validate
   * @returns {Promise<Object>} Validation result
   */
  async validateFilters(filters) {
    return await api.post(API_ENDPOINTS.SO_DASHBOARD.FILTERS_VALIDATE, filters)
  }

  /**
   * Build default filter object
   * @returns {Object} Default filter structure
   */
  buildDefaultFilters() {
    return {
      dateRangePreset: 'LAST_30_DAYS',
      startDate: null,
      endDate: null,
      hierarchyLevels: [],
      minHierarchyLevel: null,
      maxHierarchyLevel: null,
      statuses: [],
      priorities: [],
      riskLevels: [],
      budgetStatus: 'All',
      overBudgetOnly: false,
      underBudgetOnly: false,
      minBudgetVariancePercentage: null,
      maxBudgetVariancePercentage: null,
      timelineStatus: 'All',
      delayedOnly: false,
      minDelayDays: null,
      minProgressPercentage: null,
      maxProgressPercentage: null,
      progressRange: null,
      nodeTypes: [],
      searchTerm: null,
      criticalOnly: false,
      problemNodesOnly: false,
      sortBy: 'nodeName',
      sortDirection: 'ASC'
    }
  }

  /**
   * Format date for API (YYYY-MM-DDTHH:mm:ss)
   * @param {Date|string} date - Date to format
   * @returns {string} Formatted date string
   */
  formatDateForAPI(date) {
    if (!date) return null
    const d = new Date(date)
    return d.toISOString().slice(0, 19)
  }

  /**
   * Get date range for preset
   * @param {string} preset - Date range preset
   * @returns {Object} Start and end dates
   */
  getDateRangeForPreset(preset) {
    const now = new Date()
    const endDate = new Date(now)
    let startDate = new Date(now)

    switch (preset) {
      case 'LAST_7_DAYS':
        startDate.setDate(startDate.getDate() - 7)
        break
      case 'LAST_30_DAYS':
        startDate.setDate(startDate.getDate() - 30)
        break
      case 'LAST_90_DAYS':
        startDate.setDate(startDate.getDate() - 90)
        break
      case 'THIS_MONTH':
        startDate = new Date(now.getFullYear(), now.getMonth(), 1)
        break
      case 'THIS_QUARTER': {
        const quarter = Math.floor(now.getMonth() / 3)
        startDate = new Date(now.getFullYear(), quarter * 3, 1)
        break
      }
      case 'THIS_YEAR':
        startDate = new Date(now.getFullYear(), 0, 1)
        break
      case 'ALL_TIME':
        return { startDate: null, endDate: null }
      default:
        startDate.setDate(startDate.getDate() - 30)
    }

    return {
      startDate: this.formatDateForAPI(startDate),
      endDate: this.formatDateForAPI(endDate)
    }
  }
}

export default new SODashboardService()
