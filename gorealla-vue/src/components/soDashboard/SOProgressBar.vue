<template>
  <div class="so-progress-bar">
    <div v-if="showLabel" class="progress-label q-mb-xs">
      <span class="label-text">{{ label }}</span>
      <span class="label-percentage" :class="percentageClass">
        {{ formattedPercentage }}
      </span>
    </div>
    
    <q-linear-progress
      :value="normalizedValue"
      :color="progressColor"
      :size="size"
      :rounded="rounded"
      :stripe="stripe"
      :animation-speed="animationSpeed"
      :class="progressClass"
    >
      <div v-if="showInlineLabel" class="absolute-full flex flex-center">
        <span class="text-white text-weight-bold" style="font-size: 11px;">
          {{ formattedPercentage }}
        </span>
      </div>
    </q-linear-progress>

    <div v-if="showDetails" class="progress-details q-mt-xs">
      <span class="text-caption text-grey-7">
        {{ currentValue }} / {{ maxValue }} {{ unit }}
      </span>
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'

export default {
  name: 'SOProgressBar',

  props: {
    percentage: {
      type: Number,
      required: true,
      validator: (value) => value >= 0 && value <= 100
    },
    currentValue: {
      type: Number,
      default: null
    },
    maxValue: {
      type: Number,
      default: 100
    },
    unit: {
      type: String,
      default: ''
    },
    label: {
      type: String,
      default: 'Progress'
    },
    showLabel: {
      type: Boolean,
      default: true
    },
    showInlineLabel: {
      type: Boolean,
      default: false
    },
    showDetails: {
      type: Boolean,
      default: false
    },
    size: {
      type: String,
      default: '12px'
    },
    color: {
      type: String,
      default: null // Will use auto color if null
    },
    rounded: {
      type: Boolean,
      default: true
    },
    stripe: {
      type: Boolean,
      default: false
    },
    animationSpeed: {
      type: Number,
      default: 300
    },
    thresholds: {
      type: Object,
      default: () => ({
        low: 25,      // Red below this
        medium: 50,   // Orange between low and medium
        high: 75      // Blue between medium and high
        // Green above high
      })
    }
  },

  setup(props) {
    // Normalize percentage to 0-1 range
    const normalizedValue = computed(() => {
      return Math.min(Math.max(props.percentage, 0), 100) / 100
    })

    // Format percentage for display
    const formattedPercentage = computed(() => {
      return `${Math.round(props.percentage)}%`
    })

    // Auto-determine color based on percentage
    const progressColor = computed(() => {
      if (props.color) return props.color

      const pct = props.percentage
      const { low, medium, high } = props.thresholds

      if (pct < low) return 'negative'
      if (pct < medium) return 'orange'
      if (pct < high) return 'primary'
      if (pct < 100) return 'info'
      return 'positive'
    })

    // Percentage text color class
    const percentageClass = computed(() => {
      const pct = props.percentage
      const { low, medium, high } = props.thresholds

      if (pct < low) return 'text-negative'
      if (pct < medium) return 'text-orange'
      if (pct < high) return 'text-primary'
      if (pct < 100) return 'text-info'
      return 'text-positive'
    })

    // Progress bar class
    const progressClass = computed(() => {
      const classes = []
      
      if (props.stripe) {
        classes.push('progress-striped')
      }
      
      return classes.join(' ')
    })

    return {
      normalizedValue,
      formattedPercentage,
      progressColor,
      percentageClass,
      progressClass
    }
  }
}
</script>

<style lang="scss" scoped>
.so-progress-bar {
  .progress-label {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .label-text {
      font-size: 13px;
      font-weight: 500;
      color: #424242;
    }

    .label-percentage {
      font-size: 13px;
      font-weight: 700;
    }
  }

  .progress-details {
    display: flex;
    justify-content: flex-end;
  }

  .q-linear-progress {
    &.progress-striped {
      :deep(.q-linear-progress__track) {
        background-image: linear-gradient(
          45deg,
          rgba(255, 255, 255, 0.15) 25%,
          transparent 25%,
          transparent 50%,
          rgba(255, 255, 255, 0.15) 50%,
          rgba(255, 255, 255, 0.15) 75%,
          transparent 75%,
          transparent
        );
        background-size: 40px 40px;
        animation: progress-stripes 1s linear infinite;
      }
    }
  }
}

@keyframes progress-stripes {
  from {
    background-position: 40px 0;
  }
  to {
    background-position: 0 0;
  }
}
</style>
