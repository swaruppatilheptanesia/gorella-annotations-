<template>
  <div class="note-editor-redesigned" :class="{ 'note-editor--readonly': readonly }">
    <!-- Panel Header (only when not readonly) -->
    <div v-if="!readonly" class="note-panel-header">
      <q-btn
        flat
        dense
        round
        icon="close"
        @click="handleCancel"
      />
      <div class="note-panel-title">
        {{ isEditMode ? 'Edit Note' : 'New Note' }}
      </div>
      <q-btn
        flat
        dense
        label="Save"
        color="primary"
        @click="handleSave"
        class="save-btn"
        :loading="isSaving"
      />
    </div>

    <!-- Title Input - Clean, borderless -->
    <input
      v-model="noteTitle"
      type="text"
      class="note-title-input"
      :placeholder="readonly ? '' : 'Note title...'"
      :readonly="readonly"
      @input="handleChange"
    />

    <!-- Divider -->
    <div v-if="!readonly || noteTitle" class="title-divider"></div>

    <!-- Rich Text Editor Container -->
    <div class="editor-wrapper">
      <!-- Content Editor - Borderless, clean -->
      <div
        ref="editor"
        class="editor-content"
        :contenteditable="!readonly"
        @input="onEditorInput"
        @keydown="onKeyDown"
        @keyup="onKeyUp"
        @mouseup="handleTextSelection"
        @click="onEditorClick"
        :style="editorStyle"
        :data-placeholder="readonly ? '' : 'Start typing...'"
      ></div>

      <!-- Mention Dropdown -->
      <div
        v-if="showMentionDropdown && !readonly"
        class="mention-dropdown"
        :style="dropdownStyle"
      >
        <q-list dense class="mention-list">
          <q-item
            v-for="(user, index) in filteredUsers"
            :key="user.recCode"
            clickable
            @click="selectMention(user)"
            :class="{ 'mention-item-selected': index === selectedMentionIndex }"
            class="mention-item"
          >
            <q-item-section avatar>
              <q-avatar size="32px" :color="user.type === 'User' ? 'primary' : 'secondary'" text-color="white">
                {{ user.name.charAt(0).toUpperCase() }}
              </q-avatar>
            </q-item-section>
            <q-item-section>
              <q-item-label class="mention-name">{{ user.name }}</q-item-label>
              <q-item-label caption class="mention-role">
                {{ user.userRole }}
              </q-item-label>
            </q-item-section>
          </q-item>
          <q-item v-if="filteredUsers.length === 0">
            <q-item-section>
              <q-item-label class="text-grey-6">No users found</q-item-label>
            </q-item-section>
          </q-item>
        </q-list>
      </div>

      <!-- Floating Formatting Toolbar (appears on text selection - desktop only) -->
      <div
        v-if="showFloatingToolbar && !readonly && !$q.platform.is.mobile"
        class="floating-toolbar"
        :style="floatingToolbarStyle"
      >
        <q-btn
          flat
          dense
          size="sm"
          icon="format_bold"
          @click.prevent="execCommand('bold')"
          :class="{ 'toolbar-btn-active': isCommandActive('bold') }"
          class="toolbar-btn"
        >
          <q-tooltip>Bold</q-tooltip>
        </q-btn>
        <q-btn
          flat
          dense
          size="sm"
          icon="format_italic"
          @click.prevent="execCommand('italic')"
          :class="{ 'toolbar-btn-active': isCommandActive('italic') }"
          class="toolbar-btn"
        >
          <q-tooltip>Italic</q-tooltip>
        </q-btn>
        <q-btn
          flat
          dense
          size="sm"
          icon="format_underlined"
          @click.prevent="execCommand('underline')"
          :class="{ 'toolbar-btn-active': isCommandActive('underline') }"
          class="toolbar-btn"
        >
          <q-tooltip>Underline</q-tooltip>
        </q-btn>
        <div class="toolbar-separator"></div>
        <q-btn
          flat
          dense
          size="sm"
          icon="format_list_bulleted"
          @click.prevent="execCommand('insertUnorderedList')"
          class="toolbar-btn"
        >
          <q-tooltip>Bullet List</q-tooltip>
        </q-btn>
        <q-btn
          flat
          dense
          size="sm"
          icon="format_list_numbered"
          @click.prevent="execCommand('insertOrderedList')"
          class="toolbar-btn"
        >
          <q-tooltip>Numbered List</q-tooltip>
        </q-btn>
      </div>
    </div>

    <!-- Bottom Action Bar (All devices) -->
    <div v-if="!readonly" class="bottom-action-bar">
      <div class="bottom-action-content">
        <q-btn
          flat
          dense
          size="sm"
          icon="format_bold"
          @click.prevent="execCommand('bold')"
          :class="{ 'toolbar-btn-active': isCommandActive('bold') }"
          class="toolbar-btn"
        />
        <q-btn
          flat
          dense
          size="sm"
          icon="format_italic"
          @click.prevent="execCommand('italic')"
          :class="{ 'toolbar-btn-active': isCommandActive('italic') }"
          class="toolbar-btn"
        />
        <q-btn
          flat
          dense
          size="sm"
          icon="format_underlined"
          @click.prevent="execCommand('underline')"
          :class="{ 'toolbar-btn-active': isCommandActive('underline') }"
          class="toolbar-btn"
        />
        <div class="toolbar-separator"></div>
        <q-btn
          flat
          dense
          size="sm"
          icon="format_list_bulleted"
          @click.prevent="execCommand('insertUnorderedList')"
          class="toolbar-btn"
        />
        <q-btn
          flat
          dense
          size="sm"
          icon="format_list_numbered"
          @click.prevent="execCommand('insertOrderedList')"
          class="toolbar-btn"
        />
        <q-space />
        <q-btn
          flat
          dense
          size="sm"
          icon="alternate_email"
          @click.prevent="triggerMention"
          class="toolbar-btn"
        >
          <q-tooltip>Mention</q-tooltip>
        </q-btn>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, watch, onMounted, nextTick } from 'vue'
import { useQuasar } from 'quasar'
import noteService from 'src/services/api/note.service'
import { showSuccess, showError } from 'src/utils/notification'

export default {
  name: 'NoteEditor',
  props: {
    nodeId: {
      type: String,
      required: true
    },
    users: {
      type: Array,
      default: () => []
    },
    modelValue: {
      type: Object,
      default: () => ({
        subject: '',
        noteContent: '',
        mentions: []
      })
    },
    existingNote: {
      type: Object,
      default: null
    },
    readonly: {
      type: Boolean,
      default: false
    }
  },

  emits: ['note-changed', 'note-saved', 'cancel-note', 'update:modelValue'],

  setup(props, { emit }) {
    const $q = useQuasar()

    // Reactive data
    const editor = ref(null)
    const noteTitle = ref('')
    const showMentionDropdown = ref(false)
    const mentionQuery = ref('')
    const selectedMentionIndex = ref(0)
    const dropdownStyle = ref({})
    const currentMentionRange = ref(null)
    const currentMentions = ref([])
    const isSaving = ref(false)

    // Floating toolbar state
    const showFloatingToolbar = ref(false)
    const floatingToolbarStyle = ref({})
    const selectionCheckTimeout = ref(null)

    // Computed
    const isEditMode = computed(() => !!props.existingNote)
    const editorStyle = computed(() => ({
      direction: 'ltr',
      textAlign: 'left',
      unicodeBidi: 'normal'
    }))

    const filteredUsers = computed(() => {
      if (!mentionQuery.value || mentionQuery.value.length < 1) {
        return props.users.slice(0, 8)
      }
      return props.users.filter(user =>
        user.name.toLowerCase().includes(mentionQuery.value.toLowerCase())
      ).slice(0, 10)
    })

    // Methods
    const execCommand = (command, value = null) => {
      document.execCommand(command, false, value)
      editor.value?.focus()
      handleChange()

      // Re-check selection after command
      setTimeout(() => {
        handleTextSelection()
      }, 100)
    }

    const isCommandActive = (command) => {
      return document.queryCommandState(command)
    }

    const handleTextSelection = () => {
      if (props.readonly || $q.platform.is.mobile) {
        showFloatingToolbar.value = false
        return
      }

      // Clear previous timeout
      if (selectionCheckTimeout.value) {
        clearTimeout(selectionCheckTimeout.value)
      }

      // Delay to allow selection to complete
      selectionCheckTimeout.value = setTimeout(() => {
        const selection = window.getSelection()
        if (!selection || selection.isCollapsed || selection.toString().trim().length === 0) {
          showFloatingToolbar.value = false
          return
        }

        // Check if selection is within our editor
        const range = selection.getRangeAt(0)
        if (!editor.value?.contains(range.commonAncestorContainer)) {
          showFloatingToolbar.value = false
          return
        }

        // Position floating toolbar above selection
        const rect = range.getBoundingClientRect()
        const editorRect = editor.value.getBoundingClientRect()

        floatingToolbarStyle.value = {
          position: 'absolute',
          top: `${rect.top - editorRect.top - 45}px`,
          left: `${rect.left - editorRect.left + (rect.width / 2)}px`,
          transform: 'translateX(-50%)',
          zIndex: 1000
        }

        showFloatingToolbar.value = true
      }, 50)
    }

    const onEditorInput = () => {
      checkForMentions()
      showFloatingToolbar.value = false
    }

    const onKeyDown = (event) => {
      if (showMentionDropdown.value) {
        if (event.key === 'ArrowDown') {
          event.preventDefault()
          selectedMentionIndex.value = Math.min(
            selectedMentionIndex.value + 1,
            filteredUsers.value.length - 1
          )
        } else if (event.key === 'ArrowUp') {
          event.preventDefault()
          selectedMentionIndex.value = Math.max(selectedMentionIndex.value - 1, 0)
        } else if (event.key === 'Enter') {
          event.preventDefault()
          if (filteredUsers.value[selectedMentionIndex.value]) {
            selectMention(filteredUsers.value[selectedMentionIndex.value])
          }
        } else if (event.key === 'Escape') {
          hideMentionDropdown()
        }
      }
    }

    // eslint-disable-next-line no-unused-vars
    const onKeyUp = (event) => {
      if (!showMentionDropdown.value) {
        checkForMentions()
      }
    }

    const onEditorClick = () => {
      if (showMentionDropdown.value) {
        hideMentionDropdown()
      }
      showFloatingToolbar.value = false
    }

    const triggerMention = () => {
      // Insert @ symbol at cursor position
      document.execCommand('insertText', false, '@')
      editor.value?.focus()
    }

    const checkForMentions = () => {
      if (props.readonly) return

      const selection = window.getSelection()
      if (selection.rangeCount === 0) return

      const range = selection.getRangeAt(0)
      const textNode = range.startContainer

      if (textNode.nodeType !== Node.TEXT_NODE) {
        hideMentionDropdown()
        return
      }

      const text = textNode.textContent
      const cursorPos = range.startOffset

      let atIndex = -1
      for (let i = cursorPos - 1; i >= 0; i--) {
        if (text[i] === '@') {
          if (i === 0 || text[i - 1] === ' ' || text[i - 1] === '\n') {
            atIndex = i
            break
          }
        } else if (text[i] === ' ' || text[i] === '\n') {
          break
        }
      }

      if (atIndex !== -1) {
        const query = text.substring(atIndex + 1, cursorPos)
        if (query.length >= 0) {
          mentionQuery.value = query
          currentMentionRange.value = {
            textNode,
            startOffset: atIndex,
            endOffset: cursorPos
          }
          showMentionDropdownAtCursor()
          selectedMentionIndex.value = 0
        }
      } else {
        hideMentionDropdown()
      }
    }

    const showMentionDropdownAtCursor = () => {
      const selection = window.getSelection()
      const range = selection.getRangeAt(0)
      const rect = range.getBoundingClientRect()
      const editorRect = editor.value.getBoundingClientRect()

      dropdownStyle.value = {
        position: 'absolute',
        top: `${rect.bottom - editorRect.top + 5}px`,
        left: `${rect.left - editorRect.left}px`,
        zIndex: 2000
      }
      showMentionDropdown.value = true
    }

    const hideMentionDropdown = () => {
      showMentionDropdown.value = false
      mentionQuery.value = ''
      currentMentionRange.value = null
      selectedMentionIndex.value = 0
    }

    const selectMention = (user) => {
      if (!currentMentionRange.value) return

      const { textNode, startOffset, endOffset } = currentMentionRange.value

      // Calculate accurate position in the full document text for backend
      const mentionPosition = calculateMentionPosition(startOffset)

      // Create mention chip element
      const mentionId = `mention-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`
      const mentionChip = document.createElement('span')
      mentionChip.className = 'mention-chip'
      mentionChip.contentEditable = 'false'
      mentionChip.dataset.mentionId = mentionId
      mentionChip.dataset.recCode = user.recCode
      mentionChip.dataset.userRole = user.userRole
      mentionChip.innerHTML = `
        <span class="mention-text">@${user.name}</span>
        <span class="mention-remove" data-action="remove-mention" style="margin-left: 4px; cursor: pointer; color: #666;">&times;</span>
      `
      mentionChip.style.cssText = `
        background: #e3f2fd;
        border: 1px solid #2196f3;
        border-radius: 12px;
        padding: 2px 8px;
        margin: 0 2px;
        display: inline-block;
        color: #1976d2;
        font-size: 14px;
        white-space: nowrap;
      `

      mentionChip.addEventListener('click', (event) => {
        if (event.target.dataset.action === 'remove-mention') {
          removeMention(mentionChip)
          event.preventDefault()
          event.stopPropagation()
        }
      })

      const range = document.createRange()
      range.setStart(textNode, startOffset)
      range.setEnd(textNode, endOffset)
      range.deleteContents()

      const spaceNode = document.createTextNode('\u00A0')
      range.insertNode(spaceNode)
      range.insertNode(mentionChip)

      // Backend-compatible mention structure with accurate position
      const mention = {
        id: mentionId,
        recCode: user.recCode,
        name: user.name,
        userRole: user.userRole,
        mentionPosition: mentionPosition
      }
      currentMentions.value.push(mention)

      const newRange = document.createRange()
      newRange.setStartAfter(spaceNode)
      newRange.collapse(true)
      const selection = window.getSelection()
      selection.removeAllRanges()
      selection.addRange(newRange)

      hideMentionDropdown()
      editor.value.focus()
    }

    const calculateMentionPosition = (textOffset) => {
      if (!editor.value) return textOffset

      // Get text content before the mention point to calculate accurate position
      const range = document.createRange()
      range.setStart(editor.value, 0)
      range.setEnd(currentMentionRange.value.textNode, textOffset)

      const textContent = range.toString()
      return textContent.length
    }

    const removeMention = (chipElement) => {
      const mentionId = chipElement.dataset.mentionId

      const mentionIndex = currentMentions.value.findIndex(m => m.id === mentionId)
      if (mentionIndex !== -1) {
        currentMentions.value.splice(mentionIndex, 1)
      }

      chipElement.remove()
    }

    // Backend-compatible data methods
    const getCurrentNoteData = () => {
      return {
        subject: noteTitle.value || '',
        noteContent: editor.value ? editor.value.innerHTML : '',
        mentions: currentMentions.value.map(mention => ({
          recCode: mention.recCode,
          name: mention.name,
          userRole: mention.userRole,
          mentionPosition: mention.mentionPosition || 0
        }))
      }
    }

    let changeTimeout = null
    const handleChange = () => {
      if (changeTimeout) {
        clearTimeout(changeTimeout)
      }

      changeTimeout = setTimeout(() => {
        const noteData = getCurrentNoteData()
        emit('update:modelValue', noteData)
        emit('note-changed', noteData)
      }, 100)
    }

    // Backend-compatible save handler
    const handleSave = async () => {
      const noteData = getCurrentNoteData()

      // Validate that we have content
      if (!noteData.subject.trim() && !noteData.noteContent.trim()) {
        showError('Note cannot be empty')
        return
      }

      isSaving.value = true

      try {
        // Backend-compatible data structure
        const backendData = {
          subject: noteData.subject.trim(),
          noteContent: noteData.noteContent,
          mentions: noteData.mentions,
          nodeId: props.nodeId,
          noteType: props.existingNote?.noteType || 'General',
          isImportant: props.existingNote?.isImportant || false,
          isPrivate: props.existingNote?.isPrivate || false
        }

        if (props.existingNote) {
          await noteService.updateNote(props.existingNote.recCode, backendData)
          showSuccess('Note updated')
        } else {
          await noteService.createNote(backendData)
          showSuccess('Note created')
        }

        // Emit success event with saved data
        emit('note-saved', {
          isUpdate: !!props.existingNote,
          noteData: backendData
        })
      } catch (error) {
        showError('Failed to save note')
        console.error('Note save error:', error)
      } finally {
        isSaving.value = false
      }
    }

    const handleCancel = () => {
      emit('cancel-note')
    }

    // Load existing note with backend structure
    const loadExistingNote = (noteData) => {
      if (!noteData) return

      noteTitle.value = noteData.subject || noteData.title || ''

      const mentions = (noteData.mentions || []).map(mention => ({
        id: mention.id || `mention-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`,
        recCode: mention.recCode,
        name: mention.name,
        userRole: mention.userRole,
        mentionPosition: mention.mentionPosition || 0
      }))

      currentMentions.value = [...mentions]

      nextTick(() => {
        if (editor.value) {
          let htmlContent = noteData.noteContent || noteData.htmlContent || ''

          if (mentions.length > 0) {
            htmlContent = reconstructMentions(htmlContent, mentions)
          }

          editor.value.innerHTML = htmlContent
          attachMentionHandlers()
        }
      })
    }

    // Reconstruct mentions using backend MentionDTO structure
    const reconstructMentions = (htmlContent, mentions) => {
      let reconstructedContent = htmlContent

      mentions.forEach(mention => {
        const storedMentionRegex = new RegExp(
          `<span[^>]*data-mention-id="${mention.id}"[^>]*>@${mention.name}</span>`,
          'g'
        )

        const plainMentionRegex = new RegExp(`@${mention.name}(?=\\s|$|[.,!?])`, 'g')

        const interactiveChip = `
          <span class="mention-chip" contenteditable="false"
                data-mention-id="${mention.id}"
                data-rec-code="${mention.recCode}"
                data-user-role="${mention.userRole}"
                style="background: #e3f2fd; border: 1px solid #2196f3; border-radius: 12px; padding: 2px 8px; margin: 0 2px; display: inline-block; color: #1976d2; font-size: 14px; white-space: nowrap;">
            <span class="mention-text">@${mention.name}</span>
            <span class="mention-remove" data-action="remove-mention" style="margin-left: 4px; cursor: pointer; color: #666;">&times;</span>
          </span>
        `

        reconstructedContent = reconstructedContent
          .replace(storedMentionRegex, interactiveChip)
          .replace(plainMentionRegex, interactiveChip)
      })

      return reconstructedContent
    }

    const attachMentionHandlers = () => {
      const chips = editor.value?.querySelectorAll('.mention-chip')
      chips?.forEach(chip => {
        chip.addEventListener('click', (event) => {
          if (event.target.dataset.action === 'remove-mention') {
            removeMention(chip)
            event.preventDefault()
            event.stopPropagation()
          }
        })
      })
    }

    // Watch for existing note changes
    watch(() => props.existingNote, (newNote) => {
      if (newNote) {
        loadExistingNote(newNote)
      }
    }, { immediate: true })

    // Watch for model value changes from parent
    watch(() => props.modelValue, (newValue) => {
      if (newValue && newValue !== getCurrentNoteData()) {
        loadExistingNote(newValue)
      }
    }, { deep: true })

    onMounted(() => {
      nextTick(() => {
        if (props.existingNote) {
          loadExistingNote(props.existingNote)
        } else if (props.modelValue && (props.modelValue.subject || props.modelValue.noteContent)) {
          loadExistingNote(props.modelValue)
        }
      })
    })

    return {
      editor,
      noteTitle,
      showMentionDropdown,
      filteredUsers,
      selectedMentionIndex,
      dropdownStyle,
      showFloatingToolbar,
      floatingToolbarStyle,
      editorStyle,
      isSaving,
      isEditMode,
      execCommand,
      isCommandActive,
      onEditorInput,
      onKeyDown,
      onKeyUp,
      onEditorClick,
      handleTextSelection,
      selectMention,
      handleChange,
      handleSave,
      handleCancel,
      triggerMention,
      $q
    }
  }
}
</script>

<style scoped lang="scss">
.note-editor-redesigned {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  background: transparent;
  direction: ltr !important;
}

// Panel Header
.note-panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid #e0e0e0;
  flex-shrink: 0;

  .note-panel-title {
    flex: 1;
    text-align: center;
    font-size: 18px;
    font-weight: 500;
    color: #212121;
    margin: 0 12px;
  }

  .save-btn {
    font-weight: 500;
    min-width: 60px;
  }
}

// Title Input - Clean, borderless, large
.note-title-input {
  border: none;
  outline: none;
  background: transparent;
  font-size: 28px;
  font-weight: 600;
  padding: 16px;
  margin: 0 0 8px 0;
  color: #212121;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  line-height: 1.3;

  &::placeholder {
    color: #bdbdbd;
    font-weight: 500;
  }

  &:read-only {
    cursor: default;
  }

  .note-editor--readonly & {
    margin-bottom: 8px;
  }
}

.title-divider {
  height: 1px;
  background: #e0e0e0;
  margin: 0 16px 16px 16px;
}

// Editor Wrapper
.editor-wrapper {
  flex: 1;
  position: relative;
  overflow-y: auto;
  min-height: 200px;
  padding: 0 16px 16px 16px;

  /* Custom scrollbar */
  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-track {
    background: transparent;
  }

  &::-webkit-scrollbar-thumb {
    background: #bdbdbd;
    border-radius: 4px;
  }
}

// Content Editor - Clean, borderless
.editor-content {
  border: none;
  outline: none;
  background: transparent;
  min-height: 200px;
  font-size: 16px;
  line-height: 1.6;
  color: #424242;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  direction: ltr !important;
  text-align: left !important;
  unicode-bidi: normal;
  word-wrap: break-word;
  white-space: pre-wrap;
  writing-mode: horizontal-tb !important;

  &[contenteditable="true"]:empty:before {
    content: attr(data-placeholder);
    color: #bdbdbd;
    pointer-events: none;
  }

  &[contenteditable="false"] {
    cursor: default;

    .mention-chip {
      pointer-events: none;

      .mention-remove {
        display: none;
      }
    }
  }

  :deep(p) {
    margin: 0 0 12px 0;

    &:last-child {
      margin-bottom: 0;
    }
  }

  :deep(ul), :deep(ol) {
    margin: 12px 0;
    padding-left: 24px;
  }

  :deep(li) {
    margin: 4px 0;
  }

  :deep(blockquote) {
    border-left: 4px solid #e0e0e0;
    margin: 12px 0;
    padding-left: 16px;
    color: #666;
  }

  :deep(strong) {
    font-weight: 600;
  }
}

// Mention Chip
.mention-chip {
  display: inline-flex;
  align-items: center;
  vertical-align: middle;
  background: #e3f2fd;
  border: 1px solid #2196f3;
  border-radius: 16px;
  padding: 3px 8px 3px 10px;
  margin: 0 2px;
  font-size: 14px;
  line-height: 1.4;
  color: #1976d2;
  white-space: nowrap;
  user-select: none;
  cursor: default;
  transition: all 0.2s ease;

  &:hover {
    background: #bbdefb;
  }

  .mention-text {
    font-weight: 500;
    display: inline-block;
    vertical-align: middle;
  }

  .mention-remove {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    margin-left: 4px;
    width: 16px;
    height: 16px;
    cursor: pointer;
    color: #1976d2;
    font-weight: 700;
    font-size: 14px;
    line-height: 1;
    opacity: 0.7;
    transition: opacity 0.2s ease;
    vertical-align: middle;

    &:hover {
      opacity: 1;
      background: rgba(0, 0, 0, 0.1);
      border-radius: 50%;
    }
  }
}

// Mention Dropdown
.mention-dropdown {
  position: absolute;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  min-width: 280px;
  max-height: 240px;
  overflow-y: auto;
  z-index: 2000;

  .mention-list {
    padding: 4px;
  }

  .mention-item {
    border-radius: 6px;
    margin: 2px 0;
    transition: background 0.2s ease;

    &:hover {
      background: #f5f5f5;
    }

    &.mention-item-selected {
      background: #e3f2fd;
    }

    .mention-name {
      font-weight: 500;
      font-size: 14px;
      color: #212121;
    }

    .mention-role {
      font-size: 12px;
      color: #757575;
      text-transform: capitalize;
    }
  }
}

// Floating Toolbar (Desktop)
.floating-toolbar {
  position: absolute;
  background: #212121;
  border-radius: 8px;
  padding: 4px 8px;
  display: flex;
  align-items: center;
  gap: 2px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
  animation: fadeInUp 0.2s ease;

  .toolbar-btn {
    color: white;
    min-width: 36px;
    padding: 6px 8px;

    &:hover {
      background: rgba(255, 255, 255, 0.1);
    }

    &.toolbar-btn-active {
      background: rgba(33, 150, 243, 0.3);
      color: #64b5f6;
    }
  }

  .toolbar-separator {
    width: 1px;
    height: 20px;
    background: rgba(255, 255, 255, 0.2);
    margin: 0 4px;
  }
}

// Bottom Action Bar (All devices)
.bottom-action-bar {
  position: sticky;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  border-top: 1px solid #e0e0e0;
  padding: 8px 12px;
  z-index: 100;
  direction: ltr !important;

  .bottom-action-content {
    display: flex;
    align-items: center;
    gap: 4px;
    direction: ltr !important;
  }

  .toolbar-btn {
    color: #616161;
    min-width: 40px;

    &:active {
      background: #f5f5f5;
    }

    &.toolbar-btn-active {
      color: #2196f3;
      background: #e3f2fd;
    }
  }

  .action-btn {
    min-width: 80px;
  }

  .toolbar-separator {
    width: 1px;
    height: 24px;
    background: #e0e0e0;
    margin: 0 4px;
  }
}

// Readonly mode
.note-editor--readonly {
  .note-title-input {
    pointer-events: none;
  }

  .title-divider {
    display: none;
  }

  .editor-content {
    pointer-events: none;
  }
}

// Animations
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

// Dark mode support
.body--dark {
  .note-panel-header {
    border-bottom-color: #424242;

    .note-panel-title {
      color: #e0e0e0;
    }
  }

  .note-title-input {
    color: #e0e0e0;

    &::placeholder {
      color: #616161;
    }
  }

  .title-divider {
    background: #424242;
  }

  .editor-content {
    color: #e0e0e0;
    direction: ltr !important;
    text-align: left !important;
    unicode-bidi: normal;

    &[contenteditable="true"]:empty:before {
      color: #616161;
    }

    :deep(blockquote) {
      border-left-color: #424242;
      color: #9e9e9e;
    }
  }

  .mention-dropdown {
    background: #1e1e1e;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.5);

    .mention-item {
      &:hover {
        background: #2a2a2a;
      }

      &.mention-item-selected {
        background: #0d47a1;
      }

      .mention-name {
        color: #e0e0e0;
      }

      .mention-role {
        color: #9e9e9e;
      }
    }
  }

  .bottom-action-bar {
    background: #1e1e1e;
    border-top-color: #424242;

    .toolbar-btn {
      color: #9e9e9e;

      &:active {
        background: #2a2a2a;
      }

      &.toolbar-btn-active {
        color: #64b5f6;
        background: #0d47a1;
      }
    }

    .toolbar-separator {
      background: #424242;
    }
  }
}

// Responsive
@media (max-width: 599px) {
  .note-panel-header {
    .note-panel-title {
      font-size: 16px;
    }
  }

  .note-title-input {
    font-size: 24px;
  }

  .editor-content {
    font-size: 15px;
  }
}
</style>
