<template>
  <div class="so-progress-chart">
    <!-- Status Distribution Chart -->
    <div class="chart-section">
      <div class="text-subtitle2 text-weight-bold q-mb-md">Status Distribution</div>
      <div v-if="!loading && hasStatusData" class="chart-container">
        <apexchart
          type="donut"
          height="300"
          :options="statusChartOptions"
          :series="statusSeries"
        />
      </div>
      <div v-else-if="loading" class="chart-loading">
        <q-spinner-dots size="48px" color="primary" />
      </div>
      <div v-else class="chart-empty">
        <q-icon name="pie_chart" size="48px" color="grey-5" />
        <p class="text-grey-6 q-mt-sm">No status data available</p>
      </div>
    </div>

    <q-separator class="q-my-lg" />

    <!-- Progress Ranges Chart -->
    <div class="chart-section">
      <div class="text-subtitle2 text-weight-bold q-mb-md">Progress Ranges</div>
      <div v-if="!loading && hasProgressRanges" class="chart-container">
        <apexchart
          type="bar"
          height="300"
          :options="progressRangesChartOptions"
          :series="progressRangesSeries"
        />
      </div>
      <div v-else-if="loading" class="chart-loading">
        <q-spinner-dots size="48px" color="primary" />
      </div>
      <div v-else class="chart-empty">
        <q-icon name="bar_chart" size="48px" color="grey-5" />
        <p class="text-grey-6 q-mt-sm">No progress range data available</p>
      </div>
    </div>

    <q-separator class="q-my-lg" />

    <!-- Hierarchy Level Progress -->
    <div class="chart-section">
      <div class="text-subtitle2 text-weight-bold q-mb-md">Progress by Hierarchy Level</div>
      <div v-if="!loading && hasHierarchyData" class="chart-container">
        <apexchart
          type="bar"
          height="300"
          :options="hierarchyChartOptions"
          :series="hierarchySeries"
        />
      </div>
      <div v-else-if="loading" class="chart-loading">
        <q-spinner-dots size="48px" color="primary" />
      </div>
      <div v-else class="chart-empty">
        <q-icon name="bar_chart" size="48px" color="grey-5" />
        <p class="text-grey-6 q-mt-sm">No hierarchy data available</p>
      </div>
    </div>

    <!-- Stats Summary -->
    <div class="stats-summary q-mt-lg">
      <div class="row q-col-gutter-sm">
        <div class="col-6 col-sm-3">
          <div class="stat-box">
            <div class="stat-value text-primary">{{ nodeTypeCount }}</div>
            <div class="stat-label">Node Types</div>
          </div>
        </div>
        <div class="col-6 col-sm-3">
          <div class="stat-box">
            <div class="stat-value text-positive">{{ completedPercentage }}%</div>
            <div class="stat-label">Completed</div>
          </div>
        </div>
        <div class="col-6 col-sm-3">
          <div class="stat-box">
            <div class="stat-value text-info">{{ inProgressPercentage }}%</div>
            <div class="stat-label">In Progress</div>
          </div>
        </div>
        <div class="col-6 col-sm-3">
          <div class="stat-box">
            <div class="stat-value text-grey-7">{{ notStartedPercentage }}%</div>
            <div class="stat-label">Not Started</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'
import VueApexCharts from 'vue3-apexcharts'
import { SO_COLORS } from 'src/constants/api.constants'

export default {
  name: 'SOProgressChart',

  components: {
    apexchart: VueApexCharts
  },

  props: {
    progressData: {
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
    const hasStatusData = computed(() => {
      return props.progressData?.statusDistribution &&
        Object.keys(props.progressData.statusDistribution).length > 0
    })

    const hasProgressRanges = computed(() => {
      return props.progressData?.progressRanges &&
        Object.keys(props.progressData.progressRanges).length > 0
    })

    const hasHierarchyData = computed(() => {
      return props.progressData?.hierarchyLevelProgress &&
        props.progressData.hierarchyLevelProgress.length > 0
    })

    // Status Distribution Chart
    const statusSeries = computed(() => {
      if (!hasStatusData.value) return []
      return Object.values(props.progressData.statusDistribution)
    })

    const statusChartOptions = computed(() => ({
      chart: {
        type: 'donut',
        fontFamily: 'Roboto, sans-serif',
        toolbar: {
          show: false
        }
      },
      labels: Object.keys(props.progressData?.statusDistribution || {}),
      colors: [
        SO_COLORS.STATUS['Completed'],
        SO_COLORS.STATUS['In Progress'],
        SO_COLORS.STATUS['Not Started'],
        SO_COLORS.STATUS['On Hold'],
        SO_COLORS.STATUS['Cancelled']
      ],
      legend: {
        position: 'bottom',
        fontSize: '13px',
        fontWeight: 500
      },
      dataLabels: {
        enabled: true,
        formatter: (val) => `${Math.round(val)}%`
      },
      plotOptions: {
        pie: {
          donut: {
            size: '65%',
            labels: {
              show: true,
              name: {
                show: true,
                fontSize: '14px',
                fontWeight: 600
              },
              value: {
                show: true,
                fontSize: '24px',
                fontWeight: 700,
                formatter: (val) => val
              },
              total: {
                show: true,
                label: 'Total Nodes',
                fontSize: '14px',
                fontWeight: 600,
                formatter: function (w) {
                  return w.globals.seriesTotals.reduce((a, b) => a + b, 0)
                }
              }
            }
          }
        }
      },
      tooltip: {
        y: {
          formatter: (val) => `${val} nodes`
        }
      },
      responsive: [{
        breakpoint: 768,
        options: {
          chart: {
            height: 250
          },
          legend: {
            position: 'bottom'
          }
        }
      }]
    }))

    // Progress Ranges Chart
    const progressRangesSeries = computed(() => {
      if (!hasProgressRanges.value) return []
      return [{
        name: 'Nodes',
        data: [
          props.progressData.progressRanges.range0to25 || 0,
          props.progressData.progressRanges.range26to50 || 0,
          props.progressData.progressRanges.range51to75 || 0,
          props.progressData.progressRanges.range76to99 || 0,
          props.progressData.progressRanges.range100 || 0
        ]
      }]
    })

    const progressRangesChartOptions = computed(() => ({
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
          columnWidth: '60%',
          borderRadius: 6,
          dataLabels: {
            position: 'top'
          }
        }
      },
      dataLabels: {
        enabled: true,
        offsetY: -20,
        style: {
          fontSize: '12px',
          fontWeight: 600
        }
      },
      colors: ['#2196F3'],
      xaxis: {
        categories: ['0-25%', '26-50%', '51-75%', '76-99%', '100%'],
        labels: {
          style: {
            fontSize: '12px',
            fontWeight: 500
          }
        }
      },
      yaxis: {
        title: {
          text: 'Number of Nodes',
          style: {
            fontSize: '13px',
            fontWeight: 600
          }
        },
        labels: {
          style: {
            fontSize: '12px'
          }
        }
      },
      grid: {
        borderColor: '#f1f1f1',
        strokeDashArray: 4
      },
      tooltip: {
        y: {
          formatter: (val) => `${val} nodes`
        }
      }
    }))

    // Hierarchy Level Progress Chart
    const hierarchySeries = computed(() => {
      if (!hasHierarchyData.value) return []
      return [
        {
          name: 'Completed',
          data: props.progressData.hierarchyLevelProgress.map(level => level.completedNodes)
        },
        {
          name: 'Total',
          data: props.progressData.hierarchyLevelProgress.map(level => level.totalNodes)
        }
      ]
    })

    const hierarchyChartOptions = computed(() => ({
      chart: {
        type: 'bar',
        fontFamily: 'Roboto, sans-serif',
        toolbar: {
          show: false
        },
        stacked: false
      },
      plotOptions: {
        bar: {
          horizontal: false,
          columnWidth: '70%',
          borderRadius: 6
        }
      },
      dataLabels: {
        enabled: false
      },
      colors: ['#4CAF50', '#E0E0E0'],
      xaxis: {
        categories: props.progressData?.hierarchyLevelProgress?.map(level =>
          level.levelName || `Level ${level.level}`
        ) || [],
        labels: {
          style: {
            fontSize: '12px',
            fontWeight: 500
          }
        }
      },
      yaxis: {
        title: {
          text: 'Number of Nodes',
          style: {
            fontSize: '13px',
            fontWeight: 600
          }
        },
        labels: {
          style: {
            fontSize: '12px'
          }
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
        shared: true,
        intersect: false,
        y: {
          formatter: (val) => `${val} nodes`
        }
      }
    }))

    // Stats calculations
    const nodeTypeCount = computed(() => {
      return Object.keys(props.progressData?.nodeTypeDistribution || {}).length
    })

    const getTotalNodes = () => {
      const dist = props.progressData?.statusDistribution || {}
      return Object.values(dist).reduce((sum, val) => sum + val, 0)
    }

    const completedPercentage = computed(() => {
      const total = getTotalNodes()
      const completed = props.progressData?.statusDistribution?.['Completed'] || 0
      return total > 0 ? Math.round((completed / total) * 100) : 0
    })

    const inProgressPercentage = computed(() => {
      const total = getTotalNodes()
      const inProgress = props.progressData?.statusDistribution?.['In Progress'] || 0
      return total > 0 ? Math.round((inProgress / total) * 100) : 0
    })

    const notStartedPercentage = computed(() => {
      const total = getTotalNodes()
      const notStarted = props.progressData?.statusDistribution?.['Not Started'] || 0
      return total > 0 ? Math.round((notStarted / total) * 100) : 0
    })

    return {
      hasStatusData,
      hasProgressRanges,
      hasHierarchyData,
      statusSeries,
      statusChartOptions,
      progressRangesSeries,
      progressRangesChartOptions,
      hierarchySeries,
      hierarchyChartOptions,
      nodeTypeCount,
      completedPercentage,
      inProgressPercentage,
      notStartedPercentage
    }
  }
}
</script>

<style lang="scss" scoped>
.so-progress-chart {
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

  .stats-summary {
    .stat-box {
      text-align: center;
      padding: 16px;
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
</style>
