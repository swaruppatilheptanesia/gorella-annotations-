<template>
  <div class="so-status-badge">
    <q-badge
      :color="statusColor"
      :label="displayLabel"
      :class="badgeClass"
      text-color="white"
    >
      <q-icon
        v-if="showIcon"
        :name="statusIcon"
        size="xs"
        class="q-mr-xs"
      />
    </q-badge>
  </div>
</template>

<script>
import { computed } from 'vue'
import { NODE_STATUS } from 'src/constants/api.constants'

export default {
  name: 'SOStatusBadge',

  props: {
    status: {
      type: String,
      required: true,
      validator: (value) => {
        return ['Not Started', 'In Progress', 'On Hold', 'Completed', 'Cancelled'].includes(value)
      }
    },
    showIcon: {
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
    // Get status color based on status
    const statusColor = computed(() => {
      switch (props.status) {
        case NODE_STATUS.COMPLETED:
          return 'positive'
        case NODE_STATUS.IN_PROGRESS:
          return 'primary'
        case NODE_STATUS.NOT_STARTED:
          return 'grey'
        case NODE_STATUS.ON_HOLD:
          return 'orange'
        case NODE_STATUS.CANCELLED:
          return 'negative'
        default:
          return 'grey'
      }
    })

    // Get status icon
    const statusIcon = computed(() => {
      switch (props.status) {
        case NODE_STATUS.COMPLETED:
          return 'check_circle'
        case NODE_STATUS.IN_PROGRESS:
          return 'pending'
        case NODE_STATUS.NOT_STARTED:
          return 'radio_button_unchecked'
        case NODE_STATUS.ON_HOLD:
          return 'pause_circle'
        case NODE_STATUS.CANCELLED:
          return 'cancel'
        default:
          return 'help'
      }
    })

    // Display label
    const displayLabel = computed(() => {
      return props.status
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
      statusColor,
      statusIcon,
      displayLabel,
      badgeClass
    }
  }
}
</script>

<style lang="scss" scoped>
.so-status-badge {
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
