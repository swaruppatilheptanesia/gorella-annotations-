<template>
  <div class="so-budget-indicator">
    <div v-if="showDetails" class="budget-details q-mb-xs">
      <div class="budget-row">
        <span class="text-caption text-grey-7">Budgeted:</span>
        <span class="text-weight-medium">{{ formatCurrency(budgeted) }}</span>
      </div>
      <div class="budget-row">
        <span class="text-caption text-grey-7">Actual:</span>
        <span class="text-weight-medium">{{ formatCurrency(actual) }}</span>
      </div>
      <div class="budget-row variance-row">
        <span class="text-caption text-grey-7">Variance:</span>
        <span class="text-weight-bold" :class="varianceTextClass">
          {{ varianceLabel }}
        </span>
      </div>
    </div>

    <div class="budget-status">
      <q-badge
        :color="statusColor"
        :label="statusLabel"
        :class="badgeClass"
        text-color="white"
      >
        <q-icon
          v-if="showIcon"
          :name="statusIcon"
          size="xs"
          class="q-mr-xs"
        />
        <q-tooltip v-if="showTooltip">
          <div class="tooltip-content">
            <div>Budgeted: {{ formatCurrency(budgeted) }}</div>
            <div>Actual: {{ formatCurrency(actual) }}</div>
            <div>Variance: {{ formatCurrency(Math.abs(variance)) }} ({{ variancePercentageFormatted }})</div>
            <div class="text-weight-bold q-mt-xs">{{ statusLabel }}</div>
          </div>
        </q-tooltip>
      </q-badge>

      <div v-if="showPercentage" class="variance-percentage q-ml-xs" :class="varianceTextClass">
        {{ variancePercentageFormatted }}
      </div>
    </div>

    <div v-if="showProgressBar" class="budget-progress q-mt-xs">
      <q-linear-progress
        :value="utilizationRatio"
        :color="statusColor"
        size="8px"
        rounded
      >
        <q-tooltip>
          Budget Utilization: {{ (utilizationRatio * 100).toFixed(1) }}%
        </q-tooltip>
      </q-linear-progress>
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'

export default {
  name: 'SOBudgetIndicator',

  props: {
    budgeted: {
      type: Number,
      required: true
    },
    actual: {
      type: Number,
      required: true
    },
    showIcon: {
      type: Boolean,
      default: true
    },
    showTooltip: {
      type: Boolean,
      default: true
    },
    showDetails: {
      type: Boolean,
      default: false
    },
    showPercentage: {
      type: Boolean,
      default: true
    },
    showProgressBar: {
      type: Boolean,
      default: false
    },
    size: {
      type: String,
      default: 'md',
      validator: (value) => {
        return ['xs', 'sm', 'md', 'lg', 'xl'].includes(value)
      }
    },
    thresholds: {
      type: Object,
      default: () => ({
        underBudget: -10,    // More than 10% under
        onBudget: 10,        // Within ±10%
        overBudget: 10       // More than 10% over
      })
    }
  },

  setup(props) {
    // Calculate variance
    const variance = computed(() => {
      return props.actual - props.budgeted
    })

    // Calculate variance percentage
    const variancePercentage = computed(() => {
      if (props.budgeted === 0) return 0
      return (variance.value / props.budgeted) * 100
    })

    // Format variance percentage
    const variancePercentageFormatted = computed(() => {
      const pct = variancePercentage.value
      const sign = pct >= 0 ? '+' : ''
      return `${sign}${pct.toFixed(1)}%`
    })

    // Determine budget status
    const budgetStatus = computed(() => {
      const pct = variancePercentage.value
      const { underBudget, onBudget } = props.thresholds

      if (pct < -Math.abs(underBudget)) return 'under'
      if (pct > onBudget) return 'over'
      return 'on'
    })

    // Status label
    const statusLabel = computed(() => {
      switch (budgetStatus.value) {
        case 'under':
          return 'Under Budget'
        case 'over':
          return 'Over Budget'
        case 'on':
          return 'On Budget'
        default:
          return 'Unknown'
      }
    })

    // Status color
    const statusColor = computed(() => {
      switch (budgetStatus.value) {
        case 'under':
          return 'info'
        case 'over':
          return 'negative'
        case 'on':
          return 'positive'
        default:
          return 'grey'
      }
    })

    // Status icon
    const statusIcon = computed(() => {
      switch (budgetStatus.value) {
        case 'under':
          return 'trending_down'
        case 'over':
          return 'trending_up'
        case 'on':
          return 'check_circle'
        default:
          return 'help'
      }
    })

    // Variance label with amount
    const varianceLabel = computed(() => {
      const amount = formatCurrency(Math.abs(variance.value))
      if (variance.value > 0) {
        return `+${amount}`
      } else if (variance.value < 0) {
        return `-${amount}`
      }
      return amount
    })

    // Variance text class
    const varianceTextClass = computed(() => {
      if (variance.value > 0) return 'text-negative'
      if (variance.value < 0) return 'text-info'
      return 'text-positive'
    })

    // Utilization ratio (for progress bar)
    const utilizationRatio = computed(() => {
      if (props.budgeted === 0) return 0
      return Math.min(props.actual / props.budgeted, 1)
    })

    // Badge class
    const badgeClass = computed(() => {
      return `badge-${props.size}`
    })

    // Format currency
    const formatCurrency = (value) => {
      if (value === null || value === undefined) return '₹0'
      return new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
        maximumFractionDigits: 0
      }).format(value)
    }

    return {
      variance,
      variancePercentage,
      variancePercentageFormatted,
      budgetStatus,
      statusLabel,
      statusColor,
      statusIcon,
      varianceLabel,
      varianceTextClass,
      utilizationRatio,
      badgeClass,
      formatCurrency
    }
  }
}
</script>

<style lang="scss" scoped>
.so-budget-indicator {
  .budget-details {
    .budget-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 2px 0;
      font-size: 12px;

      &.variance-row {
        padding-top: 4px;
        border-top: 1px solid #e0e0e0;
        margin-top: 4px;
      }
    }
  }

  .budget-status {
    display: flex;
    align-items: center;

    .variance-percentage {
      font-size: 12px;
      font-weight: 700;
    }

    .q-badge {
      font-weight: 600;

      &.badge-xs {
        font-size: 10px;
        padding: 2px 6px;
      }

      &.badge-sm {
        font-size: 11px;
        padding: 3px 8px;
      }

      &.badge-md {
        font-size: 12px;
        padding: 4px 10px;
      }

      &.badge-lg {
        font-size: 13px;
        padding: 5px 12px;
      }

      &.badge-xl {
        font-size: 14px;
        padding: 6px 14px;
      }
    }
  }

  .budget-progress {
    min-width: 120px;
  }

  .tooltip-content {
    font-size: 12px;
    line-height: 1.6;
  }
}
</style>
