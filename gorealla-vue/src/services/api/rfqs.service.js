/* eslint-disable no-useless-catch */
// src/services/api/rfqs.service.js
import { api } from 'boot/axios'
import { API_ENDPOINTS } from 'src/constants/api.constants'

class RFQsService {

  // === CRUD Operations ===

  /**
   * Create new RFQ from approved indent
   * @param {Object} rfqData - RFQ creation data
   * @returns {Promise<Object>} Created RFQ
   */
  async createRFQ(rfqData) {
    try {
      const response = await api.post(API_ENDPOINTS.RFQS.BASE, rfqData)
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get RFQ by ID
   * @param {string} rfqId - RFQ ID
   * @returns {Promise<Object>} RFQ data
   */
  async getRFQById(rfqId) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.BY_ID(rfqId))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get RFQ by number
   * @param {string} rfqNumber - RFQ number
   * @returns {Promise<Object>} RFQ data
   */
  async getRFQByNumber(rfqNumber) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.BY_NUMBER(rfqNumber))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Update RFQ
   * @param {string} rfqId - RFQ ID
   * @param {Object} rfqData - Updated RFQ data
   * @returns {Promise<Object>} Updated RFQ
   */
  async updateRFQ(rfqId, rfqData) {
    try {
      const response = await api.put(API_ENDPOINTS.RFQS.BY_ID(rfqId), rfqData)
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Delete RFQ (soft delete)
   * @param {string} rfqId - RFQ ID
   * @returns {Promise<void>}
   */
  async deleteRFQ(rfqId) {
    try {
      await api.delete(API_ENDPOINTS.RFQS.BY_ID(rfqId))
    } catch (error) {
      throw error
    }
  }

  /**
   * Get all RFQs with pagination
   * @param {Object} params - Pagination parameters
   * @returns {Promise<Object>} Paginated RFQs
   */
  async getAllRFQs(params = {}) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.BASE, { params })
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Search RFQs
   * @param {string} query - Search query
   * @param {Object} params - Additional parameters
   * @returns {Promise<Array>} RFQs array
   */
  async searchRFQs(query, params = {}) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.SEARCH, {
        params: { query, ...params }
      })
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Advanced search RFQs
   * @param {Object} searchCriteria - Advanced search criteria
   * @returns {Promise<Object>} Search results
   */
  async advancedSearchRFQs(searchCriteria) {
    try {
      const response = await api.post(API_ENDPOINTS.RFQS.ADVANCED_SEARCH, searchCriteria)
      return response
    } catch (error) {
      throw error
    }
  }

  // === Workflow Operations ===

  /**
   * Send RFQ to vendors
   * @param {string} rfqId - RFQ ID
   * @returns {Promise<Object>} Updated RFQ
   */
  async sendRFQToVendors(rfqId) {
    try {
      const response = await api.post(API_ENDPOINTS.RFQS.SEND(rfqId))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Close RFQ
   * @param {string} rfqId - RFQ ID
   * @returns {Promise<Object>} Updated RFQ
   */
  async closeRFQ(rfqId) {
    try {
      const response = await api.post(API_ENDPOINTS.RFQS.CLOSE(rfqId))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Reopen RFQ
   * @param {string} rfqId - RFQ ID
   * @returns {Promise<Object>} Updated RFQ
   */
  async reopenRFQ(rfqId) {
    try {
      const response = await api.post(API_ENDPOINTS.RFQS.REOPEN(rfqId))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Cancel RFQ
   * @param {string} rfqId - RFQ ID
   * @param {string} cancellationReason - Cancellation reason
   * @returns {Promise<Object>} Updated RFQ
   */
  async cancelRFQ(rfqId, cancellationReason) {
    try {
      const response = await api.post(API_ENDPOINTS.RFQS.CANCEL(rfqId), null, {
        params: { cancellationReason }
      })
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Assign approval workflow
   * @param {string} rfqId - RFQ ID
   * @param {string} workflowId - Workflow ID
   * @returns {Promise<Object>} Updated RFQ
   */
  async assignApprovalWorkflow(rfqId, workflowId) {
    try {
      const response = await api.post(API_ENDPOINTS.RFQS.ASSIGN_WORKFLOW(rfqId), null, {
        params: { workflowId }
      })
      return response
    } catch (error) {
      throw error
    }
  }

  // === Query Operations ===

  /**
   * Get RFQs by project
   * @param {string} projectNodeId - Project node ID
   * @param {Object} params - Pagination parameters
   * @returns {Promise<Object>} Paginated RFQs
   */
  async getRFQsByProject(projectNodeId, params = {}) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.BY_PROJECT(projectNodeId), { params })
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get RFQs by source indent
   * @param {string} indentId - Indent ID
   * @param {Object} params - Pagination parameters
   * @returns {Promise<Object>} Paginated RFQs
   */
  async getRFQsBySourceIndent(indentId, params = {}) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.BY_INDENT(indentId), { params })
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get RFQs by status
   * @param {string} status - RFQ status
   * @returns {Promise<Array>} RFQs array
   */
  async getRFQsByStatus(status) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.BY_STATUS(status))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get RFQs by approval status
   * @param {string} approvalStatus - Approval status
   * @returns {Promise<Array>} RFQs array
   */
  async getRFQsByApprovalStatus(approvalStatus) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.BY_APPROVAL_STATUS(approvalStatus))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get approved RFQs
   * @returns {Promise<Array>} RFQs array
   */
  async getApprovedRFQs() {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.APPROVED)
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get overdue RFQs
   * @returns {Promise<Array>} RFQs array
   */
  async getOverdueRFQs() {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.OVERDUE)
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get RFQs awaiting vendor response
   * @returns {Promise<Array>} RFQs array
   */
  async getRFQsAwaitingVendorResponse() {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.AWAITING_RESPONSE)
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get RFQs by location
   * @param {string} locationId - Location ID
   * @returns {Promise<Array>} RFQs array
   */
  async getRFQsByLocation(locationId) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.BY_LOCATION(locationId))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get RFQs by date range
   * @param {string} startDate - Start date (ISO format)
   * @param {string} endDate - End date (ISO format)
   * @returns {Promise<Array>} RFQs array
   */
  async getRFQsByDateRange(startDate, endDate) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.DATE_RANGE, {
        params: { startDate, endDate }
      })
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get RFQs due by date
   * @param {string} date - Due date (ISO format)
   * @returns {Promise<Array>} RFQs array
   */
  async getRFQsDueByDate(date) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.DUE_BY(date))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get recent RFQs
   * @param {number} limit - Number of RFQs to fetch
   * @returns {Promise<Array>} RFQs array
   */
  async getRecentRFQs(limit = 10) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.RECENT, {
        params: { limit }
      })
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get RFQs pending approval for user
   * @param {string} userId - User ID
   * @returns {Promise<Array>} RFQs array
   */
  async getRFQsPendingApprovalForUser(userId) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.PENDING_APPROVAL_USER(userId))
      return response
    } catch (error) {
      throw error
    }
  }

  // === RFQ Items Operations ===

  /**
   * Get RFQ items
   * @param {string} rfqId - RFQ ID
   * @returns {Promise<Array>} Items array
   */
  async getRFQItems(rfqId) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.ITEMS(rfqId))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get RFQ item by ID
   * @param {string} itemId - Item ID
   * @returns {Promise<Object>} Item data
   */
  async getRFQItemById(itemId) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.ITEM_BY_ID(itemId))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Add item to RFQ
   * @param {string} rfqId - RFQ ID
   * @param {Object} itemData - Item data
   * @returns {Promise<Object>} Added item
   */
  async addRFQItem(rfqId, itemData) {
    try {
      const response = await api.post(API_ENDPOINTS.RFQS.ADD_ITEM(rfqId), itemData)
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Update RFQ item
   * @param {string} rfqId - RFQ ID
   * @param {string} itemId - Item ID
   * @param {Object} itemData - Updated item data
   * @returns {Promise<Object>} Updated item
   */
  async updateRFQItem(rfqId, itemId, itemData) {
    try {
      const response = await api.put(API_ENDPOINTS.RFQS.UPDATE_ITEM(rfqId, itemId), itemData)
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Remove item from RFQ
   * @param {string} rfqId - RFQ ID
   * @param {string} itemId - Item ID
   * @returns {Promise<void>}
   */
  async removeRFQItem(rfqId, itemId) {
    try {
      await api.delete(API_ENDPOINTS.RFQS.REMOVE_ITEM(rfqId, itemId))
    } catch (error) {
      throw error
    }
  }

  // === RFQ Vendors Operations ===

  /**
   * Get RFQ vendors
   * @param {string} rfqId - RFQ ID
   * @returns {Promise<Array>} Vendors array
   */
  async getRFQVendors(rfqId) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.VENDORS(rfqId))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get RFQ vendor by ID
   * @param {string} rfqId - RFQ ID
   * @param {string} vendorId - Vendor ID
   * @returns {Promise<Object>} Vendor data
   */
  async getRFQVendorById(rfqId, vendorId) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.VENDOR_BY_ID(rfqId, vendorId))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Add vendor to RFQ
   * @param {string} rfqId - RFQ ID
   * @param {Object} vendorData - Vendor data
   * @returns {Promise<Object>} Added vendor
   */
  async addRFQVendor(rfqId, vendorData) {
    try {
      const response = await api.post(API_ENDPOINTS.RFQS.ADD_VENDOR(rfqId), vendorData)
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Update RFQ vendor
   * @param {string} rfqId - RFQ ID
   * @param {string} vendorId - Vendor ID
   * @param {Object} vendorData - Updated vendor data
   * @returns {Promise<Object>} Updated vendor
   */
  async updateRFQVendor(rfqId, vendorId, vendorData) {
    try {
      const response = await api.put(API_ENDPOINTS.RFQS.UPDATE_VENDOR(rfqId, vendorId), vendorData)
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Remove vendor from RFQ
   * @param {string} rfqId - RFQ ID
   * @param {string} vendorId - Vendor ID
   * @returns {Promise<void>}
   */
  async removeRFQVendor(rfqId, vendorId) {
    try {
      await api.delete(API_ENDPOINTS.RFQS.REMOVE_VENDOR(rfqId, vendorId))
    } catch (error) {
      throw error
    }
  }

  // === Vendor Response Operations ===

  /**
   * Record vendor response
   * @param {string} rfqId - RFQ ID
   * @param {string} vendorId - Vendor ID
   * @param {string} vendorStatus - Vendor status
   * @param {string} responseNotes - Response notes
   * @returns {Promise<Object>} Updated vendor
   */
  async recordVendorResponse(rfqId, vendorId, vendorStatus, responseNotes = null) {
    try {
      const params = { vendorStatus }
      if (responseNotes) params.responseNotes = responseNotes

      const response = await api.post(API_ENDPOINTS.RFQS.VENDOR_RESPONSE(rfqId, vendorId), null, { params })
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Record quotation submission
   * @param {string} rfqId - RFQ ID
   * @param {string} vendorId - Vendor ID
   * @param {string} validUntil - Valid until date (ISO format)
   * @returns {Promise<Object>} Updated vendor
   */
  async recordQuotationSubmission(rfqId, vendorId, validUntil) {
    try {
      const response = await api.post(API_ENDPOINTS.RFQS.VENDOR_QUOTATION(rfqId, vendorId), null, {
        params: { validUntil }
      })
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Record vendor decline
   * @param {string} rfqId - RFQ ID
   * @param {string} vendorId - Vendor ID
   * @param {string} declineReason - Decline reason
   * @returns {Promise<Object>} Updated vendor
   */
  async recordVendorDecline(rfqId, vendorId, declineReason) {
    try {
      const response = await api.post(API_ENDPOINTS.RFQS.VENDOR_DECLINE(rfqId, vendorId), null, {
        params: { declineReason }
      })
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Send reminder to vendor
   * @param {string} rfqId - RFQ ID
   * @param {string} vendorId - Vendor ID
   * @returns {Promise<Object>} Result
   */
  async sendVendorReminder(rfqId, vendorId) {
    try {
      const response = await api.post(API_ENDPOINTS.RFQS.VENDOR_REMINDER(rfqId, vendorId))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Record communication with vendor
   * @param {string} rfqId - RFQ ID
   * @param {string} vendorId - Vendor ID
   * @param {string} channel - Communication channel
   * @param {string} notes - Communication notes
   * @returns {Promise<Object>} Result
   */
  async recordCommunication(rfqId, vendorId, channel, notes) {
    try {
      const response = await api.post(API_ENDPOINTS.RFQS.RECORD_COMMUNICATION(rfqId, vendorId), null, {
        params: { channel, notes }
      })
      return response
    } catch (error) {
      throw error
    }
  }

  // === Follow-up Operations ===

  /**
   * Schedule follow-up with vendor
   * @param {string} rfqId - RFQ ID
   * @param {string} vendorId - Vendor ID
   * @param {string} followUpDate - Follow-up date (ISO format)
   * @returns {Promise<Object>} Result
   */
  async scheduleFollowUp(rfqId, vendorId, followUpDate) {
    try {
      const response = await api.post(API_ENDPOINTS.RFQS.SCHEDULE_FOLLOWUP(rfqId, vendorId), null, {
        params: { followUpDate }
      })
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get vendors requiring follow-up
   * @param {string} date - Date (ISO format)
   * @returns {Promise<Array>} Vendors array
   */
  async getVendorsRequiringFollowUp(date) {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.FOLLOWUPS(date))
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get overdue follow-ups
   * @returns {Promise<Array>} Vendors array
   */
  async getOverdueFollowUps() {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.FOLLOWUPS_OVERDUE)
      return response
    } catch (error) {
      throw error
    }
  }

  // === Statistics Operations ===

  /**
   * Get RFQ statistics
   * @returns {Promise<Object>} Statistics
   */
  async getRFQStatistics() {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.STATISTICS)
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get dashboard metrics
   * @returns {Promise<Object>} Dashboard metrics
   */
  async getDashboardMetrics() {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.DASHBOARD_METRICS)
      return response
    } catch (error) {
      throw error
    }
  }

  /**
   * Get approval statistics
   * @returns {Promise<Object>} Approval statistics
   */
  async getApprovalStatistics() {
    try {
      const response = await api.get(API_ENDPOINTS.RFQS.APPROVAL_STATISTICS)
      return response
    } catch (error) {
      throw error
    }
  }

  // === Utility Methods ===

  /**
   * Get RFQ status icon
   * @param {string} status - RFQ status
   * @returns {string} Icon name
   */
  getRFQStatusIcon(status) {
    const iconMap = {
      'Draft': 'edit_note',
      'Ready': 'check_circle',
      'Sent': 'send',
      'InProgress': 'autorenew',
      'Closed': 'done_all',
      'Cancelled': 'cancel'
    }
    return iconMap[status] || 'help_outline'
  }

  /**
   * Get RFQ status color
   * @param {string} status - RFQ status
   * @returns {string} Color name
   */
  getRFQStatusColor(status) {
    const colorMap = {
      'Draft': 'grey',
      'Ready': 'blue',
      'Sent': 'purple',
      'InProgress': 'orange',
      'Closed': 'green',
      'Cancelled': 'red'
    }
    return colorMap[status] || 'grey'
  }

  /**
   * Get approval status color
   * @param {string} status - Approval status
   * @returns {string} Color name
   */
  getApprovalStatusColor(status) {
    const colorMap = {
      'Pending': 'orange',
      'InProgress': 'blue',
      'Approved': 'green',
      'Rejected': 'red',
      'Cancelled': 'grey'
    }
    return colorMap[status] || 'grey'
  }

  /**
   * Get vendor response status color
   * @param {string} status - Vendor response status
   * @returns {string} Color name
   */
  getVendorResponseStatusColor(status) {
    const colorMap = {
      'Pending': 'grey',
      'Viewed': 'blue',
      'Interested': 'cyan',
      'Declined': 'red',
      'Quoted': 'green',
      'NotResponding': 'orange'
    }
    return colorMap[status] || 'grey'
  }

  /**
   * Format RFQ display name
   * @param {Object} rfq - RFQ object
   * @returns {string} Formatted display name
   */
  formatRFQDisplayName(rfq) {
    if (!rfq) return 'N/A'
    return `${rfq.rfqNumber} - ${rfq.rfqTitle || 'Untitled'}`
  }

  /**
   * Check if RFQ is overdue
   * @param {Object} rfq - RFQ object
   * @returns {boolean} True if overdue
   */
  isRFQOverdue(rfq) {
    if (!rfq || !rfq.quotationDueDate) return false
    const dueDate = new Date(rfq.quotationDueDate)
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    return dueDate < today && rfq.rfqStatus !== 'Closed' && rfq.rfqStatus !== 'Cancelled'
  }

  /**
   * Get days until due
   * @param {Object} rfq - RFQ object
   * @returns {number} Days until due (negative if overdue)
   */
  getDaysUntilDue(rfq) {
    if (!rfq || !rfq.quotationDueDate) return null
    const dueDate = new Date(rfq.quotationDueDate)
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    dueDate.setHours(0, 0, 0, 0)
    const diffTime = dueDate - today
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
    return diffDays
  }

  /**
   * Format currency
   * @param {number} value - Currency value
   * @param {string} currency - Currency symbol
   * @returns {string} Formatted currency
   */
  formatCurrency(value, currency = '₹') {
    if (!value) return `${currency}0`
    return `${currency}${parseFloat(value).toLocaleString('en-IN', {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2
    })}`
  }

  /**
   * Calculate vendor response rate
   * @param {Object} rfq - RFQ object
   * @returns {number} Response rate percentage
   */
  calculateVendorResponseRate(rfq) {
    if (!rfq || !rfq.vendors || rfq.vendors.length === 0) return 0

    const respondedVendors = rfq.vendors.filter(v =>
      v.vendorStatus === 'Quoted' ||
      v.vendorStatus === 'Declined' ||
      v.vendorStatus === 'Interested'
    ).length

    return Math.round((respondedVendors / rfq.vendors.length) * 100)
  }

  /**
   * Get RFQ progress info
   * @param {Object} rfq - RFQ object
   * @returns {Object} Progress information
   */
  getRFQProgress(rfq) {
    if (!rfq) return { percentage: 0, label: 'N/A' }

    if (rfq.rfqStatus === 'Draft') {
      return { percentage: 10, label: 'Draft' }
    } else if (rfq.rfqStatus === 'Ready') {
      return { percentage: 30, label: 'Ready to Send' }
    } else if (rfq.rfqStatus === 'Sent') {
      return { percentage: 50, label: 'Sent to Vendors' }
    } else if (rfq.rfqStatus === 'InProgress') {
      const responseRate = this.calculateVendorResponseRate(rfq)
      return { percentage: 50 + (responseRate / 2), label: `${responseRate}% Responded` }
    } else if (rfq.rfqStatus === 'Closed') {
      return { percentage: 100, label: 'Closed' }
    } else if (rfq.rfqStatus === 'Cancelled') {
      return { percentage: 0, label: 'Cancelled' }
    }

    return { percentage: 0, label: 'Unknown' }
  }
}

export default new RFQsService()
