<template>
  <q-dialog
    v-model="isOpen"
    transition-show="scale"
    transition-hide="scale"
  >
    <q-card class="so-export-dialog" style="min-width: 500px">
      <!-- Header -->
      <q-card-section class="dialog-header bg-primary text-white">
        <div class="row items-center">
          <div class="col">
            <div class="text-h6">Export Dashboard</div>
            <div class="text-subtitle2">Choose export format and options</div>
          </div>
          <div class="col-auto">
            <q-btn
              flat
              round
              dense
              icon="close"
              @click="handleClose"
            />
          </div>
        </div>
      </q-card-section>

      <!-- Content -->
      <q-card-section class="dialog-content">
        <!-- Export Format Selection -->
        <div class="export-format-section q-mb-lg">
          <div class="section-label q-mb-md">Export Format</div>
          <div class="row q-col-gutter-md">
            <div class="col-6">
              <q-card
                flat
                bordered
                class="format-card"
                :class="{ 'selected': exportFormat === 'pdf' }"
                @click="exportFormat = 'pdf'"
              >
                <q-card-section class="text-center">
                  <q-icon name="picture_as_pdf" size="48px" color="negative" />
                  <div class="text-subtitle1 text-weight-bold q-mt-sm">PDF Document</div>
                  <div class="text-caption text-grey-7">Portable Document Format</div>
                </q-card-section>
              </q-card>
            </div>
            <div class="col-6">
              <q-card
                flat
                bordered
                class="format-card"
                :class="{ 'selected': exportFormat === 'excel' }"
                @click="exportFormat = 'excel'"
              >
                <q-card-section class="text-center">
                  <q-icon name="table_chart" size="48px" color="positive" />
                  <div class="text-subtitle1 text-weight-bold q-mt-sm">Excel Spreadsheet</div>
                  <div class="text-caption text-grey-7">Microsoft Excel Format</div>
                </q-card-section>
              </q-card>
            </div>
          </div>
        </div>

        <q-separator class="q-my-lg" />

        <!-- Export Options -->
        <div class="export-options-section">
          <div class="section-label q-mb-md">Export Options</div>

          <!-- Include Sections -->
          <div class="options-group q-mb-md">
            <div class="group-label q-mb-sm">Include Sections</div>
            <q-checkbox
              v-model="includeKPI"
              label="KPI Summary"
              dense
            />
            <q-checkbox
              v-model="includeProgress"
              label="Progress Distribution"
              dense
            />
            <q-checkbox
              v-model="includeBudget"
              label="Budget Analysis"
              dense
            />
            <q-checkbox
              v-model="includeRisk"
              label="Risk Assessment"
              dense
            />
            <q-checkbox
              v-model="includeActivity"
              label="Recent Activity"
              dense
            />
            <q-checkbox
              v-model="includeDetailedReport"
              label="Detailed Node Report"
              dense
            />
            <q-checkbox
              v-model="includeInsights"
              label="Insights & Alerts"
              dense
            />
            <q-checkbox
              v-model="includeExecutiveSummary"
              label="Executive Summary"
              dense
            />
          </div>

          <q-separator class="q-my-md" />

          <!-- Additional Options -->
          <div class="options-group">
            <div class="group-label q-mb-sm">Additional Options</div>
            <q-checkbox
              v-model="includeCharts"
              label="Include Charts & Graphs"
              dense
              :disable="exportFormat === 'excel'"
            />
            <q-checkbox
              v-model="includeFilters"
              label="Show Applied Filters"
              dense
            />
            <q-checkbox
              v-model="includeTimestamp"
              label="Include Export Timestamp"
              dense
            />
          </div>
        </div>

        <q-separator class="q-my-lg" />

        <!-- File Name -->
        <div class="filename-section">
          <div class="section-label q-mb-sm">File Name</div>
          <q-input
            v-model="fileName"
            filled
            dense
            placeholder="Enter file name"
            :suffix="fileExtension"
          >
            <template v-slot:prepend>
              <q-icon name="description" />
            </template>
          </q-input>
          <div class="text-caption text-grey-7 q-mt-xs">
            File will be saved as: {{ fullFileName }}
          </div>
        </div>
      </q-card-section>

      <!-- Footer -->
      <q-card-section class="dialog-footer">
        <div class="row justify-end q-col-gutter-sm">
          <div class="col-auto">
            <q-btn
              flat
              label="Cancel"
              color="grey-7"
              @click="handleClose"
            />
          </div>
          <div class="col-auto">
            <q-btn
              unelevated
              label="Export"
              color="primary"
              icon="download"
              @click="handleExport"
              :loading="exporting"
              :disable="!canExport"
            />
          </div>
        </div>
      </q-card-section>
    </q-card>
  </q-dialog>
</template>

<script>
import { ref, computed, watch } from 'vue'
import { useQuasar } from 'quasar'

export default {
  name: 'SOExportDialog',

  props: {
    modelValue: {
      type: Boolean,
      required: true
    },
    projectName: {
      type: String,
      default: 'Dashboard'
    }
  },

  emits: ['update:modelValue', 'export', 'close'],

  setup(props, { emit }) {
    const $q = useQuasar()

    // Dialog state
    const isOpen = computed({
      get: () => props.modelValue,
      set: (val) => emit('update:modelValue', val)
    })

    // Export format
    const exportFormat = ref('pdf')

    // Include options
    const includeKPI = ref(true)
    const includeProgress = ref(true)
    const includeBudget = ref(true)
    const includeRisk = ref(true)
    const includeActivity = ref(true)
    const includeDetailedReport = ref(true)
    const includeInsights = ref(true)
    const includeExecutiveSummary = ref(false)

    // Additional options
    const includeCharts = ref(true)
    const includeFilters = ref(true)
    const includeTimestamp = ref(true)

    // File name
    const fileName = ref(generateDefaultFileName())

    // Export state
    const exporting = ref(false)

    // Computed
    const fileExtension = computed(() => {
      return exportFormat.value === 'pdf' ? '.pdf' : '.xlsx'
    })

    const fullFileName = computed(() => {
      return `${fileName.value}${fileExtension.value}`
    })

    const canExport = computed(() => {
      return fileName.value.trim() !== '' && hasSelectedSections.value
    })

    const hasSelectedSections = computed(() => {
      return includeKPI.value ||
        includeProgress.value ||
        includeBudget.value ||
        includeRisk.value ||
        includeActivity.value ||
        includeDetailedReport.value ||
        includeInsights.value ||
        includeExecutiveSummary.value
    })

    // Watch format change
    watch(exportFormat, () => {
      // Reset file name when format changes
      fileName.value = generateDefaultFileName()
      
      // Disable charts for Excel
      if (exportFormat.value === 'excel') {
        includeCharts.value = false
      }
    })

    // Generate default file name
    function generateDefaultFileName() {
      const sanitizedName = props.projectName
        .replace(/[^a-zA-Z0-9]/g, '-')
        .replace(/-+/g, '-')
        .toLowerCase()
      
      const timestamp = new Date().toISOString().split('T')[0]
      return `so-dashboard-${sanitizedName}-${timestamp}`
    }

    // Handlers
    const handleClose = () => {
      emit('close')
      isOpen.value = false
    }

    const handleExport = async () => {
      if (!canExport.value) return

      exporting.value = true

      try {
        const exportOptions = {
          format: exportFormat.value,
          fileName: fullFileName.value,
          sections: {
            kpi: includeKPI.value,
            progress: includeProgress.value,
            budget: includeBudget.value,
            risk: includeRisk.value,
            activity: includeActivity.value,
            detailedReport: includeDetailedReport.value,
            insights: includeInsights.value,
            executiveSummary: includeExecutiveSummary.value
          },
          options: {
            includeCharts: includeCharts.value,
            includeFilters: includeFilters.value,
            includeTimestamp: includeTimestamp.value
          }
        }

        emit('export', exportOptions)

        $q.notify({
          type: 'positive',
          message: `Exporting ${exportFormat.value.toUpperCase()}...`,
          position: 'top'
        })

        // Keep dialog open briefly to show loading state
        setTimeout(() => {
          handleClose()
        }, 500)
      } catch (error) {
        $q.notify({
          type: 'negative',
          message: 'Export failed. Please try again.',
          position: 'top'
        })
      } finally {
        exporting.value = false
      }
    }

    const selectAll = () => {
      includeKPI.value = true
      includeProgress.value = true
      includeBudget.value = true
      includeRisk.value = true
      includeActivity.value = true
      includeDetailedReport.value = true
      includeInsights.value = true
      includeExecutiveSummary.value = true
    }

    const deselectAll = () => {
      includeKPI.value = false
      includeProgress.value = false
      includeBudget.value = false
      includeRisk.value = false
      includeActivity.value = false
      includeDetailedReport.value = false
      includeInsights.value = false
      includeExecutiveSummary.value = false
    }

    return {
      isOpen,
      exportFormat,
      includeKPI,
      includeProgress,
      includeBudget,
      includeRisk,
      includeActivity,
      includeDetailedReport,
      includeInsights,
      includeExecutiveSummary,
      includeCharts,
      includeFilters,
      includeTimestamp,
      fileName,
      exporting,
      fileExtension,
      fullFileName,
      canExport,
      hasSelectedSections,
      handleClose,
      handleExport,
      selectAll,
      deselectAll
    }
  }
}
</script>

<style lang="scss" scoped>
.so-export-dialog {
  .dialog-header {
    padding: 16px 20px;
  }

  .dialog-content {
    padding: 20px;
    max-height: calc(100vh - 200px);
    overflow-y: auto;

    .section-label {
      font-size: 15px;
      font-weight: 700;
      color: #1976d2;
    }

    .export-format-section {
      .format-card {
        cursor: pointer;
        transition: all 0.3s ease;

        &:hover {
          border-color: #1976d2;
          transform: translateY(-2px);
          box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
        }

        &.selected {
          border-color: #1976d2;
          border-width: 2px;
          background: #e3f2fd;
        }

        .q-card__section {
          padding: 20px;
        }
      }
    }

    .export-options-section {
      .options-group {
        .group-label {
          font-size: 13px;
          font-weight: 600;
          color: #666;
        }

        .q-checkbox {
          display: block;
          margin-bottom: 8px;
        }
      }
    }

    .filename-section {
      .q-input {
        :deep(.q-field__suffix) {
          color: #1976d2;
          font-weight: 600;
        }
      }
    }
  }

  .dialog-footer {
    padding: 16px 20px;
    border-top: 1px solid #e0e0e0;
  }
}
</style>
