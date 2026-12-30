<template>
  <div class="so-activity-timeline">
    <!-- Activity Items -->
    <q-timeline v-if="!loading && activityItems.length > 0" color="primary">
      <q-timeline-entry
        v-for="(item, index) in activityItems"
        :key="index"
        :title="item.activityTitle"
        :subtitle="formatDate(item.activityDate)"
        :icon="getActivityIcon(item.activityType)"
        :color="getActivityColor(item.activityType)"
      >
        <div class="activity-content">
          <!-- Node Name -->
          <div class="activity-node q-mb-xs">
            <q-icon
              :name="getNodeTypeIcon(item.nodeType)"
              size="xs"
              class="q-mr-xs"
            />
            <span class="text-weight-medium">{{ item.nodeName }}</span>
          </div>

          <!-- Activity Description -->
          <div class="activity-description text-grey-8 q-mb-xs">
            {{ item.activityDescription }}
          </div>

          <!-- Activity Meta -->
          <div class="activity-meta row items-center q-col-gutter-xs">
            <!-- User -->
            <div class="col-auto">
              <q-chip size="xs" dense>
                <q-avatar size="20px" color="primary" text-color="white">
                  <q-icon name="person" size="12px" />
                </q-avatar>
                {{ item.userName }}
              </q-chip>
            </div>

            <!-- Activity Type Badge -->
            <div class="col-auto">
              <q-badge
                :color="getActivityColor(item.activityType)"
                :label="item.activityType"
                class="text-capitalize"
              />
            </div>

            <!-- Node Type -->
            <div class="col-auto">
              <q-chip size="xs" dense color="grey-3" text-color="grey-8">
                {{ item.nodeType }}
              </q-chip>
            </div>
          </div>

          <!-- Additional Details (if any) -->
          <div v-if="item.additionalDetails" class="activity-details q-mt-sm">
            <q-expansion-item
              dense
              dense-toggle
              expand-separator
              label="View Details"
              header-class="text-caption text-primary"
            >
              <div class="q-pa-sm bg-grey-2 rounded-borders">
                <div
                  v-for="(detail, key) in item.additionalDetails"
                  :key="key"
                  class="detail-row"
                >
                  <span class="text-weight-medium">{{ formatKey(key) }}:</span>
                  <span class="q-ml-xs">{{ detail }}</span>
                </div>
              </div>
            </q-expansion-item>
          </div>
        </div>
      </q-timeline-entry>
    </q-timeline>

    <!-- Loading State -->
    <div v-else-if="loading" class="timeline-loading">
      <q-spinner-dots size="48px" color="primary" />
      <p class="text-grey-6 q-mt-md">Loading activity...</p>
    </div>

    <!-- Empty State -->
    <div v-else class="timeline-empty">
      <q-icon name="event_note" size="48px" color="grey-5" />
      <p class="text-grey-6 q-mt-md">No recent activity</p>
    </div>

    <!-- Load More Button -->
    <div v-if="hasMore && !loading" class="load-more q-mt-md text-center">
      <q-btn
        outline
        color="primary"
        label="Load More"
        icon="expand_more"
        @click="$emit('load-more')"
      />
    </div>
  </div>
</template>

<script>
export default {
  name: 'SOActivityTimeline',

  props: {
    activityItems: {
      type: Array,
      default: () => []
    },
    loading: {
      type: Boolean,
      default: false
    },
    hasMore: {
      type: Boolean,
      default: false
    }
  },

  emits: ['load-more'],

  setup() {
    // Format date
    const formatDate = (dateString) => {
      if (!dateString) return ''

      const date = new Date(dateString)
      const now = new Date()
      const diffMs = now - date
      const diffMins = Math.floor(diffMs / 60000)
      const diffHours = Math.floor(diffMs / 3600000)
      const diffDays = Math.floor(diffMs / 86400000)

      // Less than 1 minute
      if (diffMins < 1) return 'Just now'

      // Less than 1 hour
      if (diffMins < 60) return `${diffMins} minute${diffMins > 1 ? 's' : ''} ago`

      // Less than 24 hours
      if (diffHours < 24) return `${diffHours} hour${diffHours > 1 ? 's' : ''} ago`

      // Less than 7 days
      if (diffDays < 7) return `${diffDays} day${diffDays > 1 ? 's' : ''} ago`

      // More than 7 days - show date
      return date.toLocaleDateString('en-IN', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      })
    }

    // Get activity icon
    const getActivityIcon = (activityType) => {
      const iconMap = {
        'Created': 'add_circle',
        'Updated': 'edit',
        'Deleted': 'delete',
        'StatusChange': 'sync_alt',
        'ProgressUpdate': 'trending_up',
        'BudgetUpdate': 'account_balance',
        'Comment': 'comment',
        'Assigned': 'person_add',
        'Completed': 'check_circle',
        'Approved': 'verified',
        'Rejected': 'cancel'
      }
      return iconMap[activityType] || 'event'
    }

    // Get activity color
    const getActivityColor = (activityType) => {
      const colorMap = {
        'Created': 'positive',
        'Updated': 'info',
        'Deleted': 'negative',
        'StatusChange': 'primary',
        'ProgressUpdate': 'positive',
        'BudgetUpdate': 'warning',
        'Comment': 'grey',
        'Assigned': 'primary',
        'Completed': 'positive',
        'Approved': 'positive',
        'Rejected': 'negative'
      }
      return colorMap[activityType] || 'grey'
    }

    // Get node type icon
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

    // Format detail keys
    const formatKey = (key) => {
      return key
        .replace(/([A-Z])/g, ' $1')
        .replace(/^./, str => str.toUpperCase())
        .trim()
    }

    return {
      formatDate,
      getActivityIcon,
      getActivityColor,
      getNodeTypeIcon,
      formatKey
    }
  }
}
</script>

<style lang="scss" scoped>
.so-activity-timeline {
  max-height: 600px;
  overflow-y: auto;

  .activity-content {
    .activity-node {
      display: flex;
      align-items: center;
      font-size: 14px;
    }

    .activity-description {
      font-size: 13px;
      line-height: 1.5;
    }

    .activity-meta {
      font-size: 12px;
    }

    .activity-details {
      .detail-row {
        font-size: 12px;
        padding: 4px 0;
        border-bottom: 1px solid #e0e0e0;

        &:last-child {
          border-bottom: none;
        }
      }
    }
  }

  .timeline-loading,
  .timeline-empty {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 200px;
    text-align: center;
  }

  .load-more {
    padding: 16px 0;
  }
}

// Scrollbar styling
.so-activity-timeline::-webkit-scrollbar {
  width: 6px;
}

.so-activity-timeline::-webkit-scrollbar-track {
  background: transparent;
}

.so-activity-timeline::-webkit-scrollbar-thumb {
  background: #ccc;
  border-radius: 3px;
}

.so-activity-timeline::-webkit-scrollbar-thumb:hover {
  background: #999;
}

// Timeline customization
:deep(.q-timeline__subtitle) {
  font-size: 12px;
  opacity: 0.7;
}

:deep(.q-timeline__entry) {
  padding-bottom: 24px;
}
</style>
