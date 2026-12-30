<template>
  <div class="so-dashboard-header q-mb-lg">
    <q-card flat bordered>
      <q-card-section>
        <div class="row items-center q-col-gutter-md">
          <!-- Title Section -->
          <div class="col-12 col-md-4">
            <div class="header-title">
              <q-icon name="dashboard" size="32px" color="primary" class="q-mr-sm" />
              <div>
                <div class="text-h5 text-weight-bold">Site Operations Dashboard</div>
                <div class="text-subtitle2 text-grey-7">{{ projectName }}</div>
              </div>
            </div>
          </div>

          <!-- Info Section -->
          <div class="col-12 col-md-4">
            <div class="header-info">
              <div class="info-item">
                <q-icon name="schedule" size="sm" color="grey-7" />
                <span class="text-caption text-grey-7 q-ml-xs">
                  Last updated: {{ lastRefresh || 'Never' }}
                </span>
              </div>
              <div v-if="filtersCount > 0" class="info-item q-mt-xs">
                <q-icon name="filter_alt" size="sm" color="primary" />
                <span class="text-caption text-primary q-ml-xs">
                  {{ filtersCount }} filter{{ filtersCount > 1 ? 's' : '' }} active
                </span>
              </div>
            </div>
          </div>

          <!-- Actions Section -->
          <div class="col-12 col-md-4">
            <div class="header-actions">
              <!-- Filters Button -->
              <q-btn
                outline
                color="primary"
                icon="filter_alt"
                label="Filters"
                @click="$emit('toggle-filters')"
                class="action-btn"
              >
                <q-badge
                  v-if="filtersCount > 0"
                  color="orange"
                  floating
                  rounded
                >
                  {{ filtersCount }}
                </q-badge>
                <q-tooltip>Open filters</q-tooltip>
              </q-btn>

              <!-- Auto Refresh Toggle -->
              <q-btn
                :outline="!autoRefreshEnabled"
                :color="autoRefreshEnabled ? 'positive' : 'grey-7'"
                :icon="autoRefreshEnabled ? 'autorenew' : 'refresh'"
                @click="$emit('toggle-auto-refresh')"
                class="action-btn"
              >
                <q-tooltip>
                  {{ autoRefreshEnabled ? 'Auto-refresh enabled' : 'Enable auto-refresh' }}
                </q-tooltip>
              </q-btn>

              <!-- Refresh Button -->
              <q-btn
                outline
                color="primary"
                icon="refresh"
                @click="$emit('refresh')"
                :loading="isLoading"
                class="action-btn"
              >
                <q-tooltip>Refresh dashboard</q-tooltip>
              </q-btn>

              <!-- Export Menu -->
              <q-btn-dropdown
                outline
                color="primary"
                icon="download"
                label="Export"
                class="action-btn"
              >
                <q-list>
                  <q-item clickable v-close-popup @click="$emit('export-pdf')">
                    <q-item-section avatar>
                      <q-icon name="picture_as_pdf" color="negative" />
                    </q-item-section>
                    <q-item-section>
                      <q-item-label>Export to PDF</q-item-label>
                      <q-item-label caption>Download dashboard as PDF</q-item-label>
                    </q-item-section>
                  </q-item>

                  <q-item clickable v-close-popup @click="$emit('export-excel')">
                    <q-item-section avatar>
                      <q-icon name="table_chart" color="positive" />
                    </q-item-section>
                    <q-item-section>
                      <q-item-label>Export to Excel</q-item-label>
                      <q-item-label caption>Download data as Excel</q-item-label>
                    </q-item-section>
                  </q-item>
                </q-list>
              </q-btn-dropdown>
            </div>
          </div>
        </div>
      </q-card-section>
    </q-card>
  </div>
</template>

<script>
export default {
  name: 'SODashboardHeader',

  props: {
    projectName: {
      type: String,
      default: 'Project Dashboard'
    },
    lastRefresh: {
      type: String,
      default: null
    },
    isLoading: {
      type: Boolean,
      default: false
    },
    autoRefreshEnabled: {
      type: Boolean,
      default: false
    },
    filtersCount: {
      type: Number,
      default: 0
    }
  },

  emits: [
    'refresh',
    'toggle-filters',
    'toggle-auto-refresh',
    'export-pdf',
    'export-excel'
  ]
}
</script>

<style lang="scss" scoped>
.so-dashboard-header {
  .header-title {
    display: flex;
    align-items: center;
  }

  .header-info {
    display: flex;
    flex-direction: column;
    justify-content: center;

    .info-item {
      display: flex;
      align-items: center;
    }
  }

  .header-actions {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 8px;
    flex-wrap: wrap;

    .action-btn {
      position: relative;
    }
  }
}

// Responsive adjustments
@media (max-width: 1024px) {
  .so-dashboard-header {
    .header-actions {
      justify-content: flex-start;
    }
  }
}

@media (max-width: 768px) {
  .so-dashboard-header {
    .header-title {
      flex-direction: column;
      align-items: flex-start;

      .q-icon {
        margin-bottom: 8px;
      }
    }

    .header-info {
      margin-top: 12px;
    }

    .header-actions {
      margin-top: 12px;
      width: 100%;

      .action-btn {
        flex: 1;
        min-width: 0;
      }
    }
  }
}

// Badge positioning
.q-badge--floating {
  top: -4px;
  right: -4px;
}
</style>
