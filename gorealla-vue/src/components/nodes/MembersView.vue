<template>
  <div class="members-view">
    <!-- Title Bar with Back Button -->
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
        <q-icon name="group" size="24px" class="q-mr-sm" />
        <div>
          <h6 class="title-text">Members</h6>
          <p class="subtitle-text">{{ currentNode?.nodeName || 'Node assignments' }}</p>
        </div>
      </div>
      <div class="title-actions">
        <q-btn
          flat
          round
          dense
          icon="refresh"
          @click="refreshMembers"
          :loading="isLoading"
        >
          <q-tooltip>Refresh</q-tooltip>
        </q-btn>
        <q-btn
          flat
          dense
          icon="add"
          label="Add"
          color="primary"
          @click="showAddDialog"
          :disable="!currentNode"
        />
      </div>
    </div>

    <!-- Filters Section -->
    <div class="view-filters">
      <q-input
        v-model="searchQuery"
        outlined
        dense
        placeholder="Search members..."
        class="search-input"
      >
        <template v-slot:prepend>
          <q-icon name="search" />
        </template>
        <template v-slot:append v-if="searchQuery">
          <q-icon name="close" @click="searchQuery = ''" class="cursor-pointer" />
        </template>
      </q-input>

      <div class="filter-row">
        <q-select
          v-model="selectedAssigneeType"
          :options="assigneeTypeOptions"
          outlined
          dense
          label="Type"
          class="filter-select"
          clearable
        />

        <q-select
          v-model="selectedAssignmentType"
          :options="assignmentTypeOptions"
          outlined
          dense
          label="Assignment"
          class="filter-select"
          clearable
        />
      </div>

      <div class="stats-row">
        <q-toggle
          v-model="showInherited"
          label="Show Inherited"
          color="primary"
          dense
        />

        <div class="stats-chips">
          <q-chip dense outline color="primary">
            <q-avatar color="primary" text-color="white" size="20px">{{ directCount }}</q-avatar>
            Direct
          </q-chip>
          <q-chip dense outline color="secondary" v-if="showInherited">
            <q-avatar color="secondary" text-color="white" size="20px">{{ inheritedCount }}</q-avatar>
            Inherited
          </q-chip>
        </div>
      </div>
    </div>

    <!-- Members List -->
    <div class="view-content">
      <!-- Loading State -->
      <div v-if="isLoading" class="loading-state">
        <q-spinner-dots color="primary" size="40px" />
        <p class="text-caption q-mt-md">Loading members...</p>
      </div>

      <!-- Empty State -->
      <div v-else-if="filteredMembers.length === 0" class="empty-state">
        <q-icon name="group_off" size="48px" color="grey-5" />
        <p class="text-subtitle2 q-mt-sm">No members found</p>
        <p class="text-caption text-grey-6">
          {{ searchQuery ? 'Try adjusting filters' : 'Add members to get started' }}
        </p>
      </div>

      <!-- Members List -->
      <div v-else class="members-list">
        <q-card
          v-for="member in filteredMembers"
          :key="member.recCode"
          flat
          bordered
          class="member-card"
          :class="{ 'inherited-card': !member.isDirect }"
        >
          <q-card-section class="member-content">
            <!-- Avatar and Info -->
            <div class="member-main">
              <q-avatar
                :color="getAvatarColor(member)"
                text-color="white"
                size="40px"
              >
                <q-icon
                  :name="member.assigneeType === 'USER' ? 'person' : 'business'"
                  size="20px"
                />
              </q-avatar>

              <div class="member-info">
                <div class="member-name-row">
                  <span class="member-name">{{ member.assigneeName || 'Unknown' }}</span>
                  <q-badge
                    :color="member.isDirect ? 'primary' : 'secondary'"
                    :label="member.isDirect ? 'Direct' : 'Inherited'"
                    class="assignment-badge"
                  />
                </div>

                <div class="member-chips">
                  <q-chip
                    dense
                    size="sm"
                    :color="$q.dark.isActive ? 'grey-8' : 'grey-3'"
                    :text-color="$q.dark.isActive ? 'white' : 'grey-9'"
                  >
                    {{ member.assigneeType }}
                  </q-chip>
                  <q-chip
                    dense
                    size="sm"
                    :color="$q.dark.isActive ? 'grey-8' : 'grey-3'"
                    :text-color="$q.dark.isActive ? 'white' : 'grey-9'"
                  >
                    {{ member.assignmentType }}
                  </q-chip>
                </div>

                <div class="member-dates">
                  <div class="date-row">
                    <q-icon name="event_available" size="14px" />
                    <span class="date-text">{{ formatDate(member.startDate) }}</span>
                  </div>
                  <div class="date-row">
                    <q-icon name="event_busy" size="14px" />
                    <span class="date-text">
                      {{ member.endDate ? formatDate(member.endDate) : 'Ongoing' }}
                    </span>
                  </div>
                </div>
              </div>
            </div>

            <!-- Actions -->
            <div class="member-actions">
              <q-btn
                flat
                round
                dense
                size="sm"
                icon="edit"
                color="primary"
                @click="editMember(member)"
                :disable="!member.isDirect"
              >
                <q-tooltip>{{ member.isDirect ? 'Edit' : 'Cannot edit inherited' }}</q-tooltip>
              </q-btn>
              <q-btn
                flat
                round
                dense
                size="sm"
                icon="delete"
                color="negative"
                @click="confirmDelete(member)"
                :disable="!member.isDirect"
              >
                <q-tooltip>{{ member.isDirect ? 'Delete' : 'Cannot delete inherited' }}</q-tooltip>
              </q-btn>
            </div>
          </q-card-section>
        </q-card>
      </div>
    </div>

    <!-- Full-Screen Slide-Up Panel for Add/Edit Assignment -->
    <transition name="slide-up">
      <div v-if="showAssignmentEditor" class="assignment-panel-overlay" @click.self="handleAssignmentCancel">
        <div class="assignment-panel" :class="{ 'assignment-panel--dark': $q.dark.isActive }">
          <AssignmentEditor
            :node-id="nodeId"
            :project-users="projectUsers"
            :existing-assignment="editingAssignment"
            @assignment-saved="handleAssignmentSaved"
            @cancel-assignment="handleAssignmentCancel"
          />
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useQuasar, date } from 'quasar'
import { useProjectStore } from 'stores/project'
import stakeholderService from 'src/services/api/stakeholder.service'
import { showSuccess, showError } from 'src/utils/notification'
import AssignmentEditor from './AssignmentEditor.vue'

// Composables
const $q = useQuasar()
const projectStore = useProjectStore()

// Emits
const emit = defineEmits(['back'])

// Props
const props = defineProps({
  nodeId: {
    type: String,
    required: true
  },
  projectUsers: {
    type: Array,
    default: () => []
  }
})

// State
const searchQuery = ref('')
const selectedAssigneeType = ref(null)
const selectedAssignmentType = ref(null)
const showInherited = ref(true)
const isLoading = ref(false)
const showAssignmentEditor = ref(false)
const editingAssignment = ref(null)

// Options
const assigneeTypeOptions = ['USER', 'STAKEHOLDER']
const assignmentTypeOptions = ['Primary', 'Secondary', 'Consultant']

// Computed
const currentNode = computed(() => projectStore.currentNode)
const allMembers = computed(() => projectStore.nodeAssignmentsWithInheritance || [])
const directCount = computed(() => allMembers.value.filter(m => m.isDirect).length)
const inheritedCount = computed(() => allMembers.value.filter(m => !m.isDirect).length)

const filteredMembers = computed(() => {
  let members = [...allMembers.value]

  if (!showInherited.value) {
    members = members.filter(m => m.isDirect)
  }

  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    members = members.filter(m =>
      m.assigneeName?.toLowerCase().includes(query) ||
      m.assigneeDisplayName?.toLowerCase().includes(query)
    )
  }

  if (selectedAssigneeType.value) {
    members = members.filter(m => m.assigneeType === selectedAssigneeType.value)
  }

  if (selectedAssignmentType.value) {
    members = members.filter(m => m.assignmentType === selectedAssignmentType.value)
  }

  // HITS 2025.11.16 added filter to return
  return members.filter(m => m.activeFlag === true)
})

// Methods
const handleBack = () => {
  emit('back')
}

const loadMembers = async () => {
  if (!props.nodeId) return

  isLoading.value = true
  try {
    await projectStore.fetchNodeAssignmentsWithInheritance(props.nodeId)
  } catch (error) {
    console.error('Load members error:', error)
    $q.notify({
      type: 'negative',
      message: 'Failed to load members',
      caption: error.message || 'Unknown error'
    })
  } finally {
    isLoading.value = false
  }
}

const refreshMembers = async () => {
  await loadMembers()
  $q.notify({
    type: 'positive',
    message: 'Members refreshed',
    icon: 'check'
  })
}

const getAvatarColor = (member) => {
  if (member.assigneeType === 'USER') {
    return member.isDirect ? 'primary' : 'blue-7'
  }
  return member.isDirect ? 'secondary' : 'purple-7'
}

const showAddDialog = () => {
  editingAssignment.value = null
  showAssignmentEditor.value = true
}

const editMember = (member) => {
  if (!member.isDirect) return

  editingAssignment.value = member
  showAssignmentEditor.value = true
}

const handleAssignmentSaved = async (assignmentData) => {
  try {
    if (assignmentData.recCode) {
      // Update existing assignment
      const response = await stakeholderService.updateAssignment(assignmentData.recCode, assignmentData)
      if (response.success) {
        showSuccess('Assignment updated successfully')
      }
    } else {
      // Create new assignment
      const response = await stakeholderService.createUnifiedAssignment(assignmentData)
      if (response.success) {
        showSuccess('Assignment created successfully')
      }
    }

    showAssignmentEditor.value = false
    editingAssignment.value = null
    await loadMembers()
  } catch (error) {
    console.error('Failed to save assignment:', error)
    showError('Failed to save assignment')
  }
}

const handleAssignmentCancel = () => {
  showAssignmentEditor.value = false
  editingAssignment.value = null
}

const confirmDelete = (member) => {
  if (!member.isDirect) return

  $q.dialog({
    title: 'Confirm Delete',
    message: `Remove ${member.assigneeName} from this node?`,
    cancel: true,
    persistent: true,
    color: 'negative'
  }).onOk(async () => {
    await deleteMember(member)
  })
}

const deleteMember = async (member) => {
  try {
    await projectStore.deleteAssignment(member.recCode, props.nodeId)
    $q.notify({
      type: 'positive',
      message: `${member.assigneeName} removed`,
      icon: 'check'
    })
    await loadMembers()
  } catch (error) {
    console.error('Delete member error:', error)
  }
}

const formatDate = (dateValue) => {
  if (!dateValue) return 'N/A'
  try {
    return date.formatDate(dateValue, 'MMM DD, YYYY')
  // eslint-disable-next-line no-unused-vars
  } catch (error) {
    return 'Invalid'
  }
}

// Lifecycle
onMounted(() => {
  loadMembers()
})

watch(() => props.nodeId, () => {
  loadMembers()
})
</script>

<style lang="scss" scoped>
.members-view {
  display: flex;
  flex-direction: column;
  height: 100%;
  background-color: var(--q-background);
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

.view-filters {
  padding: 12px 16px;
  border-bottom: 1px solid var(--q-border-color);
  display: flex;
  flex-direction: column;
  gap: 10px;

  .search-input {
    width: 100%;
  }

  .filter-row {
    display: flex;
    gap: 8px;

    .filter-select {
      flex: 1;
    }
  }

  .stats-row {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .stats-chips {
      display: flex;
      gap: 6px;
    }
  }
}

.view-content {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  text-align: center;
  padding: 24px;
}

.members-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.member-card {
  transition: all 0.2s ease;

  &:hover {
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }

  &.inherited-card {
    border-left: 3px solid var(--q-secondary);
  }

  &:not(.inherited-card) {
    border-left: 3px solid var(--q-primary);
  }
}

.member-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 10px !important;
}

.member-main {
  display: flex;
  gap: 10px;
  flex: 1;
}

.member-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
}

.member-name-row {
  display: flex;
  align-items: center;
  gap: 6px;

  .member-name {
    font-size: 13px;
    font-weight: 600;
  }

  .assignment-badge {
    font-size: 9px;
  }
}

.member-chips {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.member-dates {
  display: flex;
  flex-direction: column;
  gap: 3px;
  font-size: 11px;
  color: var(--q-text-secondary);

  .date-row {
    display: flex;
    align-items: center;
    gap: 4px;

    .date-text {
      font-size: 10px;
    }
  }
}

.member-actions {
  display: flex;
  gap: 2px;
}

// Full-Screen Slide-Up Panel
.assignment-panel-overlay {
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

.assignment-panel {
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

.slide-up-enter-from .assignment-panel,
.slide-up-leave-to .assignment-panel {
  transform: translateY(100%);

  @media (min-width: 600px) {
    transform: translateY(50px) scale(0.95);
  }
}

.slide-up-enter-to .assignment-panel,
.slide-up-leave-from .assignment-panel {
  transform: translateY(0) scale(1);
}

// Dark mode
body.body--dark {
  .member-card {
    &:hover {
      box-shadow: 0 2px 8px rgba(255, 255, 255, 0.1);
    }
  }
}
</style>
