<template>
  <q-drawer
    v-model="isOpen"
    side="right"
    bordered
    overlay
    elevated
    :width="400"
    :breakpoint="768"
    class="so-filters-drawer"
  >
    <!-- Header -->
    <q-toolbar class="bg-primary text-white">
      <q-toolbar-title>
        <q-icon name="filter_alt" class="q-mr-sm" />
        Dashboard Filters
      </q-toolbar-title>
      <q-btn flat round dense icon="close" @click="isOpen = false" />
    </q-toolbar>

    <!-- Quick Filters -->
    <q-card flat class="quick-filters-section">
      <q-card-section>
        <div class="text-subtitle2 text-weight-bold q-mb-sm">Quick Filters</div>
        <div class="row q-col-gutter-xs">
          <div class="col-6">
            <q-btn
              outline
              color="negative"
              icon="warning"
              label="Critical"
              size="sm"
              class="full-width"
              @click="$emit('quick-filter', 'critical')"
            />
          </div>
          <div class="col-6">
            <q-btn
              outline
              color="orange"
              icon="schedule"
              label="Delayed"
              size="sm"
              class="full-width"
              @click="$emit('quick-filter', 'delayed')"
            />
          </div>
          <div class="col-6">
            <q-btn
              outline
              color="negative"
              icon="account_balance"
              label="Over Budget"
              size="sm"
              class="full-width"
              @click="$emit('quick-filter', 'overBudget')"
            />
          </div>
          <div class="col-6">
            <q-btn
              outline
              color="orange"
              icon="error"
              label="High Risk"
              size="sm"
              class="full-width"
              @click="$emit('quick-filter', 'highRisk')"
            />
          </div>
        </div>
      </q-card-section>
    </q-card>

    <q-separator />

    <!-- Scrollable Filters -->
    <q-scroll-area class="filters-scroll-area">
      <div class="q-pa-md">
        <!-- Date Range Filter -->
        <div class="filter-section">
          <div class="filter-label">Date Range</div>
          <q-select
            v-model="localFilters.dateRangePreset"
            :options="datePresetOptions"
            option-value="value"
            option-label="label"
            emit-value
            map-options
            filled
            dense
          >
            <template v-slot:prepend>
              <q-icon name="date_range" />
            </template>
          </q-select>

          <!-- Custom Date Range -->
          <div v-if="localFilters.dateRangePreset === 'CUSTOM'" class="q-mt-sm">
            <q-input
              v-model="localFilters.startDate"
              filled
              dense
              label="Start Date"
              mask="date"
              :rules="['date']"
            >
              <template v-slot:prepend>
                <q-icon name="event" class="cursor-pointer">
                  <q-popup-proxy cover transition-show="scale" transition-hide="scale">
                    <q-date v-model="localFilters.startDate" mask="YYYY-MM-DD">
                      <div class="row items-center justify-end">
                        <q-btn v-close-popup label="Close" color="primary" flat />
                      </div>
                    </q-date>
                  </q-popup-proxy>
                </q-icon>
              </template>
            </q-input>

            <q-input
              v-model="localFilters.endDate"
              filled
              dense
              label="End Date"
              mask="date"
              :rules="['date']"
              class="q-mt-sm"
            >
              <template v-slot:prepend>
                <q-icon name="event" class="cursor-pointer">
                  <q-popup-proxy cover transition-show="scale" transition-hide="scale">
                    <q-date v-model="localFilters.endDate" mask="YYYY-MM-DD">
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

        <q-separator class="q-my-md" />

        <!-- Status Filter -->
        <div class="filter-section">
          <div class="filter-label">Status</div>
          <q-select
            v-model="localFilters.statuses"
            :options="statusOptions"
            multiple
            filled
            dense
            use-chips
            stack-label
            emit-value
            map-options
          >
            <template v-slot:prepend>
              <q-icon name="published_with_changes" />
            </template>
          </q-select>
        </div>

        <q-separator class="q-my-md" />

        <!-- Priority Filter -->
        <div class="filter-section">
          <div class="filter-label">Priority</div>
          <q-select
            v-model="localFilters.priorities"
            :options="priorityOptions"
            multiple
            filled
            dense
            use-chips
            stack-label
            emit-value
            map-options
          >
            <template v-slot:prepend>
              <q-icon name="flag" />
            </template>
          </q-select>
        </div>

        <q-separator class="q-my-md" />

        <!-- Risk Level Filter -->
        <div class="filter-section">
          <div class="filter-label">Risk Level</div>
          <q-select
            v-model="localFilters.riskLevels"
            :options="riskLevelOptions"
            multiple
            filled
            dense
            use-chips
            stack-label
            emit-value
            map-options
          >
            <template v-slot:prepend>
              <q-icon name="warning" />
            </template>
          </q-select>
        </div>

        <q-separator class="q-my-md" />

        <!-- Budget Status Filter -->
        <div class="filter-section">
          <div class="filter-label">Budget Status</div>
          <q-select
            v-model="localFilters.budgetStatus"
            :options="budgetStatusOptions"
            filled
            dense
            emit-value
            map-options
          >
            <template v-slot:prepend>
              <q-icon name="account_balance" />
            </template>
          </q-select>

          <div class="q-mt-sm">
            <q-checkbox
              v-model="localFilters.overBudgetOnly"
              label="Over budget only"
              dense
            />
            <q-checkbox
              v-model="localFilters.underBudgetOnly"
              label="Under budget only"
              dense
            />
          </div>
        </div>

        <q-separator class="q-my-md" />

        <!-- Timeline Status Filter -->
        <div class="filter-section">
          <div class="filter-label">Timeline Status</div>
          <q-select
            v-model="localFilters.timelineStatus"
            :options="timelineStatusOptions"
            filled
            dense
            emit-value
            map-options
          >
            <template v-slot:prepend>
              <q-icon name="schedule" />
            </template>
          </q-select>

          <div class="q-mt-sm">
            <q-checkbox
              v-model="localFilters.delayedOnly"
              label="Delayed only"
              dense
            />
          </div>

          <q-input
            v-if="localFilters.delayedOnly"
            v-model.number="localFilters.minDelayDays"
            type="number"
            filled
            dense
            label="Minimum delay (days)"
            class="q-mt-sm"
            min="0"
          >
            <template v-slot:prepend>
              <q-icon name="event_busy" />
            </template>
          </q-input>
        </div>

        <q-separator class="q-my-md" />

        <!-- Progress Range Filter -->
        <div class="filter-section">
          <div class="filter-label">Progress Range</div>
          <q-select
            v-model="localFilters.progressRange"
            :options="progressRangeOptions"
            filled
            dense
            clearable
            emit-value
            map-options
          >
            <template v-slot:prepend>
              <q-icon name="trending_up" />
            </template>
          </q-select>

          <!-- Custom Progress Range -->
          <div v-if="!localFilters.progressRange" class="q-mt-sm">
            <q-input
              v-model.number="localFilters.minProgressPercentage"
              type="number"
              filled
              dense
              label="Min Progress %"
              min="0"
              max="100"
            />
            <q-input
              v-model.number="localFilters.maxProgressPercentage"
              type="number"
              filled
              dense
              label="Max Progress %"
              min="0"
              max="100"
              class="q-mt-sm"
            />
          </div>
        </div>

        <q-separator class="q-my-md" />

        <!-- Hierarchy Level Filter -->
        <div class="filter-section">
          <div class="filter-label">Hierarchy Levels</div>
          <q-input
            v-model.number="localFilters.minHierarchyLevel"
            type="number"
            filled
            dense
            label="Min Level"
            min="1"
          >
            <template v-slot:prepend>
              <q-icon name="account_tree" />
            </template>
          </q-input>
          <q-input
            v-model.number="localFilters.maxHierarchyLevel"
            type="number"
            filled
            dense
            label="Max Level"
            min="1"
            class="q-mt-sm"
          >
            <template v-slot:prepend>
              <q-icon name="account_tree" />
            </template>
          </q-input>
        </div>

        <q-separator class="q-my-md" />

        <!-- Node Types Filter -->
        <div class="filter-section">
          <div class="filter-label">Node Types</div>
          <q-select
            v-model="localFilters.nodeTypes"
            :options="nodeTypeOptions"
            multiple
            filled
            dense
            use-chips
            stack-label
          >
            <template v-slot:prepend>
              <q-icon name="category" />
            </template>
          </q-select>
        </div>

        <q-separator class="q-my-md" />

        <!-- Search Filter -->
        <div class="filter-section">
          <div class="filter-label">Search</div>
          <q-input
            v-model="localFilters.searchTerm"
            filled
            dense
            placeholder="Search nodes..."
            clearable
          >
            <template v-slot:prepend>
              <q-icon name="search" />
            </template>
          </q-input>
        </div>

        <q-separator class="q-my-md" />

        <!-- Additional Flags -->
        <div class="filter-section">
          <div class="filter-label">Additional Options</div>
          <q-checkbox
            v-model="localFilters.criticalOnly"
            label="Critical nodes only"
            dense
          />
          <q-checkbox
            v-model="localFilters.problemNodesOnly"
            label="Problem nodes only"
            dense
          />
        </div>

        <q-separator class="q-my-md" />

        <!-- Sort Options -->
        <div class="filter-section">
          <div class="filter-label">Sort By</div>
          <q-select
            v-model="localFilters.sortBy"
            :options="sortByOptions"
            filled
            dense
            emit-value
            map-options
          >
            <template v-slot:prepend>
              <q-icon name="sort" />
            </template>
          </q-select>

          <q-select
            v-model="localFilters.sortDirection"
            :options="sortDirectionOptions"
            filled
            dense
            emit-value
            map-options
            class="q-mt-sm"
          >
            <template v-slot:prepend>
              <q-icon name="swap_vert" />
            </template>
          </q-select>
        </div>
      </div>
    </q-scroll-area>

    <!-- Footer Actions -->
    <q-separator />
    <q-card-actions class="filters-actions">
      <q-btn
        flat
        label="Reset"
        color="grey-7"
        icon="restart_alt"
        @click="handleReset"
        class="col"
      />
      <q-btn
        unelevated
        label="Apply Filters"
        color="primary"
        icon="check"
        @click="handleApply"
        class="col"
      />
    </q-card-actions>
  </q-drawer>
</template>

<script>
import { ref, computed, watch } from 'vue'
import {
  SO_DATE_PRESETS,
  SO_RISK_LEVELS,
  SO_BUDGET_STATUS,
  SO_TIMELINE_STATUS,
  SO_PROGRESS_RANGES,
  NODE_STATUS
} from 'src/constants/api.constants'

export default {
  name: 'SODashboardFilters',

  props: {
    modelValue: {
      type: Boolean,
      required: true
    },
    filters: {
      type: Object,
      required: true
    },
    defaultFilters: {
      type: Object,
      required: true
    }
  },

  emits: ['update:modelValue', 'apply', 'reset', 'quick-filter'],

  setup(props, { emit }) {
    // Local filters copy
    const localFilters = ref({ ...props.filters })

    // Drawer state
    const isOpen = computed({
      get: () => props.modelValue,
      set: (val) => emit('update:modelValue', val)
    })

    // Watch for external filter changes
    watch(() => props.filters, (newFilters) => {
      localFilters.value = { ...newFilters }
    }, { deep: true })

    // Filter options
    const datePresetOptions = [
      { label: 'Last 7 Days', value: SO_DATE_PRESETS.LAST_7_DAYS },
      { label: 'Last 30 Days', value: SO_DATE_PRESETS.LAST_30_DAYS },
      { label: 'Last 90 Days', value: SO_DATE_PRESETS.LAST_90_DAYS },
      { label: 'This Month', value: SO_DATE_PRESETS.THIS_MONTH },
      { label: 'This Quarter', value: SO_DATE_PRESETS.THIS_QUARTER },
      { label: 'This Year', value: SO_DATE_PRESETS.THIS_YEAR },
      { label: 'All Time', value: SO_DATE_PRESETS.ALL_TIME },
      { label: 'Custom', value: 'CUSTOM' }
    ]

    const statusOptions = [
      { label: 'Not Started', value: NODE_STATUS.NOT_STARTED },
      { label: 'In Progress', value: NODE_STATUS.IN_PROGRESS },
      { label: 'On Hold', value: NODE_STATUS.ON_HOLD },
      { label: 'Completed', value: NODE_STATUS.COMPLETED },
      { label: 'Cancelled', value: NODE_STATUS.CANCELLED }
    ]

    const priorityOptions = [
      { label: 'Low', value: 'Low' },
      { label: 'Medium', value: 'Medium' },
      { label: 'High', value: 'High' },
      { label: 'Urgent', value: 'Urgent' }
    ]

    const riskLevelOptions = [
      { label: 'Low', value: SO_RISK_LEVELS.LOW },
      { label: 'Medium', value: SO_RISK_LEVELS.MEDIUM },
      { label: 'High', value: SO_RISK_LEVELS.HIGH },
      { label: 'Critical', value: SO_RISK_LEVELS.CRITICAL }
    ]

    const budgetStatusOptions = [
      { label: 'All', value: SO_BUDGET_STATUS.ALL },
      { label: 'On Budget', value: SO_BUDGET_STATUS.ON_BUDGET },
      { label: 'Over Budget', value: SO_BUDGET_STATUS.OVER_BUDGET },
      { label: 'Under Budget', value: SO_BUDGET_STATUS.UNDER_BUDGET }
    ]

    const timelineStatusOptions = [
      { label: 'All', value: SO_TIMELINE_STATUS.ALL },
      { label: 'On Track', value: SO_TIMELINE_STATUS.ON_TRACK },
      { label: 'At Risk', value: SO_TIMELINE_STATUS.AT_RISK },
      { label: 'Delayed', value: SO_TIMELINE_STATUS.DELAYED }
    ]

    const progressRangeOptions = [
      { label: '0-25%', value: SO_PROGRESS_RANGES.RANGE_0_25 },
      { label: '26-50%', value: SO_PROGRESS_RANGES.RANGE_26_50 },
      { label: '51-75%', value: SO_PROGRESS_RANGES.RANGE_51_75 },
      { label: '76-99%', value: SO_PROGRESS_RANGES.RANGE_76_99 },
      { label: '100%', value: SO_PROGRESS_RANGES.RANGE_100 }
    ]

    const nodeTypeOptions = [
      'Building',
      'Wing',
      'Floor',
      'Unit',
      'Room',
      'Work Item'
    ]

    const sortByOptions = [
      { label: 'Node Name', value: 'nodeName' },
      { label: 'Progress', value: 'completionPercentage' },
      { label: 'Budget', value: 'budgetAmount' },
      { label: 'Status', value: 'status' },
      { label: 'Priority', value: 'priority' },
      { label: 'Risk Level', value: 'riskScore' },
      { label: 'Created Date', value: 'insertDate' }
    ]

    const sortDirectionOptions = [
      { label: 'Ascending', value: 'ASC' },
      { label: 'Descending', value: 'DESC' }
    ]

    // Methods
    const handleApply = () => {
      emit('apply', { ...localFilters.value })
    }

    const handleReset = () => {
      localFilters.value = { ...props.defaultFilters }
      emit('reset')
    }

    return {
      isOpen,
      localFilters,
      datePresetOptions,
      statusOptions,
      priorityOptions,
      riskLevelOptions,
      budgetStatusOptions,
      timelineStatusOptions,
      progressRangeOptions,
      nodeTypeOptions,
      sortByOptions,
      sortDirectionOptions,
      handleApply,
      handleReset
    }
  }
}
</script>

<style lang="scss" scoped>
.so-filters-drawer {
  display: flex;
  flex-direction: column;

  .quick-filters-section {
    flex-shrink: 0;
  }

  .filters-scroll-area {
    flex: 1;
    height: 100%;
  }

  .filters-actions {
    flex-shrink: 0;
    padding: 16px;
    gap: 8px;
  }
}

.filter-section {
  margin-bottom: 16px;

  .filter-label {
    font-weight: 600;
    font-size: 14px;
    color: #424242;
    margin-bottom: 8px;
  }
}

// Mobile responsive
@media (max-width: 768px) {
  .so-filters-drawer {
    :deep(.q-drawer__content) {
      width: 100vw !important;
      max-width: 100vw !important;
    }
  }
}
</style>
