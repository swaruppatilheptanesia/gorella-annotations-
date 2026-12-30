<template>
  <div class="assignment-editor">
    <!-- Panel Header -->
    <div class="editor-header">
      <q-btn
        flat
        dense
        round
        icon="close"
        @click="handleCancel"
      />
      <div class="editor-title">
        {{ isEditMode ? 'Edit Assignment' : 'New Assignment' }}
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

    <!-- Form Content -->
    <div class="editor-content">
      <!-- Assignee Type (Add mode only) -->
      <div class="form-field" v-if="!isEditMode">
        <label class="field-label">
          <q-icon name="category" size="18px" class="q-mr-xs" />
          Assignee Type
        </label>
        <q-select
          v-model="assignmentForm.assigneeType"
          :options="assigneeTypeOptions"
          outlined
          dense
          emit-value
          map-options
          @update:model-value="handleAssigneeTypeChange"
        >
          <template v-slot:prepend>
            <q-icon name="category" />
          </template>
        </q-select>
      </div>

      <!-- Assignee Selection (Add mode only) -->
      <div class="form-field" v-if="!isEditMode">
        <label class="field-label">
          <q-icon name="person" size="18px" class="q-mr-xs" />
          Select {{ assignmentForm.assigneeType === 'USER' ? 'User' : 'Stakeholder' }}
        </label>
        <q-select
          v-model="assignmentForm.assigneeId"
          :options="filteredAssignees"
          option-value="recCode"
          option-label="name"
          emit-value
          map-options
          outlined
          dense
          use-input
          @filter="filterAssignees"
        >
          <template v-slot:prepend>
            <q-icon :name="assignmentForm.assigneeType === 'USER' ? 'person' : 'business'" />
          </template>
          <template v-slot:option="scope">
            <q-item v-bind="scope.itemProps">
              <q-item-section avatar>
                <q-avatar
                  size="32px"
                  :color="assignmentForm.assigneeType === 'USER' ? 'primary' : 'secondary'"
                  text-color="white"
                >
                  {{ scope.opt.name.charAt(0).toUpperCase() }}
                </q-avatar>
              </q-item-section>
              <q-item-section>
                <q-item-label>{{ scope.opt.name }}</q-item-label>
                <q-item-label caption v-if="assignmentForm.assigneeType === 'USER'">
                  {{ scope.opt.userRole }}
                </q-item-label>
                <q-item-label caption v-else>
                  {{ scope.opt.stakeholderType }}
                </q-item-label>
              </q-item-section>
            </q-item>
          </template>
          <template v-slot:no-option>
            <q-item>
              <q-item-section class="text-grey">
                No {{ assignmentForm.assigneeType === 'USER' ? 'users' : 'stakeholders' }} found
              </q-item-section>
            </q-item>
          </template>
        </q-select>
      </div>

      <!-- Assignment Type -->
      <div class="form-field">
        <label class="field-label">
          <q-icon name="label" size="18px" class="q-mr-xs" />
          Assignment Type
        </label>
        <q-select
          v-model="assignmentForm.assignmentType"
          :options="assignmentTypeOptions"
          outlined
          dense
          emit-value
          map-options
        >
          <template v-slot:prepend>
            <q-icon name="label" />
          </template>
        </q-select>
      </div>

      <!-- Start Date -->
      <div class="form-field">
        <label class="field-label">
          <q-icon name="event" size="18px" class="q-mr-xs" />
          Start Date
        </label>
        <q-input
          v-model="assignmentForm.startDate"
          outlined
          dense
          mask="##-##-####"
          placeholder="DD-MM-YYYY"
          :disable="isEditMode"
        >
          <template v-slot:prepend>
            <q-icon name="event" />
          </template>
          <template v-slot:append>
            <q-icon name="calendar_today" class="cursor-pointer">
              <q-popup-proxy cover transition-show="scale" transition-hide="scale">
                <q-date
                  v-model="assignmentForm.startDate"
                  mask="DD-MM-YYYY"
                  :disable="isEditMode"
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
        <label class="field-label">
          <q-icon name="event_available" size="18px" class="q-mr-xs" />
          End Date
        </label>
        <q-input
          v-model="assignmentForm.endDate"
          outlined
          dense
          mask="##-##-####"
          placeholder="DD-MM-YYYY"
        >
          <template v-slot:prepend>
            <q-icon name="event_available" />
          </template>
          <template v-slot:append>
            <q-icon name="calendar_today" class="cursor-pointer">
              <q-popup-proxy cover transition-show="scale" transition-hide="scale">
                <q-date
                  v-model="assignmentForm.endDate"
                  mask="DD-MM-YYYY"
                  :options="endDateOptions"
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

      <!-- Notes -->
      <div class="form-field">
        <label class="field-label">
          <q-icon name="notes" size="18px" class="q-mr-xs" />
          Notes
        </label>
        <q-input
          v-model="assignmentForm.notes"
          type="textarea"
          outlined
          dense
          rows="3"
          placeholder="Add notes..."
        >
          <template v-slot:prepend>
            <q-icon name="notes" />
          </template>
        </q-input>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { showError } from 'src/utils/notification'

// Props
const props = defineProps({
  nodeId: {
    type: String,
    required: true
  },
  projectUsers: {
    type: Array,
    default: () => []
  },
  existingAssignment: {
    type: Object,
    default: null
  }
})

// Emits
const emit = defineEmits(['assignment-saved', 'cancel-assignment'])

// State
const isSaving = ref(false)
const filteredAssigneeOptions = ref([])

const assignmentForm = ref({
  assigneeType: 'USER',
  assigneeId: null,
  assignmentType: 'Primary',
  startDate: '',
  endDate: '',
  notes: ''
})

// Options
const assigneeTypeOptions = [
  { label: 'User', value: 'USER' },
  { label: 'Stakeholder', value: 'STAKEHOLDER' }
]

const assignmentTypeOptions = [
  { label: 'Primary', value: 'Primary' },
  { label: 'Secondary', value: 'Secondary' },
  { label: 'Consultant', value: 'Consultant' }
]

// Computed
const isEditMode = computed(() => !!props.existingAssignment)

const isValid = computed(() => {
  if (isEditMode.value) {
    // In edit mode, just need assignment type
    return assignmentForm.value.assignmentType !== null
  }
  // In add mode, need assignee and assignment type
  return assignmentForm.value.assigneeId !== null &&
         assignmentForm.value.assignmentType !== null &&
         assignmentForm.value.startDate !== ''
})

const filteredAssignees = computed(() => {
  console.log(props.projectUsers)
  if (!props.projectUsers || props.projectUsers.length === 0) {
    return []
  }

  // Filter based on assignee type
  if (assignmentForm.value.assigneeType === 'USER') {
    return props.projectUsers
      .filter(u => u.type === 'User') // Users have userRole property
      .map(u => ({
        recCode: u.recCode,
        name: u.fullName || u.name,
        userRole: u.userRole
      }))
  } else {
    return props.projectUsers
      .filter(u => u.type === 'Stakeholder') // Stakeholders have stakeholderType property
      .map(u => ({
        recCode: u.recCode,
        name: u.companyName || u.name,
        stakeholderType: u.stakeholderType
      }))
  }
})

// Methods
const handleAssigneeTypeChange = () => {
  // Reset assignee selection when type changes
  assignmentForm.value.assigneeId = null
  filteredAssigneeOptions.value = filteredAssignees.value
}

const filterAssignees = (val, update) => {
  update(() => {
    if (val === '') {
      filteredAssigneeOptions.value = filteredAssignees.value
    } else {
      const needle = val.toLowerCase()
      filteredAssigneeOptions.value = filteredAssignees.value.filter(
        assignee => assignee.name.toLowerCase().indexOf(needle) > -1
      )
    }
  })
}

const endDateOptions = (date) => {
  if (!assignmentForm.value.startDate) return true

  // Parse start date (DD-MM-YYYY format)
  const [day, month, year] = assignmentForm.value.startDate.split('-')
  const startDate = new Date(year, month - 1, day)
  const checkDate = new Date(date)

  return checkDate >= startDate
}

const handleSave = async () => {
  if (!isValid.value) {
    showError('Please fill all required fields')
    return
  }

  isSaving.value = true

  try {
    // Convert dates from DD-MM-YYYY to YYYY-MM-DD
    const formatDateForApi = (dateStr) => {
      if (!dateStr) return null
      const [day, month, year] = dateStr.split('-')
      return `${year}-${month}-${day}`
    }

    const assignmentData = {
      nodeId: props.nodeId,
      assignmentType: assignmentForm.value.assignmentType,
      startDate: formatDateForApi(assignmentForm.value.startDate),
      endDate: formatDateForApi(assignmentForm.value.endDate),
      contractAmount: 0,
      notes: assignmentForm.value.notes || ''
    }

    if (isEditMode.value) {
      // Edit mode - only update allowed fields
      assignmentData.recCode = props.existingAssignment.recCode
    } else {
      // Add mode - include assignee info
      assignmentData.assigneeType = assignmentForm.value.assigneeType
      assignmentData.assigneeId = assignmentForm.value.assigneeId
    }

    emit('assignment-saved', assignmentData)
  } catch (error) {
    console.error('Failed to save assignment:', error)
    showError('Failed to save assignment')
  } finally {
    isSaving.value = false
  }
}

const handleCancel = () => {
  emit('cancel-assignment')
}

// Initialize form
const initializeForm = () => {
  if (props.existingAssignment) {
    // Edit mode - convert dates from YYYY-MM-DD to DD-MM-YYYY
    const formatDateForDisplay = (dateStr) => {
      if (!dateStr) return ''
      const [year, month, day] = dateStr.split('-')
      return `${day}-${month}-${year}`
    }

    assignmentForm.value = {
      assigneeType: props.existingAssignment.assigneeType,
      assigneeId: props.existingAssignment.assigneeId,
      assignmentType: props.existingAssignment.assignmentType,
      startDate: formatDateForDisplay(props.existingAssignment.startDate),
      endDate: formatDateForDisplay(props.existingAssignment.endDate),
      notes: props.existingAssignment.notes || ''
    }
  } else {
    // Add mode - reset form
    assignmentForm.value = {
      assigneeType: 'USER',
      assigneeId: null,
      assignmentType: 'Primary',
      startDate: '',
      endDate: '',
      notes: ''
    }
  }

  filteredAssigneeOptions.value = filteredAssignees.value
}

// Watch for existing assignment changes
watch(() => props.existingAssignment, () => {
  initializeForm()
}, { immediate: true })

onMounted(() => {
  initializeForm()
})
</script>

<style lang="scss" scoped>
.assignment-editor {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: white;
  overflow: hidden;
}

.editor-header {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #e0e0e0;
  background: white;
  position: sticky;
  top: 0;
  z-index: 100;
  min-height: 56px;

  .editor-title {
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

.editor-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  padding-bottom: 32px;
}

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

  :deep(.q-field__control) {
    border-radius: 8px;
  }

  :deep(.q-field__native) {
    font-size: 14px;
  }

  :deep(textarea) {
    resize: none;
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  }
}

// Dark mode support
body.body--dark {
  .assignment-editor {
    background: #1e1e1e;
  }

  .editor-header {
    background: #1e1e1e;
    border-bottom-color: #424242;

    .editor-title {
      color: #e0e0e0;
    }
  }

  .form-field {
    .field-label {
      color: #9e9e9e;
    }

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

// Responsive
@media (max-width: 599px) {
  .editor-header {
    padding: 8px 12px;

    .editor-title {
      font-size: 16px;
    }
  }

  .editor-content {
    padding: 12px;
  }
}
</style>
