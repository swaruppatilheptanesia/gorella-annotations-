<template>
  <div class="so-kpi-cards">
    <div class="row q-col-gutter-md">
      <!-- Overall Progress Card -->
      <div class="col-12 col-sm-6 col-md-4 col-lg-2">
        <q-card flat bordered class="kpi-card progress-card">
          <q-card-section>
            <div class="kpi-icon-container bg-primary">
              <q-icon name="trending_up" size="32px" color="white" />
            </div>
            <div class="kpi-value text-primary">
              {{ formatPercentage(kpiData.overallProgressPercentage) }}
            </div>
            <div class="kpi-label">Overall Progress</div>
            <div class="kpi-details">
              <span class="text-caption text-grey-7">
                {{ kpiData.completedNodes }}/{{ kpiData.totalNodes }} nodes completed
              </span>
            </div>
          </q-card-section>
          <q-linear-progress
            :value="kpiData.overallProgressPercentage / 100"
            color="primary"
            size="4px"
          />
        </q-card>
      </div>

      <!-- Budget Utilization Card -->
      <div class="col-12 col-sm-6 col-md-4 col-lg-2">
        <q-card flat bordered class="kpi-card budget-card">
          <q-card-section>
            <div class="kpi-icon-container" :class="getBudgetColorClass()">
              <q-icon name="account_balance" size="32px" color="white" />
            </div>
            <div class="kpi-value" :class="`text-${getBudgetColor()}`">
              {{ formatPercentage(kpiData.budgetUtilizationPercentage) }}
            </div>
            <div class="kpi-label">Budget Used</div>
            <div class="kpi-details">
              <span class="text-caption text-grey-7">
                {{ formatCurrency(kpiData.totalActualCost) }} / {{ formatCurrency(kpiData.totalBudget) }}
              </span>
            </div>
          </q-card-section>
          <q-linear-progress
            :value="kpiData.budgetUtilizationPercentage / 100"
            :color="getBudgetColor()"
            size="4px"
          />
        </q-card>
      </div>

      <!-- Timeline Status Card -->
      <div class="col-12 col-sm-6 col-md-4 col-lg-2">
        <q-card flat bordered class="kpi-card timeline-card">
          <q-card-section>
            <div class="kpi-icon-container" :class="getTimelineColorClass()">
              <q-icon name="schedule" size="32px" color="white" />
            </div>
            <div class="kpi-status" :class="`text-${getTimelineColor()}`">
              {{ kpiData.timelineStatus }}
            </div>
            <div class="kpi-label">Timeline</div>
            <div class="kpi-details">
              <span class="text-caption" :class="`text-${getTimelineColor()}`">
                {{ kpiData.totalDelayedNodes }} delayed nodes
              </span>
            </div>
          </q-card-section>
        </q-card>
      </div>

      <!-- Risk Level Card -->
      <div class="col-12 col-sm-6 col-md-4 col-lg-2">
        <q-card flat bordered class="kpi-card risk-card">
          <q-card-section>
            <div class="kpi-icon-container" :class="getRiskColorClass()">
              <q-icon name="warning" size="32px" color="white" />
            </div>
            <div class="kpi-status" :class="`text-${getRiskColor()}`">
              {{ kpiData.overallRiskLevel }}
            </div>
            <div class="kpi-label">Risk Level</div>
            <div class="kpi-details">
              <span class="text-caption" :class="`text-${getRiskColor()}`">
                {{ kpiData.highRiskNodes }} high-risk nodes
              </span>
            </div>
          </q-card-section>
        </q-card>
      </div>

      <!-- Over Budget Nodes Card -->
      <div class="col-12 col-sm-6 col-md-4 col-lg-2">
        <q-card flat bordered class="kpi-card over-budget-card">
          <q-card-section>
            <div class="kpi-icon-container bg-negative">
              <q-icon name="money_off" size="32px" color="white" />
            </div>
            <div class="kpi-value text-negative">
              {{ kpiData.overBudgetNodes }}
            </div>
            <div class="kpi-label">Over Budget</div>
            <div class="kpi-details">
              <span class="text-caption text-grey-7">
                {{ kpiData.underBudgetNodes }} under budget
              </span>
            </div>
          </q-card-section>
        </q-card>
      </div>

      <!-- Recent Updates Card -->
      <div class="col-12 col-sm-6 col-md-4 col-lg-2">
        <q-card flat bordered class="kpi-card updates-card">
          <q-card-section>
            <div class="kpi-icon-container bg-info">
              <q-icon name="update" size="32px" color="white" />
            </div>
            <div class="kpi-value text-info">
              {{ kpiData.updatesToday }}
            </div>
            <div class="kpi-label">Updates Today</div>
            <div class="kpi-details">
              <span class="text-caption text-grey-7">
                {{ kpiData.updatesThisWeek }} this week
              </span>
            </div>
          </q-card-section>
        </q-card>
      </div>
    </div>

    <!-- Additional Stats Row -->
    <div class="row q-col-gutter-md q-mt-sm">
      <!-- Nodes by Status -->
      <div class="col-12 col-md-6">
        <q-card flat bordered class="stats-card">
          <q-card-section>
            <div class="stats-header">
              <div class="text-subtitle2 text-weight-bold">Nodes by Status</div>
            </div>
            <div class="stats-grid q-mt-md">
              <div class="stat-item">
                <div class="stat-value text-positive">{{ kpiData.completedNodes }}</div>
                <div class="stat-label">Completed</div>
              </div>
              <div class="stat-item">
                <div class="stat-value text-primary">{{ kpiData.inProgressNodes }}</div>
                <div class="stat-label">In Progress</div>
              </div>
              <div class="stat-item">
                <div class="stat-value text-grey-7">{{ kpiData.notStartedNodes }}</div>
                <div class="stat-label">Not Started</div>
              </div>
              <div class="stat-item">
                <div class="stat-value text-orange">{{ kpiData.onHoldNodes }}</div>
                <div class="stat-label">On Hold</div>
              </div>
            </div>
          </q-card-section>
        </q-card>
      </div>

      <!-- Budget Summary -->
      <div class="col-12 col-md-6">
        <q-card flat bordered class="stats-card">
          <q-card-section>
            <div class="stats-header">
              <div class="text-subtitle2 text-weight-bold">Budget Summary</div>
            </div>
            <div class="stats-grid q-mt-md">
              <div class="stat-item">
                <div class="stat-value text-primary">{{ formatCurrency(kpiData.totalBudget) }}</div>
                <div class="stat-label">Total Budget</div>
              </div>
              <div class="stat-item">
                <div class="stat-value text-info">{{ formatCurrency(kpiData.totalActualCost) }}</div>
                <div class="stat-label">Actual Cost</div>
              </div>
              <div class="stat-item">
                <div class="stat-value" :class="kpiData.remainingBudget >= 0 ? 'text-positive' : 'text-negative'">
                  {{ formatCurrency(Math.abs(kpiData.remainingBudget)) }}
                </div>
                <div class="stat-label">{{ kpiData.remainingBudget >= 0 ? 'Remaining' : 'Over' }}</div>
              </div>
              <div class="stat-item">
                <div class="stat-value" :class="`text-${getBudgetColor()}`">
                  {{ kpiData.criticalDelayedNodes }}
                </div>
                <div class="stat-label">Critical Delays</div>
              </div>
            </div>
          </q-card-section>
        </q-card>
      </div>
    </div>
  </div>
</template>

<script>

export default {
  name: 'SOKPICards',

  props: {
    kpiData: {
      type: Object,
      required: true
    }
  },

  emits: ['refresh'],

  setup() {
    // Format helpers
    const formatPercentage = (value) => {
      if (value === null || value === undefined) return '0%'
      return `${Math.round(value)}%`
    }

    const formatCurrency = (value) => {
      if (value === null || value === undefined) return '₹0'
      return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
        maximumFractionDigits: 0
      }).format(value)
    }

    // Color helpers for budget
    const getBudgetColor = () => {
      const utilization = this?.kpiData?.budgetUtilizationPercentage || 0
      if (utilization > 100) return 'negative'
      if (utilization > 90) return 'orange'
      return 'positive'
    }

    const getBudgetColorClass = () => {
      const color = getBudgetColor()
      return `bg-${color}`
    }

    // Color helpers for timeline
    const getTimelineColor = () => {
      const status = this?.kpiData?.timelineStatus
      if (status === 'Delayed') return 'negative'
      if (status === 'At Risk') return 'orange'
      return 'positive'
    }

    const getTimelineColorClass = () => {
      const color = getTimelineColor()
      return `bg-${color}`
    }

    // Color helpers for risk
    const getRiskColor = () => {
      const level = this?.kpiData?.overallRiskLevel
      if (level === 'Critical') return 'negative'
      if (level === 'High') return 'orange'
      if (level === 'Medium') return 'warning'
      return 'positive'
    }

    const getRiskColorClass = () => {
      const color = getRiskColor()
      return `bg-${color}`
    }

    return {
      formatPercentage,
      formatCurrency,
      getBudgetColor,
      getBudgetColorClass,
      getTimelineColor,
      getTimelineColorClass,
      getRiskColor,
      getRiskColorClass
    }
  }
}
</script>

<style lang="scss" scoped>
.so-kpi-cards {
  .kpi-card {
    height: 100%;
    transition: all 0.3s ease;
    cursor: pointer;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .q-card__section {
      padding: 20px;
    }

    .kpi-icon-container {
      width: 56px;
      height: 56px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 16px;
    }

    .kpi-value {
      font-size: 28px;
      font-weight: 700;
      line-height: 1.2;
      margin-bottom: 4px;
    }

    .kpi-status {
      font-size: 20px;
      font-weight: 600;
      line-height: 1.2;
      margin-bottom: 4px;
    }

    .kpi-label {
      font-size: 13px;
      font-weight: 500;
      color: #666;
      margin-bottom: 8px;
    }

    .kpi-details {
      font-size: 12px;
      min-height: 18px;
    }
  }

  .stats-card {
    height: 100%;

    .stats-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
    }

    .stats-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
      gap: 16px;

      .stat-item {
        text-align: center;
        padding: 12px;
        border-radius: 8px;
        background: #f5f5f5;

        .stat-value {
          font-size: 24px;
          font-weight: 700;
          line-height: 1.2;
          margin-bottom: 4px;
        }

        .stat-label {
          font-size: 12px;
          font-weight: 500;
          color: #666;
        }
      }
    }
  }
}

// Responsive adjustments
@media (max-width: 1024px) {
  .so-kpi-cards {
    .kpi-card {
      .kpi-value {
        font-size: 24px;
      }

      .kpi-status {
        font-size: 18px;
      }
    }
  }
}

@media (max-width: 768px) {
  .so-kpi-cards {
    .stats-card {
      .stats-grid {
        grid-template-columns: repeat(2, 1fr);
      }
    }
  }
}
</style>
