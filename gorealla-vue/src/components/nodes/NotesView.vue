<template>
  <div class="notes-view" :class="{ 'notes-view--dark': $q.dark.isActive }">
    <!-- Title Bar -->
    <div class="view-title-bar">
      <q-btn
        flat
        dense
        round
        icon="arrow_back"
        @click="handleBack"
      >
        <q-tooltip>Back</q-tooltip>
      </q-btn>
      <div class="title-content">
        <q-icon name="sticky_note_2" size="24px" class="q-mr-sm" />
        <div>
          <h6 class="title-text">Notes</h6>
          <p class="subtitle-text">{{ nodeName }}</p>
        </div>
      </div>
      <div class="title-actions">
        <q-btn
          flat
          round
          dense
          icon="refresh"
          @click="loadNotes(true)"
        >
          <q-tooltip>Refresh</q-tooltip>
        </q-btn>
        <q-btn
          flat
          dense
          icon="add"
          label="Add"
          color="primary"
          @click="handleAddNote"
        />
      </div>
    </div>

    <!-- Content Area -->
    <q-scroll-area class="notes-content">
      <!-- Loading State -->
      <div v-if="isLoadingNotes" class="text-center q-pa-xl">
        <q-spinner-dots size="50px" color="primary" />
      </div>

      <!-- Empty State -->
      <div v-else-if="notes.length === 0" class="empty-state text-center q-pa-xl">
        <q-icon name="sticky_note_2" size="80px" color="grey-4" />
        <p class="text-h6 text-grey-6 q-mt-md q-mb-none">No notes yet</p>
        <p class="text-caption text-grey-5">Create your first note to get started</p>
      </div>

      <!-- Notes List -->
      <div v-else class="notes-list q-pa-md q-pb-xl">
        <q-card
          v-for="(note, index) in notes"
          :key="note.recCode"
          flat
          bordered
          class="note-card"
        >
          <q-card-section class="note-content">
            <!-- Note Header with Avatar -->
            <div class="note-main">
              <q-avatar size="40px" color="primary" text-color="white">
                <q-icon name="person" size="20px" />
              </q-avatar>

              <div class="note-info">
                <!-- Author and Date -->
                <div class="note-header-row">
                  <span class="note-author">{{ note.insertUserName || 'Unknown User' }}</span>
                  <span class="note-date">{{ formatDateTime(note.insertDate) }}</span>
                </div>

                <!-- Subject -->
                <div v-if="note.subject" class="note-subject">
                  {{ note.subject }}
                </div>

                <!-- Note Content -->
                <div class="note-content-container">
                  <div
                    class="note-text"
                    v-html="getDisplayContent(note)"
                  ></div>

                  <!-- More/Less Button -->
                  <div
                    v-if="isContentTruncated(note.noteContent)"
                    class="note-expand-controls q-mt-xs"
                  >
                    <q-btn
                      :label="isNoteExpanded(note.recCode) ? 'Show less' : 'Show more'"
                      size="sm"
                      flat
                      dense
                      color="primary"
                      @click="toggleNoteExpansion(note.recCode)"
                    />
                  </div>
                </div>

                <!-- Mentions Display -->
                <div v-if="note.mentions && note.mentions.length > 0" class="note-mentions q-mt-sm">
                  <q-chip
                    v-for="mention in note.mentions"
                    :key="mention.recCode"
                    size="sm"
                    :color="$q.dark.isActive ? 'grey-8' : 'grey-3'"
                    :text-color="$q.dark.isActive ? 'white' : 'grey-9'"
                    icon="alternate_email"
                    dense
                  >
                    {{ mention.name }}
                  </q-chip>
                </div>

                <!-- Note Badges -->
                <div v-if="note.noteType !== 'General' || note.isImportant || note.isPrivate" class="note-badges q-mt-sm">
                  <q-chip
                    v-if="note.noteType !== 'General'"
                    :label="note.noteType"
                    size="sm"
                    dense
                    :color="$q.dark.isActive ? 'grey-8' : 'grey-3'"
                    :text-color="$q.dark.isActive ? 'white' : 'grey-9'"
                  />
                  <q-chip
                    v-if="note.isImportant"
                    label="Important"
                    size="sm"
                    dense
                    color="orange"
                    text-color="white"
                    icon="star"
                  />
                  <q-chip
                    v-if="note.isPrivate"
                    label="Private"
                    size="sm"
                    dense
                    color="purple"
                    text-color="white"
                    icon="lock"
                  />
                </div>
              </div>
            </div>

            <!-- Actions -->
            <div class="note-actions">
              <q-btn
                flat
                round
                dense
                size="sm"
                icon="edit"
                color="primary"
                @click="handleEditNote(note)"
                :disable="!canEditNoteWithTimestamp(note, index)"
              >
                <q-tooltip>{{ getEditTooltipText(note, index) }}</q-tooltip>
              </q-btn>
              <q-btn
                flat
                round
                dense
                size="sm"
                icon="delete"
                color="negative"
                @click="handleDeleteNote(note)"
                :disable="!canEditNoteWithTimestamp(note, index)"
              >
                <q-tooltip>
                  {{ canEditNoteWithTimestamp(note, index) ? 'Delete note' : getEditTooltipText(note, index) }}
                </q-tooltip>
              </q-btn>
            </div>
          </q-card-section>
        </q-card>
      </div>
    </q-scroll-area>

    <!-- Full-Screen Slide-Up Panel for Add/Edit Note -->
    <transition name="slide-up">
      <div v-if="showNotePanel" class="note-panel-overlay" @click.self="handleCancelNote">
        <div class="note-panel" :class="{ 'note-panel--dark': $q.dark.isActive }">
          <!-- Panel Content -->
          <NoteEditor
            :node-id="nodeId"
            v-model="currentNoteData"
            :users="projectUsers"
            :existing-note="editingNote"
            :readonly="false"
            @note-saved="handleNoteSaved"
            @cancel-note="handleCancelNote"
            @note-changed="handleNoteChange"
          />
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useQuasar } from 'quasar'
import { useAuthStore } from 'stores/auth'
import noteService from 'src/services/api/note.service'
import { showSuccess, showError } from 'src/utils/notification'
import NoteEditor from './NoteEditor.vue'

// Props
const props = defineProps({
  nodeId: {
    type: String,
    required: true
  },
  nodeName: {
    type: String,
    required: true
  },
  projectUsers: {
    type: Array,
    default: () => []
  }
})

// Emits
const emit = defineEmits(['back'])

// Composables
const $q = useQuasar()
const authStore = useAuthStore()

// State
const isLoadingNotes = ref(false)
const notes = ref([])
const expandedNotes = ref(new Set())
const TRUNCATE_WORDS = 50

// Note panel state
const showNotePanel = ref(false)
const editingNote = ref(null)
const currentNoteData = ref({
  subject: '',
  noteContent: '',
  mentions: []
})

// Methods
const handleBack = () => {
  emit('back')
}

const formatDateTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('en-GB', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const loadNotes = async (forceRefresh = false) => {
  if (!forceRefresh && notes.value.length > 0) {
    return
  }

  isLoadingNotes.value = true
  try {
    const response = await noteService.getNodeNotes(props.nodeId)
    if (response.success) {
      notes.value = (response.data.content || [])
        .filter(note => !note.flagId)
        .map(note => ({
          ...note,
          mentions: note.mentions || []
        }))
    }
  } catch (error) {
    console.error('Failed to load notes:', error)
    showError('Failed to load notes')
  } finally {
    isLoadingNotes.value = false
  }
}

const handleAddNote = () => {
  editingNote.value = null
  currentNoteData.value = {
    subject: '',
    noteContent: '',
    mentions: []
  }
  showNotePanel.value = true
}

const handleEditNote = (note) => {
  editingNote.value = {
    ...note,
    subject: note.subject || '',
    noteContent: note.noteContent || '',
    mentions: note.mentions || []
  }

  currentNoteData.value = {
    subject: note.subject || '',
    noteContent: note.noteContent || '',
    mentions: note.mentions || []
  }

  showNotePanel.value = true
}

const handleNoteChange = (noteData) => {
  currentNoteData.value = noteData
}

const handleNoteSaved = async () => {
  // Close panel and refresh notes list
  showNotePanel.value = false
  await loadNotes(true)
  resetNoteForm()
}

const handleCancelNote = () => {
  showNotePanel.value = false
  resetNoteForm()
}

const resetNoteForm = () => {
  editingNote.value = null
  currentNoteData.value = {
    subject: '',
    noteContent: '',
    mentions: []
  }
}

const handleDeleteNote = async (note) => {
  $q.dialog({
    title: 'Delete Note',
    message: 'Are you sure you want to delete this note?',
    cancel: true,
    persistent: true
  }).onOk(async () => {
    try {
      await noteService.deleteNote(note.recCode)
      showSuccess('Note deleted')
      await loadNotes(true)
    } catch (error) {
      showError('Failed to delete note')
      console.error('Delete note error:', error)
    }
  })
}

const isNewestNote = (note, index) => {
  return index === 0
}

const canEditNote = (note) => {
  return authStore.user?.recCode === note.insertUser
}

const canEditNoteWithTimestamp = (note, index) => {
  if (!canEditNote(note)) {
    return false
  }

  if (notes.value.length > 1 && !isNewestNote(note, index)) {
    return false
  }

  return true
}

const getEditTooltipText = (note, index) => {
  if (!canEditNote(note)) {
    return "You don't have permission to edit this note"
  }

  if (notes.value.length > 1 && !isNewestNote(note, index)) {
    return "Note locked due to new note activity"
  }

  return "Edit note"
}

const isContentTruncated = (content, wordLimit = TRUNCATE_WORDS) => {
  if (!content) return false
  return content.split(' ').length > wordLimit
}

const toggleNoteExpansion = (noteId) => {
  if (expandedNotes.value.has(noteId)) {
    expandedNotes.value.delete(noteId)
  } else {
    expandedNotes.value.add(noteId)
  }
}

const isNoteExpanded = (noteId) => {
  return expandedNotes.value.has(noteId)
}

const getDisplayContent = (note) => {
  if (!isContentTruncated(note.noteContent)) {
    return note.noteContent
  }

  if (isNoteExpanded(note.recCode)) {
    return note.noteContent
  }

  return noteService.createNoteExcerpt(note.noteContent, TRUNCATE_WORDS * 10)
}

// Watch for nodeId changes
watch(() => props.nodeId, () => {
  loadNotes(true)
}, { immediate: true })

// Watch for projectUsers changes
watch(() => props.projectUsers, (newUsers) => {
  if (newUsers && newUsers.length > 0) {
    console.log('Project users updated:', newUsers.length)
  }
}, { immediate: true, deep: true })

// Expose methods for parent component
defineExpose({
  loadNotes
})
</script>

<style lang="scss" scoped>
.notes-view {
  display: flex;
  flex-direction: column;
  height: 100%;
  background-color: var(--q-background);

  &--dark {
    .notes-content {
      background-color: #121212;
    }

    .modern-note-card {
      background: #2a2a2a;
      border-color: #505050;
      color: #e0e0e0;

      .note-author-info {
        .text-weight-medium {
          color: #e0e0e0;
        }

        .text-caption {
          color: #9e9e9e !important;
        }
      }

      .note-subject {
        color: #64b5f6;
        border-bottom-color: #1565c0;
      }

      .note-content {
        color: #e0e0e0;
      }

      .note-mentions {
        border-top-color: #505050;

        .text-caption {
          color: #9e9e9e !important;
        }
      }
    }

    .empty-state {
      .q-icon {
        color: #616161 !important;
      }

      p {
        color: #9e9e9e !important;
      }
    }
  }
}

.view-title-bar {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid var(--q-border-color);
  gap: 8px;

  .title-content {
    display: flex;
    align-items: center;
    flex: 1;

    .title-text {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
      line-height: 1.2;
    }

    .subtitle-text {
      margin: 0;
      font-size: 11px;
      opacity: 0.7;
      line-height: 1.2;
    }
  }

  .title-actions {
    display: flex;
    gap: 4px;
  }
}

.notes-content {
  flex: 1;
  height: calc(100vh - 64px);
  background-color: var(--q-background);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 64px 24px;
  text-align: center;
}

.notes-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.note-card {
  transition: all 0.2s ease;
  border-left: 3px solid var(--q-primary);

  &:hover {
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }
}

.note-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 10px !important;
}

.note-main {
  display: flex;
  gap: 10px;
  flex: 1;
}

.note-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
}

.note-header-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;

  .note-author {
    font-size: 13px;
    font-weight: 600;
  }

  .note-date {
    font-size: 10px;
    color: var(--q-text-secondary);
  }
}

.note-subject {
  font-size: 14px;
  font-weight: 500;
  color: var(--q-primary);
}

.note-content-container {
  .note-text {
    font-size: 12px;
    line-height: 1.5;
    color: var(--q-text-primary);

    :deep(p) {
      margin: 0 0 8px 0;
      &:last-child {
        margin-bottom: 0;
      }
    }

    :deep(ul), :deep(ol) {
      margin: 8px 0;
      padding-left: 20px;
    }

    :deep(blockquote) {
      border-left: 3px solid var(--q-border-color);
      margin: 8px 0;
      padding-left: 12px;
      opacity: 0.8;
    }
  }
}

.note-mentions {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.note-badges {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.note-actions {
  display: flex;
  gap: 2px;
}

// Dark mode
body.body--dark {
  .note-card {
    &:hover {
      box-shadow: 0 2px 8px rgba(255, 255, 255, 0.1);
    }
  }
}

// Full-Screen Slide-Up Panel
.note-panel-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 9000;
  display: flex;
  align-items: flex-end;

  @media (min-width: 600px) {
    align-items: center;
    justify-content: center;
  }
}

.note-panel {
  background: white;
  width: 100%;
  height: 90vh;
  border-radius: 16px 16px 0 0;
  display: flex;
  flex-direction: column;
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.15);
  direction: ltr !important;
  overflow: hidden;

  @media (min-width: 600px) {
    width: 90%;
    max-width: 800px;
    height: 85vh;
    border-radius: 16px;
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  }

  &--dark {
    background: #1e1e1e;
    color: #e0e0e0;
  }
}

// Slide-up animation
.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.3s ease;
}

.slide-up-enter-from,
.slide-up-leave-to {
  opacity: 0;
}

.slide-up-enter-from .note-panel,
.slide-up-leave-to .note-panel {
  transform: translateY(100%);

  @media (min-width: 600px) {
    transform: translateY(50px) scale(0.95);
  }
}

.slide-up-enter-to .note-panel,
.slide-up-leave-from .note-panel {
  transform: translateY(0) scale(1);
}

// Responsive adjustments
@media (max-width: 599px) {
  .view-title-bar {
    padding: 12px;

    .title-content {
      .title-text {
        font-size: 14px;
      }

      .subtitle-text {
        font-size: 10px;
      }
    }
  }

  .notes-content {
    height: calc(100vh - 60px);
  }
}
</style>
