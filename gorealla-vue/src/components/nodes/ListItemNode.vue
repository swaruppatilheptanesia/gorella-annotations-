<template>
  <q-item
    clickable
    v-ripple
    class="list-item-node"
    :class="{ 'list-item-node--unread': unreadCount > 0 }"
    @click="handleClick"
  >
    <!-- Avatar Section with Initials -->
    <q-item-section avatar>
      <q-avatar
        size="52px"
        :style="{ backgroundColor: avatarColor.bg, color: avatarColor.text }"
        font-size="20px"
      >
        {{ nodeInitials }}
      </q-avatar>
    </q-item-section>

    <!-- Content Section -->
    <q-item-section>
      <q-item-label class="list-item-node__title">
        {{ nodeName }}
      </q-item-label>
      <q-item-label
        caption
        class="list-item-node__subtitle"
      >
        <q-icon
          name="place"
          size="14px"
          class="q-mr-xs"
        />
        <span class="list-item-node__path">{{ nodePath }}</span>
      </q-item-label>
    </q-item-section>

    <!-- Side Section (Badge & Time) -->
    <q-item-section side top class="list-item-node__side">
      <div class="list-item-node__time">
        {{ formattedTime }}
      </div>
      <q-badge
        v-if="unreadCount > 0"
        rounded
        color="primary"
        :label="unreadCount > 99 ? '99+' : unreadCount"
        class="list-item-node__badge"
      />
    </q-item-section>
  </q-item>
</template>

<script setup>
import { computed } from 'vue'
import { date, useQuasar } from 'quasar'

const $q = useQuasar()

const props = defineProps({
  nodeId: {
    type: String,
    required: true
  },
  nodeName: {
    type: String,
    required: true
  },
  nodePath: {
    type: String,
    default: ''
  },
  nodeIcon: {
    type: String,
    default: 'folder'
  },
  iconColor: {
    type: String,
    default: 'grey-5'
  },
  avatarImage: {
    type: String,
    default: null
  },
  unreadCount: {
    type: Number,
    default: 0
  },
  updateDate: {
    type: String,
    default: null
  }
})

const emit = defineEmits(['node-click'])

// Color palette for avatars (lighter shades for dark mode)
const colorPalette = {
  light: [
    { bg: '#1976d2', text: 'white' },    // Blue
    { bg: '#388e3c', text: 'white' },    // Green
    { bg: '#d32f2f', text: 'white' },    // Red
    { bg: '#7b1fa2', text: 'white' },    // Purple
    { bg: '#f57c00', text: 'white' },    // Orange
    { bg: '#0097a7', text: 'white' },    // Cyan
    { bg: '#c2185b', text: 'white' },    // Pink
    { bg: '#512da8', text: 'white' },    // Deep Purple
    { bg: '#00796b', text: 'white' },    // Teal
    { bg: '#5d4037', text: 'white' },    // Brown
    { bg: '#455a64', text: 'white' },    // Blue Grey
    { bg: '#e64a19', text: 'white' },    // Deep Orange
    { bg: '#303f9f', text: 'white' },    // Indigo
    { bg: '#689f38', text: 'white' },    // Light Green
    { bg: '#f9a825', text: 'black' },    // Amber
  ],
  dark: [
    { bg: '#42a5f5', text: 'black' },    // Light Blue
    { bg: '#66bb6a', text: 'black' },    // Light Green
    { bg: '#ef5350', text: 'white' },    // Light Red
    { bg: '#ab47bc', text: 'white' },    // Light Purple
    { bg: '#ffa726', text: 'black' },    // Light Orange
    { bg: '#26c6da', text: 'black' },    // Light Cyan
    { bg: '#ec407a', text: 'white' },    // Light Pink
    { bg: '#7e57c2', text: 'white' },    // Light Deep Purple
    { bg: '#26a69a', text: 'black' },    // Light Teal
    { bg: '#8d6e63', text: 'white' },    // Light Brown
    { bg: '#78909c', text: 'black' },    // Light Blue Grey
    { bg: '#ff7043', text: 'black' },    // Light Deep Orange
    { bg: '#5c6bc0', text: 'white' },    // Light Indigo
    { bg: '#9ccc65', text: 'black' },    // Lighter Green
    { bg: '#ffca28', text: 'black' },    // Light Amber
  ]
}

// Generate consistent color from node name
const avatarColor = computed(() => {
  const palette = $q.dark.isActive ? colorPalette.dark : colorPalette.light

  // If iconColor is provided and not default grey, use it
  if (props.iconColor && props.iconColor !== 'grey-5') {
    // Check if it's a hex color
    if (props.iconColor.startsWith('#')) {
      // In dark mode, brighten the color slightly
      return { bg: props.iconColor, text: 'white' }
    }
    // For Quasar color names, use as is
    return { bg: props.iconColor, text: 'white' }
  }

  // Generate color from node name
  if (!props.nodeName) return palette[0]

  // Simple hash function to get consistent index
  let hash = 0
  for (let i = 0; i < props.nodeName.length; i++) {
    hash = props.nodeName.charCodeAt(i) + ((hash << 5) - hash)
  }

  const index = Math.abs(hash) % palette.length
  return palette[index]
})

// Get initials from node name
const nodeInitials = computed(() => {
  if (!props.nodeName) return '?'

  const words = props.nodeName.trim().split(/\s+/)

  if (words.length === 1) {
    // Single word - take first 2 characters
    return words[0].substring(0, 2).toUpperCase()
  } else {
    // Multiple words - take first letter of first 2 words
    return (words[0][0] + words[1][0]).toUpperCase()
  }
})

// Format time display
const formattedTime = computed(() => {
  if (!props.updateDate) return ''

  try {
    const updateDateObj = new Date(props.updateDate)
    const now = new Date()

    // Check if today
    const isToday = date.isSameDate(updateDateObj, now, 'day')
    if (isToday) {
      return date.formatDate(updateDateObj, 'h:mm A')
    }

    // Check if yesterday
    const yesterday = date.subtractFromDate(now, { days: 1 })
    const isYesterday = date.isSameDate(updateDateObj, yesterday, 'day')
    if (isYesterday) {
      return 'Yesterday'
    }

    // Check if same year
    const isSameYear = date.isSameDate(updateDateObj, now, 'year')
    if (isSameYear) {
      return date.formatDate(updateDateObj, 'MMM D')
    }

    // For older dates, show full date
    return date.formatDate(updateDateObj, 'DD/MM/YYYY')
  } catch (error) {
    console.error('Error formatting date:', error)
    return ''
  }
})

// Handle click
const handleClick = () => {
  emit('node-click', {
    nodeId: props.nodeId,
    nodeName: props.nodeName,
    nodePath: props.nodePath
  })
}
</script>

<style lang="scss" scoped>
.list-item-node {
  padding: 12px 16px;
  min-height: 72px;
  transition: background-color 0.2s ease;

  &:hover {
    background-color: rgba(0, 0, 0, 0.03);

    .body--dark & {
      background-color: rgba(255, 255, 255, 0.05);
    }
  }

  &:active {
    background-color: rgba(0, 0, 0, 0.05);

    .body--dark & {
      background-color: rgba(255, 255, 255, 0.08);
    }
  }

  &--unread {
    background-color: rgba(33, 150, 243, 0.02);

    .body--dark & {
      background-color: rgba(33, 150, 243, 0.08);
    }

    .list-item-node__title {
      font-weight: 600;
    }

    .list-item-node__time {
      font-weight: 600;
      color: #00a884;
    }
  }

  &__title {
    font-size: 16px;
    font-weight: 400;
    line-height: 1.4;
    margin-bottom: 2px;
    color: #111b21;

    .body--dark & {
      color: #e9edef;
    }
  }

  &__subtitle {
    font-size: 14px;
    color: #667781;
    display: flex;
    align-items: flex-start;
    line-height: 1.3;

    .body--dark & {
      color: #8696a0;
    }

    .q-icon {
      color: #8696a0;
      flex-shrink: 0;
      margin-top: 2px;
    }
  }

  &__path {
    word-wrap: break-word;
    word-break: break-word;
    white-space: normal;
    overflow-wrap: break-word;
  }

  &__side {
    align-items: flex-end;
    min-width: 70px;
    padding-left: 8px;
  }

  &__time {
    font-size: 12px;
    color: #667781;
    margin-bottom: 4px;
    white-space: nowrap;

    .body--dark & {
      color: #8696a0;
    }
  }

  &__badge {
    min-width: 20px;
    min-height: 20px;
    font-size: 12px;
    font-weight: 600;
    padding: 0 6px;
  }
}

// Responsive adjustments
@media (max-width: 768px) {
  .list-item-node {
    padding: 10px 12px;
    min-height: 68px;

    &__title {
      font-size: 15px;
    }

    &__subtitle {
      font-size: 13px;
    }

    &__time {
      font-size: 11px;
    }

    &__badge {
      font-size: 11px;
      min-width: 18px;
      min-height: 18px;
    }
  }

  :deep(.q-avatar) {
    width: 48px !important;
    height: 48px !important;
    font-size: 18px !important;
  }
}
</style>
