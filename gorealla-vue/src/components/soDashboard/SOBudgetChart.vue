<template>
  <div class="so-budget-chart">
    <!-- Budget Overview Chart -->
    <div class="chart-section">
      <div class="text-subtitle2 text-weight-bold q-mb-md">Budget vs Actual Cost</div>
      <div v-if="!loading && hasBudgetData" class="chart-container">
        <apexchart
          type="bar"
          height="300"
          :options="budgetOverviewChartOptions"
          :series="budgetOverviewSeries"
        />
      </div>
      <div v-else-if="loading" class="chart-loading">
        <q-spinner-dots size="48px" color="primary" />
      </div>
      <div v-else class="chart-empty">
        <q-icon name="bar_chart" size="48px" color="grey-5" />
        <p class="text-grey-6 q-mt-sm">No budget data available</p>
      </div>
    </div>

    <q-separator class="q-my-lg" />

    <!-- Budget Status Summary -->
    <div class="budget-summary">
      <div class="row q-col-gutter-md">
        <!-- Total Budget -->
        <div class="col-12 col-sm-6 col-md-3">
          <div class="summary-card">
            <div class="summary-icon bg-primary">
              <q-icon name="account_balance_wallet" size="24px" color="white" />
            </div>
            <div class="summary-content">
              <div class="summary-value text-primary">{{ formatCurrency(budgetData.totalBudget) }}</div>
              <div class="summary-label">Total Budget</div>
            </div>
          </div>
        </div>

        <!-- Actual Cost -->
        <div class="col-12 col-sm-6 col-md-3">
          <div class="summary-card">
            <div class="summary-icon bg-info">
              <q-icon name="payments" size="24px" color="white" />
            </div>
            <div class="summary-content">
              <div class="summary-value text-info">{{ formatCurrency(budgetData.totalActualCost) }}</div>
              <div class="summary-label">Actual Cost</div>
            </div>
          </div>
        </div>

        <!-- Variance -->
        <div class="col-12 col-sm-6 col-md-3">
          <div class="summary-card">
            <div class="summary-icon" :class="varianceColorClass">
              <q-icon :name="varianceIcon" size="24px" color="white" />
            </div>
            <div class="summary-content">
              <div class="summary-value" :class="varianceTextClass">
                {{ formatCurrency(Math.abs(budgetData.totalVariance)) }}
              </div>
              <div class="summary-label">{{ varianceLabel }}</div>
            </div>
          </div>
        </div>

        <!-- Budget Status -->
        <div class="col-12 col-sm-6 col-md-3">
          <div class="summary-card">
            <div class="summary-icon" :class="statusColorClass">
              <q-icon name="assessment" size="24px" color="white" />
            </div>
            <div class="summary-content">
              <div class="summary-value" :class="statusTextClass">{{ budgetData.budgetStatus }}</div>
              <div class="summary-label">Status</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <q-separator class="q-my-lg" />

    <!-- Over Budget Nodes -->
    <div v-if="hasOverBudgetNodes" class="over-budget-section">
      <div class="text-subtitle2 text-weight-bold q-mb-md">
        Top Over-Budget Nodes
        <q-chip size="sm" color="negative" text-color="white">
          {{ budgetData.overBudgetNodes.length }}
        </q-chip>
      </div>

      <q-list bordered separator class="rounded-borders">
        <q-item
          v-for="node in topOverBudgetNodes"
          :key="node.nodeId"
          class="over-budget-item"
        >
          <q-item-section avatar>
            <q-avatar color="negative" text-color="white" size="md">
              <q-icon name="trending_up" />
            </q-avatar>
          </q-item-section>

          <q-item-section>
            <q-item-label class="text-weight-medium">{{ node.nodeName }}</q-item-label>
            <q-item-label caption>
              Budget: {{ formatCurrency(node.budgetAmount) }} |
              Actual: {{ formatCurrency(node.actualCost) }}
            </q-item-label>
          </q-item-section>

          <q-item-section side>
            <q-badge
              :color="getVarianceBadgeColor(node.variancePercentage)"
              :label="`+${node.variancePercentage.toFixed(1)}%`"
            />
          </q-item-section>
        </q-item>
      </q-list>
    </div>

    <!-- Critical Over-Budget Nodes -->
    <div v-if="hasCriticalOverBudgetNodes" class="critical-budget-section q-mt-lg">
      <div class="text-subtitle2 text-weight-bold q-mb-md">
        <q-icon name="warning" color="negative" size="sm" class="q-mr-xs" />
        Critical Over-Budget Nodes
        <q-chip size="sm" color="negative" text-color="white">
          {{ budgetData.criticalOverBudgetNodes.length }}
        </q-chip>
      </div>

      <div class="row q-col-gutter-sm">
        <div
          v-for="node in budgetData.criticalOverBudgetNodes.slice(0, 4)"
          :key="node.nodeId"
          class="col-12 col-sm-6"
        >
          <q-card flat bordered class="critical-node-card">
            <q-card-section class="q-pa-sm">
              <div class="row items-center q-col-gutter-xs">
                <div class="col-auto">
                  <q-icon name="error" color="negative" size="md" />
                </div>
                <div class="col">
                  <div class="text-subtitle2 text-weight-medium ellipsis">
                    {{ node.nodeName }}
                  </div>
                  <div class="text-caption text-grey-7">
                    Over by {{ formatCurrency(Math.abs(node.variance)) }}
                  </div>
                </div>
                <div class="col-auto">
                  <q-badge color="negative" :label="`+${node.variancePercentage.toFixed(0)}%`" />
                </div>
              </div>
            </q-card-section>
          </q-card>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'
import VueApexCharts from 'vue3-apexcharts'

export default {
  name: 'SOBudgetChart',

  components: {
    apexchart: VueApexCharts
  },

  props: {
    budgetData: {
      type: Object,
      required: true
    },
    loading: {
      type: Boolean,
      default: false
    }
  },

  setup(props) {
    // Check if data exists
    const hasBudgetData = computed(() => {
      return props.budgetData?.totalBudget !== undefined &&
        props.budgetData?.totalActualCost !== undefined
    })

    const hasOverBudgetNodes = computed(() => {
      return props.budgetData?.overBudgetNodes &&
        props.budgetData.overBudgetNodes.length > 0
    })

    const hasCriticalOverBudgetNodes = computed(() => {
      return props.budgetData?.criticalOverBudgetNodes &&
        props.budgetData.criticalOverBudgetNodes.length > 0
    })

    // Budget Overview Chart
    const budgetOverviewSeries = computed(() => {
      if (!hasBudgetData.value) return []
      return [
        {
          name: 'Budget',
          data: [props.budgetData.totalBudget]
        },
        {
          name: 'Actual Cost',
          data: [props.budgetData.totalActualCost]
        },
        {
          name: 'Remaining',
          data: [Math.max(0, props.budgetData.remainingBudget)]
        }
      ]
    })

    const budgetOverviewChartOptions = computed(() => ({
      chart: {
        type: 'bar',
        fontFamily: 'Roboto, sans-serif',
        toolbar: {
          show: false
        }
      },
      plotOptions: {
        bar: {
          horizontal: false,
          columnWidth: '50%',
          borderRadius: 8,
          dataLabels: {
            position: 'top'
          }
        }
      },
      dataLabels: {
        enabled: true,
        offsetY: -25,
        style: {
          fontSize: '12px',
          fontWeight: 600
        },
        formatter: (val) => formatCurrencyShort(val)
      },
      colors: ['#2196F3', '#FF9800', '#4CAF50'],
      xaxis: {
        categories: ['Budget Overview'],
        labels: {
          style: {
            fontSize: '13px',
            fontWeight: 500
          }
        }
      },
      yaxis: {
        title: {
          text: 'Amount (₹)',
          style: {
            fontSize: '13px',
            fontWeight: 600
          }
        },
        labels: {
          style: {
            fontSize: '12px'
          },
          formatter: (val) => formatCurrencyShort(val)
        }
      },
      legend: {
        position: 'top',
        horizontalAlign: 'right',
        fontSize: '13px',
        fontWeight: 500
      },
      grid: {
        borderColor: '#f1f1f1',
        strokeDashArray: 4
      },
      tooltip: {
        y: {
          formatter: (val) => formatCurrency(val)
        }
      }
    }))

    // Top over-budget nodes (limit to 5)
    const topOverBudgetNodes = computed(() => {
      if (!hasOverBudgetNodes.value) return []
      const b = props.budgetData
      return b.overBudgetNodes
        .sort((a, b) => b.variancePercentage - a.variancePercentage)
        .slice(0, 5)
    })

    // Format helpers
    const formatCurrency = (value) => {
      if (value === null || value === undefined) return '₹0'
      return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
        maximumFractionDigits: 0
      }).format(value)
    }

    const formatCurrencyShort = (value) => {
      if (value === null || value === undefined) return '₹0'

      if (value >= 10000000) { // 1 Crore
        return `₹${(value / 10000000).toFixed(1)}Cr`
      } else if (value >= 100000) { // 1 Lakh
        return `₹${(value / 100000).toFixed(1)}L`
      } else if (value >= 1000) { // 1 Thousand
        return `₹${(value / 1000).toFixed(1)}K`
      }
      return `₹${value.toFixed(0)}`
    }

    // Variance helpers
    const varianceLabel = computed(() => {
      return props.budgetData?.totalVariance >= 0 ? 'Under Budget' : 'Over Budget'
    })

    const varianceIcon = computed(() => {
      return props.budgetData?.totalVariance >= 0 ? 'trending_down' : 'trending_up'
    })

    const varianceColorClass = computed(() => {
      const variance = props.budgetData?.totalVariance || 0
      if (variance >= 0) return 'bg-positive'
      return 'bg-negative'
    })

    const varianceTextClass = computed(() => {
      const variance = props.budgetData?.totalVariance || 0
      if (variance >= 0) return 'text-positive'
      return 'text-negative'
    })

    // Status helpers
    const statusColorClass = computed(() => {
      const status = props.budgetData?.budgetStatus
      if (status === 'Over Budget') return 'bg-negative'
      if (status === 'On Budget') return 'bg-positive'
      return 'bg-info'
    })

    const statusTextClass = computed(() => {
      const status = props.budgetData?.budgetStatus
      if (status === 'Over Budget') return 'text-negative'
      if (status === 'On Budget') return 'text-positive'
      return 'text-info'
    })

    // Badge color for variance percentage
    const getVarianceBadgeColor = (percentage) => {
      if (percentage > 50) return 'negative'
      if (percentage > 25) return 'orange'
      return 'warning'
    }

    return {
      hasBudgetData,
      hasOverBudgetNodes,
      hasCriticalOverBudgetNodes,
      budgetOverviewSeries,
      budgetOverviewChartOptions,
      topOverBudgetNodes,
      formatCurrency,
      formatCurrencyShort,
      varianceLabel,
      varianceIcon,
      varianceColorClass,
      varianceTextClass,
      statusColorClass,
      statusTextClass,
      getVarianceBadgeColor
    }
  }
}
</script>

<style lang="scss" scoped>
.so-budget-chart {
  .chart-section {
    .chart-container {
      min-height: 300px;
    }

    .chart-loading,
    .chart-empty {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      min-height: 300px;
      text-align: center;
    }
  }

  .budget-summary {
    .summary-card {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 16px;
      border-radius: 8px;
      background: #f5f5f5;
      transition: all 0.3s ease;

      &:hover {
        background: #eeeeee;
        transform: translateY(-2px);
      }

      .summary-icon {
        width: 48px;
        height: 48px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
      }

      .summary-content {
        flex: 1;
        min-width: 0;

        .summary-value {
          font-size: 18px;
          font-weight: 700;
          line-height: 1.2;
          margin-bottom: 2px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .summary-label {
          font-size: 12px;
          font-weight: 500;
          color: #666;
        }
      }
    }
  }

  .over-budget-section {
    .over-budget-item {
      &:hover {
        background: #f5f5f5;
      }
    }
  }

  .critical-budget-section {
    .critical-node-card {
      transition: all 0.3s ease;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
    }
  }
}

// Responsive adjustments
@media (max-width: 768px) {
  .so-budget-chart {
    .budget-summary {
      .summary-card {
        .summary-value {
          font-size: 16px;
        }
      }
    }
  }
}
</style>
