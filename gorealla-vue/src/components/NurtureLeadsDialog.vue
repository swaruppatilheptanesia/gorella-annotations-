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
            <q-icon name="groups" size="20px" color="white" />
          </div>
          <div class="status-indicator"></div>
        </div>
        
        <div class="header-text">
          <div class="header-title">
            {{ currentView === 'events' ? 'Select Event' : currentView === 'leads' ? 'Select Lead' : 'Lead Conversation' }}
          </div>
          <div class="header-subtitle">Lead nurturing</div>
        </div>
      </div>

      <div class="header-actions">
        <q-btn 
          v-if="currentView === 'chat'"
          dense 
          flat 
          round
          icon="refresh" 
          color="white"
          :disable="isLoading" 
          @click="refreshChat"
          class="header-btn"
          size="sm"
        >
          <q-tooltip>Refresh Chat</q-tooltip>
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

    <!-- Content Area -->
    <q-scroll-area class="agent-chat-messages" ref="messagesContainer">
      
      <!-- Events View -->
      <div v-if="currentView === 'events'" class="view-container">
        <!-- Debug Info (set DEBUG_MODE = true to see) -->
        
        <div v-if="loadingEvents" class="loading-container">
          <q-spinner color="primary" size="50px" />
          <div class="loading-text">Loading events...</div>
        </div>
        
        <div v-else-if="!loadingEvents && events.length === 0" class="empty-state">
          <q-icon name="event_busy" size="64px" color="grey-5" />
          <div class="empty-text">No events available</div>
          <div class="text-caption text-grey-6" style="margin-top: 8px;">
            Check console for details
          </div>
          <q-btn 
            flat
            color="primary" 
            label="Retry" 
            @click="loadEvents"
            class="q-mt-md"
          />
        </div>

        <div v-else-if="events.length > 0" class="events-list">
          <div
            v-for="event in events"
            :key="event.recCode"
            class="event-card"
            @click="selectEvent(event)"
          >
            <div class="event-card-header">
              <div class="event-name">{{ event.eventName }}</div>
              <q-chip
                :color="getStatusColor(event.eventStatus)"
                text-color="white"
                size="sm"
                dense
              >
                {{ event.eventStatus }}
              </q-chip>
            </div>
            
            <div class="event-card-body">
              <div v-if="event.eventDescription" class="event-info-row">
                <q-icon name="description" size="16px" color="grey-7" />
                <span class="event-info-text">{{ event.eventDescription }}</span>
              </div>
              
              <div v-if="event.eventType" class="event-info-row">
                <q-icon name="category" size="16px" color="grey-7" />
                <span class="event-info-text">{{ event.eventType }}</span>
              </div>
              
              <div v-if="event.eventLocation" class="event-info-row">
                <q-icon name="location_on" size="16px" color="grey-7" />
                <span class="event-info-text">{{ event.eventLocation }}</span>
              </div>
              
              <div v-if="event.venueDetails" class="event-info-row">
                <q-icon name="place" size="16px" color="grey-7" />
                <span class="event-info-text">{{ event.venueDetails }}</span>
              </div>
              
              <div class="event-info-row">
                <q-icon name="calendar_today" size="16px" color="grey-7" />
                <span class="event-info-text">{{ formatDate(event.startDate) }} - {{ formatDate(event.endDate) }}</span>
              </div>
              
              <div class="event-stats">
                <div v-if="event.expectedFootfall" class="stat-item">
                  <q-icon name="people" size="14px" />
                  <span>{{ event.expectedFootfall }}</span>
                </div>
                <div v-if="event.targetLeads" class="stat-item">
                  <q-icon name="trending_up" size="14px" />
                  <span>{{ event.targetLeads }} leads</span>
                </div>
                <div v-if="event.eventBudget" class="stat-item">
                  <q-icon name="account_balance_wallet" size="14px" />
                  <span>Ã¢â€šÂ¹{{ formatCurrency(event.eventBudget) }}</span>
                </div>
                <div v-if="event.isOngoing" class="stat-item">
                  <q-chip color="green" text-color="white" size="xs" dense>
                    Ongoing
                  </q-chip>
                </div>
                <div v-if="event.isUpcoming" class="stat-item">
                  <q-chip color="blue" text-color="white" size="xs" dense>
                    Upcoming
                  </q-chip>
                </div>
                <div v-if="event.isCompleted" class="stat-item">
                  <q-chip color="grey" text-color="white" size="xs" dense>
                    Completed
                  </q-chip>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Leads View -->
      <div v-else-if="currentView === 'leads'" class="view-container">
        <div v-if="loadingLeads" class="loading-container">
          <q-spinner color="primary" size="50px" />
          <div class="loading-text">Loading leads...</div>
        </div>
        
        <div v-else-if="leads.length === 0" class="empty-state">
          <q-icon name="person_off" size="64px" color="grey-5" />
          <div class="empty-text">No leads available for this event</div>
        </div>

        <div v-else class="leads-list">
          <div
            v-for="lead in leads"
            :key="lead.recCode"
            class="lead-card"
            @click="selectLead(lead)"
          >
            <div class="lead-card-header">
              <div class="lead-temperature-badge" :style="getTemperatureStyle(lead.temperatureCategory)">
                <q-icon name="local_fire_department" size="16px" />
                <span>{{ lead.temperatureCategory }}</span>
              </div>
              <q-chip
                :color="getLeadStatusColor(lead.leadStatus)"
                text-color="white"
                size="sm"
                dense
              >
                {{ lead.leadStatus }}
              </q-chip>
            </div>
            
            <div class="lead-card-body">
              <div class="lead-info-row">
                <q-icon name="event" size="16px" color="grey-7" />
                <span class="lead-info-text">{{ lead.eventName }}</span>
              </div>
              
              <div class="lead-info-row">
                <q-icon name="thermostat" size="16px" color="grey-7" />
                <span class="lead-info-text">Temperature Score: {{ lead.temperatureScore }}%</span>
              </div>
              
              <div class="lead-info-row">
                <q-icon name="priority_high" size="16px" color="grey-7" />
                <span class="lead-info-text">Priority: {{ lead.leadPriority }}</span>
              </div>
              
              <div class="lead-stats">
                <div class="stat-item">
                  <q-icon name="forum" size="14px" />
                  <span>{{ lead.leadName || "N/A" }}</span>
                </div>
                <div class="stat-item">
                  <q-icon name="checklist" size="14px" />
                  <span>{{ lead.leadMobile || "N/A" }}</span>
                </div>
              </div>
              
              <div v-if="lead.nextFollowUpDate" class="lead-follow-up">
                <q-icon name="event_available" size="14px" color="orange" />
                <span>Follow-up: {{ formatDate(lead.nextFollowUpDate) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Chat View -->
      <div v-else-if="currentView === 'chat'" class="chat-view-container">
        <!-- Show lead info banner -->
        <div v-if="selectedLead" class="lead-info-banner">
          <div class="banner-content">
            <div class="banner-row">
              <span class="banner-label">Event:</span>
              <span class="banner-value">{{ selectedLead.eventName }}</span>
            </div>
            <div class="banner-row">
              <span class="banner-label">Temperature:</span>
              <q-chip :color="getTemperatureChipColor(selectedLead.temperatureCategory)" text-color="white" size="sm" dense>
                {{ selectedLead.temperatureCategory }} ({{ selectedLead.temperatureScore }}%)
              </q-chip>
            </div>
          </div>
        </div>

        <!-- Overall Summary -->
        <div v-if="overallSummary" class="summary-banner">
          <div class="summary-header">
            <q-icon name="summarize" size="20px" color="primary" />
            <span class="summary-title">Conversation Summary</span>
          </div>
          <div class="summary-content">{{ overallSummary }}</div>
        </div>

        <!-- Messages -->
        <div
          v-for="(m, i) in reversedMessages"
          :key="i"
          class="message-wrapper"
          :class="{ 'user-message': m.role==='user', 'agent-message': m.role==='agent' }"
        >
          <!-- User Message -->
          <div v-if="m.role==='user'" class="user-message-bubble">
            <div class="message-text">{{ m.text }}</div>
            <div v-if="m.mediaPath" class="message-media">
              <audio v-if="m.mediaType && m.mediaType.startsWith('audio')" controls>
                <source :src="getMediaUrl(m.mediaPath)" :type="m.mediaType" />
              </audio>
              <video v-else-if="m.mediaType && m.mediaType.startsWith('video')" controls>
                <source :src="getMediaUrl(m.mediaPath)" :type="m.mediaType" />
              </video>
              <img v-else-if="m.mediaType && m.mediaType.startsWith('image')" :src="getMediaUrl(m.mediaPath)" alt="Media" />
            </div>
            <div class="message-time">{{ formatTime(m.timestamp) }}</div>
          </div>

          <!-- Agent Message (AI/ChatBot) -->
          <div v-else class="agent-message-container">
            <div class="agent-avatar">
              <q-icon name="smart_toy" size="20px" color="white" />
            </div>
            
            <div class="agent-message-content">
              <div v-if="m.text" class="agent-message-bubble">
                <div class="message-text">{{ m.text }}</div>
              </div>

              <!-- Dynamic UI Components (same as AISalesAgentDialog) -->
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
                        @click="handleChipClick(chip)"
                        :disable="isLoading"
                        class="chip-item"
                      >
                        {{ chip.label || chip.name || chip }}
                      </q-chip>
                    </div>
                  </div>

                  <!-- Summary Component -->
                  <div v-else-if="ui.type === 'summary'" class="summary-component">
                    <div v-if="ui.title" class="component-title">{{ ui.title }}</div>
                    <div v-if="ui.subtitle" class="component-subtitle">{{ ui.subtitle }}</div>
                    
                    <!-- If summaryText exists, display it as formatted text -->
                    <div v-if="ui.data?.summaryText" class="summary-text-content">
                      <div v-html="formatSummaryText(ui.data.summaryText)"></div>
                      
                      <!-- Summary metadata -->
                      <div v-if="ui.data?.newMessages || ui.data?.totalMessages || ui.data?.period" class="summary-metadata">
                        <q-separator class="q-my-md" />
                        <div class="metadata-row">
                          <span v-if="ui.data?.newMessages" class="metadata-item">
                            <q-icon name="fiber_new" size="16px" color="primary" />
                            {{ ui.data.newMessages }} new messages
                          </span>
                          <span v-if="ui.data?.totalMessages" class="metadata-item">
                            <q-icon name="chat" size="16px" color="grey-7" />
                            {{ ui.data.totalMessages }} total
                          </span>
                          <span v-if="ui.data?.period" class="metadata-item">
                            <q-icon name="calendar_today" size="16px" color="grey-7" />
                            {{ ui.data.period }}
                          </span>
                        </div>
                      </div>
                    </div>
                    
                    <!-- Else display as key-value pairs (for lead info, etc.) -->
                    <div v-else class="summary-content">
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
      </div>

    </q-scroll-area>

    <!-- Input Area (only for chat view) -->
    <div v-if="currentView === 'chat'" class="agent-chat-input">
      <!-- Generate Summary Button -->
      <div v-if="selectedLead && !isLoading" class="input-actions q-mb-sm">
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
              round
              dense
              flat
              icon="send"
              color="primary"
              :disable="!inputText.trim() || isLoading || isRecording"
              @click="sendMessage"
            />
          </template>
        </q-input>
      </div>
    </div>

    <!-- Close Confirmation Dialog -->
    <q-dialog v-model="showCloseDialog" persistent>
      <q-card style="min-width: 350px">
        <q-card-section class="row items-center q-pb-none">
          <div class="text-h6">Close Nurture Leads?</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-card-section>
          Are you sure you want to close? Your conversation will be saved.
        </q-card-section>

        <q-card-actions align="right">
          <q-btn flat label="Cancel" color="primary" v-close-popup />
          <q-btn flat label="Close" color="negative" @click="handleCloseConfirm" />
        </q-card-actions>
      </q-card>
    </q-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed, watch } from 'vue'
import { useQuasar, Notify } from 'quasar'
import { api } from 'boot/axios'
import { useAuthStore } from 'stores/auth'
import { API_BASE_URL } from 'src/constants/api.constants'

const $q = useQuasar()
const authStore = useAuthStore()

// Emits
const emit = defineEmits(['update:modelValue', 'close'])

// Refs
const currentView = ref('events') // 'events', 'leads', 'chat'
const events = ref([])
const leads = ref([])
const messages = ref([])
const selectedEvent = ref(null)
const selectedLead = ref(null)
const overallSummary = ref('')
const inputText = ref('')
const messagesContainer = ref(null)
const showCloseDialog = ref(false)

// Loading states
const loadingEvents = ref(false)
const loadingLeads = ref(false)
const isLoading = ref(false)

// Speech-to-text states
const isRecording = ref(false)
const isTranscribing = ref(false)
const mediaRecorder = ref(null)
const audioChunks = ref([])
const TRANSCRIBE_API = 'https://whisper.gorealla.ai'

// Debug mode - set to true to see debug info
// const DEBUG_MODE = ref(true)  // Changed to true for debugging

// API base URL
const apiBase = computed(() => {
  return $q.platform.is.capacitor ? 'https://erp.gorealla.com' : ''
})

// Computed property for reversed messages (newest first)
const reversedMessages = computed(() => {
  return [...messages.value].reverse()
})

// Lifecycle
onMounted(async () => {
  console.log('=== NurtureLeadsDialog MOUNTED ===')
  console.log('currentView:', currentView.value)
  console.log('loadingEvents:', loadingEvents.value)
  console.log('events.length:', events.value.length)
  
  // Load events immediately
  await loadEvents()
  
  console.log('After loadEvents - events.length:', events.value.length)
})

// Watch for when component becomes visible
watch(() => currentView.value, async (newView) => {
  console.log('=== VIEW CHANGED ===')
  console.log('New view:', newView)
  console.log('Events length:', events.value.length)
  console.log('Loading events:', loadingEvents.value)
  
  if (newView === 'events' && events.value.length === 0 && !loadingEvents.value) {
    console.log('Reloading events because view changed to events and array is empty')
    await loadEvents()
  }
}, { immediate: false })  // Changed from true to false

// Methods
async function loadEvents() {
  try {
    console.log('Starting to load events...')
    console.log('Current state - loadingEvents:', loadingEvents.value, 'events.length:', events.value.length)
    loadingEvents.value = true
    const response = await api.get('/sales/events')
    
    console.log('=== RAW RESPONSE ===')
    console.log('Full response object:', response)
    console.log('response.data:', response.data)
    console.log('typeof response.data:', typeof response.data)
    console.log('Is array?:', Array.isArray(response.data))
    console.log('Keys:', Object.keys(response.data || {}))
    console.log('==================')
    
    console.log('Events API Response:', response.data)
    console.log('Response data structure:')
    console.log('  - success:', response.data.success)
    console.log('  - data exists:', !!response.data.data)
    console.log('  - content exists (direct):', !!response.data.content)
    console.log('  - content is array:', Array.isArray(response.data.content))
    console.log('  - content length:', response.data.content?.length)
    
    // Check if content is directly in response.data OR in response.data.data
    let eventsArray = []
    
    if (Array.isArray(response.data.content)) {
      // Content is directly in response.data.content
      console.log('Ã¢Å“â€¦ Using direct path: response.data.content')
      eventsArray = response.data.content
    } else if (Array.isArray(response.data.data?.content)) {
      // Content is in response.data.data.content
      console.log('Ã¢Å“â€¦ Using nested path: response.data.data.content')
      eventsArray = response.data.data.content
    } else if (Array.isArray(response.data)) {
      // Response.data itself is an array
      console.log('Ã¢Å“â€¦ Using response.data directly (it is an array)')
      eventsArray = response.data
    } else {
      console.error('Could not find content array in response')
      console.error('Response structure:', JSON.stringify(response.data, null, 2))
      eventsArray = []
    }
    
    console.log('Extracted events array:', eventsArray)
    console.log('Array length:', eventsArray.length)
    if (eventsArray.length > 0) {
      console.log('First event sample:', eventsArray[0])
    }
    
    // Set events with spread operator to ensure reactivity
    events.value = [...eventsArray]
    
    console.log('Events set! New events.value.length:', events.value.length)
    
    // Force Vue to update
    await nextTick()
    console.log('After nextTick - events.value:', events.value)
    
  } catch (error) {
    console.error('Error loading events:', error)
    console.error('Error details:', error.response?.data || error.message)
    events.value = []
    $q.notify({
      type: 'negative',
      message: error.response?.data?.message || 'Failed to load events',
      position: 'top'
    })
  } finally {
    loadingEvents.value = false
    console.log('=== FINAL STATE ===')
    console.log('loadingEvents:', loadingEvents.value)
    console.log('events.value.length:', events.value.length)
    console.log('currentView:', currentView.value)
    console.log('==================')
  }
}

async function selectEvent(event) {
  selectedEvent.value = event
  currentView.value = 'leads'
  await loadLeads(event.recCode)
}

async function loadLeads(eventId) {
  try {
    loadingLeads.value = true
    const response = await api.get(`/sales/event-leads/event/${eventId}`)
    
    console.log('Leads API Response:', response.data)
    console.log('Leads response structure:')
    console.log('  - content exists (direct):', !!response.data.content)
    console.log('  - content is array:', Array.isArray(response.data.content))
    console.log('  - content length:', response.data.content?.length)
    
    // Check if content is directly in response.data OR in response.data.data
    let leadsArray = []
    
    if (Array.isArray(response.data.content)) {
      console.log('Ã¢Å“â€¦ Using direct path: response.data.content')
      leadsArray = response.data.content
    } else if (Array.isArray(response.data.data?.content)) {
      console.log('Ã¢Å“â€¦ Using nested path: response.data.data.content')
      leadsArray = response.data.data.content
    } else if (Array.isArray(response.data)) {
      console.log('Ã¢Å“â€¦ Using response.data directly')
      leadsArray = response.data
    } else {
      console.error('Could not find leads array')
      leadsArray = []
    }
    
    leads.value = [...leadsArray]
    console.log('Leads loaded:', leads.value.length, 'leads')
    
  } catch (error) {
    console.error('Error loading leads:', error)
    $q.notify({
      type: 'negative',
      message: 'Failed to load leads',
      position: 'top'
    })
  } finally {
    loadingLeads.value = false
  }
}

async function selectLead(lead) {
  selectedLead.value = lead
  currentView.value = 'chat'
  await loadConversationHistory(lead.recCode)
}

async function loadConversationHistory(eventLeadId) {
  try {
    isLoading.value = true
    const response = await api.get(`/sales/lead-conversations/${eventLeadId}/history`)
    
    console.log('Conversation history response:', response.data)
    
    // Check structure
    let data = null
    if (response.data.data) {
      console.log('âœ… Using nested path: response.data.data')
      data = response.data.data
    } else {
      console.log('âœ… Using direct path: response.data')
      data = response.data
    }
    
    if (data) {
      overallSummary.value = data.overallSummary || ''
      
      // Convert messages to our format (same as AISalesAgentDialog)
      const historyMessages = (data.messages || []).map(msg => {
        const isUser = msg.senderType === 'TeamMember' || msg.senderType === 'ExternalPerson'
        
        if (isUser) {
          // User messages - simple format
          return {
            role: 'user',
            text: msg.messageContent,
            timestamp: msg.messageTimestamp,
            mediaPath: msg.mediaPath,
            mediaType: msg.mediaType,
            mediaDuration: msg.mediaDuration
          }
        } else {
          // Agent/ChatBot messages - parse JSON if present
          let messageText = msg.messageContent
          let uiComponents = null
          
          // Try to parse messageContent as JSON
          try {
            const parsed = JSON.parse(msg.messageContent)
            
            // Extract message text from various possible locations
            if (parsed.leadValidator?.message) {
              messageText = parsed.leadValidator.message
            } else if (parsed.messageCollector?.message) {
              messageText = parsed.messageCollector.message
            } else if (parsed.summaryGenerator?.message) {
              messageText = parsed.summaryGenerator.message
            } else if (parsed.message) {
              messageText = parsed.message
            } else {
              messageText = msg.messageContent // Keep original if no message found
            }
            
            // Parse UI components from the response
            uiComponents = parseAgentResponse(parsed)
            
          } catch (e) {
            console.log(e)
            // Not JSON, use as plain text
            messageText = msg.messageContent
          }
          
          return {
            role: 'agent',
            text: messageText,
            timestamp: msg.messageTimestamp,
            ui: uiComponents && uiComponents.length > 0 ? uiComponents : null,
            mediaPath: msg.mediaPath,
            mediaType: msg.mediaType,
            mediaDuration: msg.mediaDuration
          }
        }
      })
      
      messages.value = historyMessages
      console.log('Loaded', historyMessages.length, 'messages')
      
      // Scroll to top to show newest messages (reversed order)
      await nextTick()
      scrollToTop()
    }
  } catch (error) {
    console.error('Error loading conversation history:', error)
    $q.notify({
      type: 'negative',
      message: 'Failed to load conversation history',
      position: 'top'
    })
  } finally {
    isLoading.value = false
  }
}


async function sendMessage() {
  if (!inputText.value.trim() || isLoading.value || !selectedLead.value) return
  
  const messageText = inputText.value.trim()
  inputText.value = ''
  
  // Add user message immediately
  const userMessage = {
    role: 'user',
    text: messageText,
    timestamp: new Date().toISOString()
  }
  
  messages.value.push(userMessage)
  
  await nextTick()
  scrollToBottom()
  
  // Call message collector API
  try {
    isLoading.value = true
    
    // Call message collector API with auth
    const AGENT_API_BASE = 'https://agentsdk.gorealla.ai'
    const response = await fetch(`${AGENT_API_BASE}/api/agents/message-collector`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'erptoken': authStore.token || '',
        'baseUrl': API_BASE_URL,
        'userId': authStore.user?.id || ''
      },
      body: JSON.stringify({
        eventLeadId: selectedLead.value.recCode,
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

    // Parse UI from response (same as AISalesAgentDialog)
    const uiComponents = parseAgentResponse(result)

    // Get message text
    let agentText = ''
    if (result.messageCollector?.message) {
      agentText = result.messageCollector.message
    } else if (result.message) {
      agentText = result.message
    } else {
      agentText = 'Message saved successfully'
    }

    // Add agent response
    const agentMessage = {
      role: 'agent',
      text: agentText,
      timestamp: new Date().toISOString(),
      ui: uiComponents.length > 0 ? uiComponents : null
    }
    
    messages.value.push(agentMessage)
    
    await nextTick()
    scrollToTop() // Scroll to top to show newest message
  } catch (error) {
    console.error('Error sending message:', error)
    
    // Add error message to chat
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
  if (isLoading.value || !selectedLead.value) return

  isLoading.value = true

  try {
    // Call summary generator API with auth
    const AGENT_API_BASE = 'https://agentsdk.gorealla.ai'
    const response = await fetch(`${AGENT_API_BASE}/api/agents/summary-generator`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'erptoken': authStore.token || '',
        'baseUrl': API_BASE_URL,
        'userId': authStore.user?.id || ''
      },
      body: JSON.stringify({
        eventLeadId: selectedLead.value.recCode,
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

    // Parse UI from response
    const uiComponents = parseAgentResponse(result)

    // Get message text
    let agentText = ''
    if (result.summaryGenerator?.message) {
      agentText = result.summaryGenerator.message
    } else if (result.message) {
      agentText = result.message
    } else {
      agentText = 'Summary generated successfully'
    }

    // Add agent response with summary
    messages.value.push({
      role: 'agent',
      text: agentText,
      timestamp: new Date().toISOString(),
      ui: uiComponents.length > 0 ? uiComponents : null
    })

    await nextTick()
    scrollToTop() // Scroll to top to show newest message (summary)

    $q.notify({
      type: 'positive',
      message: 'Summary generated successfully',
      position: 'top'
    })
  } catch (error) {
    console.error('Generate summary error:', error)
    
    // Add error message to chat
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
      message: error.message || 'Failed to generate summary',
      position: 'top'
    })
  } finally {
    isLoading.value = false
  }
}

// Speech-to-text functions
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

function handleBack() {
  if (currentView.value === 'chat') {
    currentView.value = 'leads'
    messages.value = []
    selectedLead.value = null
  } else if (currentView.value === 'leads') {
    currentView.value = 'events'
    leads.value = []
    selectedEvent.value = null
  } else {
    confirmClose()
  }
}

function confirmClose() {
  showCloseDialog.value = true
}

function handleCloseConfirm() {
  // Clean up recording if active
  if (isRecording.value) {
    stopRecording()
  }
  
  // Clear state and close
  showCloseDialog.value = false
  messages.value = []
  selectedLead.value = null
  selectedEvent.value = null
  currentView.value = 'events'
  
  emit('close')
  emit('update:modelValue', false)
}

function refreshChat() {
  if (selectedLead.value) {
    loadConversationHistory(selectedLead.value.recCode)
  }
}

function scrollToBottom() {
  if (messagesContainer.value) {
    const scrollTarget = messagesContainer.value.getScrollTarget()
    const duration = 300
    messagesContainer.value.setScrollPosition('vertical', scrollTarget.scrollHeight, duration)
  }
}

function scrollToTop() {
  if (messagesContainer.value) {
    const duration = 300
    messagesContainer.value.setScrollPosition('vertical', 0, duration)
  }
}

// Parse agent response to extract UI components (same as AISalesAgentDialog)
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
  
  // Lead Card (from lead validator)
  if (result.ui?.showLeadCard && result.ui?.leadCard) {
    uiComponents.push({
      type: 'summary',
      title: 'Lead Information',
      subtitle: result.ui.leadCard.status === 'created' ? 'New Lead Created' : 'Existing Lead',
      data: {
        items: result.ui.leadCard.details || {}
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
  
  // Message Confirmation (from message collector)
  if (result.ui?.showMessageCard || result.ui?.type === 'messages_saved') {
    uiComponents.push({
      type: 'toast',
      title: 'Message Saved',
      subtitle: 'Your message has been recorded successfully',
      data: {
        variant: 'success'
      }
    })
  }
  
  // Summary (from summary generator)
  if (result.ui?.showSummaryCard && result.ui?.summaryCard) {
    uiComponents.push({
      type: 'summary',
      title: 'Conversation Summary',
      subtitle: result.ui.summaryCard.period ? `Period: ${result.ui.summaryCard.period}` : null,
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


// Utility functions
function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' })
}

function formatTime(timestamp) {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  return date.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' })
}

function formatCurrency(value) {
  if (!value) return '0'
  return new Intl.NumberFormat('en-IN').format(value)
}

function formatKey(key) {
  return key.replace(/([A-Z])/g, ' $1').replace(/^./, str => str.toUpperCase())
}

function formatValue(value) {
  if (typeof value === 'object') return JSON.stringify(value)
  return String(value)
}

function formatSummaryText(text) {
  if (!text) return ''
  
  // Convert markdown-style formatting to HTML
  let html = text
    // Bold: **text** -> <strong>text</strong>
    .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
    // Headers: ## text -> bold text
    .replace(/^##\s+(.+)$/gm, '<strong>$1</strong>')
    // Line breaks: \n -> <br>
    .replace(/\n/g, '<br>')
    // Bullet points: - text -> â€¢ text
    .replace(/^- (.+)$/gm, '&nbsp;&nbsp;â€¢ $1')
  
  return html
}

function getStatusColor(status) {
  const colors = {
    'Planning': 'orange',
    'Active': 'green',
    'Completed': 'blue',
    'Cancelled': 'red'
  }
  return colors[status] || 'grey'
}

function getLeadStatusColor(status) {
  const colors = {
    'New': 'blue',
    'Contacted': 'orange',
    'Qualified': 'green',
    'Converted': 'purple',
    'Lost': 'red'
  }
  return colors[status] || 'grey'
}

function getTemperatureStyle(category) {
  const styles = {
    'Hot': { background: '#f44336', color: 'white' },
    'Warm': { background: '#ff9800', color: 'white' },
    'Cold': { background: '#2196f3', color: 'white' }
  }
  return styles[category] || { background: '#9e9e9e', color: 'white' }
}

function getTemperatureChipColor(category) {
  const colors = {
    'Hot': 'red',
    'Warm': 'orange',
    'Cold': 'blue'
  }
  return colors[category] || 'grey'
}

function getMediaUrl(path) {
  if (!path) return ''
  return `${apiBase.value}/${path}`
}

function getToastIcon(variant) {
  const icons = {
    'success': 'check_circle',
    'error': 'error',
    'warning': 'warning',
    'info': 'info'
  }
  return icons[variant] || 'info'
}

// UI interaction handlers (like AISalesAgentDialog)
function handleChipClick(chip) {
  if (isLoading.value) return
  
  const chipValue = chip.value || chip.label || chip.name || chip
  inputText.value = chipValue
  sendMessage()
}

function handleActionClick(action, data) {
  if (isLoading.value) return
  
  console.log('Action clicked:', action, data)
  
  // Handle action based on action.id or action.type
  if (action.message) {
    inputText.value = action.message
    sendMessage()
  }
}
</script>

<style scoped>
/* Reuse styles from AISalesAgentDialog */
.agent-chat-subdrawer {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #f5f5f5;
}

.agent-chat-header {
  background: linear-gradient(135deg, #84D65A 0%, #5FB836 100%);
  padding: 12px 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  z-index: 10;
}

.header-left,
.header-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  margin: 0 12px;
}

.header-icon-wrapper {
  position: relative;
}

.header-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
}

.status-indicator {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 10px;
  height: 10px;
  background: #4caf50;
  border: 2px solid white;
  border-radius: 50%;
}

.header-text {
  flex: 1;
}

.header-title {
  color: white;
  font-size: 16px;
  font-weight: 600;
  line-height: 1.2;
}

.header-subtitle {
  color: rgba(255, 255, 255, 0.85);
  font-size: 12px;
  line-height: 1.2;
}

.header-btn {
  color: white !important;
}

.agent-chat-messages {
  flex: 1;
  background: #f5f5f5;
}

.view-container {
  padding: 16px;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  gap: 16px;
}

.loading-text {
  color: #666;
  font-size: 14px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  gap: 16px;
}

.empty-text {
  color: #999;
  font-size: 16px;
  text-align: center;
}

/* Events List */
.events-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.event-card {
  background: white;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s ease;
}

.event-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

.event-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.event-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.event-card-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.event-info-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.event-info-text {
  flex: 1;
}

.event-stats {
  display: flex;
  gap: 16px;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid #eee;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #777;
}

/* Leads List */
.leads-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.lead-card {
  background: white;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s ease;
}

.lead-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

.lead-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.lead-temperature-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 600;
}

.lead-card-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.lead-info-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.lead-info-text {
  flex: 1;
}

.lead-stats {
  display: flex;
  gap: 16px;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid #eee;
}

.lead-follow-up {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  background: #fff3e0;
  border-radius: 8px;
  font-size: 13px;
  color: #e65100;
  margin-top: 4px;
}

/* Chat View */
.chat-view-container {
  padding: 0;
}

.lead-info-banner {
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
  padding: 12px 16px;
  margin-bottom: 8px;
}

.banner-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.banner-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
}

.banner-label {
  font-weight: 600;
  color: #1565c0;
}

.banner-value {
  color: #424242;
}

.summary-banner {
  background: white;
  padding: 16px;
  margin: 8px 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.summary-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.summary-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.summary-content {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
}

/* Messages */
.message-wrapper {
  margin-bottom: 16px;
  padding: 0 16px;
}

.user-message {
  display: flex;
  justify-content: flex-end;
}

.user-message-bubble {
  background: linear-gradient(135deg, #84D65A 0%, #5FB836 100%);
  color: white;
  padding: 12px 16px;
  border-radius: 18px 18px 4px 18px;
  max-width: 80%;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.message-text {
  font-size: 14px;
  line-height: 1.5;
  word-wrap: break-word;
}

.message-media {
  margin-top: 8px;
}

.message-media audio,
.message-media video,
.message-media img {
  max-width: 100%;
  border-radius: 8px;
}

.message-time {
  font-size: 11px;
  opacity: 0.7;
  margin-top: 4px;
  text-align: right;
}

.agent-message {
  display: flex;
  justify-content: flex-start;
}

.agent-message-container {
  display: flex;
  gap: 8px;
  max-width: 80%;
}

.agent-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #84D65A 0%, #5FB836 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.agent-message-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.agent-message-bubble {
  background: white;
  padding: 12px 16px;
  border-radius: 4px 18px 18px 18px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 8px 0;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #84D65A;
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
  }
  30% {
    transform: translateY(-10px);
  }
}

/* UI Components */
.ui-components {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ui-component {
  background: white;
  border-radius: 12px;
  padding: 12px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.08);
}

.component-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.component-subtitle {
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
}

.chips-component .chips-container {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.summary-component .summary-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.summary-component .summary-text-content {
  font-size: 13px;
  line-height: 1.6;
  color: #374151;
}

.summary-component .summary-text-content strong {
  color: #1f2937;
  font-weight: 600;
  display: block;
  margin-top: 12px;
  margin-bottom: 4px;
}

.summary-component .summary-text-content strong:first-child {
  margin-top: 0;
}

.summary-metadata {
  margin-top: 8px;
}

.metadata-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  font-size: 12px;
}

.metadata-item {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #6b7280;
}

.summary-row {
  display: flex;
  gap: 8px;
  font-size: 13px;
}

.summary-label {
  font-weight: 600;
  color: #666;
  min-width: 120px;
}

.summary-value {
  color: #333;
  flex: 1;
}

.action-buttons {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.toast-component {
  display: flex;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  align-items: flex-start;
}

.toast-component.success {
  background: #e8f5e9;
  color: #2e7d32;
}

.toast-component.error {
  background: #ffebee;
  color: #c62828;
}

.toast-component.warning {
  background: #fff3e0;
  color: #e65100;
}

.toast-component.info {
  background: #e3f2fd;
  color: #1565c0;
}

.toast-icon {
  flex-shrink: 0;
}

.toast-content {
  flex: 1;
}

.toast-title {
  font-weight: 600;
  font-size: 14px;
  margin-bottom: 2px;
}

.toast-message {
  font-size: 13px;
}

/* Input Area */
.agent-chat-input {
  background: white;
  padding: 12px 16px;
  border-top: 1px solid #e0e0e0;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.05);
}

.input-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-start;
  
  .action-btn {
    transition: all 0.2s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 8px rgba(132, 214, 90, 0.2);
    }
  }
}

.input-container {
  display: flex;
  gap: 8px;
}

.message-input {
  flex: 1;
}
</style>