<template>
  <div class="so-risk-indicator">
    <q-badge
      :color="riskColor"
      :label="displayLabel"
      :class="badgeClass"
      text-color="white"
    >
      <q-icon
        v-if="showIcon"
        :name="riskIcon"
        size="xs"
        class="q-mr-xs"
      />
      <q-tooltip v-if="showTooltip && riskScore">
        Risk Score: {{ riskScore.toFixed(1) }}/100
      </q-tooltip>
    </q-badge>
  </div>
</template>

<script>
import { computed } from 'vue'
import { SO_RISK_LEVELS } from 'src/constants/api.constants'

export default {
  name: 'SORiskIndicator',

  props: {
    riskLevel: {
      type: String,
      required: true,
      validator: (value) => {
        return ['Critical', 'High', 'Medium', 'Low'].includes(value)
      }
    },
    riskScore: {
      type: Number,
      default: null
    },
    showIcon: {
      type: Boolean,
      default: true
    },
    showTooltip: {
      type: Boolean,
      default: true
    },
    size: {
      type: String,
      default: 'md',
      validator: (value) => {
        return ['xs', 'sm', 'md', 'lg', 'xl'].includes(value)
      }
    },
    outline: {
      type: Boolean,
      default: false
    }
  },

  setup(props) {
    // Get risk color based on level
    const riskColor = computed(() => {
      switch (props.riskLevel) {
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
    })

    // Get risk icon
    const riskIcon = computed(() => {
      switch (props.riskLevel) {
        case SO_RISK_LEVELS.CRITICAL:
          return 'error'
        case SO_RISK_LEVELS.HIGH:
          return 'warning'
        case SO_RISK_LEVELS.MEDIUM:
          return 'info'
        case SO_RISK_LEVELS.LOW:
          return 'check_circle'
        default:
          return 'help'
      }
    })

    // Display label
    const displayLabel = computed(() => {
      return props.riskLevel
    })

    // Badge class based on size and outline
    const badgeClass = computed(() => {
      const classes = []
      
      if (props.outline) {
        classes.push('badge-outline')
      }
      
      classes.push(`badge-${props.size}`)
      
      return classes.join(' ')
    })

    return {
      riskColor,
      riskIcon,
      displayLabel,
      badgeClass
    }
  }
}
</script>

<style lang="scss" scoped>
.so-risk-indicator {
  display: inline-flex;
  align-items: center;

  .q-badge {
    font-weight: 600;
    
    &.badge-outline {
      background: transparent !important;
      border: 2px solid currentColor;
      color: inherit !important;
    }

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
</style>
