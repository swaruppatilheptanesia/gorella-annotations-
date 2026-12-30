<template>
  <div class="agent-chat-subdrawer">
    <!-- Modern Gradient Header -->
    <div class="agent-chat-header">
      <div class="header-left">
        <q-btn 
          dense 
          flat 
          round
          icon="arrow_back" 
          color="white"
          @click="handleBack"
          class="header-btn"
          size="sm"
        >
          <q-tooltip>Back</q-tooltip>
        </q-btn>
      </div>
      
      <div class="header-content">
        <div class="header-icon-wrapper">
          <div class="header-icon">
            <q-icon name="smart_toy" size="20px" color="white" />
          </div>
          <div class="status-indicator"></div>
        </div>
        
        <div class="header-text">
          <div class="header-title">AI Sales Agent</div>
          <div class="header-subtitle">AI-powered</div>
        </div>
      </div>

      <div class="header-actions">
        <q-btn 
          dense 
          flat 
          round
          icon="refresh" 
          color="white"
          :disable="isLoading" 
          @click="resetChat"
          class="header-btn"
          size="sm"
        >
          <q-tooltip>Reset Chat</q-tooltip>
        </q-btn>
        <q-btn 
          dense 
          flat 
          round
          icon="close" 
          color="white"
          @click="confirmClose"
          class="header-btn"
          size="sm"
        >
          <q-tooltip>Close</q-tooltip>
        </q-btn>
      </div>
    </div>

    <!-- Messages Area with Scroll -->
    <q-scroll-area class="agent-chat-messages" ref="messagesContainer">
      <!-- Welcome Message (if no messages) -->
      <div v-if="messages.length === 0" class="welcome-section">
        <div class="welcome-icon">
          <q-icon name="smart_toy" size="48px" color="primary" />
        </div>
        <div class="welcome-title">AI Sales Agent</div>
        <div class="welcome-description">
          Manage leads, collect messages, and generate conversation summaries
        </div>
        <div class="welcome-examples">
          <div class="example-chip">
            <q-icon name="lightbulb_outline" size="14px" class="q-mr-xs" />
            <span>Create lead: +91... John</span>
          </div>
          <div class="example-chip">
            <q-icon name="lightbulb_outline" size="14px" class="q-mr-xs" />
            <span>Send messages</span>
          </div>
          <div class="example-chip">
            <q-icon name="lightbulb_outline" size="14px" class="q-mr-xs" />
            <span>Generate summaries</span>
          </div>
        </div>
      </div>

      <!-- Messages -->
      <div
        v-for="(m, i) in messages"
        :key="i"
        class="message-wrapper"
        :class="{ 'user-message': m.role==='user', 'agent-message': m.role==='agent' }"
      >
        <!-- User Message -->
        <div v-if="m.role==='user'" class="user-message-bubble">
          <div class="message-text">{{ m.text }}</div>
          <div class="message-time">{{ formatTime(m.timestamp) }}</div>
        </div>

        <!-- Agent Message -->
        <div v-else class="agent-message-container">
          <div class="agent-avatar">
            <q-icon name="smart_toy" size="20px" color="white" />
          </div>
          
          <div class="agent-message-content">
            <div v-if="m.text" class="agent-message-bubble">
              <div class="message-text">{{ m.text }}</div>
            </div>

            <!-- Dynamic UI Components -->
            <div v-if="m.ui?.length" class="ui-components">
              <div v-for="(ui, uiIdx) in m.ui" :key="uiIdx" class="ui-component">
                
                <!-- Chips Component -->
                <div v-if="ui.type === 'chips'" class="chips-component">
                  <div v-if="ui.title" class="component-title">{{ ui.title }}</div>
                  <div v-if="ui.subtitle" class="component-subtitle">{{ ui.subtitle }}</div>
                  <div class="chips-container">
                    <q-chip
                      v-for="(chip, chipIdx) in ui.data?.options || []"
                      :key="chipIdx"
                      clickable
                      color="primary"
                      outline
                      @click="handleChipClick(chip, ui)"
                      :disable="isLoading"
                      class="chip-item"
                    >
                      {{ chip.label || chip.name || chip }}
                    </q-chip>
                  </div>
                </div>

                <!-- Calendar Component -->
                <div v-else-if="ui.type === 'calendar'" class="calendar-component">
                  <div v-if="ui.title" class="component-title">{{ ui.title }}</div>
                  <div v-if="ui.subtitle" class="component-subtitle">{{ ui.subtitle }}</div>
                  <q-date
                    v-model="dateSelection"
                    :mask="ui.data?.mask || 'YYYY-MM-DD'"
                    :min="ui.data?.min"
                    :max="ui.data?.max"
                    color="primary"
                    class="calendar-picker"
                  />
                  <div v-if="ui.actions?.length" class="action-buttons">
                    <q-btn
                      v-for="action in ui.actions"
                      :key="action.id"
                      :label="action.label"
                      :color="action.variant === 'primary' ? 'primary' : 'secondary'"
                      @click="handleActionClick(action, { date: dateSelection })"
                      :disable="isLoading || !dateSelection"
                      no-caps
                      size="sm"
                    />
                  </div>
                </div>

                <!-- Dropdown Component -->
                <div v-else-if="ui.type === 'dropdown'" class="dropdown-component">
                  <div v-if="ui.title" class="component-title">{{ ui.title }}</div>
                  <div v-if="ui.subtitle" class="component-subtitle">{{ ui.subtitle }}</div>
                  <q-select
                    v-model="dropdownSelection"
                    :options="ui.data?.options || []"
                    :option-label="ui.data?.optionLabel || 'label'"
                    :option-value="ui.data?.optionValue || 'value'"
                    outlined
                    dense
                    :disable="isLoading"
                    class="dropdown-select"
                  />
                  <div v-if="ui.actions?.length" class="action-buttons">
                    <q-btn
                      v-for="action in ui.actions"
                      :key="action.id"
                      :label="action.label"
                      :color="action.variant === 'primary' ? 'primary' : 'secondary'"
                      @click="handleActionClick(action, { selection: dropdownSelection })"
                      :disable="isLoading || !dropdownSelection"
                      no-caps
                      size="sm"
                    />
                  </div>
                </div>

                <!-- Form Component -->
                <div v-else-if="ui.type === 'form'" class="form-component">
                  <div v-if="ui.title" class="component-title">{{ ui.title }}</div>
                  <div v-if="ui.subtitle" class="component-subtitle">{{ ui.subtitle }}</div>
                  <div class="form-fields">
                    <div v-for="field in ui.data?.fields || []" :key="field.name" class="form-field">
                      <q-input
                        v-if="field.type === 'text' || field.type === 'number' || field.type === 'email'"
                        v-model="formData[field.name]"
                        :label="field.label"
                        :type="field.type"
                        :placeholder="field.placeholder"
                        :required="field.required"
                        outlined
                        dense
                        :disable="isLoading"
                        class="field-input"
                      />
                      <q-input
                        v-else-if="field.type === 'textarea'"
                        v-model="formData[field.name]"
                        :label="field.label"
                        :placeholder="field.placeholder"
                        type="textarea"
                        outlined
                        dense
                        :disable="isLoading"
                        :rows="3"
                        class="field-input"
                      />
                    </div>
                  </div>
                  <div v-if="ui.actions?.length" class="action-buttons">
                    <q-btn
                      v-for="action in ui.actions"
                      :key="action.id"
                      :label="action.label"
                      :color="action.variant === 'primary' ? 'primary' : 'secondary'"
                      @click="handleActionClick(action, { formData: { ...formData } })"
                      :disable="isLoading"
                      no-caps
                      size="sm"
                    />
                  </div>
                </div>

                <!-- Summary Component -->
                <div v-else-if="ui.type === 'summary'" class="summary-component">
                  <div v-if="ui.title" class="component-title">{{ ui.title }}</div>
                  <div v-if="ui.subtitle" class="component-subtitle">{{ ui.subtitle }}</div>
                  <div class="summary-content">
                    <div v-for="(value, key) in ui.data?.items || ui.data" :key="key" class="summary-row">
                      <span class="summary-label">{{ formatKey(key) }}:</span>
                      <span class="summary-value">{{ formatValue(value) }}</span>
                    </div>
                  </div>
                  <div v-if="ui.actions?.length" class="action-buttons">
                    <q-btn
                      v-for="action in ui.actions"
                      :key="action.id"
                      :label="action.label"
                      :color="action.variant === 'primary' ? 'primary' : 'secondary'"
                      @click="handleActionClick(action, ui.data)"
                      :disable="isLoading"
                      no-caps
                      size="sm"
                    />
                  </div>
                </div>

                <!-- Call-to-Action Buttons Component -->
                <div v-else-if="ui.type === 'cta_buttons'" class="cta-buttons-component">
                  <div v-if="ui.title" class="component-title">{{ ui.title }}</div>
                  <div class="cta-buttons-container">
                    <q-btn
                      unelevated
                      color="primary"
                      icon="person_add"
                      label="Create New Lead"
                      @click="handleCreateNewLead"
                      :disable="isLoading"
                      no-caps
                      class="cta-btn"
                    />
                    <q-btn
                      unelevated
                      color="positive"
                      icon="chat"
                      label="Go to Lead"
                      @click="handleGoToLead(ui.data?.eventLeadId)"
                      :disable="isLoading"
                      no-caps
                      class="cta-btn"
                    />
                  </div>
                </div>

                <!-- Toast Component -->
                <div v-else-if="ui.type === 'toast'" class="toast-component" :class="ui.data?.variant || 'success'">
                  <div class="toast-icon">
                    <q-icon 
                      :name="getToastIcon(ui.data?.variant)" 
                      size="20px"
                    />
                  </div>
                  <div class="toast-content">
                    <div v-if="ui.title" class="toast-title">{{ ui.title }}</div>
                    <div v-if="ui.subtitle" class="toast-message">{{ ui.subtitle }}</div>
                  </div>
                </div>

                <!-- Table Component (for event selection, etc) -->
                <div v-else-if="ui.type === 'table'" class="table-component">
                  <div v-if="ui.title" class="component-title">{{ ui.title }}</div>
                  <div v-if="ui.subtitle" class="component-subtitle">{{ ui.subtitle }}</div>
                  <div class="table-cards">
                    <div
                      v-for="(row, rowIdx) in ui.data?.rows || []"
                      :key="rowIdx"
                      class="table-card"
                      @click="handleTableRowClick(row, ui)"
                    >
                      <div class="table-card-content">
                        <div v-for="(value, key) in row" :key="key" class="table-card-row">
                          <q-icon v-if="getIconForKey(key)" :name="getIconForKey(key)" size="16px" color="grey-7" />
                          <span class="table-card-label">{{ formatKey(key) }}:</span>
                          <span class="table-card-value">{{ formatValue(value) }}</span>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>

              </div>
            </div>
            
            <div class="message-time">{{ formatTime(m.timestamp) }}</div>
          </div>
        </div>
      </div>

      <!-- Loading Indicator -->
      <div v-if="isLoading" class="message-wrapper agent-message">
        <div class="agent-message-container">
          <div class="agent-avatar">
            <q-icon name="smart_toy" size="20px" color="white" />
          </div>
          <div class="agent-message-content">
            <div class="agent-message-bubble">
              <div class="typing-indicator">
                <span></span>
                <span></span>
                <span></span>
              </div>
              <div class="loading-text">AI is thinking...</div>
            </div>
          </div>
        </div>
      </div>
    </q-scroll-area>

    <!-- Input Area -->
    <div class="agent-chat-input">
      <!-- Generate Summary Button (conditional) -->
      <div v-if="eventLeadId && !isLoading" class="input-actions q-mb-sm">
        <q-btn
          outline
          color="primary"
          icon="summarize"
          label="Generate Summary"
          @click="generateSummary"
          size="sm"
          no-caps
          class="action-btn"
        />
      </div>

      <div class="input-container">
        <q-input
          v-model="inputText"
          placeholder="Type your message..."
          outlined
          dense
          :disable="isLoading"
          :readonly="isRecording"
          @keyup.enter="sendMessage"
          class="message-input"
          autogrow
          :rows="1"
          :max-height="100"
        >
          <template #prepend>
            <q-icon name="chat_bubble_outline" color="grey-6" size="sm" />
          </template>
          <template #append>
            <q-btn
              round
              dense
              flat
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
              round
              unelevated
              icon="send"
              color="primary"
              @click="sendMessage"
              :disable="!inputText.trim() || isLoading || isRecording"
              size="sm"
            >
              <q-tooltip>Send message</q-tooltip>
            </q-btn>
          </template>
        </q-input>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, watch, nextTick, onMounted, reactive } from 'vue'
import { useQuasar, Notify } from 'quasar'
import { useAuthStore } from 'stores/auth'
import { API_BASE_URL } from 'src/constants/api.constants'

export default {
  name: 'AISalesAgentDialog',

  props: {
    modelValue: {
      type: Boolean,
      default: false
    }
  },

  emits: ['update:modelValue', 'close', 'back', 'open-nurture-leads'],

  setup(props, { emit }) {
    const $q = useQuasar()
    const authStore = useAuthStore()
    
    // State
    const isOpen = ref(props.modelValue)
    const isLoading = ref(false)
    const isRecording = ref(false)
    const isTranscribing = ref(false)
    const inputText = ref('')
    const messages = ref([])
    const messagesContainer = ref(null)
    const sessionId = ref(null)
    const eventLeadId = ref(null)
    
    // Speech-to-text
    const mediaRecorder = ref(null)
    const audioChunks = ref([])
    const TRANSCRIBE_API = 'https://whisper.gorealla.ai'
    
    // UI interaction state
    const dateSelection = ref(null)
    const dropdownSelection = ref(null)
    const formData = reactive({})
    
    // API Configuration
    const AGENT_API_BASE = 'https://agentsdk.gorealla.ai'

    // ========== LIFECYCLE ==========
    onMounted(() => {
      loadHistory()
    })

    watch(() => props.modelValue, async (val) => {
      isOpen.value = val
      if (val) {
        loadHistory()
        await nextTick()
        scrollToBottom()
      }
    }, { immediate: true })

    watch(isOpen, (val) => {
      emit('update:modelValue', val)
    })

    watch(messages, () => {
      scrollToBottom()
      saveHistory()
    }, { deep: true })

    // ========== STORAGE ==========
    function saveHistory() {
      try {
        sessionStorage.setItem('ai_sales_agent_messages', JSON.stringify(messages.value))
        if (sessionId.value) {
          localStorage.setItem('ai_sales_agent_session_id', sessionId.value)
        }
        if (eventLeadId.value) {
          localStorage.setItem('ai_sales_agent_event_lead_id', eventLeadId.value)
        }
      } catch (error) {
        console.warn('Failed to save history:', error)
      }
    }

    function loadHistory() {
      try {
        const saved = sessionStorage.getItem('ai_sales_agent_messages')
        if (saved) {
          messages.value = JSON.parse(saved)
        }
        
        const savedSessionId = localStorage.getItem('ai_sales_agent_session_id')
        if (savedSessionId) {
          sessionId.value = savedSessionId
        }
        
        const savedEventLeadId = localStorage.getItem('ai_sales_agent_event_lead_id')
        if (savedEventLeadId) {
          eventLeadId.value = savedEventLeadId
        }
      } catch (error) {
        console.warn('Failed to load history:', error)
      }
    }

    // ========== UTILITIES ==========
    function formatTime(timestamp) {
      if (!timestamp) return ''
      const date = new Date(timestamp)
      return date.toLocaleTimeString('en-US', {
        hour: '2-digit',
        minute: '2-digit'
      })
    }

    function formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleDateString('en-US', {
        month: 'short',
        day: 'numeric',
        year: 'numeric'
      })
    }

    function formatKey(key) {
      // Convert camelCase or snake_case to Title Case
      return key
        .replace(/([A-Z])/g, ' $1')
        .replace(/_/g, ' ')
        .replace(/^./, str => str.toUpperCase())
        .trim()
    }

    function formatValue(value) {
      if (value === null || value === undefined) return '-'
      if (typeof value === 'boolean') return value ? 'Yes' : 'No'
      if (typeof value === 'object') return JSON.stringify(value)
      if (typeof value === 'string' && value.match(/^\d{4}-\d{2}-\d{2}/)) {
        return formatDate(value)
      }
      return String(value)
    }

    function getIconForKey(key) {
      const iconMap = {
        mobile: 'phone',
        phone: 'phone',
        email: 'email',
        company: 'business',
        companyName: 'business',
        event: 'event',
        eventName: 'event',
        location: 'place',
        eventLocation: 'place',
        date: 'calendar_today',
        startDate: 'calendar_today',
        endDate: 'calendar_today',
        status: 'info',
        eventStatus: 'info',
        name: 'person',
        fullName: 'person'
      }
      return iconMap[key] || null
    }

    function getToastIcon(variant) {
      const iconMap = {
        success: 'check_circle',
        error: 'error',
        warning: 'warning',
        info: 'info'
      }
      return iconMap[variant] || 'check_circle'
    }

    async function scrollToBottom() {
      await nextTick()
      if (messagesContainer.value) {
        const scrollArea = messagesContainer.value
        scrollArea.setScrollPosition('vertical', scrollArea.getScroll().verticalSize, 300)
      }
    }

    // ========== AGENT API CALLS ==========
    async function callLeadValidator(message) {
      try {
        const headers = {
          'Content-Type': 'application/json',
          'x-session-id': sessionId.value || '',
          'erptoken': authStore.token || '',
          'baseUrl': API_BASE_URL,
          'userId': authStore.user?.id || ''
        }

        const response = await fetch(`${AGENT_API_BASE}/api/agents/lead-validator`, {
          method: 'POST',
          headers,
          body: JSON.stringify({ message })
        })

        if (!response.ok) {
          throw new Error(`HTTP ${response.status}`)
        }

        const result = await response.json()
        
        if (!result.success) {
          throw new Error(result.message || 'Failed to validate lead')
        }

        // Update session and event lead ID
        if (result.sessionId) {
          sessionId.value = result.sessionId
          localStorage.setItem('ai_sales_agent_session_id', result.sessionId)
        }

        if (result.leadValidator?.eventLeadId) {
          eventLeadId.value = result.leadValidator.eventLeadId
          localStorage.setItem('ai_sales_agent_event_lead_id', result.leadValidator.eventLeadId)
        }

        return result
      } catch (error) {
        console.error('Lead Validator Error:', error)
        throw error
      }
    }

    async function callMessageCollector(messageText) {
      try {
        if (!eventLeadId.value) {
          throw new Error('No event lead ID available. Please create a lead first.')
        }

        const headers = {
          'Content-Type': 'application/json',
          'x-session-id': sessionId.value || '',
          'erptoken': authStore.token || '',
          'baseUrl': API_BASE_URL,
          'userId': authStore.user?.id || ''
        }

        const response = await fetch(`${AGENT_API_BASE}/api/agents/message-collector`, {
          method: 'POST',
          headers,
          body: JSON.stringify({
            eventLeadId: eventLeadId.value,
            messageContent: messageText
          })
        })

        if (!response.ok) {
          throw new Error(`HTTP ${response.status}`)
        }

        const result = await response.json()
        
        if (!result.success) {
          throw new Error(result.message || 'Failed to save message')
        }

        return result
      } catch (error) {
        console.error('Message Collector Error:', error)
        throw error
      }
    }

    async function callSummaryGenerator() {
      try {
        if (!eventLeadId.value) {
          throw new Error('No event lead ID available. Please create a lead first.')
        }

        const headers = {
          'Content-Type': 'application/json',
          'x-session-id': sessionId.value || '',
          'erptoken': authStore.token || '',
          'baseUrl': API_BASE_URL,
          'userId': authStore.user?.id || ''
        }

        const response = await fetch(`${AGENT_API_BASE}/api/agents/summary-generator`, {
          method: 'POST',
          headers,
          body: JSON.stringify({
            eventLeadId: eventLeadId.value,
            action: 'generate'
          })
        })

        if (!response.ok) {
          throw new Error(`HTTP ${response.status}`)
        }

        const result = await response.json()
        
        if (!result.success) {
          throw new Error(result.message || 'Failed to generate summary')
        }

        return result
      } catch (error) {
        console.error('Summary Generator Error:', error)
        throw error
      }
    }

    // ========== UI PARSING ==========
    function parseAgentResponse(result) {
      // Handle the standardized JSON response format
      const uiComponents = []
      
      // Check if response has the standardized format with ui array
      if (result.ui && Array.isArray(result.ui)) {
        return result.ui
      }
      
      // Fallback: Convert old format to new format
      if (result.leadValidator || result.messageCollector || result.summaryGenerator) {
        return convertLegacyFormat(result)
      }
      
      return uiComponents
    }

    function convertLegacyFormat(result) {
      const uiComponents = []
      
      // Call-to-Action Buttons (only when lead is created - check step)
      if (result.ui?.showLeadCard && result.ui?.leadCard && 
          (result.leadValidator.action === 'lead_created' || result.leadValidator.action === 'event_lead_created')) {
        uiComponents.push({
          type: 'cta_buttons',
          title: 'What would you like to do next?',
          data: {
            eventLeadId: result.ui.leadCard.eventLeadId,
            leadId: result.ui.leadCard.leadId
          }
        })
      }
      
      // Event Selector
      if (result.ui?.showEventSelector && result.ui?.eventSelector) {
        uiComponents.push({
          type: 'table',
          title: result.ui.eventSelector.prompt || 'Select an event',
          data: {
            rows: result.ui.eventSelector.events.map(event => ({
              eventName: event.eventName,
              eventLocation: event.eventLocation,
              startDate: event.startDate,
              endDate: event.endDate,
              eventStatus: event.eventStatus,
              recCode: event.recCode
            }))
          }
        })
      }
      
      // Message Confirmation
      if (result.ui?.showMessageConfirmation) {
        uiComponents.push({
          type: 'toast',
          title: 'Message Saved',
          subtitle: 'Your message has been recorded successfully',
          data: {
            variant: 'success'
          }
        })
      }
      
      // Summary
      if (result.ui?.showSummaryCard && result.ui?.summaryCard) {
        uiComponents.push({
          type: 'summary',
          title: 'Conversation Summary',
          data: {
            summaryText: result.ui.summaryCard.summaryText,
            totalMessages: result.ui.summaryCard.totalMessages,
            newMessages: result.ui.summaryCard.newMessages,
            period: result.ui.summaryCard.period
          }
        })
      }
      
      return uiComponents
    }

    // ========== UI INTERACTION HANDLERS ==========
    async function handleChipClick(chip) {
      if (isLoading.value) return
      
      const value = chip.value || chip.id || chip.label || chip.name || chip
      const label = chip.label || chip.name || chip
      
      // Add user message
      messages.value.push({
        role: 'user',
        text: label,
        timestamp: new Date().toISOString()
      })
      
      // Send to agent
      await sendToAgent(String(value))
    }

    async function handleActionClick(action, data) {
      if (isLoading.value) return
      
      // Add user message showing what action was taken
      messages.value.push({
        role: 'user',
        text: action.label,
        timestamp: new Date().toISOString()
      })
      
      // Prepare message with action data
      const message = {
        action: action.id,
        data: data
      }
      
      await sendToAgent(JSON.stringify(message))
    }

    async function handleTableRowClick(row, uiComponent) {
      if (isLoading.value) return
      
      // For event selection
      if (row.recCode && row.eventName) {
        const leadId = uiComponent.data?.leadId
        const messageText = `Link lead ${leadId} to event: ${row.eventName} (${row.recCode})`
        
        messages.value.push({
          role: 'user',
          text: `Selected event: ${row.eventName}`,
          timestamp: new Date().toISOString()
        })
        
        await sendToAgent(messageText)
      } else {
        // Generic row selection
        const label = row.name || row.label || row.title || Object.values(row)[0]
        messages.value.push({
          role: 'user',
          text: String(label),
          timestamp: new Date().toISOString()
        })
        
        await sendToAgent(JSON.stringify(row))
      }
    }

    // ========== MESSAGE HANDLING ==========
    async function sendMessage() {
      if (!inputText.value.trim() || isLoading.value) return

      const messageText = inputText.value.trim()
      inputText.value = ''

      // Add user message
      messages.value.push({
        role: 'user',
        text: messageText,
        timestamp: new Date().toISOString()
      })

      await sendToAgent(messageText)
    }

    async function sendToAgent(messageText) {
      isLoading.value = true

      try {
        let result

        // If no eventLeadId, call lead validator (Agent 1)
        if (!eventLeadId.value) {
          result = await callLeadValidator(messageText)
        } else {
          // Call message collector (Agent 2)
          result = await callMessageCollector(messageText)
        }
        
        // Parse UI from response
        const uiComponents = parseAgentResponse(result)

        // Get message text
        let agentText = ''
        if (result.leadValidator?.message) {
          agentText = result.leadValidator.message
        } else if (result.messageCollector?.message) {
          agentText = result.messageCollector.message
        } else if (result.summaryGenerator?.message) {
          agentText = result.summaryGenerator.message
        } else if (result.message) {
          agentText = result.message
        }

        // Add agent response
        messages.value.push({
          role: 'agent',
          text: agentText,
          timestamp: new Date().toISOString(),
          ui: uiComponents.length > 0 ? uiComponents : null,
          step: result.step,
          nextExpected: result.nextExpected
        })

        // If auto-triggered message collection
        if (result.autoTriggered && result.messageCollector) {
          messages.value.push({
            role: 'agent',
            text: result.messageCollector.message || 'Message saved successfully',
            timestamp: new Date().toISOString(),
            ui: [{
              type: 'toast',
              title: 'Message Saved',
              data: { variant: 'success' }
            }]
          })
        }

        scrollToBottom()
      } catch (error) {
        console.error('Send message error:', error)
        
        messages.value.push({
          role: 'agent',
          text: `Error: ${error.message}`,
          timestamp: new Date().toISOString(),
          ui: [{
            type: 'toast',
            title: 'Error',
            subtitle: error.message,
            data: { variant: 'error' }
          }]
        })
        
        $q.notify({
          type: 'negative',
          message: error.message || 'Failed to send message',
          position: 'top'
        })
      } finally {
        isLoading.value = false
      }
    }

    async function generateSummary() {
      if (isLoading.value || !eventLeadId.value) return

      isLoading.value = true

      try {
        const result = await callSummaryGenerator()
        
        const uiComponents = parseAgentResponse(result)

        messages.value.push({
          role: 'agent',
          text: result.summaryGenerator?.message || 'Summary generated successfully',
          timestamp: new Date().toISOString(),
          ui: uiComponents.length > 0 ? uiComponents : null
        })

        scrollToBottom()

        $q.notify({
          type: 'positive',
          message: 'Summary generated successfully',
          position: 'top'
        })
      } catch (error) {
        console.error('Generate summary error:', error)
        
        messages.value.push({
          role: 'agent',
          text: `Error: ${error.message}`,
          timestamp: new Date().toISOString()
        })
        
        $q.notify({
          type: 'negative',
          message: error.message || 'Failed to generate summary',
          position: 'top'
        })
      } finally {
        isLoading.value = false
      }
    }

    // ========== VOICE RECORDING ==========
    const startRecording = async () => {
      try {
        const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
        mediaRecorder.value = new MediaRecorder(stream)
        audioChunks.value = []
        
        mediaRecorder.value.ondataavailable = (event) => {
          if (event.data.size > 0) audioChunks.value.push(event.data)
        }
        
        mediaRecorder.value.onstop = async () => {
          isRecording.value = false
          const audioBlob = new Blob(audioChunks.value, { type: 'audio/webm' })
          stream.getTracks().forEach(track => track.stop())
          await transcribeAudio(audioBlob)
        }
        
        mediaRecorder.value.start()
        isRecording.value = true
        Notify.create({ 
          type: 'info', 
          message: 'Recording started...', 
          position: 'top', 
          timeout: 1000 
        })
      } catch (error) {
        console.error('Error accessing microphone:', error)
        Notify.create({ 
          type: 'negative', 
          message: 'Could not access microphone. Please check permissions.', 
          position: 'top' 
        })
      }
    }

    const stopRecording = () => {
      if (mediaRecorder.value && mediaRecorder.value.state !== 'inactive') {
        mediaRecorder.value.stop()
        Notify.create({ 
          type: 'info', 
          message: 'Processing audio...', 
          position: 'top', 
          timeout: 1000 
        })
      }
    }

    const toggleRecording = () => {
      isRecording.value ? stopRecording() : startRecording()
    }

    const transcribeAudio = async (audioBlob) => {
      isTranscribing.value = true
      try {
        const formData = new FormData()
        formData.append('file', audioBlob, 'recording.webm')
        formData.append('model', 'base')
        formData.append('language', 'en')
        
        const response = await fetch(`${TRANSCRIBE_API}/transcribe`, { 
          method: 'POST', 
          body: formData 
        })
        
        if (!response.ok) throw new Error(`HTTP ${response.status}`)
        
        const data = await response.json()
        if (data.success && data.transcription) {
          inputText.value = data.transcription
          Notify.create({ 
            type: 'positive', 
            message: 'Transcription complete!', 
            position: 'top', 
            timeout: 1500 
          })
        } else {
          throw new Error(data.error || 'Transcription failed')
        }
      } catch (error) {
        console.error('Transcription error:', error)
        Notify.create({ 
          type: 'negative', 
          message: `Transcription failed: ${error.message}`, 
          position: 'top' 
        })
      } finally {
        isTranscribing.value = false
      }
    }

    // ========== CHAT CONTROL ==========
    function generateNewSessionId() {
      // Generate a new unique session ID
      return `session_${Date.now()}_${Math.random().toString(36).substring(2, 15)}`
    }

    function resetChat() {
      $q.dialog({
        title: 'Reset Chat',
        message: 'Are you sure you want to reset the chat? This will clear all messages and start a new session.',
        cancel: true,
        persistent: true,
        ok: { label: 'Reset', color: 'negative', flat: true }
      }).onOk(() => {
        // Clear messages and lead data
        messages.value = []
        eventLeadId.value = null
        
        // Generate new session ID
        const newSessionId = generateNewSessionId()
        sessionId.value = newSessionId
        
        // Reset form state
        dateSelection.value = null
        dropdownSelection.value = null
        Object.keys(formData).forEach(key => delete formData[key])
        
        // Clear old session storage
        sessionStorage.removeItem('ai_sales_agent_messages')
        localStorage.removeItem('ai_sales_agent_event_lead_id')
        
        // Save new session ID
        localStorage.setItem('ai_sales_agent_session_id', newSessionId)
        
        $q.notify({
          type: 'positive',
          message: 'Chat reset with new session started',
          position: 'top'
        })
      })
    }

    // ========== CTA BUTTON HANDLERS ==========
    function handleCreateNewLead() {
      // Reset chat to start fresh
      messages.value = []
      eventLeadId.value = null
      
      // Generate new session ID
      const newSessionId = generateNewSessionId()
      sessionId.value = newSessionId
      
      // Reset form state
      dateSelection.value = null
      dropdownSelection.value = null
      Object.keys(formData).forEach(key => delete formData[key])
      
      // Clear session storage
      sessionStorage.removeItem('ai_sales_agent_messages')
      localStorage.removeItem('ai_sales_agent_event_lead_id')
      localStorage.setItem('ai_sales_agent_session_id', newSessionId)
      
      $q.notify({
        type: 'positive',
        message: 'Ready to create a new lead',
        position: 'top'
      })
    }

    function handleGoToLead(eventLeadId) {
      if (!eventLeadId) {
        $q.notify({
          type: 'warning',
          message: 'No lead ID available',
          position: 'top'
        })
        return
      }

      // Emit event to open NurtureLeadsDialog with the lead
      emit('open-nurture-leads', eventLeadId)
    }

    function confirmClose() {
      // Clean up recording if active
      if (isRecording.value) {
        stopRecording()
      }
      
      if (messages.value.length > 0) {
        $q.dialog({
          title: 'Close Chat',
          message: 'Are you sure you want to close? Your conversation will be saved.',
          cancel: true,
          persistent: true,
          ok: { label: 'Close', color: 'primary', flat: true }
        }).onOk(() => {
          // Clear session and state
          messages.value = []
          eventLeadId.value = null
          sessionId.value = null
          sessionStorage.removeItem('ai_sales_agent_messages')
          localStorage.removeItem('ai_sales_agent_session_id')
          localStorage.removeItem('ai_sales_agent_event_lead_id')
          
          emit('close')
        })
      } else {
        // Clear session and state
        messages.value = []
        eventLeadId.value = null
        sessionId.value = null
        sessionStorage.removeItem('ai_sales_agent_messages')
        localStorage.removeItem('ai_sales_agent_session_id')
        localStorage.removeItem('ai_sales_agent_event_lead_id')
        
        emit('close')
      }
    }

    function handleBack() {
      confirmClose()
    }

    return {
      // State
      isOpen,
      isLoading,
      isRecording,
      isTranscribing,
      inputText,
      messages,
      messagesContainer,
      eventLeadId,
      dateSelection,
      dropdownSelection,
      formData,
      
      // Methods
      sendMessage,
      generateSummary,
      handleChipClick,
      handleActionClick,
      handleTableRowClick,
      handleCreateNewLead,
      handleGoToLead,
      toggleRecording,
      resetChat,
      confirmClose,
      handleBack,
      formatTime,
      formatDate,
      formatKey,
      formatValue,
      getIconForKey,
      getToastIcon,
      scrollToBottom
    }
  }
}
</script>

<style lang="scss" scoped>
// Import all styles from AgentMediaChatDialog
.agent-chat-subdrawer {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #f8f9fa;
  animation: slideInFromRight 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
  width: 100%;
  max-width: 100%;
  overflow-x: hidden;
  overflow-y: auto;
  box-sizing: border-box;
  
  * {
    box-sizing: border-box;
  }
}

@keyframes slideInFromRight {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

/* Header - Exact match with AgentMediaChatDialog */
.agent-chat-header {
  background: linear-gradient(135deg, #84D65A 0%, #5FB836 100%);
  padding: 12px 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  min-height: 60px;
}

.header-left,
.header-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.header-icon-wrapper {
  position: relative;
  flex-shrink: 0;
}

.header-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
}

.status-indicator {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #4ade80;
  border: 2px solid #84D65A;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

.header-text {
  flex: 1;
  min-width: 0;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: white;
  line-height: 1.2;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.header-subtitle {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.9);
  line-height: 1.2;
}

.header-btn {
  transition: all 0.2s ease;
  
  &:hover {
    background: rgba(255, 255, 255, 0.15);
    transform: scale(1.05);
  }
  
  &:active {
    transform: scale(0.95);
  }
}

/* Messages Area */
.agent-chat-messages {
  flex: 1;
  height: 100%;
  padding: 16px;
  overflow-y: auto;
  background: #f8f9fa;
}

/* Welcome Section */
.welcome-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  text-align: center;
  min-height: 300px;
}

.welcome-icon {
  margin-bottom: 16px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px);
  }
  50% {
    transform: translateY(-10px);
  }
}

.welcome-title {
  font-size: 24px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 8px;
}

.welcome-description {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 24px;
  max-width: 300px;
  line-height: 1.5;
}

.welcome-examples {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
  max-width: 300px;
}

.example-chip {
  display: flex;
  align-items: center;
  padding: 10px 16px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  font-size: 13px;
  color: #374151;
  transition: all 0.2s ease;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  }
}

/* Messages */
.message-wrapper {
  margin-bottom: 20px;
  display: flex;
  animation: fadeIn 0.3s ease-out;
  
  &.user-message {
    justify-content: flex-end;
  }
  
  &.agent-message {
    justify-content: flex-start;
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.user-message-bubble {
  background: white;
  color: #1a1a1a;
  padding: 12px 16px;
  border-radius: 20px 20px 4px 20px;
  max-width: 80%;
  border: 2px solid #84D65A;
  word-wrap: break-word;
  overflow-wrap: break-word;
  
  .message-text {
    margin-bottom: 6px;
    word-wrap: break-word;
    overflow-wrap: break-word;
    font-size: 14px;
    line-height: 1.5;
  }
  
  .message-time {
    font-size: 10px;
    color: #9ca3af;
    text-align: right;
    font-weight: 400;
  }
}

.agent-message-container {
  display: flex;
  gap: 10px;
  max-width: 90%;
  align-items: flex-start;
  min-width: 0;
}

.agent-avatar {
  background: linear-gradient(135deg, #84D65A 0%, #5FB836 100%);
  border-radius: 50%;
  width: 32px;
  height: 32px;
  min-width: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 8px rgba(132, 214, 90, 0.3);
}

.agent-message-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
  overflow: hidden;
}

.agent-message-bubble {
  background: white;
  padding: 12px 16px;
  border-radius: 4px 20px 20px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  border: 1px solid #f0f0f0;
  word-wrap: break-word;
  overflow-wrap: break-word;
  
  .message-text {
    color: #1a1a1a;
    margin-bottom: 0;
    word-wrap: break-word;
    overflow-wrap: break-word;
    font-size: 14px;
    line-height: 1.6;
  }
}

.message-time {
  font-size: 10px;
  color: #9ca3af;
  padding: 0 8px;
}

/* UI Components */
.ui-components {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 100%;
  max-width: 100%;
  overflow: hidden;
}

.ui-component {
  margin-bottom: 8px;
  width: 100%;
  max-width: 100%;
  overflow: hidden;
}

.component-title {
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.component-subtitle {
  font-size: 12px;
  color: #6b7280;
  margin-bottom: 8px;
}

/* Chips Component */
.chips-component {
  width: 100%;
  max-width: 100%;
  overflow: hidden;
  
  .chips-container {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
    width: 100%;
  }
  
  .chip-item {
    font-size: 12px;
    transition: all 0.2s ease;
    max-width: 100%;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 8px rgba(132, 214, 90, 0.2);
    }
  }
}

/* Calendar Component */
.calendar-component {
  background: white;
  border-radius: 12px;
  padding: 12px;
  border: 1px solid #e5e7eb;
  
  .calendar-picker {
    margin: 8px 0;
  }
}

/* Dropdown Component */
.dropdown-component {
  background: white;
  border-radius: 12px;
  padding: 12px;
  border: 1px solid #e5e7eb;
  
  .dropdown-select {
    margin: 8px 0;
  }
}

/* Form Component */
.form-component {
  background: white;
  border-radius: 12px;
  padding: 12px;
  border: 1px solid #e5e7eb;
  
  .form-fields {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin: 8px 0;
  }
  
  .form-field {
    width: 100%;
  }
}

/* Summary Component */
.summary-component {
  background: white;
  border-radius: 12px;
  padding: 12px;
  border: 1px solid #e5e7eb;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  
  .summary-content {
    display: flex;
    flex-direction: column;
    gap: 8px;
    margin: 8px 0;
  }
  
  .summary-row {
    display: flex;
    gap: 8px;
    font-size: 13px;
    
    .summary-label {
      font-weight: 600;
      color: #374151;
      min-width: 100px;
    }
    
    .summary-value {
      color: #6b7280;
      flex: 1;
    }
  }
}

/* CTA Buttons Component */
.cta-buttons-component {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border-radius: 12px;
  padding: 16px;
  border: 2px solid #84D65A;
  box-shadow: 0 4px 12px rgba(132, 214, 90, 0.2);
  
  .component-title {
    font-size: 15px;
    font-weight: 600;
    color: #1f2937;
    margin-bottom: 12px;
    text-align: center;
  }
  
  .cta-buttons-container {
    display: flex;
    gap: 12px;
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .cta-btn {
    flex: 1;
    min-width: 140px;
    font-size: 14px;
    padding: 10px 20px;
    transition: all 0.3s ease;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }
    
    &:active {
      transform: translateY(0);
    }
  }
}

/* Toast Component */
.toast-component {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  border-radius: 8px;
  max-width: fit-content;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.15);
  
  &.success {
    background: #f0f9eb;
    border: 2px solid #84D65A;
    
    .toast-icon {
      background: #84D65A;
    }
  }
  
  &.error {
    background: #fef2f2;
    border: 2px solid #ef4444;
    
    .toast-icon {
      background: #ef4444;
    }
  }
  
  &.warning {
    background: #fffbeb;
    border: 2px solid #f59e0b;
    
    .toast-icon {
      background: #f59e0b;
    }
  }
  
  &.info {
    background: #eff6ff;
    border: 2px solid #3b82f6;
    
    .toast-icon {
      background: #3b82f6;
    }
  }
  
  .toast-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 28px;
    height: 28px;
    border-radius: 50%;
    flex-shrink: 0;
    
    .q-icon {
      color: white;
    }
  }
  
  .toast-content {
    flex: 1;
    min-width: 0;
  }
  
  .toast-title {
    font-size: 14px;
    font-weight: 600;
    color: #1a1a1a;
  }
  
  .toast-message {
    font-size: 12px;
    color: #6b7280;
  }
}

/* Table Component */
.table-component {
  width: 100%;
  
  .table-cards {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
  
  .table-card {
    background: white;
    border-radius: 12px;
    padding: 12px;
    border: 2px solid #e5e7eb;
    cursor: pointer;
    transition: all 0.2s ease;
    
    &:hover {
      border-color: #84D65A;
      background: #f0f9eb;
      transform: translateY(-2px);
      box-shadow: 0 4px 8px rgba(132, 214, 90, 0.2);
    }
    
    &:active {
      transform: translateY(0);
    }
  }
  
  .table-card-content {
    display: flex;
    flex-direction: column;
    gap: 6px;
  }
  
  .table-card-row {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 12px;
    
    .table-card-label {
      font-weight: 600;
      color: #374151;
    }
    
    .table-card-value {
      color: #6b7280;
      flex: 1;
    }
  }
}

/* Action Buttons */
.action-buttons {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  flex-wrap: wrap;
}

/* Loading Indicator */
.typing-indicator {
  display: flex;
  gap: 4px;
  margin-bottom: 4px;
  
  span {
    width: 8px;
    height: 8px;
    background: #84D65A;
    border-radius: 50%;
    animation: bounce 1.4s infinite ease-in-out;
    
    &:nth-child(1) {
      animation-delay: -0.32s;
    }
    
    &:nth-child(2) {
      animation-delay: -0.16s;
    }
  }
}

@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.loading-text {
  font-size: 12px;
  color: #6b7280;
  font-weight: 500;
}

/* Input Area */
.agent-chat-input {
  background: white;
  padding: 12px;
  border-top: 1px solid #e5e7eb;
  box-shadow: 0 -4px 12px rgba(0, 0, 0, 0.04);
  flex-shrink: 0;
  width: 100%;
  max-width: 100%;
}

.input-container {
  margin-bottom: 8px;
  width: 100%;
}

.message-input {
  width: 100%;
  
  :deep(.q-field__control) {
    border-radius: 24px;
    border-color: #e5e7eb;
    transition: all 0.2s ease;
    
    &:hover {
      border-color: #d1d5db;
    }
    
    &:focus-within {
      border-color: #84D65A;
      box-shadow: 0 0 0 3px rgba(132, 214, 90, 0.1);
    }
  }
  
  :deep(.q-field__prepend) {
    padding-left: 12px;
  }
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.action-btn {
  transition: all 0.2s ease;
  flex-shrink: 0;
  
  &.attach-btn:hover {
    background: rgba(132, 214, 90, 0.1);
    transform: scale(1.05);
  }
  
  &.send-btn {
    background: linear-gradient(135deg, #84D65A 0%, #5FB836 100%);
    
    &:hover {
      box-shadow: 0 4px 12px rgba(132, 214, 90, 0.4);
      transform: scale(1.05);
    }
    
    &:active {
      transform: scale(0.95);
    }
    
    &:disabled {
      opacity: 0.5;
      transform: scale(1);
    }
  }
}

/* Responsive */
@media (max-width: 600px) {
  .welcome-title {
    font-size: 20px;
  }
  
  .welcome-description {
    font-size: 12px;
  }
  
  .agent-chat-header {
    padding: 10px;
    gap: 6px;
  }
  
  .header-text {
    .header-title {
      font-size: 14px;
    }
    
    .header-subtitle {
      font-size: 10px;
    }
  }
  
  .agent-chat-messages {
    padding: 12px 8px;
  }
  
  .agent-chat-input {
    padding: 10px;
  }
  
  .user-message-bubble,
  .agent-message-container {
    max-width: 95%;
  }
}
</style>