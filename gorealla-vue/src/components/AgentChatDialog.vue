<template>
  <div class="agent-chat-subdrawer">
    <!-- Header -->
    <q-bar class="chat-header">
      <q-btn dense flat icon="arrow_back" @click="handleBack">
        <q-tooltip>Back to Profile</q-tooltip>
      </q-btn>
      <q-icon name="smart_toy" class="q-ml-sm" />
      <div class="header-title">Indent Creation Assistant</div>
      <q-space />
      <q-btn dense flat icon="refresh" @click="resetChat" :disable="isLoading">
        <q-tooltip>Reset Chat</q-tooltip>
      </q-btn>
      <q-btn dense flat icon="close" @click="confirmClose">
        <q-tooltip>Close</q-tooltip>
      </q-btn>
    </q-bar>

      <!-- Chat Messages Area -->
      <q-card-section class="chat-messages" ref="messagesContainer">
        <!-- Welcome Message -->
        <div v-if="messages.length === 0" class="welcome-message">
          <q-icon name="waving_hand" size="3em" color="primary" />
          <div class="welcome-text">
            <div class="text-h6">Hello! I'm your Indent Creation Assistant</div>
            <div class="text-body2 text-grey-7 q-mt-sm">
              I can help you create material requisition indents using natural language.
              Just tell me what you need!
            </div>
            <div class="text-caption text-grey-6 q-mt-md">
              Example: "Need 500 bags of PPC cement for Tower C by next Friday"
            </div>
          </div>
        </div>

        <!-- Messages -->
        <div
          v-for="(message, index) in messages"
          :key="index"
          class="message-wrapper"
          :class="{ 'user-message': message.role === 'user', 'agent-message': message.role === 'agent' }"
        >
          <div class="message-bubble">
            <!-- User Message -->
            <div v-if="message.role === 'user'" class="user-text">
              {{ message.text }}
            </div>

            <!-- Agent Message -->
            <div v-else class="agent-content">
              <!-- Text Message -->
              <div v-if="message.text" class="agent-text">
                {{ message.text }}
              </div>

              <!-- Dynamic UI Components -->
              <div v-if="message.ui && message.ui.length > 0" class="ui-components q-mt-md">
                <div
                  v-for="(uiComponent, uiIndex) in message.ui"
                  :key="uiIndex"
                  class="ui-component q-mb-md"
                >
                  <!-- Chips Selection -->
                  <div v-if="uiComponent.type === 'chips'" class="chips-component">
                    <div v-if="uiComponent.title" class="component-title">
                      {{ uiComponent.title }}
                    </div>
                    <div v-if="uiComponent.subtitle" class="component-subtitle">
                      {{ uiComponent.subtitle }}
                    </div>
                    <div class="chips-container">
                      <q-chip
                        v-for="chip in normalizeChips(uiComponent)"
                        :key="chip.value || chip.id"
                        clickable
                        color="primary"
                        outline
                        @click="handleChipClick(chip)"
                        class="chip-item"
                      >
                        {{ chip.label }}
                      </q-chip>
                    </div>
                  </div>

                  <!-- Calendar -->
                  <div v-if="uiComponent.type === 'calendar'" class="calendar-component">
                    <div v-if="uiComponent.title" class="component-title">
                      {{ uiComponent.title }}
                    </div>
                    <q-date
                      v-model="dateSelection"
                      :min="uiComponent.data?.minDate"
                      :max="uiComponent.data?.maxDate"
                      @update:model-value="handleDateSelect"
                      class="calendar-picker"
                    />
                  </div>

                  <!-- Dropdown -->
                  <div v-if="uiComponent.type === 'dropdown'" class="dropdown-component">
                    <div v-if="uiComponent.title" class="component-title">
                      {{ uiComponent.title }}
                    </div>
                    <q-select
                      v-model="dropdownSelection"
                      :options="normalizeOptions(uiComponent)"
                      option-label="label"
                      option-value="value"
                      emit-value
                      map-options
                      outlined
                      dense
                      @update:model-value="handleDropdownSelect"
                      class="dropdown-select"
                    />
                  </div>

                  <!-- Form -->
                  <div v-if="uiComponent.type === 'form'" class="form-component">
                    <div v-if="uiComponent.title" class="component-title">
                      {{ uiComponent.title }}
                    </div>
                    <q-form @submit.prevent="handleFormSubmit" class="form-fields">
                      <div
                        v-for="field in (uiComponent.data?.fields || [])"
                        :key="field.id || field.name"
                        class="form-field"
                      >
                        <q-input
                          v-model="formData[field.id || field.name]"
                          :label="field.label"
                          :type="field.type || 'text'"
                          :required="!!field.required"
                          :placeholder="field.placeholder || ''"
                          outlined
                          dense
                        />
                      </div>
                      <q-btn
                        type="submit"
                        color="primary"
                        label="Submit"
                        class="q-mt-md"
                        :disable="isLoading"
                      />
                    </q-form>
                  </div>

                  <!-- Summary (CONFIRMATION AS TABLE) -->
                  <div v-if="uiComponent.type === 'summary'" class="summary-component">
                    <div v-if="uiComponent.title" class="component-title">
                      {{ uiComponent.title }}
                    </div>
                    <q-card flat bordered class="summary-card">
                      <q-card-section>
                        <!-- Table instead of JSON -->
                        <q-markup-table flat bordered dense class="q-mb-sm">
                          <tbody>
                            <tr v-for="(row, i) in buildTableRows(uiComponent.data)" :key="i">
                              <td class="text-weight-medium" style="width: 40%;">{{ row.key }}</td>
                              <td>{{ row.value }}</td>
                            </tr>
                          </tbody>
                        </q-markup-table>
                      </q-card-section>
                      <q-card-actions v-if="uiComponent.actions" align="right">
                        <q-btn
                          v-for="action in uiComponent.actions"
                          :key="action.id"
                          :label="action.label"
                          :color="action.variant === 'primary' ? 'primary' : 'grey-7'"
                          flat
                          @click="handleActionClick(action)"
                        />
                      </q-card-actions>
                    </q-card>
                  </div>

                  <!-- Toast/Alert (SUCCESS ENHANCED) -->
                  <div v-if="uiComponent.type === 'toast'" class="toast-component">
                    <q-banner
                      :class="`bg-${getToastColor(uiComponent.data?.type)}`"
                      class="text-white"
                      rounded
                    >
                      <template v-slot:avatar>
                        <q-icon :name="getToastIcon(uiComponent.data?.type)" />
                      </template>
                      <div class="text-weight-bold">
                        {{ uiComponent.data?.message || uiComponent.title }}
                      </div>

                      <!-- If success with indent details, show them and a button -->
                      <div v-if="isSuccessStep(message)" class="q-mt-sm">
  <q-card flat bordered class="summary-card">
    <q-card-section>
      <div class="text-subtitle1 text-weight-medium">Indent Created Successfully</div>
      <div class="text-caption text-grey-7 q-mt-xs">Review the details below:</div>
      <q-markup-table flat bordered dense class="q-mt-sm">
        <tbody>
          <tr v-if="lastIndent?.indentNumber">
            <td class="text-weight-medium" style="width: 40%;">Indent Number</td>
            <td>{{ lastIndent.indentNumber }}</td>
          </tr>
          <tr v-if="lastIndent?.indentTitle">
            <td class="text-weight-medium">Title</td>
            <td>{{ lastIndent.indentTitle }}</td>
          </tr>
          <tr v-if="lastIndent?.status">
            <td class="text-weight-medium">Status</td>
            <td>{{ lastIndent.status }}</td>
          </tr>
        </tbody>
      </q-markup-table>
    </q-card-section>
    <q-card-actions align="right">
      <q-btn color="primary" flat label="Go to Indent" @click="goToIndent" />
    </q-card-actions>
  </q-card>
</div>
                    </q-banner>
                  </div>

                  <!-- Error -->
                  <div v-if="uiComponent.type === 'error'" class="error-component">
                    <q-banner class="bg-negative text-white" rounded>
                      <template v-slot:avatar>
                        <q-icon name="error" />
                      </template>
                      <div class="text-weight-bold">{{ uiComponent.title || 'Error' }}</div>
                      <div class="q-mt-xs">{{ uiComponent.data?.message }}</div>
                      <template v-slot:action>
                        <q-btn flat label="Retry" @click="retryLastMessage" :disable="isLoading" />
                      </template>
                    </q-banner>
                  </div>

                  <!-- Rate limit (429) custom card -->
                  <div v-if="uiComponent.type === 'rate_limit'" class="error-component">
                    <q-banner class="bg-warning text-white" rounded>
                      <template v-slot:avatar>
                        <q-icon name="schedule" />
                      </template>
                      <div class="text-weight-bold">Please give us a moment</div>
                      <div class="q-mt-xs">Too many users are requesting at the same time. Please give us a moment.</div>
                      <template v-slot:action>
                        <q-btn flat label="Retry" @click="retryLastMessage" :disable="isLoading" />
                      </template>
                    </q-banner>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Timestamp -->
          <div class="message-time">
            {{ formatTime(message.timestamp) }}
          </div>
        </div>

        <!-- Loading Indicator -->
        <div v-if="isLoading" class="loading-indicator">
          <q-spinner-dots size="2em" color="primary" />
          <span class="q-ml-sm text-grey-7">Agent is thinking...</span>
        </div>
      </q-card-section>

      <!-- Input Area -->
      <q-separator />
      <q-card-section class="chat-input-area">
        <q-input
          v-model="userInput"
          placeholder="Type your message here..."
          outlined
          dense
          @keyup.enter="sendMessage"
          :disable="isLoading"
          :readonly="isRecording"
          class="message-input"
        >
          <template v-slot:append>
            <q-btn
              round dense flat
              :icon="isRecording ? 'stop' : 'mic'"
              :color="isRecording ? 'negative' : 'grey-7'"
              @click="toggleRecording"
              :disable="isLoading || (isTranscribing && !isRecording)"
              class="q-mr-sm"
            >
              <q-tooltip>{{ isRecording ? 'Stop Recording' : 'Voice Input' }}</q-tooltip>
              <q-spinner v-if="isTranscribing" size="20px" color="primary" />
            </q-btn>
            <q-btn
              round dense flat icon="send" color="primary"
              @click="sendMessage"
              :disable="!userInput.trim() || isLoading || isRecording"
            />
          </template>
        </q-input>
      </q-card-section>
    
  </div>
</template>

<script>
import { ref, watch, nextTick } from 'vue'
import { date, Notify, Dialog } from 'quasar'

export default {
  name: 'AgentChatDialog',

  props: {
    modelValue: { type: Boolean, default: false }
  },

  emits: ['update:modelValue', 'indent-created', 'close', 'back'],

  setup (props, { emit }) {
    // ===== API base =====
    // const API_BASE = 'http://localhost:8080'

    // Reactive data
    const isOpen = ref(false)
    const isLoading = ref(false)
    const userInput = ref('')
    const messages = ref([])
    const messagesContainer = ref(null)
    const sessionId = ref(sanitizeStoredId(localStorage.getItem('agent_session_id')))

    // Speech-to-text states
    const isRecording = ref(false)
    const isTranscribing = ref(false)
    const mediaRecorder = ref(null)
    const audioChunks = ref([])
    const TRANSCRIBE_API = 'https://whisper.gorealla.ai'

    // UI component states
    const dateSelection = ref(null)
    const dropdownSelection = ref(null)
    const formData = ref({})
    const lastIndent = ref(null)


    // ===== API helpers =====
    async function ensureSession () {
      if (sessionId.value) return sessionId.value
      try {
        const res = await fetch(`https://agentsdk.gorealla.ai/api/agents/indent/session`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: '{}'
        })
        if (!res.ok) throw new Error(`HTTP ${res.status}`)
        const data = await res.json()
        if (!data.sessionId) throw new Error('No sessionId in response')
        sessionId.value = data.sessionId
        localStorage.setItem('agent_session_id', sessionId.value)
        return sessionId.value
      } catch (error) {
        console.error('Error creating session:', error)
        // fallback id to keep UI working even if server hiccups
        sessionId.value = `session_${Date.now()}_${Math.random().toString(36).slice(2)}`
        localStorage.setItem('agent_session_id', sessionId.value)
        return sessionId.value
      }
    }

    async function sendToAgent (text) {
      await ensureSession()
      const headers = { 'Content-Type': 'application/json' }

      const res = await fetch(`https://agentsdk.gorealla.ai/api/agents/indent`, {
        method: 'POST',
        headers,
        body: JSON.stringify({ sessionId: sessionId.value, message: text })
      })

      // Specific handling for 429 (rate limit)
      if (res.status === 429) {
        // Return a synthetic "rate_limit" UI message
        return {
          text: '',
          ui: [{
            type: 'rate_limit',
            title: 'Rate limited',
            data: { message: 'Too many users are requesting at the same time. Please give us a moment.' }
          }],
          step: 'rate_limited',
          nextExpected: []
        }
      }

      if (!res.ok) {
        const err = await res.json().catch(() => ({}))
        throw new Error(err?.error?.message || `HTTP ${res.status}`)
      }
      return res.json()
    }

    // ===== Local history persistence (UI only) =====
    const loadSessionHistory = () => {
      const savedMessages = sessionStorage.getItem('agent_chat_messages')
      if (savedMessages) messages.value = JSON.parse(savedMessages)
    }
    const saveSessionHistory = () => {
      sessionStorage.setItem('agent_chat_messages', JSON.stringify(messages.value))
    }

    // ===== Template utilities =====
    const normalizeChips = (ui) => {
      const list = Array.isArray(ui?.data?.options) ? ui.data.options : (ui?.data || [])
      return list.map(o => ({
        label: o.label ?? String(o.name ?? o.title ?? o.value ?? o),
        value: o.value ?? o.id ?? o.recCode ?? o
      }))
    }
    const normalizeOptions = (ui) => {
      const list = Array.isArray(ui?.data?.options) ? ui.data.options : (ui?.data || [])
      return list.map(o => ({
        label: o.label ?? String(o.name ?? o.title ?? o.value ?? o),
        value: o.value ?? o.id ?? o.recCode ?? o
      }))
    }

    // Build table rows for confirmation summary
    const PREFERRED_ORDER = ['Item','item','Quantity','quantity','Unit','unit','Project','project','Location','location','Required By','requiredByDate','Priority','priority','Notes','indentTitle','indentNumber','status']
    const buildTableRows = (data) => {
      if (!data || typeof data !== 'object') return []
      const flat = flattenData(data)
      // prioritize preferred keys
      const ordered = []
      const used = new Set()
      for (const key of PREFERRED_ORDER) {
        const matchKey = Object.keys(flat).find(k => k === key)
        if (matchKey && !used.has(matchKey)) {
          ordered.push({ key: displayKey(matchKey), value: flat[matchKey] })
          used.add(matchKey)
        }
      }
      // add the rest
      for (const k of Object.keys(flat)) {
        if (!used.has(k)) ordered.push({ key: displayKey(k), value: flat[k] })
      }
      return ordered
    }
    const flattenData = (obj, prefix = '') => {
      const out = {}
      for (const [k, v] of Object.entries(obj)) {
        const key = prefix ? `${prefix}.${k}` : k
        if (v && typeof v === 'object' && !Array.isArray(v)) {
          Object.assign(out, flattenData(v, key))
        } else if (Array.isArray(v)) {
          out[key] = v.map(x => (typeof x === 'object' ? JSON.stringify(x) : x)).join(', ')
        } else {
          out[key] = v
        }
      }
      return out
    }
    const displayKey = (k) => {
      // Simple prettifier: "requiredByDate" -> "Required By Date"
      return k
        .replace(/\./g, ' ')
        .replace(/([A-Z])/g, ' $1')
        .replace(/^./, s => s.toUpperCase())
        .trim()
    }

    // ===== Messaging flow =====
    const sendMessage = async () => {
      if (!userInput.value.trim() || isLoading.value) return
      const messageText = userInput.value.trim()
      userInput.value = ''

      messages.value.push({ role: 'user', text: messageText, timestamp: new Date() })

      isLoading.value = true
      try {
        const resp = await sendToAgent(messageText)
        pushAgentResponse(resp)
      } catch (error) {
        pushAgentError(error)
      } finally {
        isLoading.value = false
        saveSessionHistory()
      }
    }

const pushAgentResponse = (resp) => {
  messages.value.push({
    role: 'agent',
    text: resp.text || '',
    ui: resp.ui || [],
    step: resp.step || null,
    nextExpected: resp.nextExpected || [],
    timestamp: new Date()
  })

  // Capture indent details when successful
  if (isSuccessStep(resp)) {
    lastIndent.value = extractIndentDetails(resp)
    
    // emit('indent-created')
  }
}

    const pushAgentError = (error) => {
      console.error('Agent error:', error)
      messages.value.push({
        role: 'agent',
        text: 'Sorry, I encountered an error. Please try again.',
        ui: [{
          type: 'error',
          title: 'Error',
          data: { message: error.message }
        }],
        timestamp: new Date()
      })
    }

    const handleChipClick = async (chip) => {
      const value = chip.value
      messages.value.push({ role: 'user', text: String(chip.label || value), timestamp: new Date() })

      isLoading.value = true
      try {
        const resp = await sendToAgent(String(value))
        pushAgentResponse(resp)
      } catch (e) {
        pushAgentError(e)
      } finally {
        isLoading.value = false
        saveSessionHistory()
      }
    }

    const handleDateSelect = async () => {
      if (!dateSelection.value) return
      const formatted = date.formatDate(dateSelection.value, 'YYYY-MM-DD')
      messages.value.push({ role: 'user', text: `Selected date: ${formatted}`, timestamp: new Date() })

      isLoading.value = true
      try {
        const resp = await sendToAgent(formatted)
        pushAgentResponse(resp)
      } catch (e) {
        pushAgentError(e)
      } finally {
        isLoading.value = false
        saveSessionHistory()
      }
    }

    const handleDropdownSelect = async (value) => {
      if (value == null) return
      messages.value.push({ role: 'user', text: `Selected: ${value}`, timestamp: new Date() })

      isLoading.value = true
      try {
        const resp = await sendToAgent(String(value))
        pushAgentResponse(resp)
      } catch (e) {
        pushAgentError(e)
      } finally {
        isLoading.value = false
        saveSessionHistory()
      }
    }

    const handleFormSubmit = async () => {
      const payload = { ...formData.value }
      messages.value.push({
        role: 'user',
        text: `Form: ${JSON.stringify(payload)}`,
        timestamp: new Date()
      })

      isLoading.value = true
      try {
        const resp = await sendToAgent(JSON.stringify(payload))
        pushAgentResponse(resp)
        formData.value = {}
      } catch (e) {
        pushAgentError(e)
      } finally {
        isLoading.value = false
        saveSessionHistory()
      }
    }

    const handleActionClick = async (action) => {
      messages.value.push({ role: 'user', text: `Action: ${action.label}`, timestamp: new Date() })

      isLoading.value = true
      try {
        const resp = await sendToAgent(action.label || action.id)
        pushAgentResponse(resp)
      } catch (e) {
        pushAgentError(e)
      } finally {
        isLoading.value = false
        saveSessionHistory()
      }
    }

    const retryLastMessage = async () => {
      if (!messages.value.length) return
      const lastUser = [...messages.value].reverse().find(m => m.role === 'user')
      if (!lastUser) return
      userInput.value = lastUser.text || ''
      await sendMessage()
    }

    const resetChat = async () => {
      messages.value = []
      sessionStorage.removeItem('agent_chat_messages')
      userInput.value = ''
      formData.value = {}
      dateSelection.value = null
      dropdownSelection.value = null
      // Keep session or clear? keep for now; new-chat behavior handled on close.
    }

    // ========= Close dialog confirmation & new-chat-on-open =========
    const handleBack = () => {
      // Back button - just return to profile view without confirmation
      emit('back')
    }

    const confirmClose = () => {
      Dialog.create({
        title: 'Close Chat',
        message: 'Close and discard this conversation?',
        cancel: true,
        persistent: true,
        ok: { label: 'Close & Reset', color: 'negative', flat: true }
      }).onOk(() => {
        // Clear local UI + remove server session id for a fresh chat next time
        messages.value = []
        sessionStorage.removeItem('agent_chat_messages')
        localStorage.removeItem('agent_session_id')
        sessionId.value = null
        isOpen.value = false
        // Emit close event to parent to close entire drawer
        emit('close')
      })
    }

    const onClose = () => saveSessionHistory()

    // ===== Scrolling =====
    const scrollToBottom = async () => {
      await nextTick()
      if (messagesContainer.value) {
        const el = messagesContainer.value.$el || messagesContainer.value
        el.scrollTop = el.scrollHeight
      }
    }

    // Auto-scroll on any message or loading change
    watch(messages, () => { scrollToBottom() }, { deep: true })
    watch(isLoading, () => { scrollToBottom() })

    const formatTime = (ts) => date.formatDate(ts, 'HH:mm')

    const getToastColor = (type) => {
      const map = { success: 'positive', error: 'negative', warning: 'warning', info: 'info' }
      return map[type] || 'info'
    }
    const getToastIcon = (type) => {
      const map = { success: 'check_circle', error: 'error', warning: 'warning', info: 'info' }
      return map[type] || 'info'
    }

// helper: detect indent-submitted or other success steps
const isSuccessStep = (m) => {
  const step = m?.step || m
  return step === 'K0_completion' || step === 'show_success' || step === 'indent_submitted'
}

// extract indent details from any UI block
function extractIndentDetails(resp) {
  const details = { indentNumber: null, indentTitle: null, status: null }
  ;(resp.ui || []).forEach(u => {
    const d = u?.data || {}
    details.indentNumber = details.indentNumber || d.indentNumber || d.number || d.recCode
    details.indentTitle   = details.indentTitle   || d.indentTitle || d.title
    details.status        = details.status        || d.status
  })
  return details
}

const goToIndent = () => {
  // emit to parent only when user decides to navigate
  emit('indent-created', lastIndent.value)
  window.location.assign('/menu/indent') // hard refresh
}

    function sanitizeStoredId (val) {
      if (!val || val === 'undefined' || val === 'null') return null
      return val
    }

    // Watches
    watch(() => props.modelValue, async (open) => {
      isOpen.value = open
      if (open) {
        loadSessionHistory()
        // new chat per rules is triggered when closing (we clear session id there)
        await ensureSession()
        await scrollToBottom()
      } else {
        // Clean up recording if dialog is closed
        if (isRecording.value) {
          stopRecording()
        }
      }
    })
    watch(isOpen, (open) => emit('update:modelValue', open))

    // ===== Speech-to-Text (unchanged core) =====
    const startRecording = async () => {
      try {
        const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
        mediaRecorder.value = new MediaRecorder(stream)
        audioChunks.value = []
        mediaRecorder.value.ondataavailable = (event) => { if (event.data.size > 0) audioChunks.value.push(event.data) }
        mediaRecorder.value.onstop = async () => {
          isRecording.value = false
          const audioBlob = new Blob(audioChunks.value, { type: 'audio/webm' })
          stream.getTracks().forEach(track => track.stop())
          await transcribeAudio(audioBlob)
        }
        mediaRecorder.value.start()
        isRecording.value = true
        Notify.create({ type: 'info', message: 'Recording started...', position: 'top', timeout: 1000 })
      } catch (error) {
        console.error('Error accessing microphone:', error)
        Notify.create({ type: 'negative', message: 'Could not access microphone. Please check permissions.', position: 'top' })
      }
    }
    const stopRecording = () => {
      if (mediaRecorder.value && mediaRecorder.value.state !== 'inactive') {
        mediaRecorder.value.stop()
        Notify.create({ type: 'info', message: 'Processing audio...', position: 'top', timeout: 1000 })
      }
    }
    const toggleRecording = () => { isRecording.value ? stopRecording() : startRecording() }
    const transcribeAudio = async (audioBlob) => {
      isTranscribing.value = true
      try {
        const formData = new FormData()
        formData.append('file', audioBlob, 'recording.webm')
        formData.append('model', 'base')
        formData.append('language', 'en')
        const response = await fetch(`${TRANSCRIBE_API}/transcribe`, { method: 'POST', body: formData })
        if (!response.ok) throw new Error(`HTTP ${response.status}`)
        const data = await response.json()
        if (data.success && data.transcription) {
          userInput.value = data.transcription
          Notify.create({ type: 'positive', message: 'Transcription complete!', position: 'top', timeout: 1500 })
        } else throw new Error(data.error || 'Transcription failed')
      } catch (error) {
        console.error('Transcription error:', error)
        Notify.create({ type: 'negative', message: `Transcription failed: ${error.message}`, position: 'top' })
      } finally {
        isTranscribing.value = false
      }
    }

    return {
      isOpen, isLoading, userInput, messages, messagesContainer,
      dateSelection, dropdownSelection, formData,
      isRecording, isTranscribing,
      sendMessage, handleChipClick, handleDateSelect, handleDropdownSelect,
      handleFormSubmit, handleActionClick, retryLastMessage, resetChat,
      toggleRecording, confirmClose, handleBack,
      onClose, scrollToBottom, formatTime, getToastColor, getToastIcon,
      normalizeChips, normalizeOptions,
      buildTableRows, isSuccessStep, goToIndent
    }
  }
}
</script>

<style lang="scss" scoped>
.agent-chat-subdrawer {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: white;
  
  .q-card {
    display: flex;
    flex-direction: column;
    height: 100%;
    box-shadow: none;
    border-radius: 0;
  }
}
.chat-header {
  background: linear-gradient(180deg, #84D65A 0%, #5FB836 100%);
  color: white;
  padding: 12px 16px;
  flex-shrink: 0;
  .header-title { font-size: 1rem; font-weight: 600; margin-left: 8px; }
}
.chat-messages {
  flex: 1; overflow-y: auto; padding: 16px; background: #f5f5f5; display: flex; flex-direction: column; gap: 16px;
  &::-webkit-scrollbar { width: 6px; }
  &::-webkit-scrollbar-thumb { background: #bbb; border-radius: 3px; }
}
.welcome-message { display: flex; flex-direction: column; align-items: center; justify-content: center; text-align: center; padding: 40px 20px; gap: 16px; .welcome-text{ max-width: 350px; } }
.message-wrapper {
  display: flex; flex-direction: column; gap: 4px;
  &.user-message { align-items: flex-end;
    .message-bubble { background: linear-gradient(180deg, #84D65A 0%, #5FB836 100%); color: white; border-radius: 18px 18px 4px 18px; }
    .message-time { text-align: right; }
  }
  &.agent-message { align-items: flex-start;
    .message-bubble { background: white; border-radius: 18px 18px 18px 4px; box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1); }
    .message-time { text-align: left; }
  }
}
.message-bubble { padding: 12px 16px; max-width: 80%; word-wrap: break-word; }
.user-text { font-size: 14px; line-height: 1.5; }
.agent-content .agent-text { font-size: 14px; line-height: 1.5; color: #333; margin-bottom: 8px; }
.message-time { font-size: 11px; color: #999; padding: 0 8px; }
.ui-components { display: flex; flex-direction: column; gap: 16px; }
.ui-component .component-title { font-weight: 600; font-size: 14px; margin-bottom: 8px; color: #333; }
.ui-component .component-subtitle { font-size: 12px; color: #666; margin-bottom: 12px; }
.chips-component .chips-container { display: flex; flex-wrap: wrap; gap: 8px;
  .chip-item { cursor: pointer; transition: all 0.2s; &:hover { transform: translateY(-2px); box-shadow: 0 4px 8px rgba(0,0,0,0.15); } }
}
.calendar-component .calendar-picker { background: white; border-radius: 8px; }
.dropdown-component .dropdown-select { background: white; }
.form-component .form-fields { display: flex; flex-direction: column; gap: 12px; .form-field { background: white; border-radius: 4px; } }
.summary-component .summary-card { border-radius: 8px;
  .summary-content { font-family: monospace; font-size: 12px; max-height: 300px; overflow-y: auto; pre { margin: 0; white-space: pre-wrap; word-wrap: break-word; } }
}
.toast-component .q-banner, .error-component .q-banner { border-radius: 8px; }
.loading-indicator { display: flex; align-items: center; justify-content: center; padding: 16px; background: white; border-radius: 18px; align-self: flex-start; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
.chat-input-area { padding: 12px 16px; background: white; flex-shrink: 0; .message-input ::v-deep(.q-field__control){ border-radius: 24px; } }
</style>