<template>
  <q-page class="so-dashboard-page">
    <!-- Header -->
    <SODashboardHeader
      :project-name="projectName"
      :last-refresh="lastRefreshTime"
      :is-loading="isAnyLoading"
      :auto-refresh-enabled="autoRefreshEnabled"
      :filters-count="activeFiltersCount"
      @refresh="handleRefresh"
      @toggle-filters="showFiltersDrawer = true"
      @toggle-auto-refresh="handleToggleAutoRefresh"
      @export-pdf="handleExportPDF"
      @export-excel="handleExportExcel"
    />

    <!-- Filters Drawer -->
    <SODashboardFilters
      v-model="showFiltersDrawer"
      :filters="currentFilters"
      :default-filters="defaultFilters"
      @apply="handleApplyFilters"
      @reset="handleResetFilters"
      @quick-filter="handleQuickFilter"
    />

    <!-- Loading Overlay -->
    <div v-if="isLoading" class="loading-overlay">
      <q-spinner-dots size="80px" color="primary" />
      <p class="text-h6 q-mt-md">Loading dashboard...</p>
    </div>

    <!-- Dashboard Content -->
    <div v-else-if="hasDashboardData" class="dashboard-content">
      <!-- Insights Banner -->
      <SODashboardInsights
        v-if="insightsData"
        :insights="insightsData"
        class="q-mb-md"
        @view-summary="showSummaryDialog = true"
      />

      <!-- KPI Cards Section -->
      <SOKPICards
        v-if="kpiMetrics"
        :kpi-data="kpiMetrics"
        class="q-mb-lg"
        @refresh="handleRefreshSection('kpi')"
      />

      <!-- Charts and Data Section -->
      <div class="row q-col-gutter-md">
        <!-- Left Column: Charts and Report -->
        <div class="col-12 col-md-8">
          <!-- Progress Chart -->
          <q-card flat bordered class="q-mb-md">
            <q-card-section>
              <div class="row items-center justify-between q-mb-md">
                <div class="text-h6">Progress Distribution</div>
                <q-btn
                  flat
                  round
                  dense
                  icon="refresh"
                  color="primary"
                  size="sm"
                  @click="handleRefreshSection('progress')"
                  :loading="isLoadingProgress"
                >
                  <q-tooltip>Refresh progress data</q-tooltip>
                </q-btn>
              </div>
              <SOProgressChart
                v-if="progressData"
                :progress-data="progressData"
                :loading="isLoadingProgress"
              />
              <div v-else class="text-center text-grey-6 q-py-xl">
                <q-icon name="insert_chart" size="48px" />
                <p class="q-mt-md">No progress data available</p>
              </div>
            </q-card-section>
          </q-card>

          <!-- Budget Chart -->
          <q-card flat bordered class="q-mb-md">
            <q-card-section>
              <div class="row items-center justify-between q-mb-md">
                <div class="text-h6">Budget Analysis</div>
                <q-btn
                  flat
                  round
                  dense
                  icon="refresh"
                  color="primary"
                  size="sm"
                  @click="handleRefreshSection('budget')"
                  :loading="isLoadingBudget"
                >
                  <q-tooltip>Refresh budget data</q-tooltip>
                </q-btn>
              </div>
              <SOBudgetChart
                v-if="budgetData"
                :budget-data="budgetData"
                :loading="isLoadingBudget"
              />
              <div v-else class="text-center text-grey-6 q-py-xl">
                <q-icon name="account_balance" size="48px" />
                <p class="q-mt-md">No budget data available</p>
              </div>
            </q-card-section>
          </q-card>

          <!-- Detailed Report Table -->
          <q-card flat bordered>
            <q-card-section>
              <div class="row items-center justify-between q-mb-md">
                <div class="text-h6">Detailed Node Report</div>
                <q-btn
                  flat
                  round
                  dense
                  icon="refresh"
                  color="primary"
                  size="sm"
                  @click="handleRefreshSection('report')"
                  :loading="isLoadingReport"
                >
                  <q-tooltip>Refresh report</q-tooltip>
                </q-btn>
              </div>
              <SODetailedReportTable
                :report-data="reportItems"
                :loading="isLoadingReport"
                :pagination="{
                  page: reportPage,
                  rowsPerPage: reportSize,
                  rowsNumber: reportTotalElements
                }"
                @page-change="handleReportPageChange"
                @row-click="handleNodeClick"
              />
            </q-card-section>
          </q-card>
        </div>

        <!-- Right Column: Risk and Activity -->
        <div class="col-12 col-md-4">
          <!-- Risk Assessment -->
          <q-card flat bordered class="q-mb-md">
            <q-card-section>
              <div class="row items-center justify-between q-mb-md">
                <div class="text-h6">Risk Assessment</div>
                <q-btn
                  flat
                  round
                  dense
                  icon="refresh"
                  color="primary"
                  size="sm"
                  @click="handleRefreshSection('risk')"
                  :loading="isLoadingRisk"
                >
                  <q-tooltip>Refresh risk data</q-tooltip>
                </q-btn>
              </div>
              <SORiskChart
                v-if="riskData"
                :risk-data="riskData"
                :loading="isLoadingRisk"
              />
              <div v-else class="text-center text-grey-6 q-py-xl">
                <q-icon name="warning" size="48px" />
                <p class="q-mt-md">No risk data available</p>
              </div>
            </q-card-section>
          </q-card>

          <!-- Activity Timeline -->
          <q-card flat bordered>
            <q-card-section>
              <div class="row items-center justify-between q-mb-md">
                <div class="text-h6">Recent Activity</div>
                <q-btn
                  flat
                  round
                  dense
                  icon="refresh"
                  color="primary"
                  size="sm"
                  @click="handleRefreshSection('activity')"
                  :loading="isLoadingActivity"
                >
                  <q-tooltip>Refresh activity</q-tooltip>
                </q-btn>
              </div>
              <SOActivityTimeline
                :activity-items="activityItems"
                :loading="isLoadingActivity"
                :has-more="activityPage < activityTotalPages - 1"
                @load-more="handleLoadMoreActivity"
              />
            </q-card-section>
          </q-card>
        </div>
      </div>
    </div>

    <!-- Empty State -->
    <div v-else class="empty-state">
      <q-card flat bordered>
        <q-card-section class="text-center q-pa-xl">
          <q-icon name="dashboard" size="80px" color="grey-5" />
          <p class="text-h5 text-grey-7 q-mt-lg">No Dashboard Data Available</p>
          <p class="text-body2 text-grey-6 q-mt-sm">
            Unable to load dashboard data for this project.
          </p>
          <q-btn
            color="primary"
            label="Retry"
            icon="refresh"
            class="q-mt-lg"
            @click="handleRefresh"
          />
        </q-card-section>
      </q-card>
    </div>

    <!-- Error State -->
    <div v-if="error && !isLoading" class="error-state q-mt-md">
      <q-banner rounded class="bg-negative text-white">
        <template v-slot:avatar>
          <q-icon name="error" size="md" />
        </template>
        <div class="text-subtitle1">{{ error }}</div>
        <template v-slot:action>
          <q-btn flat label="Retry" @click="handleRefresh" />
        </template>
      </q-banner>
    </div>

    <!-- Executive Summary Dialog -->
    <SOExecutiveSummaryDialog
      v-model="showSummaryDialog"
      :summary="executiveSummary"
      :project-name="projectName"
      @close="showSummaryDialog = false"
    />

    <!-- Node Details Dialog -->
    <SONodeDetailsDialog
      v-model="showNodeDialog"
      :node-data="selectedNode"
      @close="showNodeDialog = false"
    />
  </q-page>
</template>

<script>
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useSODashboardStore } from '/src/stores/soDashboard'
import { storeToRefs } from 'pinia'
import { showError } from 'src/utils/notification'

// Component imports
import SODashboardHeader from 'src/components/soDashboard/SODashboardHeader.vue'
import SODashboardFilters from 'src/components/soDashboard/SODashboardFilters.vue'
import SODashboardInsights from 'src/components/soDashboard/SODashboardInsights.vue'
import SOKPICards from 'src/components/soDashboard/SOKPICards.vue'
import SOProgressChart from 'src/components/soDashboard/SOProgressChart.vue'
import SOBudgetChart from 'src/components/soDashboard/SOBudgetChart.vue'
import SORiskChart from 'src/components/soDashboard/SORiskChart.vue'
import SODetailedReportTable from 'src/components/soDashboard/SODetailedReportTable.vue'
import SOActivityTimeline from 'src/components/soDashboard/SOActivityTimeline.vue'
import SOExecutiveSummaryDialog from 'src/components/soDashboard/SOExecutiveSummaryDialog.vue'
import SONodeDetailsDialog from 'src/components/soDashboard/SONodeDetailsDialog.vue'

export default {
  name: 'SODashboard',

  components: {
    SODashboardHeader,
    SODashboardFilters,
    SODashboardInsights,
    SOKPICards,
    SOProgressChart,
    SOBudgetChart,
    SORiskChart,
    SODetailedReportTable,
    SOActivityTimeline,
    SOExecutiveSummaryDialog,
    SONodeDetailsDialog
  },

  setup() {
    const route = useRoute()
    const dashboardStore = useSODashboardStore()

    // Refs
    const showFiltersDrawer = ref(false)
    const showSummaryDialog = ref(false)
    const showNodeDialog = ref(false)
    const selectedNode = ref(null)

    // Get project info from route
    const projectId = computed(() => route.params.projectId)
    const projectName = computed(() => route.query.projectName || 'Project Dashboard')

    // Store refs
    const {
      hasDashboardData,
      kpiMetrics,
      progressData,
      budgetData,
      riskData,
      activityItems,
      reportItems,
      insightsData,
      executiveSummary,
      isLoading,
      isLoadingKPI,
      isLoadingProgress,
      isLoadingBudget,
      isLoadingRisk,
      isLoadingActivity,
      isLoadingReport,
      isAnyLoading,
      error,
      lastRefreshTime,
      autoRefreshEnabled,
      activeFiltersCount,
      activityPage,
      activityTotalPages,
      reportPage,
      reportSize,
      reportTotalElements
    } = storeToRefs(dashboardStore)

    // Get filters
    const currentFilters = computed(() => dashboardStore.filters)
    const defaultFilters = computed(() => dashboardStore.defaultFilters)

    // Methods
    const handleRefresh = async () => {
      try {
        await dashboardStore.refreshDashboard()
      } catch (error) {
        console.error('Refresh error:', error)
      }
    }

    const handleRefreshSection = async (section) => {
      try {
        await dashboardStore.refreshSection(section)
      } catch (error) {
        console.error(`Refresh ${section} error:`, error)
      }
    }

    const handleApplyFilters = async (filters) => {
      try {
        await dashboardStore.applyFilters(filters)
        showFiltersDrawer.value = false
      } catch (error) {
        console.error('Apply filters error:', error)
      }
    }

    const handleResetFilters = async () => {
      try {
        await dashboardStore.resetFilters()
        showFiltersDrawer.value = false
      } catch (error) {
        console.error('Reset filters error:', error)
      }
    }

    const handleQuickFilter = async (filterType) => {
      try {
        await dashboardStore.setQuickFilter(filterType)
        showFiltersDrawer.value = false
      } catch (error) {
        console.error('Quick filter error:', error)
      }
    }

    const handleToggleAutoRefresh = () => {
      if (autoRefreshEnabled.value) {
        dashboardStore.disableAutoRefresh()
      } else {
        dashboardStore.enableAutoRefresh(5) // 5 minutes
      }
    }

    const handleExportPDF = async () => {
      try {
        await dashboardStore.exportToPDF()
      } catch (error) {
        console.error('Export PDF error:', error)
      }
    }

    const handleExportExcel = async () => {
      try {
        await dashboardStore.exportToExcel()
      } catch (error) {
        console.error('Export Excel error:', error)
      }
    }

    const handleReportPageChange = async (pagination) => {
      try {
        await dashboardStore.fetchDetailedReport(
          pagination.page - 1,
          pagination.rowsPerPage
        )
      } catch (error) {
        console.error('Page change error:', error)
      }
    }

    const handleLoadMoreActivity = async () => {
      try {
        await dashboardStore.fetchActivity(
          activityPage.value + 1,
          dashboardStore.activitySize
        )
      } catch (error) {
        console.error('Load more activity error:', error)
      }
    }

    const handleNodeClick = (node) => {
      selectedNode.value = node
      showNodeDialog.value = true
    }

    // Watch for project changes
    watch(projectId, async (newProjectId) => {
      if (newProjectId) {
        await initializeDashboard()
      }
    })

    // Initialize dashboard
    const initializeDashboard = async () => {
      if (!projectId.value) {
        showError('No project ID provided')
        return
      }

      try {
        await dashboardStore.initializeDashboard(
          projectId.value,
          projectName.value
        )
      } catch (error) {
        console.error('Dashboard initialization error:', error)
      }
    }

    // Lifecycle hooks
    onMounted(async () => {
      await initializeDashboard()
    })

    onBeforeUnmount(() => {
      dashboardStore.disableAutoRefresh()
    })

    return {
      // Refs
      showFiltersDrawer,
      showSummaryDialog,
      showNodeDialog,
      selectedNode,
      projectName,

      // Store data
      hasDashboardData,
      kpiMetrics,
      progressData,
      budgetData,
      riskData,
      activityItems,
      reportItems,
      insightsData,
      executiveSummary,

      // Loading states
      isLoading,
      isLoadingKPI,
      isLoadingProgress,
      isLoadingBudget,
      isLoadingRisk,
      isLoadingActivity,
      isLoadingReport,
      isAnyLoading,

      // Other state
      error,
      lastRefreshTime,
      autoRefreshEnabled,
      activeFiltersCount,
      currentFilters,
      defaultFilters,

      // Pagination
      activityPage,
      activityTotalPages,
      reportPage,
      reportSize,
      reportTotalElements,

      // Methods
      handleRefresh,
      handleRefreshSection,
      handleApplyFilters,
      handleResetFilters,
      handleQuickFilter,
      handleToggleAutoRefresh,
      handleExportPDF,
      handleExportExcel,
      handleReportPageChange,
      handleLoadMoreActivity,
      handleNodeClick
    }
  }
}
</script>

<style lang="scss" scoped>
.so-dashboard-page {
  padding: 20px;
  background-color: #f5f5f5;
  min-height: calc(100vh - 50px);
}

.loading-overlay {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  padding: 40px;
}

.dashboard-content {
  animation: fadeIn 0.3s ease-in;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  padding: 40px;
}

.error-state {
  max-width: 800px;
  margin: 0 auto;
}

// Responsive adjustments
@media (max-width: 768px) {
  .so-dashboard-page {
    padding: 12px;
  }
}

// Smooth transitions for cards
.q-card {
  transition: all 0.3s ease;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }
}

// Chart container styling
.chart-container {
  min-height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
