<!-- src/components/pdf/PdfPinNoteModal.vue -->
<template>
  <q-dialog
    v-model="showModal"
    maximized
    transition-show="slide-up"
    transition-hide="slide-down"
    @hide="onModalHide"
  >
    <q-card class="note-modal-card">
      <!-- Header -->
      <q-card-section class="row items-center q-pb-sm bg-primary text-white">
        <q-icon name="push_pin" size="sm" class="q-mr-sm" />
        <div class="text-h6">Pin Notes</div>
        <q-space />
        <q-btn icon="close" flat round dense @click="closeModal" />
      </q-card-section>

      <!-- Pin Info -->
      <q-card-section v-if="selectedPin" class="q-pb-sm border-bottom">
        <div class="row items-center q-gutter-sm">
          <!-- Pin Visual -->
          <div
            class="pin-preview"
            :style="{
              backgroundColor: PIN_COLORS[selectedPin.pinColor]?.hex || '#FF0000'
            }"
          >
            {{ selectedPin.displayOrder }}
          </div>

          <!-- Pin Details -->
          <div class="col">
            <div class="text-subtitle1">
              {{ PIN_TYPES[selectedPin.pinType]?.display || selectedPin.pinType }}
            </div>
            <div class="text-caption text-grey-6">
              Page {{ selectedPin.pageNumber }} • {{ selectedPin.noteCount || 0 }} notes
            </div>
            <div class="text-caption text-grey-6">
              Created by {{ selectedPin.insertUserName || selectedPin.insertUser }}
            </div>
          </div>

          <!-- Pin Actions -->
          <div class="row q-gutter-sm">
            <q-btn
              v-if="canExpandThread && !expandedThread"
              flat
              dense
              label="Expand Thread"
              icon="expand_more"
              @click="toggleThread"
            />
            <q-btn
              v-else-if="expandedThread"
              flat
              dense
              label="Collapse Thread"
              icon="expand_less"
              @click="toggleThread"
            />
          </div>
        </div>
      </q-card-section>

      <!-- Notes Container -->
      <q-card-section class="col note-container">
        <q-scroll-area class="full-height">
          <!-- Loading State -->
          <div v-if="loadingNotes" class="row justify-center q-pa-lg">
            <q-spinner-dots size="40px" color="primary" />
          </div>

          <!-- No Notes State -->
          <div v-else-if="notes.length === 0" class="text-center q-pa-lg text-grey-6">
            <q-icon name="note_add" size="48px" class="q-mb-md" />
            <div class="text-body1">No notes yet</div>
            <div class="text-caption">Be the first to add a note to this pin</div>
          </div>

          <!-- Notes List -->
          <div v-else class="notes-thread">
            <!-- Show only latest note initially -->
            <template v-if="!expandedThread">
              <NoteItem
                :note="latestNote"
                :is-editable="canEditNote(latestNote)"
                :is-editing="editingNoteId === latestNote.recCode"
                @edit="startEditNote"
                @save="saveNote"
                @cancel="cancelEditNote"
                @delete="deleteNote"
              />

              <!-- Show thread expansion hint -->
              <div v-if="notes.length > 1" class="thread-hint q-pa-md text-center">
                <q-btn
                  flat
                  dense
                  color="primary"
                  :label="`View ${notes.length - 1} earlier note${notes.length > 2 ? 's' : ''}`"
                  icon="history"
                  @click="toggleThread"
                />
              </div>
            </template>

            <!-- Show all notes when expanded -->
            <template v-else>
              <NoteItem
                v-for="note in notes"
                :key="note.recCode"
                :note="note"
                :is-editable="canEditNote(note)"
                :is-editing="editingNoteId === note.recCode"
                @edit="startEditNote"
                @save="saveNote"
                @cancel="cancelEditNote"
                @delete="deleteNote"
                class="q-mb-sm"
              />
            </template>
          </div>
        </q-scroll-area>
      </q-card-section>

      <!-- Add Note Section -->
      <q-card-section class="q-pt-sm border-top">
        <div class="row q-gutter-sm">
          <div class="col">
            <q-input
              v-model="newNoteText"
              type="textarea"
              rows="2"
              :maxlength="NOTE_CONSTANTS.MAX_LENGTH"
              outlined
              dense
              :placeholder="NOTE_CONSTANTS.PLACEHOLDER"
              @keyup.ctrl.enter="addNote"
            />
          </div>
          <div class="col-auto flex items-end">
            <q-btn
              color="primary"
              icon="send"
              round
              :loading="loadingAction"
              :disable="!newNoteText.trim()"
              @click="addNote"
            >
              <q-tooltip>Add Note (Ctrl+Enter)</q-tooltip>
            </q-btn>
          </div>
        </div>

        <div class="row justify-between items-center q-mt-sm">
          <div class="text-caption text-grey-6">
            {{ newNoteText.length }}/{{ NOTE_CONSTANTS.MAX_LENGTH }}
          </div>
          <div class="text-caption text-grey-6">
            Notes become uneditable when new notes are added
          </div>
        </div>
      </q-card-section>
    </q-card>
  </q-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { usePdfPinStore } from 'src/stores/pdf-pin'
import NoteItem from './NoteItem.vue'
import {
  PIN_COLORS,
  PIN_TYPES,
  NOTE_CONSTANTS
} from 'src/constants/pdf-pin.constants'

// Store
const pdfPinStore = usePdfPinStore()

// Reactive state
const newNoteText = ref('')
const loadingAction = ref(false)

// Computed
const showModal = computed({
  get: () => pdfPinStore.showNoteModal,
  set: (value) => {
    if (!value) {
      pdfPinStore.closeNoteModal()
    }
  }
})

const selectedPin = computed(() => {
  if (!pdfPinStore.noteModalData.pinId) return null
  return pdfPinStore.pins.find(pin => pin.recCode === pdfPinStore.noteModalData.pinId)
})

const notes = computed(() => pdfPinStore.noteModalData.notes || [])
const loadingNotes = computed(() => pdfPinStore.loadingNotes)
const editingNoteId = computed(() => pdfPinStore.editingNoteId)
const expandedThread = computed(() => pdfPinStore.noteModalData.expandedThread)

const latestNote = computed(() => {
  const noteList = notes.value
  return noteList.length > 0 ? noteList[noteList.length - 1] : null
})

const canExpandThread = computed(() => notes.value.length > 1)

// Methods
const closeModal = () => {
  pdfPinStore.closeNoteModal()
}

const onModalHide = () => {
  // Reset form when modal closes
  newNoteText.value = ''
  loadingAction.value = false
}

const toggleThread = () => {
  pdfPinStore.noteModalData.expandedThread = !pdfPinStore.noteModalData.expandedThread
}

const addNote = async () => {
  if (!newNoteText.value.trim() || !pdfPinStore.noteModalData.pinId) return

  loadingAction.value = true
  try {
    const success = await pdfPinStore.addNoteToPin(
      pdfPinStore.noteModalData.pinId,
      newNoteText.value.trim()
    )

    if (success) {
      newNoteText.value = ''
      // Auto-expand thread when new note is added
      pdfPinStore.noteModalData.expandedThread = true
    }
  } catch (error) {
    console.error('Error adding note:', error)
  } finally {
    loadingAction.value = false
  }
}

const startEditNote = (noteId) => {
  pdfPinStore.editingNoteId = noteId
}

const saveNote = async (noteId, noteText) => {
  try {
    await pdfPinStore.updateNote(noteId, noteText)
  } catch (error) {
    console.error('Error saving note:', error)
  }
}

const cancelEditNote = () => {
  pdfPinStore.editingNoteId = null
}

const deleteNote = async (noteId) => {
  try {
    await pdfPinStore.deleteNote(noteId)
  } catch (error) {
    console.error('Error deleting note:', error)
  }
}

const canEditNote = (note) => {
  if (!note) return false
  // Note is editable if it's the user's note and it's marked as editable
  return note.isEditable && note.insertUser === getCurrentUserId()
}

const getCurrentUserId = () => {
  // This should get current user ID from auth store or similar
  // For now, return a placeholder
  return 'current-user-id'
}

// Watch for modal open to reset state
watch(showModal, (isOpen) => {
  if (isOpen) {
    newNoteText.value = ''
    loadingAction.value = false
  }
})
</script>

<style lang="scss" scoped>
.note-modal-card {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.pin-preview {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
  color: white;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}

.note-container {
  flex: 1;
  overflow: hidden;
}

.notes-thread {
  padding: 8px 0;
}

.thread-hint {
  border: 1px dashed $grey-4;
  border-radius: 4px;
  margin: 8px 0;
}

.border-bottom {
  border-bottom: 1px solid $grey-4;
}

.border-top {
  border-top: 1px solid $grey-4;
}

// Mobile responsive
@media (max-width: $breakpoint-sm-max) {
  .note-modal-card {
    .q-card-section {
      padding: 12px;
    }
  }
}
</style>
