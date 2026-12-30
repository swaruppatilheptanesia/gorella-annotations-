<template>
  <q-drawer
    v-model="isOpen"
    side="right"
    :width="drawerWidth"
    :breakpoint="768"
    bordered
    overlay
    class="property-drawer"
  >
    <!-- Header Bar -->
    <q-bar class="drawer-header-bar">
      <q-icon :name="nodeIcon" :color="iconColor" size="32px" />
      <div class="q-ml-sm">
        <div class="text-weight-medium text-h6">{{ nodeName }}</div>
        <div class="text-caption text-grey-6">{{ nodeType }}</div>
      </div>
      <q-space />

      <!-- Combined Upload/Camera Button -->
      <q-btn
        :icon="isNativePlatform ? 'photo_camera' : 'cloud_upload'"
        flat
        round
        size="md"
        @click="handleUploadClick"
        class="q-mr-sm"
      >
        <q-tooltip>{{ isNativePlatform ? 'Camera & Upload' : 'Upload Files' }}</q-tooltip>
      </q-btn>

      <!-- Hidden File Input -->
      <input
        ref="fileInput"
        type="file"
        multiple
        accept="image/*,video/*,audio/*,.pdf,.doc,.docx,.xls,.xlsx"
        style="display: none"
        @change="handleFileSelection"
      />

      <q-btn
        icon="close"
        flat
        round
        size="md"
        @click="handleClose"
      />
    </q-bar>

    <!-- Progress Section -->
    <div v-if="completionPercentage !== null" class="progress-section q-px-md q-py-md">
      <div class="progress-label">
        <span class="text-body2">Progress</span>
        <span class="text-weight-bold text-h6">{{ completionPercentage }}%</span>
      </div>
      <q-linear-progress
        :value="completionPercentage / 100"
        color="positive"
        track-color="grey-3"
        size="10px"
        rounded
        class="q-mt-sm"
      />
    </div>

    <!-- Tabs -->
    <q-tabs
      v-model="activeTab"
      active-color="primary"
      indicator-color="primary"
      align="justify"
      class="modern-tabs"
    >
      <q-tab name="basic" icon="tune" label="Basic" />

      <q-tab name="tasks" icon="task_alt" label="Tasks">
        <q-spinner-dots
          v-if="isPreloadingTasks"
          size="18px"
          color="primary"
          class="q-ml-xs"
        />
        <q-badge
          v-else-if="taskCount > 0"
          color="primary"
          floating
          rounded
        >
          {{ taskCount }}
        </q-badge>
      </q-tab>

      <q-tab name="notes" icon="sticky_note_2" label="Notes">
        <q-spinner-dots
          v-if="isPreloadingNotes"
          size="18px"
          color="primary"
          class="q-ml-xs"
        />
        <q-badge
          v-else-if="noteCount > 0"
          color="primary"
          floating
          rounded
        >
          {{ noteCount }}
        </q-badge>
      </q-tab>

      <q-tab name="gallery" icon="collections" label="Gallery">
        <q-spinner-dots
          v-if="isPreloadingGallery"
          size="18px"
          color="primary"
          class="q-ml-xs"
        />
        <q-badge
          v-else-if="galleryCount > 0"
          color="primary"
          floating
          rounded
        >
          {{ galleryCount }}
        </q-badge>
      </q-tab>

      <q-tab name="stakeholders" icon="groups" label="Stakeholders">
        <q-spinner-dots
          v-if="isPreloadingStakeholders"
          size="18px"
          color="primary"
          class="q-ml-xs"
        />
        <q-badge
          v-else-if="stakeholderCount > 0"
          color="primary"
          floating
          rounded
        >
          {{ stakeholderCount }}
        </q-badge>
      </q-tab>
    </q-tabs>

    <q-separator />

    <!-- Tab Panels -->
    <q-tab-panels
      v-model="activeTab"
      animated
      transition-prev="slide-right"
      transition-next="slide-left"
      class="tab-panels"
    >
      <!-- Basic Tab -->
      <q-tab-panel name="basic" class="q-pa-md">
        <div v-if="isLoadingProperties" class="text-center q-pa-xl">
          <q-spinner-dots size="50px" color="primary" />
        </div>

        <div v-else class="basic-properties">
          <!-- Date Fields -->
          <div class="property-group q-mb-lg">
            <div class="property-label q-mb-sm">
              <q-icon name="event" size="20px" class="q-mr-xs" />
              <span class="text-weight-medium">Timeline</span>
            </div>
            <div class="row q-col-gutter-md">
              <div class="col-6">
                <q-input
                  v-model="nodeData.startDate"
                  label="Start Date"
                  outlined
                  dense
                  mask="##-##-####"
                  :rules="[val => !val || /^\d{2}-\d{2}-\d{4}$/.test(val) || 'Invalid date']"
                  @update:model-value="handlePropertyChange('startDate', $event)"
                >
                  <template v-slot:prepend>
                    <q-icon name="calendar_today" size="20px" />
                  </template>
                  <template v-slot:append>
                    <q-icon name="event" class="cursor-pointer" size="20px">
                      <q-popup-proxy cover transition-show="scale" transition-hide="scale">
                        <q-date
                          v-model="nodeData.startDate"
                          mask="DD-MM-YYYY"
                          format="DD-MM-YYYY"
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

              <div class="col-6">
                <q-input
                  v-model="nodeData.endDate"
                  label="End Date"
                  outlined
                  dense
                  mask="##-##-####"
                  :rules="[val => !val || /^\d{2}-\d{2}-\d{4}$/.test(val) || 'Invalid date']"
                  @update:model-value="handlePropertyChange('endDate', $event)"
                >
                  <template v-slot:prepend>
                    <q-icon name="event_available" size="20px" />
                  </template>
                  <template v-slot:append>
                    <q-icon name="event" class="cursor-pointer" size="20px">
                      <q-popup-proxy cover transition-show="scale" transition-hide="scale">
                        <q-date
                          v-model="nodeData.endDate"
                          mask="DD-MM-YYYY"
                          format="DD-MM-YYYY"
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
            </div>
          </div>

          <!-- Priority & Status -->
          <div class="property-group q-mb-lg">
            <div class="property-label q-mb-sm">
              <q-icon name="flag" size="20px" class="q-mr-xs" />
              <span class="text-weight-medium">Status & Priority</span>
            </div>
            <div class="row q-col-gutter-md">
              <div class="col-6">
                <q-select
                  v-model="nodeData.priority"
                  label="Priority"
                  :options="priorityOptions"
                  outlined
                  dense
                  emit-value
                  map-options
                  @update:model-value="handlePropertyChange('priority', $event)"
                >
                  <template v-slot:prepend>
                    <q-icon name="priority_high" size="20px" />
                  </template>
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

              <div class="col-6">
                <q-select
                  v-model="nodeData.status"
                  label="Status"
                  :options="statusOptions"
                  outlined
                  dense
                  emit-value
                  map-options
                  @update:model-value="handlePropertyChange('status', $event)"
                >
                  <template v-slot:prepend>
                    <q-icon name="radio_button_checked" size="20px" />
                  </template>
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

          <!-- Budget -->
          <div class="property-group q-mb-lg">
            <div class="property-label q-mb-sm">
              <q-icon name="account_balance_wallet" size="20px" class="q-mr-xs" />
              <span class="text-weight-medium">Budget</span>
            </div>
            <q-input
              v-model.number="nodeData.budgetAmount"
              label="Budgeted Amount"
              outlined
              dense
              type="number"
              prefix="₹"
              :rules="[val => val >= 0 || 'Amount must be positive']"
              @update:model-value="handlePropertyChange('budgetAmount', $event)"
            >
              <template v-slot:prepend>
                <q-icon name="currency_rupee" size="20px" />
              </template>
            </q-input>
          </div>

          <!-- Description -->
          <div class="property-group q-mb-lg">
            <div class="property-label q-mb-sm">
              <q-icon name="description" size="20px" class="q-mr-xs" />
              <span class="text-weight-medium">Description</span>
            </div>
            <q-input
              v-model="nodeData.nodeDescription"
              label="Description"
              outlined
              dense
              type="textarea"
              rows="4"
              @update:model-value="handlePropertyChange('nodeDescription', $event)"
            >
              <template v-slot:prepend>
                <q-icon name="notes" size="20px" />
              </template>
            </q-input>
          </div>

          <!-- Custom Properties -->
          <div v-if="customProperties.length > 0" class="property-group">
            <div class="property-label q-mb-sm">
              <q-icon name="settings" size="20px" class="q-mr-xs" />
              <span class="text-weight-medium">Additional Properties</span>
            </div>
            <div class="row q-col-gutter-md">
              <div
                v-for="prop in customProperties"
                :key="prop.recCode"
                class="col-12"
                :class="prop.dataType === 'BOOLEAN' ? 'col-sm-6' : ''"
              >
                <component
                  :is="getPropertyComponent(prop.dataType)"
                  v-model="customPropertyValues[prop.recCode]"
                  :label="prop.propertyName"
                  :options="prop.listValues"
                  outlined
                  dense
                  @update:model-value="handleCustomPropertyChange(prop.recCode, $event)"
                />
              </div>
            </div>
          </div>
        </div>
      </q-tab-panel>

      <!-- Tasks Tab -->
      <q-tab-panel name="tasks" class="q-pa-md task-panel">
        <div v-if="isLoadingTasks" class="text-center q-pa-xl">
          <q-spinner-dots size="50px" color="primary" />
        </div>

        <div v-else-if="tasks.length === 0" class="empty-state text-center q-pa-xl">
          <q-icon name="assignment" size="80px" color="grey-4" />
          <p class="text-h6 text-grey-6 q-mt-md q-mb-none">No tasks yet</p>
          <p class="text-caption text-grey-5">Create your first task to get started</p>
        </div>

        <q-list v-else separator class="tasks-list">
          <q-item
            v-for="task in tasks"
            :key="task.recCode"
            clickable
            class="modern-task-item"
            @click="editTask(task)"
          >
            <q-item-section avatar>
              <q-checkbox
                :model-value="task.status === 'Completed'"
                @update:model-value="toggleTaskStatus(task)"
                size="lg"
                color="positive"
              />
            </q-item-section>

            <q-item-section>
              <q-item-label
                :class="{ 'text-strike text-grey-6': task.status === 'Completed' }"
                class="text-body1"
              >
                {{ task.taskName }}
              </q-item-label>
              <q-item-label caption class="q-mt-xs">
                <span v-if="task.assignedToName" class="inline-flex items-center">
                  <q-icon name="person" size="16px" class="q-mr-xs" />
                  {{ task.assignedToName }}
                </span>
                <span v-if="task.dueDate" class="inline-flex items-center q-ml-md">
                  <q-icon name="event" size="16px" class="q-mr-xs" />
                  {{ formatDate(task.dueDate) }}
                </span>
              </q-item-label>
            </q-item-section>

            <q-item-section side class="task-badges">
              <div class="column items-end q-gutter-xs">
                <q-chip
                  :color="getStatusColor(task.status)"
                  text-color="white"
                  size="sm"
                  dense
                >
                  {{ task.status }}
                </q-chip>
                <q-chip
                  :color="getPriorityColor(task.priority)"
                  text-color="white"
                  size="sm"
                  dense
                >
                  {{ task.priority }}
                </q-chip>
              </div>
            </q-item-section>
          </q-item>
        </q-list>

        <!-- FAB for Add Task -->
        <q-page-sticky position="bottom-right" :offset="[18, 18]">
          <q-btn
            fab
            icon="add"
            color="primary"
            @click="showAddTaskDialog = true"
            size="lg"
          >
            <q-tooltip>Add Task</q-tooltip>
          </q-btn>
        </q-page-sticky>
      </q-tab-panel>

      <!-- Notes Tab -->
      <q-tab-panel name="notes" class="q-pa-md notes-panel">
        <div v-if="isLoadingNotes" class="text-center q-pa-xl">
          <q-spinner-dots size="50px" color="primary" />
        </div>

        <div v-else-if="notes.length === 0" class="empty-state text-center q-pa-xl">
          <q-icon name="sticky_note_2" size="80px" color="grey-4" />
          <p class="text-h6 text-grey-6 q-mt-md q-mb-none">No notes yet</p>
          <p class="text-caption text-grey-5">Create your first note to get started</p>
        </div>

        <div v-else class="notes-list q-pb-xl">
          <q-card
            v-for="(note, index) in notes"
            :key="note.recCode"
            class="modern-note-card q-mb-md"
            flat
            bordered
          >
            <q-card-section>
              <!-- Note Header -->
              <div class="note-header q-mb-sm">
                <div class="note-meta">
                  <div class="note-author-info">
                    <q-avatar size="32px" color="primary" text-color="white">
                      <q-icon name="person" size="18px" />
                    </q-avatar>
                    <div class="q-ml-sm">
                      <div class="text-weight-medium text-body2">
                        {{ note.insertUserName || 'Unknown User' }}
                      </div>
                      <div class="text-caption text-grey-6">
                        {{ formatDateTime(note.insertDate) }}
                      </div>
                    </div>
                  </div>
                </div>

                <div class="note-actions">
                  <q-btn
                    icon="edit"
                    size="md"
                    flat
                    round
                    :disable="!canEditNoteWithTimestamp(note, index)"
                    :color="canEditNoteWithTimestamp(note, index) ? 'primary' : 'grey-5'"
                    @click.stop="editNote(note)"
                  >
                    <q-tooltip>{{ getEditTooltipText(note, index) }}</q-tooltip>
                  </q-btn>
                  <q-btn
                    icon="delete"
                    size="md"
                    flat
                    round
                    @click.stop="deleteNote(note)"
                    :disable="!canEditNoteWithTimestamp(note, index)"
                    :color="canEditNoteWithTimestamp(note, index) ? 'negative' : 'grey-5'"
                  >
                    <q-tooltip>
                      {{ canEditNoteWithTimestamp(note, index) ? 'Delete note' : getEditTooltipText(note, index) }}
                    </q-tooltip>
                  </q-btn>
                </div>
              </div>

              <!-- Note Subject -->
              <div v-if="note.subject" class="note-subject text-weight-medium text-body1 q-mb-sm">
                {{ note.subject }}
              </div>

              <!-- Note Content -->
              <div class="note-content-container">
                <div
                  class="note-content text-body2"
                  v-html="getDisplayContent(note)"
                ></div>

                <!-- More/Less Button -->
                <div
                  v-if="isContentTruncated(note.noteContent)"
                  class="note-expand-controls q-mt-sm"
                >
                  <q-btn
                    :label="isNoteExpanded(note.recCode) ? 'Show less' : 'Show more'"
                    size="sm"
                    flat
                    dense
                    color="primary"
                    @click="toggleNoteExpansion(note.recCode)"
                  />
                </div>
              </div>

              <!-- Mentions Display -->
              <div v-if="note.mentions && note.mentions.length > 0" class="note-mentions q-mt-md">
                <div class="text-caption text-grey-6 q-mb-xs">Mentioned:</div>
                <div class="mentions-chips">
                  <q-chip
                    v-for="mention in note.mentions"
                    :key="mention.recCode"
                    size="sm"
                    color="primary"
                    text-color="white"
                    icon="alternate_email"
                    class="q-mr-xs q-mb-xs"
                  >
                    {{ mention.name }}
                  </q-chip>
                </div>
              </div>

              <!-- Note Badges -->
              <div v-if="note.noteType !== 'General' || note.isImportant" class="note-badges q-mt-md">
                <q-chip
                  v-if="note.noteType !== 'General'"
                  :label="note.noteType"
                  size="sm"
                  color="grey-3"
                  text-color="grey-8"
                />
                <q-chip
                  v-if="note.isImportant"
                  label="Important"
                  size="sm"
                  color="orange"
                  text-color="white"
                  icon="star"
                />
                <q-chip
                  v-if="note.isPrivate"
                  label="Private"
                  size="sm"
                  color="purple"
                  text-color="white"
                  icon="lock"
                />
              </div>
            </q-card-section>
          </q-card>
        </div>

        <!-- FAB for Add Note -->
        <q-page-sticky position="bottom-right" :offset="[18, 18]">
          <q-btn
            fab
            icon="add"
            color="primary"
            @click="showAddNoteDialog = true"
            size="lg"
          >
            <q-tooltip>Add Note</q-tooltip>
          </q-btn>
        </q-page-sticky>
      </q-tab-panel>

      <!-- Gallery Tab -->
      <q-tab-panel name="gallery" class="q-pa-none gallery-panel" style="height: 100%;">
        <InstaGallery
          :node-id="nodeId"
        />

        <!-- FAB for Gallery Upload/Camera -->
        <q-page-sticky position="bottom-right" :offset="[18, 18]">
          <q-btn
            fab
            :icon="isNativePlatform ? 'photo_camera' : 'cloud_upload'"
            color="primary"
            @click="handleUploadClick"
            size="lg"
          >
            <q-tooltip>{{ isNativePlatform ? 'Camera & Upload' : 'Upload Files' }}</q-tooltip>
          </q-btn>
        </q-page-sticky>
      </q-tab-panel>

      <!-- Stakeholders Tab -->
      <q-tab-panel name="stakeholders" class="q-pa-md stakeholder-panel">
        <StakeholderAssignmentTab
          :node-id="nodeId"
          @assignments-loaded="handleAssignmentsLoaded"
          @assignments-error="handleAssignmentsError"
        />
      </q-tab-panel>
    </q-tab-panels>

    <!-- Task Dialog - Modernized -->
    <q-dialog v-model="showAddTaskDialog" persistent>
      <q-card style="min-width: 350px; max-width: 500px; width: 90vw;">
        <q-card-section class="row items-center q-pb-none">
          <div class="text-h6">{{ editingTask ? 'Edit Task' : 'Add Task' }}</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-separator class="q-mt-md" />

        <q-card-section class="q-pt-md">
          <q-input
            v-model="taskForm.taskName"
            label="Task Name"
            outlined
            dense
            :rules="[val => !!val || 'Task name is required']"
          >
            <template v-slot:prepend>
              <q-icon name="assignment" size="20px" />
            </template>
          </q-input>

          <q-input
            v-model="taskForm.taskDescription"
            label="Description"
            outlined
            dense
            type="textarea"
            rows="3"
            class="q-mt-md"
          >
            <template v-slot:prepend>
              <q-icon name="notes" size="20px" />
            </template>
          </q-input>

          <div class="row q-col-gutter-sm q-mt-sm">
            <div class="col-6">
              <q-select
                v-model="taskForm.priority"
                label="Priority"
                :options="priorityOptions"
                outlined
                dense
                emit-value
                map-options
              >
                <template v-slot:prepend>
                  <q-icon name="priority_high" size="20px" />
                </template>
              </q-select>
            </div>
            <div class="col-6">
              <q-select
                v-model="taskForm.status"
                label="Status"
                :options="statusOptions"
                outlined
                dense
                emit-value
                map-options
              >
                <template v-slot:prepend>
                  <q-icon name="radio_button_checked" size="20px" />
                </template>
              </q-select>
            </div>
          </div>

          <q-select
            v-model="taskForm.assignedToId"
            label="Assign To"
            :options="userOptions"
            option-value="recCode"
            option-label="name"
            emit-value
            map-options
            outlined
            dense
            class="q-mt-md"
            use-input
            @filter="filterUsers"
          >
            <template v-slot:prepend>
              <q-icon name="person" size="20px" />
            </template>
            <template v-slot:option="scope">
              <q-item
                v-bind="scope.itemProps"
                v-on="scope.itemHandlers"
              >
                <q-item-section>
                  <q-item-label>{{ scope.opt.name }}</q-item-label>
                  <q-item-label caption>{{ scope.opt.userRole }}</q-item-label>
                </q-item-section>
              </q-item>
            </template>
          </q-select>

          <q-input
            v-model="taskForm.dueDate"
            label="Due Date"
            outlined
            dense
            mask="##-##-####"
            class="q-mt-md"
          >
            <template v-slot:prepend>
              <q-icon name="event" size="20px" />
            </template>
            <template v-slot:append>
              <q-icon name="calendar_today" class="cursor-pointer" size="20px">
                <q-popup-proxy cover transition-show="scale" transition-hide="scale">
                  <q-date
                    v-model="taskForm.dueDate"
                    mask="DD-MM-YYYY"
                    format="DD-MM-YYYY"
                  >
                    <div class="row items-center justify-end">
                      <q-btn v-close-popup label="Close" color="primary" flat />
                    </div>
                  </q-date>
                </q-popup-proxy>
              </q-icon>
            </template>
          </q-input>
        </q-card-section>

        <q-separator />

        <q-card-actions align="right" class="q-pa-md">
          <q-btn flat label="Cancel" @click="cancelTaskEdit" />
          <q-btn unelevated label="Save" color="primary" @click="saveTask" />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- Note Dialog - Modernized -->
    <q-dialog v-model="showAddNoteDialog" persistent>
      <q-card style="min-width: 350px; max-width: 700px; width: 90vw;">
        <q-card-section class="row items-center q-pb-none">
          <div class="text-h6">{{ editingNote ? 'Edit Note' : 'Add Note' }}</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-separator class="q-mt-md" />

        <q-card-section style="max-height: 70vh" class="scroll">
          <NoteEditor
            :users="projectUsers"
            v-model="currentNoteData"
            :existing-note="editingNote"
            :readonly="editingNote && !canEditNote(editingNote)"
            @save-note="handleNoteSave"
            @cancel-note="handleNoteCancel"
            @note-changed="handleNoteChange"
          />
        </q-card-section>
      </q-card>
    </q-dialog>

    <!-- Camera Options Dialog -->
    <q-dialog v-model="showCameraOptions">
      <q-card style="min-width: 300px">
        <q-card-section class="row items-center q-pb-none">
          <div class="text-h6">Camera Options</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-separator class="q-mt-md" />

        <q-card-section class="q-pt-none">
          <q-list>
            <q-item clickable v-close-popup @click="captureFromCamera">
              <q-item-section avatar>
                <q-icon name="photo_camera" color="primary" size="28px" />
              </q-item-section>
              <q-item-section>
                <q-item-label>Take Photo</q-item-label>
                <q-item-label caption>Capture a new photo</q-item-label>
              </q-item-section>
            </q-item>

            <q-separator />

            <q-item clickable v-close-popup @click="recordVideo">
              <q-item-section avatar>
                <q-icon name="videocam" color="negative" size="28px" />
              </q-item-section>
              <q-item-section>
                <q-item-label>Record Video</q-item-label>
                <q-item-label caption>Record video with flag markers</q-item-label>
              </q-item-section>
            </q-item>

            <q-separator />

            <q-item clickable v-close-popup @click="captureFromGallery">
              <q-item-section avatar>
                <q-icon name="photo_library" color="accent" size="28px" />
              </q-item-section>
              <q-item-section>
                <q-item-label>Photo Library</q-item-label>
                <q-item-label caption>Choose from gallery</q-item-label>
              </q-item-section>
            </q-item>

            <q-separator />

            <q-item clickable v-close-popup @click="triggerFileUpload">
              <q-item-section avatar>
                <q-icon name="cloud_upload" color="primary" size="28px" />
              </q-item-section>
              <q-item-section>
                <q-item-label>Upload Files</q-item-label>
                <q-item-label caption>Choose files to upload</q-item-label>
              </q-item-section>
            </q-item>
          </q-list>
        </q-card-section>
      </q-card>
    </q-dialog>

    <!-- Media Viewer -->
    <MediaViewer
      v-if="showMediaViewer"
      v-model="showMediaViewer"
      :item="selectedViewItem"
      :project-users="projectUsers"
      @navigate="handleViewerNavigate"
      @close="handleViewerClose"
      @delete="handleItemDelete"
      @edit="handleItemEdit"
    />

    <!-- Camera Capture Dialog -->
    <CameraCaptureDialog
      v-if="showCameraCaptureDialog"
      v-model="showCameraCaptureDialog"
      :image-data="capturedImageData"
      :node-id="props.nodeId"
      :project-users="projectUsers"
      @saved="handleCameraCaptureSaved"
      @close="handleCameraCaptureClose"
    />

    <!-- Video Recording Dialog -->
    <VideoRecordingDialog
      v-if="showVideoRecordingDialog"
      v-model="showVideoRecordingDialog"
      :node-id="nodeId"
      :project-users="projectUsers"
      @saved="handleVideoSaved"
      @close="handleVideoRecordingClose"
    />
  </q-drawer>
</template>

<script setup>
import { ref, computed, watch, onBeforeUnmount, nextTick } from 'vue'
import { useQuasar } from 'quasar'
import { useGalleryStore } from 'stores/gallery'
import { useProjectStore } from 'stores/project'
import projectService from 'src/services/api/project.service'
import taskService from 'src/services/api/task.service'
import noteService from 'src/services/api/note.service'
import propertyService from 'src/services/api/property.service'
import { useAuthStore } from 'stores/auth'
import { showSuccess, showError } from 'src/utils/notification'
import { Capacitor } from '@capacitor/core'
import { Camera, CameraResultType, CameraSource, CameraDirection } from '@capacitor/camera'
import { api } from 'src/boot/axios'
import { API_ENDPOINTS } from 'src/constants/api.constants'
import { GALLERY_MEDIA_TYPES, GALLERY_CATEGORIES } from 'src/utils/file'
import InstaGallery from './InstaGallery.vue'
import StakeholderAssignmentTab from './StakeholderAssignmentTab.vue'
import NoteEditor from './NoteEditorOld.vue'
import MediaViewer from './MediaViewer.vue'
import CameraCaptureDialog from './CameraCaptureDialog.vue'
import VideoRecordingDialog from './VideoRecordingDialog.vue'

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
  nodeType: {
    type: String,
    default: ''
  },
  nodeTypeId: {
    type: String,
    default: null
  },
  nodeIcon: {
    type: String,
    default: 'folder'
  },
  iconColor: {
    type: String,
    default: 'primary'
  },
  completionPercentage: {
    type: Number,
    default: null
  },
  modelValue: {
    type: Boolean,
    default: false
  },
  initialTab: {
    type: String,
    default: 'basic',
    validator: (value) => ['basic', 'tasks', 'notes', 'gallery', 'stakeholders'].includes(value)
  },
  projectUsers: {
    type: Array,
    default: () => []
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'node-updated'])

// Composables
const $q = useQuasar()
const authStore = useAuthStore()
const galleryStore = useGalleryStore()
const projectStore = useProjectStore()

// Drawer state
const isOpen = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// Auto-save handling
const autoSaveTimer = ref(null)
const pendingChanges = ref({})

// Screen size based drawer width
const drawerWidth = computed(() => {
  if ($q.screen.lt.sm) return $q.screen.width
  if ($q.screen.lt.md) return 400
  return 500
})

// Tab state
const activeTab = ref(props.initialTab)

// Basic properties data
const isLoadingProperties = ref(false)
const nodeData = ref({
  startDate: '',
  endDate: '',
  priority: 'Medium',
  status: 'Not Started',
  budgetAmount: 0,
  nodeDescription: ''
})

// Custom properties
const customProperties = ref([])
const customPropertyValues = ref({})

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

// Tasks data
const isLoadingTasks = ref(false)
const tasks = ref([])
const taskCount = computed(() => tasks.value.length)
const showAddTaskDialog = ref(false)
const editingTask = ref(null)
const taskForm = ref({
  taskName: '',
  taskDescription: '',
  priority: 'Medium',
  status: 'Not Started',
  assignedToId: null,
  assigneeType: 'User',
  dueDate: ''
})

// Notes data
const isLoadingNotes = ref(false)
const notes = ref([])
const noteCount = computed(() => notes.value.length)
const showAddNoteDialog = ref(false)
const editingNote = ref(null)
const currentNoteData = ref({
  subject: '',
  noteContent: '',
  mentions: []
})
const expandedNotes = ref(new Set())
const TRUNCATE_WORDS = 50

// Gallery data
const isPreloadingGallery = ref(false)
const galleryCount = computed(() => {
  return galleryStore.gallerySummary?.totalCount || 0
})

// Stakeholder assignment data
const isPreloadingStakeholders = ref(false)
const stakeholderCount = computed(() => {
  return assignments.value.length
})
const assignments = ref([])

// Users for assignment
const userOptions = ref([])
const filteredUserOptions = ref([])

// Preloading
const isPreloadingNotes = ref(false)
const isPreloadingTasks = ref(false)
const preloadErrors = ref({
  notes: false,
  tasks: false,
  gallery: false
})

// Upload/Camera functionality
const fileInput = ref(null)
const showCameraOptions = ref(false)
const showMediaViewer = ref(false)
const showCameraCaptureDialog = ref(false)
const showVideoRecordingDialog = ref(false)
const selectedViewItem = ref(null)
const capturedImageData = ref(null)

// Platform detection
const isNativePlatform = computed(() => Capacitor.isNativePlatform())

// Preloading functions
const preloadGallery = async () => {
  if (galleryStore.galleryItems.length > 0 && galleryStore.currentNodeId === props.nodeId) {
    return
  }

  isPreloadingGallery.value = true
  preloadErrors.value.gallery = false

  try {
    galleryStore.setCurrentNode(props.nodeId)
    await galleryStore.loadGallerySummary()
  } catch (error) {
    console.error('Failed to preload gallery:', error)
    preloadErrors.value.gallery = true
  } finally {
    isPreloadingGallery.value = false
  }
}

const preloadStakeholders = async () => {
  if (assignments.value.length > 0) return

  isPreloadingStakeholders.value = true
  preloadErrors.value.stakeholders = false

  try {
    const assignmentData = await projectStore.fetchNodeAssignments(props.nodeId)
    assignments.value = assignmentData
  } catch (error) {
    console.error('Failed to preload stakeholder assignments:', error)
    preloadErrors.value.stakeholders = true
  } finally {
    isPreloadingStakeholders.value = false
  }
}

// Upload/Camera Methods
const isPdfFile = (file) => {
  return file.type === 'application/pdf' || file.name.toLowerCase().endsWith('.pdf')
}

const handleUploadClick = () => {
  if (isNativePlatform.value) {
    showCameraOptions.value = true
  } else {
    triggerFileUpload()
  }
}

const triggerFileUpload = () => {
  fileInput.value?.click()
}

const handleFileSelection = (event) => {
  const files = Array.from(event.target.files)
  if (files.length > 0) {
    processFiles(files)
  }
  event.target.value = ''
}

const processFiles = async (files) => {
  const pdfFiles = files.filter(file => isPdfFile(file))
  const imageFiles = files.filter(file => file.type.startsWith('image/'))
  const videoFiles = files.filter(file => file.type.startsWith('video/'))
  const audioFiles = files.filter(file => file.type.startsWith('audio/'))

  // Other files (not pdf, image, video, or audio)
  const otherFiles = files.filter(file =>
    !isPdfFile(file) &&
    !file.type.startsWith('image/') &&
    !file.type.startsWith('video/') &&
    !file.type.startsWith('audio/')
  )

  activeTab.value = 'gallery'

  // Handle PDF files (temp upload)
  if (pdfFiles.length === 1) {
    const pdfFile = pdfFiles[0]

    try {
      const formData = new FormData()
      formData.append('file', pdfFile)

      const response = await api.post(API_ENDPOINTS.GALLERY.BASE + '/temp-upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })

      const tempPdf = {
        isTemporary: true,
        mediaType: GALLERY_MEDIA_TYPES.PDF,
        fileType: 'application/pdf',
        fileUrl: response.data.tempFileUrl,
        file: pdfFile,
        fileName: response.data.fileName,
        tempFileName: response.data.tempFileName,
        nodeId: props.nodeId,
        originalFileName: pdfFile.name,
        recCode: `temp-pdf-${Date.now()}`
      }

      selectedViewItem.value = tempPdf
      showMediaViewer.value = true

    } catch (error) {
      console.error('PDF temp upload error:', error)
      showError('Failed to upload PDF to temporary location')
    }

  } else if (pdfFiles.length > 1) {
    showError('Please select one PDF at a time for annotation')
    return
  }

  // Handle image files (FileReader)
  for (const imageFile of imageFiles) {
    const reader = new FileReader()
    reader.onload = (e) => {
      const tempImage = {
        isTemporary: true,
        mediaType: GALLERY_MEDIA_TYPES.IMAGE,
        fileType: imageFile.type,
        fileUrl: e.target.result,
        file: imageFile,
        fileName: imageFile.name,
        originalFileName: imageFile.name,
        imageFormat: imageFile.type.split('/')[1],
        nodeId: props.nodeId,
        recCode: `temp-image-${Date.now()}`
      }

      selectedViewItem.value = tempImage
      showMediaViewer.value = true
    }
    reader.readAsDataURL(imageFile)
  }

  // Handle video files (FileReader - similar to images)
  for (const videoFile of videoFiles) {
    const reader = new FileReader()
    reader.onload = (e) => {
      const tempVideo = {
        isTemporary: true,
        mediaType: GALLERY_MEDIA_TYPES.VIDEO,
        fileType: videoFile.type,
        mimeType: videoFile.type,
        fileUrl: e.target.result,
        file: videoFile,
        fileName: videoFile.name,
        originalFileName: videoFile.name,
        nodeId: props.nodeId,
        recCode: `temp-video-${Date.now()}`,
        mediaCategory: GALLERY_CATEGORIES.PROGRESS,
        isPublic: true
      }

      selectedViewItem.value = tempVideo
      showMediaViewer.value = true
    }
    reader.readAsDataURL(videoFile)
  }

  // Handle audio and other files (direct upload)
  const filesToUpload = [...audioFiles, ...otherFiles]

  if (filesToUpload.length > 0) {
    try {
      await galleryStore.uploadFiles(filesToUpload, {
        nodeId: props.nodeId,
        mediaCategory: GALLERY_CATEGORIES.PROGRESS,
        isPublic: true,
        sortOrder: 0
      })

      showSuccess(`${filesToUpload.length} file(s) uploaded successfully`)
    } catch (error) {
      showError('Failed to upload files')
      console.error('Upload error:', error)
    }
  }
}

const captureFromCamera = async () => {
  try {
    const image = await Camera.getPhoto({
      quality: 80,
      allowEditing: false,
      resultType: CameraResultType.DataUrl,
      source: CameraSource.Camera,
      direction: CameraDirection.Back
    })

    const tempGalleryItem = {
      recCode: `temp-${Date.now()}`,
      nodeId: props.nodeId,
      fileUrl: image.dataUrl,
      downloadUrl: image.dataUrl,
      mediaType: GALLERY_MEDIA_TYPES.IMAGE,
      originalFileName: `photo_${Date.now()}.${image.format || 'jpg'}`,
      imageFormat: image.format || 'jpg',
      captureSource: 'camera',
      captureDirection: 'back',
      isTemporary: true
    }

    activeTab.value = 'gallery'

    selectedViewItem.value = tempGalleryItem
    showMediaViewer.value = true
    console.log('Show Media Viewer ' + showMediaViewer.value)

  } catch (error) {
    console.error('Camera error:', error)
  }
}

const captureFromGallery = async () => {
  try {
    const image = await Camera.getPhoto({
      quality: 80,
      allowEditing: false,
      resultType: CameraResultType.DataUrl,
      source: CameraSource.Photos
    })

    const tempGalleryItem = {
      recCode: `temp-${Date.now()}`,
      nodeId: props.nodeId,
      fileUrl: image.dataUrl,
      downloadUrl: image.dataUrl,
      mediaType: GALLERY_MEDIA_TYPES.IMAGE,
      originalFileName: `photo_${Date.now()}.${image.format || 'jpg'}`,
      imageFormat: image.format || 'jpg',
      captureSource: 'gallery',
      captureDirection: null,
      isTemporary: true
    }

    activeTab.value = 'gallery'

    selectedViewItem.value = tempGalleryItem
    showMediaViewer.value = true

  } catch (error) {
    console.error('Gallery selection error:', error)
    if (error.message !== 'User cancelled photos app') {
      showError('Failed to select photo')
    }
  }
}

const recordVideo = () => {
  activeTab.value = 'gallery'
  showVideoRecordingDialog.value = true
}

// Media Viewer handlers
const handleViewerNavigate = (direction) => {
  const currentIndex = galleryStore.filteredItems.findIndex(item => item.recCode === selectedViewItem.value.recCode)
  let newIndex

  if (direction === 'next') {
    newIndex = currentIndex + 1
    if (newIndex >= galleryStore.filteredItems.length) newIndex = 0
  } else {
    newIndex = currentIndex - 1
    if (newIndex < 0) newIndex = galleryStore.filteredItems.length - 1
  }

  selectedViewItem.value = galleryStore.filteredItems[newIndex]
}

const handleViewerClose = () => {
  showMediaViewer.value = false
  selectedViewItem.value = null
  galleryStore.refreshGallery()
}

const handleItemEdit = (item) => {
  console.log('Edit item:', item)
}

const handleItemDelete = async (item) => {
  const confirmed = await $q.dialog({
    title: 'Delete File',
    message: `Are you sure you want to delete "${item.originalFileName}"?`,
    cancel: true,
    persistent: true
  })

  if (confirmed) {
    await galleryStore.deleteItem(item.recCode)
    showMediaViewer.value = false
    selectedViewItem.value = null
  }
}

// Camera capture handlers
const handleCameraCaptureSaved = () => {
  showCameraCaptureDialog.value = false
  capturedImageData.value = null
  galleryStore.refreshGallery()
  showSuccess('Photo saved successfully')
}

const handleCameraCaptureClose = () => {
  showCameraCaptureDialog.value = false
  capturedImageData.value = null
}

// Video recording handlers
const handleVideoSaved = () => {
  showVideoRecordingDialog.value = false
  galleryStore.refreshGallery()
  showSuccess('Video saved successfully')
}

const handleVideoRecordingClose = () => {
  showVideoRecordingDialog.value = false
}

// Methods
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('en-GB', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric'
  }).replace(/\//g, '-')
}

const formatDateTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('en-GB', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// Property helpers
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

const getPropertyComponent = (dataType) => {
  switch (dataType) {
    case 'BOOLEAN':
      return 'q-toggle'
    case 'DATE':
      return 'q-input'
    case 'NUMBER':
    case 'CURRENCY':
      return 'q-input'
    case 'DROPDOWN':
      return 'q-select'
    default:
      return 'q-input'
  }
}

// Load node data
const loadNodeData = async () => {
  if (!props.nodeId) return

  isLoadingProperties.value = true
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
        nodeDescription: node.nodeDescription || ''
      }
    }

    if (props.nodeTypeId) {
      await loadCustomProperties()
    }
  } catch (error) {
    console.error('Failed to load node data:', error)
  } finally {
    isLoadingProperties.value = false
  }
}

// Load custom properties
const loadCustomProperties = async () => {
  try {
    const propDefsResponse = await propertyService.getPropertiesForNodeType(props.nodeTypeId)
    if (propDefsResponse.success) {
      customProperties.value = propDefsResponse.data

      const propValuesResponse = await propertyService.getNodePropertiesAsMap(props.nodeId)
      if (propValuesResponse.success) {
        customPropertyValues.value = propValuesResponse.data
      }
    }
  } catch (error) {
    console.error('Failed to load custom properties:', error)
  }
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

const handleCustomPropertyChange = (propertyDefId, value) => {
  pendingChanges.value[`custom_${propertyDefId}`] = value

  if (autoSaveTimer.value) {
    clearTimeout(autoSaveTimer.value)
  }

  autoSaveTimer.value = setTimeout(() => {
    saveProperties()
  }, 1500)
}

// Assignment event handlers
const handleAssignmentsLoaded = (assignmentData) => {
  console.log('Assignments loaded:', assignmentData)
  assignments.value = assignmentData
  isPreloadingStakeholders.value = false
  preloadErrors.value.stakeholders = false
}

const handleAssignmentsError = (error) => {
  console.error('Assignment error:', error)
  isPreloadingStakeholders.value = false
  preloadErrors.value.stakeholders = true
}

// Save properties
const saveProperties = async () => {
  try {
    const updates = {}
    const customUpdates = {}

    Object.entries(pendingChanges.value).forEach(([key, value]) => {
      if (key.startsWith('custom_')) {
        const propId = key.replace('custom_', '')
        customUpdates[propId] = value
      } else {
        if (key === 'startDate' || key === 'endDate') {
          if (value) {
            const [day, month, year] = value.split('-')
            updates[key] = `${year}-${month}-${day}`
          } else {
            updates[key] = null
          }
        } else {
          updates[key] = value
        }
      }
    })

    if (Object.keys(updates).length > 0) {
      await projectService.updateNode(props.nodeId, updates)
    }

    if (Object.keys(customUpdates).length > 0) {
      await propertyService.setNodeProperties(props.nodeId, customUpdates)
    }

    pendingChanges.value = {}
    showSuccess('Properties saved')
    emit('node-updated', { nodeId: props.nodeId, updates })
  } catch (error) {
    showError('Failed to save properties')
    console.error('Save properties error:', error)
  }
}

// Tasks methods
const loadTasks = async (forceRefresh = false) => {
  if (!forceRefresh && tasks.value.length > 0 && !preloadErrors.value.tasks) {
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
  } finally {
    isLoadingTasks.value = false
  }
}

const editTask = (task) => {
  editingTask.value = task
  taskForm.value = {
    taskName: task.taskName,
    taskDescription: task.taskDescription || '',
    priority: task.priority,
    status: task.status,
    assignedToId: task.assignedToId,
    assigneeType: userOptions.value.filter(user => user.recCode === task.assignedToId)[0].userRole,
    dueDate: formatDate(task.dueDate)
  }
  showAddTaskDialog.value = true
}

const saveTask = async () => {
  try {
    const taskData = {
      ...taskForm.value,
      nodeId: props.nodeId
    }

    console.log(taskData.assignedToId, userOptions.value)
    taskData.assigneeType = userOptions.value.filter(user => user.recCode === taskData.assignedToId)[0].userRole
    if (taskData.dueDate) {
      const [day, month, year] = taskData.dueDate.split('-')
      taskData.dueDate = `${year}-${month}-${day}`
    }

    if (editingTask.value) {
      await taskService.updateTask(editingTask.value.recCode, taskData)
      showSuccess('Task updated')
    } else {
      await taskService.createTask(taskData)
      showSuccess('Task created')
    }

    showAddTaskDialog.value = false
    await loadTasks(true)

  } catch (error) {
    console.log(error)
    showError('Failed to save task')
  }
}

const cancelTaskEdit = () => {
  showAddTaskDialog.value = false
  editingTask.value = null
  taskForm.value = {
    taskName: '',
    taskDescription: '',
    priority: 'Medium',
    status: 'Pending',
    assignedToId: null,
    assigneeType: 'User',
    dueDate: ''
  }
}

const toggleTaskStatus = async (task) => {
  try {
    const newStatus = task.status === 'Completed' ? 'Pending' : 'Completed'
    await taskService.updateTaskStatus(task.recCode, { status: newStatus })
    task.status = newStatus
    showSuccess('Task status updated')
  // eslint-disable-next-line no-unused-vars
  } catch (error) {
    showError('Failed to update task status')
  }
}

// Notes methods
const loadNotes = async (forceRefresh = false) => {
  if (!forceRefresh && notes.value.length > 0 && !preloadErrors.value.notes) {
    return
  }

  isLoadingNotes.value = true
  try {
    const response = await noteService.getNodeNotes(props.nodeId)
    if (response.success) {
      notes.value = (response.data.content || []).map(note => ({
        ...note,
        mentions: note.mentions || []
      }))
    }
  } catch (error) {
    console.error('Failed to load notes:', error)
  } finally {
    isLoadingNotes.value = false
  }
}

const editNote = (note) => {
  editingNote.value = {
    ...note,
    subject: note.subject || '',
    noteContent: note.noteContent || '',
    mentions: note.mentions || []
  }

  currentNoteData.value = {
    subject: note.subject || '',
    noteContent: note.noteContent || '',
    mentions: note.mentions || []
  }

  showAddNoteDialog.value = true
}

// Note Editor event handlers
const handleNoteSave = async (noteData) => {
  try {
    const validation = noteService.validateNoteData(noteData)
    if (!validation.isValid) {
      validation.errors.forEach(error => showError(error))
      return
    }

    validation.warnings.forEach(warning => {
      console.warn('Note validation warning:', warning)
    })

    const apiNoteData = noteService.processNoteForBackend({
      ...noteData,
      nodeId: props.nodeId,
      noteType: 'General'
    })

    if (editingNote.value) {
      await noteService.updateNote(editingNote.value.recCode, apiNoteData)
      showSuccess('Note updated')
    } else {
      await noteService.createNote(apiNoteData)
      showSuccess('Note created')
    }

    showAddNoteDialog.value = false
    await loadNotes(true)
    resetNoteForm()
  } catch (error) {
    showError('Failed to save note')
    console.error('Note save error:', error)
  }
}

const handleNoteCancel = () => {
  showAddNoteDialog.value = false
  resetNoteForm()
}

const handleNoteChange = (noteData) => {
  currentNoteData.value = noteData
}

const resetNoteForm = () => {
  editingNote.value = null
  currentNoteData.value = {
    subject: '',
    noteContent: '',
    mentions: []
  }
}

const isNewestNote = (note, index) => {
  return index === 0
}

const canEditNoteWithTimestamp = (note, index) => {
  if (!canEditNote(note)) {
    return false
  }

  if (notes.value.length > 1 && !isNewestNote(note, index)) {
    return false
  }

  return true
}

const canEditNote = (note) => {
  return authStore.user?.recCode === note.insertUser
}

const getEditTooltipText = (note, index) => {
  if (!canEditNote(note)) {
    return "You don't have permission to edit this note"
  }

  if (notes.value.length > 1 && !isNewestNote(note, index)) {
    return "Note locked due to new note activity"
  }

  return "Edit note"
}

const deleteNote = async (note) => {
  $q.dialog({
    title: 'Delete Note',
    message: 'Are you sure you want to delete this note?',
    cancel: true,
    persistent: true
  }).onOk(async () => {
    try {
      await noteService.deleteNote(note.recCode)
      showSuccess('Note deleted')
      await loadNotes(true)
      // eslint-disable-next-line no-unused-vars
    } catch (error) {
      showError('Failed to delete note')
    }
  })
}

const isContentTruncated = (content, wordLimit = TRUNCATE_WORDS) => {
  if (!content) return false
  return content.split(' ').length > wordLimit
}

const toggleNoteExpansion = (noteId) => {
  if (expandedNotes.value.has(noteId)) {
    expandedNotes.value.delete(noteId)
  } else {
    expandedNotes.value.add(noteId)
  }
}

const isNoteExpanded = (noteId) => {
  return expandedNotes.value.has(noteId)
}

const getDisplayContent = (note) => {
  if (!isContentTruncated(note.noteContent)) {
    return note.noteContent
  }

  if (isNoteExpanded(note.recCode)) {
    return note.noteContent
  }

  return noteService.createNoteExcerpt(note.noteContent, TRUNCATE_WORDS * 10)
}

// User filtering for task assignment
const loadUsers = () => {
  userOptions.value = props.projectUsers || []
  filteredUserOptions.value = userOptions.value
}

const filterUsers = (val, update) => {
  update(() => {
    if (val === '') {
      filteredUserOptions.value = userOptions.value
    } else {
      const needle = val.toLowerCase()
      filteredUserOptions.value = userOptions.value.filter(
        user => user.name.toLowerCase().indexOf(needle) > -1
      )
    }
  })
}

// Handle close
const handleClose = () => {
  if (Object.keys(pendingChanges.value).length > 0) {
    saveProperties()
  }
  isOpen.value = false
}

// Clear all tab data
const clearAllTabData = () => {
  tasks.value = []
  notes.value = []
  isLoadingTasks.value = false
  isLoadingNotes.value = false
  resetNoteForm()
}

// Preloading functions
const preloadNotes = async () => {
  if (notes.value.length > 0) return

  isPreloadingNotes.value = true
  preloadErrors.value.notes = false

  try {
    const response = await noteService.getNodeNotes(props.nodeId)
    if (response.success) {
      notes.value = response.data.content.filter(z => !z.flagId) || []
    }
  } catch (error) {
    console.error('Failed to preload notes:', error)
    preloadErrors.value.notes = true
  } finally {
    isPreloadingNotes.value = false
  }
}

const preloadTasks = async () => {
  if (tasks.value.length > 0) return

  isPreloadingTasks.value = true
  preloadErrors.value.tasks = false

  try {
    const response = await taskService.getNodeTasks(props.nodeId)
    if (response.success) {
      tasks.value = response.data
    }
  } catch (error) {
    console.error('Failed to preload tasks:', error)
    preloadErrors.value.tasks = true
  } finally {
    isPreloadingTasks.value = false
  }
}

const preloadNotesAndTasksAndStakeholders = async () => {
  await Promise.allSettled([
    preloadNotes(),
    preloadTasks(),
    preloadGallery(),
    preloadStakeholders()
  ])
}

const loadAllData = async () => {
  await loadNodeData()
  await loadTasks()
  await loadNotes()
}

// Watch for tab changes
watch(activeTab, async (newTab) => {
  switch (newTab) {
    case 'basic':
      await loadNodeData()
      break
    case 'tasks':
      await loadTasks()
      break
    case 'notes':
      await loadNotes()
      break
    case 'gallery':
      break
    case 'stakeholders':
      break
  }
})

// watch projectUsers change
watch(() => props.projectUsers, (newUsers) => {
  if (newUsers && newUsers.length > 0) {
    console.log('Project users updated:', newUsers.length)
  }
}, { immediate: true, deep: true })

// Watch for node changes
watch(() => props.nodeId, async (newNodeId, oldNodeId) => {
  if (newNodeId !== oldNodeId && isOpen.value) {
    console.log(`Node changed from ${oldNodeId} to ${newNodeId} - clearing and reloading data`)
    clearAllTabData()

    if (userOptions.value.length === 0) {
      await loadUsers()
    }

    loadAllData()
  }
}, { immediate: false })

// Watch for drawer open/close
watch(isOpen, async (newVal) => {
  if (newVal) {
    console.log(`Properties drawer opened for node: ${props.nodeId}`)
    console.log(`Initial tab: ${props.initialTab}`)

    clearAllTabData()

    activeTab.value = props.initialTab

    if (userOptions.value.length === 0) {
      await loadUsers()
    }

    await loadNodeData()

    await preloadNotesAndTasksAndStakeholders()

    if (props.initialTab !== 'basic') {
      switch (props.initialTab) {
        case 'notes':
          await loadNotes(true)
          break
        case 'tasks':
          await loadTasks(true)
          break
      }
    }
  } else {
    clearAllTabData()
  }
}, { immediate: true })

watch(() => props.initialTab, (newTab) => {
  if (newTab && newTab !== activeTab.value) {
    console.log(`Switching to ${newTab} tab from notification`)
    activeTab.value = newTab

    nextTick(() => {
      switch (newTab) {
        case 'notes':
          if (notes.value.length === 0) {
            loadNotes(true)
          }
          break
        case 'tasks':
          if (tasks.value.length === 0) {
            loadTasks(true)
          }
          break
        case 'gallery':
          break
        case 'stakeholders':
          break
      }
    })
  }
}, { immediate: true })

// Cleanup on unmount
onBeforeUnmount(() => {
  if (autoSaveTimer.value) {
    clearTimeout(autoSaveTimer.value)
  }
})
</script>

<style lang="scss" scoped>
.property-drawer {
  display: flex;
  flex-direction: column;
}

.drawer-header-bar {
  background: white;
  color: $dark;
  height: 60px;
  padding: 0 16px;

  .text-h6 {
    font-size: 18px;
    line-height: 1.3;
  }

  .text-caption {
    font-size: 12px;
    line-height: 1.2;
  }
}

.progress-section {
  background: white;
  border-bottom: 1px solid #e0e0e0;

  .progress-label {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.modern-tabs {
  :deep(.q-tab) {
    min-height: 56px;
    padding: 0 12px;

    .q-tab__icon {
      font-size: 22px;
      margin-bottom: 4px;
    }

    .q-tab__label {
      font-size: 12px;
      font-weight: 500;
    }
  }
}

.tab-panels {
  flex: 1;
  overflow: hidden;
  background: #f5f5f5;

  :deep(.q-tab-panel) {
    padding: 0;
  }
}

// Basic tab styles
.basic-properties {
  .property-group {
    background: white;
    padding: 16px;
    border-radius: 8px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);

    .property-label {
      display: flex;
      align-items: center;
      color: #616161;
      font-size: 13px;
      text-transform: uppercase;
      letter-spacing: 0.5px;
      font-weight: 600;
    }
  }

  :deep(.q-field) {
    .q-field__prepend {
      .q-icon {
        color: #757575;
      }
    }
  }
}

// Tasks tab styles
.task-panel {
  background: #f5f5f5;
  padding-bottom: 80px !important;
}

.tasks-list {
  background: transparent;

  .modern-task-item {
    background: white;
    margin-bottom: 8px;
    border-radius: 8px;
    padding: 12px;
    transition: all 0.2s ease;

    &:hover {
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
      transform: translateY(-2px);
    }

    .task-badges {
      min-width: 90px;
    }

    .text-strike {
      text-decoration: line-through;
      opacity: 0.6;
    }
  }
}

// Notes tab styles
.notes-panel {
  background: #f5f5f5;
  padding-bottom: 80px !important;
}

.notes-list {
  .modern-note-card {
    background: white;
    border-radius: 12px;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
    transition: all 0.2s ease;

    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
      transform: translateY(-2px);

      .note-actions {
        opacity: 1;
        pointer-events: auto;
      }
    }

    .note-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;

      .note-meta {
        flex: 1;

        .note-author-info {
          display: flex;
          align-items: center;
        }
      }

      .note-actions {
        display: flex;
        align-items: center;
        gap: 4px;
        opacity: 0;
        transition: opacity 0.2s ease;

        @media (max-width: 600px) {
          opacity: 1;
          pointer-events: auto;
        }
      }
    }

    .note-subject {
      font-size: 16px;
      color: #1976d2;
      padding-bottom: 8px;
      border-bottom: 2px solid #e3f2fd;
    }

    .note-content-container {
      .note-content {
        line-height: 1.6;
        color: #424242;

        ::v-deep(p) {
          margin: 0 0 12px 0;
          &:last-child {
            margin-bottom: 0;
          }
        }

        ::v-deep(ul), ::v-deep(ol) {
          margin: 12px 0;
          padding-left: 24px;
        }

        ::v-deep(blockquote) {
          border-left: 4px solid #e0e0e0;
          margin: 12px 0;
          padding-left: 16px;
          color: #666;
        }
      }
    }

    .note-mentions {
      border-top: 1px solid #f0f0f0;
      padding-top: 12px;

      .mentions-chips {
        display: flex;
        flex-wrap: wrap;
        gap: 6px;
      }
    }

    .note-badges {
      display: flex;
      gap: 8px;
      flex-wrap: wrap;
    }
  }
}

// Stakeholder tab styles
.stakeholder-panel {
  background: #f5f5f5;
  padding-bottom: 80px !important;
}

// Gallery tab styles
.gallery-panel {
  position: relative;
  padding-bottom: 80px !important;
}

// Empty state
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 64px 24px;
  text-align: center;
}

// FAB styling
:deep(.q-page-sticky) {
  .q-btn {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);

    &:hover {
      box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
    }
  }
}

// Dialog improvements
:deep(.q-dialog) {
  .q-card {
    border-radius: 12px;

    .q-card-section {
      &:first-child {
        padding: 20px 24px 16px;
      }
    }

    .q-separator {
      margin: 0;
    }

    .q-card-actions {
      padding: 16px 24px;

      .q-btn {
        min-width: 80px;
        font-weight: 500;
      }
    }
  }
}

// Responsive
@media (max-width: 599px) {
  .drawer-header-bar {
    height: 56px;
    padding: 0 12px;

    .text-h6 {
      font-size: 16px;
    }

    .text-caption {
      font-size: 11px;
    }
  }

  .basic-properties {
    .property-group {
      padding: 12px;
      margin-bottom: 8px;
    }
  }

  .modern-tabs {
    :deep(.q-tab) {
      min-height: 52px;
      padding: 0 8px;

      .q-tab__icon {
        font-size: 20px;
      }

      .q-tab__label {
        font-size: 11px;
      }
    }
  }

  :deep(.q-page-sticky) {
    .q-btn {
      &.q-btn--fab {
        width: 56px;
        height: 56px;
      }
    }
  }
}

// Utility classes
.inline-flex {
  display: inline-flex;
  align-items: center;
}
</style>
