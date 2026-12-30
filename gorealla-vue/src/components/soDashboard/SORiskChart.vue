<template>
  <div class="so-risk-chart">
    <!-- Overall Risk Level -->
    <div class="risk-overview q-mb-lg">
      <div class="risk-level-display">
        <div class="risk-icon-container" :class="overallRiskColorClass">
          <q-icon name="shield" size="48px" color="white" />
        </div>
        <div class="risk-level-info">
          <div class="text-h4 text-weight-bold" :class="overallRiskTextClass">
            {{ riskData.overallRiskLevel }}
          </div>
          <div class="text-subtitle2 text-grey-7">Overall Risk Level</div>
          <div class="text-caption text-grey-6">
            Score: {{ riskData.overallRiskScore?.toFixed(1) || 0 }}/100
          </div>
        </div>
      </div>

      <!-- Risk Score Progress -->
      <q-linear-progress
        :value="riskData.overallRiskScore / 100"
        :color="getRiskColor(riskData.overallRiskLevel)"
        size="8px"
        class="q-mt-md"
        rounded
      />
    </div>

    <q-separator class="q-my-lg" />

    <!-- Risk Distribution Chart -->
    <div class="chart-section">
      <div class="text-subtitle2 text-weight-bold q-mb-md">Risk Distribution</div>
      <div v-if="!loading && hasRiskDistribution" class="chart-container">
        <apexchart
          type="donut"
          height="280"
          :options="riskDistributionChartOptions"
          :series="riskDistributionSeries"
        />
      </div>
      <div v-else-if="loading" class="chart-loading">
        <q-spinner-dots size="48px" color="primary" />
      </div>
      <div v-else class="chart-empty">
        <q-icon name="pie_chart" size="48px" color="grey-5" />
        <p class="text-grey-6 q-mt-sm">No risk distribution data</p>
      </div>
    </div>

    <q-separator class="q-my-lg" />

    <!-- Risk Categories -->
    <div class="risk-categories">
      <div class="text-subtitle2 text-weight-bold q-mb-md">Risk Categories</div>

      <!-- Schedule Risk -->
      <div class="risk-category-item q-mb-md">
        <div class="category-header">
          <div class="category-name">
            <q-icon name="schedule" size="sm" class="q-mr-xs" />
            Schedule Risk
          </div>
          <q-chip
            :color="getRiskColor(riskData.scheduleRisk?.riskLevel)"
            text-color="white"
            size="sm"
          >
            {{ riskData.scheduleRisk?.riskLevel || 'Low' }}
          </q-chip>
        </div>
        <q-linear-progress
          :value="(riskData.scheduleRisk?.riskScore || 0) / 100"
          :color="getRiskColor(riskData.scheduleRisk?.riskLevel)"
          size="6px"
          class="q-mt-sm"
          rounded
        />
        <div class="text-caption text-grey-7 q-mt-xs">
          Score: {{ riskData.scheduleRisk?.riskScore?.toFixed(1) || 0 }}/100
        </div>
      </div>

      <!-- Budget Risk -->
      <div class="risk-category-item">
        <div class="category-header">
          <div class="category-name">
            <q-icon name="account_balance" size="sm" class="q-mr-xs" />
            Budget Risk
          </div>
          <q-chip
            :color="getRiskColor(riskData.budgetRisk?.riskLevel)"
            text-color="white"
            size="sm"
          >
            {{ riskData.budgetRisk?.riskLevel || 'Low' }}
          </q-chip>
        </div>
        <q-linear-progress
          :value="(riskData.budgetRisk?.riskScore || 0) / 100"
          :color="getRiskColor(riskData.budgetRisk?.riskLevel)"
          size="6px"
          class="q-mt-sm"
          rounded
        />
        <div class="text-caption text-grey-7 q-mt-xs">
          Score: {{ riskData.budgetRisk?.riskScore?.toFixed(1) || 0 }}/100
        </div>
      </div>
    </div>

    <q-separator class="q-my-lg" />

    <!-- Critical & High Risk Nodes -->
    <div v-if="hasCriticalRiskNodes" class="critical-risk-section">
      <div class="text-subtitle2 text-weight-bold q-mb-md">
        <q-icon name="error" color="negative" size="sm" class="q-mr-xs" />
        Critical Risk Nodes
        <q-chip size="sm" color="negative" text-color="white">
          {{ riskData.criticalRiskNodes.length }}
        </q-chip>
      </div>

      <q-list bordered separator class="rounded-borders">
        <q-item
          v-for="node in topCriticalRiskNodes"
          :key="node.nodeId"
          class="risk-node-item"
        >
          <q-item-section avatar>
            <q-avatar color="negative" text-color="white" size="md">
              <q-icon name="warning" />
            </q-avatar>
          </q-item-section>

          <q-item-section>
            <q-item-label class="text-weight-medium">{{ node.nodeName }}</q-item-label>
            <q-item-label caption>
              <q-chip
                v-for="factor in node.riskFactors?.slice(0, 2)"
                :key="factor"
                size="xs"
                color="grey-3"
                text-color="grey-8"
                class="q-mr-xs"
              >
                {{ factor }}
              </q-chip>
            </q-item-label>
          </q-item-section>

          <q-item-section side>
            <div class="text-right">
              <div class="text-subtitle2 text-weight-bold text-negative">
                {{ node.riskScore?.toFixed(0) }}
              </div>
              <div class="text-caption text-grey-6">Risk Score</div>
            </div>
          </q-item-section>
        </q-item>
      </q-list>
    </div>

    <div v-if="hasHighRiskNodes" class="high-risk-section q-mt-lg">
      <div class="text-subtitle2 text-weight-bold q-mb-md">
        <q-icon name="warning" color="orange" size="sm" class="q-mr-xs" />
        High Risk Nodes
        <q-chip size="sm" color="orange" text-color="white">
          {{ riskData.highRiskNodes.length }}
        </q-chip>
      </div>

      <div class="row q-col-gutter-sm">
        <div
          v-for="node in riskData.highRiskNodes.slice(0, 4)"
          :key="node.nodeId"
          class="col-12"
        >
          <q-card flat bordered class="high-risk-card">
            <q-card-section class="q-pa-sm">
              <div class="row items-center q-col-gutter-xs">
                <div class="col-auto">
                  <q-icon name="warning" color="orange" size="md" />
                </div>
                <div class="col">
                  <div class="text-subtitle2 text-weight-medium ellipsis">
                    {{ node.nodeName }}
                  </div>
                  <div class="text-caption text-grey-7">
                    {{ node.riskFactors?.[0] || 'Multiple factors' }}
                  </div>
                </div>
                <div class="col-auto">
                  <div class="text-subtitle2 text-weight-bold text-orange">
                    {{ node.riskScore?.toFixed(0) }}
                  </div>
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
import { SO_COLORS, SO_RISK_LEVELS } from 'src/constants/api.constants'

export default {
  name: 'SORiskChart',

  components: {
    apexchart: VueApexCharts
  },

  props: {
    riskData: {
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
    const hasRiskDistribution = computed(() => {
      return props.riskData?.riskDistribution &&
        Object.keys(props.riskData.riskDistribution).length > 0
    })

    const hasCriticalRiskNodes = computed(() => {
      return props.riskData?.criticalRiskNodes &&
        props.riskData.criticalRiskNodes.length > 0
    })

    const hasHighRiskNodes = computed(() => {
      return props.riskData?.highRiskNodes &&
        props.riskData.highRiskNodes.length > 0
    })

    // Risk Distribution Chart
    const riskDistributionSeries = computed(() => {
      if (!hasRiskDistribution.value) return []
      const dist = props.riskData.riskDistribution
      return [
        dist.criticalRiskNodes || 0,
        dist.highRiskNodes || 0,
        dist.mediumRiskNodes || 0,
        dist.lowRiskNodes || 0
      ]
    })

    const riskDistributionChartOptions = computed(() => ({
      chart: {
        type: 'donut',
        fontFamily: 'Roboto, sans-serif',
        toolbar: {
          show: false
        }
      },
      labels: ['Critical', 'High', 'Medium', 'Low'],
      colors: [
        SO_COLORS.RISK.Critical,
        SO_COLORS.RISK.High,
        SO_COLORS.RISK.Medium,
        SO_COLORS.RISK.Low
      ],
      legend: {
        position: 'bottom',
        fontSize: '13px',
        fontWeight: 500
      },
      dataLabels: {
        enabled: true,
        formatter: (val, opts) => {
          return opts.w.config.series[opts.seriesIndex]
        },
        style: {
          fontSize: '14px',
          fontWeight: 600
        }
      },
      plotOptions: {
        pie: {
          donut: {
            size: '60%',
            labels: {
              show: true,
              name: {
                show: true,
                fontSize: '14px',
                fontWeight: 600
              },
              value: {
                show: true,
                fontSize: '20px',
                fontWeight: 700
              },
              total: {
                show: true,
                label: 'Total',
                fontSize: '14px',
                fontWeight: 600
              }
            }
          }
        }
      },
      tooltip: {
        y: {
          formatter: (val) => `${val} nodes`
        }
      }
    }))

    // Top critical risk nodes (limit to 5)
    const topCriticalRiskNodes = computed(() => {
      if (!hasCriticalRiskNodes.value) return []
      const r = props.riskData
      return r.criticalRiskNodes
        .sort((a, b) => b.riskScore - a.riskScore)
        .slice(0, 5)
    })

    // Risk color helpers
    const getRiskColor = (riskLevel) => {
      switch (riskLevel) {
        case SO_RISK_LEVELS.CRITICAL:
          return 'negative'
        case SO_RISK_LEVELS.HIGH:
          return 'orange'
        case SO_RISK_LEVELS.MEDIUM:
          return 'warning'
        case SO_RISK_LEVELS.LOW:
          return 'positive'
        default:
          return 'grey'
      }
    }

    const overallRiskColorClass = computed(() => {
      const color = getRiskColor(props.riskData?.overallRiskLevel)
      return `bg-${color}`
    })

    const overallRiskTextClass = computed(() => {
      const color = getRiskColor(props.riskData?.overallRiskLevel)
      return `text-${color}`
    })

    return {
      hasRiskDistribution,
      hasCriticalRiskNodes,
      hasHighRiskNodes,
      riskDistributionSeries,
      riskDistributionChartOptions,
      topCriticalRiskNodes,
      getRiskColor,
      overallRiskColorClass,
      overallRiskTextClass
    }
  }
}
</script>

<style lang="scss" scoped>
.so-risk-chart {
  .risk-overview {
    .risk-level-display {
      display: flex;
      align-items: center;
      gap: 16px;

      .risk-icon-container {
        width: 80px;
        height: 80px;
        border-radius: 16px;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
      }

      .risk-level-info {
        flex: 1;
      }
    }
  }

  .chart-section {
    .chart-container {
      min-height: 280px;
    }

    .chart-loading,
    .chart-empty {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      min-height: 280px;
      text-align: center;
    }
  }

  .risk-categories {
    .risk-category-item {
      padding: 12px;
      border-radius: 8px;
      background: #f5f5f5;

      .category-header {
        display: flex;
        align-items: center;
        justify-content: space-between;

        .category-name {
          display: flex;
          align-items: center;
          font-weight: 600;
          font-size: 14px;
        }
      }
    }
  }

  .critical-risk-section,
  .high-risk-section {
    .risk-node-item {
      &:hover {
        background: #f5f5f5;
      }
    }

    .high-risk-card {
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
  .so-risk-chart {
    .risk-overview {
      .risk-level-display {
        flex-direction: column;
        text-align: center;

        .risk-icon-container {
          width: 64px;
          height: 64px;
        }
      }
    }
  }
}
</style>
