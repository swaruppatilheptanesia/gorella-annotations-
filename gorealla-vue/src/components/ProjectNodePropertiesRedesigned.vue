<template>
  <q-drawer
    v-model="isOpen"
    side="right"
    :width="drawerWidth"
    :breakpoint="768"
    bordered
    overlay
    class="property-drawer-redesigned"
  >
    <!-- Main Drawer Content -->
    <div v-if="!activeSubDrawer" class="main-drawer-content">
      <!-- Header Section -->
      <div class="drawer-header">
        <q-btn
          icon="close"
          flat
          round
          dense
          @click="handleClose"
          class="close-btn"
        />

        <div class="header-content">
          <!-- Circular Node Icon -->
          <div class="node-avatar-wrapper">
            <q-avatar size="120px" class="node-avatar">
              <q-icon :name="nodeIcon" :color="iconColor" size="64px" />
            </q-avatar>
          </div>

          <!-- Node Name and Progress -->
          <div class="node-info">
            <div class="node-name">{{ nodeName }}</div>
            <div class="node-subtitle">
              <span v-if="completionPercentage !== null" class="completion-text">
                {{ completionPercentage }}% Complete
              </span>
              <span v-else class="node-type-text">{{ nodeType }}</span>
            </div>
          </div>

          <!-- Action Buttons -->
          <div class="action-buttons">
            <q-btn
              flat
              round
              class="action-btn"
              @click="handleUploadClick"
            >
              <q-icon :name="isNativePlatform ? 'photo_camera' : 'cloud_upload'" size="24px" color="grey-7" />
              <div class="action-label">
                {{ isNativePlatform ? 'Camera' : 'Upload' }}
              </div>
            </q-btn>

            <q-btn
              flat
              round
              class="action-btn"
              @click="handleSearchClick"
            >
              <q-icon name="search" size="24px" color="grey-7" />
              <div class="action-label">Search</div>
            </q-btn>
          </div>
        </div>

        <!-- Hidden File Input -->
        <input
          ref="fileInput"
          type="file"
          multiple
          accept="image/*,video/*,audio/*,.pdf,.doc,.docx,.xls,.xlsx"
          style="display: none"
          @change="handleFileSelection"
        />
      </div>

      <q-separator />

      <!-- Main List Content -->
      <q-scroll-area class="main-list-scroll">
        <q-list class="main-list">
          <!-- Basic Info - Expandable -->
          <q-expansion-item
            v-model="basicExpanded"
            class="list-item-expandable"
            header-class="list-item-header"
            expand-icon-class="expand-icon"
          >
            <template v-slot:header>
              <q-item-section avatar>
                <q-icon name="info" color="primary" size="24px" />
              </q-item-section>
              <q-item-section>
                <q-item-label class="list-item-title">Basic Info</q-item-label>
              </q-item-section>
            </template>

            <!-- Basic Info Content -->
            <div class="basic-info-content">
              <div v-if="isLoadingProperties" class="text-center q-pa-lg">
                <q-spinner-dots size="40px" color="primary" />
              </div>

              <div v-else class="basic-properties q-pa-md">
                <div class="property-group">
                  <!-- Start Date -->
                  <div class="property-item">
                    <q-input
                      v-model="nodeData.startDate"
                      label="Start Date"
                      dense
                      outlined
                      mask="##-##-####"
                      :rules="[val => !val || /^\d{2}-\d{2}-\d{4}$/.test(val) || 'Invalid date format']"
                      @update:model-value="handlePropertyChange('startDate', $event)"
                    >
                      <template v-slot:append>
                        <q-icon name="event" class="cursor-pointer">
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

                  <!-- End Date -->
                  <div class="property-item">
                    <q-input
                      v-model="nodeData.endDate"
                      label="End Date"
                      outlined
                      dense
                      mask="##-##-####"
                      :rules="[val => !val || /^\d{2}-\d{2}-\d{4}$/.test(val) || 'Invalid date format']"
                      @update:model-value="handlePropertyChange('endDate', $event)"
                    >
                      <template v-slot:append>
                        <q-icon name="event" class="cursor-pointer">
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

                  <!-- Priority -->
                  <div class="property-item">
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

                  <!-- Status -->
                  <div class="property-item">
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

                  <!-- Budget Amount -->
                  <div class="property-item">
                    <q-input
                      v-model.number="nodeData.budgetAmount"
                      label="Budgeted Amount"
                      outlined
                      dense
                      type="number"
                      prefix="₹"
                      :rules="[val => val >= 0 || 'Amount must be positive']"
                      @update:model-value="handlePropertyChange('budgetAmount', $event)"
                    />
                  </div>

                  <!-- Description -->
                  <div class="property-item">
                    <q-input
                      v-model="nodeData.nodeDescription"
                      label="Description"
                      outlined
                      dense
                      type="textarea"
                      rows="3"
                      @update:model-value="handlePropertyChange('nodeDescription', $event)"
                    />
                  </div>
                </div>

                <!-- Custom Properties (if any) -->
                <div v-if="customProperties.length > 0" class="custom-properties q-mt-md">
                  <div class="section-title">Additional Properties</div>
                  <div class="property-group">
                    <div
                      v-for="prop in customProperties"
                      :key="prop.recCode"
                      class="property-item"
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
            </div>
          </q-expansion-item>

          <q-separator />

          <!-- Tasks -->
          <q-item
            clickable
            class="list-item"
            @click="openSubDrawer('tasks')"
          >
            <q-item-section avatar>
              <q-icon name="assignment" color="primary" size="24px" />
            </q-item-section>
            <q-item-section>
              <q-item-label class="list-item-title">Tasks</q-item-label>
              <q-item-label caption class="list-item-caption">
                {{ taskCount }} {{ taskCount === 1 ? 'task' : 'tasks' }}
              </q-item-label>
            </q-item-section>
            <q-item-section side>
              <q-icon name="chevron_right" color="grey-6" size="20px" />
            </q-item-section>
          </q-item>

          <q-separator />

          <!-- Notes -->
          <q-item
            clickable
            class="list-item"
            @click="openSubDrawer('notes')"
          >
            <q-item-section avatar>
              <q-icon name="sticky_note_2" color="primary" size="24px" />
            </q-item-section>
            <q-item-section>
              <q-item-label class="list-item-title">Notes</q-item-label>
              <q-item-label caption class="list-item-caption">
                {{ noteCount }} {{ noteCount === 1 ? 'note' : 'notes' }}
              </q-item-label>
            </q-item-section>
            <q-item-section side>
              <q-icon name="chevron_right" color="grey-6" size="20px" />
            </q-item-section>
          </q-item>

          <q-separator />

          <!-- Gallery -->
          <q-item
            clickable
            class="list-item"
            @click="openSubDrawer('gallery')"
          >
            <q-item-section avatar>
              <q-icon name="photo_library" color="primary" size="24px" />
            </q-item-section>
            <q-item-section>
              <q-item-label class="list-item-title">Gallery</q-item-label>
              <q-item-label caption class="list-item-caption">
                {{ galleryCount }} {{ galleryCount === 1 ? 'item' : 'items' }}
              </q-item-label>
            </q-item-section>
            <q-item-section side>
              <q-icon name="chevron_right" color="grey-6" size="20px" />
            </q-item-section>
          </q-item>

          <q-separator />

          <!-- Stakeholders Section -->
          <div class="stakeholders-section">
            <div class="section-header q-px-md q-py-sm">
              <div class="section-title-with-count">
                <q-icon name="people" color="primary" size="20px" class="q-mr-sm" />
                <span class="section-title">Stakeholders</span>
                <span class="section-count">{{ stakeholderCount }}</span>
              </div>
            </div>

            <!-- Stakeholder List (Max 5) -->
            <q-list v-if="displayedStakeholders.length > 0" class="stakeholder-list">
              <q-item
                v-for="assignment in displayedStakeholders"
                :key="assignment.recCode"
                class="stakeholder-item"
              >
                <q-item-section avatar>
                  <q-avatar color="primary" text-color="white" size="40px">
                    {{ getInitials(assignment.stakeholderName) }}
                  </q-avatar>
                </q-item-section>
                <q-item-section>
                  <q-item-label class="stakeholder-name">{{ assignment.stakeholderName }}</q-item-label>
                  <q-item-label caption class="stakeholder-role">
                    {{ assignment.stakeholderRole || 'Stakeholder' }}
                  </q-item-label>
                </q-item-section>
                <q-item-section side>
                  <q-btn
                    flat
                    round
                    dense
                    icon="delete"
                    size="sm"
                    color="negative"
                    @click="removeStakeholder(assignment)"
                  >
                    <q-tooltip>Remove stakeholder</q-tooltip>
                  </q-btn>
                </q-item-section>
              </q-item>
            </q-list>

            <!-- Empty State -->
            <div v-else class="empty-stakeholders q-pa-md text-center">
              <q-icon name="people_outline" size="48px" color="grey-5" />
              <div class="text-grey-6 q-mt-sm">No stakeholders assigned</div>
            </div>

            <!-- View All Button -->
            <div v-if="stakeholderCount > 5" class="view-all-container q-pa-md">
              <q-btn
                flat
                no-caps
                color="primary"
                class="full-width view-all-btn"
                @click="openSubDrawer('stakeholders')"
              >
                View all {{ stakeholderCount }} stakeholders
              </q-btn>
            </div>

            <!-- Add Stakeholder Button -->
            <div class="add-stakeholder-container q-pa-md">
              <q-btn
                outline
                no-caps
                color="primary"
                icon="add"
                label="Add Stakeholder"
                class="full-width"
                @click="openSubDrawer('stakeholders')"
              />
            </div>
          </div>
        </q-list>
      </q-scroll-area>
    </div>

    <!-- Sub Drawer (Bottom Sheet) -->
    <transition name="slide-up">
      <div v-if="activeSubDrawer" class="sub-drawer">
        <!-- Sub Drawer Header -->
        <div class="sub-drawer-header">
          <q-btn
            icon="arrow_back"
            flat
            round
            dense
            @click="closeSubDrawer"
            class="back-btn"
          />
          <div class="sub-drawer-title">{{ subDrawerTitle }}</div>
          <q-btn
            v-if="subDrawerAction"
            :icon="subDrawerAction.icon"
            flat
            round
            dense
            @click="subDrawerAction.handler"
            class="action-btn"
          />
        </div>

        <q-separator />

        <!-- Sub Drawer Content -->
        <q-scroll-area class="sub-drawer-scroll">
          <!-- Tasks Sub Drawer -->
          <div v-if="activeSubDrawer === 'tasks'" class="sub-drawer-content">
            <div v-if="isLoadingTasks" class="text-center q-pa-lg">
              <q-spinner-dots size="40px" color="primary" />
            </div>

            <div v-else-if="tasks.length === 0" class="empty-state text-center q-pa-lg">
              <q-icon name="assignment" size="64px" color="grey-5" />
              <p class="text-grey-6 q-mt-md">No tasks yet</p>
              <q-btn
                color="primary"
                label="Add Task"
                icon="add"
                @click="showAddTaskDialog = true"
                class="q-mt-md"
              />
            </div>

            <q-list v-else separator class="tasks-list">
              <q-item
                v-for="task in tasks"
                :key="task.recCode"
                clickable
                @click="editTask(task)"
                class="task-item"
              >
                <q-item-section avatar>
                  <q-checkbox
                    :model-value="task.status === 'Completed'"
                    @update:model-value="toggleTaskStatus(task)"
                    @click.stop
                  />
                </q-item-section>

                <q-item-section>
                  <q-item-label :class="{ 'text-strike': task.status === 'Completed' }">
                    {{ task.taskName }}
                  </q-item-label>
                  <q-item-label caption>
                    <span v-if="task.assignedUserName">
                      <q-icon name="person" size="xs" />
                      {{ task.assignedUserName }}
                    </span>
                    <span v-if="task.dueDate" class="q-ml-sm">
                      <q-icon name="event" size="xs" />
                      {{ formatDate(task.dueDate) }}
                    </span>
                  </q-item-label>
                </q-item-section>

                <q-item-section side>
                  <div class="task-badges">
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
          </div>

          <!-- Notes Sub Drawer -->
          <div v-if="activeSubDrawer === 'notes'" class="sub-drawer-content">
            <div v-if="isLoadingNotes" class="text-center q-pa-lg">
              <q-spinner-dots size="40px" color="primary" />
            </div>

            <div v-else-if="notes.length === 0" class="empty-state text-center q-pa-lg">
              <q-icon name="sticky_note_2" size="64px" color="grey-5" />
              <p class="text-grey-6 q-mt-md">No notes yet</p>
              <q-btn
                color="primary"
                label="Add Note"
                icon="add"
                @click="showAddNoteDialog = true"
                class="q-mt-md"
              />
            </div>

            <div v-else class="notes-list q-pa-md">
              <q-card
                v-for="(note, index) in notes"
                :key="note.recCode"
                class="note-card q-mb-md"
                flat
                bordered
              >
                <q-card-section>
                  <!-- Note Header -->
                  <div class="note-header q-mb-sm">
                    <div class="note-meta">
                      <div class="note-author-info">
                        <q-icon name="person" size="16px" class="q-mr-xs text-grey-6" />
                        <span class="text-weight-medium text-primary">
                          {{ note.insertUserName || 'Unknown User' }}
                        </span>
                        <span class="text-grey-6 q-mx-sm">•</span>
                        <span class="text-caption text-grey-6">
                          {{ formatDateTime(note.insertDate) }}
                        </span>
                      </div>
                    </div>

                    <div class="note-actions">
                      <q-btn
                        icon="edit"
                        size="sm"
                        flat
                        round
                        dense
                        :disable="!canEditNoteWithTimestamp(note, index)"
                        :color="canEditNoteWithTimestamp(note, index) ? 'primary' : 'grey-5'"
                        @click="editNote(note)"
                      >
                        <q-tooltip>{{ getEditTooltipText(note, index) }}</q-tooltip>
                      </q-btn>
                      <q-btn
                        icon="delete"
                        size="sm"
                        flat
                        round
                        dense
                        @click="deleteNote(note)"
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
                  <div v-if="note.subject" class="note-subject text-weight-medium q-mb-xs">
                    {{ note.subject }}
                  </div>

                  <!-- Note Content -->
                  <div class="note-content-container">
                    <div
                      class="note-content"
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

                  <!-- Mentions -->
                  <div v-if="note.mentions && note.mentions.length > 0" class="note-mentions q-mt-sm">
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

                  <!-- Badges -->
                  <div v-if="note.noteType !== 'General' || note.isImportant" class="note-badges q-mt-sm">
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
          </div>

          <!-- Gallery Sub Drawer -->
          <div v-if="activeSubDrawer === 'gallery'" class="sub-drawer-content">
            <InstaGallery :node-id="nodeId" />
          </div>

          <!-- Stakeholders Sub Drawer -->
          <div v-if="activeSubDrawer === 'stakeholders'" class="sub-drawer-content">
            <StakeholderAssignmentTab
              :node-id="nodeId"
              @assignments-loaded="handleAssignmentsLoaded"
              @assignments-error="handleAssignmentsError"
            />
          </div>
        </q-scroll-area>
      </div>
    </transition>

    <!-- Task Dialog -->
    <q-dialog v-model="showAddTaskDialog" persistent>
      <q-card style="min-width: 450px">
        <q-card-section>
          <div class="text-h6">{{ editingTask ? 'Edit Task' : 'Add Task' }}</div>
        </q-card-section>

        <q-card-section class="q-pt-none">
          <q-input
            v-model="taskForm.taskName"
            label="Task Name"
            filled
            dense
            :rules="[val => !!val || 'Task name is required']"
          />

          <q-input
            v-model="taskForm.taskDescription"
            label="Description"
            filled
            dense
            type="textarea"
            rows="2"
            class="q-mt-md"
          />

          <div class="row q-col-gutter-sm q-mt-sm">
            <div class="col-6">
              <q-select
                v-model="taskForm.priority"
                label="Priority"
                :options="priorityOptions"
                filled
                dense
                emit-value
                map-options
              />
            </div>
            <div class="col-6">
              <q-select
                v-model="taskForm.status"
                label="Status"
                :options="statusOptions"
                filled
                dense
                emit-value
                map-options
              />
            </div>
          </div>

          <q-select
            v-model="taskForm.assignedUserId"
            label="Assign To"
            :options="userOptions"
            option-value="recCode"
            option-label="fullName"
            emit-value
            map-options
            filled
            dense
            class="q-mt-md"
            use-input
            @filter="filterUsers"
          />

          <q-input
            v-model="taskForm.dueDate"
            label="Due Date"
            filled
            dense
            mask="##-##-####"
            class="q-mt-md"
          >
            <template v-slot:append>
              <q-icon name="event" class="cursor-pointer">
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

        <q-card-actions align="right">
          <q-btn flat label="Cancel" @click="cancelTaskEdit" />
          <q-btn flat label="Save" color="primary" @click="saveTask" />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- Note Dialog -->
    <q-dialog v-model="showAddNoteDialog" persistent>
      <q-card style="min-width: 600px; max-width: 800px;">
        <q-card-section class="row items-center">
          <div class="text-h6">{{ editingNote ? 'Edit Note' : 'Add Note' }}</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-separator />

        <q-card-section style="max-height: 80vh" class="scroll">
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
        <q-card-section>
          <div class="text-h6">Camera Options</div>
        </q-card-section>

        <q-card-section class="q-pt-none">
          <q-list>
            <q-item clickable v-close-popup @click="captureFromCamera">
              <q-item-section avatar>
                <q-icon name="photo_camera" color="primary" />
              </q-item-section>
              <q-item-section>
                <q-item-label>Take Photo</q-item-label>
                <q-item-label caption>Capture a new photo</q-item-label>
              </q-item-section>
            </q-item>

            <q-separator />

            <q-item clickable v-close-popup @click="recordVideo">
              <q-item-section avatar>
                <q-icon name="videocam" color="negative" />
              </q-item-section>
              <q-item-section>
                <q-item-label>Record Video</q-item-label>
                <q-item-label caption>Record video with flag markers</q-item-label>
              </q-item-section>
            </q-item>

            <q-separator />

            <q-item clickable v-close-popup @click="captureFromGallery">
              <q-item-section avatar>
                <q-icon name="photo_library" color="accent" />
              </q-item-section>
              <q-item-section>
                <q-item-label>Photo Library</q-item-label>
                <q-item-label caption>Choose from gallery</q-item-label>
              </q-item-section>
            </q-item>

            <q-separator />

            <q-item clickable v-close-popup @click="triggerFileUpload">
              <q-item-section avatar>
                <q-icon name="cloud_upload" color="primary" />
              </q-item-section>
              <q-item-section>
                <q-item-label>Upload Files</q-item-label>
                <q-item-label caption>Choose files to upload</q-item-label>
              </q-item-section>
            </q-item>
          </q-list>
        </q-card-section>

        <q-card-actions align="right">
          <q-btn flat label="Cancel" v-close-popup />
        </q-card-actions>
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
import userService from 'src/services/api/user.service'
import { useAuthStore } from 'stores/auth'
import { showSuccess, showError } from 'src/utils/notification'
import { Capacitor } from '@capacitor/core'
import { Camera, CameraResultType, CameraSource, CameraDirection } from '@capacitor/camera'
import { api } from 'src/boot/axios'
import { API_ENDPOINTS } from 'src/constants/api.constants'
import { GALLERY_MEDIA_TYPES, GALLERY_CATEGORIES } from 'src/utils/file'
import InstaGallery from './InstaGallery.vue'
import StakeholderAssignmentTab from './StakeholderAssignmentTab.vue'
import NoteEditor from './NoteEditor.vue'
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
    default: () => [],
    validator: (users) => {
      return users.every(user =>
        'recCode' in user &&
        'name' in user &&
        'userRole' in user
      )
    }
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

// Sub drawer state
const activeSubDrawer = ref(null)
const subDrawerTitle = computed(() => {
  const titles = {
    tasks: 'Tasks',
    notes: 'Notes',
    gallery: 'Gallery',
    stakeholders: 'All Stakeholders'
  }
  return titles[activeSubDrawer.value] || ''
})

const subDrawerAction = computed(() => {
  if (activeSubDrawer.value === 'tasks') {
    return {
      icon: 'add',
      handler: () => { showAddTaskDialog.value = true }
    }
  }
  if (activeSubDrawer.value === 'notes') {
    return {
      icon: 'add',
      handler: () => { showAddNoteDialog.value = true }
    }
  }
  return null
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

// Basic info expansion
const basicExpanded = ref(false)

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
  assignedUserId: null,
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
const galleryCount = computed(() => {
  return galleryStore.gallerySummary?.totalCount || 0
})

// Stakeholder data
const assignments = ref([])
const stakeholderCount = computed(() => assignments.value.length)
const displayedStakeholders = computed(() => {
  return assignments.value.slice(0, 5)
})

// Users for assignment
const userOptions = ref([])
const filteredUserOptions = ref([])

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

// Sub drawer methods
const openSubDrawer = async (drawerType) => {
  activeSubDrawer.value = drawerType

  // Load data based on drawer type
  switch (drawerType) {
    case 'tasks':
      if (tasks.value.length === 0) {
        await loadTasks(true)
      }
      break
    case 'notes':
      if (notes.value.length === 0) {
        await loadNotes(true)
      }
      break
    case 'gallery':
      // Gallery component handles its own loading
      break
    case 'stakeholders':
      // Stakeholder component handles its own loading
      break
  }
}

const closeSubDrawer = () => {
  activeSubDrawer.value = null
}

// Helper methods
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

const getInitials = (name) => {
  if (!name) return '?'
  return name
    .split(' ')
    .map(word => word[0])
    .join('')
    .toUpperCase()
    .slice(0, 2)
}

// Load methods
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
  } finally {
    isLoadingTasks.value = false
  }
}

const loadNotes = async (forceRefresh = false) => {
  if (!forceRefresh && notes.value.length > 0) {
    return
  }

  isLoadingNotes.value = true
  try {
    const response = await noteService.getNodeNotes(props.nodeId)
    if (response.success) {
      notes.value = (response.data.content.filter(z => !z.flagId) || []).map(note => ({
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

const loadStakeholders = async () => {
  try {
    const assignmentData = await projectStore.fetchNodeAssignments(props.nodeId)
    assignments.value = assignmentData
  } catch (error) {
    console.error('Failed to load stakeholder assignments:', error)
  }
}

const loadUsers = async () => {
  try {
    const response = await userService.getAllUsers()
    if (response.success) {
      userOptions.value = response.data.content || []
      filteredUserOptions.value = userOptions.value
    }
  } catch (error) {
    console.error('Failed to load users:', error)
  }
}

// Property change handlers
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

// Task methods
const editTask = (task) => {
  editingTask.value = task
  taskForm.value = {
    taskName: task.taskName,
    taskDescription: task.taskDescription || '',
    priority: task.priority,
    status: task.status,
    assignedUserId: task.assignedUserId,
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
  // eslint-disable-next-line no-unused-vars
  } catch (error) {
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
    assignedUserId: null,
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

const filterUsers = (val, update) => {
  update(() => {
    if (val === '') {
      filteredUserOptions.value = userOptions.value
    } else {
      const needle = val.toLowerCase()
      filteredUserOptions.value = userOptions.value.filter(
        user => user.fullName.toLowerCase().indexOf(needle) > -1
      )
    }
  })
}

// Note methods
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

// Stakeholder methods
const handleAssignmentsLoaded = (assignmentData) => {
  assignments.value = assignmentData
}

const handleAssignmentsError = (error) => {
  console.error('Assignment error:', error)
}

const removeStakeholder = async (assignment) => {
  $q.dialog({
    title: 'Remove Stakeholder',
    message: `Are you sure you want to remove ${assignment.stakeholderName}?`,
    cancel: true,
    persistent: true
  }).onOk(async () => {
    try {
      await projectStore.removeNodeAssignment(assignment.recCode)
      showSuccess('Stakeholder removed')
      await loadStakeholders()
      // eslint-disable-next-line no-unused-vars
    } catch (error) {
      showError('Failed to remove stakeholder')
    }
  })
}

// Upload/Camera methods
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

const handleSearchClick = () => {
  // Implement search functionality
  showError('Search functionality coming soon')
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
  const otherFiles = files.filter(file => !isPdfFile(file) && !file.type.startsWith('image/'))

  // Open gallery sub-drawer
  await openSubDrawer('gallery')

  // Handle PDF files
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

  // Handle image files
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

  // Handle other files
  if (otherFiles.length > 0) {
    try {
      await galleryStore.uploadFiles(otherFiles, {
        nodeId: props.nodeId,
        mediaCategory: GALLERY_CATEGORIES.PROGRESS,
        isPublic: true,
        sortOrder: 0
      })

      showSuccess(`${otherFiles.length} file(s) uploaded successfully`)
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

    await openSubDrawer('gallery')

    selectedViewItem.value = tempGalleryItem
    showMediaViewer.value = true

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

    await openSubDrawer('gallery')

    selectedViewItem.value = tempGalleryItem
    showMediaViewer.value = true

  } catch (error) {
    console.error('Gallery selection error:', error)
    if (error.message !== 'User cancelled photos app') {
      showError('Failed to select photo')
    }
  }
}

const recordVideo = async () => {
  await openSubDrawer('gallery')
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

const handleVideoSaved = () => {
  showVideoRecordingDialog.value = false
  galleryStore.refreshGallery()
  showSuccess('Video saved successfully')
}

const handleVideoRecordingClose = () => {
  showVideoRecordingDialog.value = false
}

// Close handler
const handleClose = () => {
  if (Object.keys(pendingChanges.value).length > 0) {
    saveProperties()
  }
  isOpen.value = false
}

// Clear all data
const clearAllData = () => {
  tasks.value = []
  notes.value = []
  assignments.value = []
  basicExpanded.value = false
  activeSubDrawer.value = null
  resetNoteForm()
}

// Initialize on drawer open
const initializeDrawer = async () => {
  clearAllData()

  if (userOptions.value.length === 0) {
    await loadUsers()
  }

  // Load basic data
  await loadNodeData()

  // Load stakeholders for inline display
  await loadStakeholders()

  // Preload gallery summary
  if (galleryStore.galleryItems.length === 0 || galleryStore.currentNodeId !== props.nodeId) {
    galleryStore.setCurrentNode(props.nodeId)
    await galleryStore.loadGallerySummary()
  }

  // Handle initial tab if specified
  if (props.initialTab && props.initialTab !== 'basic') {
    const tabMapping = {
      tasks: 'tasks',
      notes: 'notes',
      gallery: 'gallery',
      stakeholders: 'stakeholders'
    }

    const subDrawerType = tabMapping[props.initialTab]
    if (subDrawerType) {
      await nextTick()
      await openSubDrawer(subDrawerType)
    }
  } else {
    // Expand basic info by default
    basicExpanded.value = true
  }
}

// Watchers
watch(() => props.nodeId, async (newNodeId, oldNodeId) => {
  if (newNodeId !== oldNodeId && isOpen.value) {
    await initializeDrawer()
  }
})

watch(isOpen, async (newVal) => {
  if (newVal) {
    await initializeDrawer()
  } else {
    clearAllData()
  }
})

watch(() => props.initialTab, async (newTab) => {
  if (newTab && isOpen.value) {
    if (newTab === 'basic') {
      closeSubDrawer()
      basicExpanded.value = true
    } else {
      const tabMapping = {
        tasks: 'tasks',
        notes: 'notes',
        gallery: 'gallery',
        stakeholders: 'stakeholders'
      }

      const subDrawerType = tabMapping[newTab]
      if (subDrawerType) {
        await nextTick()
        await openSubDrawer(subDrawerType)
      }
    }
  }
})

watch(() => props.projectUsers, (newUsers) => {
  if (newUsers && newUsers.length > 0) {
    console.log('Project users updated:', newUsers.length)
  }
}, { immediate: true, deep: true })

// Cleanup
onBeforeUnmount(() => {
  if (autoSaveTimer.value) {
    clearTimeout(autoSaveTimer.value)
  }
})
</script>

<style lang="scss" scoped>
.property-drawer-redesigned {
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

// Main Drawer Styles
.main-drawer-content {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: white;
}

.drawer-header {
  position: relative;
  background: white;
  padding-bottom: 16px;

  .close-btn {
    position: absolute;
    top: 8px;
    right: 8px;
    z-index: 10;
  }

  .header-content {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 48px 16px 16px;

    .node-avatar-wrapper {
      margin-bottom: 16px;

      .node-avatar {
        border: 3px solid #e0e0e0;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
    }

    .node-info {
      text-align: center;
      margin-bottom: 20px;
      width: 100%;

      .node-name {
        font-size: 20px;
        font-weight: 500;
        color: #1a1a1a;
        margin-bottom: 4px;
      }

      .node-subtitle {
        font-size: 14px;
        color: #666;

        .completion-text {
          color: #1976d2;
          font-weight: 500;
        }
      }
    }

    .action-buttons {
      display: flex;
      gap: 32px;
      justify-content: center;
      width: 100%;

      .action-btn {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 4px;
        padding: 8px;

        .action-label {
          font-size: 13px;
          color: #666;
          margin-top: 4px;
        }
      }
    }
  }
}

.main-list-scroll {
  flex: 1;
  height: calc(100vh - 280px);
}

.main-list {
  background: white;

  .list-item-expandable {
    :deep(.q-item) {
      min-height: 64px;
      padding: 16px;
    }

    :deep(.list-item-header) {
      padding: 16px;
    }

    :deep(.expand-icon) {
      transition: transform 0.3s ease;
    }
  }

  .list-item {
    min-height: 64px;
    padding: 16px;
    cursor: pointer;
    transition: background-color 0.2s ease;

    &:active {
      background-color: #f5f5f5;
    }

    .list-item-title {
      font-size: 16px;
      font-weight: 500;
      color: #1a1a1a;
    }

    .list-item-caption {
      font-size: 14px;
      color: #666;
      margin-top: 2px;
    }
  }
}

// Basic Info Content
.basic-info-content {
  background: #f9f9f9;
  border-top: 1px solid #e0e0e0;

  .basic-properties {
    .property-group {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }

    .section-title {
      font-size: 15px;
      font-weight: 600;
      color: #1a1a1a;
      margin-bottom: 12px;
      padding-bottom: 8px;
      border-bottom: 1px solid #e0e0e0;
    }

    .custom-properties {
      border-top: 1px solid #e0e0e0;
      padding-top: 16px;
    }
  }
}

// Stakeholders Section
.stakeholders-section {
  background: white;

  .section-header {
    background: #f5f5f5;
    border-bottom: 1px solid #e0e0e0;

    .section-title-with-count {
      display: flex;
      align-items: center;

      .section-title {
        font-size: 15px;
        font-weight: 600;
        color: #1a1a1a;
      }

      .section-count {
        margin-left: 8px;
        font-size: 13px;
        color: #666;
      }
    }
  }

  .stakeholder-list {
    .stakeholder-item {
      padding: 12px 16px;

      .stakeholder-name {
        font-size: 15px;
        font-weight: 500;
        color: #1a1a1a;
      }

      .stakeholder-role {
        font-size: 13px;
        color: #666;
        margin-top: 2px;
      }
    }
  }

  .empty-stakeholders {
    padding: 32px 16px;
  }

  .view-all-container {
    border-top: 1px solid #e0e0e0;
    background: #f9f9f9;

    .view-all-btn {
      font-weight: 500;
    }
  }

  .add-stakeholder-container {
    padding: 12px 16px;
    border-top: 1px solid #e0e0e0;
  }
}

// Sub Drawer Styles
.sub-drawer {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: white;
  z-index: 100;
  display: flex;
  flex-direction: column;

  .sub-drawer-header {
    display: flex;
    align-items: center;
    height: 56px;
    padding: 0 8px;
    background: white;

    .back-btn {
      margin-right: 8px;
    }

    .sub-drawer-title {
      flex: 1;
      font-size: 18px;
      font-weight: 500;
      color: #1a1a1a;
    }

    .action-btn {
      margin-left: 8px;
    }
  }

  .sub-drawer-scroll {
    flex: 1;
    height: calc(100vh - 56px);
  }

  .sub-drawer-content {
    min-height: 100%;

    .tasks-list,
    .notes-list {
      .task-item,
      .note-card {
        &:active {
          background-color: #f5f5f5;
        }
      }
    }

    .task-badges {
      display: flex;
      gap: 4px;
    }

    .note-card {
      transition: all 0.2s ease;

      .note-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;

        .note-meta {
          flex: 1;

          .note-author-info {
            display: flex;
            align-items: center;
            font-size: 13px;

            .text-weight-medium {
              font-size: 14px;
            }
          }
        }

        .note-actions {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }

      .note-subject {
        font-size: 15px;
        color: #1976d2;
        border-bottom: 1px solid #e0e0e0;
        padding-bottom: 6px;
        margin-bottom: 8px;
      }

      .note-content-container {
        .note-content {
          line-height: 1.6;
          color: #424242;
          font-size: 14px;

          :deep(p) {
            margin: 0 0 8px 0;
            &:last-child {
              margin-bottom: 0;
            }
          }
        }

        .note-expand-controls {
          text-align: left;
        }
      }

      .note-mentions {
        border-top: 1px solid #f0f0f0;
        padding-top: 8px;

        .mentions-chips {
          display: flex;
          flex-wrap: wrap;
          gap: 4px;
        }
      }

      .note-badges {
        display: flex;
        gap: 6px;
        flex-wrap: wrap;
      }
    }
  }
}

// Animations
.slide-up-enter-active,
.slide-up-leave-active {
  transition: transform 0.3s ease;
}

.slide-up-enter-from {
  transform: translateY(100%);
}

.slide-up-leave-to {
  transform: translateY(100%);
}

// Empty State
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px 24px;
  text-align: center;
}

// Utility
.text-strike {
  text-decoration: line-through;
  opacity: 0.6;
}

// Responsive
@media (max-width: 599px) {
  .drawer-header {
    .header-content {
      padding: 40px 12px 12px;

      .node-avatar-wrapper {
        .node-avatar {
          width: 100px !important;
          height: 100px !important;

          :deep(.q-icon) {
            font-size: 52px !important;
          }
        }
      }

      .node-info {
        .node-name {
          font-size: 18px;
        }
      }

      .action-buttons {
        gap: 24px;

        .action-label {
          font-size: 12px;
        }
      }
    }
  }

  .main-list {
    .list-item {
      min-height: 56px;
      padding: 12px 16px;

      .list-item-title {
        font-size: 15px;
      }

      .list-item-caption {
        font-size: 13px;
      }
    }
  }

  .stakeholders-section {
    .stakeholder-list {
      .stakeholder-item {
        padding: 10px 12px;

        .stakeholder-name {
          font-size: 14px;
        }
      }
    }
  }
}
</style>
