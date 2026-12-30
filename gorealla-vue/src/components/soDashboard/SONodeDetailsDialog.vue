<template>
  <q-dialog
    v-model="isOpen"
    :maximized="maximized"
    transition-show="slide-up"
    transition-hide="slide-down"
  >
    <q-card class="so-node-details-dialog" :style="dialogStyle">
      <!-- Header -->
      <q-card-section class="dialog-header bg-primary text-white">
        <div class="row items-center">
          <div class="col">
            <div class="text-h6">{{ nodeData?.nodeName || 'Node Details' }}</div>
            <div class="text-subtitle2">{{ nodeData?.nodeType || '' }}</div>
          </div>
          <div class="col-auto">
            <q-btn
              flat
              round
              dense
              :icon="maximized ? 'fullscreen_exit' : 'fullscreen'"
              @click="toggleMaximize"
            />
            <q-btn
              flat
              round
              dense
              icon="close"
              @click="handleClose"
            />
          </div>
        </div>
      </q-card-section>

      <!-- Loading State -->
      <q-card-section v-if="loading" class="loading-section">
        <q-spinner-dots size="80px" color="primary" />
        <p class="text-h6 q-mt-md text-grey-7">Loading node details...</p>
      </q-card-section>

      <!-- Error State -->
      <q-card-section v-else-if="error" class="error-section">
        <q-icon name="error" size="80px" color="negative" />
        <p class="text-h6 q-mt-md text-negative">{{ error }}</p>
      </q-card-section>

      <!-- Node Details Content -->
      <q-card-section v-else-if="nodeData" class="dialog-content scroll">
        <q-tabs
          v-model="activeTab"
          dense
          class="text-grey"
          active-color="primary"
          indicator-color="primary"
          align="left"
        >
          <q-tab name="overview" label="Overview" icon="info" />
          <q-tab name="progress" label="Progress" icon="trending_up" />
          <q-tab name="budget" label="Budget" icon="account_balance" />
          <q-tab name="risk" label="Risk" icon="warning" />
          <q-tab name="timeline" label="Timeline" icon="schedule" />
        </q-tabs>

        <q-separator />

        <q-tab-panels v-model="activeTab" animated>
          <!-- Overview Tab -->
          <q-tab-panel name="overview" class="q-pa-md">
            <div class="details-grid">
              <!-- Basic Information -->
              <div class="detail-section">
                <div class="section-title">Basic Information</div>
                <div class="detail-row">
                  <span class="detail-label">Node ID:</span>
                  <span class="detail-value">{{ nodeData.nodeId }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">Node Type:</span>
                  <span class="detail-value">{{ nodeData.nodeType }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">Hierarchy Level:</span>
                  <span class="detail-value">{{ nodeData.hierarchyLevel }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">Status:</span>
                  <SOStatusBadge :status="nodeData.status" />
                </div>
                <div class="detail-row">
                  <span class="detail-label">Priority:</span>
                  <q-badge :color="getPriorityColor(nodeData.priority)">
                    {{ nodeData.priority }}
                  </q-badge>
                </div>
              </div>

              <!-- Dates -->
              <div class="detail-section">
                <div class="section-title">Timeline</div>
                <div class="detail-row">
                  <span class="detail-label">Start Date:</span>
                  <span class="detail-value">{{ formatDate(nodeData.startDate) }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">End Date:</span>
                  <span class="detail-value">{{ formatDate(nodeData.endDate) }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">Actual Start:</span>
                  <span class="detail-value">{{ formatDate(nodeData.actualStartDate) }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">Actual End:</span>
                  <span class="detail-value">{{ formatDate(nodeData.actualEndDate) }}</span>
                </div>
              </div>

              <!-- Description -->
              <div v-if="nodeData.description" class="detail-section full-width">
                <div class="section-title">Description</div>
                <div class="detail-description">
                  {{ nodeData.description }}
                </div>
              </div>
            </div>
          </q-tab-panel>

          <!-- Progress Tab -->
          <q-tab-panel name="progress" class="q-pa-md">
            <div class="progress-section">
              <div class="section-title">Completion Progress</div>
              <SOProgressBar
                :percentage="nodeData.completionPercentage || 0"
                :show-label="true"
                :show-details="false"
                size="20px"
                class="q-mb-lg"
              />

              <div class="detail-section">
                <div class="detail-row">
                  <span class="detail-label">Progress Percentage:</span>
                  <span class="detail-value text-weight-bold text-primary">
                    {{ nodeData.completionPercentage || 0 }}%
                  </span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">Status:</span>
                  <SOStatusBadge :status="nodeData.status" />
                </div>
                <div v-if="nodeData.lastProgressUpdate" class="detail-row">
                  <span class="detail-label">Last Updated:</span>
                  <span class="detail-value">{{ formatDate(nodeData.lastProgressUpdate) }}</span>
                </div>
              </div>
            </div>
          </q-tab-panel>

          <!-- Budget Tab -->
          <q-tab-panel name="budget" class="q-pa-md">
            <div class="budget-section">
              <div class="section-title">Budget Analysis</div>
              
              <SOBudgetIndicator
                v-if="nodeData.budgetAmount && nodeData.actualCost"
                :budgeted="nodeData.budgetAmount"
                :actual="nodeData.actualCost"
                :show-details="true"
                :show-progress-bar="true"
                class="q-mb-lg"
              />

              <div class="detail-section">
                <div class="detail-row">
                  <span class="detail-label">Budgeted Amount:</span>
                  <span class="detail-value">{{ formatCurrency(nodeData.budgetAmount) }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">Actual Cost:</span>
                  <span class="detail-value">{{ formatCurrency(nodeData.actualCost) }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">Variance:</span>
                  <span 
                    class="detail-value text-weight-bold"
                    :class="getVarianceClass(nodeData.budgetAmount, nodeData.actualCost)"
                  >
                    {{ formatVariance(nodeData.budgetAmount, nodeData.actualCost) }}
                  </span>
                </div>
              </div>
            </div>
          </q-tab-panel>

          <!-- Risk Tab -->
          <q-tab-panel name="risk" class="q-pa-md">
            <div class="risk-section">
              <div class="section-title">Risk Assessment</div>
              
              <div class="risk-overview q-mb-lg">
                <SORiskIndicator
                  v-if="nodeData.riskLevel"
                  :risk-level="nodeData.riskLevel"
                  :risk-score="nodeData.riskScore"
                  size="lg"
                />
              </div>

              <div class="detail-section">
                <div class="detail-row">
                  <span class="detail-label">Risk Level:</span>
                  <SORiskIndicator
                    v-if="nodeData.riskLevel"
                    :risk-level="nodeData.riskLevel"
                    :risk-score="nodeData.riskScore"
                  />
                </div>
                <div v-if="nodeData.riskScore" class="detail-row">
                  <span class="detail-label">Risk Score:</span>
                  <span class="detail-value">{{ nodeData.riskScore.toFixed(1) }}/100</span>
                </div>
                <div v-if="nodeData.riskFactors && nodeData.riskFactors.length" class="detail-row">
                  <span class="detail-label">Risk Factors:</span>
                  <div class="risk-factors">
                    <q-chip
                      v-for="(factor, index) in nodeData.riskFactors"
                      :key="index"
                      size="sm"
                      color="orange"
                      text-color="white"
                    >
                      {{ factor }}
                    </q-chip>
                  </div>
                </div>
              </div>
            </div>
          </q-tab-panel>

          <!-- Timeline Tab -->
          <q-tab-panel name="timeline" class="q-pa-md">
            <div class="timeline-section">
              <div class="section-title">Timeline Status</div>
              
              <div class="detail-section">
                <div class="detail-row">
                  <span class="detail-label">Timeline Status:</span>
                  <q-chip
                    :color="getTimelineColor(nodeData.timelineStatus)"
                    text-color="white"
                  >
                    {{ nodeData.timelineStatus || 'Unknown' }}
                  </q-chip>
                </div>
                <div v-if="nodeData.delayDays" class="detail-row">
                  <span class="detail-label">Delay:</span>
                  <span class="detail-value text-negative text-weight-bold">
                    {{ nodeData.delayDays }} days
                  </span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">Planned Start:</span>
                  <span class="detail-value">{{ formatDate(nodeData.startDate) }}</span>
                </div>
                <div class="detail-row">
                  <span class="detail-label">Planned End:</span>
                  <span class="detail-value">{{ formatDate(nodeData.endDate) }}</span>
                </div>
                <div v-if="nodeData.actualStartDate" class="detail-row">
                  <span class="detail-label">Actual Start:</span>
                  <span class="detail-value">{{ formatDate(nodeData.actualStartDate) }}</span>
                </div>
                <div v-if="nodeData.actualEndDate" class="detail-row">
                  <span class="detail-label">Actual End:</span>
                  <span class="detail-value">{{ formatDate(nodeData.actualEndDate) }}</span>
                </div>
              </div>
            </div>
          </q-tab-panel>
        </q-tab-panels>
      </q-card-section>

      <!-- Empty State -->
      <q-card-section v-else class="empty-section">
        <q-icon name="folder_open" size="80px" color="grey-5" />
        <p class="text-h6 q-mt-md text-grey-7">No node data available</p>
      </q-card-section>

      <!-- Footer -->
      <q-card-section class="dialog-footer">
        <div class="row justify-end q-col-gutter-sm">
          <div class="col-auto">
            <q-btn
              flat
              label="Close"
              color="primary"
              @click="handleClose"
            />
          </div>
        </div>
      </q-card-section>
    </q-card>
  </q-dialog>
</template>

<script>
import { ref, computed } from 'vue'
import SOStatusBadge from './SOStatusBadge.vue'
import SOProgressBar from './SOProgressBar.vue'
import SOBudgetIndicator from './SOBudgetIndicator.vue'
import SORiskIndicator from './SORiskIndicator.vue'

export default {
  name: 'SONodeDetailsDialog',

  components: {
    SOStatusBadge,
    SOProgressBar,
    SOBudgetIndicator,
    SORiskIndicator
  },

  props: {
    modelValue: {
      type: Boolean,
      required: true
    },
    nodeData: {
      type: Object,
      default: null
    },
    loading: {
      type: Boolean,
      default: false
    },
    error: {
      type: String,
      default: null
    }
  },

  emits: ['update:modelValue', 'close'],

  setup(props, { emit }) {
    const activeTab = ref('overview')
    const maximized = ref(false)

    // Dialog state
    const isOpen = computed({
      get: () => props.modelValue,
      set: (val) => emit('update:modelValue', val)
    })

    // Dialog style
    const dialogStyle = computed(() => {
      if (maximized.value) return {}
      return {
        width: '900px',
        maxWidth: '90vw'
      }
    })

    // Toggle maximize
    const toggleMaximize = () => {
      maximized.value = !maximized.value
    }

    // Format helpers
    const formatDate = (dateString) => {
      if (!dateString) return 'N/A'
      return new Date(dateString).toLocaleDateString('en-IN', {
        year: 'numeric',
        month: 'short',
        day: 'numeric'
      })
    }

    const formatCurrency = (value) => {
      if (value === null || value === undefined) return '₹0'
      return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
        maximumFractionDigits: 0
      }).format(value)
    }

    const formatVariance = (budgeted, actual) => {
      if (!budgeted || !actual) return 'N/A'
      const variance = actual - budgeted
      const sign = variance >= 0 ? '+' : ''
      return `${sign}${formatCurrency(variance)}`
    }

    const getVarianceClass = (budgeted, actual) => {
      if (!budgeted || !actual) return ''
      const variance = actual - budgeted
      if (variance > 0) return 'text-negative'
      if (variance < 0) return 'text-info'
      return 'text-positive'
    }

    const getPriorityColor = (priority) => {
      const colorMap = {
        'Urgent': 'negative',
        'High': 'orange',
        'Medium': 'warning',
        'Low': 'grey'
      }
      return colorMap[priority] || 'grey'
    }

    const getTimelineColor = (status) => {
      const colorMap = {
        'On Track': 'positive',
        'At Risk': 'orange',
        'Delayed': 'negative'
      }
      return colorMap[status] || 'grey'
    }

    // Handlers
    const handleClose = () => {
      emit('close')
      isOpen.value = false
    }

    return {
      activeTab,
      maximized,
      isOpen,
      dialogStyle,
      toggleMaximize,
      formatDate,
      formatCurrency,
      formatVariance,
      getVarianceClass,
      getPriorityColor,
      getTimelineColor,
      handleClose
    }
  }
}
</script>

<style lang="scss" scoped>
.so-node-details-dialog {
  .dialog-header {
    .text-h6 {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .loading-section,
  .error-section,
  .empty-section {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 400px;
    text-align: center;
  }

  .dialog-content {
    max-height: calc(100vh - 200px);

    .details-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
      gap: 24px;

      .full-width {
        grid-column: 1 / -1;
      }
    }

    .detail-section {
      .section-title {
        font-size: 16px;
        font-weight: 700;
        color: #1976d2;
        margin-bottom: 16px;
        padding-bottom: 8px;
        border-bottom: 2px solid #e0e0e0;
      }

      .detail-row {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 8px 0;
        border-bottom: 1px solid #f0f0f0;

        &:last-child {
          border-bottom: none;
        }

        .detail-label {
          font-size: 13px;
          font-weight: 500;
          color: #666;
          min-width: 150px;
        }

        .detail-value {
          font-size: 14px;
          color: #424242;
          text-align: right;
          flex: 1;
        }

        .risk-factors {
          display: flex;
          flex-wrap: wrap;
          gap: 4px;
          justify-content: flex-end;
          flex: 1;
        }
      }

      .detail-description {
        font-size: 14px;
        line-height: 1.6;
        color: #424242;
        padding: 12px;
        background: #f5f5f5;
        border-radius: 8px;
      }
    }

    .risk-overview {
      display: flex;
      justify-content: center;
      padding: 20px;
      background: #f5f5f5;
      border-radius: 8px;
    }
  }

  .dialog-footer {
    border-top: 1px solid #e0e0e0;
  }
}

// Responsive
@media (max-width: 768px) {
  .so-node-details-dialog {
    .dialog-content {
      .details-grid {
        grid-template-columns: 1fr;
      }
    }
  }
}
</style>
