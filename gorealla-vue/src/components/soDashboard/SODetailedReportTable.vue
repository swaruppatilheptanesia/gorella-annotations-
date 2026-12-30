<template>
  <div class="so-detailed-report-table">
    <!-- Table Toolbar -->
    <div class="table-toolbar q-mb-md">
      <div class="row items-center q-col-gutter-sm">
        <div class="col-12 col-sm-6">
          <q-input
            v-model="searchTerm"
            dense
            outlined
            placeholder="Search nodes..."
            debounce="300"
          >
            <template v-slot:prepend>
              <q-icon name="search" />
            </template>
            <template v-slot:append>
              <q-icon
                v-if="searchTerm"
                name="close"
                class="cursor-pointer"
                @click="searchTerm = ''"
              />
            </template>
          </q-input>
        </div>
        <div class="col-12 col-sm-6 text-right">
          <q-btn-group outline>
            <q-btn
              outline
              icon="visibility"
              label="Columns"
              @click="showColumnSelector = true"
            >
              <q-tooltip>Select visible columns</q-tooltip>
            </q-btn>
            <q-btn
              outline
              icon="download"
              label="Export"
              @click="exportTable"
            >
              <q-tooltip>Export table data</q-tooltip>
            </q-btn>
          </q-btn-group>
        </div>
      </div>
    </div>

    <!-- Main Table -->
    <q-table
      :rows="filteredRows"
      :columns="visibleColumns"
      :loading="loading"
      :pagination="paginationModel"
      @request="handlePageChange"
      row-key="nodeId"
      flat
      bordered
      class="report-table"
      :rows-per-page-options="[10, 20, 50, 100]"
    >
      <!-- Loading slot -->
      <template v-slot:loading>
        <q-inner-loading showing color="primary">
          <q-spinner-dots size="50px" />
        </q-inner-loading>
      </template>

      <!-- Node Name with icon -->
      <template v-slot:body-cell-nodeName="props">
        <q-td :props="props" class="cursor-pointer" @click="$emit('row-click', props.row)">
          <div class="node-name-cell">
            <q-icon
              :name="getNodeTypeIcon(props.row.nodeType)"
              size="sm"
              :color="getNodeTypeColor(props.row.nodeType)"
              class="q-mr-xs"
            />
            <span class="text-weight-medium">{{ props.value }}</span>
          </div>
        </q-td>
      </template>

      <!-- Status badge -->
      <template v-slot:body-cell-status="props">
        <q-td :props="props">
          <SOStatusBadge :status="props.value" />
        </q-td>
      </template>

      <!-- Priority badge -->
      <template v-slot:body-cell-priority="props">
        <q-td :props="props">
          <q-badge
            :color="getPriorityColor(props.value)"
            :label="props.value"
          />
        </q-td>
      </template>

      <!-- Progress bar -->
      <template v-slot:body-cell-completionPercentage="props">
        <q-td :props="props">
          <SOProgressBar
            :percentage="props.value"
            :show-label="true"
          />
        </q-td>
      </template>

      <!-- Budget indicator -->
      <template v-slot:body-cell-budgetAmount="props">
        <q-td :props="props">
          <div class="budget-cell">
            <div class="text-weight-medium">{{ formatCurrency(props.value) }}</div>
            <SOBudgetIndicator
              v-if="props.row.actualCost"
              :budgeted="props.value"
              :actual="props.row.actualCost"
            />
          </div>
        </q-td>
      </template>

      <!-- Risk indicator -->
      <template v-slot:body-cell-riskLevel="props">
        <q-td :props="props">
          <SORiskIndicator
            :risk-level="props.value"
            :risk-score="props.row.riskScore"
          />
        </q-td>
      </template>

      <!-- Timeline status -->
      <template v-slot:body-cell-timelineStatus="props">
        <q-td :props="props">
          <q-chip
            :color="getTimelineColor(props.value)"
            text-color="white"
            size="sm"
            dense
          >
            {{ props.value }}
          </q-chip>
        </q-td>
      </template>

      <!-- Delay days -->
      <template v-slot:body-cell-delayDays="props">
        <q-td :props="props">
          <div v-if="props.value > 0" class="delay-cell">
            <q-icon name="schedule" size="xs" color="negative" class="q-mr-xs" />
            <span class="text-negative text-weight-medium">{{ props.value }} days</span>
          </div>
          <div v-else class="text-grey-6">-</div>
        </q-td>
      </template>

      <!-- Actions -->
      <template v-slot:body-cell-actions="props">
        <q-td :props="props">
          <div class="action-buttons">
            <q-btn
              flat
              round
              dense
              icon="visibility"
              size="sm"
              color="primary"
              @click.stop="$emit('row-click', props.row)"
            >
              <q-tooltip>View details</q-tooltip>
            </q-btn>
            <q-btn
              flat
              round
              dense
              icon="edit"
              size="sm"
              color="primary"
              @click.stop="handleEdit(props.row)"
            >
              <q-tooltip>Edit node</q-tooltip>
            </q-btn>
          </div>
        </q-td>
      </template>

      <!-- No data slot -->
      <template v-slot:no-data>
        <div class="full-width text-center q-pa-lg">
          <q-icon name="inbox" size="64px" color="grey-5" />
          <p class="text-h6 text-grey-7 q-mt-md">No nodes found</p>
          <p class="text-body2 text-grey-6">Try adjusting your filters</p>
        </div>
      </template>
    </q-table>

    <!-- Column Selector Dialog -->
    <q-dialog v-model="showColumnSelector">
      <q-card style="min-width: 400px">
        <q-card-section>
          <div class="text-h6">Select Visible Columns</div>
        </q-card-section>

        <q-separator />

        <q-card-section class="scroll" style="max-height: 400px">
          <q-list>
            <q-item
              v-for="col in allColumns.filter(c => c.name !== 'actions')"
              :key="col.name"
              tag="label"
              dense
            >
              <q-item-section avatar>
                <q-checkbox v-model="selectedColumns" :val="col.name" />
              </q-item-section>
              <q-item-section>
                <q-item-label>{{ col.label }}</q-item-label>
              </q-item-section>
            </q-item>
          </q-list>
        </q-card-section>

        <q-separator />

        <q-card-actions align="right">
          <q-btn flat label="Reset" @click="resetColumns" />
          <q-btn flat label="Close" color="primary" v-close-popup />
        </q-card-actions>
      </q-card>
    </q-dialog>
  </div>
</template>

<script>
import { ref, computed } from 'vue'
import SOStatusBadge from './SOStatusBadge.vue'
import SOProgressBar from './SOProgressBar.vue'
import SOBudgetIndicator from './SOBudgetIndicator.vue'
import SORiskIndicator from './SORiskIndicator.vue'

export default {
  name: 'SODetailedReportTable',

  components: {
    SOStatusBadge,
    SOProgressBar,
    SOBudgetIndicator,
    SORiskIndicator
  },

  props: {
    reportData: {
      type: Array,
      default: () => []
    },
    loading: {
      type: Boolean,
      default: false
    },
    pagination: {
      type: Object,
      default: () => ({
        page: 0,
        rowsPerPage: 20,
        rowsNumber: 0
      })
    }
  },

  emits: ['page-change', 'row-click'],

  setup(props, { emit }) {
    // Search
    const searchTerm = ref('')

    // Column visibility
    const showColumnSelector = ref(false)
    const defaultColumns = [
      'nodeName',
      'nodeType',
      'status',
      'priority',
      'completionPercentage',
      'budgetAmount',
      'riskLevel',
      'actions'
    ]
    const selectedColumns = ref([...defaultColumns])

    // All available columns
    const allColumns = [
      {
        name: 'nodeName',
        label: 'Node Name',
        field: 'nodeName',
        align: 'left',
        sortable: true,
        required: true
      },
      {
        name: 'nodeType',
        label: 'Type',
        field: 'nodeType',
        align: 'left',
        sortable: true
      },
      {
        name: 'status',
        label: 'Status',
        field: 'status',
        align: 'center',
        sortable: true
      },
      {
        name: 'priority',
        label: 'Priority',
        field: 'priority',
        align: 'center',
        sortable: true
      },
      {
        name: 'completionPercentage',
        label: 'Progress',
        field: 'completionPercentage',
        align: 'center',
        sortable: true
      },
      {
        name: 'budgetAmount',
        label: 'Budget',
        field: 'budgetAmount',
        align: 'right',
        sortable: true
      },
      {
        name: 'actualCost',
        label: 'Actual Cost',
        field: 'actualCost',
        align: 'right',
        sortable: true,
        format: (val) => formatCurrency(val)
      },
      {
        name: 'riskLevel',
        label: 'Risk',
        field: 'riskLevel',
        align: 'center',
        sortable: true
      },
      {
        name: 'riskScore',
        label: 'Risk Score',
        field: 'riskScore',
        align: 'center',
        sortable: true,
        format: (val) => val ? val.toFixed(1) : '-'
      },
      {
        name: 'timelineStatus',
        label: 'Timeline',
        field: 'timelineStatus',
        align: 'center',
        sortable: true
      },
      {
        name: 'delayDays',
        label: 'Delay',
        field: 'delayDays',
        align: 'center',
        sortable: true
      },
      {
        name: 'hierarchyLevel',
        label: 'Level',
        field: 'hierarchyLevel',
        align: 'center',
        sortable: true
      },
      {
        name: 'actions',
        label: 'Actions',
        field: 'actions',
        align: 'center',
        required: true
      }
    ]

    // Visible columns based on selection
    const visibleColumns = computed(() => {
      return allColumns.filter(col =>
        col.required || selectedColumns.value.includes(col.name)
      )
    })

    // Pagination model
    const paginationModel = computed({
      get: () => ({
        page: props.pagination.page + 1, // API uses 0-based, QTable uses 1-based
        rowsPerPage: props.pagination.rowsPerPage,
        rowsNumber: props.pagination.rowsNumber
      }),
      // eslint-disable-next-line no-unused-vars
      set: (val) => {
        // Handled by handlePageChange
      }
    })

    // Filtered rows based on search
    const filteredRows = computed(() => {
      if (!searchTerm.value) return props.reportData

      const search = searchTerm.value.toLowerCase()
      return props.reportData.filter(row => {
        return row.nodeName?.toLowerCase().includes(search) ||
          row.nodeType?.toLowerCase().includes(search) ||
          row.status?.toLowerCase().includes(search)
      })
    })

    // Methods
    const handlePageChange = (requestProps) => {
      emit('page-change', {
        page: requestProps.pagination.page - 1, // Convert back to 0-based
        rowsPerPage: requestProps.pagination.rowsPerPage
      })
    }

    const handleEdit = (row) => {
      // Navigate to node edit or open edit dialog
      console.log('Edit node:', row)
    }

    const resetColumns = () => {
      selectedColumns.value = [...defaultColumns]
    }

    const exportTable = () => {
      // Export functionality - could export to CSV or Excel
      console.log('Export table data')
    }

    // Format helpers
    const formatCurrency = (value) => {
      if (value === null || value === undefined) return '₹0'
      return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
        maximumFractionDigits: 0
      }).format(value)
    }

    // Icon and color helpers
    const getNodeTypeIcon = (nodeType) => {
      const iconMap = {
        'Project': 'business',
        'Building': 'apartment',
        'Wing': 'domain',
        'Floor': 'layers',
        'Unit': 'home',
        'Room': 'meeting_room',
        'Work Item': 'construction'
      }
      return iconMap[nodeType] || 'folder'
    }

    const getNodeTypeColor = (nodeType) => {
      const colorMap = {
        'Project': 'primary',
        'Building': 'secondary',
        'Wing': 'accent',
        'Floor': 'info',
        'Unit': 'positive',
        'Room': 'warning',
        'Work Item': 'orange'
      }
      return colorMap[nodeType] || 'grey'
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

    return {
      searchTerm,
      showColumnSelector,
      selectedColumns,
      allColumns,
      visibleColumns,
      paginationModel,
      filteredRows,
      handlePageChange,
      handleEdit,
      resetColumns,
      exportTable,
      formatCurrency,
      getNodeTypeIcon,
      getNodeTypeColor,
      getPriorityColor,
      getTimelineColor
    }
  }
}
</script>

<style lang="scss" scoped>
.so-detailed-report-table {
  .table-toolbar {
    background: white;
    padding: 12px;
    border-radius: 8px 8px 0 0;
    border: 1px solid #e0e0e0;
    border-bottom: none;
  }

  .report-table {
    box-shadow: none;

    :deep(.q-table__top) {
      padding: 12px;
      background: white;
    }

    :deep(.q-table__bottom) {
      background: white;
    }

    :deep(thead tr th) {
      background: #f5f5f5;
      font-weight: 600;
      font-size: 13px;
      color: #424242;
    }

    :deep(tbody tr) {
      &:hover {
        background: #f9f9f9;
      }
    }

    .node-name-cell {
      display: flex;
      align-items: center;

      &:hover {
        color: #1976d2;
      }
    }

    .budget-cell {
      .text-weight-medium {
        margin-bottom: 4px;
      }
    }

    .delay-cell {
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .action-buttons {
      display: flex;
      gap: 4px;
      justify-content: center;
    }
  }
}
</style>
