// src/stores/pdf-pin.js
import { defineStore } from 'pinia'
import { ref, computed, readonly } from 'vue'
import pdfPinService from 'src/services/api/pdf-pin.service'
import { showError, showSuccess } from 'src/utils/notification'
import {
  PIN_COLORS,
  PIN_TYPES,
  PIN_STATUS,
  INTERACTION_MODES
} from 'src/constants/pdf-pin.constants'

export const usePdfPinStore = defineStore('pdfPin', () => {
  // State
  const currentGalleryId = ref(null)
  const currentPageNumber = ref(1)
  const pins = ref([])
  const selectedPinId = ref(null)
  const interactionMode = ref(INTERACTION_MODES.VIEW)
  const loading = ref(false)
  const loadingNotes = ref(false)

  // Pin creation state
  const pinCreationData = ref({
    color: PIN_COLORS.RED,
    type: PIN_TYPES.NOTE,
    noteText: '',
    affectedNodeId: null,
    updateNodeStatus: false,
    targetNodeStatus: null
  })

  // Statistics and metadata
  const pinStatistics = ref(null)
  const selectableNodes = ref([])
  const filters = ref({
    pageNumber: null,
    pinColors: [],
    pinStatuses: [],
    pinTypes: [],
    userIds: [],
    dateFrom: null,
    dateTo: null,
    affectedNodeId: null,
    updateNodeStatus: null
  })

  // UI state
  const showNoteModal = ref(false)
  const editingNoteId = ref(null)
  const noteModalData = ref({
    pinId: null,
    notes: [],
    expandedThread: false
  })

  // Computed
  const currentPagePins = computed(() => {
    return pins.value.filter(pin => pin.pageNumber === currentPageNumber.value)
  })

  const selectedPin = computed(() => {
    return pins.value.find(pin => pin.recCode === selectedPinId.value)
  })

  const isPinMode = computed(() => {
    return interactionMode.value === INTERACTION_MODES.PIN
  })

  const isEditMode = computed(() => {
    return interactionMode.value === INTERACTION_MODES.EDIT
  })

  const pinsByPage = computed(() => {
    const grouped = {}
    pins.value.forEach(pin => {
      if (!grouped[pin.pageNumber]) {
        grouped[pin.pageNumber] = []
      }
      grouped[pin.pageNumber].push(pin)
    })
    return grouped
  })

  const filteredPins = computed(() => {
    let filtered = [...pins.value]

    if (filters.value.pageNumber !== null) {
      filtered = filtered.filter(pin => pin.pageNumber === filters.value.pageNumber)
    }

    if (filters.value.pinColors.length > 0) {
      filtered = filtered.filter(pin => filters.value.pinColors.includes(pin.pinColor))
    }

    if (filters.value.pinStatuses.length > 0) {
      filtered = filtered.filter(pin => filters.value.pinStatuses.includes(pin.pinStatus))
    }

    if (filters.value.pinTypes.length > 0) {
      filtered = filtered.filter(pin => filters.value.pinTypes.includes(pin.pinType))
    }

    return filtered
  })

  const pinCounts = computed(() => {
    const counts = {
      total: pins.value.length,
      byColor: {},
      byType: {},
      byStatus: {},
      byPage: {}
    }

    // Initialize color counts
    Object.keys(PIN_COLORS).forEach(color => {
      counts.byColor[color] = 0
    })

    // Initialize type counts
    Object.keys(PIN_TYPES).forEach(type => {
      counts.byType[type] = 0
    })

    // Initialize status counts
    Object.keys(PIN_STATUS).forEach(status => {
      counts.byStatus[status] = 0
    })

    // Count pins
    pins.value.forEach(pin => {
      if (pin.pinColor) counts.byColor[pin.pinColor] = (counts.byColor[pin.pinColor] || 0) + 1
      if (pin.pinType) counts.byType[pin.pinType] = (counts.byType[pin.pinType] || 0) + 1
      if (pin.pinStatus) counts.byStatus[pin.pinStatus] = (counts.byStatus[pin.pinStatus] || 0) + 1
      if (pin.pageNumber) counts.byPage[pin.pageNumber] = (counts.byPage[pin.pageNumber] || 0) + 1
    })

    return counts
  })

  // Actions
  const setCurrentGallery = (galleryId) => {
    if (currentGalleryId.value !== galleryId) {
      currentGalleryId.value = galleryId
      clearPins()
      loadSelectableNodes()
    }
  }

  const setCurrentPage = (pageNumber) => {
    currentPageNumber.value = pageNumber
  }

  const setInteractionMode = (mode) => {
    interactionMode.value = mode
    if (mode !== INTERACTION_MODES.EDIT) {
      selectedPinId.value = null
    }
  }

  const clearPins = () => {
    pins.value = []
    selectedPinId.value = null
    pinStatistics.value = null
  }

  // Pin Management
  const loadPinsByGallery = async (galleryId = null, params = {}) => {
    if (galleryId) setCurrentGallery(galleryId)
    if (!currentGalleryId.value) return

    loading.value = true
    try {
      const response = await pdfPinService.getPinsByGallery(currentGalleryId.value, params)
      pins.value = response.data.content || []
    } catch (error) {
      console.error('Error loading pins:', error)
      showError('Failed to load pins')
    } finally {
      loading.value = false
    }
  }

  const loadPinsByPage = async (galleryId = null, pageNumber = null) => {
    if (galleryId) setCurrentGallery(galleryId)
    if (pageNumber !== null) setCurrentPage(pageNumber)
    if (!currentGalleryId.value) return

    loading.value = true
    try {
      const response = await pdfPinService.getPinsByPage(currentGalleryId.value, currentPageNumber.value)

      // Update pins for this page only
      const otherPagePins = pins.value.filter(pin => pin.pageNumber !== currentPageNumber.value)
      const currentPageNewPins = response.data || []
      pins.value = [...otherPagePins, ...currentPageNewPins]

    } catch (error) {
      console.error('Error loading page pins:', error)
      showError('Failed to load page pins')
    } finally {
      loading.value = false
    }
  }

  const createPin = async (pinData) => {
    if (!currentGalleryId.value) {
      showError('No gallery selected')
      return null
    }

    // if (!pinData.noteText?.trim()) {
    //  showError('Note text is required')
    //  return null
    // }

    loading.value = true
    try {
      const pinRequest = {
        nodeGalleryId: pinData.nodeGalleryId,
        pdfCoordinates: pinData.pdfCoordinates, // Now contains full coordinate system
        pinColor: pinData.pinColor,
        pinType: pinData.pinType,
        noteText: '-', // pinData.noteText.trim()'',
        affectedNodeId: pinData.affectedNodeId,
        updateNodeStatus: pinData.updateNodeStatus || false,
        targetNodeStatus: pinData.targetNodeStatus,
        imageWidth: pinData.pdfCoordinates?.imageWidth,
        imageHeight: pinData.pdfCoordinates?.imageHeight,
        zoomLevel: pinData.pdfCoordinates?.zoomLevel
      }

      const response = await pdfPinService.createPin(pinRequest)
      const newPin = response.data

      // Add to local state
      pins.value.push(newPin)

      showSuccess('Pin created successfully')
      return newPin

    } catch (error) {
      console.error('Error creating pin:', error)
      showError('Failed to create pin: ' + (error.response?.data?.message || error.message))
      return null
    } finally {
      loading.value = false
    }
  }

  const updatePinPosition = async (pinId, positionData) => {
    loading.value = true
    try {
      const updateData = {
        pdfCoordinates: positionData.pdfCoordinates
      }

      const response = await pdfPinService.updatePin(pinId, updateData)
      const updatedPin = response.data

      // Update local state
      const index = pins.value.findIndex(pin => pin.recCode === pinId)
      if (index >= 0) {
        pins.value[index] = updatedPin
      }

      return updatedPin

    } catch (error) {
      console.error('Error updating pin position:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const updatePin = async (pinId, updateData) => {
    loading.value = true
    try {
      const response = await pdfPinService.updatePin(pinId, updateData)
      const updatedPin = response.data

      // Update local state
      const index = pins.value.findIndex(pin => pin.recCode === pinId)
      if (index >= 0) {
        pins.value[index] = updatedPin
      }

      showSuccess('Pin updated successfully')
      return updatedPin

    } catch (error) {
      console.error('Error updating pin:', error)
      showError('Failed to update pin')
      throw error
    } finally {
      loading.value = false
    }
  }

  const deletePin = async (pinId) => {
    loading.value = true
    try {
      await pdfPinService.deletePin(pinId)

      // Remove from local state
      pins.value = pins.value.filter(pin => pin.recCode !== pinId)

      if (selectedPinId.value === pinId) {
        selectedPinId.value = null
      }

      showSuccess('Pin deleted successfully')

    } catch (error) {
      console.error('Error deleting pin:', error)
      showError('Failed to delete pin')
      throw error
    } finally {
      loading.value = false
    }
  }

  const selectPin = (pinId) => {
    selectedPinId.value = pinId
    setInteractionMode(INTERACTION_MODES.EDIT)
  }

  const deselectPin = () => {
    selectedPinId.value = null
    setInteractionMode(INTERACTION_MODES.VIEW)
  }

  // Note Management
  const openNoteModal = async (pinId) => {
    noteModalData.value.pinId = pinId
    noteModalData.value.expandedThread = false
    loadingNotes.value = true
    showNoteModal.value = true

    try {
      const response = await pdfPinService.getNotesByPin(pinId)
      noteModalData.value.notes = response.data || []
    } catch (error) {
      console.error('Error loading notes:', error)
      showError('Failed to load notes')
    } finally {
      loadingNotes.value = false
    }
  }

  const closeNoteModal = () => {
    showNoteModal.value = false
    editingNoteId.value = null
    noteModalData.value = {
      pinId: null,
      notes: [],
      expandedThread: false
    }
  }

  const addNoteToPin = async (pinId, noteText) => {
    // if (!noteText.trim()) {
    //  showError('Note text is required')
    //  return null
    // }

    loadingNotes.value = true
    try {
      const noteRequest = pdfPinService.createNoteRequest(noteText)
      const response = await pdfPinService.addNoteToPin(pinId, noteRequest)
      const newNote = response.data

      // Update note modal if open for this pin
      if (noteModalData.value.pinId === pinId) {
        noteModalData.value.notes.push(newNote)
      }

      // Update pin note count in local state
      const pin = pins.value.find(p => p.recCode === pinId)
      if (pin) {
        pin.noteCount = (pin.noteCount || 0) + 1
        if (!pin.notes) pin.notes = []
        pin.notes.push(newNote)
      }

      showSuccess('Note added successfully')
      return newNote

    } catch (error) {
      console.error('Error adding note:', error)
      showError('Failed to add note')
      return null
    } finally {
      loadingNotes.value = false
    }
  }

  const updateNote = async (noteId, noteText) => {
    // if (!noteText.trim()) {
    //  showError('Note text is required')
    //  return null
    // }

    loadingNotes.value = true
    try {
      const updateRequest = { noteText: noteText.trim() }
      const response = await pdfPinService.updateNote(noteId, updateRequest)
      const updatedNote = response.data

      // Update note modal
      const noteIndex = noteModalData.value.notes.findIndex(note => note.recCode === noteId)
      if (noteIndex >= 0) {
        noteModalData.value.notes[noteIndex] = updatedNote
      }

      // Update pin notes in local state
      pins.value.forEach(pin => {
        if (pin.notes) {
          const pinNoteIndex = pin.notes.findIndex(note => note.recCode === noteId)
          if (pinNoteIndex >= 0) {
            pin.notes[pinNoteIndex] = updatedNote
          }
        }
      })

      editingNoteId.value = null
      showSuccess('Note updated successfully')
      return updatedNote

    } catch (error) {
      console.error('Error updating note:', error)
      showError('Failed to update note')
      return null
    } finally {
      loadingNotes.value = false
    }
  }

  const deleteNote = async (noteId) => {
    loadingNotes.value = true
    try {
      await pdfPinService.deleteNote(noteId)

      // Remove from note modal
      noteModalData.value.notes = noteModalData.value.notes.filter(note => note.recCode !== noteId)

      // Update pin note count in local state
      pins.value.forEach(pin => {
        if (pin.notes) {
          const noteIndex = pin.notes.findIndex(note => note.recCode === noteId)
          if (noteIndex >= 0) {
            pin.notes.splice(noteIndex, 1)
            pin.noteCount = Math.max((pin.noteCount || 1) - 1, 0)
          }
        }
      })

      showSuccess('Note deleted successfully')

    } catch (error) {
      console.error('Error deleting note:', error)
      showError('Failed to delete note')
      throw error
    } finally {
      loadingNotes.value = false
    }
  }

  // Utility Actions
  const loadPinStatistics = async () => {
    if (!currentGalleryId.value) return

    try {
      const response = await pdfPinService.getPinStatistics(currentGalleryId.value)
      pinStatistics.value = response.data
    } catch (error) {
      console.error('Error loading pin statistics:', error)
    }
  }

  const loadSelectableNodes = async () => {
    if (!currentGalleryId.value) return

    try {
      const response = await pdfPinService.getSelectableNodes(currentGalleryId.value)
      selectableNodes.value = response.data || []
    } catch (error) {
      console.error('Error loading selectable nodes:', error)
    }
  }

  const searchPins = async (filterCriteria) => {
    if (!currentGalleryId.value) return

    loading.value = true
    try {
      const filterRequest = pdfPinService.createFilterRequest({
        nodeGalleryId: currentGalleryId.value,
        ...filterCriteria
      })

      const response = await pdfPinService.searchPins(filterRequest)
      pins.value = response.data.content || []

    } catch (error) {
      console.error('Error searching pins:', error)
      showError('Failed to search pins')
    } finally {
      loading.value = false
    }
  }

  const applyFilters = (newFilters) => {
    filters.value = { ...filters.value, ...newFilters }
  }

  const clearFilters = () => {
    filters.value = {
      pageNumber: null,
      pinColors: [],
      pinStatuses: [],
      pinTypes: [],
      userIds: [],
      dateFrom: null,
      dateTo: null,
      affectedNodeId: null,
      updateNodeStatus: null
    }
  }

  const setPinCreationData = (data) => {
    pinCreationData.value = { ...pinCreationData.value, ...data }
  }

  const resetPinCreationData = () => {
    pinCreationData.value = {
      color: PIN_COLORS.RED,
      type: PIN_TYPES.NOTE,
      noteText: '',
      affectedNodeId: null,
      updateNodeStatus: false,
      targetNodeStatus: null
    }
  }

  // Bulk Operations
  const bulkUpdatePinStatus = async (pinIds, status) => {
    try {
      await pdfPinService.bulkUpdatePinStatus(pinIds, status)

      // Update local state
      pins.value.forEach(pin => {
        if (pinIds.includes(pin.recCode)) {
          pin.pinStatus = status
        }
      })

      showSuccess(`${pinIds.length} pins updated successfully`)
    } catch (error) {
      console.error('Error bulk updating pin status:', error)
      showError('Failed to update pin status')
    }
  }

  const bulkUpdatePinColor = async (pinIds, color) => {
    try {
      await pdfPinService.bulkUpdatePinColor(pinIds, color)

      // Update local state
      pins.value.forEach(pin => {
        if (pinIds.includes(pin.recCode)) {
          pin.pinColor = color
        }
      })

      showSuccess(`${pinIds.length} pins updated successfully`)
    } catch (error) {
      console.error('Error bulk updating pin color:', error)
      showError('Failed to update pin color')
    }
  }

  const bulkDeletePins = async (pinIds) => {
    try {
      await pdfPinService.bulkDeletePins(pinIds)

      // Remove from local state
      pins.value = pins.value.filter(pin => !pinIds.includes(pin.recCode))

      if (pinIds.includes(selectedPinId.value)) {
        selectedPinId.value = null
      }

      showSuccess(`${pinIds.length} pins deleted successfully`)
    } catch (error) {
      console.error('Error bulk deleting pins:', error)
      showError('Failed to delete pins')
    }
  }

  return {
    // State
    currentGalleryId: readonly(currentGalleryId),
    currentPageNumber: readonly(currentPageNumber),
    pins: readonly(pins),
    selectedPinId: readonly(selectedPinId),
    interactionMode: readonly(interactionMode),
    loading: readonly(loading),
    loadingNotes: readonly(loadingNotes),
    pinCreationData: readonly(pinCreationData),
    pinStatistics: readonly(pinStatistics),
    selectableNodes: readonly(selectableNodes),
    filters: readonly(filters),
    showNoteModal: readonly(showNoteModal),
    editingNoteId: readonly(editingNoteId),
    noteModalData: readonly(noteModalData),

    // Computed
    currentPagePins,
    selectedPin,
    isPinMode,
    isEditMode,
    pinsByPage,
    filteredPins,
    pinCounts,

    // Actions
    setCurrentGallery,
    setCurrentPage,
    setInteractionMode,
    clearPins,
    loadPinsByGallery,
    loadPinsByPage,
    createPin,
    updatePin,
    deletePin,
    selectPin,
    deselectPin,
    openNoteModal,
    closeNoteModal,
    addNoteToPin,
    updateNote,
    deleteNote,
    loadPinStatistics,
    loadSelectableNodes,
    searchPins,
    applyFilters,
    clearFilters,
    setPinCreationData,
    resetPinCreationData,
    bulkUpdatePinStatus,
    bulkUpdatePinColor,
    bulkDeletePins,
    updatePinPosition
  }
})
