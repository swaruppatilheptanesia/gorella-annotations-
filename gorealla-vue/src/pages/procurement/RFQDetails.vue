<template>
  <q-page class="q-pa-md">
    <!-- Loading State -->
    <div v-if="loading" class="text-center q-pa-xl">
      <q-spinner-gears size="xl" color="primary" />
      <div class="q-mt-md">Loading RFQ Details...</div>
    </div>

    <!-- RFQ Details Content -->
    <div v-else-if="rfq" class="rfq-details">
      <!-- Back Button -->
      <div class="row items-center q-mb-md">
        <q-btn 
          flat 
          icon="arrow_back" 
          label="Back to RFQs" 
          @click="$router.push({ name: 'rfqs-list' })"
          class="q-mb-md"
        />
        <q-space />
        <q-breadcrumbs class="text-grey">
          <q-breadcrumbs-el icon="store" label="Procurement" />
          <q-breadcrumbs-el icon="request_quote" label="RFQs" :to="{ name: 'rfqs-list' }" />
          <q-breadcrumbs-el icon="visibility" :label="rfq.rfqNumber" />
        </q-breadcrumbs>
      </div>

      <q-card flat bordered class="q-mb-md">
        <!-- Header -->
        <q-card-section class="bg-primary text-white">
          <div class="row items-center justify-between">
            <div>
              <div class="text-h5 text-weight-bold">{{ rfq.rfqNumber }}</div>
              <div class="text-subtitle2">{{ rfq.rfqTitle }}</div>
            </div>
            <div class="row q-gutter-sm">
              <q-chip
                :color="getRFQStatusColor(rfq.rfqStatus)"
                text-color="white"
                icon="info"
              >
                {{ rfq.rfqStatus }}
              </q-chip>
              <q-chip
                :color="getApprovalStatusColor(rfq.approvalStatus)"
                text-color="white"
                icon="check_circle"
              >
                {{ rfq.approvalStatus }}
              </q-chip>
            </div>
          </div>
        </q-card-section>

        <!-- Action Buttons -->
        <q-card-section class="row q-gutter-sm bg-grey-2">
          <q-btn
            v-if="rfq.canSend"
            color="primary"
            icon="send"
            label="Send to Vendors"
            @click="sendRFQ"
          />
          <q-btn
            v-if="rfq.canEdit"
            color="blue"
            icon="edit"
            label="Edit"
            @click="editRFQ"
          />
          <q-btn
            v-if="rfq.canClose"
            color="green"
            icon="done_all"
            label="Close RFQ"
            @click="closeRFQ"
          />
          <q-btn
            v-if="rfq.canCancel"
            color="red"
            outline
            icon="cancel"
            label="Cancel"
            @click="cancelRFQ"
          />
          <q-space />
          <q-btn
            flat
            color="grey-7"
            icon="download"
            label="Export PDF"
            @click="exportRFQ"
          />
          <q-btn
            flat
            color="grey-7"
            icon="share"
            label="Share"
            @click="shareRFQ"
          />
        </q-card-section>
      </q-card>

      <!-- Tabs -->
      <q-tabs
        v-model="activeTab"
        dense
        class="text-grey"
        active-color="primary"
        indicator-color="primary"
        align="left"
      >
        <q-tab name="overview" label="Overview" icon="info" />
        <q-tab name="items" label="Items" icon="shopping_cart" :badge="rfq.items?.length || 0" />
        <q-tab name="vendors" label="Vendors" icon="groups" :badge="rfq.vendors?.length || 0" />
        <q-tab name="timeline" label="Timeline" icon="schedule" />
        <q-tab name="documents" label="Documents" icon="attach_file" :badge="rfq.attachments?.length || 0" />
      </q-tabs>

      <q-separator />

      <q-tab-panels v-model="activeTab" animated>
        <!-- Overview Tab -->
        <q-tab-panel name="overview">
          <div class="row q-col-gutter-md">
            <!-- Basic Information -->
            <div class="col-12 col-md-6">
              <q-card flat bordered>
                <q-card-section>
                  <div class="text-h6 q-mb-md">Basic Information</div>

                  <div class="q-gutter-sm">
                    <div class="row">
                      <div class="col-5 text-grey-7">RFQ Number:</div>
                      <div class="col-7 text-weight-medium">{{ rfq.rfqNumber }}</div>
                    </div>
                    <q-separator />

                    <div class="row">
                      <div class="col-5 text-grey-7">Title:</div>
                      <div class="col-7 text-weight-medium">{{ rfq.rfqTitle }}</div>
                    </div>
                    <q-separator />

                    <div class="row">
                      <div class="col-5 text-grey-7">Type:</div>
                      <div class="col-7">
                        <q-chip size="sm" color="blue-1" text-color="blue-9">
                          {{ rfq.rfqType || 'N/A' }}
                        </q-chip>
                      </div>
                    </div>
                    <q-separator />

                    <div class="row">
                      <div class="col-5 text-grey-7">Category:</div>
                      <div class="col-7 text-weight-medium">{{ rfq.rfqCategory || 'N/A' }}</div>
                    </div>
                    <q-separator />

                    <div class="row">
                      <div class="col-5 text-grey-7">Description:</div>
                      <div class="col-7">{{ rfq.rfqDescription || 'N/A' }}</div>
                    </div>
                  </div>
                </q-card-section>
              </q-card>
            </div>

            <!-- Source & Project Info -->
            <div class="col-12 col-md-6">
              <q-card flat bordered>
                <q-card-section>
                  <div class="text-h6 q-mb-md">Source & Project</div>

                  <div class="q-gutter-sm">
                    <div class="row">
                      <div class="col-5 text-grey-7">Source Indent:</div>
                      <div class="col-7">
                        <span v-if="rfq.sourceIndentNumber" class="text-primary cursor-pointer" @click="viewIndent(rfq.sourceIndentId)">
                          {{ rfq.sourceIndentNumber }}
                        </span>
                        <span v-else class="text-grey-7">N/A</span>
                      </div>
                    </div>
                    <q-separator />

                    <div class="row">
                      <div class="col-5 text-grey-7">Project:</div>
                      <div class="col-7 text-weight-medium">{{ rfq.projectNodeName || 'N/A' }}</div>
                    </div>
                    <q-separator />

                    <div class="row">
                      <div class="col-5 text-grey-7">Location:</div>
                      <div class="col-7 text-weight-medium">{{ rfq.locationName || 'N/A' }}</div>
                    </div>
                    <q-separator />

                    <div class="row">
                      <div class="col-5 text-grey-7">Created By:</div>
                      <div class="col-7 text-weight-medium">{{ rfq.insertUserName || 'N/A' }}</div>
                    </div>
                    <q-separator />

                    <div class="row">
                      <div class="col-5 text-grey-7">Created On:</div>
                      <div class="col-7 text-weight-medium">{{ formatDate(rfq.insertDate) }}</div>
                    </div>
                  </div>
                </q-card-section>
              </q-card>
            </div>

            <!-- Important Dates -->
            <div class="col-12 col-md-6">
              <q-card flat bordered>
                <q-card-section>
                  <div class="text-h6 q-mb-md">Important Dates</div>

                  <div class="q-gutter-sm">
                    <div class="row">
                      <div class="col-5 text-grey-7">RFQ Date:</div>
                      <div class="col-7 text-weight-medium">{{ formatDate(rfq.rfqDate) }}</div>
                    </div>
                    <q-separator />

                    <div class="row">
                      <div class="col-5 text-grey-7">Quotation Due:</div>
                      <div class="col-7" :class="isOverdue ? 'text-red text-weight-bold' : 'text-weight-medium'">
                        {{ formatDate(rfq.quotationDueDate) }}
                        <q-chip v-if="isOverdue" size="xs" color="red" text-color="white" class="q-ml-xs">
                          Overdue
                        </q-chip>
                      </div>
                    </div>
                    <q-separator />

                    <div class="row">
                      <div class="col-5 text-grey-7">Validity Days:</div>
                      <div class="col-7 text-weight-medium">{{ rfq.quotationValidityDays || 'N/A' }}</div>
                    </div>
                    <q-separator />

                    <div class="row">
                      <div class="col-5 text-grey-7">Required Delivery:</div>
                      <div class="col-7 text-weight-medium">{{ formatDate(rfq.requiredDeliveryDate) || 'N/A' }}</div>
                    </div>
                    <q-separator />

                    <div class="row" v-if="rfq.sentDate">
                      <div class="col-5 text-grey-7">Sent Date:</div>
                      <div class="col-7 text-weight-medium">{{ formatDateTime(rfq.sentDate) }}</div>
                    </div>
                    <q-separator v-if="rfq.sentDate" />

                    <div class="row" v-if="rfq.closingDate">
                      <div class="col-5 text-grey-7">Closing Date:</div>
                      <div class="col-7 text-weight-medium">{{ formatDateTime(rfq.closingDate) }}</div>
                    </div>
                  </div>
                </q-card-section>
              </q-card>
            </div>

            <!-- Terms & Conditions -->
            <div class="col-12 col-md-6">
              <q-card flat bordered>
                <q-card-section>
                  <div class="text-h6 q-mb-md">Terms & Conditions</div>

                  <div class="q-gutter-sm">
                    <div class="row">
                      <div class="col-5 text-grey-7">Payment Terms:</div>
                      <div class="col-7 text-weight-medium">{{ rfq.paymentTerms || 'N/A' }}</div>
                    </div>
                    <q-separator />

                    <div class="row">
                      <div class="col-5 text-grey-7">Delivery Terms:</div>
                      <div class="col-7 text-weight-medium">{{ rfq.deliveryTerms || 'N/A' }}</div>
                    </div>
                    <q-separator />

                    <div class="row">
                      <div class="col-5 text-grey-7">Warranty:</div>
                      <div class="col-7 text-weight-medium">{{ rfq.warrantyRequirements || 'N/A' }}</div>
                    </div>
                    <q-separator />

                    <div class="row" v-if="rfq.biddingInstructions">
                      <div class="col-12 text-grey-7 q-mb-xs">Bidding Instructions:</div>
                      <div class="col-12 text-body2">{{ rfq.biddingInstructions }}</div>
                    </div>
                    <q-separator v-if="rfq.biddingInstructions" />

                    <div class="row" v-if="rfq.specialTermsAndConditions">
                      <div class="col-12 text-grey-7 q-mb-xs">Special Terms:</div>
                      <div class="col-12 text-body2">{{ rfq.specialTermsAndConditions }}</div>
                    </div>
                  </div>
                </q-card-section>
              </q-card>
            </div>

            <!-- Progress -->
            <div class="col-12">
              <q-card flat bordered>
                <q-card-section>
                  <div class="text-h6 q-mb-md">RFQ Progress</div>

                  <div class="row items-center q-mb-sm">
                    <div class="col text-body2 text-grey-7">
                      Vendor Response Rate: {{ calculateResponseRate() }}%
                    </div>
                    <div class="col-auto text-caption text-grey-7">
                      {{ getRespondedVendorsCount() }} of {{ rfq.vendors?.length || 0 }} vendors responded
                    </div>
                  </div>
                  <q-linear-progress
                    :value="calculateResponseRate() / 100"
                    color="primary"
                    size="20px"
                    class="q-mb-md"
                  />

                  <div class="row q-col-gutter-md q-mt-md">
                    <div class="col-3">
                      <q-card flat class="bg-blue-1">
                        <q-card-section>
                          <div class="text-caption text-grey-7">Total Items</div>
                          <div class="text-h5 text-blue-9">{{ rfq.items?.length || 0 }}</div>
                        </q-card-section>
                      </q-card>
                    </div>
                    <div class="col-3">
                      <q-card flat class="bg-purple-1">
                        <q-card-section>
                          <div class="text-caption text-grey-7">Total Vendors</div>
                          <div class="text-h5 text-purple-9">{{ rfq.vendors?.length || 0 }}</div>
                        </q-card-section>
                      </q-card>
                    </div>
                    <div class="col-3">
                      <q-card flat class="bg-green-1">
                        <q-card-section>
                          <div class="text-caption text-grey-7">Quoted</div>
                          <div class="text-h5 text-green-9">{{ getQuotedVendorsCount() }}</div>
                        </q-card-section>
                      </q-card>
                    </div>
                    <div class="col-3">
                      <q-card flat class="bg-red-1">
                        <q-card-section>
                          <div class="text-caption text-grey-7">Declined</div>
                          <div class="text-h5 text-red-9">{{ getDeclinedVendorsCount() }}</div>
                        </q-card-section>
                      </q-card>
                    </div>
                  </div>
                </q-card-section>
              </q-card>
            </div>
          </div>
        </q-tab-panel>

        <!-- Items Tab -->
        <q-tab-panel name="items">
          <q-card flat bordered>
            <q-card-section>
              <div class="text-h6 q-mb-md">RFQ Items ({{ rfq.items?.length || 0 }})</div>
            </q-card-section>
            <q-table
              flat
              :rows="rfq.items || []"
              :columns="itemColumns"
              row-key="recCode"
              :pagination="{ rowsPerPage: 10 }"
              :loading="itemsLoading"
            >
              <template v-slot:body-cell- ="props">
                <q-td :props="props">
                  <div class="text-weight-medium">{{ props.row.itemName }}</div>
                  <div class="text-caption text-grey-7">{{ props.row.itemCode }}</div>
                </q-td>
              </template>

              <template v-slot:body-cell-specifications="props">
                <q-td :props="props">
                  <div class="text-body2">{{ props.row.itemSpecifications || 'N/A' }}</div>
                  <div class="text-caption text-grey-7" v-if="props.row.technicalSpecifications">
                    Tech: {{ props.row.technicalSpecifications }}
                  </div>
                </q-td>
              </template>

              <template v-slot:body-cell-quantity="props">
                <q-td :props="props">
                  <div class="text-weight-medium">
                    {{ props.row.requiredQuantity }} {{ props.row.unit }}
                  </div>
                </q-td>
              </template>

              <template v-slot:body-cell-requiredByDate="props">
                <q-td :props="props">
                  {{ formatDate(props.row.requiredByDate) }}
                </q-td>
              </template>

              <template v-slot:body-cell-status="props">
                <q-td :props="props">
                  <q-chip size="sm" color="blue-1" text-color="blue-9">
                    {{ props.row.itemStatus || 'Pending' }}
                  </q-chip>
                  <div class="text-caption q-mt-xs" v-if="props.row.quotationsReceivedCount">
                    {{ props.row.quotationsReceivedCount }} quotations
                  </div>
                </q-td>
              </template>

              <template v-slot:no-data>
                <div class="full-width row flex-center text-grey q-gutter-sm">
                  <q-icon size="2em" name="shopping_cart" />
                  <span>No items found</span>
                </div>
              </template>
            </q-table>
          </q-card>
        </q-tab-panel>

        <!-- Vendors Tab -->
        <q-tab-panel name="vendors">
          <div class="row q-col-gutter-md">
            <div class="col-12" v-for="vendor in rfq.vendors || []" :key="vendor.recCode">
              <q-card flat bordered>
                <q-card-section>
                  <div class="row items-center justify-between">
                    <div class="col">
                      <div class="row items-center q-mb-sm">
                        <div class="text-h6">{{ vendor.vendorName }}</div>
                        <q-chip size="sm" color="blue-1" text-color="blue-9" class="q-ml-sm">
                          {{ vendor.vendorCode }}
                        </q-chip>
                        <q-chip
                          size="sm"
                          :color="getVendorStatusColor(vendor.vendorStatus)"
                          text-color="white"
                          class="q-ml-sm"
                        >
                          {{ vendor.vendorStatus || 'Invited' }}
                        </q-chip>
                      </div>

                      <div class="row q-col-gutter-md">
                        <div class="col-3">
                          <div class="text-caption text-grey-7">Contact Person</div>
                          <div class="text-body2">{{ vendor.vendorContactPerson || 'N/A' }}</div>
                        </div>
                        <div class="col-3">
                          <div class="text-caption text-grey-7">Email</div>
                          <div class="text-body2">{{ vendor.vendorEmail || 'N/A' }}</div>
                        </div>
                        <div class="col-3">
                          <div class="text-caption text-grey-7">Phone</div>
                          <div class="text-body2">{{ vendor.vendorPhone || 'N/A' }}</div>
                        </div>
                        <div class="col-3">
                          <div class="text-caption text-grey-7">Invitation Date</div>
                          <div class="text-body2">{{ formatDate(vendor.invitationDate) }}</div>
                        </div>
                      </div>

                      <div class="row q-col-gutter-md q-mt-sm" v-if="vendor.responseDate">
                        <div class="col-3">
                          <div class="text-caption text-grey-7">Response Date</div>
                          <div class="text-body2 text-weight-medium">{{ formatDateTime(vendor.responseDate) }}</div>
                        </div>
                        <div class="col-3" v-if="vendor.quotationSubmittedDate">
                          <div class="text-caption text-grey-7">Quotation Submitted</div>
                          <div class="text-body2 text-weight-medium">{{ formatDate(vendor.quotationSubmittedDate) }}</div>
                        </div>
                        <div class="col-3" v-if="vendor.quotationValidUntil">
                          <div class="text-caption text-grey-7">Valid Until</div>
                          <div class="text-body2">{{ formatDate(vendor.quotationValidUntil) }}</div>
                        </div>
                      </div>

                      <div class="q-mt-sm" v-if="vendor.responseNotes || vendor.declineReason">
                        <div class="text-caption text-grey-7">Notes</div>
                        <div class="text-body2">{{ vendor.responseNotes || vendor.declineReason }}</div>
                      </div>
                    </div>

                    <div class="col-auto">
                      <q-btn-dropdown
                        flat
                        dense
                        color="grey-7"
                        icon="more_vert"
                      >
                        <q-list dense>
                          <q-item clickable v-close-popup @click="sendReminder(vendor)">
                            <q-item-section avatar>
                              <q-icon name="notifications" size="xs" />
                            </q-item-section>
                            <q-item-section>Send Reminder</q-item-section>
                          </q-item>
                          <q-item clickable v-close-popup @click="recordCommunication(vendor)">
                            <q-item-section avatar>
                              <q-icon name="chat" size="xs" />
                            </q-item-section>
                            <q-item-section>Record Communication</q-item-section>
                          </q-item>
                          <q-item clickable v-close-popup @click="viewQuotation(vendor)">
                            <q-item-section avatar>
                              <q-icon name="description" size="xs" />
                            </q-item-section>
                            <q-item-section>View Quotation</q-item-section>
                          </q-item>
                        </q-list>
                      </q-btn-dropdown>
                    </div>
                  </div>
                </q-card-section>
              </q-card>
            </div>

            <div v-if="!rfq.vendors || rfq.vendors.length === 0" class="col-12">
              <q-card flat bordered>
                <q-card-section class="text-center text-grey q-pa-xl">
                  <q-icon name="groups" size="xl" />
                  <div class="q-mt-md">No vendors assigned to this RFQ</div>
                </q-card-section>
              </q-card>
            </div>
          </div>
        </q-tab-panel>

        <!-- Timeline Tab -->
        <q-tab-panel name="timeline">
          <q-card flat bordered>
            <q-card-section>
              <div class="text-h6 q-mb-md">RFQ Timeline</div>
              <q-timeline color="primary" v-if="timeline.length > 0">
                <q-timeline-entry
                  v-for="(event, index) in timeline"
                  :key="index"
                  :title="event.title"
                  :subtitle="formatDateTime(event.timestamp)"
                  :icon="event.icon"
                  :color="event.color"
                >
                  <div>{{ event.description }}</div>
                  <div class="text-caption text-grey-7" v-if="event.user">
                    By: {{ event.user }}
                  </div>
                </q-timeline-entry>
              </q-timeline>
              <div v-else class="text-center text-grey q-pa-xl">
                <q-icon name="schedule" size="xl" />
                <div class="q-mt-md">No timeline events recorded</div>
              </div>
            </q-card-section>
          </q-card>
        </q-tab-panel>

        <!-- Documents Tab -->
        <q-tab-panel name="documents">
          <q-card flat bordered>
            <q-card-section>
              <div class="row items-center justify-between q-mb-md">
                <div class="text-h6">Attachments ({{ rfq.attachments?.length || 0 }})</div>
                <q-btn
                  color="primary"
                  icon="upload"
                  label="Upload Document"
                  @click="uploadDocument"
                />
              </div>

              <q-list separator v-if="rfq.attachments && rfq.attachments.length > 0">
                <q-item v-for="doc in rfq.attachments" :key="doc.id">
                  <q-item-section avatar>
                    <q-icon :name="getDocumentIcon(doc.type)" size="md" />
                  </q-item-section>
                  <q-item-section>
                    <q-item-label>{{ doc.name }}</q-item-label>
                    <q-item-label caption>
                      {{ doc.size }} • Uploaded {{ formatDate(doc.uploadDate) }}
                    </q-item-label>
                  </q-item-section>
                  <q-item-section side>
                    <div class="row q-gutter-xs">
                      <q-btn flat dense icon="download" @click="downloadDocument(doc)" />
                      <q-btn flat dense icon="delete" color="red" @click="deleteDocument(doc)" />
                    </div>
                  </q-item-section>
                </q-item>
              </q-list>

              <div v-else class="text-center q-pa-lg text-grey-7">
                <q-icon name="attach_file" size="xl" />
                <div class="q-mt-sm">No documents attached</div>
              </div>
            </q-card-section>
          </q-card>
        </q-tab-panel>
      </q-tab-panels>
    </div>

    <!-- Error State -->
    <div v-else class="text-center q-pa-xl">
      <q-icon name="error_outline" size="xl" color="negative" />
      <div class="text-h6 q-mt-md">RFQ Not Found</div>
      <q-btn 
        color="primary" 
        label="Back to RFQs" 
        @click="$router.push({ name: 'rfqs-list' })"
        class="q-mt-md"
      />
    </div>
  </q-page>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useRFQsStore } from 'src/stores/rfqs'
import { showSuccess, showError, showConfirm } from 'src/utils/notification'
import { date } from 'quasar'

const route = useRoute()
const router = useRouter()
const rfqsStore = useRFQsStore()

// State
const loading = ref(true)
const itemsLoading = ref(false)
const rfq = ref(null)
const activeTab = ref('overview')

// Computed Properties
const isOverdue = computed(() => {
  if (!rfq.value?.quotationDueDate) return false
  const dueDate = new Date(rfq.value.quotationDueDate)
  const today = new Date()
  return dueDate < today
})

const timeline = computed(() => {
  if (!rfq.value) return []
  
  const events = [
    {
      title: 'RFQ Created',
      timestamp: rfq.value.insertDate,
      icon: 'add_circle',
      color: 'blue',
      description: 'RFQ was created' + (rfq.value.sourceIndentNumber ? ` from indent ${rfq.value.sourceIndentNumber}` : ''),
      user: rfq.value.insertUserName
    }
  ]

  if (rfq.value.sentDate) {
    events.push({
      title: 'Sent to Vendors',
      timestamp: rfq.value.sentDate,
      icon: 'send',
      color: 'purple',
      description: `RFQ sent to ${rfq.value.vendors?.length || 0} vendors`,
      user: rfq.value.insertUserName
    })
  }

  if (rfq.value.closingDate) {
    events.push({
      title: 'RFQ Closed',
      timestamp: rfq.value.closingDate,
      icon: 'done_all',
      color: 'green',
      description: 'RFQ was closed',
      user: rfq.value.updateUserName
    })
  }

  return events
})

// Table Columns
const itemColumns = [
  {
    name: 'itemName',
    label: 'Item',
    field: 'itemName',
    align: 'left',
    sortable: true
  },
  {
    name: 'specifications',
    label: 'Specifications',
    field: 'itemSpecifications',
    align: 'left'
  },
  {
    name: 'quantity',
    label: 'Quantity',
    field: 'requiredQuantity',
    align: 'center',
    sortable: true
  },
  {
    name: 'requiredByDate',
    label: 'Required By',
    field: 'requiredByDate',
    align: 'center',
    sortable: true
  },
  {
    name: 'status',
    label: 'Status',
    field: 'itemStatus',
    align: 'center'
  }
]

// Methods
const fetchRFQDetails = async () => {
  const rfqId = route.params.id
  if (!rfqId) {
    showError('RFQ ID is required')
    router.back()
    return
  }

  loading.value = true
  try {
    // Try to get from store first
    const existingRFQ = rfqsStore.rfqs.find(r => r.recCode === rfqId)
    
    if (existingRFQ) {
      rfq.value = { ...existingRFQ }
    } else {
      // Fetch from API if not in store
      const response = await rfqsStore.fetchRFQById(rfqId)
      if (response && response.success) {
        rfq.value = response.data
      } else {
        showError('Failed to load RFQ details')
        router.back()
        return
      }
    }

    // Set page title
    document.title = `${rfq.value.rfqNumber} - RFQ Details - Gorealla Developer`
  } catch (error) {
    console.error('Error fetching RFQ details:', error)
    showError('Failed to load RFQ details')
    router.back()
  } finally {
    loading.value = false
  }
}

// Status Color Methods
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

const getVendorStatusColor = (status) => {
  const colorMap = {
    'Invited': 'blue',
    'Responded': 'purple',
    'Quoted': 'green',
    'Declined': 'red',
    'Interested': 'orange'
  }
  return colorMap[status] || 'grey'
}

// Date Formatting
const formatDate = (dateString) => {
  if (!dateString) return 'N/A'
  try {
    return date.formatDate(dateString, 'DD MMM YYYY')
  } catch {
    return 'Invalid Date'
  }
}

const formatDateTime = (dateString) => {
  if (!dateString) return 'N/A'
  try {
    return date.formatDate(dateString, 'DD MMM YYYY HH:mm')
  } catch {
    return 'Invalid Date'
  }
}

// Calculation Methods
const calculateResponseRate = () => {
  if (!rfq.value?.vendors || rfq.value.vendors.length === 0) return 0

  const responded = rfq.value.vendors.filter(v =>
    v.vendorStatus === 'Quoted' ||
    v.vendorStatus === 'Declined' ||
    v.vendorStatus === 'Interested' ||
    v.vendorStatus === 'Responded'
  ).length

  return Math.round((responded / rfq.value.vendors.length) * 100)
}

const getRespondedVendorsCount = () => {
  if (!rfq.value?.vendors) return 0
  return rfq.value.vendors.filter(v =>
    v.vendorStatus === 'Quoted' ||
    v.vendorStatus === 'Declined' ||
    v.vendorStatus === 'Interested' ||
    v.vendorStatus === 'Responded'
  ).length
}

const getQuotedVendorsCount = () => {
  if (!rfq.value?.vendors) return 0
  return rfq.value.vendors.filter(v => v.vendorStatus === 'Quoted').length
}

const getDeclinedVendorsCount = () => {
  if (!rfq.value?.vendors) return 0
  return rfq.value.vendors.filter(v => v.vendorStatus === 'Declined').length
}

// Action Methods
const sendRFQ = async () => {
  const confirmed = await showConfirm(
    'Send RFQ to Vendors?',
    `This will send RFQ ${rfq.value.rfqNumber} to all selected vendors.`
  )

  if (confirmed) {
    try {
      const response = await rfqsStore.sendRFQToVendors(rfq.value.recCode)
      if (response && response.success) {
        showSuccess(`RFQ ${rfq.value.rfqNumber} sent to vendors successfully`)
        await fetchRFQDetails() // Refresh data
      } else {
        showError(response?.message || 'Failed to send RFQ')
      }
    } catch (error) {
      console.error('Error sending RFQ:', error)
      showError('Failed to send RFQ')
    }
  }
}

const editRFQ = () => {
  router.push({ name: 'edit-rfq', params: { id: rfq.value.recCode } })
}

const closeRFQ = async () => {
  const confirmed = await showConfirm(
    'Close RFQ?',
    `This will close RFQ ${rfq.value.rfqNumber}. This action cannot be undone.`
  )

  if (confirmed) {
    try {
      const response = await rfqsStore.closeRFQ(rfq.value.recCode)
      if (response && response.success) {
        showSuccess(`RFQ ${rfq.value.rfqNumber} closed successfully`)
        await fetchRFQDetails() // Refresh data
      } else {
        showError(response?.message || 'Failed to close RFQ')
      }
    } catch (error) {
      console.error('Error closing RFQ:', error)
      showError('Failed to close RFQ')
    }
  }
}

const cancelRFQ = async () => {
  const confirmed = await showConfirm(
    'Cancel RFQ?',
    `This will cancel RFQ ${rfq.value.rfqNumber}. This action cannot be undone.`,
    { inputRequired: true, inputLabel: 'Cancellation Reason' }
  )

  if (confirmed) {
    try {
      const response = await rfqsStore.cancelRFQ(rfq.value.recCode, confirmed)
      if (response && response.success) {
        showSuccess(`RFQ ${rfq.value.rfqNumber} cancelled successfully`)
        await fetchRFQDetails() // Refresh data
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
}

const shareRFQ = () => {
  showSuccess('Share functionality coming soon')
}

const viewIndent = (indentId) => {
  if (indentId) {
    router.push({ name: 'indentManagement', query: { selectedIndent: indentId } })
  }
}

const sendReminder = (vendor) => {
  showSuccess(`Reminder sent to ${vendor.vendorName}`)
}

const recordCommunication = (vendor) => {
  showSuccess(`Record communication with ${vendor.vendorName}`)
}

const viewQuotation = (vendor) => {
  showSuccess(`View quotation from ${vendor.vendorName}`)
}

const uploadDocument = () => {
  showSuccess('Upload document functionality coming soon')
}

const downloadDocument = (doc) => {
  showSuccess(`Downloading ${doc.name}`)
}

const deleteDocument = (doc) => {
  showSuccess(`Document ${doc.name} deleted`)
}

const getDocumentIcon = (type) => {
  const icons = {
    pdf: 'picture_as_pdf',
    dwg: 'architecture',
    doc: 'description',
    docx: 'description',
    xlsx: 'table_chart',
    xls: 'table_chart',
    image: 'image',
    jpg: 'image',
    png: 'image'
  }
  return icons[type] || 'attach_file'
}

// Lifecycle
onMounted(() => {
  fetchRFQDetails()
})
</script>

<style scoped>
.cursor-pointer {
  cursor: pointer;
}

.rfq-details {
  max-width: 100%;
}
</style>