<!-- src/components/pdf/NoteItem.vue -->
<template>
  <div class="note-item" :class="{ 'note-editing': isEditing }">
    <div class="note-header row items-center q-mb-sm">
      <!-- User Avatar -->
      <q-avatar size="24px" color="primary" text-color="white" class="q-mr-sm">
        {{ getUserInitials(note.insertUserName || note.insertUser) }}
      </q-avatar>

      <!-- User Info -->
      <div class="col">
        <div class="text-subtitle2">{{ note.insertUserName || note.insertUser }}</div>
        <div class="text-caption text-grey-6">
          {{ formatDate(note.insertDate) }}
          <span v-if="note.updateDate && note.updateDate !== note.insertDate">
            • Edited {{ formatDate(note.updateDate) }}
          </span>
        </div>
      </div>

      <!-- Note Order Badge -->
      <q-badge
        :label="`#${note.noteOrder}`"
        color="grey-5"
        text-color="white"
        class="q-mr-sm"
      />

      <!-- Actions Menu -->
      <q-btn
        v-if="isEditable && !isEditing"
        flat
        dense
        round
        icon="more_vert"
        size="sm"
      >
        <q-menu>
          <q-list dense>
            <q-item clickable v-close-popup @click="$emit('edit', note.recCode)">
              <q-item-section avatar>
                <q-icon name="edit" />
              </q-item-section>
              <q-item-section>Edit</q-item-section>
            </q-item>
            <q-item clickable v-close-popup @click="confirmDelete">
              <q-item-section avatar>
                <q-icon name="delete" color="negative" />
              </q-item-section>
              <q-item-section>Delete</q-item-section>
            </q-item>
          </q-list>
        </q-menu>
      </q-btn>
    </div>

    <!-- Note Content -->
    <div class="note-content">
      <!-- View Mode -->
      <div v-if="!isEditing" class="note-text">
        <div class="text-body2 pre-line">{{ note.noteText }}</div>

        <!-- Edit Status Indicator -->
        <div v-if="!note.isEditable" class="text-caption text-orange-6 q-mt-xs">
          <q-icon name="lock" size="xs" class="q-mr-xs" />
          This note can no longer be edited
        </div>
      </div>

      <!-- Edit Mode -->
      <div v-else class="note-edit">
        <q-input
          v-model="editText"
          type="textarea"
          rows="3"
          :maxlength="NOTE_CONSTANTS.MAX_LENGTH"
          outlined
          dense
          autofocus
          @keyup.ctrl.enter="saveEdit"
          @keyup.esc="cancelEdit"
        />

        <div class="row justify-between items-center q-mt-sm">
          <div class="text-caption text-grey-6">
            {{ editText.length }}/{{ NOTE_CONSTANTS.MAX_LENGTH }}
          </div>
          <div class="row q-gutter-sm">
            <q-btn
              flat
              dense
              label="Cancel"
              @click="cancelEdit"
              size="sm"
            />
            <q-btn
              color="primary"
              dense
              label="Save"
              @click="saveEdit"
              :disable="!editText.trim() || editText === note.noteText"
              size="sm"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { date } from 'quasar'
import { NOTE_CONSTANTS } from 'src/constants/pdf-pin.constants'

const props = defineProps({
  note: {
    type: Object,
    required: true
  },
  isEditable: {
    type: Boolean,
    default: false
  },
  isEditing: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['edit', 'save', 'cancel', 'delete'])

// Reactive state
const editText = ref('')

// Methods
const getUserInitials = (userName) => {
  if (!userName) return '?'
  const words = userName.split(' ')
  if (words.length >= 2) {
    return (words[0][0] + words[1][0]).toUpperCase()
  }
  return userName.substring(0, 2).toUpperCase()
}

const formatDate = (dateString) => {
  if (!dateString) return ''

  const noteDate = new Date(dateString)
  const now = new Date()
  const diffInMs = now - noteDate
  const diffInDays = Math.floor(diffInMs / (1000 * 60 * 60 * 24))

  if (diffInDays === 0) {
    // Today - show time
    return date.formatDate(noteDate, 'HH:mm')
  } else if (diffInDays === 1) {
    // Yesterday
    return 'Yesterday'
  } else if (diffInDays < 7) {
    // This week - show day name
    return date.formatDate(noteDate, 'dddd')
  } else if (diffInDays < 365) {
    // This year - show month and day
    return date.formatDate(noteDate, 'MMM D')
  } else {
    // Older - show full date
    return date.formatDate(noteDate, 'MMM D, YYYY')
  }
}

const saveEdit = () => {
  if (!editText.value.trim() || editText.value === props.note.noteText) return

  emit('save', props.note.recCode, editText.value.trim())
}

const cancelEdit = () => {
  editText.value = props.note.noteText
  emit('cancel')
}

const confirmDelete = () => {
  // Show confirmation dialog
  const confirmed = confirm('Are you sure you want to delete this note? This action cannot be undone.')
  if (confirmed) {
    emit('delete', props.note.recCode)
  }
}

// Watch for editing mode changes
watch(() => props.isEditing, (isEditing) => {
  if (isEditing) {
    editText.value = props.note.noteText
  }
})

// Initialize edit text
if (props.isEditing) {
  editText.value = props.note.noteText
}
</script>

<style lang="scss" scoped>
.note-item {
  border: 1px solid $grey-4;
  border-radius: 8px;
  padding: 12px;
  background: white;
  transition: all 0.2s ease;

  &:hover {
    border-color: $grey-5;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  }

  &.note-editing {
    border-color: $primary;
    box-shadow: 0 0 0 1px rgba($primary, 0.3);
  }
}

.note-header {
  margin-bottom: 8px;
}

.note-content {
  margin-left: 32px; // Align with avatar
}

.note-text {
  .pre-line {
    white-space: pre-line;
    word-wrap: break-word;
  }
}

.note-edit {
  .q-input {
    margin-bottom: 8px;
  }
}

// Mobile responsive
@media (max-width: $breakpoint-sm-max) {
  .note-item {
    padding: 8px;
  }

  .note-content {
    margin-left: 28px;
  }
}
</style>
