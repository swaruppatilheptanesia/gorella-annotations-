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
            <q-icon name="perm_media" size="20px" color="white" />
          </div>
          <div class="status-indicator"></div>
        </div>
        
        <div class="header-text">
          <div class="header-title">Media Assistant</div>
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
          :disable="isBusy" 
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
          <q-icon name="perm_media" size="48px" color="primary" />
        </div>
        <div class="welcome-title">Media Assistant</div>
        <div class="welcome-description">
          Upload images, search nodes, and manage media files
        </div>
        <div class="welcome-examples">
          <div class="example-chip">
            <q-icon name="lightbulb_outline" size="14px" class="q-mr-xs" />
            <span>Upload photos</span>
          </div>
          <div class="example-chip">
            <q-icon name="lightbulb_outline" size="14px" class="q-mr-xs" />
            <span>Find plumbing nodes</span>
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
            <div class="agent-message-bubble">
              <div v-if="m.text" class="message-text">{{ m.text }}</div>

              <div v-if="m.ui?.length" class="ui-components">
                <div v-for="(ui, uiIdx) in m.ui" :key="uiIdx" class="ui-component">
                  <!-- chips -->
                  <div v-if="ui.type==='chips'" class="chips-component">
                    <div v-if="ui.title" class="component-title">{{ ui.title }}</div>
                    <div class="chips-container">
                      <q-chip
                        v-for="opt in toChipOptions(ui)"
                        :key="opt.value"
                        clickable
                        color="primary"
                        outline
                        @click="sendChip(opt)"
                        :disable="isBusy"
                        class="chip-item"
                      >
                        {{ opt.label }}
                      </q-chip>
                    </div>
                  </div>

                  <!-- table.select (node picker) -->
                  <div v-else-if="['table.select','table','nodes','nodes.select','node.table'].includes(ui.type)" class="nodes-selection-component">
                    <div v-if="ui.title" class="component-title">{{ ui.title || 'Select a node' }}</div>
                    
                    <!-- Search -->
                    <q-input
                      v-model="tableSearch"
                      placeholder="Search nodes..."
                      outlined
                      dense
                      class="q-mb-sm node-search"
                    >
                      <template #prepend>
                        <q-icon name="search" size="sm" />
                      </template>
                      <template #append v-if="tableSearch">
                        <q-icon name="clear" size="sm" class="cursor-pointer" @click="tableSearch = ''" />
                      </template>
                    </q-input>

                    <!-- Vertical Cards Container -->
                    <div class="nodes-cards-container">
                      <div 
                        v-for="row in getFilteredRows(ui)" 
                        :key="row.rowId"
                        class="node-selection-card"
                        :class="{ 'card-selected': tableSelection.length && tableSelection[0].rowId === row.rowId }"
                        @click="selectNodeCard(row)"
                      >
                        <!-- Radio button on left -->
                        <div class="card-radio">
                          <q-radio 
                            :model-value="tableSelection.length && tableSelection[0].rowId === row.rowId"
                            @update:model-value="selectNodeCard(row)"
                            :val="true"
                            color="primary"
                          />
                        </div>
                        
                        <!-- Card content -->
                        <div class="card-content">
                          <!-- Node header with icon and name -->
                          <div class="card-header">
                            <q-icon
                              :name="row.icon || 'folder'"
                              :color="row.iconColor || 'primary'"
                              class="card-icon"
                              size="24px"
                            />
                            <span class="card-name">{{ row.nodeName }}</span>
                          </div>
                          
                          <!-- Breadcrumb -->
                          <div v-if="row.breadcrumb" class="card-breadcrumb">
                            <q-icon name="folder_open" size="xs" class="breadcrumb-icon" />
                            <span class="breadcrumb-text">{{ row.breadcrumb }}</span>
                          </div>
                        </div>
                      </div>
                      
                      <!-- No data message -->
                      <div v-if="!getFilteredRows(ui).length" class="no-nodes-message">
                        <q-icon name="search_off" size="2em" color="grey-5" />
                        <span class="text-grey-7">
                          {{ tableSearch ? 'No matching nodes found' : 'No nodes available' }}
                        </span>
                      </div>
                    </div>
                    
                    <div class="nodes-footer">
                      <div class="text-caption text-grey-7 ellipsis">
                        {{ tableSelection.length ? `Selected: ${tableSelection[0].nodeName}` : 'Select a node' }}
                      </div>
                      <q-btn
                        flat color="primary" 
                        label="Use Selected"
                        icon-right="arrow_forward"
                        size="sm"
                        :disable="!tableSelection.length || isBusy"
                        @click="submitNodeSelection(ui)"
                      />
                    </div>
                  </div>

                  <!-- summary -->
                  <div v-else-if="ui.type==='summary'" class="summary-component">
                    <q-card flat bordered class="summary-card">
                      <q-card-section>
                        <div class="row items-center q-mb-sm">
                          <q-icon name="check_circle" color="positive" size="md" class="q-mr-sm" />
                          <div class="text-h6 text-positive">{{ ui.title || 'Upload Complete!' }}</div>
                        </div>
                        <q-separator class="q-mb-md" />
                        <q-markup-table flat bordered dense class="summary-table">
                          <tbody>
                            <tr v-for="(value, key) in getSummaryData(ui)" :key="key">
                              <td class="text-weight-medium" style="width: 40%;">{{ formatKey(key) }}</td>
                              <td>{{ formatValue(value) }}</td>
                            </tr>
                          </tbody>
                        </q-markup-table>
                      </q-card-section>
                      
                      <q-card-actions align="right" class="q-px-md q-pb-md">
                        <q-btn
                          flat
                          label="Close"
                          color="grey-7"
                          size="sm"
                          @click="resetChat"
                          :disable="isBusy"
                        />
                        <q-btn
                          unelevated
                          label="Go to Node"
                          color="primary"
                          icon-right="arrow_forward"
                          size="sm"
                          @click="navigateToUploadedNode"
                          :disable="isBusy || !selectedNodeId"
                        />
                      </q-card-actions>
                    </q-card>
                  </div>

                  <!-- file.request (explicit button if agent provides it) -->
                  <div v-if="ui.type==='file.request'">
                    <q-banner class="bg-blue-1 text-blue-10" rounded dense>
                      <template #avatar><q-icon name="attach_file" size="sm" /></template>
                      <div class="text-weight-bold text-body2">Attach images</div>
                      <div class="q-mt-xs text-caption">
                        {{ ui.data?.hint || 'Upload from your device' }}
                      </div>
                      <template #action>
                        <q-btn
                          flat color="primary"
                          icon="folder_open"
                          label="Choose"
                          size="sm"
                          dense
                          :disable="isBusy"
                          @click="handleFileRequestClick"
                        />
                      </template>
                    </q-banner>
                  </div>

                  <!-- toast -->
                  <div v-else-if="ui.type==='toast'">
                    <!-- Show info type as regular text -->
                    <div v-if="ui.data?.type === 'info'" class="info-message">
                      {{ ui.data?.message || ui.title }}
                    </div>
                    <!-- Show success type as compact card -->
                    <div v-else-if="ui.data?.type === 'success'" class="success-toast-compact">
                      <div class="success-icon">
                        <q-icon name="check_circle" size="20px" />
                      </div>
                      <div class="success-content">
                        <div class="success-text">{{ ui.data?.message || ui.title }}</div>
                      </div>
                    </div>
                    <!-- Show other types as banners -->
                    <q-banner v-else :class="`bg-${toastColor(ui.data?.type)}`" class="text-white" rounded>
                      <template #avatar><q-icon :name="toastIcon(ui.data?.type)" /></template>
                      <div class="text-weight-bold">{{ ui.data?.message || ui.title }}</div>
                    </q-banner>
                  </div>

                  <!-- error -->
                  <div v-else-if="ui.type==='error'">
                    <q-banner class="bg-negative text-white" rounded>
                      <template #avatar><q-icon name="error" /></template>
                      <div class="text-weight-bold">{{ ui.title || 'Error' }}</div>
                      <div class="q-mt-xs">{{ ui.data?.message }}</div>
                      <template #action>
                        <q-btn flat label="Retry" color="white" @click="retryLast" :disable="isBusy" />
                      </template>
                    </q-banner>
                  </div>

                  <!-- rate limit -->
                  <div v-else-if="ui.type==='rate_limit'">
                    <q-banner class="bg-warning text-white" rounded>
                      <template #avatar><q-icon name="schedule" /></template>
                      <div class="text-weight-bold">Please give us a moment</div>
                      <div class="q-mt-xs">Too many users are requesting at the same time.</div>
                      <template #action>
                        <q-btn flat label="Retry" color="white" @click="retryLast" :disable="isBusy" />
                      </template>
                    </q-banner>
                  </div>
                </div>
              </div>

            <!-- Fallback banner if step=image_pick but no file.request block - ONLY FOR LAST MESSAGE -->
            <div v-if="i === messages.length - 1 && m.step === 'image_pick' && !selectedFiles.length && !m.ui?.some(ui => ui.type === 'file.request')" class="q-mt-sm">
              <q-banner class="bg-blue-1 text-blue-10" rounded>
                <template #avatar><q-icon name="attach_file" /></template>
                <div class="text-weight-bold">Attach image(s) from your device</div>
                <div class="q-mt-xs">We will upload directly from your device (not via MCP).</div>
                <template #action>
                  <q-btn
                    flat color="primary"
                    icon="folder_open"
                    label="Choose images"
                    :disable="isBusy"
                    @click="handleFileRequestClick"
                  />
                </template>
              </q-banner>
            </div>

            <!-- Upload progress - ONLY FOR LAST MESSAGE -->
            <div v-if="i === messages.length - 1 && selectedFiles.length && (m.step === 'image_pick' || m.step === 'await_upload')" class="q-mt-sm">
              <q-card flat bordered>
                <q-card-section>
                  <div class="text-subtitle2 q-mb-sm">Selected Files</div>
                  <div v-for="file in selectedFiles" :key="file.id" class="file-item q-mb-xs">
                    <div class="row items-center">
                      <q-icon :name="getFileStatusIcon(file.status)" 
                              :color="getFileStatusColor(file.status)" 
                              class="q-mr-sm" />
                      <div class="col ellipsis">{{ file.file.name }}</div>
                      <q-chip :color="getFileStatusColor(file.status)" 
                              text-color="white" 
                              dense 
                              size="sm">
                        {{ file.status }}
                      </q-chip>
                    </div>
                    <q-linear-progress 
                      v-if="file.status === 'uploading'" 
                      indeterminate 
                      color="primary" 
                      class="q-mt-xs" 
                    />
                  </div>
                </q-card-section>
              </q-card>
            </div>

            <!-- Debug upload button - PROMINENT - ONLY FOR LAST MESSAGE -->
            <div v-if="i === messages.length - 1 && lastStep === 'await_upload' && m.step === 'await_upload' && selectedFiles.length > 0 && selectedFiles.some(f => f.status === 'pending')" class="q-mt-sm">
              <q-banner class="bg-orange-1 text-orange-10" rounded>
                <template #avatar><q-icon name="cloud_upload" /></template>
                <div class="text-weight-bold">Ready to upload</div>
                <div class="q-mt-xs">
                  {{ selectedFiles.filter(f => f.status === 'pending').length }} file(s) pending upload
                </div>
                <template #action>
                  <q-btn 
                    color="primary" 
                    label="Upload Now" 
                    icon="cloud_upload"
                    @click="forceUpload"
                    :disable="isBusy"
                    unelevated
                  />
                </template>
              </q-banner>
            </div>
          </div>
          
          <div class="message-time">{{ formatTime(m.timestamp) }}</div>
        </div>
      </div>
    </div>

      <!-- Loading Indicator with Modern Animation -->
      <div v-if="isLoading" class="loading-section">
        <div class="agent-avatar loading-avatar">
          <q-icon name="smart_toy" size="20px" color="white" />
        </div>
        <div class="loading-bubble">
          <div class="loading-dots">
            <span></span>
            <span></span>
            <span></span>
          </div>
          <span class="loading-text">AI is thinking...</span>
        </div>
      </div>
    </q-scroll-area>

    <!-- Keywords Display (when active) -->
    <div v-if="keywordsCsv" class="keywords-display">
      <q-chip
        v-for="(keyword, idx) in keywordsArray"
        :key="idx"
        removable
        @remove="removeKeyword(keyword)"
        color="primary"
        text-color="white"
        icon="label"
        size="sm"
      >
        {{ keyword }}
      </q-chip>
      <q-btn 
        flat 
        dense 
        icon="clear" 
        size="sm" 
        @click="clearKeywords"
        :disable="isBusy"
      >
        <q-tooltip>Clear all keywords</q-tooltip>
      </q-btn>
    </div>

    <!-- Input Area with Modern Design -->
    <div class="agent-chat-input">
      <div class="input-container">
        <q-input
          v-model="inputText"
          :placeholder="getInputPlaceholder()"
          outlined
          dense
          @keyup.enter="onSend"
          :disable="isBusy"
          :readonly="isRecording"
          class="message-input"
          autofocus
        >
          <template #prepend>
            <q-icon name="chat" color="grey-6" />
          </template>
          <template #append>
            <q-btn
              round dense flat
              :icon="isRecording ? 'stop' : 'mic'"
              :color="isRecording ? 'negative' : 'grey-7'"
              @click="toggleRecording"
              :disable="isBusy || (isTranscribing && !isRecording)"
              class="q-mr-sm"
            >
              <q-tooltip>{{ isRecording ? 'Stop Recording' : 'Voice Input' }}</q-tooltip>
              <q-spinner v-if="isTranscribing" size="20px" color="primary" />
            </q-btn>
            <q-btn
              round flat
              icon="attach_file"
              color="grey-7"
              size="md"
              :disable="!paperclipEnabled || isBusy"
              @click="pickFiles"
              class="q-mr-sm"
            >
              <q-tooltip>{{ paperclipEnabled ? 'Attach image(s)' : 'Select "Image" mode first' }}</q-tooltip>
            </q-btn>
            <q-btn
              round
              unelevated
              icon="send"
              color="primary"
              size="sm"
              @click="onSend"
              :disable="!inputText.trim() || isBusy || isRecording"
            >
              <q-tooltip>Send Message</q-tooltip>
            </q-btn>
          </template>
        </q-input>
        <div v-if="selectedFiles.length" class="text-caption text-grey-7 q-mt-xs">
          {{ selectedFiles.length }} file(s) selected
          <span v-if="uploadedCount > 0"> * {{ uploadedCount }} uploaded</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, watch, nextTick, computed } from 'vue'
import { date, Dialog, Notify } from 'quasar'
import { useRouter } from 'vue-router'
import { useAuthStore } from 'stores/auth'
import { API_BASE_URL } from 'src/constants/api.constants'

export default {
  name: 'AgentMediaChatDialog',
  props: {
    modelValue: { type: Boolean, default: false },
    apiBase: { type: String, default: 'https://agentsdk.gorealla.ai' },
    erpUploadUrl: { type: String, default: `${API_BASE_URL}/gallery/upload` },
    erpAuthToken: { type: String, default: '' }
  },
  emits: ['update:modelValue', 'back', 'close'],
  setup (props, { emit }) {
    // Router
    const router = useRouter()
    
    // Auth Store
    const authStore = useAuthStore()
    
    // ========== STATE ==========
    const sessionId = ref(localStorage.getItem('agent_session_id_media') || null)
    const lastUserPayload = ref(null)

    // UI state
    const isOpen = ref(false)
    const isLoading = ref(false)
    const isUploading = ref(false)
    const isBusy = ref(false)
    const messages = ref([])
    const messagesContainer = ref(null)
    const inputText = ref('')

    // Speech-to-text states
    const isRecording = ref(false)
    const isTranscribing = ref(false)
    const mediaRecorder = ref(null)
    const audioChunks = ref([])
    const TRANSCRIBE_API = 'https://whisper.gorealla.ai'

    // Flow state
    const flowType = ref(null) // 'image'|'status'|'description' - initial user choice
    const mode = ref(null) // 'image'|'status'|'description'
    const uploadRequested = ref(false)
    const autoPickerFired = ref(false)
    const lastStep = ref(null)

    // Keywords
    const keywordsCsv = ref('')

    // Node selection
    const selectedNodeId = ref(null)
    const selectedNodeName = ref('')
    const pickedStatus = ref(null)
    const providedDescription = ref(null)

    // Table
    const tableSelection = ref([])
    const tableSearch = ref('')

    // Files
    const selectedFiles = ref([]) // [{id,file,previewUrl,status}]

    // ========== COMPUTED ==========
    const paperclipEnabled = computed(() => uploadRequested.value || mode.value === 'image' || flowType.value === 'image')
    
    const keywordsArray = computed(() => 
      keywordsCsv.value.split(',').map(k => k.trim()).filter(Boolean)
    )

    const uploadedCount = computed(() => 
      selectedFiles.value.filter(f => f.status === 'done').length
    )

    const uploadReadyStatus = computed(() => {
      return {
        lastStep: lastStep.value,
        hasNode: !!selectedNodeId.value,
        hasFiles: selectedFiles.value.length > 0,
        hasPending: selectedFiles.value.filter(f => f.status === 'pending').length,
        hasStatusOrDesc: !!(pickedStatus.value || providedDescription.value),
        isReady: lastStep.value === 'await_upload' && 
                 selectedNodeId.value && 
                 selectedFiles.value.some(f => f.status === 'pending')
      }
    })

    // ========== HELPERS ==========
    function getFilteredRows(ui) {
      const rows = rowsFromUi(ui)
      
      if (!tableSearch.value || !tableSearch.value.trim()) {
        return rows
      }
      
      const searchLower = tableSearch.value.toLowerCase().trim()
      return rows.filter(row => {
        return (
          (row.nodeName && row.nodeName.toLowerCase().includes(searchLower)) ||
          (row.breadcrumb && row.breadcrumb.toLowerCase().includes(searchLower)) ||
          (row.nodeType && row.nodeType.toLowerCase().includes(searchLower))
        )
      })
    }

    // ========== HELPERS ==========
    const toastColor = (t) => ({ 
      success: 'positive', 
      error: 'negative', 
      warning: 'warning', 
      info: 'info' 
    }[t] || 'info')

    const toastIcon = (t) => ({ 
      success: 'check_circle', 
      error: 'error', 
      warning: 'warning', 
      info: 'info' 
    }[t] || 'info')

    const formatTime = (ts) => date.formatDate(ts, 'HH:mm')

    function formatKey (key) {
      return key
        .replace(/([A-Z])/g, ' $1')
        .replace(/^./, str => str.toUpperCase())
        .replace('Rec Code', 'Record Code')
    }

    function formatValue (value) {
      if (value === null || value === undefined) return 'N/A'
      if (typeof value === 'string' && value.length > 200) {
        return value.substring(0, 200) + '...'
      }
      return String(value)
    }

    function getSummaryData (ui) {
      const data = ui?.data || {}
      // Preferred ordering
      const order = ['nodeName', 'status', 'description', 'breadcrumb', 'fileUrl', 'fileName', 'mediaRecCode']
      const result = {}
      
      order.forEach(key => {
        if (data[key] !== undefined) result[key] = data[key]
      })
      
      // Add remaining keys
      Object.keys(data).forEach(key => {
        if (!(key in result)) {
          result[key] = data[key]
        }
      })
      
      return result
    }

    function toChipOptions (ui) {
      const list = Array.isArray(ui?.data?.options) ? ui.data.options : []
      return list.map(o => ({ 
        label: o.label ?? String(o.value ?? o), 
        value: o.value ?? o.label ?? String(o) 
      }))
    }

    function columnsFromUi (ui) {
      const cols = ui?.columns?.length ? ui.columns : [
        { key: 'nodeName', label: 'Node' },
        { key: 'breadcrumb', label: 'Breadcrumb' },
        { key: 'status', label: 'Status' }
      ]
      return cols.map(c => ({ 
        name: c.key, 
        field: c.key, 
        label: c.label, 
        align: 'left', 
        sortable: false 
      }))
    }

    function rowsFromUi (ui) {
      const raw = (ui?.data?.rows || ui?.rows || ui?.data?.options || [])
      return raw.map(r => ({
        rowId: r.rowId ?? r.nodeId ?? r.id ?? r.recCode,
        nodeId: r.nodeId ?? r.rowId ?? r.id ?? r.recCode,
        nodeName: r.nodeName ?? r.name ?? '',
        breadcrumb: Array.isArray(r.treePath)
          ? r.treePath.map(p => p?.nodeName).filter(Boolean).join(' / ')
          : (r.breadcrumb ?? ''),
        status: r.status ?? '',
        icon: r.icon,
        iconColor: r.iconColor,
        nodeType: r.nodeType
      }))
    }

    function getFileStatusIcon (status) {
      return {
        pending: 'schedule',
        uploading: 'cloud_upload',
        done: 'check_circle',
        error: 'error'
      }[status] || 'attach_file'
    }

    function getFileStatusColor (status) {
      return {
        pending: 'grey',
        uploading: 'blue',
        done: 'positive',
        error: 'negative'
      }[status] || 'grey'
    }

    function getInputPlaceholder () {
      const lastAgent = [...messages.value].reverse().find(m => m.role === 'agent')
      
      if (lastAgent?.step === 'keywords_collect' || lastAgent?.step === 'keywords_refine') {
        return 'Enter keywords (e.g., LC4, Wing C, 7th floor)...'
      }
      if (lastAgent?.step === 'await_description') {
        return 'Enter description or type "skip"...'
      }
      if (lastAgent?.step === 'await_status') {
        return 'Select a status from the options above...'
      }
      
      return 'Type here...'
    }

    // ========== SESSION MANAGEMENT ==========
    async function ensureSession () {
      if (sessionId.value) return sessionId.value
      
      try {
        const r = await fetch(`https://agentsdk.gorealla.ai/api/agents/media/session`, {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/json',
            'erptoken': authStore.token || '',
            'baseUrl': props.erpUploadUrl.replace('/api/v1/gallery/upload', '/api/v1'),
            'userId': authStore.user?.id || ''
          },
          body: JSON.stringify({ agent: 'media' })
        })
        
        if (r?.ok) {
          const j = await r.json()
          sessionId.value = j.sessionId
        } else {
          throw new Error('Session creation failed')
        }
      } catch (e) {
        console.warn('Using fallback session ID:', e)
        sessionId.value = `session_${Date.now()}_${Math.random().toString(36).slice(2)}`
      }
      
      localStorage.setItem('agent_session_id_media', sessionId.value)
      return sessionId.value
    }

    // ========== AGENT COMMUNICATION ==========
    async function sendToAgent (text) {
      await ensureSession()
      lastUserPayload.value = text

      try {
        const r = await fetch(`https://agentsdk.gorealla.ai/api/agents/media`, {
          method: 'POST',
          headers: { 
            'Content-Type': 'application/json',
            'erptoken': authStore.token || '',
            'baseUrl': props.erpUploadUrl.replace('/api/v1/gallery/upload', '/api/v1'),
            'userId': authStore.user?.id || ''
          },
          body: JSON.stringify({ 
            sessionId: sessionId.value, 
            message: text 
          })
        })

        if (r.status === 429) {
          return { 
            text: '', 
            ui: [{ type: 'rate_limit' }], 
            step: 'rate_limited', 
            nextExpected: ['retry'] 
          }
        }

        if (!r.ok) {
          const e = await r.json().catch(() => ({}))
          throw new Error(e?.error?.message || `HTTP ${r.status}`)
        }

        return r.json()
      } catch (error) {
        console.error('Agent communication error:', error)
        throw error
      }
    }

    function pushUser (text) {
      messages.value.push({ 
        role: 'user', 
        text, 
        timestamp: new Date() 
      })
    }

    function pushAgentResponse (resp) {
      console.log('========================================')
      console.log('pushAgentResponse called with:', resp)
      console.log('Step:', resp.step)
      console.log('========================================')
      
      lastStep.value = resp.step || null

      // Clear or arm modes based on step
      if (resp.step === 'greeting') {
        flowType.value = null
        mode.value = null
        selectedNodeId.value = null
        pickedStatus.value = null
        providedDescription.value = null
        uploadRequested.value = false
        autoPickerFired.value = false
        keywordsCsv.value = ''
      }

      // Image flow: auto-open picker once
      if (resp.step === 'image_pick') {
        // Set flowType if not already set (for chip-based flow)
        if (!flowType.value) flowType.value = 'image'
        mode.value = 'image'
        uploadRequested.value = true
        if (!autoPickerFired.value) {
          autoPickerFired.value = true
          setTimeout(() => pickFiles(), 100)
        }
      }

      // Store message FIRST
      messages.value.push({
        role: 'agent',
        text: resp.text || '',
        ui: resp.ui || [],
        step: resp.step || null,
        nextExpected: resp.nextExpected || [],
        timestamp: new Date()
      })

      // CRITICAL: If agent says "await_upload", trigger upload IMMEDIATELY
      if (resp.step === 'await_upload') {
        console.log(' AWAIT_UPLOAD step detected - triggering upload IMMEDIATELY ')
        console.log('Current state check:')
        console.log('  - flowType:', flowType.value)
        console.log('  - mode:', mode.value)
        console.log('  - selectedNodeId:', selectedNodeId.value)
        console.log('  - selectedNodeName:', selectedNodeName.value)
        console.log('  - pickedStatus:', pickedStatus.value)
        console.log('  - providedDescription:', providedDescription.value)
        console.log('  - selectedFiles:', selectedFiles.value.length)
        console.log('  - pending files:', selectedFiles.value.filter(f => f.status === 'pending').length)
        
        // Enable upload mode if not already set
        if (!flowType.value) {
          flowType.value = 'image'
          console.log('  - Set flowType to image')
        }
        if (!mode.value) {
          mode.value = 'image'
          console.log('  - Set mode to image')
        }
        uploadRequested.value = true
        
        // Trigger upload with minimal delay
        setTimeout(() => {
          console.log('[Timer] Calling checkAndUpload from await_upload handler (100ms)...')
          checkAndUpload()
        }, 100)
      }

      // Honor explicit file.request with openPicker
      const req = (resp.ui || []).find(u => u.type === 'file.request' && u.data?.openPicker)
      if (req && !autoPickerFired.value) {
        autoPickerFired.value = true
        setTimeout(() => pickFiles(), 100)
      }
      
      // Scroll to bottom after message is added
      scrollToBottom()
    }

    // ========== USER ACTIONS ==========
    async function onSend () {
      const t = inputText.value.trim()
      if (!t || isBusy.value) return

      const lastAgent = [...messages.value].reverse().find(m => m.role === 'agent')

      // Handle skip
      if (t.toLowerCase() === 'skip' && lastAgent?.step === 'await_description') {
        providedDescription.value = null
        inputText.value = ''
        pushUser('Skip')
        isLoading.value = true
        isBusy.value = true
        
        try {
          const resp = await sendToAgent('skip')
          pushAgentResponse(resp)

          // Check if we should upload after skipping description
          if ((mode.value === 'image' || flowType.value === 'image') && selectedNodeId.value && pickedStatus.value) {
            await nextTick()
            setTimeout(() => checkAndUpload(), 300)
          }

        } catch (e) {
          messages.value.push({ 
            role: 'agent', 
            ui: [{ type: 'error', title: 'Error', data: { message: e.message } }], 
            timestamp: new Date() 
          })
        } finally {
          isLoading.value = false
          isBusy.value = false
          saveHistory()
          scrollToBottom()
        }
        return
      }

      // Keyword collection/refinement
      if (lastAgent?.step === 'keywords_collect' || lastAgent?.step === 'keywords_refine') {
        const keywords = t.split(/[,\s]+/).map(k => k.trim()).filter(Boolean)
        
        // Check for keyword operations
        if (keywords[0] === 'add' || keywords[0] === 'remove') {
          const operation = keywords.shift()
          const value = keywords.join(' ')
          handleKeywordOperation(operation, value)
          inputText.value = ''
          return
        }
        
        // Set or append keywords
        if (keywordsCsv.value) {
          const existing = keywordsCsv.value.split(',').map(k => k.trim()).filter(Boolean)
          keywords.forEach(kw => {
            if (!existing.includes(kw)) existing.push(kw)
          })
          keywordsCsv.value = existing.join(', ')
        } else {
          keywordsCsv.value = keywords.join(', ')
        }
      }

      // Await description
      if (lastAgent?.step === 'await_description') {
        providedDescription.value = t
        console.log('Description provided:', t)
      }

      inputText.value = ''
      pushUser(t)
      isLoading.value = true
      isBusy.value = true

      try {
        const resp = await sendToAgent(t)
        pushAgentResponse(resp)

        // Check if we should upload after description
        if (lastAgent?.step === 'await_description' && (mode.value === 'image' || flowType.value === 'image')) {
          await nextTick()
          setTimeout(() => checkAndUpload(), 300)
        }

      } catch (e) {
        messages.value.push({ 
          role: 'agent', 
          ui: [{ type: 'error', title: 'Error', data: { message: e.message } }], 
          timestamp: new Date() 
        })
      } finally {
        isLoading.value = false
        isBusy.value = false
        saveHistory()
        scrollToBottom()
      }
    }

    async function retryLast () {
      if (!lastUserPayload.value) return
      
      pushUser(String(lastUserPayload.value))
      isLoading.value = true
      isBusy.value = true

      try {
        const resp = await sendToAgent(String(lastUserPayload.value))
        pushAgentResponse(resp)
      } catch (e) {
        messages.value.push({ 
          role: 'agent', 
          ui: [{ type: 'error', title: 'Error', data: { message: e.message } }], 
          timestamp: new Date() 
        })
      } finally {
        isLoading.value = false
        isBusy.value = false
        saveHistory()
        scrollToBottom()
      }
    }

    async function sendChip (opt) {
      if (isBusy.value) return

      // Handle close action
      if (opt.value === 'close') {
        confirmClose()
        return
      }

      // Track status chip if asked
      const lastAgent = [...messages.value].reverse().find(m => m.role === 'agent')
      const askedStatus = lastAgent?.step === 'await_status'
      if (askedStatus && opt?.value) {
        pickedStatus.value = opt.value
        console.log('Status picked:', opt.value)
      }

      // Handle initial flow selection
      if (['image', 'status', 'description'].includes(opt.value) && lastAgent?.step === 'greeting') {
        flowType.value = opt.value
        mode.value = opt.value
        console.log('Flow type set to:', opt.value)
      }

      // Handle flow restart (when user picks image/status/description from done step)
      if (['image', 'status', 'description'].includes(opt.value) && (lastAgent?.step === 'done' || lastAgent?.step === 'finalized')) {
        // Reset state for new flow
        flowType.value = opt.value
        mode.value = opt.value
        selectedNodeId.value = null
        selectedNodeName.value = ''
        pickedStatus.value = null
        providedDescription.value = null
        keywordsCsv.value = ''
        
        selectedFiles.value.forEach(f => {
          if (f.previewUrl) URL.revokeObjectURL(f.previewUrl)
        })
        selectedFiles.value = []
        
        console.log('Flow restarted with type:', opt.value)
      }

      pushUser(opt.label)
      isLoading.value = true
      isBusy.value = true

      try {
        const resp = await sendToAgent(String(opt.value))
        pushAgentResponse(resp)

        // Check if we should trigger upload after status selection
        if (askedStatus && opt?.value && (flowType.value === 'image' || mode.value === 'image')) {
          await nextTick()
          setTimeout(() => checkAndUpload(), 300)
        }

      } catch (e) {
        messages.value.push({ 
          role: 'agent', 
          ui: [{ type: 'error', title: 'Error', data: { message: e.message } }], 
          timestamp: new Date() 
        })
      } finally {
        isLoading.value = false
        isBusy.value = false
        saveHistory()
        scrollToBottom()
      }
    }

    function selectNodeCard (row) {
      // Toggle selection - if already selected, keep it; otherwise select new one
      if (tableSelection.value.length && tableSelection.value[0].rowId === row.rowId) {
        // Already selected, do nothing or could deselect if desired
        return
      }
      tableSelection.value = [row]
    }

    async function submitNodeSelection (ui) {
      if (!tableSelection.value.length) return
      
      const row = tableSelection.value[0]
      selectedNodeId.value = row.nodeId || row.rowId
      selectedNodeName.value = row.nodeName || ''
      
      pushUser(`Selected node: ${selectedNodeName.value || selectedNodeId.value}`)
      
      const payload = { 
        ui_event: { 
          type: 'table.select/submit', 
          id: ui.id || 'select_node', 
          selectedRowId: row.rowId 
        } 
      }

      isLoading.value = true
      isBusy.value = true

      try {
        const resp = await sendToAgent(JSON.stringify(payload))
        pushAgentResponse(resp)
      } catch (e) {
        messages.value.push({ 
          role: 'agent', 
          ui: [{ type: 'error', title: 'Error', data: { message: e.message } }], 
          timestamp: new Date() 
        })
      } finally {
        isLoading.value = false
        isBusy.value = false
        saveHistory()
        scrollToBottom()
      }
    }

    // ========== KEYWORD MANAGEMENT ==========
    function handleKeywordOperation (operation, value) {
      const keywords = keywordsCsv.value.split(',').map(k => k.trim()).filter(Boolean)

      if (operation === 'add') {
        if (value && !keywords.includes(value)) {
          keywords.push(value)
          pushUser(`Add keyword: ${value}`)
        }
      } else if (operation === 'remove') {
        const idx = keywords.indexOf(value)
        if (idx > -1) {
          keywords.splice(idx, 1)
          pushUser(`Remove keyword: ${value}`)
        }
      }

      keywordsCsv.value = keywords.join(', ')

      // Send updated keywords to agent
      const payload = {
        ui_event: {
          type: `keywords.${operation}`,
          value: value,
          keywords: keywordsCsv.value
        }
      }

      isLoading.value = true
      isBusy.value = true

      sendToAgent(JSON.stringify(payload))
        .then(resp => pushAgentResponse(resp))
        .catch(e => {
          messages.value.push({
            role: 'agent',
            ui: [{ type: 'error', title: 'Error', data: { message: e.message } }],
            timestamp: new Date()
          })
        })
        .finally(() => {
          isLoading.value = false
          isBusy.value = false
          saveHistory()
          scrollToBottom()
        })
    }

    function removeKeyword (keyword) {
      handleKeywordOperation('remove', keyword)
    }

    function clearKeywords () {
      keywordsCsv.value = ''
      pushUser('Clear all keywords')
      
      const payload = {
        ui_event: {
          type: 'keywords.clear',
          keywords: ''
        }
      }

      isLoading.value = true
      isBusy.value = true

      sendToAgent(JSON.stringify(payload))
        .then(resp => pushAgentResponse(resp))
        .catch(e => {
          messages.value.push({
            role: 'agent',
            ui: [{ type: 'error', title: 'Error', data: { message: e.message } }],
            timestamp: new Date()
          })
        })
        .finally(() => {
          isLoading.value = false
          isBusy.value = false
          saveHistory()
          scrollToBottom()
        })
    }

    // ========== FILE HANDLING ==========
    function pickFiles () {
      console.log('pickFiles called, paperclipEnabled:', paperclipEnabled.value)
      
      if (!paperclipEnabled.value) {
        Notify.create({ 
          type: 'info', 
          message: 'Choose "Image" mode first.', 
          position: 'top', 
          timeout: 1200 
        })
        return
      }

      try {
        // Always create a fresh input element
        const input = document.createElement('input')
        input.type = 'file'
        input.accept = 'image/*'
        input.multiple = true
        
        // Make it invisible but functional
        input.style.position = 'fixed'
        input.style.top = '-100px'
        input.style.left = '-100px'
        input.style.width = '1px'
        input.style.height = '1px'
        input.style.opacity = '0'
        
        // Handle file selection
        input.addEventListener('change', (event) => {
          console.log('Files selected via input.change')
          onFilesChosen(event)
          
          // Cleanup after a delay
          setTimeout(() => {
            if (document.body.contains(input)) {
              document.body.removeChild(input)
            }
          }, 1000)
        })
        
        // Cleanup if user cancels (some browsers support this)
        input.addEventListener('cancel', () => {
          console.log('File selection cancelled')
          setTimeout(() => {
            if (document.body.contains(input)) {
              document.body.removeChild(input)
            }
          }, 100)
        })
        
        // Add to DOM
        document.body.appendChild(input)
        
        console.log('Input element created and added to DOM')
        
        // Trigger click after a tiny delay to ensure DOM is ready
        setTimeout(() => {
          console.log('Triggering input.click()')
          input.click()
        }, 50)
        
      } catch (error) {
        console.error('Failed to create file picker:', error)
        Notify.create({ 
          type: 'negative', 
          message: 'Could not open file picker: ' + error.message, 
          position: 'top',
          timeout: 3000
        })
      }
    }

    function handleFileRequestClick () {
      console.log('File request banner clicked')
      
      // Ensure we're in the right mode
      if (!paperclipEnabled.value) {
        uploadRequested.value = true
        mode.value = 'image'
        flowType.value = 'image'
      }
      
      // Small delay to ensure state is updated
      setTimeout(() => {
        pickFiles()
      }, 10)
    }

    function onFilesChosen (e) {
      console.log('=== onFilesChosen called ===')
      console.log('Event:', e)
      console.log('Target:', e?.target)
      console.log('Files:', e?.target?.files)
      
      const files = Array.from(e?.target?.files || [])
      
      console.log('Files array length:', files.length)
      
      if (!files.length) {
        console.warn('No files selected')
        Notify.create({
          type: 'info',
          message: 'No files were selected',
          position: 'top',
          timeout: 1500
        })
        return
      }

      const prepared = files.slice(0, 20).map((f, idx) => {
        console.log(`Processing file ${idx + 1}:`, f.name, f.type, f.size)
        return {
          id: `${Date.now()}_${idx}_${Math.random().toString(36).slice(2)}`,
          file: f,
          previewUrl: URL.createObjectURL(f),
          status: 'pending'
        }
      })

      selectedFiles.value.push(...prepared)
      uploadRequested.value = true
      
      console.log('Total selected files now:', selectedFiles.value.length)
      
      pushUser(`Selected ${prepared.length} image(s)`)

      // Notify agent that files are selected
      const payload = {
        ui_event: {
          type: 'files.selected',
          count: selectedFiles.value.length
        }
      }

      console.log('Sending payload to agent:', payload)
      
      sendToAgent(JSON.stringify(payload))
        .then((resp) => {
          console.log('Agent notified successfully, response:', resp)
          pushAgentResponse(resp)
        })
        .catch((err) => console.error('Failed to notify agent:', err))
    }

    // function uploadHeaders () {
    //   const h = {}
    //   if (props.erpAuthToken) {
    //     h['Authorization'] = `Bearer ${props.erpAuthToken}`
    //   }
    //   return h
    // }

    // Check and trigger upload
    function checkAndUpload () {
      console.log('========================================')
      console.log('[Debug] checkAndUpload called')
      console.log('========================================')
      console.log('State snapshot:')
      console.log('  flowType:', flowType.value)
      console.log('  mode:', mode.value)
      console.log('  lastStep:', lastStep.value)
      console.log('  selectedNodeId:', selectedNodeId.value)
      console.log('  selectedNodeName:', selectedNodeName.value)
      console.log('  pickedStatus:', pickedStatus.value)
      console.log('  providedDescription:', providedDescription.value)
      console.log('  selectedFiles.length:', selectedFiles.value.length)
      console.log('  isUploading:', isUploading.value)
      console.log('  isBusy:', isBusy.value)
      
      // CRITICAL FIX: Check if agent is in await_upload step
      // This means agent has confirmed we're ready to upload
      if (lastStep.value === 'await_upload') {
        console.log('[OK] Agent is in await_upload step - forcing upload')
        
        // Must have a node selected
        if (!selectedNodeId.value) {
          console.log('[X] No node selected, cannot upload')
          return
        }
        
        // Must have files selected
        if (!selectedFiles.value.length) {
          console.log('[X] No files selected, cannot upload')
          return
        }
        
        // Check if there are files to upload
        const pendingFiles = selectedFiles.value.filter(f => f.status === 'pending')
        if (!pendingFiles.length) {
          console.log('[X] No pending files to upload')
          return
        }
        
        console.log(' ALL CHECKS PASSED (await_upload mode) - STARTING UPLOAD')
        uploadAll()
        return
      }
      
      // Original flowType-based check (for chip-based flow)
      // Must be in image flow
      if (flowType.value !== 'image' && mode.value !== 'image') {
        console.log('[X] Not in image flow, skipping upload (flowType:', flowType.value, ', mode:', mode.value, ')')
        return
      }
      console.log('[OK] Flow type check passed')

      // Must have a node selected
      if (!selectedNodeId.value) {
        console.log('[X] No node selected, skipping upload')
        return
      }
      console.log('[OK] Node check passed')

      // Must have files selected
      if (!selectedFiles.value.length) {
        console.log('[X] No files selected, skipping upload')
        return
      }
      console.log('[OK] Files check passed')

      // Must have either status OR description (or both)
      const hasStatus = pickedStatus.value && pickedStatus.value !== null && pickedStatus.value !== ''
      const hasDescription = typeof providedDescription.value === 'string' && providedDescription.value.length > 0
      
      console.log('Status/Description check:')
      console.log('  hasStatus:', hasStatus, '(value:', pickedStatus.value, ')')
      console.log('  hasDescription:', hasDescription, '(value:', providedDescription.value, ')')

      if (!hasStatus && !hasDescription) {
        console.log('[X] No status or description provided yet, skipping upload')
        return
      }
      console.log('[OK] Status/Description check passed')

      // Check if there are files to upload
      const pendingFiles = selectedFiles.value.filter(f => f.status === 'pending')
      const hasFilesToUpload = pendingFiles.length > 0
      
      console.log('Pending files check:')
      console.log('  Total files:', selectedFiles.value.length)
      console.log('  Pending files:', pendingFiles.length)
      console.log('  hasFilesToUpload:', hasFilesToUpload)

      if (!hasFilesToUpload) {
        console.log('[X] No pending files to upload')
        return
      }
      console.log('[OK] Pending files check passed')

      console.log('========================================')
      console.log(' ALL CHECKS PASSED - STARTING UPLOAD')
      console.log('========================================')
      
      uploadAll()
    }

    // Force upload (for debug button)
    function forceUpload () {
      console.log(' Force upload triggered manually')
      uploadAll()
    }

    async function uploadAll () {
      console.log('========================================')
      console.log(' uploadAll called')
      console.log('========================================')
      
      if (isUploading.value) {
        console.log('[!] Upload already in progress (isUploading=true), skipping')
        return
      }

      console.log('Setting upload flags...')
      isUploading.value = true
      isBusy.value = true
      console.log('Upload flags set: isUploading=true, isBusy=true')

      const uploadResults = []
      let successCount = 0

      try {
        const filesToUpload = selectedFiles.value.filter(f => f.status === 'pending')
        console.log(`Found ${filesToUpload.length} files to upload out of ${selectedFiles.value.length} total`)

        for (let i = 0; i < selectedFiles.value.length; i++) {
          const item = selectedFiles.value[i]
          
          if (item.status !== 'pending') {
            console.log(`[${i+1}/${selectedFiles.value.length}] Skipping file "${item.file.name}" - status: ${item.status}`)
            continue
          }

          console.log(`[${i+1}/${selectedFiles.value.length}] ========================================`)
          console.log(` Uploading file: "${item.file.name}"`)
          console.log(`   Size: ${(item.file.size / 1024).toFixed(2)} KB`)
          console.log(`   Type: ${item.file.type}`)
          console.log('========================================')
          
          item.status = 'uploading'

          try {
            const fd = new FormData()
            fd.append('file', item.file)
            fd.append('nodeId', String(selectedNodeId.value))
            fd.append('mediaCategory', 'Progress')
            fd.append('isPublic', 'true')
            fd.append('sortOrder', '0')
            fd.append('caption', 'Image with annotations')
            fd.append('metadata', JSON.stringify({ 
              captureSource: 'ChatUpload', 
              pinCount: 0, 
              shapeCount: 0, 
              noteCount: 0 
            }))

            console.log('FormData prepared:')
            console.log('  file:', item.file.name)
            console.log('  nodeId:', selectedNodeId.value)
            console.log('  mediaCategory: Progress')
            console.log('  uploading to:', props.erpUploadUrl)

            const uploadStartTime = Date.now()
            console.log('Sending POST request...')
            
            const r = await fetch(props.erpUploadUrl, { 
              method: 'POST', 
              headers: {
                "Authorization": `Bearer ${authStore.token}`
              }, 
              body: fd 
            })

            const uploadDuration = Date.now() - uploadStartTime
            console.log(`Upload request completed in ${uploadDuration}ms`)
            console.log('Response status:', r.status, r.statusText)

            if (!r.ok) {
              const errorText = await r.text().catch(() => 'No error text')
              console.error('Upload failed - Response:', errorText)
              throw new Error(`Upload failed: HTTP ${r.status} - ${errorText}`)
            }

            const j = await r.json()
            console.log('[OK] Upload successful! Response:', j)
            
            item.status = 'done'
            successCount++
            console.log(`File "${item.file.name}" marked as done`)

            const d = j?.data || {}
            uploadResults.push({
              success: true,
              fileName: item.file.name,
              nodeId: d.nodeId || selectedNodeId.value,
              nodeName: d.nodeName || selectedNodeName.value,
              mediaRecCode: d.recCode,
              fileUrl: d.fileUrl
            })

            // Try to inform agent (non-blocking)
            try {
              const eventPayload = {
                ui_event: {
                  type: 'file.upload/success',
                  result: {
                    nodeId: d.nodeId || selectedNodeId.value,
                    nodeName: d.nodeName || selectedNodeName.value,
                    mediaRecCode: d.recCode,
                    fileUrl: d.fileUrl,
                    fileName: d.fileName || d.originalFileName,
                    mediaCategory: d.mediaCategory,
                    caption: d.caption,
                    isPublic: d.isPublic,
                    sortOrder: d.sortOrder,
                    metadata: d.metadata || {},
                    // Include status/description that were set
                    appliedStatus: pickedStatus.value || null,
                    appliedDescription: providedDescription.value || null
                  }
                }
              }

              console.log('Sending file.upload/success event to agent:', eventPayload)
              const agentResp = await sendToAgent(JSON.stringify(eventPayload))
              console.log('Agent finalize response:', agentResp)
              
              // Only push agent response if it's successful
              if (agentResp.step === 'done' || agentResp.step === 'finalized') {
                pushAgentResponse(agentResp)
              } else {
                console.warn('Agent did not return success step:', agentResp.step)
              }
            } catch (agentErr) {
              console.error('Agent finalization failed (continuing anyway):', agentErr)
            }

          } catch (err) {
            item.status = 'error'
            console.error('[X] Upload error for file:', item.file.name, err)
            uploadResults.push({
              success: false,
              fileName: item.file.name,
              error: err.message
            })
            Notify.create({ 
              type: 'negative', 
              message: `Failed to upload ${item.file.name}: ${err.message}`, 
              position: 'top',
              timeout: 3000
            })
          }
        }

        const errorCount = selectedFiles.value.filter(f => f.status === 'error').length
        
        console.log('========================================')
        console.log(' Upload Summary:')
        console.log(`   [OK] Success: ${successCount}`)
        console.log(`   [X] Failed: ${errorCount}`)
        console.log(`    Total: ${selectedFiles.value.length}`)
        console.log('========================================')
        
        // ALWAYS show success if at least one file uploaded
        if (successCount > 0) {
          // Show success notification
          Notify.create({
            type: 'positive',
            message: `${successCount} image(s) uploaded successfully!`,
            position: 'top',
            timeout: 3000
          })

          // ALWAYS add success message to chat (even if agent didn't respond properly)
          const successMessage = {
            role: 'agent',
            text: '',
            ui: [
              {
                type: 'toast',
                data: {
                  type: 'success',
                  message: `âœ“ ${successCount} image${successCount > 1 ? 's' : ''} uploaded to ${selectedNodeName.value || 'node'}`
                }
              },
              {
                type: 'summary',
                title: 'Upload Complete',
                data: {
                  nodeName: selectedNodeName.value || selectedNodeId.value,
                  status: pickedStatus.value || 'Not changed',
                  description: providedDescription.value ? 
                    (providedDescription.value.length > 100 ? 
                      providedDescription.value.substring(0, 100) + '...' : 
                      providedDescription.value) : 
                    'Not provided',
                  filesUploaded: successCount,
                  ...(uploadResults[0]?.mediaRecCode && { mediaRecCode: uploadResults[0].mediaRecCode }),
                  ...(uploadResults[0]?.fileUrl && { fileUrl: uploadResults[0].fileUrl })
                }
              },
              {
                type: 'chips',
                title: 'What would you like to do next?',
                data: {
                  options: [
                    { label: 'Upload Another Image', value: 'image' },
                    { label: 'Update Another Node', value: 'status' },
                    { label: 'Done', value: 'close' }
                  ]
                }
              }
            ],
            step: 'done',
            nextExpected: ['image', 'status', 'description', 'close'],
            timestamp: new Date()
          }

          messages.value.push(successMessage)
          saveHistory()
          scrollToBottom()
          
          console.log('[OK] Success message added to chat')
        }

      } finally {
        isUploading.value = false
        isBusy.value = false
        console.log('Upload flags reset: isUploading=false, isBusy=false')
        console.log('========================================')
      }
    }

    // ========== WATCHERS ==========
    
    // Watch uploadReadyStatus for debugging
    watch(uploadReadyStatus, (status) => {
      console.log(' Upload Ready Status:', status)
      if (status.isReady) {
        console.log(' ALL CONDITIONS MET - SHOULD UPLOAD NOW ')
      }
    }, { deep: true, immediate: true })

    // Watch for lastStep = await_upload specifically
    watch(lastStep, (newStep, oldStep) => {
      console.log('========================================')
      console.log('lastStep watcher fired')
      console.log('Old step:', oldStep, '-> New step:', newStep)
      console.log('========================================')
      
      if (newStep === 'await_upload') {
        console.log(' DETECTED await_upload IN WATCHER ')
        
        // Force enable upload mode
        if (!flowType.value) flowType.value = 'image'
        if (!mode.value) mode.value = 'image'
        uploadRequested.value = true
        
        // Log current state
        console.log('State check:')
        console.log('  selectedNodeId:', selectedNodeId.value)
        console.log('  selectedFiles:', selectedFiles.value.length)
        console.log('  pending files:', selectedFiles.value.filter(f => f.status === 'pending').length)
        
        // Multiple attempts to trigger upload
        setTimeout(() => {
          console.log('Attempt 1: Calling checkAndUpload (100ms delay)')
          checkAndUpload()
        }, 100)
        
        setTimeout(() => {
          console.log('Attempt 2: Calling checkAndUpload (300ms delay)')
          checkAndUpload()
        }, 300)
        
        setTimeout(() => {
          console.log('Attempt 3: Calling checkAndUpload (500ms delay)')
          checkAndUpload()
        }, 500)
      }
    })

    // Watch for the combination of await_upload + files
    watch([lastStep, () => selectedFiles.value.length], ([step, filesCount]) => {
      console.log('Combined watcher: step=', step, ', filesCount=', filesCount)
      
      if (step === 'await_upload' && filesCount > 0) {
        const pending = selectedFiles.value.filter(f => f.status === 'pending').length
        console.log(' await_upload + files present. Pending:', pending)
        
        if (pending > 0) {
          setTimeout(() => {
            console.log(' Triggering upload from combined watcher')
            checkAndUpload()
          }, 200)
        }
      }
    }, { deep: true })

    // Auto-upload watcher - UPDATED
    watch([
      flowType,
      selectedNodeId, 
      pickedStatus, 
      providedDescription, 
      () => selectedFiles.value.length,
      lastStep  // ADD THIS
    ], () => {
      console.log('Auto-upload watcher triggered')
      console.log('  flowType:', flowType.value)
      console.log('  lastStep:', lastStep.value)
      console.log('  selectedNodeId:', selectedNodeId.value)
      console.log('  selectedFiles:', selectedFiles.value.length)
      
      // If we're in await_upload, try to upload
      if (lastStep.value === 'await_upload') {
        console.log('Auto-upload watcher sees await_upload - triggering')
        setTimeout(() => {
          checkAndUpload()
        }, 100)
      }
      
      // Original logic
      setTimeout(() => {
        checkAndUpload()
      }, 100)
    }, { deep: true })

    // ========== LIFECYCLE ==========
    async function openAndGreet () {
      await ensureSession()
      isLoading.value = true
      isBusy.value = true

      try {
        const resp = await sendToAgent(JSON.stringify({ 
          ui_event: { type: 'page.open' } 
        }))
        pushAgentResponse(resp)
      } catch (e) {
        messages.value.push({ 
          role: 'agent', 
          ui: [{ type: 'error', title: 'Error', data: { message: e.message } }], 
          timestamp: new Date() 
        })
      } finally {
        isLoading.value = false
        isBusy.value = false
        saveHistory()
        scrollToBottom()
      }
    }

    async function scrollToBottom () {
      await nextTick()
      const el = messagesContainer.value?.$el || messagesContainer.value
      if (el) el.scrollTop = el.scrollHeight
    }

    function saveHistory () {
      try {
        sessionStorage.setItem('agent_chat_messages_media', JSON.stringify(messages.value))
      } catch (e) {
        console.warn('Failed to save history:', e)
      }
    }

    function loadHistory () {
      try {
        const saved = sessionStorage.getItem('agent_chat_messages_media')
        if (saved) messages.value = JSON.parse(saved)
      } catch (e) {
        console.warn('Failed to load history:', e)
      }
    }

    function resetChat () {
      Dialog.create({
        title: 'Reset Chat',
        message: 'Start a new conversation? This will clear the current chat.',
        cancel: true,
        persistent: true,
        ok: { label: 'Reset', color: 'primary', flat: true }
      }).onOk(() => {
        messages.value = []
        flowType.value = null
        mode.value = null
        uploadRequested.value = false
        autoPickerFired.value = false
        lastStep.value = null
        selectedNodeId.value = null
        selectedNodeName.value = ''
        pickedStatus.value = null
        providedDescription.value = null
        inputText.value = ''
        keywordsCsv.value = ''
        
        selectedFiles.value.forEach(f => {
          if (f.previewUrl) URL.revokeObjectURL(f.previewUrl)
        })
        selectedFiles.value = []
        
        saveHistory()
        openAndGreet()
      })
    }

    async function navigateToUploadedNode () {
      if (!selectedNodeId.value) {
        Notify.create({
          type: 'warning',
          message: 'No node selected',
          position: 'top'
        })
        return
      }

      try {
        // Get node details to find project
        const nodeResponse = await fetch(`${API_BASE_URL}/projects/nodes/${selectedNodeId.value}`, {
          headers: { 'Authorization': `Bearer ${authStore.token}` }
        })
        
        if (!nodeResponse.ok) {
          throw new Error('Failed to fetch node details')
        }
        
        const nodeData = await nodeResponse.json()
        
        // Parse tree path to find project
        const treePath = JSON.parse(nodeData.data.treePath || '[]')
        const projectNode = treePath.find(node => node.parentNodeId === null)
        
        if (!projectNode) {
          throw new Error('Project not found')
        }
        
        const projectId = projectNode.recCode
        
        // Navigate to column view with node
        await router.push({
          path: '/menu/projects/column-view',
          query: {
            project: projectId,
            node: selectedNodeId.value,
            tab: 'gallery'
          }
        })
        
        Notify.create({
          type: 'positive',
          message: `Navigating to ${selectedNodeName.value || 'node'}`,
          position: 'top'
        })
        
        // Close the dialog
        emit('close')
        
      } catch (error) {
        console.error('Navigation error:', error)
        Notify.create({
          type: 'negative',
          message: `Failed to navigate: ${error.message}`,
          position: 'top'
        })
      }
    }

    // ========== SPEECH-TO-TEXT ==========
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

    function confirmClose () {
      // Clean up recording if active
      if (isRecording.value) {
        stopRecording()
      }
      
      Dialog.create({
        title: 'Close Chat',
        message: 'Close and discard this conversation?',
        cancel: true,
        persistent: true,
        ok: { label: 'Close & Reset', color: 'negative', flat: true }
      }).onOk(() => {
        messages.value = []
        sessionId.value = null
        sessionStorage.removeItem('agent_chat_messages_media')
        localStorage.removeItem('agent_session_id_media')
        
        selectedFiles.value.forEach(f => {
          if (f.previewUrl) URL.revokeObjectURL(f.previewUrl)
        })
        selectedFiles.value = []
        
        // Reset all state
        flowType.value = null
        mode.value = null
        selectedNodeId.value = null
        selectedNodeName.value = ''
        pickedStatus.value = null
        providedDescription.value = null
        uploadRequested.value = false
        
        emit('close')
      })
    }

    function handleBack() {
      confirmClose()
    }

    watch(() => props.modelValue, async (open) => {
      isOpen.value = open
      if (open) {
        loadHistory()
        if (messages.value.length === 0) {
          await openAndGreet()
        }
        await scrollToBottom()
      }
    }, { immediate: true })

    watch(isOpen, (open) => emit('update:modelValue', open))

    watch(messages, () => {
      scrollToBottom()
      saveHistory()
    }, { deep: true })

    // ========== RETURN ==========
    return {
      // State
      isOpen,
      isLoading,
      isUploading,
      isBusy,
      isRecording,
      isTranscribing,
      messages,
      messagesContainer,
      inputText,
      tableSelection,
      tableSearch,
      flowType,
      mode,
      uploadRequested,
      selectedNodeId,
      selectedNodeName,
      pickedStatus,
      providedDescription,
      selectedFiles,
      keywordsCsv,
      lastStep,

      // Actions
      onSend,
      retryLast,
      sendChip,
      submitNodeSelection,
      selectNodeCard,
      pickFiles,
      handleFileRequestClick,
      onFilesChosen,
      resetChat,
      confirmClose,
      handleBack,
      toggleRecording,
      removeKeyword,
      clearKeywords,
      forceUpload,
      navigateToUploadedNode,

      // Utils & computed
      toChipOptions,
      rowsFromUi,
      columnsFromUi,
      toastColor,
      toastIcon,
      formatTime,
      formatKey,
      formatValue,
      getSummaryData,
      getFileStatusIcon,
      getFileStatusColor,
      getInputPlaceholder,
      paperclipEnabled,
      keywordsArray,
      uploadedCount,
      uploadReadyStatus,
      getFilteredRows
    }
  }
}
</script>

<style lang="scss" scoped>
// Drawer entrance animation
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

/* Modern Gradient Header */
.agent-chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px;
  background: linear-gradient(135deg, #84D65A 0%, #5FB836 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(132, 214, 90, 0.3);
  position: relative;
  flex-shrink: 0;
  min-height: 56px;
  gap: 8px;
  
  &::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    height: 4px;
    background: linear-gradient(90deg, rgba(255,255,255,0.3) 0%, rgba(255,255,255,0.1) 100%);
  }
}

.header-left {
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
  overflow: hidden;
}

.header-icon-wrapper {
  position: relative;
  flex-shrink: 0;
}

.header-icon {
  background: rgba(255, 255, 255, 0.25);
  backdrop-filter: blur(10px);
  border-radius: 10px;
  padding: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.status-indicator {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 8px;
  height: 8px;
  background: #4ade80;
  border-radius: 50%;
  border: 2px solid white;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
}

.header-text {
  min-width: 0;
  overflow: hidden;
  
  .header-title {
    font-size: 15px;
    font-weight: 700;
    margin-bottom: 2px;
    letter-spacing: 0.3px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
  
  .header-subtitle {
    font-size: 11px;
    opacity: 0.95;
    font-weight: 400;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

.header-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

.header-btn {
  transition: all 0.2s ease;
  
  &:hover {
    background: rgba(255, 255, 255, 0.2);
    transform: scale(1.05);
  }
  
  &:active {
    transform: scale(0.95);
  }
}

/* Messages Area */
.agent-chat-messages {
  flex: 1;
  background: linear-gradient(to bottom, #f8f9fa 0%, #ffffff 100%);
  padding: 16px 12px;
  width: 100%;
  max-width: 100%;
  overflow-x: hidden;
  overflow-y: auto;
}

/* Welcome Section */
.welcome-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 40px 16px;
  height: 100%;
  max-width: 100%;
}

.welcome-icon {
  margin-bottom: 16px;
  animation: wave 2.5s ease-in-out infinite;
}

@keyframes wave {
  0%, 100% {
    transform: rotate(0deg);
  }
  10%, 30%, 50%, 70% {
    transform: rotate(-10deg);
  }
  20%, 40%, 60% {
    transform: rotate(10deg);
  }
  80% {
    transform: rotate(0deg);
  }
}

.welcome-title {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 10px;
  background: linear-gradient(135deg, #84D65A 0%, #5FB836 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.welcome-description {
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 20px;
  max-width: 100%;
  line-height: 1.6;
  font-weight: 400;
  padding: 0 8px;
}

.welcome-examples {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
  max-width: 100%;
  padding: 0 8px;
}

.example-chip {
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  padding: 10px 12px;
  border-radius: 10px;
  border: 2px solid #e5e7eb;
  font-size: 12px;
  color: #374151;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  
  &:hover {
    border-color: #84D65A;
    background: #f3f4f6;
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(132, 214, 90, 0.2);
  }
}

.example-chip {
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  padding: 12px 16px;
  border-radius: 12px;
  border: 2px solid #e5e7eb;
  font-size: 12px;
  color: #374151;
  cursor: pointer;
  transition: all 0.2s ease;
  
  &:hover {
    border-color: #84D65A;
    background: #f3f4f6;
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(132, 214, 90, 0.2);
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
    margin-bottom: 6px;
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

.info-message {
  color: #374151;
  font-size: 14px;
  line-height: 1.6;
  padding: 4px 0;
  word-wrap: break-word;
  overflow-wrap: break-word;
}

.success-toast-compact {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  background: #f0f9eb;
  border: 2px solid #84D65A;
  border-radius: 8px;
  max-width: fit-content;
  box-shadow: 0 2px 6px rgba(132, 214, 90, 0.15);
  
  .success-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 28px;
    height: 28px;
    background: #84D65A;
    border-radius: 50%;
    flex-shrink: 0;
    
    .q-icon {
      color: white;
    }
  }
  
  .success-content {
    flex: 1;
    min-width: 0;
  }
  
  .success-text {
    font-size: 14px;
    font-weight: 500;
    color: #2d5016;
    word-wrap: break-word;
    overflow-wrap: break-word;
  }
}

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

.nodes-selection-component {
  width: 100%;
  max-width: 100%;
  overflow: hidden;
  
  .node-search {
    :deep(.q-field__control) {
      border-radius: 8px;
    }
  }
  
  .nodes-cards-container {
    display: flex;
    flex-direction: column;
    gap: 8px;
    max-height: 400px;
    overflow-y: auto;
    padding: 4px;
    background: #f9fafb;
    border-radius: 8px;
    
    &::-webkit-scrollbar {
      width: 6px;
    }
    
    &::-webkit-scrollbar-track {
      background: #f1f1f1;
      border-radius: 3px;
    }
    
    &::-webkit-scrollbar-thumb {
      background: #84D65A;
      border-radius: 3px;
      
      &:hover {
        background: #5FB836;
      }
    }
  }
  
  .node-selection-card {
    display: flex;
    align-items: center;
    padding: 12px;
    background: white;
    border: 2px solid #e0e0e0;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.2s ease;
    gap: 12px;
    
    &:hover {
      border-color: #84D65A;
      transform: translateY(-1px);
      box-shadow: 0 2px 8px rgba(132, 214, 90, 0.2);
    }
    
    &.card-selected {
      border-color: #84D65A;
      background: #f0f9eb;
      box-shadow: 0 2px 8px rgba(132, 214, 90, 0.3);
    }
    
    .card-radio {
      flex-shrink: 0;
    }
    
    .card-content {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 6px;
      min-width: 0;
    }
    
    .card-header {
      display: flex;
      align-items: center;
      gap: 8px;
    }
    
    .card-icon {
      flex-shrink: 0;
    }
    
    .card-name {
      font-weight: 500;
      font-size: 14px;
      color: #212121;
      flex: 1;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .card-breadcrumb {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 12px;
      color: #6b7280;
      
      .breadcrumb-icon {
        flex-shrink: 0;
        color: #9ca3af;
      }
      
      .breadcrumb-text {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }
  }
  
  .no-nodes-message {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 12px;
    padding: 32px 16px;
    text-align: center;
    color: #9ca3af;
  }
  
  .nodes-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 12px;
    gap: 8px;
    
    > div {
      flex: 1;
      min-width: 0;
    }
    
    > button {
      flex-shrink: 0;
    }
  }
}

.summary-component {
  width: 100%;
  max-width: 500px;  /* Limit width to make it more compact */
  overflow: hidden;
  
  .summary-card {
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 2px 8px rgba(132, 214, 90, 0.15);  /* Reduced shadow */
    border: 2px solid #e8f5e0;
    
    .summary-table {
      overflow: auto;
      
      :deep(tbody tr) {
        &:hover {
          background: #f8fdf5;
        }
        
        td {
          padding: 8px 10px;  /* Reduced padding */
          border-bottom: 1px solid #f0f0f0;
          font-size: 12px;
          word-wrap: break-word;
          overflow-wrap: break-word;
          
          &:first-child {
            color: #374151;
            background: #f9fafb;
            width: 40%;
            min-width: 80px;
          }
          
          &:last-child {
            color: #1a1a1a;
            width: 60%;
          }
        }
      }
    }
  }
}

.file-item {
  padding: 8px;
  background: #f9f9f9;
  border-radius: 4px;
}

/* Loading Section */
.loading-section {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  animation: fadeIn 0.3s ease-out;
}

.loading-avatar {
  opacity: 0.7;
}

.loading-bubble {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: white;
  border-radius: 4px 20px 20px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  border: 1px solid #f0f0f0;
}

.loading-dots {
  display: flex;
  gap: 5px;
  
  span {
    width: 8px;
    height: 8px;
    background: linear-gradient(135deg, #84D65A 0%, #5FB836 100%);
    border-radius: 50%;
    animation: bounce 1.4s infinite ease-in-out both;
    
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

/* Keywords Display */
.keywords-display {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 8px 16px;
  background: #f0f0f0;
  border-top: 1px solid #e0e0e0;
  align-items: center;
}

/* Input Area with Modern Design */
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

.ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

// Responsive adjustments
@media (max-width: 600px) {
  .welcome-title {
    font-size: 18px;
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