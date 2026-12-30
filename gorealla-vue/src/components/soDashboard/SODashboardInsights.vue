<template>
  <div class="so-dashboard-insights">
    <!-- Critical Alerts -->
    <div v-if="hasCriticalAlerts" class="alerts-section q-mb-md">
      <q-banner rounded class="bg-negative text-white">
        <template v-slot:avatar>
          <q-icon name="error" size="lg" />
        </template>
        <div class="banner-content">
          <div class="text-subtitle1 text-weight-bold q-mb-xs">
            Critical Alerts
          </div>
          <div class="alerts-list">
            <div
              v-for="(alert, index) in insights.criticalAlerts"
              :key="index"
              class="alert-item"
            >
              <q-icon name="chevron_right" size="xs" class="q-mr-xs" />
              {{ alert }}
            </div>
          </div>
        </div>
        <template v-slot:action>
          <q-btn
            flat
            label="View Details"
            color="white"
            @click="$emit('view-summary')"
          />
        </template>
      </q-banner>
    </div>

    <!-- Warnings -->
    <div v-if="hasWarnings" class="warnings-section q-mb-md">
      <q-banner rounded class="bg-orange text-white">
        <template v-slot:avatar>
          <q-icon name="warning" size="lg" />
        </template>
        <div class="banner-content">
          <div class="text-subtitle1 text-weight-bold q-mb-xs">
            Warnings
          </div>
          <div class="alerts-list">
            <div
              v-for="(warning, index) in insights.warnings"
              :key="index"
              class="alert-item"
            >
              <q-icon name="chevron_right" size="xs" class="q-mr-xs" />
              {{ warning }}
            </div>
          </div>
        </div>
        <template v-slot:action>
          <q-btn
            flat
            icon="close"
            dense
            @click="dismissWarnings"
          />
        </template>
      </q-banner>
    </div>

    <!-- Positive Highlights -->
    <div v-if="hasPositiveHighlights" class="highlights-section q-mb-md">
      <q-banner rounded class="bg-positive text-white">
        <template v-slot:avatar>
          <q-icon name="check_circle" size="lg" />
        </template>
        <div class="banner-content">
          <div class="text-subtitle1 text-weight-bold q-mb-xs">
            Highlights
          </div>
          <div class="alerts-list">
            <div
              v-for="(highlight, index) in insights.positiveHighlights"
              :key="index"
              class="alert-item"
            >
              <q-icon name="chevron_right" size="xs" class="q-mr-xs" />
              {{ highlight }}
            </div>
          </div>
        </div>
      </q-banner>
    </div>

    <!-- Action Items -->
    <div v-if="hasActionItems" class="action-items-section">
      <q-card flat bordered>
        <q-card-section>
          <div class="row items-center q-mb-md">
            <div class="col">
              <div class="text-subtitle1 text-weight-bold">
                <q-icon name="task_alt" size="sm" color="primary" class="q-mr-xs" />
                Recommended Actions
              </div>
            </div>
            <div class="col-auto">
              <q-chip size="sm" color="primary" text-color="white">
                {{ insights.actionItems.length }}
              </q-chip>
            </div>
          </div>

          <q-list separator>
            <q-item
              v-for="(action, index) in insights.actionItems"
              :key="index"
              class="action-item"
            >
              <q-item-section avatar>
                <q-checkbox v-model="completedActions" :val="index" />
              </q-item-section>

              <q-item-section>
                <q-item-label :class="{ 'text-strike text-grey-6': completedActions.includes(index) }">
                  {{ action }}
                </q-item-label>
              </q-item-section>

              <q-item-section side>
                <q-btn
                  flat
                  round
                  dense
                  icon="arrow_forward"
                  size="sm"
                  color="primary"
                  @click="handleAction(action, index)"
                >
                  <q-tooltip>Take action</q-tooltip>
                </q-btn>
              </q-item-section>
            </q-item>
          </q-list>
        </q-card-section>
      </q-card>
    </div>

    <!-- Empty State -->
    <div v-if="!hasAnyInsights" class="empty-insights">
      <q-card flat bordered>
        <q-card-section class="text-center q-pa-lg">
          <q-icon name="insights" size="64px" color="grey-5" />
          <p class="text-h6 text-grey-7 q-mt-md">No Insights Available</p>
          <p class="text-body2 text-grey-6">
            Insights will appear here when there are notable changes or recommendations
          </p>
        </q-card-section>
      </q-card>
    </div>
  </div>
</template>

<script>
import { ref, computed } from 'vue'

export default {
  name: 'SODashboardInsights',

  props: {
    insights: {
      type: Object,
      required: true
    }
  },

  emits: ['view-summary', 'action-taken'],

  setup(props, { emit }) {
    // Completed actions tracking
    const completedActions = ref([])
    const dismissedWarnings = ref(false)

    // Check if insights exist
    const hasCriticalAlerts = computed(() => {
      return props.insights?.criticalAlerts &&
        props.insights.criticalAlerts.length > 0
    })

    const hasWarnings = computed(() => {
      return !dismissedWarnings.value &&
        props.insights?.warnings &&
        props.insights.warnings.length > 0
    })

    const hasPositiveHighlights = computed(() => {
      return props.insights?.positiveHighlights &&
        props.insights.positiveHighlights.length > 0
    })

    const hasActionItems = computed(() => {
      return props.insights?.actionItems &&
        props.insights.actionItems.length > 0
    })

    const hasAnyInsights = computed(() => {
      return hasCriticalAlerts.value ||
        hasWarnings.value ||
        hasPositiveHighlights.value ||
        hasActionItems.value
    })

    // Methods
    const dismissWarnings = () => {
      dismissedWarnings.value = true
    }

    const handleAction = (action, index) => {
      emit('action-taken', { action, index })
    }

    return {
      completedActions,
      hasCriticalAlerts,
      hasWarnings,
      hasPositiveHighlights,
      hasActionItems,
      hasAnyInsights,
      dismissWarnings,
      handleAction
    }
  }
}
</script>

<style lang="scss" scoped>
.so-dashboard-insights {
  .banner-content {
    .alerts-list {
      .alert-item {
        display: flex;
        align-items: flex-start;
        padding: 4px 0;
        font-size: 14px;
        line-height: 1.5;
      }
    }
  }

  .action-items-section {
    .action-item {
      &:hover {
        background: #f5f5f5;
      }
    }
  }

  .empty-insights {
    margin: 20px 0;
  }
}

// Banner animations
.alerts-section,
.warnings-section,
.highlights-section {
  animation: slideInDown 0.3s ease-out;
}

@keyframes slideInDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

// Responsive adjustments
@media (max-width: 768px) {
  .so-dashboard-insights {
    .banner-content {
      .alerts-list {
        .alert-item {
          font-size: 13px;
        }
      }
    }
  }
}
</style>
