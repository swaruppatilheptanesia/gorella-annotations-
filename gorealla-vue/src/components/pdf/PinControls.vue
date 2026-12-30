<!-- src/components/pdf/PinControls.vue -->
<template>
  <div class="pin-controls q-pa-md bg-grey-1">
    <div class="row items-center q-gutter-md">
      <!-- Pin Statistics -->
      <div class="pin-stats">
        <div class="text-body2">Pin Summary</div>
        <div class="text-caption text-grey-6">
          {{ pinCounts.total }} total • Page {{ currentPageNumber }}: {{ currentPagePins.length }}
        </div>
      </div>

      <q-separator vertical />

      <!-- Pin Filters -->
      <div class="pin-filters row q-gutter-sm">
        <!-- Color Filter -->
        <q-select
          v-model="selectedColors"
          :options="colorFilterOptions"
          label="Colors"
          multiple
          use-chips
          dense
          style="min-width: 120px"
          clearable
          @update:model-value="applyColorFilter"
        >
          <template v-slot:option="scope">
            <q-item v-bind="scope.itemProps">
              <q-item-section avatar>
                <q-icon
                  name="circle"
                  :style="{ color: scope.opt.color }"
                  size="sm"
                />
              </q-item-section>
              <q-item-section>
                <q-item-label>{{ scope.opt.label }}</q-item-label>
              </q-item-section>
            </q-item>
          </template>
        </q-select>

        <!-- Type Filter -->
        <q-select
          v-model="selectedTypes"
          :options="typeFilterOptions"
          label="Types"
          multiple
          use-chips
          dense
          style="min-width: 120px"
          clearable
          @update:model-value="applyTypeFilter"
        />

        <!-- Status Filter -->
        <q-select
          v-model="selectedStatuses"
          :options="statusFilterOptions"
          label="Status"
          multiple
          use-chips
          dense
          style="min-width: 100px"
          clearable
          @update:model-value="applyStatusFilter"
        />
      </div>

      <q-separator vertical />

      <!-- Action Buttons -->
      <div class="pin-actions row q-gutter-sm">
        <!-- Refresh -->
        <q-btn
          dense
          flat
          icon="refresh"
          label="Refresh"
          @click="refreshPins"
          :loading="loading"
        />

        <!-- Statistics -->
        <q-btn
          dense
          flat
          icon="analytics"
          label="Stats"
          @click="showStatistics = true"
        />

        <!-- Clear Filters -->
        <q-btn
          v-if="hasActiveFilters"
          dense
          flat
          icon="clear_all"
          label="Clear Filters"
          @click="clearAllFilters"
        />
      </div>

      <q-space />

      <!-- Pin Legend -->
      <div class="pin-legend row q-gutter-xs">
        <div
          v-for="(color, key) in PIN_COLORS"
          :key="key"
          class="legend-item row items-center q-gutter-xs"
        >
          <div
            class="legend-color"
            :style="{ backgroundColor: color.hex }"
          ></div>
          <span class="text-caption">{{ color.display }}</span>
          <q-badge
            :label="pinCounts.byColor[key] || 0"
            color="grey-5"
            text-color="white"
            class="text-caption"
          />
        </div>
      </div>
    </div>

    <!-- Statistics Modal -->
    <q-dialog v-model="showStatistics" maximized transition-show="slide-up">
      <q-card class="statistics-card">
        <q-card-section class="row items-center q-pb-none">
          <div class="text-h6">Pin Statistics</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-card-section>
          <div class="row q-gutter-lg">
            <!-- Overview Stats -->
            <div class="col-12 col-md-6">
              <div class="text-h6 q-mb-md">Overview</div>
              <q-list bordered separator>
                <q-item>
                  <q-item-section>
                    <q-item-label>Total Pins</q-item-label>
                  </q-item-section>
                  <q-item-section side>
                    <q-badge :label="pinCounts.total" color="primary" />
                  </q-item-section>
                </q-item>
                <q-item>
                  <q-item-section>
                    <q-item-label>Pages with Pins</q-item-label>
                  </q-item-section>
                  <q-item-section side>
                    <q-badge :label="Object.keys(pinsByPage).length" color="secondary" />
                  </q-item-section>
                </q-item>
                <q-item>
                  <q-item-section>
                    <q-item-label>Current Page Pins</q-item-label>
                  </q-item-section>
                  <q-item-section side>
                    <q-badge :label="currentPagePins.length" color="accent" />
                  </q-item-section>
                </q-item>
              </q-list>
            </div>

            <!-- By Color Stats -->
            <div class="col-12 col-md-6">
              <div class="text-h6 q-mb-md">By Color</div>
              <q-list bordered separator>
                <q-item v-for="(color, key) in PIN_COLORS" :key="key">
                  <q-item-section avatar>
                    <q-icon name="circle" :style="{ color: color.hex }" />
                  </q-item-section>
                  <q-item-section>
                    <q-item-label>{{ color.display }}</q-item-label>
                  </q-item-section>
                  <q-item-section side>
                    <q-badge :label="pinCounts.byColor[key] || 0" />
                  </q-item-section>
                </q-item>
              </q-list>
            </div>

            <!-- By Type Stats -->
            <div class="col-12 col-md-6">
              <div class="text-h6 q-mb-md">By Type</div>
              <q-list bordered separator>
                <q-item v-for="(type, key) in PIN_TYPES" :key="key">
                  <q-item-section>
                    <q-item-label>{{ type.display }}</q-item-label>
                  </q-item-section>
                  <q-item-section side>
                    <q-badge :label="pinCounts.byType[key] || 0" />
                  </q-item-section>
                </q-item>
              </q-list>
            </div>

            <!-- By Page Stats -->
            <div class="col-12 col-md-6">
              <div class="text-h6 q-mb-md">By Page</div>
              <q-list bordered separator style="max-height: 300px" class="scroll">
                <q-item v-for="(pins, page) in pinsByPage" :key="page">
                  <q-item-section>
                    <q-item-label>Page {{ page }}</q-item-label>
                  </q-item-section>
                  <q-item-section side>
                    <q-badge :label="pins.length" />
                  </q-item-section>
                </q-item>
              </q-list>
            </div>
          </div>
        </q-card-section>
      </q-card>
    </q-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { usePdfPinStore } from 'src/stores/pdf-pin'
import { PIN_COLORS, PIN_TYPES, PIN_STATUS } from 'src/constants/pdf-pin.constants'

// Store
const pdfPinStore = usePdfPinStore()

// Reactive state
const showStatistics = ref(false)
const selectedColors = ref([])
const selectedTypes = ref([])
const selectedStatuses = ref([])

// Computed
const loading = computed(() => pdfPinStore.loading)
const currentPageNumber = computed(() => pdfPinStore.currentPageNumber)
const currentPagePins = computed(() => pdfPinStore.currentPagePins)
const pinsByPage = computed(() => pdfPinStore.pinsByPage)
const pinCounts = computed(() => pdfPinStore.pinCounts)

const colorFilterOptions = computed(() => {
  return Object.entries(PIN_COLORS).map(([key, color]) => ({
    label: color.display,
    value: key,
    color: color.hex
  }))
})

const typeFilterOptions = computed(() => {
  return Object.entries(PIN_TYPES).map(([key, type]) => ({
    label: type.display,
    value: key
  }))
})

const statusFilterOptions = computed(() => {
  return Object.entries(PIN_STATUS).map(([key, status]) => ({
    label: status.replace(/_/g, ' '),
    value: key
  }))
})

const hasActiveFilters = computed(() => {
  return selectedColors.value.length > 0 ||
         selectedTypes.value.length > 0 ||
         selectedStatuses.value.length > 0
})

// Methods
const refreshPins = async () => {
  await pdfPinStore.loadPinsByPage()
  await pdfPinStore.loadPinStatistics()
}

const applyColorFilter = (colors) => {
  pdfPinStore.applyFilters({ pinColors: colors })
}

const applyTypeFilter = (types) => {
  pdfPinStore.applyFilters({ pinTypes: types })
}

const applyStatusFilter = (statuses) => {
  pdfPinStore.applyFilters({ pinStatuses: statuses })
}

const clearAllFilters = () => {
  selectedColors.value = []
  selectedTypes.value = []
  selectedStatuses.value = []
  pdfPinStore.clearFilters()
}
</script>

<style lang="scss" scoped>
.pin-controls {
  border-bottom: 1px solid $grey-4;
}

.pin-stats {
  min-width: 120px;
}

.pin-legend {
  .legend-item {
    margin-right: 12px;
  }

  .legend-color {
    width: 12px;
    height: 12px;
    border-radius: 50%;
    border: 1px solid rgba(255, 255, 255, 0.8);
  }
}

.statistics-card {
  .q-list {
    border-radius: 4px;
  }
}

// Mobile responsive
@media (max-width: $breakpoint-md-max) {
  .pin-controls {
    .row {
      flex-wrap: wrap;
      gap: 8px;
    }

    .pin-legend {
      display: none; // Hide legend on smaller screens
    }
  }
}

@media (max-width: $breakpoint-sm-max) {
  .pin-filters {
    width: 100%;

    .q-select {
      min-width: 80px !important;
    }
  }
}
</style>
