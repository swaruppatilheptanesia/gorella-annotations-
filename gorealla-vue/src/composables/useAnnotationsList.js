// composables/useAnnotationsList.js
import { ref, computed, watch } from 'vue'
import noteService from 'src/services/api/note.service'

export function useAnnotationsList(props, canvas, pinObjects, shapeObjects, currentPage = null) {
  const selectedAnnotation = ref(null)
  const annotationNotes = ref([])
  const loadingNotes = ref(false)
  const drawerOpen = ref(true)

  // Get annotations list (pins and shapes)
  const annotationsList = computed(() => {
    const list = []

    // Add pins
    pinObjects.value.forEach((pinObj, pinId) => {
      console.log('━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━')
      console.log('🔍 PROCESSING PIN IN COMPOSABLE')
      console.log('Pin ID:', pinId)
      console.log('Pin Object Keys:', Object.keys(pinObj))
      console.log('pinObj.pinType:', pinObj.pinType)
      console.log('pinObj.pinData:', pinObj.pinData)
      console.log('pinObj.pageNumber:', pinObj.pageNumber)
      console.log('currentPage?.value:', currentPage?.value)
      console.log('━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━')

      // For PDF, filter by current page
      if (currentPage && pinObj.pageNumber !== currentPage.value) {
        console.log('⚠️ SKIPPING - Page mismatch')
        return
      }

      console.log('✅ ADDING PIN TO LIST')

      list.push({
        id: pinId,
        type: 'pin',
        objectType: pinObj.pinType || pinObj.pinData?.pinType || 'NOTE',
        color: pinObj.pinColor || pinObj.pinData?.pinColor || 'RED',
        timestamp: pinObj.pinData?.insertDate || pinObj.pinData?.timestamp,
        videoTime: pinObj.pinData?.pdfCoordinates?.videoTime,
        pageNumber: pinObj.pageNumber,
        noteCount: 0, // Will be loaded
        fabricObject: pinObj
      })
    })

    // Add shapes
    shapeObjects.value.forEach((shapeObj, shapeId) => {
      // For PDF, filter by current page
      if (currentPage && shapeObj.pageNumber !== currentPage.value) {
        return
      }

      list.push({
        id: shapeId,
        type: 'shape',
        objectType: shapeObj.shapeAnnotationType || 'NOTE',
        color: shapeObj.shapeAnnotationColor || 'RED',
        shapeType: shapeObj.shapeType,
        timestamp: shapeObj.shapeData?.insertDate || shapeObj.shapeData?.timestamp,
        videoTime: shapeObj.shapeData?.pdfCoordinates?.videoTime,
        pageNumber: shapeObj.pageNumber,
        noteCount: 0, // Will be loaded
        fabricObject: shapeObj
      })
    })

    // Sort: pins first, then shapes, each chronologically
    list.sort((a, b) => {
      // First by type (pins before shapes)
      if (a.type !== b.type) {
        return a.type === 'pin' ? -1 : 1
      }
      // Then by timestamp (oldest first)
      const timeA = new Date(a.timestamp || 0).getTime()
      const timeB = new Date(b.timestamp || 0).getTime()
      return timeA - timeB
    })

    return list
  })

  // Load note counts for all annotations
  const loadNoteCounts = async () => {
    if (!props.galleryItem?.nodeId) return

    try {
      const response = await noteService.getNodeNotes(props.galleryItem.nodeId)
      if (response.success && response.data) {
        const allNotes = response.data.content || response.data
        const notesArray = Array.isArray(allNotes) ? allNotes : []

        // Count notes for each annotation
        annotationsList.value.forEach(annotation => {
          const objectNotes = notesArray.filter(note => note.flagId === annotation.id)
          annotation.noteCount = objectNotes.length
        })
      }
    } catch (error) {
      console.error('Failed to load note counts:', error)
    }
  }

  // Select annotation from list
  const selectAnnotation = async (annotation) => {
    if (!canvas.value) return

    selectedAnnotation.value = annotation

    // Switch to select mode
    const setModeFunction = window.__fabricViewerSetMode
    if (setModeFunction) {
      setModeFunction('select')
    }

    // Select the object on canvas
    canvas.value.discardActiveObject()
    canvas.value.setActiveObject(annotation.fabricObject)
    canvas.value.requestRenderAll()

    // Center on the object
    centerOnObject(annotation.fabricObject)

    // Load notes for this annotation
    await loadAnnotationNotes(annotation.id)
  }

  // Center canvas on object
  const centerOnObject = (fabricObject) => {
    if (!canvas.value || !fabricObject) return

    const zoom = canvas.value.getZoom()
    const vpCenter = canvas.value.getVpCenter()
    const objCenter = fabricObject.getCenterPoint()

    const deltaX = vpCenter.x - objCenter.x
    const deltaY = vpCenter.y - objCenter.y

    canvas.value.relativePan({ x: deltaX * zoom, y: deltaY * zoom })
    canvas.value.requestRenderAll()
  }

  // Load notes for selected annotation
  const loadAnnotationNotes = async (annotationId) => {
    if (!annotationId || !props.galleryItem?.nodeId) {
      annotationNotes.value = []
      return
    }

    loadingNotes.value = true
    try {
      // Check if it's a temporary annotation
      if (annotationId.startsWith('temp-')) {
        // Load from temp notes data (passed from parent)
        const tempNotesData = window.__fabricViewerTempNotes || []
        annotationNotes.value = tempNotesData.filter(note => note.flagId === annotationId)
      } else {
        // Load from API
        const response = await noteService.getNodeNotes(props.galleryItem.nodeId)
        if (response.success && response.data) {
          const allNotes = response.data.content || response.data
          annotationNotes.value = Array.isArray(allNotes)
            ? allNotes.filter(note => note.flagId === annotationId)
            : []
        } else {
          annotationNotes.value = []
        }
      }
    } catch (error) {
      console.error('Failed to load notes:', error)
      annotationNotes.value = []
    } finally {
      loadingNotes.value = false
    }
  }

  // Watch for canvas selection changes
  const setupSelectionSync = () => {
    if (!canvas.value) return

    canvas.value.on('selection:created', (e) => {
      syncSelectionFromCanvas(e.selected)
    })

    canvas.value.on('selection:updated', (e) => {
      syncSelectionFromCanvas(e.selected)
    })

    canvas.value.on('selection:cleared', () => {
      selectedAnnotation.value = null
      annotationNotes.value = []
    })
  }

  // Sync selection from canvas to list
  const syncSelectionFromCanvas = async (selected) => {
    if (!selected || selected.length !== 1) {
      selectedAnnotation.value = null
      annotationNotes.value = []
      return
    }

    const obj = selected[0]
    const objId = obj.isPin ? obj.pinId : (obj.isShape ? obj.shapeId : null)

    if (!objId) return

    const annotation = annotationsList.value.find(a => a.id === objId)
    if (annotation) {
      selectedAnnotation.value = annotation
      await loadAnnotationNotes(objId)

      // Scroll to item in list
      scrollToAnnotation(objId)
    }
  }

  // Scroll drawer to show selected annotation
  const scrollToAnnotation = (annotationId) => {
    // This will be implemented in the component using this composable
    const event = new CustomEvent('scroll-to-annotation', { detail: { annotationId } })
    window.dispatchEvent(event)
  }

  // Toggle drawer
  const toggleDrawer = () => {
    drawerOpen.value = !drawerOpen.value
  }

  // Watch for changes in pins/shapes
  watch([pinObjects, shapeObjects, currentPage], () => {
    loadNoteCounts()
  }, { deep: true, immediate: true })

  return {
    annotationsList,
    selectedAnnotation,
    annotationNotes,
    loadingNotes,
    drawerOpen,
    selectAnnotation,
    loadAnnotationNotes,
    loadNoteCounts,
    setupSelectionSync,
    toggleDrawer
  }
}
