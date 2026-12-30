<template>
  <div class="tasks-view" :class="{ 'tasks-view--dark': $q.dark.isActive }">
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
        <q-icon name="assignment" size="24px" class="q-mr-sm" />
        <div>
          <h6 class="title-text">Tasks</h6>
          <p class="subtitle-text">{{ nodeName }}</p>
        </div>
      </div>
      <div class="title-actions">
        <q-btn
          flat
          round
          dense
          icon="refresh"
          @click="loadTasks(true)"
        >
          <q-tooltip>Refresh</q-tooltip>
        </q-btn>
        <q-btn
          flat
          dense
          icon="add"
          label="Add"
          color="primary"
          @click="handleAddTask"
        />
      </div>
    </div>

    <!-- Content Area -->
    <q-scroll-area class="tasks-content">
      <!-- Loading State -->
      <div v-if="isLoadingTasks" class="text-center q-pa-xl">
        <q-spinner-dots size="50px" color="primary" />
      </div>

      <!-- Empty State -->
      <div v-else-if="tasks.length === 0" class="empty-state text-center q-pa-xl">
        <q-icon name="assignment" size="80px" color="grey-4" />
        <p class="text-h6 text-grey-6 q-mt-md q-mb-none">No tasks yet</p>
        <p class="text-caption text-grey-5">Create your first task to get started</p>
      </div>

      <!-- Tasks List -->
      <q-list v-else separator class="tasks-list q-pa-md q-pb-xl">
        <q-item
          v-for="task in tasks"
          :key="task.recCode"
          class="modern-task-item"
        >
          <q-item-section avatar>
            <q-checkbox
              :model-value="isTaskCompleted(task)"
              @update:model-value="toggleTaskCompletion(task, $event)"
              size="md"
              color="positive"
              :disable="!canUserCompleteTask(task)"
            >
              <q-tooltip v-if="!canUserCompleteTask(task)">
                Only assigned user can mark as complete
              </q-tooltip>
            </q-checkbox>
          </q-item-section>

          <q-item-section>
            <q-item-label
              :class="{ 'text-strike text-grey-6': isTaskCompleted(task) }"
              class="text-body1 task-name-label"
            >
              {{ task.taskName }}
            </q-item-label>

            <!-- Description with Show More/Less -->
            <div v-if="task.taskDescription" class="task-description q-mt-xs">
              <q-item-label caption class="description-text">
                {{ isDescriptionExpanded(task.recCode) ? task.taskDescription : getTruncatedDescription(task.taskDescription) }}
                <span
                  v-if="needsDescriptionTruncation(task.taskDescription)"
                  class="show-more-btn"
                  @click.stop="toggleDescriptionExpansion(task.recCode)"
                >
                  {{ isDescriptionExpanded(task.recCode) ? 'Show less' : 'Show more' }}
                </span>
              </q-item-label>
            </div>

            <q-item-label caption class="q-mt-xs task-meta">
              <span v-if="task.assignedToName" class="inline-flex items-center">
                <q-icon name="person" size="16px" class="q-mr-xs" />
                {{ task.assignedToName }}
              </span>
              <span v-if="task.dueDate" class="inline-flex items-center q-ml-md">
                <q-icon name="event" size="16px" class="q-mr-xs" />
                {{ formatDate(task.dueDate) }}
              </span>
            </q-item-label>

            <!-- Progress Bar - Clickable for assigned users -->
            <div
              class="task-progress-container q-mt-sm"
              :class="{ 'progress-editable': canUserCompleteTask(task) && !isTaskCompleted(task) }"
              @click.stop="canUserCompleteTask(task) && !isTaskCompleted(task) ? toggleProgressEdit(task.recCode) : null"
            >
              <div class="progress-bar-wrapper">
                <!-- Regular Progress Bar -->
                <q-linear-progress
                  v-if="!isProgressEditing(task.recCode)"
                  :value="getProgressValue(task)"
                  :color="getProgressColor(task)"
                  :track-color="$q.dark.isActive ? 'grey-8' : 'grey-3'"
                  size="8px"
                  rounded
                  class="task-progress-bar"
                />

                <!-- Editable Slider -->
                <q-slider
                  v-else
                  v-model="editingProgressValue"
                  :min="0"
                  :max="100"
                  :step="5"
                  label
                  :label-value="editingProgressValue + '%'"
                  color="primary"
                  :track-color="$q.dark.isActive ? 'grey-8' : 'grey-3'"
                  class="progress-edit-slider"
                  @change="updateTaskProgress(task, editingProgressValue)"
                />
              </div>
              <span class="progress-text">{{ task.percentageCompleted || 0 }}%</span>
              <q-icon
                v-if="canUserCompleteTask(task) && !isTaskCompleted(task)"
                name="edit"
                size="14px"
                color="grey-6"
                class="progress-edit-icon"
              />
            </div>
          </q-item-section>

          <q-item-section side class="task-actions">
            <div class="action-buttons">
              <q-chip
                :color="getStatusColor(task.status)"
                text-color="white"
                size="sm"
                dense
                class="q-mb-xs"
              >
                {{ task.status }}
              </q-chip>
              <q-chip
                :color="getPriorityColor(task.priority)"
                text-color="white"
                size="sm"
                dense
                class="q-mb-xs"
              >
                {{ task.priority }}
              </q-chip>
              <div class="button-row">
                <q-btn
                  flat
                  dense
                  round
                  size="sm"
                  icon="edit"
                  color="primary"
                  @click.stop="editTask(task)"
                  :disable="!canUserEditTask(task)"
                >
                  <q-tooltip>{{ canUserEditTask(task) ? 'Edit' : 'Only creator can edit' }}</q-tooltip>
                </q-btn>
                <q-btn
                  flat
                  dense
                  round
                  size="sm"
                  icon="delete"
                  color="negative"
                  @click.stop="deleteTask(task)"
                  :disable="!canUserEditTask(task)"
                >
                  <q-tooltip>{{ canUserEditTask(task) ? 'Delete' : 'Only creator can delete' }}</q-tooltip>
                </q-btn>
              </div>
            </div>
          </q-item-section>
        </q-item>
      </q-list>
    </q-scroll-area>

    <!-- Full-Screen Slide-Up Panel for Add/Edit Task -->
    <transition name="slide-up">
      <div v-if="showTaskEditor" class="task-panel-overlay" @click.self="handleTaskCancel">
        <div class="task-panel" :class="{ 'task-panel--dark': $q.dark.isActive }">
          <!-- Panel Content -->
          <TaskEditor
            :node-id="nodeId"
            :users="projectUsers"
            :existing-task="editingTask"
            @task-saved="handleTaskSaved"
            @cancel-task="handleTaskCancel"
          />
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useQuasar } from 'quasar'
import taskService from 'src/services/api/task.service'
import { showSuccess, showError, showWarning } from 'src/utils/notification'
import { useAuthStore } from 'src/stores/auth'
import TaskEditor from './TaskEditor.vue'

const $q = useQuasar()
const authStore = useAuthStore()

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

// State
const isLoadingTasks = ref(false)
const tasks = ref([])
const showTaskEditor = ref(false)
const editingTask = ref(null)
const editingProgressTaskId = ref(null)
const editingProgressValue = ref(0)
const expandedDescriptions = ref(new Set())
const DESCRIPTION_TRUNCATE_LENGTH = 80

// Methods
const handleBack = () => {
  emit('back')
}

const handleAddTask = () => {
  editingTask.value = null
  showTaskEditor.value = true
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('en-GB', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric'
  }).replace(/\//g, '-')
}

const loadTasks = async (forceRefresh = false) => {
  if (!forceRefresh && tasks.value.length > 0) {
    return
  }

  isLoadingTasks.value = true
  try {
    const response = await taskService.getNodeTasks(props.nodeId)
    if (response.success) {
      tasks.value = response.data
    }
  } catch (error) {
    console.error('Failed to load tasks:', error)
    showError('Failed to load tasks')
  } finally {
    isLoadingTasks.value = false
  }
}

const editTask = (task) => {
  if (!canUserEditTask(task)) {
    showWarning('Only the task creator can edit this task')
    return
  }
  editingTask.value = task
  showTaskEditor.value = true
}

const deleteTask = async (task) => {
  if (!canUserEditTask(task)) {
    showWarning('Only the task creator can delete this task')
    return
  }

  $q.dialog({
    title: 'Delete Task',
    message: `Are you sure you want to delete "${task.taskName}"?`,
    cancel: true,
    persistent: true
  }).onOk(async () => {
    try {
      await taskService.deleteTask(task.recCode)
      tasks.value = tasks.value.filter(t => t.recCode !== task.recCode)
      showSuccess('Task deleted successfully')
    } catch (error) {
      console.error('Failed to delete task:', error)
      showError('Failed to delete task')
    }
  })
}

const canUserCompleteTask = (task) => {
  // User can complete if they are assigned to the task
  const currentUserId = authStore.user?.recCode
  return task.assignedToId === currentUserId
}

const canUserEditTask = (task) => {
  // User can edit/delete if they created the task
  const currentUserId = authStore.user?.recCode
  return task.insertUser === currentUserId
}

const isTaskCompleted = (task) => {
  return task.status === 'Completed' || task.percentageCompleted === 100
}

const getProgressValue = (task) => {
  return (task.percentageCompleted || 0) / 100
}

const getProgressColor = (task) => {
  if (task.status === 'Cancelled') return 'negative'
  if (task.status === 'Completed' || task.percentageCompleted === 100) return 'positive'
  if (task.percentageCompleted > 0) return 'primary'
  return 'grey'
}

const toggleTaskCompletion = async (task, checked) => {
  if (!canUserCompleteTask(task)) {
    showWarning('Only assigned user can mark task as complete')
    return
  }

  try {
    const newPercentage = checked ? 100 : 0
    const newStatus = checked ? 'Completed' : 'Pending'

    await taskService.updateTask(task.recCode, {
      taskName: task.taskName,
      percentageCompleted: newPercentage,
      status: newStatus
    })

    task.percentageCompleted = newPercentage
    task.status = newStatus
    showSuccess(checked ? 'Task completed' : 'Task reopened')
  } catch (error) {
    console.error('Failed to update task:', error)
    showError('Failed to update task status')
  }
}

const handleTaskSaved = async (taskData) => {
  try {
    if (taskData.recCode) {
      // Update existing task
      const response = await taskService.updateTask(taskData.recCode, taskData)
      if (response.success) {
        const index = tasks.value.findIndex(t => t.recCode === taskData.recCode)
        if (index !== -1) {
          tasks.value[index] = { ...tasks.value[index], ...response.data }
        }
      }
    } else {
      // Create new task
      const response = await taskService.createTask(taskData)
      if (response.success) {
        tasks.value.unshift(response.data)
      }
    }

    showTaskEditor.value = false
    editingTask.value = null
  } catch (error) {
    console.error('Failed to save task:', error)
    showError('Failed to save task')
  }
}

const handleTaskCancel = () => {
  showTaskEditor.value = false
  editingTask.value = null
}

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

// Progress editing methods
const isProgressEditing = (taskId) => {
  return editingProgressTaskId.value === taskId
}

const toggleProgressEdit = (taskId) => {
  if (editingProgressTaskId.value === taskId) {
    // Close if already open
    editingProgressTaskId.value = null
    editingProgressValue.value = 0
  } else {
    // Open for this task
    const task = tasks.value.find(t => t.recCode === taskId)
    if (task) {
      editingProgressTaskId.value = taskId
      editingProgressValue.value = task.percentageCompleted || 0
    }
  }
}

const updateTaskProgress = async (task, newProgress) => {
  try {
    await taskService.updateTask(task.recCode, {
      taskName: task.taskName,
      percentageCompleted: newProgress,
      status: newProgress === 100 ? 'Completed' : newProgress === 0 ? 'Pending' : 'In Progress'
    })

    task.percentageCompleted = newProgress
    task.status = newProgress === 100 ? 'Completed' : newProgress === 0 ? 'Pending' : 'In Progress'

    showSuccess('Task progress updated')

    // Close the editor
    editingProgressTaskId.value = null
    editingProgressValue.value = 0
  } catch (error) {
    console.error('Failed to update task progress:', error)
    showError('Failed to update task progress')
  }
}

// Description expansion methods
const needsDescriptionTruncation = (description) => {
  return description && description.length > DESCRIPTION_TRUNCATE_LENGTH
}

const getTruncatedDescription = (description) => {
  if (!description) return ''
  if (description.length <= DESCRIPTION_TRUNCATE_LENGTH) return description
  return description.substring(0, DESCRIPTION_TRUNCATE_LENGTH) + '...'
}

const isDescriptionExpanded = (taskId) => {
  return expandedDescriptions.value.has(taskId)
}

const toggleDescriptionExpansion = (taskId) => {
  if (expandedDescriptions.value.has(taskId)) {
    expandedDescriptions.value.delete(taskId)
  } else {
    expandedDescriptions.value.add(taskId)
  }
}

// Watch for nodeId changes
watch(() => props.nodeId, () => {
  loadTasks(true)
}, { immediate: true })

// Expose methods for parent component
defineExpose({
  loadTasks
})
</script>

<style lang="scss" scoped>
.tasks-view {
  display: flex;
  flex-direction: column;
  height: 100%;
  background-color: var(--q-background);

  &--dark {
    background-color: #121212;

    .tasks-content {
      background-color: #121212;
    }

    .modern-task-item {
      background: #1e1e1e !important;
      border: 1px solid #424242;
      color: #e0e0e0;

      .task-name-label {
        color: #e0e0e0 !important;
      }

      .task-meta {
        color: #9e9e9e !important;

        .q-icon {
          color: #9e9e9e;
        }
      }

      .task-progress-container {
        .progress-text {
          color: #e0e0e0;
        }
      }

      &:hover {
        background: #2a2a2a !important;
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

.tasks-content {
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

.tasks-list {
  background: transparent;

  .modern-task-item {
    background: white;
    margin-bottom: 8px;
    border-radius: 8px;
    padding: 12px 8px;
    transition: all 0.2s ease;

    &:hover {
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }

    // Checkbox styling
    :deep(.q-checkbox) {
      .q-checkbox__bg {
        border-width: 2px;
      }

      .q-checkbox__svg {
        width: 20px;
        height: 20px;
      }
    }

    .task-name-label {
      font-weight: 500;
      color: #212121;
    }

    .task-meta {
      display: flex;
      align-items: center;
      flex-wrap: wrap;
      color: #616161;
    }

    .task-progress-container {
      display: flex;
      align-items: center;
      gap: 8px;
      position: relative;

      &.progress-editable {
        cursor: pointer;
        padding: 4px 0;

        &:hover {
          .progress-edit-icon {
            opacity: 1;
          }
        }
      }

      .progress-bar-wrapper {
        flex: 1;
        background: rgba(0, 0, 0, 0.05);
        border-radius: 4px;
        padding: 2px;
      }

      .task-progress-bar {
        border-radius: 3px;

        :deep(.q-linear-progress__track) {
          opacity: 1;
        }
      }

      .progress-edit-slider {
        :deep(.q-slider__track-container) {
          height: 8px;
          border-radius: 4px;
        }

        :deep(.q-slider__track) {
          height: 8px;
          border-radius: 4px;
        }

        :deep(.q-slider__thumb) {
          width: 16px;
          height: 16px;
        }

        :deep(.q-slider__label) {
          font-size: 11px;
          font-weight: 500;
        }
      }

      .progress-text {
        font-size: 12px;
        font-weight: 600;
        color: #424242;
        min-width: 35px;
        text-align: right;
      }

      .progress-edit-icon {
        opacity: 0;
        transition: opacity 0.2s ease;
      }
    }

    .task-description {
      .description-text {
        color: #757575;
        line-height: 1.4;
        word-break: break-word;
      }

      .show-more-btn {
        color: #1976d2;
        cursor: pointer;
        font-weight: 500;
        margin-left: 4px;
        user-select: none;

        &:hover {
          text-decoration: underline;
        }
      }
    }

    .task-actions {
      min-width: 100px;

      .action-buttons {
        display: flex;
        flex-direction: column;
        align-items: flex-end;
        gap: 4px;

        .button-row {
          display: flex;
          gap: 4px;
          margin-top: 4px;
        }
      }
    }

    .text-strike {
      text-decoration: line-through;
      opacity: 0.6;
    }
  }
}

.inline-flex {
  display: inline-flex;
  align-items: center;
}

// Dark mode specific for progress bar
.body--dark {
  .tasks-view--dark {
    .modern-task-item {
      .task-progress-container {
        .progress-bar-wrapper {
          background: rgba(255, 255, 255, 0.08);
        }

        .progress-text {
          color: #e0e0e0;
        }

        .progress-edit-icon {
          color: #9e9e9e;
        }
      }

      .task-description {
        .description-text {
          color: #9e9e9e !important;
        }

        .show-more-btn {
          color: #64b5f6;
        }
      }
    }
  }
}

// Full-Screen Slide-Up Panel
.task-panel-overlay {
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

.task-panel {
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
    max-width: 600px;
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

.slide-up-enter-from .task-panel,
.slide-up-leave-to .task-panel {
  transform: translateY(100%);

  @media (min-width: 600px) {
    transform: translateY(50px) scale(0.95);
  }
}

.slide-up-enter-to .task-panel,
.slide-up-leave-from .task-panel {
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

  .tasks-content {
    height: calc(100vh - 60px);
  }

  .modern-task-item {
    padding: 10px 6px !important;

    .task-actions {
      min-width: 90px;

      .action-buttons {
        .button-row {
          flex-direction: row;
        }
      }
    }
  }
}
</style>
