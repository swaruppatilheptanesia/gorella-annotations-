// src/services/api/pdf-pin.service.js
import { api } from 'boot/axios'
import { PAGINATION } from 'src/constants/api.constants'

// PDF Pin API endpoints
const PDF_PIN_ENDPOINTS = {
  BASE: '/pdf-pins',
  BY_ID: (pinId) => `/pdf-pins/${pinId}`,
  GALLERY_PINS: (galleryId) => `/pdf-pins/gallery/${galleryId}`,
  PAGE_PINS: (galleryId, page) => `/pdf-pins/gallery/${galleryId}/page/${page}`,
  SEARCH: '/pdf-pins/search',
  STATISTICS: (galleryId) => `/pdf-pins/gallery/${galleryId}/statistics`,

  // Notes endpoints
  NOTES: (pinId) => `/pdf-pins/${pinId}/notes`,
  NOTE_BY_ID: (noteId) => `/pdf-pins/notes/${noteId}`,

  // Node integration
  SELECTABLE_NODES: (galleryId) => `/pdf-pins/gallery/${galleryId}/selectable-nodes`,

  // Bulk operations
  BULK_STATUS: '/pdf-pins/bulk/status',
  BULK_COLOR: '/pdf-pins/bulk/color',
  BULK_DELETE: '/pdf-pins/bulk',

  // Permissions
  CAN_EDIT: (pinId) => `/pdf-pins/${pinId}/can-edit`,
  CAN_DELETE: (pinId) => `/pdf-pins/${pinId}/can-delete`,
  VALIDATE_GALLERY: (galleryId) => `/pdf-pins/gallery/${galleryId}/validate`
}

class PdfPinService {

  // Pin Management

  /**
   * Create a new pin
   * @param {Object} pinData - Pin creation data
   * @returns {Promise<Object>} Created pin
   */
  async createPin(pinData) {
    const response = await api.post(PDF_PIN_ENDPOINTS.BASE, pinData)
    return response
  }

  /**
   * Update an existing pin
   * @param {string} pinId - Pin ID
   * @param {Object} updateData - Update data
   * @returns {Promise<Object>} Updated pin
   */
  async updatePin(pinId, updateData) {
    const response = await api.put(PDF_PIN_ENDPOINTS.BY_ID(pinId), updateData)
    return response
  }

  /**
   * Get pin by ID
   * @param {string} pinId - Pin ID
   * @returns {Promise<Object>} Pin data
   */
  async getPinById(pinId) {
    const response = await api.get(PDF_PIN_ENDPOINTS.BY_ID(pinId))
    return response
  }

  /**
   * Delete a pin
   * @param {string} pinId - Pin ID
   * @returns {Promise<void>}
   */
  async deletePin(pinId) {
    await api.delete(PDF_PIN_ENDPOINTS.BY_ID(pinId))
  }

  // Pin Queries

  /**
   * Get all pins for a node gallery
   * @param {string} nodeGalleryId - Node gallery ID
   * @param {Object} params - Query parameters
   * @returns {Promise<Object>} Paginated pins
   */
  async getPinsByGallery(nodeGalleryId, params = {}) {
    const queryParams = {
      page: params.page || PAGINATION.DEFAULT_PAGE,
      size: params.size || PAGINATION.DEFAULT_SIZE,
      sort: params.sort || 'displayOrder',
      direction: params.direction || 'ASC'
    }

    const response = await api.get(PDF_PIN_ENDPOINTS.GALLERY_PINS(nodeGalleryId), {
      params: queryParams
    })
    return response
  }

  /**
   * Get pins for a specific PDF page
   * @param {string} nodeGalleryId - Node gallery ID
   * @param {number} pageNumber - Page number
   * @returns {Promise<Array>} Pins for the page
   */
  async getPinsByPage(nodeGalleryId, pageNumber) {
    const response = await api.get(PDF_PIN_ENDPOINTS.PAGE_PINS(nodeGalleryId, pageNumber))
    return response
  }

  /**
   * Search pins with filters
   * @param {Object} filterRequest - Filter criteria
   * @param {Object} params - Pagination parameters
   * @returns {Promise<Object>} Filtered pins
   */
  async searchPins(filterRequest, params = {}) {
    const queryParams = {
      page: params.page || PAGINATION.DEFAULT_PAGE,
      size: params.size || PAGINATION.DEFAULT_SIZE,
      sort: params.sort || 'insertDate',
      direction: params.direction || 'DESC'
    }

    const response = await api.post(PDF_PIN_ENDPOINTS.SEARCH, filterRequest, {
      params: queryParams
    })
    return response
  }

  /**
   * Get pin statistics for a gallery
   * @param {string} nodeGalleryId - Node gallery ID
   * @returns {Promise<Object>} Pin statistics
   */
  async getPinStatistics(nodeGalleryId) {
    const response = await api.get(PDF_PIN_ENDPOINTS.STATISTICS(nodeGalleryId))
    return response
  }

  // Note Management

  /**
   * Add note to a pin
   * @param {string} pinId - Pin ID
   * @param {Object} noteData - Note data
   * @returns {Promise<Object>} Created note
   */
  async addNoteToPin(pinId, noteData) {
    const response = await api.post(PDF_PIN_ENDPOINTS.NOTES(pinId), noteData)
    return response
  }

  /**
   * Update a note
   * @param {string} noteId - Note ID
   * @param {Object} updateData - Update data
   * @returns {Promise<Object>} Updated note
   */
  async updateNote(noteId, updateData) {
    const response = await api.put(PDF_PIN_ENDPOINTS.NOTE_BY_ID(noteId), updateData)
    return response
  }

  /**
   * Get notes for a pin
   * @param {string} pinId - Pin ID
   * @returns {Promise<Array>} Pin notes
   */
  async getNotesByPin(pinId) {
    const response = await api.get(PDF_PIN_ENDPOINTS.NOTES(pinId))
    return response
  }

  /**
   * Delete a note
   * @param {string} noteId - Note ID
   * @returns {Promise<void>}
   */
  async deleteNote(noteId) {
    await api.delete(PDF_PIN_ENDPOINTS.NOTE_BY_ID(noteId))
  }

  // Node Integration

  /**
   * Get selectable nodes for pin-based status updates
   * @param {string} nodeGalleryId - Node gallery ID
   * @returns {Promise<Array>} Selectable nodes
   */
  async getSelectableNodes(nodeGalleryId) {
    const response = await api.get(PDF_PIN_ENDPOINTS.SELECTABLE_NODES(nodeGalleryId))
    return response
  }

  // Bulk Operations

  /**
   * Bulk update pin status
   * @param {Array<string>} pinIds - Pin IDs
   * @param {string} status - New status
   * @returns {Promise<void>}
   */
  async bulkUpdatePinStatus(pinIds, status) {
    await api.put(PDF_PIN_ENDPOINTS.BULK_STATUS, null, {
      params: { pinIds, status }
    })
  }

  /**
   * Bulk update pin color
   * @param {Array<string>} pinIds - Pin IDs
   * @param {string} color - New color
   * @returns {Promise<void>}
   */
  async bulkUpdatePinColor(pinIds, color) {
    await api.put(PDF_PIN_ENDPOINTS.BULK_COLOR, null, {
      params: { pinIds, color }
    })
  }

  /**
   * Bulk delete pins
   * @param {Array<string>} pinIds - Pin IDs
   * @returns {Promise<void>}
   */
  async bulkDeletePins(pinIds) {
    await api.delete(PDF_PIN_ENDPOINTS.BULK_DELETE, {
      params: { pinIds }
    })
  }

  // Permissions

  /**
   * Check if user can edit pin
   * @param {string} pinId - Pin ID
   * @returns {Promise<boolean>} Can edit permission
   */
  async canEditPin(pinId) {
    const response = await api.get(PDF_PIN_ENDPOINTS.CAN_EDIT(pinId))
    return response.data.canEdit
  }

  /**
   * Check if user can delete pin
   * @param {string} pinId - Pin ID
   * @returns {Promise<boolean>} Can delete permission
   */
  async canDeletePin(pinId) {
    const response = await api.get(PDF_PIN_ENDPOINTS.CAN_DELETE(pinId))
    return response.data.canDelete
  }

  /**
   * Validate node gallery for pin creation
   * @param {string} nodeGalleryId - Node gallery ID
   * @returns {Promise<boolean>} Is valid gallery
   */
  async validateNodeGallery(nodeGalleryId) {
    const response = await api.get(PDF_PIN_ENDPOINTS.VALIDATE_GALLERY(nodeGalleryId))
    return response.data.isValid
  }

  // Utility Methods

  /**
   * Convert PDF coordinates for API (enhanced for Fabric.js)
   * @param {Object} coordinates - PDF coordinates with multiple systems
   * @returns {Object} Formatted coordinates
   */
  formatPdfCoordinates(coordinates) {
    return {
      canvasX: Number(coordinates.canvasX?.toFixed(4) || 0),
      canvasY: Number(coordinates.canvasY?.toFixed(4) || 0),
      normalizedX: Number(coordinates.normalizedX?.toFixed(6) || 0),
      normalizedY: Number(coordinates.normalizedY?.toFixed(6) || 0),
      percentageX: Number(coordinates.percentageX?.toFixed(2) || 0),
      percentageY: Number(coordinates.percentageY?.toFixed(2) || 0),
      page: coordinates.page || 1,
      imageWidth: coordinates.imageWidth || null,
      imageHeight: coordinates.imageHeight || null,
      zoomLevel: coordinates.zoomLevel ? Number(coordinates.zoomLevel.toFixed(2)) : null
    }
  }

  /**
   * Create pin data object for API (enhanced for Fabric.js)
   * @param {Object} options - Pin creation options
   * @returns {Object} Pin creation request
   */
  createPinRequest(options) {
    return {
      nodeGalleryId: options.nodeGalleryId,
      pdfCoordinates: this.formatPdfCoordinates(options.pdfCoordinates),
      pinColor: options.pinColor,
      pinType: options.pinType,
      noteText: options.noteText,
      affectedNodeId: options.affectedNodeId || null,
      updateNodeStatus: options.updateNodeStatus || false,
      targetNodeStatus: options.targetNodeStatus || null,
      imageWidth: options.imageWidth || null,
      imageHeight: options.imageHeight || null,
      zoomLevel: options.zoomLevel || null
    }
  }

  /**
   * Create note data object for API
   * @param {string} noteText - Note text
   * @returns {Object} Note creation request
   */
  createNoteRequest(noteText) {
    return {
      noteText: noteText.trim()
    }
  }

  /**
   * Create filter request for search
   * @param {Object} filters - Filter options
   * @returns {Object} Filter request
   */
  createFilterRequest(filters) {
    const filterRequest = {
      nodeGalleryId: filters.nodeGalleryId
    }

    if (filters.pageNumber !== undefined) {
      filterRequest.pageNumber = filters.pageNumber
    }
    if (filters.pinColors?.length > 0) {
      filterRequest.pinColors = filters.pinColors
    }
    if (filters.pinStatuses?.length > 0) {
      filterRequest.pinStatuses = filters.pinStatuses
    }
    if (filters.pinTypes?.length > 0) {
      filterRequest.pinTypes = filters.pinTypes
    }
    if (filters.userIds?.length > 0) {
      filterRequest.userIds = filters.userIds
    }
    if (filters.dateFrom) {
      filterRequest.dateFrom = filters.dateFrom
    }
    if (filters.dateTo) {
      filterRequest.dateTo = filters.dateTo
    }
    if (filters.affectedNodeId) {
      filterRequest.affectedNodeId = filters.affectedNodeId
    }
    if (filters.updateNodeStatus !== undefined) {
      filterRequest.updateNodeStatus = filters.updateNodeStatus
    }

    return filterRequest
  }
}

export default new PdfPinService()
