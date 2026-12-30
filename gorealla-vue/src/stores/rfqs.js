// src/stores/rfqs.js
import { defineStore } from 'pinia'
import rfqsService from 'src/services/api/rfqs.service'
import { showSuccess, showError } from 'src/utils/notification'

export const useRFQsStore = defineStore('rfqs', {
  state: () => ({
    // RFQs list
    rfqs: [],
    totalRFQs: 0,
    currentPage: 0,
    pageSize: 20,

    // Current RFQ
    currentRFQ: null,

    // Categorized RFQs
    draftRFQs: [],
    sentRFQs: [],
    overdueRFQs: [],
    awaitingResponseRFQs: [],
    recentRFQs: [],

    // Current RFQ items
    currentRFQItems: [],

    // Current RFQ vendors
    currentRFQVendors: [],

    // Loading states
    isLoading: false,
    isLoadingItems: false,
    isLoadingVendors: false,
    isSubmitting: false,

    // Filters
    filters: {
      search: '',
      projectNodeId: null,
      sourceIndentId: null,
      rfqStatus: null,
      approvalStatus: null,
      rfqType: null,
      locationId: null,
      dateRange: null,
      isOverdue: null
    },

    // Sort
    sortBy: 'rfqDate',
    sortDirection: 'DESC',

    // Cache
    rfqsCache: new Map(),
    itemsCache: new Map(),
    vendorsCache: new Map(),
    statisticsCache: new Map(),

    // Cache TTL (5 minutes)
    CACHE_TTL: 5 * 60 * 1000,
    cacheTimestamps: new Map(),

    // Statistics
    dashboardMetrics: null,
    rfqStatistics: null,
    approvalStatistics: null
  }),

  getters: {
    /**
     * Get filtered RFQs
     */
    filteredRFQs: (state) => {
      let filtered = [...state.rfqs]

      // Apply search filter
      if (state.filters.search) {
        const searchLower = state.filters.search.toLowerCase()
        filtered = filtered.filter(rfq =>
          rfq.rfqNumber?.toLowerCase().includes(searchLower) ||
          rfq.rfqTitle?.toLowerCase().includes(searchLower) ||
          rfq.rfqDescription?.toLowerCase().includes(searchLower) ||
          rfq.sourceIndentNumber?.toLowerCase().includes(searchLower)
        )
      }

      // Apply status filters
      if (state.filters.rfqStatus) {
        filtered = filtered.filter(rfq => rfq.rfqStatus === state.filters.rfqStatus)
      }

      if (state.filters.approvalStatus) {
        filtered = filtered.filter(rfq => rfq.approvalStatus === state.filters.approvalStatus)
      }

      if (state.filters.rfqType) {
        filtered = filtered.filter(rfq => rfq.rfqType === state.filters.rfqType)
      }

      // Apply project filter
      if (state.filters.projectNodeId) {
        filtered = filtered.filter(rfq => rfq.projectNodeId === state.filters.projectNodeId)
      }

      // Apply indent filter
      if (state.filters.sourceIndentId) {
        filtered = filtered.filter(rfq => rfq.sourceIndentId === state.filters.sourceIndentId)
      }

      // Apply location filter
      if (state.filters.locationId) {
        filtered = filtered.filter(rfq => rfq.locationId === state.filters.locationId)
      }

      // Apply overdue filter
      if (state.filters.isOverdue) {
        filtered = filtered.filter(rfq => rfq.isOverdue === true)
      }

      // Apply date range filter
      if (state.filters.dateRange) {
        const { start, end } = state.filters.dateRange
        filtered = filtered.filter(rfq => {
          const rfqDate = new Date(rfq.rfqDate)
          return rfqDate >= new Date(start) && rfqDate <= new Date(end)
        })
      }

      return filtered
    },

    /**
     * Get RFQ by ID from store
     */
    getRFQById: (state) => (rfqId) => {
      return state.rfqs.find(rfq => rfq.recCode === rfqId)
    },

    /**
     * Get active RFQs count
     */
    activeRFQsCount: (state) => {
      return state.rfqs.filter(rfq =>
        rfq.rfqStatus !== 'Cancelled' && rfq.rfqStatus !== 'Closed'
      ).length
    },

    /**
     * Get pending approval count
     */
    pendingApprovalCount: (state) => {
      return state.rfqs.filter(rfq =>
        rfq.approvalStatus === 'Pending' || rfq.approvalStatus === 'InProgress'
      ).length
    }
  },

  actions: {
    /**
     * Fetch all RFQs with pagination
     */
    async fetchRFQs(params = {}, force = false) {
      const cacheKey = JSON.stringify(params)

      if (!force && this.isValidCache(cacheKey) && this.rfqsCache.has(cacheKey)) {
        this.rfqs = this.rfqsCache.get(cacheKey).content
        this.totalRFQs = this.rfqsCache.get(cacheKey).total
        this.currentPage = params.page || 0
        return { content: this.rfqs, totalElements: this.totalRFQs }
      }

      this.isLoading = true

      try {
        const response = await rfqsService.getAllRFQs({
          page: params.page || 0,
          size: params.size || this.pageSize,
          sort: `${this.sortBy},${this.sortDirection}`,
          ...this.filters
        })

        if (response.success) {
          this.rfqs = response.data.content
          this.totalRFQs = response.data.totalElements
          this.currentPage = response.data.number

          // Cache results
          this.rfqsCache.set(cacheKey, {
            content: this.rfqs,
            total: this.totalRFQs
          })
          this.cacheTimestamps.set(cacheKey, Date.now())
        }

        return response.data
      } catch (error) {
        showError('Failed to fetch RFQs')
        throw error
      } finally {
        this.isLoading = false
      }
    },

    /**
     * Fetch RFQ by ID
     */
    async fetchRFQById(rfqId, force = false) {
      if (!force && this.rfqsCache.has(rfqId)) {
        this.currentRFQ = this.rfqsCache.get(rfqId)
        return this.currentRFQ
      }

      this.isLoading = true

      try {
        const response = await rfqsService.getRFQById(rfqId)

        if (response.success) {
          this.currentRFQ = response.data
          this.rfqsCache.set(rfqId, response.data)
          this.cacheTimestamps.set(rfqId, Date.now())
        }

        return response.data
      } catch (error) {
        showError('Failed to fetch RFQ details')
        throw error
      } finally {
        this.isLoading = false
      }
    },

    /**
     * Create new RFQ
     */
    async createRFQ(rfqData) {
      this.isSubmitting = true

      try {
        const response = await rfqsService.createRFQ(rfqData)

        if (response.success) {
          this.rfqs.unshift(response.data)
          this.totalRFQs++
          this.clearCache()
          showSuccess('RFQ created successfully')
        }

        return response
      } catch (error) {
        showError('Failed to create RFQ')
        throw error
      } finally {
        this.isSubmitting = false
      }
    },

    /**
     * Update RFQ
     */
    async updateRFQ(rfqId, rfqData) {
      this.isSubmitting = true

      try {
        const response = await rfqsService.updateRFQ(rfqId, rfqData)

        if (response.success) {
          const index = this.rfqs.findIndex(rfq => rfq.recCode === rfqId)
          if (index !== -1) {
            this.rfqs[index] = { ...this.rfqs[index], ...response.data }
          }

          if (this.currentRFQ?.recCode === rfqId) {
            this.currentRFQ = { ...this.currentRFQ, ...response.data }
          }

          this.rfqsCache.delete(rfqId)
          showSuccess('RFQ updated successfully')
        }

        return response
      } catch (error) {
        showError('Failed to update RFQ')
        throw error
      } finally {
        this.isSubmitting = false
      }
    },

    /**
     * Delete RFQ
     */
    async deleteRFQ(rfqId) {
      this.isSubmitting = true

      try {
        await rfqsService.deleteRFQ(rfqId)

        this.rfqs = this.rfqs.filter(rfq => rfq.recCode !== rfqId)
        this.totalRFQs--

        if (this.currentRFQ?.recCode === rfqId) {
          this.currentRFQ = null
        }

        this.clearCache()
        showSuccess('RFQ deleted successfully')
      } catch (error) {
        showError('Failed to delete RFQ')
        throw error
      } finally {
        this.isSubmitting = false
      }
    },

    /**
     * Search RFQs
     */
    async searchRFQs(query, params = {}) {
      this.isLoading = true

      try {
        const response = await rfqsService.searchRFQs(query, params)

        if (response.success) {
          this.rfqs = response.data
        }

        return response.data
      } catch (error) {
        showError('Failed to search RFQs')
        throw error
      } finally {
        this.isLoading = false
      }
    },

    // === Workflow Operations ===

    /**
     * Send RFQ to vendors
     */
    async sendRFQToVendors(rfqId) {
      this.isSubmitting = true

      try {
        const response = await rfqsService.sendRFQToVendors(rfqId)

        if (response.success) {
          this.updateRFQInStore(rfqId, response.data)
          showSuccess('RFQ sent to vendors successfully')
        }

        return response
      } catch (error) {
        showError('Failed to send RFQ')
        throw error
      } finally {
        this.isSubmitting = false
      }
    },

    /**
     * Close RFQ
     */
    async closeRFQ(rfqId) {
      this.isSubmitting = true

      try {
        const response = await rfqsService.closeRFQ(rfqId)

        if (response.success) {
          this.updateRFQInStore(rfqId, response.data)
          showSuccess('RFQ closed successfully')
        }

        return response
      } catch (error) {
        showError('Failed to close RFQ')
        throw error
      } finally {
        this.isSubmitting = false
      }
    },

    /**
     * Reopen RFQ
     */
    async reopenRFQ(rfqId) {
      this.isSubmitting = true

      try {
        const response = await rfqsService.reopenRFQ(rfqId)

        if (response.success) {
          this.updateRFQInStore(rfqId, response.data)
          showSuccess('RFQ reopened successfully')
        }

        return response
      } catch (error) {
        showError('Failed to reopen RFQ')
        throw error
      } finally {
        this.isSubmitting = false
      }
    },

    /**
     * Cancel RFQ
     */
    async cancelRFQ(rfqId, cancellationReason) {
      this.isSubmitting = true

      try {
        const response = await rfqsService.cancelRFQ(rfqId, cancellationReason)

        if (response.success) {
          this.updateRFQInStore(rfqId, response.data)
          showSuccess('RFQ cancelled successfully')
        }

        return response
      } catch (error) {
        showError('Failed to cancel RFQ')
        throw error
      } finally {
        this.isSubmitting = false
      }
    },

    // === Query Operations ===

    /**
     * Fetch RFQs by project
     */
    async fetchRFQsByProject(projectNodeId, params = {}) {
      this.isLoading = true

      try {
        const response = await rfqsService.getRFQsByProject(projectNodeId, params)

        if (response.success) {
          this.rfqs = response.data.content
          this.totalRFQs = response.data.totalElements
        }

        return response.data
      } catch (error) {
        showError('Failed to fetch project RFQs')
        throw error
      } finally {
        this.isLoading = false
      }
    },

    /**
     * Fetch RFQs by source indent
     */
    async fetchRFQsBySourceIndent(indentId, params = {}) {
      this.isLoading = true

      try {
        const response = await rfqsService.getRFQsBySourceIndent(indentId, params)

        if (response.success) {
          this.rfqs = response.data.content
          this.totalRFQs = response.data.totalElements
        }

        return response.data
      } catch (error) {
        showError('Failed to fetch indent RFQs')
        throw error
      } finally {
        this.isLoading = false
      }
    },

    /**
     * Fetch draft RFQs
     */
    async fetchDraftRFQs() {
      this.isLoading = true

      try {
        const response = await rfqsService.getRFQsByStatus('Draft')

        if (response.success) {
          this.draftRFQs = response.data
        }

        return response.data
      } catch (error) {
        showError('Failed to fetch draft RFQs')
        throw error
      } finally {
        this.isLoading = false
      }
    },

    /**
     * Fetch sent RFQs
     */
    async fetchSentRFQs() {
      this.isLoading = true

      try {
        const response = await rfqsService.getRFQsByStatus('Sent')

        if (response.success) {
          this.sentRFQs = response.data
        }

        return response.data
      } catch (error) {
        showError('Failed to fetch sent RFQs')
        throw error
      } finally {
        this.isLoading = false
      }
    },

    /**
     * Fetch overdue RFQs
     */
    async fetchOverdueRFQs() {
      this.isLoading = true

      try {
        const response = await rfqsService.getOverdueRFQs()

        if (response.success) {
          this.overdueRFQs = response.data
        }

        return response.data
      } catch (error) {
        showError('Failed to fetch overdue RFQs')
        throw error
      } finally {
        this.isLoading = false
      }
    },

    /**
     * Fetch RFQs awaiting vendor response
     */
    async fetchAwaitingResponseRFQs() {
      this.isLoading = true

      try {
        const response = await rfqsService.getRFQsAwaitingVendorResponse()

        if (response.success) {
          this.awaitingResponseRFQs = response.data
        }

        return response.data
      } catch (error) {
        showError('Failed to fetch awaiting response RFQs')
        throw error
      } finally {
        this.isLoading = false
      }
    },

    /**
     * Fetch recent RFQs
     */
    async fetchRecentRFQs(limit = 10) {
      this.isLoading = true

      try {
        const response = await rfqsService.getRecentRFQs(limit)

        if (response.success) {
          this.recentRFQs = response.data
        }

        return response.data
      } catch (error) {
        showError('Failed to fetch recent RFQs')
        throw error
      } finally {
        this.isLoading = false
      }
    },

    // === RFQ Items Operations ===

    /**
     * Fetch RFQ items
     */
    async fetchRFQItems(rfqId, force = false) {
      if (!force && this.itemsCache.has(rfqId)) {
        this.currentRFQItems = this.itemsCache.get(rfqId)
        return this.currentRFQItems
      }

      this.isLoadingItems = true

      try {
        const response = await rfqsService.getRFQItems(rfqId)

        if (response.success) {
          this.currentRFQItems = response.data
          this.itemsCache.set(rfqId, response.data)
          this.cacheTimestamps.set(`items_${rfqId}`, Date.now())
        }

        return response.data
      } catch (error) {
        showError('Failed to fetch RFQ items')
        throw error
      } finally {
        this.isLoadingItems = false
      }
    },

    /**
     * Add RFQ item
     */
    async addRFQItem(rfqId, itemData) {
      this.isLoadingItems = true

      try {
        const response = await rfqsService.addRFQItem(rfqId, itemData)

        if (response.success) {
          if (this.currentRFQ?.recCode === rfqId) {
            this.currentRFQItems.push(response.data)
          }

          this.itemsCache.delete(rfqId)
          showSuccess('Item added successfully')
        }

        return response
      } catch (error) {
        showError('Failed to add item')
        throw error
      } finally {
        this.isLoadingItems = false
      }
    },

    /**
     * Update RFQ item
     */
    async updateRFQItem(rfqId, itemId, itemData) {
      this.isLoadingItems = true

      try {
        const response = await rfqsService.updateRFQItem(rfqId, itemId, itemData)

        if (response.success) {
          const itemIndex = this.currentRFQItems.findIndex(item => item.recCode === itemId)
          if (itemIndex !== -1) {
            this.currentRFQItems[itemIndex] = { ...this.currentRFQItems[itemIndex], ...response.data }
          }

          showSuccess('Item updated successfully')
        }

        return response
      } catch (error) {
        showError('Failed to update item')
        throw error
      } finally {
        this.isLoadingItems = false
      }
    },

    /**
     * Remove RFQ item
     */
    async removeRFQItem(rfqId, itemId) {
      this.isLoadingItems = true

      try {
        await rfqsService.removeRFQItem(rfqId, itemId)

        this.currentRFQItems = this.currentRFQItems.filter(item => item.recCode !== itemId)
        this.itemsCache.delete(rfqId)

        showSuccess('Item removed successfully')
      } catch (error) {
        showError('Failed to remove item')
        throw error
      } finally {
        this.isLoadingItems = false
      }
    },

    // === RFQ Vendors Operations ===

    /**
     * Fetch RFQ vendors
     */
    async fetchRFQVendors(rfqId, force = false) {
      if (!force && this.vendorsCache.has(rfqId)) {
        this.currentRFQVendors = this.vendorsCache.get(rfqId)
        return this.currentRFQVendors
      }

      this.isLoadingVendors = true

      try {
        const response = await rfqsService.getRFQVendors(rfqId)

        if (response.success) {
          this.currentRFQVendors = response.data
          this.vendorsCache.set(rfqId, response.data)
          this.cacheTimestamps.set(`vendors_${rfqId}`, Date.now())
        }

        return response.data
      } catch (error) {
        showError('Failed to fetch RFQ vendors')
        throw error
      } finally {
        this.isLoadingVendors = false
      }
    },

    /**
     * Add RFQ vendor
     */
    async addRFQVendor(rfqId, vendorData) {
      this.isLoadingVendors = true

      try {
        const response = await rfqsService.addRFQVendor(rfqId, vendorData)

        if (response.success) {
          if (this.currentRFQ?.recCode === rfqId) {
            this.currentRFQVendors.push(response.data)
          }

          this.vendorsCache.delete(rfqId)
          showSuccess('Vendor added successfully')
        }

        return response
      } catch (error) {
        showError('Failed to add vendor')
        throw error
      } finally {
        this.isLoadingVendors = false
      }
    },

    /**
     * Update RFQ vendor
     */
    async updateRFQVendor(rfqId, vendorId, vendorData) {
      this.isLoadingVendors = true

      try {
        const response = await rfqsService.updateRFQVendor(rfqId, vendorId, vendorData)

        if (response.success) {
          const vendorIndex = this.currentRFQVendors.findIndex(v => v.recCode === vendorId)
          if (vendorIndex !== -1) {
            this.currentRFQVendors[vendorIndex] = { ...this.currentRFQVendors[vendorIndex], ...response.data }
          }

          showSuccess('Vendor updated successfully')
        }

        return response
      } catch (error) {
        showError('Failed to update vendor')
        throw error
      } finally {
        this.isLoadingVendors = false
      }
    },

    /**
     * Remove RFQ vendor
     */
    async removeRFQVendor(rfqId, vendorId) {
      this.isLoadingVendors = true

      try {
        await rfqsService.removeRFQVendor(rfqId, vendorId)

        this.currentRFQVendors = this.currentRFQVendors.filter(v => v.recCode !== vendorId)
        this.vendorsCache.delete(rfqId)

        showSuccess('Vendor removed successfully')
      } catch (error) {
        showError('Failed to remove vendor')
        throw error
      } finally {
        this.isLoadingVendors = false
      }
    },

    // === Vendor Response Operations ===

    /**
     * Record vendor response
     */
    async recordVendorResponse(rfqId, vendorId, vendorStatus, responseNotes = null) {
      this.isLoadingVendors = true

      try {
        const response = await rfqsService.recordVendorResponse(rfqId, vendorId, vendorStatus, responseNotes)

        if (response.success) {
          const vendorIndex = this.currentRFQVendors.findIndex(v => v.vendorId === vendorId)
          if (vendorIndex !== -1) {
            this.currentRFQVendors[vendorIndex] = { ...this.currentRFQVendors[vendorIndex], ...response.data }
          }

          showSuccess('Vendor response recorded')
        }

        return response
      } catch (error) {
        showError('Failed to record vendor response')
        throw error
      } finally {
        this.isLoadingVendors = false
      }
    },

    /**
     * Record quotation submission
     */
    async recordQuotationSubmission(rfqId, vendorId, validUntil) {
      this.isLoadingVendors = true

      try {
        const response = await rfqsService.recordQuotationSubmission(rfqId, vendorId, validUntil)

        if (response.success) {
          const vendorIndex = this.currentRFQVendors.findIndex(v => v.vendorId === vendorId)
          if (vendorIndex !== -1) {
            this.currentRFQVendors[vendorIndex] = { ...this.currentRFQVendors[vendorIndex], ...response.data }
          }

          showSuccess('Quotation submission recorded')
        }

        return response
      } catch (error) {
        showError('Failed to record quotation')
        throw error
      } finally {
        this.isLoadingVendors = false
      }
    },

    /**
     * Record vendor decline
     */
    async recordVendorDecline(rfqId, vendorId, declineReason) {
      this.isLoadingVendors = true

      try {
        const response = await rfqsService.recordVendorDecline(rfqId, vendorId, declineReason)

        if (response.success) {
          const vendorIndex = this.currentRFQVendors.findIndex(v => v.vendorId === vendorId)
          if (vendorIndex !== -1) {
            this.currentRFQVendors[vendorIndex] = { ...this.currentRFQVendors[vendorIndex], ...response.data }
          }

          showSuccess('Vendor decline recorded')
        }

        return response
      } catch (error) {
        showError('Failed to record decline')
        throw error
      } finally {
        this.isLoadingVendors = false
      }
    },

    /**
     * Send vendor reminder
     */
    async sendVendorReminder(rfqId, vendorId) {
      this.isLoadingVendors = true

      try {
        const response = await rfqsService.sendVendorReminder(rfqId, vendorId)

        if (response.success) {
          showSuccess('Reminder sent to vendor')
        }

        return response
      } catch (error) {
        showError('Failed to send reminder')
        throw error
      } finally {
        this.isLoadingVendors = false
      }
    },

    // === Statistics Operations ===

    /**
     * Fetch dashboard metrics
     */
    async fetchDashboardMetrics(force = false) {
      const cacheKey = 'dashboard_metrics'

      if (!force && this.isValidCache(cacheKey) && this.statisticsCache.has(cacheKey)) {
        this.dashboardMetrics = this.statisticsCache.get(cacheKey)
        return this.dashboardMetrics
      }

      try {
        const response = await rfqsService.getDashboardMetrics()

        if (response.success) {
          this.dashboardMetrics = response.data
          this.statisticsCache.set(cacheKey, response.data)
          this.cacheTimestamps.set(cacheKey, Date.now())
        }

        return response.data
      } catch (error) {
        showError('Failed to fetch dashboard metrics')
        throw error
      }
    },

    /**
     * Fetch RFQ statistics
     */
    async fetchRFQStatistics(force = false) {
      const cacheKey = 'rfq_statistics'

      if (!force && this.isValidCache(cacheKey) && this.statisticsCache.has(cacheKey)) {
        this.rfqStatistics = this.statisticsCache.get(cacheKey)
        return this.rfqStatistics
      }

      try {
        const response = await rfqsService.getRFQStatistics()

        if (response.success) {
          this.rfqStatistics = response.data
          this.statisticsCache.set(cacheKey, response.data)
          this.cacheTimestamps.set(cacheKey, Date.now())
        }

        return response.data
      } catch (error) {
        showError('Failed to fetch RFQ statistics')
        throw error
      }
    },

    // === Helper Methods ===

    /**
     * Update RFQ in store
     */
    updateRFQInStore(rfqId, updatedData) {
      const index = this.rfqs.findIndex(rfq => rfq.recCode === rfqId)
      if (index !== -1) {
        this.rfqs[index] = { ...this.rfqs[index], ...updatedData }
      }

      if (this.currentRFQ?.recCode === rfqId) {
        this.currentRFQ = { ...this.currentRFQ, ...updatedData }
      }

      this.rfqsCache.delete(rfqId)
    },

    /**
     * Set filters
     */
    setFilters(filters) {
      this.filters = { ...this.filters, ...filters }
    },

    /**
     * Clear filters
     */
    clearFilters() {
      this.filters = {
        search: '',
        projectNodeId: null,
        sourceIndentId: null,
        rfqStatus: null,
        approvalStatus: null,
        rfqType: null,
        locationId: null,
        dateRange: null,
        isOverdue: null
      }
    },

    /**
     * Set sort
     */
    setSort(sortBy, sortDirection = null) {
      if (this.sortBy === sortBy && !sortDirection) {
        this.sortDirection = this.sortDirection === 'DESC' ? 'ASC' : 'DESC'
      } else {
        this.sortBy = sortBy
        this.sortDirection = sortDirection || 'DESC'
      }

      this.fetchRFQs()
    },

    /**
     * Cache management
     */
    isValidCache(key) {
      const timestamp = this.cacheTimestamps.get(key)
      if (!timestamp) return false
      return (Date.now() - timestamp) < this.CACHE_TTL
    },

    clearCache() {
      this.rfqsCache.clear()
      this.itemsCache.clear()
      this.vendorsCache.clear()
      this.statisticsCache.clear()
      this.cacheTimestamps.clear()
    },

    clearExpiredCache() {
      const now = Date.now()
      for (const [key, timestamp] of this.cacheTimestamps.entries()) {
        if (now - timestamp >= this.CACHE_TTL) {
          this.rfqsCache.delete(key)
          this.itemsCache.delete(key)
          this.vendorsCache.delete(key)
          this.statisticsCache.delete(key)
          this.cacheTimestamps.delete(key)
        }
      }
    },

    /**
     * Utility methods from service
     */
    getRFQStatusIcon(status) {
      return rfqsService.getRFQStatusIcon(status)
    },

    getRFQStatusColor(status) {
      return rfqsService.getRFQStatusColor(status)
    },

    getApprovalStatusColor(status) {
      return rfqsService.getApprovalStatusColor(status)
    },

    getVendorResponseStatusColor(status) {
      return rfqsService.getVendorResponseStatusColor(status)
    },

    formatRFQDisplayName(rfq) {
      return rfqsService.formatRFQDisplayName(rfq)
    },

    isRFQOverdue(rfq) {
      return rfqsService.isRFQOverdue(rfq)
    },

    getDaysUntilDue(rfq) {
      return rfqsService.getDaysUntilDue(rfq)
    },

    formatCurrency(value, currency = '₹') {
      return rfqsService.formatCurrency(value, currency)
    },

    calculateVendorResponseRate(rfq) {
      return rfqsService.calculateVendorResponseRate(rfq)
    },

    getRFQProgress(rfq) {
      return rfqsService.getRFQProgress(rfq)
    },

    /**
     * Reset store
     */
    resetStore() {
      this.$reset()
      this.clearCache()
    }
  }
})
