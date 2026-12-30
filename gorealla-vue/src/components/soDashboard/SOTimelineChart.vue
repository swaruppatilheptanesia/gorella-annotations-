<template>
  <div class="so-timeline-chart">
    <!-- Timeline Header -->
    <div class="timeline-header q-mb-md">
      <div class="row items-center justify-between">
        <div class="col">
          <div class="text-subtitle1 text-weight-bold">Project Timeline</div>
        </div>
        <div class="col-auto">
          <q-btn-group outline>
            <q-btn
              :outline="viewMode !== 'day'"
              :unelevated="viewMode === 'day'"
              label="Day"
              size="sm"
              @click="viewMode = 'day'"
            />
            <q-btn
              :outline="viewMode !== 'week'"
              :unelevated="viewMode === 'week'"
              label="Week"
              size="sm"
              @click="viewMode = 'week'"
            />
            <q-btn
              :outline="viewMode !== 'month'"
              :unelevated="viewMode === 'month'"
              label="Month"
              size="sm"
              @click="viewMode = 'month'"
            />
          </q-btn-group>
        </div>
      </div>
    </div>

    <!-- Timeline Chart -->
    <div v-if="!loading && hasTimelineData" class="timeline-container">
      <apexchart
        type="rangeBar"
        height="400"
        :options="timelineChartOptions"
        :series="timelineSeries"
      />
    </div>

    <!-- Loading State -->
    <div v-else-if="loading" class="timeline-loading">
      <q-spinner-dots size="48px" color="primary" />
      <p class="text-grey-6 q-mt-md">Loading timeline...</p>
    </div>

    <!-- Empty State -->
    <div v-else class="timeline-empty">
      <q-icon name="event" size="48px" color="grey-5" />
      <p class="text-grey-6 q-mt-md">No timeline data available</p>
    </div>

    <!-- Timeline Legend -->
    <div v-if="hasTimelineData" class="timeline-legend q-mt-md">
      <div class="row q-col-gutter-sm">
        <div class="col-auto">
          <div class="legend-item">
            <div class="legend-color bg-positive"></div>
            <span class="legend-label">Completed</span>
          </div>
        </div>
        <div class="col-auto">
          <div class="legend-item">
            <div class="legend-color bg-primary"></div>
            <span class="legend-label">In Progress</span>
          </div>
        </div>
        <div class="col-auto">
          <div class="legend-item">
            <div class="legend-color bg-grey"></div>
            <span class="legend-label">Not Started</span>
          </div>
        </div>
        <div class="col-auto">
          <div class="legend-item">
            <div class="legend-color bg-orange"></div>
            <span class="legend-label">On Hold</span>
          </div>
        </div>
        <div class="col-auto">
          <div class="legend-item">
            <div class="legend-color bg-negative"></div>
            <span class="legend-label">Delayed</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, watch } from 'vue'
import VueApexCharts from 'vue3-apexcharts'
import { NODE_STATUS } from 'src/constants/api.constants'

export default {
  name: 'SOTimelineChart',

  components: {
    apexchart: VueApexCharts
  },

  props: {
    timelineData: {
      type: Array,
      default: () => []
    },
    loading: {
      type: Boolean,
      default: false
    }
  },

  setup(props) {
    const viewMode = ref('month')

    // Check if data exists
    const hasTimelineData = computed(() => {
      return props.timelineData && props.timelineData.length > 0
    })

    // Prepare timeline series data
    const timelineSeries = computed(() => {
      if (!hasTimelineData.value) return []

      // Group by status
      const grouped = {
        'Completed': [],
        'In Progress': [],
        'Not Started': [],
        'On Hold': []
      }

      props.timelineData.forEach(node => {
        const status = node.status || 'Not Started'
        const startDate = node.startDate ? new Date(node.startDate).getTime() : null
        const endDate = node.endDate ? new Date(node.endDate).getTime() : null

        if (startDate && endDate && grouped[status]) {
          grouped[status].push({
            x: node.nodeName,
            y: [startDate, endDate],
            fillColor: getStatusColor(status),
            meta: {
              nodeId: node.nodeId,
              status: status,
              progress: node.completionPercentage || 0,
              isDelayed: node.delayDays > 0
            }
          })
        }
      })

      // Convert to series format
      return Object.keys(grouped)
        .filter(status => grouped[status].length > 0)
        .map(status => ({
          name: status,
          data: grouped[status]
        }))
    })

    // Timeline chart options
    const timelineChartOptions = computed(() => ({
      chart: {
        type: 'rangeBar',
        fontFamily: 'Roboto, sans-serif',
        toolbar: {
          show: true,
          tools: {
            download: true,
            selection: false,
            zoom: true,
            zoomin: true,
            zoomout: true,
            pan: true,
            reset: true
          }
        },
        events: {
          dataPointSelection: (event, chartContext, config) => {
            const data = config.w.config.series[config.seriesIndex].data[config.dataPointIndex]
            console.log('Selected node:', data.meta)
          }
        }
      },
      plotOptions: {
        bar: {
          horizontal: true,
          barHeight: '70%',
          rangeBarGroupRows: false
        }
      },
      dataLabels: {
        enabled: true,
        formatter: (val, opts) => {
          const meta = opts.w.config.series[opts.seriesIndex].data[opts.dataPointIndex].meta
          return `${meta.progress}%`
        },
        style: {
          fontSize: '11px',
          fontWeight: 600
        }
      },
      xaxis: {
        type: 'datetime',
        labels: {
          datetimeUTC: false,
          format: getDateFormat()
        }
      },
      yaxis: {
        labels: {
          style: {
            fontSize: '12px'
          },
          maxWidth: 200
        }
      },
      grid: {
        borderColor: '#f1f1f1',
        strokeDashArray: 4,
        row: {
          colors: ['#f5f5f5', 'transparent'],
          opacity: 0.5
        }
      },
      tooltip: {
        custom: ({ series, seriesIndex, dataPointIndex, w }) => {
          const data = w.config.series[seriesIndex].data[dataPointIndex]
          const startDate = new Date(data.y[0]).toLocaleDateString()
          const endDate = new Date(data.y[1]).toLocaleDateString()
          
          return `
            <div class="timeline-tooltip">
              <div class="tooltip-title">${data.x}</div>
              <div class="tooltip-row">
                <span>Status:</span>
                <span>${data.meta.status}</span>
              </div>
              <div class="tooltip-row">
                <span>Progress:</span>
                <span>${data.meta.progress}%</span>
              </div>
              <div class="tooltip-row">
                <span>Start:</span>
                <span>${startDate}</span>
              </div>
              <div class="tooltip-row">
                <span>End:</span>
                <span>${endDate}</span>
              </div>
              ${data.meta.isDelayed ? '<div class="tooltip-delayed">Delayed</div>' : ''}
            </div>
          `
        }
      },
      legend: {
        show: false
      }
    }))

    // Get status color
    const getStatusColor = (status) => {
      switch (status) {
        case NODE_STATUS.COMPLETED:
          return '#4CAF50'
        case NODE_STATUS.IN_PROGRESS:
          return '#2196F3'
        case NODE_STATUS.NOT_STARTED:
          return '#9E9E9E'
        case NODE_STATUS.ON_HOLD:
          return '#FF9800'
        default:
          return '#9E9E9E'
      }
    }

    // Get date format based on view mode
    const getDateFormat = () => {
      switch (viewMode.value) {
        case 'day':
          return 'dd MMM'
        case 'week':
          return 'dd MMM'
        case 'month':
          return 'MMM yyyy'
        default:
          return 'dd MMM yyyy'
      }
    }

    return {
      viewMode,
      hasTimelineData,
      timelineSeries,
      timelineChartOptions
    }
  }
}
</script>

<style lang="scss" scoped>
.so-timeline-chart {
  .timeline-container {
    min-height: 400px;
  }

  .timeline-loading,
  .timeline-empty {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 400px;
    text-align: center;
  }

  .timeline-legend {
    display: flex;
    justify-content: center;
    flex-wrap: wrap;

    .legend-item {
      display: flex;
      align-items: center;
      gap: 8px;

      .legend-color {
        width: 16px;
        height: 16px;
        border-radius: 4px;
      }

      .legend-label {
        font-size: 12px;
        color: #666;
      }
    }
  }
}

// Global tooltip styles (outside scoped)
:global(.timeline-tooltip) {
  padding: 12px;
  background: white;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);

  .tooltip-title {
    font-weight: 700;
    font-size: 14px;
    margin-bottom: 8px;
    color: #1976d2;
  }

  .tooltip-row {
    display: flex;
    justify-content: space-between;
    gap: 16px;
    font-size: 12px;
    margin-bottom: 4px;

    span:first-child {
      color: #666;
    }

    span:last-child {
      font-weight: 600;
      color: #424242;
    }
  }

  .tooltip-delayed {
    margin-top: 8px;
    padding: 4px 8px;
    background: #f44336;
    color: white;
    border-radius: 4px;
    text-align: center;
    font-size: 11px;
    font-weight: 600;
  }
}
</style>
