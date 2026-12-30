<template>
  <q-dialog
    v-model="isOpen"
    maximized
    transition-show="slide-up"
    transition-hide="slide-down"
  >
    <q-card class="so-executive-summary-dialog">
      <!-- Header -->
      <q-card-section class="dialog-header bg-primary text-white">
        <div class="row items-center">
          <div class="col">
            <div class="text-h6">Executive Summary</div>
            <div class="text-subtitle2">{{ projectName }}</div>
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

      <!-- Toolbar -->
      <q-card-section class="dialog-toolbar bg-grey-2">
        <div class="row items-center q-col-gutter-sm">
          <div class="col-auto">
            <q-btn
              outline
              color="primary"
              icon="refresh"
              label="Refresh"
              @click="handleRefresh"
              :loading="loading"
            />
          </div>
          <div class="col-auto">
            <q-btn
              outline
              color="primary"
              icon="print"
              label="Print"
              @click="handlePrint"
            />
          </div>
          <div class="col-auto">
            <q-btn
              outline
              color="primary"
              icon="download"
              label="Export PDF"
              @click="handleExportPDF"
            />
          </div>
          <div class="col-auto">
            <q-btn
              outline
              color="primary"
              icon="content_copy"
              label="Copy"
              @click="handleCopy"
            />
          </div>
          <div class="col">
            <!-- Spacer -->
          </div>
          <div class="col-auto">
            <q-toggle
              v-model="showFormatted"
              label="Formatted View"
              color="primary"
            />
          </div>
        </div>
      </q-card-section>

      <!-- Content -->
      <q-card-section class="dialog-content scroll">
        <div v-if="loading" class="loading-state">
          <q-spinner-dots size="80px" color="primary" />
          <p class="text-h6 q-mt-md text-grey-7">Generating executive summary...</p>
        </div>

        <div v-else-if="error" class="error-state">
          <q-icon name="error" size="80px" color="negative" />
          <p class="text-h6 q-mt-md text-negative">{{ error }}</p>
          <q-btn
            color="primary"
            label="Retry"
            @click="handleRefresh"
            class="q-mt-md"
          />
        </div>

        <div v-else-if="summary" class="summary-content">
          <!-- Formatted View -->
          <div v-if="showFormatted" class="formatted-summary">
            <div
              v-for="(section, index) in formattedSections"
              :key="index"
              class="summary-section q-mb-lg"
            >
              <div class="section-title text-h6 text-weight-bold q-mb-md">
                {{ section.title }}
              </div>
              <div class="section-content">
                <p
                  v-for="(paragraph, pIndex) in section.paragraphs"
                  :key="pIndex"
                  class="section-paragraph"
                  v-html="formatParagraph(paragraph)"
                ></p>
              </div>
            </div>
          </div>

          <!-- Plain Text View -->
          <div v-else class="plain-summary">
            <pre class="summary-text">{{ summary }}</pre>
          </div>
        </div>

        <div v-else class="empty-state">
          <q-icon name="description" size="80px" color="grey-5" />
          <p class="text-h6 q-mt-md text-grey-7">No summary available</p>
          <q-btn
            color="primary"
            label="Generate Summary"
            @click="handleRefresh"
            class="q-mt-md"
          />
        </div>
      </q-card-section>

      <!-- Footer -->
      <q-card-section class="dialog-footer bg-grey-2">
        <div class="row items-center">
          <div class="col">
            <span class="text-caption text-grey-7">
              Generated on: {{ generatedDate }}
            </span>
          </div>
          <div class="col-auto">
            <q-btn
              flat
              label="Close"
              color="primary"
              @click="handleClose"
            />
          </div>
        </div>
      </q-card-section>
    </q-card>
  </q-dialog>
</template>

<script>
import { ref, computed } from 'vue'
import { useQuasar } from 'quasar'

export default {
  name: 'SOExecutiveSummaryDialog',

  props: {
    modelValue: {
      type: Boolean,
      required: true
    },
    summary: {
      type: String,
      default: null
    },
    projectName: {
      type: String,
      default: 'Project'
    },
    loading: {
      type: Boolean,
      default: false
    },
    error: {
      type: String,
      default: null
    }
  },

  emits: ['update:modelValue', 'refresh', 'export-pdf', 'close'],

  setup(props, { emit }) {
    const $q = useQuasar()
    const showFormatted = ref(true)

    // Dialog state
    const isOpen = computed({
      get: () => props.modelValue,
      set: (val) => emit('update:modelValue', val)
    })

    // Generated date
    const generatedDate = computed(() => {
      return new Date().toLocaleString('en-IN', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      })
    })

    // Parse summary into sections
    const formattedSections = computed(() => {
      if (!props.summary) return []

      const sections = []
      const lines = props.summary.split('\n')
      let currentSection = null

      lines.forEach(line => {
        const trimmedLine = line.trim()

        // Check if it's a section header (all caps or ends with colon)
        if (trimmedLine && (trimmedLine === trimmedLine.toUpperCase() || trimmedLine.endsWith(':'))) {
          if (currentSection) {
            sections.push(currentSection)
          }
          currentSection = {
            title: trimmedLine.replace(':', ''),
            paragraphs: []
          }
        } else if (trimmedLine && currentSection) {
          currentSection.paragraphs.push(trimmedLine)
        } else if (trimmedLine && !currentSection) {
          // First line without header
          currentSection = {
            title: 'Summary',
            paragraphs: [trimmedLine]
          }
        }
      })

      if (currentSection) {
        sections.push(currentSection)
      }

      return sections
    })

    // Format paragraph (make numbers and percentages bold)
    const formatParagraph = (text) => {
      // Make numbers and percentages bold
      return text.replace(/(\d+\.?\d*%?)/g, '<strong>$1</strong>')
    }

    // Handlers
    const handleClose = () => {
      emit('close')
      isOpen.value = false
    }

    const handleRefresh = () => {
      emit('refresh')
    }

    const handlePrint = () => {
      window.print()
    }

    const handleExportPDF = () => {
      emit('export-pdf')
    }

    const handleCopy = async () => {
      if (!props.summary) return

      try {
        await navigator.clipboard.writeText(props.summary)
        $q.notify({
          type: 'positive',
          message: 'Summary copied to clipboard',
          position: 'top'
        })
      // eslint-disable-next-line no-unused-vars
      } catch (error) {
        $q.notify({
          type: 'negative',
          message: 'Failed to copy to clipboard',
          position: 'top'
        })
      }
    }

    return {
      isOpen,
      showFormatted,
      generatedDate,
      formattedSections,
      formatParagraph,
      handleClose,
      handleRefresh,
      handlePrint,
      handleExportPDF,
      handleCopy
    }
  }
}
</script>

<style lang="scss" scoped>
.so-executive-summary-dialog {
  display: flex;
  flex-direction: column;
  height: 100%;

  .dialog-header {
    flex-shrink: 0;
  }

  .dialog-toolbar {
    flex-shrink: 0;
    padding: 12px 16px;
  }

  .dialog-content {
    flex: 1;
    overflow-y: auto;
    padding: 24px;

    .loading-state,
    .error-state,
    .empty-state {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      min-height: 400px;
      text-align: center;
    }

    .summary-content {
      .formatted-summary {
        .summary-section {
          .section-title {
            color: #1976d2;
            border-bottom: 2px solid #1976d2;
            padding-bottom: 8px;
          }

          .section-content {
            .section-paragraph {
              font-size: 15px;
              line-height: 1.8;
              color: #424242;
              margin-bottom: 12px;

              &:last-child {
                margin-bottom: 0;
              }

              :deep(strong) {
                color: #1976d2;
                font-weight: 700;
              }
            }
          }
        }
      }

      .plain-summary {
        .summary-text {
          font-family: 'Courier New', monospace;
          font-size: 14px;
          line-height: 1.6;
          white-space: pre-wrap;
          word-wrap: break-word;
          background: #f5f5f5;
          padding: 20px;
          border-radius: 8px;
          color: #424242;
        }
      }
    }
  }

  .dialog-footer {
    flex-shrink: 0;
    padding: 12px 16px;
  }
}

// Print styles
@media print {
  .dialog-header,
  .dialog-toolbar,
  .dialog-footer {
    display: none !important;
  }

  .dialog-content {
    padding: 0 !important;
  }

  .summary-section {
    page-break-inside: avoid;
  }
}
</style>
