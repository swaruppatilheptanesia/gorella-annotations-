<template>
  <div class="task-editor-redesigned">
    <!-- Panel Header -->
    <div class="task-panel-header">
      <q-btn
        flat
        dense
        round
        icon="close"
        @click="handleCancel"
      />
      <div class="task-panel-title">
        {{ isEditMode ? 'Edit Task' : 'New Task' }}
      </div>
      <q-btn
        flat
        dense
        label="Save"
        color="primary"
        @click="handleSave"
        class="save-btn"
        :loading="isSaving"
        :disable="!isValid"
      />
    </div>

    <!-- Task Form Content -->
    <div class="task-form-content">
      <!-- Task Name Input -->
      <input
        v-model="taskForm.taskName"
        type="text"
        class="task-name-input"
        placeholder="Task name..."
        @input="handleChange"
      />

      <!-- Divider -->
      <div class="form-divider"></div>

      <!-- Progress Section -->
      <div class="progress-section">
        <div class="progress-header">
          <span class="progress-label">Progress</span>
          <div class="progress-value-display">
            <span class="progress-percentage">{{ taskForm.percentageCompleted }}%</span>
            <q-chip
              :color="getStatusColor(computedStatus)"
              text-color="white"
              size="sm"
              dense
              class="status-chip"
            >
              {{ computedStatus }}
            </q-chip>
          </div>
        </div>

        <!-- Progress Bar Slider -->
        <div class="progress-slider-container">
          <q-slider
            v-model="taskForm.percentageCompleted"
            :min="0"
            :max="100"
            :step="5"
            label
            :label-value="taskForm.percentageCompleted + '%'"
            color="primary"
            track-color="grey-3"
            class="progress-slider"
            @update:model-value="handleProgressChange"
          />
        </div>

        <!-- Cancelled Toggle -->
        <div class="cancelled-toggle">
          <q-checkbox
            v-model="taskForm.isCancelled"
            label="Mark as Cancelled"
            color="negative"
            @update:model-value="handleCancelledChange"
            :disable="!canUserCancel"
          >
            <q-tooltip v-if="!canUserCancel">
              Only task creator can cancel
            </q-tooltip>
          </q-checkbox>
        </div>
      </div>

      <!-- Form Divider -->
      <div class="form-divider"></div>

      <!-- Description -->
      <div class="form-field">
        <label class="field-label">
          <q-icon name="notes" size="18px" class="q-mr-xs" />
          Description
        </label>
        <q-input
          v-model="taskForm.taskDescription"
          type="textarea"
          outlined
          dense
          rows="3"
          placeholder="Add task description..."
          class="description-input"
        />
      </div>

      <!-- Priority -->
      <div class="form-field">
        <label class="field-label">
          <q-icon name="priority_high" size="18px" class="q-mr-xs" />
          Priority
        </label>
        <q-select
          v-model="taskForm.priority"
          :options="priorityOptions"
          outlined
          dense
          emit-value
          map-options
          class="priority-select"
        >
          <template v-slot:prepend>
            <q-icon :name="getPriorityIcon(taskForm.priority)" :color="getPriorityColorValue(taskForm.priority)" />
          </template>
        </q-select>
      </div>

      <!-- Assigned To -->
      <div class="form-field">
        <label class="field-label">
          <q-icon name="person" size="18px" class="q-mr-xs" />
          Assign To
        </label>
        <q-select
          v-model="taskForm.assignedToId"
          :options="userOptions"
          option-value="recCode"
          option-label="name"
          emit-value
          map-options
          outlined
          dense
          clearable
          use-input
          @filter="filterUsers"
          class="assign-select"
        >
          <template v-slot:prepend>
            <q-icon name="person_outline" />
          </template>
          <template v-slot:option="scope">
            <q-item v-bind="scope.itemProps">
              <q-item-section avatar>
                <q-avatar size="32px" color="primary" text-color="white">
                  {{ scope.opt.name.charAt(0).toUpperCase() }}
                </q-avatar>
              </q-item-section>
              <q-item-section>
                <q-item-label>{{ scope.opt.name }}</q-item-label>
                <q-item-label caption>{{ scope.opt.userRole }}</q-item-label>
              </q-item-section>
            </q-item>
          </template>
          <template v-slot:no-option>
            <q-item>
              <q-item-section class="text-grey">
                No users found
              </q-item-section>
            </q-item>
          </template>
        </q-select>
      </div>

      <!-- Due Date -->
      <div class="form-field">
        <label class="field-label">
          <q-icon name="event" size="18px" class="q-mr-xs" />
          Due Date
        </label>
        <q-input
          v-model="taskForm.dueDate"
          outlined
          dense
          mask="##-##-####"
          placeholder="DD-MM-YYYY"
          class="date-input"
        >
          <template v-slot:prepend>
            <q-icon name="event" />
          </template>
          <template v-slot:append>
            <q-icon name="calendar_today" class="cursor-pointer">
              <q-popup-proxy cover transition-show="scale" transition-hide="scale">
                <q-date
                  v-model="taskForm.dueDate"
                  mask="DD-MM-YYYY"
                  :options="dateOptions"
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
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { showSuccess, showError } from 'src/utils/notification'
import { useAuthStore } from 'src/stores/auth'

const authStore = useAuthStore()

// Props
const props = defineProps({
  nodeId: {
    type: String,
    required: true
  },
  users: {
    type: Array,
    default: () => []
  },
  existingTask: {
    type: Object,
    default: null
  }
})

// Emits
const emit = defineEmits(['task-saved', 'cancel-task'])

// State
const isSaving = ref(false)
const userOptions = ref([...props.users])

const taskForm = ref({
  taskName: '',
  taskDescription: '',
  priority: 'Medium',
  assignedToId: null,
  dueDate: '',
  percentageCompleted: 0,
  isCancelled: false
})

// Priority options
const priorityOptions = [
  { label: 'Low', value: 'Low' },
  { label: 'Medium', value: 'Medium' },
  { label: 'High', value: 'High' },
  { label: 'Urgent', value: 'Urgent' }
]

// Computed
const isEditMode = computed(() => !!props.existingTask)

const canUserCancel = computed(() => {
  // Only creator can cancel
  if (!props.existingTask) {
    return true // Creating new task
  }
  const currentUserId = authStore.user?.recCode
  return props.existingTask.insertUser === currentUserId
})

const computedStatus = computed(() => {
  if (taskForm.value.isCancelled) {
    return 'Cancelled'
  }

  const percentage = taskForm.value.percentageCompleted

  if (percentage === 0) {
    return 'Pending'
  } else if (percentage === 100) {
    return 'Completed'
  } else {
    return 'In Progress'
  }
})

const isValid = computed(() => {
  return taskForm.value.taskName && taskForm.value.taskName.trim().length > 0
})

// Watch for users prop changes
watch(() => props.users, (newUsers) => {
  userOptions.value = [...newUsers]
}, { immediate: true })

// Methods
const handleChange = () => {
  // Track changes if needed
}

const handleProgressChange = (value) => {
  // If user sets to 100%, automatically uncheck cancelled
  if (value === 100 && taskForm.value.isCancelled) {
    taskForm.value.isCancelled = false
  }
  // If user changes from 0, automatically uncheck cancelled
  if (value > 0 && taskForm.value.isCancelled) {
    taskForm.value.isCancelled = false
  }
}

const handleCancelledChange = (value) => {
  // If cancelled is checked, set progress to 0
  if (value) {
    taskForm.value.percentageCompleted = 0
  }
}

const getStatusColor = (status) => {
  const colorMap = {
    'Pending': 'grey',
    'In Progress': 'primary',
    'Completed': 'positive',
    'Cancelled': 'negative'
  }
  return colorMap[status] || 'grey'
}

const getPriorityIcon = (priority) => {
  const iconMap = {
    'Low': 'arrow_downward',
    'Medium': 'remove',
    'High': 'arrow_upward',
    'Urgent': 'priority_high'
  }
  return iconMap[priority] || 'remove'
}

const getPriorityColorValue = (priority) => {
  const colorMap = {
    'Low': 'grey',
    'Medium': 'primary',
    'High': 'warning',
    'Urgent': 'negative'
  }
  return colorMap[priority] || 'grey'
}

const filterUsers = (val, update) => {
  if (val === '') {
    update(() => {
      userOptions.value = props.users
    })
    return
  }

  update(() => {
    const needle = val.toLowerCase()
    userOptions.value = props.users.filter(
      user => user.name.toLowerCase().indexOf(needle) > -1
    )
  })
}

const dateOptions = (date) => {
  // Disable dates before today
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const checkDate = new Date(date)
  return checkDate >= today
}

const handleSave = async () => {
  if (!isValid.value) {
    showError('Task name is required')
    return
  }

  isSaving.value = true

  try {
    // Convert date format from DD-MM-YYYY to YYYY-MM-DD
    let formattedDate = null
    if (taskForm.value.dueDate) {
      const dateParts = taskForm.value.dueDate.split('-')
      if (dateParts.length === 3) {
        // Convert DD-MM-YYYY to YYYY-MM-DD
        formattedDate = `${dateParts[2]}-${dateParts[1]}-${dateParts[0]}`
      }
    }

    // Prepare task data
    const taskData = {
      taskName: taskForm.value.taskName.trim(),
      taskDescription: taskForm.value.taskDescription?.trim() || '',
      priority: taskForm.value.priority,
      assignedToId: taskForm.value.assignedToId || null,
      dueDate: formattedDate,
      percentageCompleted: taskForm.value.percentageCompleted,
      status: computedStatus.value,
      nodeId: props.nodeId
    }

    // If editing, include recCode
    if (isEditMode.value) {
      taskData.recCode = props.existingTask.recCode
    }

    emit('task-saved', taskData)
    showSuccess(isEditMode.value ? 'Task updated' : 'Task created')
  } catch (error) {
    console.error('Failed to save task:', error)
    showError('Failed to save task')
  } finally {
    isSaving.value = false
  }
}

const handleCancel = () => {
  emit('cancel-task')
}

// Initialize form with existing task data
const initializeForm = () => {
  if (props.existingTask) {
    // Convert date from YYYY-MM-DD to DD-MM-YYYY for display
    let displayDate = ''
    if (props.existingTask.dueDate) {
      const dateParts = props.existingTask.dueDate.split('-')
      if (dateParts.length === 3) {
        // Convert YYYY-MM-DD to DD-MM-YYYY
        displayDate = `${dateParts[2]}-${dateParts[1]}-${dateParts[0]}`
      } else {
        displayDate = props.existingTask.dueDate
      }
    }

    taskForm.value = {
      taskName: props.existingTask.taskName || '',
      taskDescription: props.existingTask.taskDescription || '',
      priority: props.existingTask.priority || 'Medium',
      assignedToId: props.existingTask.assignedToId || null,
      dueDate: displayDate,
      percentageCompleted: props.existingTask.percentageCompleted || 0,
      isCancelled: props.existingTask.status === 'Cancelled'
    }
  } else {
    taskForm.value = {
      taskName: '',
      taskDescription: '',
      priority: 'Medium',
      assignedToId: null,
      dueDate: '',
      percentageCompleted: 0,
      isCancelled: false
    }
  }
}

// Watch for existing task changes
watch(() => props.existingTask, () => {
  initializeForm()
}, { immediate: true })

onMounted(() => {
  initializeForm()
})
</script>

<style lang="scss" scoped>
.task-editor-redesigned {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: white;
  overflow: hidden;
}

// Panel Header
.task-panel-header {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #e0e0e0;
  background: white;
  position: sticky;
  top: 0;
  z-index: 100;
  min-height: 56px;

  .task-panel-title {
    flex: 1;
    font-size: 18px;
    font-weight: 500;
    color: #212121;
    margin: 0 12px;
    text-align: center;
  }

  .save-btn {
    font-weight: 500;
    text-transform: none;
    letter-spacing: 0;
  }
}

// Form Content
.task-form-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  padding-bottom: 32px;
}

// Task Name Input
.task-name-input {
  width: 100%;
  border: none;
  outline: none;
  font-size: 22px;
  font-weight: 500;
  padding: 12px 0;
  color: #212121;
  background: transparent;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;

  &::placeholder {
    color: #bdbdbd;
  }
}

// Form Divider
.form-divider {
  height: 1px;
  background: #e0e0e0;
  margin: 16px 0;
}

// Progress Section
.progress-section {
  margin-bottom: 16px;

  .progress-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;

    .progress-label {
      font-size: 14px;
      font-weight: 500;
      color: #616161;
    }

    .progress-value-display {
      display: flex;
      align-items: center;
      gap: 8px;

      .progress-percentage {
        font-size: 18px;
        font-weight: 600;
        color: #212121;
      }

      .status-chip {
        font-size: 11px;
        font-weight: 500;
      }
    }
  }

  .progress-slider-container {
    padding: 8px 0;

    .progress-slider {
      :deep(.q-slider__track-container) {
        height: 8px;
        border-radius: 4px;
      }

      :deep(.q-slider__track) {
        height: 8px;
        border-radius: 4px;
      }

      :deep(.q-slider__thumb) {
        width: 20px;
        height: 20px;
      }

      :deep(.q-slider__label) {
        font-size: 12px;
        font-weight: 500;
      }
    }
  }

  .cancelled-toggle {
    margin-top: 12px;
    padding-top: 8px;

    :deep(.q-checkbox__label) {
      font-size: 14px;
      color: #616161;
    }
  }
}

// Form Fields
.form-field {
  margin-bottom: 20px;

  .field-label {
    display: flex;
    align-items: center;
    font-size: 14px;
    font-weight: 500;
    color: #616161;
    margin-bottom: 8px;
  }

  .description-input,
  .priority-select,
  .assign-select,
  .date-input {
    :deep(.q-field__control) {
      border-radius: 8px;
    }

    :deep(.q-field__native) {
      font-size: 14px;
    }
  }

  .description-input {
    :deep(textarea) {
      resize: none;
      font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
    }
  }
}

// Dark mode support
.body--dark {
  .task-editor-redesigned {
    background: #1e1e1e;
  }

  .task-panel-header {
    background: #1e1e1e;
    border-bottom-color: #424242;

    .task-panel-title {
      color: #e0e0e0;
    }
  }

  .task-name-input {
    color: #e0e0e0;

    &::placeholder {
      color: #616161;
    }
  }

  .form-divider {
    background: #424242;
  }

  .progress-section {
    .progress-header {
      .progress-label {
        color: #9e9e9e;
      }

      .progress-value-display {
        .progress-percentage {
          color: #e0e0e0;
        }
      }
    }

    .cancelled-toggle {
      :deep(.q-checkbox__label) {
        color: #9e9e9e;
      }
    }
  }

  .form-field {
    .field-label {
      color: #9e9e9e;
    }

    .description-input,
    .priority-select,
    .assign-select,
    .date-input {
      :deep(.q-field__control) {
        background: #2a2a2a;
        color: #e0e0e0;
      }

      :deep(.q-field__native) {
        color: #e0e0e0;
      }

      :deep(.q-field__label) {
        color: #9e9e9e;
      }
    }
  }
}

// Responsive
@media (max-width: 599px) {
  .task-panel-header {
    padding: 8px 12px;

    .task-panel-title {
      font-size: 16px;
    }
  }

  .task-name-input {
    font-size: 20px;
  }

  .task-form-content {
    padding: 12px;
  }
}
</style>
