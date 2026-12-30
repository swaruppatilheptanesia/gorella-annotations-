<template>
  <q-page class="q-pa-md">
    <div class="row q-col-gutter-md">
      <!-- Header -->
      <div class="col-12">
        <div class="row items-center justify-between">
          <div>
            <div class="text-h5 text-weight-bold">Request for Quotations</div>
            <div class="text-caption text-grey-7">Manage all RFQs</div>
          </div>
          <q-btn
            color="primary"
            icon="add"
            label="Create RFQ"
            @click="$router.push({ name: 'create-rfq' })"
          />
        </div>
      </div>

      <!-- Statistics Cards -->
      <div class="col-12">
        <div class="row q-col-gutter-md">
          <div class="col-3">
            <q-card flat bordered>
              <q-card-section>
                <div class="text-grey-7 text-caption">Total RFQs</div>
                <div class="text-h5 text-weight-bold">{{ statistics.total }}</div>
                <q-linear-progress :value="1" color="blue" class="q-mt-sm" />
              </q-card-section>
            </q-card>
          </div>
          <div class="col-3">
            <q-card flat bordered>
              <q-card-section>
                <div class="text-grey-7 text-caption">Sent to Vendors</div>
                <div class="text-h5 text-weight-bold text-purple">{{ statistics.sent }}</div>
                <q-linear-progress :value="statistics.sent / statistics.total" color="purple" class="q-mt-sm" />
              </q-card-section>
            </q-card>
          </div>
          <div class="col-3">
            <q-card flat bordered>
              <q-card-section>
                <div class="text-grey-7 text-caption">Awaiting Response</div>
                <div class="text-h5 text-weight-bold text-orange">{{ statistics.awaiting }}</div>
                <q-linear-progress :value="statistics.awaiting / statistics.total" color="orange" class="q-mt-sm" />
              </q-card-section>
            </q-card>
          </div>
          <div class="col-3">
            <q-card flat bordered>
              <q-card-section>
                <div class="text-grey-7 text-caption">Overdue</div>
                <div class="text-h5 text-weight-bold text-red">{{ statistics.overdue }}</div>
                <q-linear-progress :value="statistics.overdue / statistics.total" color="red" class="q-mt-sm" />
              </q-card-section>
            </q-card>
          </div>
        </div>
      </div>

      <!-- Filters -->
      <div class="col-12">
        <q-card flat bordered>
          <q-card-section>
            <div class="row q-col-gutter-md">
              <!-- Search -->
              <div class="col-4">
                <q-input
                  v-model="filters.search"
                  outlined
                  dense
                  placeholder="Search RFQ number, title..."
                  @update:model-value="debouncedSearch"
                >
                  <template v-slot:prepend>
                    <q-icon name="search" />
                  </template>
                  <template v-slot:append>
                    <q-icon
                      v-if="filters.search"
                      name="close"
                      class="cursor-pointer"
                      @click="filters.search = ''; performSearch()"
                    />
                  </template>
                </q-input>
              </div>

              <!-- RFQ Status -->
              <div class="col-2">
                <q-select
                  v-model="filters.rfqStatus"
                  outlined
                  dense
                  label="Status"
                  :options="rfqStatusOptions"
                  clearable
                  @update:model-value="performSearch"
                />
              </div>

              <!-- Approval Status -->
              <div class="col-2">
                <q-select
                  v-model="filters.approvalStatus"
                  outlined
                  dense
                  label="Approval"
                  :options="approvalStatusOptions"
                  clearable
                  @update:model-value="performSearch"
                />
              </div>

              <!-- Location Filter -->
              <div class="col-2">
                <q-select
                  v-model="filters.locationId"
                  outlined
                  dense
                  label="Location"
                  :options="locationOptions"
                  option-value="value"
                  option-label="label"
                  emit-value
                  map-options
                  clearable
                  @update:model-value="performSearch"
                />
              </div>

              <!-- Date Range -->
              <div class="col-2">
                <q-btn
                  outline
                  dense
                  label="Date Range"
                  color="grey-7"
                  icon="calendar_today"
                  class="full-width"
                >
                  <q-tooltip>Date Range</q-tooltip>
                  <q-popup-proxy>
                    <q-date
                      v-model="dateRangeModel"
                      range
                      @update:model-value="onDateRangeChange"
                    />
                  </q-popup-proxy>
                </q-btn>
                <div v-if="dateRangeModel && dateRangeModel.from && dateRangeModel.to" class="text-caption text-center q-mt-xs">
                  {{ formatDateDisplay(dateRangeModel.from) }} - {{ formatDateDisplay(dateRangeModel.to) }}
                </div>
              </div>

              <!-- Clear Filters -->
      <div class="col-12 text-right" v-if="hasActiveFilters">
                <q-btn
                  flat
                  dense
                  color="grey-7"
                  icon="clear"
                  label="Clear Filters"
                  @click="clearFilters"
                />
              </div>
            </div>
          </q-card-section>
        </q-card>
      </div>

      <!-- RFQs Table -->
      <div class="col-12">
        <q-card flat bordered>
          <q-table
            flat
            :rows="rfqs"
            :columns="columns"
            row-key="recCode"
            :loading="isLoading"
            :pagination="pagination"
            @request="onTableRequest"
            binary-state-sort
          >
            <!-- RFQ Number -->
            <template v-slot:body-cell-rfqNumber="props">
              <q-td :props="props">
                <div class="text-weight-medium text-primary cursor-pointer" @click="viewRFQ(props.row)">
                  {{ props.row.rfqNumber }}
                </div>
                <div class="text-caption text-grey-7">
                  {{ props.row.rfqTitle }}
                </div>
              </q-td>
            </template>

            <!-- Source Indent -->
            <template v-slot:body-cell-sourceIndent="props">
              <q-td :props="props">
                <div class="text-body2">{{ props.row.sourceIndentNumber }}</div>
                <div class="text-caption text-grey-7">{{ props.row.projectNodeName }}</div>
              </q-td>
            </template>

            <!-- Location -->
            <template v-slot:body-cell-location="props">
              <q-td :props="props">
                <div class="location-info">
                  <q-icon name="location_on" size="xs" class="q-mr-xs" />
                  <span>{{ props.row.locationName || 'N/A' }}</span>
                </div>
              </q-td>
            </template>

            <!-- Items Count -->
            <template v-slot:body-cell-itemsCount="props">
              <q-td :props="props">
                <q-chip size="sm" color="blue-1" text-color="blue-9">
                  {{ props.row.totalItems || 0 }} items
                </q-chip>
              </q-td>
            </template>

            <!-- Vendors -->
            <template v-slot:body-cell-vendorsCount="props">
              <q-td :props="props">
                <div class="row items-center q-gutter-xs">
                  <q-chip size="sm" color="purple-1" text-color="purple-9">
                    {{ props.row.totalVendorsInvited || 0 }} vendors
                  </q-chip>
                  <q-chip
                    v-if="props.row.quotationsReceived > 0"
                    size="sm"
                    color="green-1"
                    text-color="green-9"
                  >
                    {{ props.row.quotationsReceived }} quoted
                  </q-chip>
                </div>
              </q-td>
            </template>

            <!-- Status -->
            <template v-slot:body-cell-rfqStatus="props">
              <q-td :props="props">
                <q-chip
                  size="sm"
                  :color="getRFQStatusColor(props.row.rfqStatus)"
                  text-color="white"
                >
                  {{ props.row.rfqStatus }}
                </q-chip>
              </q-td>
            </template>

            <!-- Approval Status -->
            <template v-slot:body-cell-approvalStatus="props">
              <q-td :props="props">
                <q-chip
                  size="sm"
                  :color="getApprovalStatusColor(props.row.approvalStatus)"
                  text-color="white"
                >
                  {{ props.row.approvalStatus }}
                </q-chip>
              </q-td>
            </template>

            <!-- Due Date -->
            <template v-slot:body-cell-quotationDueDate="props">
              <q-td :props="props">
                <div :class="props.row.isOverdue ? 'text-red text-weight-bold' : ''">
                  {{ formatDate(props.row.quotationDueDate) }}
                </div>
                <div class="text-caption" :class="props.row.isOverdue ? 'text-red' : 'text-grey-7'">
                  {{ getDaysLabel(props.row) }}
                </div>
              </q-td>
            </template>

            <!-- Actions -->
            <template v-slot:body-cell-actions="props">
              <q-td :props="props">
                <q-btn-dropdown
                  flat
                  dense
                  color="grey-7"
                  icon="more_vert"
                  size="sm"
                >
                  <q-list dense>
                    <q-item clickable v-close-popup @click="viewRFQ(props.row)">
                      <q-item-section avatar>
                        <q-icon name="visibility" size="xs" />
                      </q-item-section>
                      <q-item-section>View Details</q-item-section>
                    </q-item>

                    <q-item
                      clickable
                      v-close-popup
                      @click="editRFQ(props.row)"
                      v-if="props.row.canEdit"
                    >
                      <q-item-section avatar>
                        <q-icon name="edit" size="xs" />
                      </q-item-section>
                      <q-item-section>Edit</q-item-section>
                    </q-item>

                    <q-separator v-if="props.row.canSend || props.row.canClose" />

                    <q-item
                      clickable
                      v-close-popup
                      @click="sendRFQ(props.row)"
                      v-if="props.row.canSend"
                    >
                      <q-item-section avatar>
                        <q-icon name="send" size="xs" color="primary" />
                      </q-item-section>
                      <q-item-section>Send to Vendors</q-item-section>
                    </q-item>

                    <q-item
                      clickable
                      v-close-popup
                      @click="closeRFQ(props.row)"
                      v-if="props.row.canClose"
                    >
                      <q-item-section avatar>
                        <q-icon name="done_all" size="xs" color="green" />
                      </q-item-section>
                      <q-item-section>Close RFQ</q-item-section>
                    </q-item>

                    <q-item
                      clickable
                      v-close-popup
                      @click="cancelRFQ(props.row)"
                      v-if="props.row.canCancel"
                    >
                      <q-item-section avatar>
                        <q-icon name="cancel" size="xs" color="red" />
                      </q-item-section>
                      <q-item-section>Cancel RFQ</q-item-section>
                    </q-item>

                    <q-separator />

                    <q-item clickable v-close-popup @click="exportRFQ(props.row)">
                      <q-item-section avatar>
                        <q-icon name="download" size="xs" />
                      </q-item-section>
                      <q-item-section>Export PDF</q-item-section>
                    </q-item>
                  </q-list>
                </q-btn-dropdown>
              </q-td>
            </template>

            <!-- Loading State -->
            <template v-slot:loading>
              <q-inner-loading showing color="primary" />
            </template>
          </q-table>
        </q-card>
      </div>
    </div>

    <!-- RFQ Details Dialog -->
    <q-dialog v-model="showDetailsDialog" maximized>
      <q-card>
        <q-card-section class="row items-center q-pb-none bg-grey-2">
          <div class="text-h6">RFQ Details</div>
          <q-space />
          <q-btn icon="close" flat round dense v-close-popup />
        </q-card-section>

        <q-card-section class="q-pt-md">
          <div v-if="selectedRFQ" class="q-pa-md">
            <!-- Loading State -->
            <div v-if="isLoadingDetails" class="text-center q-pa-lg">
              <q-spinner size="50px" color="primary" />
              <div class="q-mt-md">Loading RFQ details...</div>
            </div>

            <!-- Content -->
            <div v-else>
              <div class="text-h5 q-mb-md">{{ selectedRFQ.rfqNumber }} - {{ selectedRFQ.rfqTitle }}</div>
              
              <!-- RFQ Basic Info -->
              <q-card flat bordered class="q-mb-md">
                <q-card-section>
                  <div class="text-subtitle1 text-weight-medium q-mb-sm">RFQ Information</div>
                  <div class="row q-col-gutter-md">
                    <div class="col-3">
                      <div class="text-caption text-grey-7">Status</div>
                      <q-chip :color="getRFQStatusColor(selectedRFQ.rfqStatus)" text-color="white">
                        {{ selectedRFQ.rfqStatus }}
                      </q-chip>
                    </div>
                    <div class="col-3">
                      <div class="text-caption text-grey-7">Approval</div>
                      <q-chip :color="getApprovalStatusColor(selectedRFQ.approvalStatus)" text-color="white">
                        {{ selectedRFQ.approvalStatus }}
                      </q-chip>
                    </div>
                    <div class="col-3">
                      <div class="text-caption text-grey-7">RFQ Date</div>
                      <div class="text-body2">{{ formatDate(selectedRFQ.rfqDate) }}</div>
                    </div>
                    <div class="col-3">
                      <div class="text-caption text-grey-7">Due Date</div>
                      <div class="text-body2" :class="selectedRFQ.isOverdue ? 'text-red text-weight-bold' : ''">
                        {{ formatDate(selectedRFQ.quotationDueDate) }}
                      </div>
                    </div>
                    <div class="col-3">
                      <div class="text-caption text-grey-7">Location</div>
                      <div class="text-body2">{{ selectedRFQ.locationName || 'N/A' }}</div>
                    </div>
                    <div class="col-3">
                      <div class="text-caption text-grey-7">Project</div>
                      <div class="text-body2">{{ selectedRFQ.projectNodeName || 'N/A' }}</div>
                    </div>
                  </div>
                </q-card-section>
              </q-card>

              <!-- Items -->
              <q-card flat bordered class="q-mb-md">
                <q-card-section>
                  <div class="text-subtitle1 text-weight-medium q-mb-sm">
                    Items ({{ (selectedRFQ.rfqItems || []).length }})
                  </div>
                  <q-table
                    :rows="selectedRFQ.rfqItems || []"
                    :columns="itemDetailColumns"
                    row-key="recCode"
                    flat
                    bordered
                    hide-pagination
                    :pagination="{ rowsPerPage: 0 }"
                    :loading="isLoadingDetails"
                  >
                    <template v-slot:no-data>
                      <div class="full-width row flex-center text-grey-8 q-gutter-sm">
                        <span>No items found</span>
                      </div>
                    </template>
                  </q-table>
                </q-card-section>
              </q-card>

              <!-- Vendors -->
              <q-card flat bordered>
                <q-card-section>
                  <div class="text-subtitle1 text-weight-medium q-mb-sm">
                    Vendors ({{ (selectedRFQ.rfqVendors || []).length }})
                  </div>
                  <q-table
                    :rows="selectedRFQ.rfqVendors || []"
                    :columns="vendorDetailColumns"
                    row-key="recCode"
                    flat
                    bordered
                    hide-pagination
                    :pagination="{ rowsPerPage: 0 }"
                    :loading="isLoadingDetails"
                  >
                    <template v-slot:no-data>
                      <div class="full-width row flex-center text-grey-8 q-gutter-sm">
                        <span>No vendors found</span>
                      </div>
                    </template>
                  </q-table>
                </q-card-section>
              </q-card>
            </div>
          </div>
        </q-card-section>
      </q-card>
    </q-dialog>
  </q-page>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useRFQsStore } from 'src/stores/rfqs'
import { useLocationsStore } from 'src/stores/locations'
import { showSuccess, showConfirm, showError } from 'src/utils/notification'
import { date, debounce } from 'quasar'

const router = useRouter()
const rfqsStore = useRFQsStore()
const locationsStore = useLocationsStore()

// State
const isLoading = ref(false)
const isLoadingDetails = ref(false)
const showDetailsDialog = ref(false)
const selectedRFQ = ref(null)

// Filters
const filters = ref({
  search: '',
  rfqStatus: null,
  approvalStatus: null,
  projectNodeId: null,
  locationId: null,
  dateRange: null
})

// Date range model for QDate component
const dateRangeModel = ref(null)

// Statistics
const statistics = ref({
  total: 0,
  sent: 0,
  awaiting: 0,
  overdue: 0
})

// Pagination
const pagination = ref({
  sortBy: 'rfqDate',
  descending: true,
  page: 1,
  rowsPerPage: 20,
  rowsNumber: 0
})

// Options for filters
const rfqStatusOptions = ['Draft', 'Ready', 'Sent', 'InProgress', 'Closed', 'Cancelled']
const approvalStatusOptions = ['Pending', 'InProgress', 'Approved', 'Rejected', 'Cancelled']

// Location options from store
const locationOptions = computed(() => {
  return (locationsStore.locations || []).map(location => ({
    label: location.locationName,
    value: location.recCode
  }))
})

// Table columns
const columns = [
  {
    name: 'rfqNumber',
    label: 'RFQ Number',
    field: 'rfqNumber',
    align: 'left',
    sortable: true
  },
  {
    name: 'sourceIndent',
    label: 'Source Indent',
    field: 'sourceIndentNumber',
    align: 'left',
    sortable: true
  },
  {
    name: 'project',
    label: 'Project',
    field: 'projectNodeName',
    align: 'left',
    sortable: true
  },
  {
    name: 'location',
    label: 'Location',
    field: 'locationName',
    align: 'left',
    sortable: true
  },
  {
    name: 'itemsCount',
    label: 'Items',
    field: 'totalItems',
    align: 'center',
    sortable: true
  },
  {
    name: 'vendorsCount',
    label: 'Vendors',
    field: 'totalVendorsInvited',
    align: 'center',
    sortable: true
  },
  {
    name: 'rfqStatus',
    label: 'Status',
    field: 'rfqStatus',
    align: 'center',
    sortable: true
  },
  {
    name: 'approvalStatus',
    label: 'Approval',
    field: 'approvalStatus',
    align: 'center',
    sortable: true
  },
  {
    name: 'quotationDueDate',
    label: 'Due Date',
    field: 'quotationDueDate',
    align: 'center',
    sortable: true
  },
  {
    name: 'actions',
    label: 'Actions',
    align: 'center'
  }
]

// Detail columns
const itemDetailColumns = [
  {
    name: 'itemName',
    label: 'Item Name',
    field: 'itemName',
    align: 'left',
    sortable: true
  },
  {
    name: 'itemCode',
    label: 'Item Code',
    field: 'itemCode',
    align: 'left',
    sortable: true
  },
  {
    name: 'quantity',
    label: 'Quantity',
    field: 'requiredQuantity',
    align: 'center',
    sortable: true
  },
  {
    name: 'unit',
    label: 'Unit',
    field: 'unit',
    align: 'center',
    sortable: true
  },
  {
    name: 'requiredByDate',
    label: 'Required By',
    field: 'requiredByDate',
    align: 'center',
    sortable: true,
    format: (val) => val ? formatDate(val) : 'N/A'
  },
  {
    name: 'estimatedPrice',
    label: 'Est. Price',
    field: 'estimatedUnitPrice',
    align: 'right',
    sortable: true,
    format: (val) => val ? `₹${parseFloat(val).toFixed(2)}` : '₹0.00'
  }
]

const vendorDetailColumns = [
  {
    name: 'vendorName',
    label: 'Vendor Name',
    field: 'vendorName',
    align: 'left',
    sortable: true
  },
  {
    name: 'vendorCode',
    label: 'Vendor Code',
    field: 'vendorCode',
    align: 'left',
    sortable: true
  },
  {
    name: 'contactPerson',
    label: 'Contact Person',
    field: 'vendorContactPerson',
    align: 'left',
    sortable: true
  },
  {
    name: 'email',
    label: 'Email',
    field: 'vendorEmail',
    align: 'left',
    sortable: true
  },
  {
    name: 'phone',
    label: 'Phone',
    field: 'vendorPhone',
    align: 'center',
    sortable: true
  },
  {
    name: 'status',
    label: 'Status',
    field: 'vendorStatus',
    align: 'center',
    sortable: true
  },
  {
    name: 'invitationMethod',
    label: 'Invitation Method',
    field: 'invitationMethod',
    align: 'center',
    sortable: true
  },
  {
    name: 'quotationSubmitted',
    label: 'Quotation Submitted',
    field: 'quotationSubmitted',
    align: 'center',
    sortable: true,
    format: (val) => val ? 'Yes' : 'No'
  },
  {
    name: 'evaluationStatus',
    label: 'Evaluation Status',
    field: 'evaluationStatus',
    align: 'center',
    sortable: true
  }
]

// RFQs data from store
const rfqs = computed(() => rfqsStore.rfqs)

// Computed
const hasActiveFilters = computed(() => {
  return !!(filters.value.search ||
    filters.value.rfqStatus ||
    filters.value.approvalStatus ||
    filters.value.projectNodeId ||
    filters.value.locationId ||
    filters.value.dateRange)
})

// Debounced search
const debouncedSearch = debounce(() => {
  pagination.value.page = 1
  performSearch()
}, 500)

// Methods
const performSearch = async () => {
  isLoading.value = true
  try {
    const searchParams = {
      page: pagination.value.page - 1,
      size: pagination.value.rowsPerPage,
      sort: `${pagination.value.sortBy},${pagination.value.descending ? 'desc' : 'asc'}`,
      searchTerm: filters.value.search || undefined,
      rfqStatus: filters.value.rfqStatus || undefined,
      approvalStatus: filters.value.approvalStatus || undefined,
      locationId: filters.value.locationId || undefined
    }

    // Add date range if available
    if (filters.value.dateRange) {
      searchParams.startDate = filters.value.dateRange.start
      searchParams.endDate = filters.value.dateRange.end
    }

    const response = await rfqsStore.searchRFQs(searchParams)
    
    if (response) {
      // Handle different response formats
      if (response.content) {
        // Spring Page format
        pagination.value.rowsNumber = response.totalElements || 0
      } else if (Array.isArray(response)) {
        // Array format
        pagination.value.rowsNumber = response.length
      } else if (response.totalElements !== undefined) {
        // Direct totalElements
        pagination.value.rowsNumber = response.totalElements
      } else {
        // Single object or other format
        pagination.value.rowsNumber = 1
      }
    }
    
    updateStatistics()
  } catch (error) {
    console.error('Search error:', error)
    showError('Failed to search RFQs. Please try again.')
    // Fallback to basic fetch
    await fetchRFQs()
  } finally {
    isLoading.value = false
  }
}

const fetchRFQs = async (params = {}) => {
  isLoading.value = true
  try {
    const requestParams = {
      page: params.page || pagination.value.page - 1,
      size: params.rowsPerPage || pagination.value.rowsPerPage,
      sort: `${params.sortBy || pagination.value.sortBy},${params.descending ? 'desc' : 'asc'}`
    }

    const response = await rfqsStore.fetchRFQs(requestParams)
    
    if (response && (response.content || Array.isArray(response))) {
      pagination.value.rowsNumber = response.totalElements || response.length || 0
    }
    
    updateStatistics()
  } catch (error) {
    console.error('Error fetching RFQs:', error)
    showError('Failed to load RFQs')
    updateStatistics()
  } finally {
    isLoading.value = false
  }
}

const updateStatistics = () => {
  const allRFQs = rfqs.value
  statistics.value = {
    total: allRFQs.length,
    sent: allRFQs.filter(r => ['Sent', 'InProgress'].includes(r.rfqStatus)).length,
    awaiting: allRFQs.filter(r => r.rfqStatus === 'Sent' && r.totalVendorsInvited > 0).length,
    overdue: allRFQs.filter(r => r.isOverdue).length
  }
}

const onTableRequest = (props) => {
  const { page, rowsPerPage, sortBy, descending } = props.pagination

  pagination.value.page = page
  pagination.value.rowsPerPage = rowsPerPage
  pagination.value.sortBy = sortBy
  pagination.value.descending = descending

  // Always use search when we have filters, otherwise use basic fetch
  if (hasActiveFilters.value) {
    performSearch()
  } else {
    fetchRFQs({
      page: page - 1,
      rowsPerPage,
      sortBy,
      descending
    })
  }
}

const clearFilters = () => {
  filters.value = {
    search: '',
    rfqStatus: null,
    approvalStatus: null,
    projectNodeId: null,
    locationId: null,
    dateRange: null
  }
  dateRangeModel.value = null
  rfqsStore.clearFilters()
  pagination.value.page = 1
  fetchRFQs()
}

// Date range change handler
const onDateRangeChange = (value) => {
  dateRangeModel.value = value
  if (value && value.from && value.to) {
    filters.value.dateRange = {
      start: formatDateForAPI(value.from),
      end: formatDateForAPI(value.to)
    }
  } else {
    filters.value.dateRange = null
  }
  pagination.value.page = 1
  performSearch()
}

const viewRFQ = async (rfq) => {
  isLoadingDetails.value = true
  showDetailsDialog.value = true
  
  try {
    // Fetch complete RFQ details including items and vendors
    const [rfqDetails, rfqItems, rfqVendors] = await Promise.all([
      rfqsStore.fetchRFQById(rfq.recCode, true),
      rfqsStore.fetchRFQItems(rfq.recCode),
      rfqsStore.fetchRFQVendors(rfq.recCode)
    ])
    
    // Combine all data
    selectedRFQ.value = {
      ...rfqDetails,
      rfqItems: rfqItems || [],
      rfqVendors: rfqVendors || []
    }
    
  } catch (error) {
    console.error('Error fetching RFQ details:', error)
    showError('Failed to load RFQ details')
    
    // Fallback to basic data if detailed fetch fails
    selectedRFQ.value = {
      ...rfq,
      rfqItems: [],
      rfqVendors: []
    }
  } finally {
    isLoadingDetails.value = false
  }
}

const editRFQ = (rfq) => {
  router.push({ name: 'edit-rfq', params: { id: rfq.recCode } })
}

const sendRFQ = async (rfq) => {
  const confirmed = await showConfirm(
    'Send RFQ to Vendors?',
    `This will send RFQ ${rfq.rfqNumber} to all selected vendors.`
  )

  if (confirmed) {
    try {
      const response = await rfqsStore.sendRFQToVendors(rfq.recCode)
      if (response && response.success) {
        showSuccess(`RFQ ${rfq.rfqNumber} sent to vendors successfully`)
        performSearch()
      } else {
        showError(response?.message || 'Failed to send RFQ')
      }
    } catch (error) {
      console.error('Error sending RFQ:', error)
      showError('Failed to send RFQ')
    }
  }
}

const closeRFQ = async (rfq) => {
  const confirmed = await showConfirm(
    'Close RFQ?',
    `This will close RFQ ${rfq.rfqNumber}. This action cannot be undone.`
  )

  if (confirmed) {
    try {
      const response = await rfqsStore.closeRFQ(rfq.recCode)
      if (response && response.success) {
        showSuccess(`RFQ ${rfq.rfqNumber} closed successfully`)
        performSearch()
      } else {
        showError(response?.message || 'Failed to close RFQ')
      }
    } catch (error) {
      console.error('Error closing RFQ:', error)
      showError('Failed to close RFQ')
    }
  }
}

const cancelRFQ = async (rfq) => {
  const confirmed = await showConfirm(
    'Cancel RFQ?',
    `This will cancel RFQ ${rfq.rfqNumber}. This action cannot be undone.`,
    { inputRequired: true, inputLabel: 'Cancellation Reason' }
  )

  if (confirmed) {
    try {
      const response = await rfqsStore.cancelRFQ(rfq.recCode, confirmed)
      if (response && response.success) {
        showSuccess(`RFQ ${rfq.rfqNumber} cancelled successfully`)
        performSearch()
      } else {
        showError(response?.message || 'Failed to cancel RFQ')
      }
    } catch (error) {
      console.error('Error cancelling RFQ:', error)
      showError('Failed to cancel RFQ')
    }
  }
}

const exportRFQ = () => {
  showSuccess('Export functionality coming soon')
  // Implement PDF export
}

const getRFQStatusColor = (status) => {
  const colorMap = {
    'Draft': 'grey',
    'Ready': 'blue',
    'Sent': 'purple',
    'InProgress': 'orange',
    'QuotationsReceived': 'teal',
    'Evaluated': 'indigo',
    'Closed': 'green',
    'Cancelled': 'red'
  }
  return colorMap[status] || 'grey'
}

const getApprovalStatusColor = (status) => {
  const colorMap = {
    'Pending': 'orange',
    'InProgress': 'blue',
    'Approved': 'green',
    'Rejected': 'red',
    'Cancelled': 'grey'
  }
  return colorMap[status] || 'grey'
}

const formatDate = (dateString) => {
  if (!dateString) return 'N/A'
  return date.formatDate(dateString, 'DD MMM YYYY')
}

const formatDateForAPI = (dateString) => {
  if (!dateString) return null
  return date.formatDate(dateString, 'YYYY-MM-DD')
}

const formatDateDisplay = (dateString) => {
  if (!dateString) return ''
  return date.formatDate(dateString, 'DD/MM/YY')
}

const getDaysLabel = (rfq) => {
  if (!rfq.quotationDueDate) return ''
  
  const dueDate = new Date(rfq.quotationDueDate)
  const today = new Date()
  const diffTime = dueDate - today
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
  
  if (diffDays < 0) return `${Math.abs(diffDays)} days overdue`
  if (diffDays === 0) return 'Due today'
  return `${diffDays} days left`
}

// Load locations on component mount
const loadLocations = async () => {
  try {
    await locationsStore.fetchLocations()
  } catch (error) {
    console.error('Failed to load locations:', error)
  }
}

// Lifecycle
onMounted(async () => {
  await loadLocations()
  fetchRFQs()
})
</script>

<style scoped>
.cursor-pointer {
  cursor: pointer;
}

.location-info {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>