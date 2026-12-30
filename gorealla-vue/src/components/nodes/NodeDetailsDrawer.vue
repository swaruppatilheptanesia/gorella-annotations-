<template>
  <q-drawer
    v-model="isOpen"
    side="right"
    :width="drawerWidth"
    :breakpoint="768"
    bordered
    overlay
    class="node-details-drawer"
    :class="{ 'node-details-drawer--dark': $q.dark.isActive }"
  >
    <!-- ============================================ -->
    <!-- MAIN VIEW - Default drawer content -->
    <!-- ============================================ -->
    <template v-if="activeView === 'main'">
      <!-- Title Bar -->
      <q-bar class="drawer-title-bar">
        <q-btn
          flat
          dense
          round
          icon="arrow_back"
          @click="handleClose"
        >
          <q-tooltip>Back</q-tooltip>
        </q-btn>

        <div class="drawer-title-content">
          <div class="drawer-title-name">{{ nodeName }}</div>
          <div class="drawer-title-path">{{ nodePath }}</div>
        </div>

        <q-space />

        <q-btn
          flat
          dense
          round
          icon="more_vert"
          @click="showMenu"
        >
          <q-menu>
            <q-list style="min-width: 200px">
              <q-item clickable v-close-popup>
                <q-item-section>Edit node</q-item-section>
              </q-item>
              <q-item clickable v-close-popup>
                <q-item-section>Share</q-item-section>
              </q-item>
              <q-item clickable v-close-popup>
                <q-item-section>Export</q-item-section>
              </q-item>
              <q-separator />
              <q-item clickable v-close-popup class="text-negative">
                <q-item-section>Delete node</q-item-section>
              </q-item>
            </q-list>
          </q-menu>
          <q-tooltip>Menu</q-tooltip>
        </q-btn>
      </q-bar>

      <!-- Content Area -->
      <q-scroll-area class="drawer-content">
        <!-- Progress Bar Section -->
        <div v-if="nodeData.progress !== null" class="progress-section">
          <div class="progress-header">
            <span class="progress-label">Progress</span>
            <span class="progress-value">{{ nodeData.progress }}%</span>
          </div>
          <q-linear-progress
            :value="nodeData.progress / 100"
            color="positive"
            track-color="grey-3"
            size="10px"
            rounded
            class="q-mt-sm"
          />
        </div>

        <!-- Action Buttons -->
        <div class="action-buttons">
          <div class="action-button" @click="handleGalleryClick">
            <q-icon name="collections" size="32px" :color="$q.dark.isActive ? 'white' : 'primary'" />
            <div class="action-button__label">Gallery</div>
          </div>

          <div class="action-button" @click="handleNotesClick">
            <q-icon name="sticky_note_2" size="32px" :color="$q.dark.isActive ? 'white' : 'primary'" />
            <div class="action-button__label">Notes</div>
          </div>

          <div class="action-button" @click="handleTasksClick">
            <q-icon name="task_alt" size="32px" :color="$q.dark.isActive ? 'white' : 'primary'" />
            <div class="action-button__label">Tasks</div>
          </div>

          <div class="action-button" @click="handleMembersClick">
            <q-icon name="groups" size="32px" :color="$q.dark.isActive ? 'white' : 'primary'" />
            <div class="action-button__label">Members</div>
          </div>
        </div>

        <q-separator class="q-my-md" />

        <!-- Form Fields Section -->
        <div class="form-fields-section">
          <!-- Start Date -->
          <div class="form-field">
            <div class="form-field__label">
              <q-icon name="event" size="18px" class="q-mr-xs" />
              <span>START DATE</span>
            </div>
            <q-input
              v-model="nodeData.startDate"
              outlined
              dense
              mask="##-##-####"
              placeholder="DD-MM-YYYY"
              class="date-input"
              :rules="[val => !val || /^\d{2}-\d{2}-\d{4}$/.test(val) || 'Invalid date']"
              @update:model-value="handlePropertyChange('startDate', $event)"
            >
              <template v-slot:append>
                <q-icon name="calendar_today" class="cursor-pointer date-picker-icon" size="20px">
                  <q-popup-proxy cover transition-show="scale" transition-hide="scale">
                    <q-date
                      v-model="nodeData.startDate"
                      mask="DD-MM-YYYY"
                      @update:model-value="handlePropertyChange('startDate', $event)"
                    >
                      <div class="row items-center justify-end">
                        <q-btn v-close-popup label="Close" color="primary" flat />
                      </div>
                    </q-date>
                  </q-popup-proxy>
                </q-icon>
              </template>
            </q-input>
          </div>

          <!-- End Date -->
          <div class="form-field">
            <div class="form-field__label">
              <q-icon name="event_available" size="18px" class="q-mr-xs" />
              <span>END DATE</span>
            </div>
            <q-input
              v-model="nodeData.endDate"
              outlined
              dense
              mask="##-##-####"
              placeholder="DD-MM-YYYY"
              class="date-input"
              :rules="[val => !val || /^\d{2}-\d{2}-\d{4}$/.test(val) || 'Invalid date']"
              @update:model-value="handlePropertyChange('endDate', $event)"
            >
              <template v-slot:append>
                <q-icon name="calendar_today" class="cursor-pointer date-picker-icon" size="20px">
                  <q-popup-proxy cover transition-show="scale" transition-hide="scale">
                    <q-date
                      v-model="nodeData.endDate"
                      mask="DD-MM-YYYY"
                      @update:model-value="handlePropertyChange('endDate', $event)"
                    >
                      <div class="row items-center justify-end">
                        <q-btn v-close-popup label="Close" color="primary" flat />
                      </div>
                    </q-date>
                  </q-popup-proxy>
                </q-icon>
              </template>
            </q-input>
          </div>

          <!-- Priority & Status Row -->
          <div class="row q-col-gutter-md">
            <div class="col-6">
              <div class="form-field">
                <div class="form-field__label">
                  <q-icon name="priority_high" size="18px" class="q-mr-xs" />
                  <span>PRIORITY</span>
                </div>
                <q-select
                  v-model="nodeData.priority"
                  :options="priorityOptions"
                  outlined
                  dense
                  emit-value
                  map-options
                  @update:model-value="handlePropertyChange('priority', $event)"
                >
                  <template v-slot:selected-item="scope">
                    <q-chip
                      :color="getPriorityColor(scope.opt.value)"
                      text-color="white"
                      size="sm"
                      dense
                    >
                      {{ scope.opt.label }}
                    </q-chip>
                  </template>
                  <template v-slot:option="scope">
                    <q-item v-bind="scope.itemProps">
                      <q-item-section>
                        <q-chip
                          :color="getPriorityColor(scope.opt.value)"
                          text-color="white"
                          size="sm"
                        >
                          {{ scope.opt.label }}
                        </q-chip>
                      </q-item-section>
                    </q-item>
                  </template>
                </q-select>
              </div>
            </div>

            <div class="col-6">
              <div class="form-field">
                <div class="form-field__label">
                  <q-icon name="radio_button_checked" size="18px" class="q-mr-xs" />
                  <span>STATUS</span>
                </div>
                <q-select
                  v-model="nodeData.status"
                  :options="statusOptions"
                  outlined
                  dense
                  emit-value
                  map-options
                  @update:model-value="handlePropertyChange('status', $event)"
                >
                  <template v-slot:selected-item="scope">
                    <q-chip
                      :color="getStatusColor(scope.opt.value)"
                      text-color="white"
                      size="sm"
                      dense
                    >
                      {{ scope.opt.label }}
                    </q-chip>
                  </template>
                  <template v-slot:option="scope">
                    <q-item v-bind="scope.itemProps">
                      <q-item-section>
                        <q-chip
                          :color="getStatusColor(scope.opt.value)"
                          text-color="white"
                          size="sm"
                        >
                          {{ scope.opt.label }}
                        </q-chip>
                      </q-item-section>
                    </q-item>
                  </template>
                </q-select>
              </div>
            </div>
          </div>

          <!-- Budgeted Amount -->
          <div class="form-field">
            <div class="form-field__label">
              <q-icon name="account_balance_wallet" size="18px" class="q-mr-xs" />
              <span>BUDGETED AMOUNT</span>
            </div>
            <q-input
              v-model.number="nodeData.budgetAmount"
              outlined
              dense
              type="number"
              prefix="₹"
              placeholder="0"
              :rules="[val => val >= 0 || 'Amount must be positive']"
              @update:model-value="handlePropertyChange('budgetAmount', $event)"
            />
          </div>

          <!-- Description -->
          <div class="form-field">
            <div class="form-field__label">
              <q-icon name="description" size="18px" class="q-mr-xs" />
              <span>DESCRIPTION</span>
            </div>
            <q-input
              v-model="nodeData.description"
              outlined
              dense
              type="textarea"
              rows="4"
              placeholder="Enter description..."
              @update:model-value="handlePropertyChange('description', $event)"
            />
          </div>
        </div>

        <q-separator class="q-my-md" />

        <!-- Timeline Row -->
        <div class="timeline-row" @click="handleTimelineClick">
          <div class="timeline-row__icon">
            <q-icon name="timeline" size="24px" :color="$q.dark.isActive ? 'white' : 'primary'" />
          </div>
          <div class="timeline-row__content">
            <div class="timeline-row__label">Timeline</div>
            <div class="timeline-row__caption">View activity timeline</div>
          </div>
          <div class="timeline-row__action">
            <q-icon name="chevron_right" size="24px" color="grey-6" />
          </div>
        </div>
      </q-scroll-area>
    </template>

    <!-- ============================================ -->
    <!-- GALLERY VIEW -->
    <!-- ============================================ -->
    <template v-else-if="activeView === 'gallery'">
      <GalleryView
        :node-id="nodeId"
        @back="handleViewBack"
      />
    </template>

    <!-- ============================================ -->
    <!-- NOTES VIEW -->
    <!-- ============================================ -->
    <template v-else-if="activeView === 'notes'">
      <NotesView
        :node-id="nodeId"
        :node-name="nodeName"
        :project-users="projectUsers"
        @back="handleViewBack"
        @add-note="handleAddNote"
        @edit-note="handleEditNote"
      />
    </template>

    <!-- ============================================ -->
    <!-- TASKS VIEW -->
    <!-- ============================================ -->
    <template v-else-if="activeView === 'tasks'">
      <TasksView
        :node-id="nodeId"
        :node-name="nodeName"
        :project-users="projectUsers"
        @back="handleViewBack"
        @add-task="handleAddTask"
        @edit-task="handleEditTask"
      />
    </template>

    <!-- ============================================ -->
    <!-- MEMBERS VIEW -->
    <!-- ============================================ -->
    <template v-else-if="activeView === 'members'">
      <MembersView
        :node-id="nodeId"
        :node-name="nodeName"
        :project-users="projectUsers"
        @back="handleViewBack"
        @add-member="handleAddMember"
        @edit-member="handleEditMember"
      />
    </template>
  </q-drawer>
</template>

<script setup>
import { ref, computed, watch, onBeforeUnmount } from 'vue'
import { useQuasar } from 'quasar'
import projectService from 'src/services/api/project.service'
import { showSuccess, showError } from 'src/utils/notification'

// Import the view components
import NotesView from 'src/components/nodes/NotesView.vue'
import TasksView from 'src/components/nodes/TasksView.vue'
import MembersView from 'src/components/nodes/MembersView.vue'
import GalleryView from 'src/components/nodes/GalleryView.vue'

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
  nodePath: {
    type: String,
    default: ''
  },
  projectUsers: {
    type: Array,
    default: () => []
  },
  modelValue: {
    type: Boolean,
    default: false
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'node-updated', 'open-gallery', 'open-timeline'])

// Composables
const $q = useQuasar()

// ============================================
// STATE
// ============================================

// Drawer state
const isOpen = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// View navigation state
const activeView = ref('main') // 'main' | 'gallery' | 'notes' | 'tasks' | 'members'

// Screen size based drawer width
const drawerWidth = computed(() => {
  if ($q.screen.lt.sm) return $q.screen.width
  if ($q.screen.lt.md) return 400
  return 500
})

// Node data
const nodeData = ref({
  startDate: '',
  endDate: '',
  priority: 'Medium',
  status: 'Not Started',
  budgetAmount: 0,
  description: '',
  progress: null
})

// Auto-save handling
const autoSaveTimer = ref(null)
const pendingChanges = ref({})

// Options
const priorityOptions = [
  { label: 'Low', value: 'Low' },
  { label: 'Medium', value: 'Medium' },
  { label: 'High', value: 'High' },
  { label: 'Urgent', value: 'Urgent' }
]

const statusOptions = [
  { label: 'Not Started', value: 'Not Started' },
  { label: 'In Progress', value: 'In Progress' },
  { label: 'On Hold', value: 'On Hold' },
  { label: 'Completed', value: 'Completed' },
  { label: 'Cancelled', value: 'Cancelled' }
]

// ============================================
// HELPER FUNCTIONS
// ============================================

const getPriorityColor = (priority) => {
  const colorMap = {
    'Low': 'grey',
    'Medium': 'primary',
    'High': 'warning',
    'Urgent': 'negative'
  }
  return colorMap[priority] || 'grey'
}

const getStatusColor = (status) => {
  const colorMap = {
    'Not Started': 'grey',
    'Pending': 'grey',
    'In Progress': 'primary',
    'On Hold': 'warning',
    'Completed': 'positive',
    'Cancelled': 'negative'
  }
  return colorMap[status] || 'grey'
}

// ============================================
// MAIN VIEW HANDLERS
// ============================================

const showMenu = () => {
  // Menu opens via q-menu
}

const handleClose = () => {
  if (Object.keys(pendingChanges.value).length > 0) {
    saveProperties()
  }
  isOpen.value = false
}

// Action button handlers
const handleGalleryClick = () => {
  activeView.value = 'gallery'
}

const handleNotesClick = () => {
  activeView.value = 'notes'
}

const handleTasksClick = () => {
  activeView.value = 'tasks'
}

const handleMembersClick = () => {
  activeView.value = 'members'
}

const handleTimelineClick = () => {
  emit('open-timeline', props.nodeId)
  console.log('Timeline clicked for node:', props.nodeId)
}

// ============================================
// VIEW NAVIGATION HANDLERS
// ============================================

const handleViewBack = () => {
  activeView.value = 'main'
}

// Notes handlers (TODO: Implement dialogs)
const handleAddNote = () => {
  console.log('Add note clicked')
  // TODO: Open add note dialog
}

const handleEditNote = (note) => {
  console.log('Edit note clicked:', note)
  // TODO: Open edit note dialog with note data
}

// Tasks handlers (TODO: Implement dialogs)
const handleAddTask = () => {
  console.log('Add task clicked')
  // TODO: Open add task dialog
}

const handleEditTask = (task) => {
  console.log('Edit task clicked:', task)
  // TODO: Open edit task dialog with task data
}

// Members handlers (TODO: Implement dialogs)
const handleAddMember = () => {
  console.log('Add member clicked')
  // TODO: Open add member dialog
}

const handleEditMember = (assignment) => {
  console.log('Edit member clicked:', assignment)
  // TODO: Open edit member dialog with assignment data
}

// ============================================
// DATA MANAGEMENT
// ============================================

// Load node data
const loadNodeData = async () => {
  if (!props.nodeId) return

  try {
    const response = await projectService.getNodeById(props.nodeId)
    if (response.success) {
      const node = response.data
      nodeData.value = {
        startDate: formatDate(node.startDate),
        endDate: formatDate(node.endDate),
        priority: node.priority || 'Medium',
        status: node.status || 'Not Started',
        budgetAmount: node.budgetAmount || 0,
        description: node.nodeDescription || '',
        progress: node.completionPercentage || null
      }
    }
  } catch (error) {
    console.error('Failed to load node data:', error)
    showError('Failed to load node details')
  }
}

// Format date helper
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('en-GB', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric'
  }).replace(/\//g, '-')
}

// Handle property changes with auto-save
const handlePropertyChange = (property, value) => {
  pendingChanges.value[property] = value

  if (autoSaveTimer.value) {
    clearTimeout(autoSaveTimer.value)
  }

  autoSaveTimer.value = setTimeout(() => {
    saveProperties()
  }, 1500)
}

// Save properties
const saveProperties = async () => {
  try {
    const updates = {}

    Object.entries(pendingChanges.value).forEach(([key, value]) => {
      if (key === 'startDate' || key === 'endDate') {
        if (value) {
          const [day, month, year] = value.split('-')
          updates[key] = `${year}-${month}-${day}`
        } else {
          updates[key] = null
        }
      } else if (key === 'description') {
        updates.nodeDescription = value
      } else {
        updates[key] = value
      }
    })

    if (Object.keys(updates).length > 0) {
      await projectService.updateNode(props.nodeId, updates)
      showSuccess('Changes saved')
      emit('node-updated', { nodeId: props.nodeId, updates })
    }

    pendingChanges.value = {}
  } catch (error) {
    showError('Failed to save changes')
    console.error('Save properties error:', error)
  }
}

// ============================================
// WATCHERS
// ============================================

// Watch for drawer open/close
watch(isOpen, async (newVal) => {
  if (newVal) {
    console.log(`Node details drawer opened for: ${props.nodeId}`)
    await loadNodeData()
    // Reset to main view when drawer opens
    activeView.value = 'main'
  } else {
    // Clear data when closed
    nodeData.value = {
      startDate: '',
      endDate: '',
      priority: 'Medium',
      status: 'Not Started',
      budgetAmount: 0,
      description: '',
      progress: null
    }
    pendingChanges.value = {}
    // Reset to main view
    activeView.value = 'main'
  }
})

// Watch for node changes
watch(() => props.nodeId, async (newNodeId, oldNodeId) => {
  if (newNodeId !== oldNodeId && isOpen.value) {
    console.log(`Node changed from ${oldNodeId} to ${newNodeId}`)
    await loadNodeData()
    // Reset to main view when node changes
    activeView.value = 'main'
  }
})

// Cleanup on unmount
onBeforeUnmount(() => {
  if (autoSaveTimer.value) {
    clearTimeout(autoSaveTimer.value)
  }
})
</script>

<style lang="scss" scoped>
.node-details-drawer {
  display: flex;
  flex-direction: column;

  &--dark {
    :deep(.q-drawer__content) {
      background-color: #121212 !important;
    }
  }
}

.drawer-title-bar {
  background: $primary;
  color: white;
  height: 64px;
  padding: 0 8px 0 16px;
  display: flex;
  align-items: center;

  .q-btn {
    color: white;
  }
}

.drawer-title-content {
  flex: 1;
  margin-left: 12px;
  overflow: hidden;

  .drawer-title-name {
    font-size: 18px;
    font-weight: 500;
    line-height: 1.3;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .drawer-title-path {
    font-size: 13px;
    opacity: 0.9;
    line-height: 1.2;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

.drawer-content {
  height: calc(100vh - 64px);
  padding: 16px;
  background-color: #ffffff;

  .node-details-drawer--dark & {
    background-color: #121212;
  }
}

// Progress Section
.progress-section {
  background: white;
  padding: 16px;
  border-radius: 12px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);

  .node-details-drawer--dark & {
    background: #1e1e1e;
  }

  .progress-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
  }

  .progress-label {
    font-size: 13px;
    font-weight: 600;
    color: #616161;
    text-transform: uppercase;
    letter-spacing: 0.3px;

    .node-details-drawer--dark & {
      color: #9e9e9e;
    }
  }

  .progress-value {
    font-size: 20px;
    font-weight: 700;
    color: #2e7d32;

    .node-details-drawer--dark & {
      color: #66bb6a;
    }
  }

  :deep(.q-linear-progress) {
    .node-details-drawer--dark & {
      .q-linear-progress__track {
        background: #424242 !important;
      }
    }
  }
}

.action-buttons {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  padding: 8px 0;

  .action-button {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 16px 8px;
    background: white;
    border-radius: 12px;
    cursor: pointer;
    transition: all 0.2s ease;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);

    .node-details-drawer--dark & {
      background: #1e1e1e;
    }

    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
      transform: translateY(-2px);
    }

    &:active {
      transform: translateY(0);
    }

    &__label {
      margin-top: 8px;
      font-size: 13px;
      font-weight: 500;
      color: #424242;
      text-align: center;

      .node-details-drawer--dark & {
        color: #e0e0e0;
      }
    }
  }
}

.form-fields-section {
  display: flex;
  flex-direction: column;
  gap: 20px;

  .form-field {
    &__label {
      display: flex;
      align-items: center;
      color: #616161;
      font-size: 11px;
      font-weight: 700;
      margin-bottom: 8px;
      text-transform: uppercase;
      letter-spacing: 0.5px;

      .node-details-drawer--dark & {
        color: #9e9e9e;
      }

      .q-icon {
        .node-details-drawer--dark & {
          color: #9e9e9e;
        }
      }
    }
  }

  :deep(.q-field) {
    background: white;
    border-radius: 8px;

    .node-details-drawer--dark & {
      background: #1e1e1e;
    }

    .q-field__control {
      .node-details-drawer--dark & {
        color: #e0e0e0;

        &:before {
          border-color: #424242;
        }
      }

      input, textarea {
        .node-details-drawer--dark & {
          color: #e0e0e0;
        }
      }
    }

    .q-field__native {
      .node-details-drawer--dark & {
        color: #e0e0e0;
      }
    }
  }

  .date-picker-icon {
    .node-details-drawer--dark & {
      color: #9e9e9e;
    }
  }
}

.timeline-row {
  display: flex;
  align-items: center;
  padding: 16px;
  background: white;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);

  .node-details-drawer--dark & {
    background: #1e1e1e;
  }

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
    transform: translateY(-2px);
  }

  &:active {
    transform: translateY(0);
  }

  &__icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    background: #e3f2fd;
    border-radius: 50%;
    flex-shrink: 0;

    .node-details-drawer--dark & {
      background: #0d47a1;
    }
  }

  &__content {
    flex: 1;
    margin-left: 16px;
  }

  &__label {
    font-size: 16px;
    font-weight: 500;
    color: #212121;
    line-height: 1.3;

    .node-details-drawer--dark & {
      color: #e0e0e0;
    }
  }

  &__caption {
    font-size: 13px;
    color: #757575;
    line-height: 1.2;
    margin-top: 2px;

    .node-details-drawer--dark & {
      color: #9e9e9e;
    }
  }

  &__action {
    display: flex;
    align-items: center;
    margin-left: 8px;

    .q-icon {
      .node-details-drawer--dark & {
        color: #9e9e9e;
      }
    }
  }
}

// Responsive adjustments
@media (max-width: 599px) {
  .drawer-title-bar {
    height: 56px;
    padding: 0 4px 0 12px;
  }

  .drawer-title-content {
    margin-left: 8px;

    .drawer-title-name {
      font-size: 16px;
    }

    .drawer-title-path {
      font-size: 12px;
    }
  }

  .drawer-content {
    height: calc(100vh - 56px);
    padding: 12px;
  }

  .progress-section {
    padding: 12px;
    margin-bottom: 12px;
  }

  .action-buttons {
    gap: 12px;

    .action-button {
      padding: 12px 4px;

      .q-icon {
        font-size: 28px !important;
      }

      &__label {
        font-size: 12px;
      }
    }
  }

  .form-fields-section {
    gap: 16px;
  }

  .timeline-row {
    padding: 12px;

    &__icon {
      width: 40px;
      height: 40px;

      .q-icon {
        font-size: 20px !important;
      }
    }

    &__content {
      margin-left: 12px;
    }

    &__label {
      font-size: 15px;
    }

    &__caption {
      font-size: 12px;
    }
  }
}
</style>
