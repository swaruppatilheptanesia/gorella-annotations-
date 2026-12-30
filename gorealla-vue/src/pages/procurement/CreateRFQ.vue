<template>
  <q-page class="q-pa-md">
    <div class="row q-col-gutter-md">
      <!-- Header -->
      <div class="col-12">
        <div class="text-h5 text-weight-bold">Create RFQ</div>
        <div class="text-caption text-grey-7">
          Create Request for Quotation from approved indent
        </div>
      </div>

      <!-- Stepper -->
      <div class="col-12">
        <q-card flat bordered>
          <q-stepper
            v-model="step"
            ref="stepper"
            color="primary"
            animated
            :header-nav="false"
            flat
          >
            <!-- Step 1: Select Indent -->
            <q-step
              :name="1"
              title="Select Indent"
              icon="description"
              :done="step > 1"
              :error="step > 1 && !selectedIndent"
            >
              <div class="q-pa-md">
                <div class="text-h6 q-mb-md">Select Approved Indent</div>

                <!-- Search -->
                <q-input
                  v-model="indentSearch"
                  outlined
                  dense
                  placeholder="Search by indent number, project name..."
                  class="q-mb-md"
                  @update:model-value="handleSearch"
                  @clear="handleClearSearch"
                  clearable
                >
                  <template v-slot:prepend>
                    <q-icon name="search" />
                  </template>
                </q-input>

                <!-- Loading State -->
                <div v-if="isLoading" class="text-center q-pa-lg">
                  <q-spinner size="lg" color="primary" />
                  <div class="q-mt-md text-caption">Loading indents...</div>
                </div>

                <!-- Search Results -->
                <div
                  v-else-if="indentSearch && searchResults.length > 0"
                  class="q-gutter-md"
                >
                  <div class="text-caption text-grey-7 q-mb-sm">
                    Found {{ searchResults.length }} indents for "{{
                      indentSearch
                    }}"
                  </div>

                  <q-card
                    v-for="indent in searchResults"
                    :key="indent.recCode"
                    flat
                    bordered
                    :class="
                      selectedIndent?.recCode === indent.recCode
                        ? 'bg-blue-1 border-primary'
                        : 'bg-grey-1'
                    "
                    class="cursor-pointer"
                    @click="selectIndent(indent)"
                  >
                    <q-card-section>
                      <!-- Status Chips -->
                      <div class="row items-center q-mb-sm">
                        <q-chip
                          :color="getApprovalStatusColor(indent.approvalStatus)"
                          text-color="white"
                          size="sm"
                          dense
                        >
                          {{ indent.approvalStatus }}
                        </q-chip>

                        <q-chip
                          v-if="indent.priority !== 'Normal'"
                          :color="getPriorityColor(indent.priority)"
                          text-color="white"
                          size="sm"
                          dense
                          class="q-ml-sm"
                        >
                          {{ indent.priority }}
                        </q-chip>

                        <q-chip
                          v-if="indent.isUrgent"
                          color="red"
                          text-color="white"
                          size="sm"
                          dense
                          class="q-ml-sm"
                        >
                          Urgent
                        </q-chip>

                        <q-space />

                        <!-- Selection Indicator -->
                        <q-icon
                          v-if="selectedIndent?.recCode === indent.recCode"
                          name="check_circle"
                          color="primary"
                          size="md"
                        />
                      </div>

                      <!-- Indent Number -->
                      <div class="text-h6 text-weight-bold q-mb-sm">
                        {{ indent.indentNumber }}
                      </div>
                      <div class="text-body1 text-weight-medium q-mb-sm">
                        {{ indent.indentTitle }}
                      </div>

                      <!-- Project Details -->
                      <div class="row q-col-gutter-md q-mb-sm">
                        <div class="col-6">
                          <div class="text-caption text-grey-7">Project</div>
                          <div class="text-body2 text-weight-medium">
                            {{ indent.projectNodeName }}
                          </div>
                        </div>
                        <div class="col-6">
                          <div class="text-caption text-grey-7">Location</div>
                          <div class="text-body2 text-weight-medium">
                            {{ indent.locationName }}
                          </div>
                        </div>
                        <div class="col-6">
                          <div class="text-caption text-grey-7">
                            Requested By
                          </div>
                          <div class="text-body2 text-weight-medium">
                            {{ indent.requestedByName }}
                          </div>
                        </div>
                        <div class="col-6">
                          <div class="text-caption text-grey-7">
                            Required By
                          </div>
                          <div class="text-body2 text-weight-medium">
                            {{ formatDate(indent.requiredByDate) }}
                          </div>
                        </div>
                      </div>

                      <!-- Footer -->
                      <div class="row items-center justify-between">
                        <div class="row items-center text-caption text-grey-7">
                          <q-icon
                            name="shopping_cart"
                            size="xs"
                            class="q-mr-xs"
                          />
                          {{ indent.totalItemsCount }} items in this indent
                        </div>

                        <!-- Indent Status -->
                        <q-badge
                          :color="getIndentStatusColor(indent.indentStatus)"
                          :label="indent.indentStatus"
                        />
                      </div>

                      <!-- Description -->
                      <div v-if="indent.indentDescription" class="q-mt-sm">
                        <div class="text-caption text-grey-7">Description</div>
                        <div class="text-body2">
                          {{ indent.indentDescription }}
                        </div>
                      </div>
                    </q-card-section>
                  </q-card>
                </div>

                <!-- No Search State -->
                <div v-else-if="!indentSearch" class="text-center q-pa-lg">
                  <q-icon name="search" size="xl" color="grey-5" />
                  <div class="q-mt-md text-h6 text-grey-7">
                    Search for Indents
                  </div>
                  <div class="q-mt-sm text-caption text-grey-6">
                    Enter indent number, project name, or description to search
                  </div>
                </div>

                <!-- No Results State -->
                <div v-else class="text-center q-pa-lg">
                  <q-icon name="search_off" size="xl" color="grey-5" />
                  <div class="q-mt-md text-h6 text-grey-7">
                    No indents found
                  </div>
                  <div class="q-mt-sm text-caption text-grey-6">
                    No results found for "{{ indentSearch }}". Try different
                    search terms.
                  </div>
                </div>

                <!-- Selected Indent Preview -->
                <div v-if="selectedIndent" class="q-mt-lg">
                  <q-card flat bordered class="bg-positive-1">
                    <q-card-section>
                      <div class="row items-center">
                        <q-icon
                          name="check_circle"
                          color="positive"
                          size="md"
                          class="q-mr-md"
                        />
                        <div class="col">
                          <div class="text-subtitle2 text-weight-bold">
                            {{ selectedIndent.indentNumber }}
                          </div>
                          <div class="text-caption">
                            {{ selectedIndent.indentTitle }}
                          </div>
                        </div>
                        <div class="col-auto">
                          <q-btn
                            flat
                            dense
                            icon="close"
                            color="grey"
                            @click="clearSelection"
                          />
                        </div>
                      </div>
                    </q-card-section>
                  </q-card>
                </div>
              </div>

              <q-stepper-navigation>
                <q-btn
                  @click="$router.back()"
                  flat
                  color="grey"
                  label="Cancel"
                />
                <q-btn
                  @click="goToSelectItems"
                  color="primary"
                  label="Next: Select Items"
                  :disable="!selectedIndent"
                  :loading="isLoadingItems"
                />
              </q-stepper-navigation>
            </q-step>

            <!-- Step 2: Select Items -->
            <q-step
              :name="2"
              title="Select Items"
              icon="shopping_cart"
              :done="step > 2"
              :error="step > 2 && selectedItemsCount === 0"
            >
              <div class="q-pa-md">
                <div class="row items-center justify-between q-mb-md">
                  <div class="text-h6">Select Items for RFQ</div>
                  <div class="text-body2">
                    <span class="text-grey-7">Selected:</span>
                    <span class="text-weight-bold text-primary q-ml-xs">
                      {{ selectedItemsCount }} of {{ indentItems.length }}
                    </span>
                  </div>
                </div>

                <!-- Selected Indent Info -->
                <q-card flat bordered class="bg-grey-2 q-mb-md">
                  <q-card-section class="q-py-sm">
                    <div class="row items-center">
                      <div class="col">
                        <div class="text-subtitle2">
                          {{ selectedIndent.indentNumber }}
                        </div>
                        <div class="text-caption text-grey-7">
                          {{ selectedIndent.indentTitle }}
                        </div>
                      </div>
                      <div class="col-auto">
                        <q-btn
                          flat
                          dense
                          icon="edit"
                          color="primary"
                          @click="step = 1"
                          label="Change Indent"
                        />
                      </div>
                    </div>
                  </q-card-section>
                </q-card>

                <!-- Select All -->
                <div class="q-mb-md" v-if="indentItems.length > 0">
                  <q-checkbox
                    v-model="selectAllItems"
                    label="Select All Items"
                    @update:model-value="toggleAllItems"
                    :indeterminate="isSomeItemsSelected"
                  />
                </div>

                <!-- Loading Items -->
                <div v-if="isLoadingItems" class="text-center q-pa-lg">
                  <q-spinner size="lg" color="primary" />
                  <div class="q-mt-md text-caption">Loading items...</div>
                </div>

                <!-- Items List -->
                <div v-else-if="indentItems.length > 0" class="q-gutter-md">
                  <q-card
                    v-for="item in indentItems"
                    :key="item.recCode"
                    flat
                    bordered
                    class="q-mb-md cursor-pointer"
                    :class="item.selected ? 'bg-blue-1 border-primary' : ''"
                    @click="toggleItemSelection(item.recCode)"
                  >
                    <q-card-section>
                      <!-- Item Header with Checkbox -->
                      <div class="row items-start q-mb-md">
                        <q-checkbox
                          v-model="item.selected"
                          @update:model-value="updateSelectAllState"
                          @click.stop
                          class="q-mr-md"
                        />
                        <div class="col">
                          <div class="text-h6 text-weight-medium q-mb-xs">
                            {{ item.itemName }}
                          </div>

                          <!-- Item Details Row -->
                          <div class="row q-col-gutter-lg q-mb-sm">
                            <div class="col-3">
                              <div class="text-caption text-grey-7">
                                Quantity
                              </div>
                              <div class="text-body1 text-weight-bold">
                                {{ item.requiredQuantity }} {{ item.unit }}
                              </div>
                            </div>
                            <div class="col-3">
                              <div class="text-caption text-grey-7">
                                Required By
                              </div>
                              <div class="text-body1 text-weight-medium">
                                {{ formatDate(item.requiredByDate) }}
                              </div>
                            </div>
                            <div class="col-6">
                              <div class="text-caption text-grey-7">Notes</div>
                              <div class="text-body1">
                                {{ item.itemNotes || "N/A" }}
                              </div>
                            </div>
                          </div>

                          <!-- Item Code and Category -->
                          <div class="row q-col-gutter-lg q-mb-sm">
                            <div class="col-3">
                              <div class="text-caption text-grey-7">
                                Item Code
                              </div>
                              <div class="text-body2 text-weight-medium">
                                {{ item.itemCode }}
                              </div>
                            </div>
                            <div class="col-3">
                              <div class="text-caption text-grey-7">
                                Category
                              </div>
                              <div class="text-body2">
                                {{ item.itemCategoryName || "N/A" }}
                              </div>
                            </div>
                            <div class="col-6">
                              <div class="text-caption text-grey-7">
                                Description
                              </div>
                              <div class="text-body2">
                                {{ item.itemDescription || "N/A" }}
                              </div>
                            </div>
                          </div>

                          <!-- Editable Quantity and Specifications - Only show for selected items -->
                          <div v-if="item.selected" class="q-mt-lg">
                            <div
                              class="text-subtitle2 text-weight-medium q-mb-sm"
                            >
                              RFQ Details
                            </div>
                            <div class="row q-col-gutter-md">
                              <div class="col-4">
                                <q-input
                                  v-model.number="item.rfqQuantity"
                                  outlined
                                  dense
                                  label="RFQ Quantity *"
                                  type="number"
                                  :placeholder="
                                    item.requiredQuantity.toString()
                                  "
                                  :hint="`Original: ${item.requiredQuantity}`"
                                  :rules="[
                                    (val) =>
                                      val > 0 ||
                                      'Quantity must be greater than 0',
                                  ]"
                                  @click.stop
                                />
                              </div>
                              <div class="col-8">
                                <q-input
                                  v-model="item.rfqSpecifications"
                                  outlined
                                  dense
                                  label="RFQ Specifications"
                                  :placeholder="
                                    item.itemDescription ||
                                    'Enter specifications for RFQ'
                                  "
                                  type="textarea"
                                  rows="2"
                                  @click.stop
                                />
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    </q-card-section>
                  </q-card>
                </div>

                <!-- No Items State -->
                <div v-else class="text-center q-pa-lg">
                  <q-icon name="inventory_2" size="xl" color="grey-5" />
                  <div class="q-mt-md text-h6 text-grey-7">No items found</div>
                  <div class="q-mt-sm text-caption text-grey-6">
                    This indent doesn't contain any items
                  </div>
                </div>

                <!-- Selection Summary -->
                <div v-if="selectedItemsCount > 0" class="q-mt-lg">
                  <q-card flat bordered class="bg-positive-1">
                    <q-card-section class="q-py-sm">
                      <div class="row items-center">
                        <q-icon
                          name="check_circle"
                          color="positive"
                          size="md"
                          class="q-mr-md"
                        />
                        <div class="col">
                          <div class="text-subtitle2 text-weight-bold">
                            {{ selectedItemsCount }} item{{
                              selectedItemsCount > 1 ? "s" : ""
                            }}
                            selected for RFQ
                          </div>
                          <div class="text-caption">
                            Total quantity: {{ totalSelectedQuantity }} units
                          </div>
                        </div>
                        <div class="col-auto">
                          <q-btn
                            flat
                            dense
                            icon="clear_all"
                            color="grey"
                            @click="deselectAllItems"
                            label="Clear All"
                          />
                        </div>
                      </div>
                    </q-card-section>
                  </q-card>
                </div>
              </div>

              <q-stepper-navigation>
                <q-btn flat @click="step = 1" color="grey" label="Back" />
                <q-btn
                  @click="validateItemsAndNext"
                  color="primary"
                  label="Next: Select Vendors"
                  :disable="selectedItemsCount === 0"
                />
              </q-stepper-navigation>
            </q-step>

            <!-- Step 3: Select Vendors -->
            <q-step
              :name="3"
              title="Select Vendors"
              icon="groups"
              :done="step > 3"
              :error="step > 3 && selectedVendorsCount === 0"
            >
              <div class="q-pa-md">
                <div class="row items-center justify-between q-mb-md">
                  <div class="text-h6">Select Vendors</div>
                  <div class="text-body2">
                    <span class="text-grey-7">Selected:</span>
                    <span class="text-weight-bold text-primary q-ml-xs">
                      {{ selectedVendorsCount }}
                    </span>
                  </div>
                </div>

                <!-- Search & Filters -->
                <div class="row q-col-gutter-md q-mb-md">
                  <div class="col-8">
                    <q-input
                      v-model="vendorSearch"
                      outlined
                      dense
                      placeholder="Search vendors by name, code..."
                      @update:model-value="handleVendorSearch"
                      clearable
                    >
                      <template v-slot:prepend>
                        <q-icon name="search" />
                      </template>
                    </q-input>
                  </div>
                  <div class="col-4">
                    <q-select
                      v-model="vendorCategoryFilter"
                      outlined
                      dense
                      label="Category"
                      :options="vendorCategories"
                      clearable
                      @update:model-value="handleVendorFilter"
                    />
                  </div>
                </div>

                <!-- Select All Vendors -->
                <div class="q-mb-md" v-if="filteredVendors.length > 0">
                  <q-checkbox
                    v-model="selectAllVendors"
                    label="Select All Vendors"
                    @update:model-value="toggleAllVendors"
                    :indeterminate="isSomeVendorsSelected"
                  />
                </div>

                <!-- Loading Vendors -->
                <div v-if="isLoadingVendors" class="text-center q-pa-lg">
                  <q-spinner size="lg" color="primary" />
                  <div class="q-mt-md text-caption">Loading vendors...</div>
                </div>

                <!-- Vendors List -->
                <div v-else-if="filteredVendors.length > 0" class="q-gutter-md">
                  <q-card
                    v-for="vendor in filteredVendors"
                    :key="vendor.recCode"
                    flat
                    bordered
                    :class="vendor.selected ? 'bg-blue-1 border-primary' : ''"
                    class="cursor-pointer"
                    @click="toggleVendorSelection(vendor.recCode)"
                  >
                    <q-card-section>
                      <div class="row items-start">
                        <q-checkbox
                          v-model="vendor.selected"
                          @update:model-value="updateSelectAllVendorsState"
                          @click.stop
                        />
                        <div class="col q-ml-md">
                          <div class="row items-center q-mb-xs">
                            <div class="text-subtitle1 text-weight-medium">
                              {{ vendor.companyName || vendor.vendorName }}
                            </div>
                            <q-chip
                              size="sm"
                              color="blue"
                              text-color="white"
                              class="q-ml-sm"
                            >
                              {{ vendor.vendorCode }}
                            </q-chip>
                            <q-space />
                            <q-rating
                              :model-value="
                                vendor.overallRating ||
                                vendor.performanceRating ||
                                0
                              "
                              size="sm"
                              color="amber"
                              readonly
                              :max="5"
                            />
                            <span class="text-body2 q-ml-xs">
                              {{
                                (
                                  vendor.overallRating ||
                                  vendor.performanceRating ||
                                  0
                                ).toFixed(1)
                              }}
                            </span>
                          </div>

                          <div class="row q-col-gutter-md q-mb-sm">
                            <div class="col-3">
                              <div class="text-caption text-grey-7">
                                Category
                              </div>
                              <div class="text-body2">
                                {{ vendor.vendorCategory || "N/A" }}
                              </div>
                            </div>
                            <div class="col-3">
                              <div class="text-caption text-grey-7">
                                Location
                              </div>
                              <div class="text-body2">
                                {{ vendor.city || "N/A" }}
                              </div>
                            </div>
                            <div class="col-3">
                              <div class="text-caption text-grey-7">
                                Contact
                              </div>
                              <div class="text-body2">
                                {{
                                  vendor.contactPerson ||
                                  vendor.contactPersonName ||
                                  "N/A"
                                }}
                              </div>
                            </div>
                            <div class="col-3">
                              <div class="text-caption text-grey-7">Status</div>
                              <q-chip
                                size="sm"
                                :color="
                                  getVendorStatusColor(vendor.vendorStatus)
                                "
                                text-color="white"
                              >
                                {{ vendor.vendorStatus || "N/A" }}
                              </q-chip>
                            </div>
                          </div>

                          <!-- Additional info -->
                          <div class="row q-col-gutter-md q-mb-sm">
                            <div class="col-4">
                              <div class="text-caption text-grey-7">Type</div>
                              <div class="text-body2">
                                {{ vendor.vendorType || "N/A" }}
                              </div>
                            </div>
                            <div class="col-4">
                              <div class="text-caption text-grey-7">Email</div>
                              <div class="text-body2 text-truncate">
                                {{
                                  vendor.contactEmail || vendor.email || "N/A"
                                }}
                              </div>
                            </div>
                            <div class="col-4">
                              <div class="text-caption text-grey-7">Phone</div>
                              <div class="text-body2">
                                {{ vendor.phone || "N/A" }}
                              </div>
                            </div>
                          </div>

                          <!-- Performance Metrics -->
                          <div
                            class="row q-col-gutter-md q-mb-sm"
                            v-if="vendor.completedTransactions"
                          >
                            <div class="col-3">
                              <div class="text-caption text-grey-7">
                                Transactions
                              </div>
                              <div class="text-body2">
                                {{ vendor.completedTransactions }}
                              </div>
                            </div>
                            <div class="col-3">
                              <div class="text-caption text-grey-7">
                                On-Time Rate
                              </div>
                              <div class="text-body2">
                                {{
                                  vendor.onTimeDeliveryRate
                                    ? vendor.onTimeDeliveryRate + "%"
                                    : "N/A"
                                }}
                              </div>
                            </div>
                            <div class="col-3">
                              <div class="text-caption text-grey-7">
                                Avg. Delivery
                              </div>
                              <div class="text-body2">
                                {{
                                  vendor.averageDeliveryTime
                                    ? vendor.averageDeliveryTime + " days"
                                    : "N/A"
                                }}
                              </div>
                            </div>
                            <div class="col-3">
                              <div class="text-caption text-grey-7">
                                Business Value
                              </div>
                              <div class="text-body2">
                                {{
                                  formatBusinessValue(
                                    vendor.totalTransactionValue
                                  )
                                }}
                              </div>
                            </div>
                          </div>

                          <!-- Additional fields for selected vendors -->
                          <div
                            v-if="vendor.selected"
                            class="q-mt-md row q-col-gutter-md"
                          >
                            <div class="col-6">
                              <q-input
                                v-model="vendor.expectedResponseDate"
                                outlined
                                dense
                                label="Expected Response Date"
                                type="date"
                                :rules="[
                                  (val) =>
                                    !val ||
                                    !isPastDate(val) ||
                                    'Response date cannot be in the past',
                                  (val) =>
                                    !val ||
                                    isAfterRFQDate(val) ||
                                    'Response date must be after RFQ date',
                                ]"
                                @click.stop
                              />
                            </div>
                            <div class="col-6">
                              <q-input
                                v-model="vendor.vendorSpecificNotes"
                                outlined
                                dense
                                label="Vendor Specific Notes"
                                @click.stop
                              />
                            </div>
                          </div>
                        </div>
                      </div>
                    </q-card-section>
                  </q-card>
                </div>

                <!-- No Vendors State -->
                <div v-else class="text-center q-pa-lg">
                  <q-icon name="group_off" size="xl" color="grey-5" />
                  <div class="q-mt-md text-h6 text-grey-7">
                    No vendors found
                  </div>
                  <div class="q-mt-sm text-caption text-grey-6">
                    No vendors match your search criteria
                  </div>
                </div>

                <!-- Load More Button -->
                <div
                  v-if="hasMoreVendors && !isLoadingVendors"
                  class="text-center q-mt-md"
                >
                  <q-btn
                    @click="loadMoreVendors"
                    color="primary"
                    outline
                    label="Load More Vendors"
                    :loading="isLoadingMoreVendors"
                  />
                </div>
              </div>

              <q-stepper-navigation>
                <q-btn flat @click="step = 2" color="grey" label="Back" />
                <q-btn
                  @click="validateVendorsAndNext"
                  color="primary"
                  label="Next: RFQ Details"
                  :disable="selectedVendorsCount === 0"
                />
              </q-stepper-navigation>
            </q-step>

            <!-- Step 4: RFQ Details -->
            <q-step
              :name="4"
              title="RFQ Details"
              icon="edit_note"
              :done="step > 4"
              :error="step > 4 && !isRFQDetailsValid"
            >
              <div class="q-pa-md">
                <div class="text-h6 q-mb-md">RFQ Details</div>

                <div class="row q-col-gutter-md">
                  <div class="col-6">
                    <q-input
                      v-model="rfqForm.rfqTitle"
                      outlined
                      label="RFQ Title *"
                      hint="Brief title for this RFQ"
                      :rules="[(val) => !!val || 'RFQ Title is required']"
                    />
                  </div>
                  <div class="col-6">
                    <q-select
                      v-model="rfqForm.rfqType"
                      outlined
                      label="RFQ Type *"
                      :options="['Material', 'Service', 'Both']"
                      :rules="[(val) => !!val || 'RFQ Type is required']"
                    />
                  </div>

                  <div class="col-12">
                    <q-input
                      v-model="rfqForm.rfqDescription"
                      outlined
                      type="textarea"
                      label="RFQ Description"
                      rows="3"
                    />
                  </div>

                  <div class="col-4">
                    <q-input
                      v-model="rfqForm.rfqDate"
                      outlined
                      label="RFQ Date *"
                      type="date"
                      :rules="[
                        (val) => !!val || 'RFQ Date is required',
                        (val) =>
                          !isPastDate(val) || 'RFQ Date cannot be in the past',
                      ]"
                      @update:model-value="validateRFQDates"
                    />
                  </div>
                  <div class="col-4">
                    <q-input
                      v-model="rfqForm.quotationDueDate"
                      outlined
                      label="Quotation Due Date *"
                      type="date"
                      :rules="[
                        (val) => !!val || 'Quotation Due Date is required',
                        (val) =>
                          !isPastDate(val) || 'Due date cannot be in the past',
                        (val) =>
                          isAfterRFQDate(val) ||
                          'Due date must be after RFQ date',
                      ]"
                      @update:model-value="validateRFQDates"
                    />
                  </div>
                  <div class="col-4">
                    <q-input
                      v-model.number="rfqForm.quotationValidityDays"
                      outlined
                      label="Validity Days"
                      type="number"
                      hint="Days quotation remains valid"
                      :rules="[
                        (val) =>
                          val > 0 || 'Validity days must be greater than 0',
                      ]"
                    />
                  </div>

                  <div class="col-6">
                    <q-input
                      v-model="rfqForm.requiredDeliveryDate"
                      outlined
                      label="Required Delivery Date"
                      type="date"
                      :rules="[
                        (val) =>
                          !val ||
                          !isPastDate(val) ||
                          'Delivery date cannot be in the past',
                        (val) =>
                          !val ||
                          isAfterDueDate(val) ||
                          'Delivery date must be after quotation due date',
                      ]"
                      @update:model-value="validateDeliveryDate"
                    />
                  </div>
                  <div class="col-6">
                    <q-input
                      v-model="rfqForm.deliveryTerms"
                      outlined
                      label="Delivery Terms"
                      placeholder="e.g., Ex-Works, FOB, CIF"
                    />
                  </div>

                  <div class="col-6">
                    <q-input
                      v-model="rfqForm.paymentTerms"
                      outlined
                      label="Payment Terms"
                      placeholder="e.g., 30 days, Net 45"
                    />
                  </div>
                  <div class="col-6">
                    <q-input
                      v-model="rfqForm.warrantyRequirements"
                      outlined
                      label="Warranty Requirements"
                    />
                  </div>

                  <div class="col-12">
                    <q-input
                      v-model="rfqForm.biddingInstructions"
                      outlined
                      type="textarea"
                      label="Bidding Instructions"
                      rows="2"
                    />
                  </div>

                  <div class="col-12">
                    <q-input
                      v-model="rfqForm.specialTermsAndConditions"
                      outlined
                      type="textarea"
                      label="Special Terms & Conditions"
                      rows="2"
                    />
                  </div>

                  <!-- Additional Fields for Database Schema -->
                  <div class="col-6">
                    <q-select
                      v-model="rfqForm.rfqCategory"
                      outlined
                      label="RFQ Category"
                      :options="rfqCategories"
                      hint="e.g., Civil, Electrical, Plumbing"
                    />
                  </div>
                  <div class="col-6">
                    <q-input
                      v-model.number="rfqForm.estimatedBudget"
                      outlined
                      label="Estimated Budget (₹)"
                      type="number"
                      step="0.01"
                      hint="Estimated total budget for this RFQ"
                      :rules="[
                        (val) =>
                          !val || val >= 0 || 'Budget cannot be negative',
                      ]"
                    >
                      <template v-slot:append>
                        <q-icon name="currency_rupee" />
                      </template>
                    </q-input>
                  </div>

                  <div class="col-12">
                    <q-input
                      v-model="rfqForm.qualityRequirements"
                      outlined
                      type="textarea"
                      label="Quality Requirements"
                      rows="2"
                      placeholder="Specify quality standards and certifications required"
                    />
                  </div>

                  <div class="col-12">
                    <q-input
                      v-model="rfqForm.complianceRequirements"
                      outlined
                      type="textarea"
                      label="Compliance Requirements"
                      rows="2"
                      placeholder="Specify regulatory and compliance requirements"
                    />
                  </div>
                </div>

                <!-- Date Validation Summary -->
                <q-card
                  v-if="dateValidationErrors.length > 0"
                  flat
                  bordered
                  class="bg-negative-1 q-mt-md"
                >
                  <q-card-section class="q-py-sm">
                    <div class="row items-center">
                      <q-icon name="warning" color="negative" class="q-mr-sm" />
                      <div class="text-caption text-negative">
                        Please fix the following date issues:
                      </div>
                    </div>
                    <div class="q-pl-lg q-pt-xs">
                      <div
                        v-for="error in dateValidationErrors"
                        :key="error"
                        class="text-caption text-negative"
                      >
                        • {{ error }}
                      </div>
                    </div>
                  </q-card-section>
                </q-card>
              </div>

              <q-stepper-navigation>
                <q-btn flat @click="step = 3" color="grey" label="Back" />
                <q-btn
                  @click="validateRFQDetails"
                  color="primary"
                  label="Next: Review"
                  :disable="!isRFQDetailsValid"
                />
              </q-stepper-navigation>
            </q-step>

            <!-- Step 5: Review & Send -->
            <q-step :name="5" title="Review & Send" icon="send">
              <div class="q-pa-md">
                <div class="text-h6 q-mb-md">Review RFQ</div>

                <!-- Validation Summary -->
                <q-card
                  v-if="validationSummary.length > 0"
                  flat
                  bordered
                  class="bg-warning-1 q-mb-md"
                >
                  <q-card-section>
                    <div class="row items-center q-mb-sm">
                      <q-icon name="info" color="warning" class="q-mr-sm" />
                      <div class="text-subtitle2 text-weight-medium">
                        Please review before creating RFQ
                      </div>
                    </div>
                    <div
                      v-for="item in validationSummary"
                      :key="item.field"
                      class="text-caption"
                    >
                      • {{ item.message }}
                    </div>
                  </q-card-section>
                </q-card>

                <!-- RFQ Summary -->
                <q-card flat bordered class="q-mb-md">
                  <q-card-section>
                    <div class="text-subtitle1 text-weight-medium q-mb-sm">
                      RFQ Information
                    </div>
                    <div class="row q-col-gutter-md">
                      <div class="col-6">
                        <div class="text-caption text-grey-7">Title</div>
                        <div class="text-body2">{{ rfqForm.rfqTitle }}</div>
                      </div>
                      <div class="col-6">
                        <div class="text-caption text-grey-7">Type</div>
                        <div class="text-body2">{{ rfqForm.rfqType }}</div>
                      </div>
                      <div class="col-6">
                        <div class="text-caption text-grey-7">Category</div>
                        <div class="text-body2">
                          {{ rfqForm.rfqCategory || "N/A" }}
                        </div>
                      </div>
                      <div class="col-6">
                        <div class="text-caption text-grey-7">RFQ Date</div>
                        <div class="text-body2">
                          {{ formatDate(rfqForm.rfqDate) }}
                        </div>
                      </div>
                      <div class="col-6">
                        <div class="text-caption text-grey-7">
                          Quotation Due
                        </div>
                        <div class="text-body2">
                          {{ formatDate(rfqForm.quotationDueDate) }}
                        </div>
                      </div>
                      <div class="col-6">
                        <div class="text-caption text-grey-7">
                          Validity Days
                        </div>
                        <div class="text-body2">
                          {{ rfqForm.quotationValidityDays }} days
                        </div>
                      </div>
                      <div class="col-6">
                        <div class="text-caption text-grey-7">
                          Delivery Date
                        </div>
                        <div class="text-body2">
                          {{
                            formatDate(rfqForm.requiredDeliveryDate) || "N/A"
                          }}
                        </div>
                      </div>
                      <div class="col-6">
                        <div class="text-caption text-grey-7">
                          Estimated Budget
                        </div>
                        <div class="text-body2">
                          {{
                            rfqForm.estimatedBudget
                              ? `₹${rfqForm.estimatedBudget.toLocaleString(
                                  "en-IN"
                                )}`
                              : "N/A"
                          }}
                        </div>
                      </div>
                      <div class="col-12">
                        <div class="text-caption text-grey-7">Description</div>
                        <div class="text-body2">
                          {{ rfqForm.rfqDescription || "N/A" }}
                        </div>
                      </div>
                    </div>
                  </q-card-section>
                </q-card>

                <!-- Commercial Terms -->
                <q-card flat bordered class="q-mb-md">
                  <q-card-section>
                    <div class="text-subtitle1 text-weight-medium q-mb-sm">
                      Commercial Terms
                    </div>
                    <div class="row q-col-gutter-md">
                      <div class="col-6">
                        <div class="text-caption text-grey-7">
                          Payment Terms
                        </div>
                        <div class="text-body2">
                          {{ rfqForm.paymentTerms || "N/A" }}
                        </div>
                      </div>
                      <div class="col-6">
                        <div class="text-caption text-grey-7">
                          Delivery Terms
                        </div>
                        <div class="text-body2">
                          {{ rfqForm.deliveryTerms || "N/A" }}
                        </div>
                      </div>
                      <div class="col-6">
                        <div class="text-caption text-grey-7">Warranty</div>
                        <div class="text-body2">
                          {{ rfqForm.warrantyRequirements || "N/A" }}
                        </div>
                      </div>
                      <div class="col-6">
                        <div class="text-caption text-grey-7">
                          Bidding Instructions
                        </div>
                        <div class="text-body2">
                          {{ rfqForm.biddingInstructions || "N/A" }}
                        </div>
                      </div>
                      <div class="col-12" v-if="rfqForm.qualityRequirements">
                        <div class="text-caption text-grey-7">
                          Quality Requirements
                        </div>
                        <div class="text-body2">
                          {{ rfqForm.qualityRequirements }}
                        </div>
                      </div>
                      <div class="col-12" v-if="rfqForm.complianceRequirements">
                        <div class="text-caption text-grey-7">
                          Compliance Requirements
                        </div>
                        <div class="text-body2">
                          {{ rfqForm.complianceRequirements }}
                        </div>
                      </div>
                      <div
                        class="col-12"
                        v-if="rfqForm.specialTermsAndConditions"
                      >
                        <div class="text-caption text-grey-7">
                          Special Terms & Conditions
                        </div>
                        <div class="text-body2">
                          {{ rfqForm.specialTermsAndConditions }}
                        </div>
                      </div>
                    </div>
                  </q-card-section>
                </q-card>

                <!-- Source Indent -->
                <q-card flat bordered class="q-mb-md">
                  <q-card-section>
                    <div class="text-subtitle1 text-weight-medium q-mb-sm">
                      Source Indent
                    </div>
                    <div class="row q-col-gutter-md">
                      <div class="col-6">
                        <div class="text-caption text-grey-7">
                          Indent Number
                        </div>
                        <div class="text-body2">
                          {{ selectedIndent.indentNumber }}
                        </div>
                      </div>
                      <div class="col-6">
                        <div class="text-caption text-grey-7">Project</div>
                        <div class="text-body2">
                          {{ selectedIndent.projectNodeName }}
                        </div>
                      </div>
                      <div class="col-6">
                        <div class="text-caption text-grey-7">Requested By</div>
                        <div class="text-body2">
                          {{ selectedIndent.requestedByName }}
                        </div>
                      </div>
                      <div class="col-6">
                        <div class="text-caption text-grey-7">Required By</div>
                        <div class="text-body2">
                          {{ formatDate(selectedIndent.requiredByDate) }}
                        </div>
                      </div>
                    </div>
                  </q-card-section>
                </q-card>

                <!-- Selected Items -->
                <q-card flat bordered class="q-mb-md">
                  <q-card-section>
                    <div class="text-subtitle1 text-weight-medium q-mb-sm">
                      Selected Items ({{ selectedItemsCount }})
                    </div>
                    <q-table
                      :rows="selectedItems"
                      :columns="itemColumns"
                      row-key="recCode"
                      flat
                      bordered
                      hide-pagination
                      :pagination="{ rowsPerPage: 0 }"
                    >
                      <template v-slot:body-cell-quantity="props">
                        <q-td :props="props">
                          {{
                            props.row.rfqQuantity || props.row.requiredQuantity
                          }}
                          {{ props.row.unit || "Units" }}
                        </q-td>
                      </template>
                      <template v-slot:body-cell-specifications="props">
                        <q-td :props="props">
                          {{
                            props.row.rfqSpecifications ||
                            props.row.itemDescription ||
                            "N/A"
                          }}
                        </q-td>
                      </template>
                    </q-table>
                  </q-card-section>
                </q-card>

                <!-- Selected Vendors -->
                <q-card flat bordered>
                  <q-card-section>
                    <div class="text-subtitle1 text-weight-medium q-mb-sm">
                      Selected Vendors ({{ selectedVendorsCount }})
                    </div>
                    <q-table
                      :rows="selectedVendors"
                      :columns="vendorColumns"
                      row-key="recCode"
                      flat
                      bordered
                      hide-pagination
                      :pagination="{ rowsPerPage: 0 }"
                    >
                      <template v-slot:body-cell-rating="props">
                        <q-td :props="props">
                          <div class="row items-center">
                            <q-rating
                              :model-value="
                                props.row.overallRating ||
                                props.row.performanceRating ||
                                0
                              "
                              size="sm"
                              color="amber"
                              readonly
                            />
                            <span class="q-ml-xs text-body2">
                              {{
                                (
                                  props.row.overallRating ||
                                  props.row.performanceRating ||
                                  0
                                ).toFixed(1)
                              }}
                            </span>
                          </div>
                        </q-td>
                      </template>
                      <template v-slot:body-cell-status="props">
                        <q-td :props="props">
                          <q-chip
                            size="sm"
                            :color="
                              getVendorStatusColor(props.row.vendorStatus)
                            "
                            text-color="white"
                          >
                            {{ props.row.vendorStatus || "N/A" }}
                          </q-chip>
                        </q-td>
                      </template>
                      <template v-slot:body-cell-expectedResponse="props">
                        <q-td :props="props">
                          {{
                            props.row.expectedResponseDate
                              ? formatDate(props.row.expectedResponseDate)
                              : "N/A"
                          }}
                        </q-td>
                      </template>
                    </q-table>
                  </q-card-section>
                </q-card>
              </div>

              <q-stepper-navigation>
                <q-btn flat @click="step = 4" color="grey" label="Back" />
                <q-btn
                  @click="createRFQ"
                  color="primary"
                  label="Create RFQ"
                  icon="send"
                  :loading="isSubmitting"
                  :disable="!isFormValid"
                />
              </q-stepper-navigation>
            </q-step>
          </q-stepper>
        </q-card>
      </div>
    </div>
  </q-page>
</template>

<script setup>
import { ref, computed, onMounted, watch } from "vue";
import { useRouter } from "vue-router";
import { useRFQsStore } from "src/stores/rfqs";
import { useIndentsStore } from "src/stores/indents";
import { useVendorsStore } from "src/stores/vendors";
import { showSuccess, showError, showWarning } from "src/utils/notification";

const router = useRouter();
const rfqsStore = useRFQsStore();
const indentsStore = useIndentsStore();
const vendorsStore = useVendorsStore();

// Stepper
const step = ref(1);
const stepper = ref(null);

// Search & Filters
const indentSearch = ref("");
const vendorSearch = ref("");
const vendorCategoryFilter = ref(null);

// Loading states
const isLoading = ref(false);
const isLoadingItems = ref(false);
const isLoadingVendors = ref(false);
const isLoadingMoreVendors = ref(false);
const isSubmitting = ref(false);

// Selected Indent
const selectedIndent = ref(null);

// Search Results
const searchResults = ref([]);

// Indent Items
const indentItems = ref([]);

// Vendors
const vendors = ref([]);
const vendorsPagination = ref({
  page: 0,
  size: 20,
  total: 0,
});

// RFQ Form with all database fields
const rfqForm = ref({
  // Basic Info
  rfqTitle: "",
  rfqType: "Material",
  rfqDescription: "",
  rfqCategory: "",

  // Timeline
  rfqDate: new Date().toISOString().split("T")[0],
  quotationDueDate: "",
  quotationValidityDays: 30,
  priceValidityPeriod: 30,

  // Delivery & Commercial
  requiredDeliveryDate: "",
  deliveryTerms: "",
  paymentTerms: "30 days from invoice",
  warrantyRequirements: "12 months from delivery",

  // Quality & Compliance
  qualityRequirements: "",
  complianceRequirements: "",
  testingRequirements: "",
  sampleRequirements: "",

  // Instructions
  biddingInstructions:
    "Please provide your best quotation including all taxes and delivery charges.",
  specialTermsAndConditions:
    "All materials must comply with relevant Indian Standards (IS codes).",

  // Financial
  estimatedBudget: null,
  currencyCode: "INR",

  // Source
  sourceType: "Indent",
});

// RFQ Categories
const rfqCategories = ref([
  "Civil",
  "Electrical",
  "Plumbing",
  "Mechanical",
  "Structural",
  "Architectural",
  "HVAC",
  "Fire Safety",
  "Landscaping",
  "Interior",
]);

// Date validation
const dateValidationErrors = ref([]);

// Selection States
const selectAllItems = ref(false);
const selectAllVendors = ref(false);

// Table Columns
const itemColumns = [
  {
    name: "itemName",
    required: true,
    label: "Item Name",
    align: "left",
    field: (row) => row.itemName,
    sortable: true,
  },
  {
    name: "itemCode",
    align: "left",
    label: "Item Code",
    field: (row) => row.itemCode,
    sortable: true,
  },
  {
    name: "quantity",
    align: "center",
    label: "Quantity",
    field: (row) => row.rfqQuantity || row.requiredQuantity,
    sortable: true,
  },
  {
    name: "unit",
    align: "center",
    label: "Unit",
    field: (row) => row.unit,
    sortable: true,
  },
  {
    name: "specifications",
    align: "left",
    label: "Specifications",
    field: (row) => row.rfqSpecifications || row.itemDescription,
  },
];

const vendorColumns = [
  {
    name: "vendorName",
    required: true,
    label: "Vendor Name",
    align: "left",
    field: (row) => row.companyName || row.vendorName,
    sortable: true,
  },
  {
    name: "vendorCode",
    align: "left",
    label: "Vendor Code",
    field: "vendorCode",
    sortable: true,
  },
  {
    name: "category",
    align: "left",
    label: "Category",
    field: "vendorCategory",
    sortable: true,
  },
  {
    name: "rating",
    align: "center",
    label: "Rating",
    field: (row) => row.overallRating || row.performanceRating || 0,
    sortable: true,
  },
  {
    name: "location",
    align: "left",
    label: "Location",
    field: "city",
    sortable: true,
  },
  {
    name: "status",
    align: "center",
    label: "Status",
    field: "vendorStatus",
    sortable: true,
  },
  {
    name: "expectedResponse",
    align: "center",
    label: "Expected Response",
    field: "expectedResponseDate",
  },
];

// Computed Properties
const selectedItemsCount = computed(() => {
  return indentItems.value.filter((item) => item.selected).length;
});

const selectedVendorsCount = computed(() => {
  return vendors.value.filter((vendor) => vendor.selected).length;
});

const selectedItems = computed(() => {
  return indentItems.value.filter((item) => item.selected);
});

const selectedVendors = computed(() => {
  return vendors.value.filter((vendor) => vendor.selected);
});

const totalSelectedQuantity = computed(() => {
  return selectedItems.value.reduce((total, item) => {
    return total + (item.rfqQuantity || item.requiredQuantity);
  }, 0);
});

const isSomeItemsSelected = computed(() => {
  return (
    selectedItemsCount.value > 0 &&
    selectedItemsCount.value < indentItems.value.length
  );
});

const isSomeVendorsSelected = computed(() => {
  return (
    selectedVendorsCount.value > 0 &&
    selectedVendorsCount.value < vendors.value.length
  );
});

const vendorCategories = computed(() => {
  const categories = [
    ...new Set(vendors.value.map((v) => v.vendorCategory).filter(Boolean)),
  ];
  return categories.map((category) => ({
    label: category,
    value: category,
  }));
});

const filteredVendors = computed(() => {
  let filtered = vendors.value;

  if (vendorSearch.value) {
    const search = vendorSearch.value.toLowerCase();
    filtered = filtered.filter(
      (v) =>
        (v.companyName && v.companyName.toLowerCase().includes(search)) ||
        (v.vendorName && v.vendorName.toLowerCase().includes(search)) ||
        (v.vendorCode && v.vendorCode.toLowerCase().includes(search)) ||
        (v.contactPerson && v.contactPerson.toLowerCase().includes(search)) ||
        (v.contactPersonName &&
          v.contactPersonName.toLowerCase().includes(search))
    );
  }

  if (vendorCategoryFilter.value) {
    filtered = filtered.filter(
      (v) => v.vendorCategory === vendorCategoryFilter.value.value
    );
  }

  return filtered;
});

const hasMoreVendors = computed(() => {
  return vendors.value.length < vendorsPagination.value.total;
});

const isRFQDetailsValid = computed(() => {
  return (
    rfqForm.value.rfqTitle &&
    rfqForm.value.rfqType &&
    rfqForm.value.rfqDate &&
    rfqForm.value.quotationDueDate &&
    dateValidationErrors.value.length === 0
  );
});

const isFormValid = computed(() => {
  return (
    isRFQDetailsValid.value &&
    selectedItemsCount.value > 0 &&
    selectedVendorsCount.value > 0 &&
    validationSummary.value.length === 0
  );
});

const validationSummary = computed(() => {
  const summary = [];

  // Date validations
  if (
    rfqForm.value.quotationDueDate &&
    isPastDate(rfqForm.value.quotationDueDate)
  ) {
    summary.push({
      field: "quotationDueDate",
      message: "Quotation due date is in the past",
    });
  }

  if (
    rfqForm.value.requiredDeliveryDate &&
    isPastDate(rfqForm.value.requiredDeliveryDate)
  ) {
    summary.push({
      field: "requiredDeliveryDate",
      message: "Delivery date is in the past",
    });
  }

  if (
    rfqForm.value.quotationDueDate &&
    rfqForm.value.rfqDate &&
    !isAfterRFQDate(rfqForm.value.quotationDueDate)
  ) {
    summary.push({
      field: "quotationDueDate",
      message: "Due date should be after RFQ date",
    });
  }

  if (
    rfqForm.value.requiredDeliveryDate &&
    rfqForm.value.quotationDueDate &&
    !isAfterDueDate(rfqForm.value.requiredDeliveryDate)
  ) {
    summary.push({
      field: "requiredDeliveryDate",
      message: "Delivery date should be after quotation due date",
    });
  }

  // Check vendor response dates
  selectedVendors.value.forEach((vendor) => {
    if (
      vendor.expectedResponseDate &&
      isPastDate(vendor.expectedResponseDate)
    ) {
      summary.push({
        field: "vendorResponse",
        message: `Expected response date for ${
          vendor.companyName || vendor.vendorName
        } is in the past`,
      });
    }
  });

  return summary;
});

// Step Navigation Validation
const canNavigateToStep = (targetStep) => {
  const currentStep = step.value;

  // Allow going back to any previous step
  if (targetStep < currentStep) {
    return true;
  }

  // Check conditions for each step
  switch (targetStep) {
    case 2: // Select Items
      return !!selectedIndent.value;

    case 3: // Select Vendors
      return selectedItemsCount.value > 0;

    case 4: // RFQ Details
      return selectedVendorsCount.value > 0;

    case 5: // Review & Send
      return (
        isRFQDetailsValid.value &&
        selectedItemsCount.value > 0 &&
        selectedVendorsCount.value > 0
      );

    default:
      return false;
  }
};

// Custom step navigation handler
const navigateToStep = (targetStep) => {
  if (canNavigateToStep(targetStep)) {
    step.value = targetStep;

    // Load data when navigating to specific steps
    if (
      targetStep === 2 &&
      selectedIndent.value &&
      indentItems.value.length === 0
    ) {
      loadIndentItems();
    } else if (targetStep === 3 && vendors.value.length === 0) {
      loadVendors();
    }
  } else {
    showWarning(
      "Please complete the current step before proceeding to the next one."
    );
  }
};

// Methods
const handleSearch = async () => {
  if (!indentSearch.value || !indentSearch.value.trim()) {
    searchResults.value = [];
    return;
  }

  isLoading.value = true;
  try {
    const response = await indentsStore.searchIndents(indentSearch.value, {
      page: 0,
      size: 20,
      approvalStatus: "Approved",
    });

    if (response.success) {
      searchResults.value = response.data.content || response.data;
    } else {
      searchResults.value = [];
      showError("Search failed");
    }
  } catch (error) {
    console.error("Error searching indents:", error);
    searchResults.value = [];
    showError("Search failed");
  } finally {
    isLoading.value = false;
  }
};

const handleClearSearch = () => {
  searchResults.value = [];
  selectedIndent.value = null;
  indentSearch.value = "";
};

const clearSelection = () => {
  selectedIndent.value = null;
  indentItems.value = [];
};

const selectIndent = (indent) => {
  selectedIndent.value = indent;
};

const goToSelectItems = async () => {
  if (!selectedIndent.value) {
    showError("Please select an indent first");
    return;
  }

  navigateToStep(2);
};

const loadIndentItems = async () => {
  if (!selectedIndent.value) return;

  isLoadingItems.value = true;
  try {
    const response = await indentsStore.fetchIndentItems(
      selectedIndent.value.recCode
    );

    if (response && response.length > 0) {
      indentItems.value = response.map((item) => ({
        ...item,
        selected: true,
        rfqQuantity: item.requiredQuantity || 0,
        rfqSpecifications: item.itemDescription || "",
        technicalSpecifications: "",
        qualityRequirements: "",
        isTestingRequired: item.isTestingRequired || false,
        testingDetails: "",
        isSampleRequired: item.isSampleRequired || false,
        sampleQuantity: null,
        sampleDeadline: null,
        estimatedRate: null,
        maxBudgetRate: null,
        brandPreference: "",
        gradeRequirement: "",
        isAlternativeAllowed: true,
        partialDeliveryAllowed: true,
        deliveryInstructions: "",
        // Map database fields
        recCode: item.recCode,
        indentId: item.indentId,
        lineNumber: item.lineNumber,
        itemMasterId: item.itemMasterId,
        itemName: item.itemName,
        itemCode: item.itemCode,
        itemDescription: item.itemDescription,
        requiredQuantity: item.requiredQuantity,
        unit: item.unit,
        requiredByDate: item.requiredByDate,
        itemNotes: item.itemNotes,
        itemCategory: item.itemCategory,
        itemCategoryName: item.itemCategoryName,
      }));

      updateSelectAllState();
      showSuccess(`Loaded ${indentItems.value.length} items from indent`);
    } else {
      showError("No items found in this indent");
      indentItems.value = [];
    }

    // Auto-populate RFQ form
    if (!rfqForm.value.rfqTitle && selectedIndent.value.indentNumber) {
      rfqForm.value.rfqTitle = `RFQ for ${selectedIndent.value.indentNumber} - ${selectedIndent.value.indentTitle}`;
    }

    if (!rfqForm.value.quotationDueDate) {
      const dueDate = new Date();
      dueDate.setDate(dueDate.getDate() + 7);
      rfqForm.value.quotationDueDate = dueDate.toISOString().split("T")[0];
    }

    if (!rfqForm.value.requiredDeliveryDate) {
      const deliveryDate = new Date();
      deliveryDate.setDate(deliveryDate.getDate() + 14);
      rfqForm.value.requiredDeliveryDate = deliveryDate
        .toISOString()
        .split("T")[0];
    }
  } catch (error) {
    console.error("Error loading indent items:", error);
    showError("Failed to load indent items");
    indentItems.value = [];
  } finally {
    isLoadingItems.value = false;
  }
};

// Item Selection Methods
const toggleItemSelection = (itemId) => {
  const item = indentItems.value.find((i) => i.recCode === itemId);
  if (item) {
    item.selected = !item.selected;
    updateSelectAllState();
  }
};

const toggleAllItems = (value) => {
  indentItems.value.forEach((item) => {
    item.selected = value;
  });
  updateSelectAllState();
};

const deselectAllItems = () => {
  indentItems.value.forEach((item) => {
    item.selected = false;
  });
  updateSelectAllState();
};

const updateSelectAllState = () => {
  const selectedCount = indentItems.value.filter(
    (item) => item.selected
  ).length;
  selectAllItems.value =
    selectedCount === indentItems.value.length && indentItems.value.length > 0;
};

// Vendor Methods
const loadVendors = async () => {
  isLoadingVendors.value = true;
  try {
    const response = await vendorsStore.fetchVendors("Approved", {
      page: vendorsPagination.value.page,
      size: vendorsPagination.value.size,
    });

    if (response && response.success) {
      const newVendors = response.data.content || response.data;

      // Transform vendor data for our component
      const transformedVendors = newVendors.map((vendor) => ({
        ...vendor,
        selected: false,
        expectedResponseDate: "",
        vendorSpecificNotes: "",
        // Map fields to ensure compatibility
        vendorName: vendor.companyName || vendor.vendorName,
        contactPerson: vendor.contactPerson || vendor.contactPersonName,
        performanceRating:
          vendor.overallRating || vendor.performanceRating || 0,
        // Ensure required fields
        vendorStatus: vendor.vendorStatus || "Active",
        vendorCategory: vendor.vendorCategory || "General",
      }));

      if (vendorsPagination.value.page === 0) {
        vendors.value = transformedVendors;
      } else {
        vendors.value = [...vendors.value, ...transformedVendors];
      }

      vendorsPagination.value.total =
        response.data.totalElements || newVendors.length;

      showSuccess(`Loaded ${transformedVendors.length} vendors`);
    } else {
      showError("Failed to load vendors");
    }
  } catch (error) {
    console.error("Error loading vendors:", error);
    showError("Failed to load vendors");
  } finally {
    isLoadingVendors.value = false;
    isLoadingMoreVendors.value = false;
  }
};

const handleVendorSearch = async () => {
  vendorsPagination.value.page = 0;
  await loadVendors();
};

const handleVendorFilter = async () => {
  vendorsPagination.value.page = 0;
  await loadVendors();
};

const loadMoreVendors = async () => {
  isLoadingMoreVendors.value = true;
  vendorsPagination.value.page += 1;
  await loadVendors();
};

// Vendor Selection Methods
const toggleVendorSelection = (vendorId) => {
  const vendor = vendors.value.find((v) => v.recCode === vendorId);
  if (vendor) {
    vendor.selected = !vendor.selected;
    updateSelectAllVendorsState();
  }
};

const toggleAllVendors = (value) => {
  vendors.value.forEach((vendor) => {
    vendor.selected = value;
  });
  updateSelectAllVendorsState();
};

const updateSelectAllVendorsState = () => {
  const selectedCount = vendors.value.filter(
    (vendor) => vendor.selected
  ).length;
  selectAllVendors.value =
    selectedCount === vendors.value.length && vendors.value.length > 0;
};

const validateItemsAndNext = () => {
  if (selectedItemsCount.value === 0) {
    showError("Please select at least one item");
    return;
  }

  const invalidItems = indentItems.value.filter(
    (item) => item.selected && (!item.rfqQuantity || item.rfqQuantity <= 0)
  );

  if (invalidItems.length > 0) {
    showError("Please enter valid RFQ quantities for all selected items");
    return;
  }

  navigateToStep(3);
};

const validateVendorsAndNext = () => {
  if (selectedVendorsCount.value === 0) {
    showError("Please select at least one vendor");
    return;
  }

  navigateToStep(4);
};

// Date Validation Methods
const isPastDate = (dateString) => {
  if (!dateString) return false;
  const date = new Date(dateString);
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return date < today;
};

const isAfterRFQDate = (dateString) => {
  if (!dateString || !rfqForm.value.rfqDate) return true;
  const date = new Date(dateString);
  const rfqDate = new Date(rfqForm.value.rfqDate);
  return date >= rfqDate;
};

const isAfterDueDate = (dateString) => {
  if (!dateString || !rfqForm.value.quotationDueDate) return true;
  const date = new Date(dateString);
  const dueDate = new Date(rfqForm.value.quotationDueDate);
  return date >= dueDate;
};

const validateRFQDates = () => {
  dateValidationErrors.value = [];

  if (rfqForm.value.rfqDate && isPastDate(rfqForm.value.rfqDate)) {
    dateValidationErrors.value.push("RFQ Date cannot be in the past");
  }

  if (rfqForm.value.quotationDueDate) {
    if (isPastDate(rfqForm.value.quotationDueDate)) {
      dateValidationErrors.value.push(
        "Quotation Due Date cannot be in the past"
      );
    }
    if (
      rfqForm.value.rfqDate &&
      !isAfterRFQDate(rfqForm.value.quotationDueDate)
    ) {
      dateValidationErrors.value.push(
        "Quotation Due Date must be after RFQ Date"
      );
    }
  }
};

const validateDeliveryDate = () => {
  if (rfqForm.value.requiredDeliveryDate) {
    if (isPastDate(rfqForm.value.requiredDeliveryDate)) {
      if (
        !dateValidationErrors.value.includes(
          "Delivery Date cannot be in the past"
        )
      ) {
        dateValidationErrors.value.push("Delivery Date cannot be in the past");
      }
    }
    if (
      rfqForm.value.quotationDueDate &&
      !isAfterDueDate(rfqForm.value.requiredDeliveryDate)
    ) {
      if (
        !dateValidationErrors.value.includes(
          "Delivery Date must be after Quotation Due Date"
        )
      ) {
        dateValidationErrors.value.push(
          "Delivery Date must be after Quotation Due Date"
        );
      }
    }
  }
};

const validateRFQDetails = () => {
  validateRFQDates();
  validateDeliveryDate();

  if (dateValidationErrors.value.length > 0) {
    showWarning("Please fix the date validation errors before proceeding");
    return;
  }

  if (!rfqForm.value.rfqTitle) {
    showError("RFQ Title is required");
    return;
  }

  if (!rfqForm.value.rfqType) {
    showError("RFQ Type is required");
    return;
  }

  if (!rfqForm.value.quotationDueDate) {
    showError("Quotation Due Date is required");
    return;
  }

  navigateToStep(5);
};

// Enhanced createRFQ method with API integration
const createRFQ = async () => {
  if (!isFormValid.value) {
    showError("Please complete all required fields and fix validation errors");
    return;
  }

  isSubmitting.value = true;

  try {
    // Prepare RFQ data according to API schema
    const rfqData = {
      // Basic Information
      rfqTitle: rfqForm.value.rfqTitle,
      rfqDescription: rfqForm.value.rfqDescription || "",
      rfqType: rfqForm.value.rfqType,
      rfqCategory: rfqForm.value.rfqCategory,

      // Source Information
      sourceType: "Indent",
      sourceIndentId: selectedIndent.value.recCode,
      projectNodeId: selectedIndent.value.projectNodeId,
      locationId: selectedIndent.value.locationId,

      // Timeline
      rfqDate: rfqForm.value.rfqDate,
      quotationDueDate: rfqForm.value.quotationDueDate,
      quotationValidityDays: rfqForm.value.quotationValidityDays || 30,
      priceValidityPeriod: rfqForm.value.priceValidityPeriod || 30,

      // Delivery Requirements
      requiredDeliveryDate: rfqForm.value.requiredDeliveryDate || null,
      deliveryTerms: rfqForm.value.deliveryTerms || "",
      paymentTerms: rfqForm.value.paymentTerms || "",

      // Quality and Compliance
      qualityRequirements: rfqForm.value.qualityRequirements || "",
      complianceRequirements: rfqForm.value.complianceRequirements || "",
      testingRequirements: rfqForm.value.testingRequirements || "",
      sampleRequirements: rfqForm.value.sampleRequirements || "",
      warrantyRequirements: rfqForm.value.warrantyRequirements || "",

      // Commercial Terms
      estimatedBudget: rfqForm.value.estimatedBudget || 0,
      currencyCode: "INR",

      // Special Instructions
      biddingInstructions: rfqForm.value.biddingInstructions || "",
      specialTermsAndConditions: rfqForm.value.specialTermsAndConditions || "",

      // Status
      rfqStatus: "Draft",
      approvalStatus: "Approved",
      requiresApproval: true,

      // Device and IP info
      deviceId: "web-" + Date.now(),
      ipAddress: "0.0.0.0",

      // Items and Vendors
      indentItemIds: selectedItems.value.map((item) => item.recCode),
      vendors: selectedVendors.value.map((vendor) => ({
        vendorId: vendor.recCode,
        invitationMethod: "Email",
        vendorStatus: "Invited",
        expectedResponseDate:
          vendor.expectedResponseDate || rfqForm.value.quotationDueDate,
        vendorNotes: vendor.vendorSpecificNotes || "",
      })),
    };

    console.log("Submitting RFQ data:", JSON.stringify(rfqData, null, 2));

    // Validate critical fields
    if (!rfqData.sourceIndentId) {
      showError("Source indent ID is required");
      return;
    }

    if (rfqData.indentItemIds.length === 0) {
      showError("Please select at least one item");
      return;
    }

    if (rfqData.vendors.length === 0) {
      showError("Please select at least one vendor");
      return;
    }

    // Call API through store with better error handling
    const response = await rfqsStore.createRFQ(rfqData);

    if (response && response.success) {
      showSuccess("RFQ created successfully!");
      router.push({ name: "rfqs-list" });
    } else {
      // Enhanced error handling
      const errorMessage = response?.message || "Failed to create RFQ";
      const errorDetails = response?.data || response?.errors;

      console.error("API Error Details:", errorDetails);

      if (errorDetails) {
        // Handle field-specific errors
        const fieldErrors = Object.entries(errorDetails)
          .map(([field, error]) => `${field}: ${error}`)
          .join(", ");

        showError(`Validation errors: ${fieldErrors}`);
      } else {
        showError(errorMessage);
      }
    }
  } catch (error) {
    console.error("Error creating RFQ:", error);

    // Network or server errors
    if (error.response) {
      // The request was made and the server responded with a status code
      // that falls out of the range of 2xx
      console.error("Error response:", error.response.data);
      showError(
        `Server error: ${error.response.status} - ${
          error.response.data?.message || "Unknown error"
        }`
      );
    } else if (error.request) {
      // The request was made but no response was received
      console.error("No response received:", error.request);
      showError("No response from server. Please check your connection.");
    } else {
      // Something happened in setting up the request that triggered an Error
      showError("Request setup error: " + error.message);
    }
  } finally {
    isSubmitting.value = false;
  }
};

// Utility methods
const getIndentStatusColor = (status) => {
  const colorMap = {
    Draft: "grey",
    Submitted: "blue",
    Processing: "orange",
    Completed: "green",
    Cancelled: "red",
  };
  return colorMap[status] || "grey";
};

const getApprovalStatusColor = (status) => {
  const colorMap = {
    Pending: "orange",
    Approved: "green",
    Rejected: "red",
    InProgress: "blue",
  };
  return colorMap[status] || "grey";
};

const getPriorityColor = (priority) => {
  const colorMap = {
    Urgent: "red",
    High: "orange",
    Normal: "blue",
    Low: "grey",
  };
  return colorMap[priority] || "grey";
};

const getVendorStatusColor = (status) => {
  const colors = {
    Active: "green",
    Inactive: "grey",
    Suspended: "orange",
    Blacklisted: "red",
    ACTIVE: "green",
    INACTIVE: "grey",
    SUSPENDED: "orange",
    BLACKLISTED: "red",
  };
  return colors[status] || "grey";
};

const formatDate = (date) => {
  if (!date) return "N/A";
  return new Date(date).toLocaleDateString("en-IN");
};

const formatBusinessValue = (value) => {
  if (!value) return "N/A";

  const numValue = parseFloat(value);
  if (numValue >= 10000000) {
    return `₹${(numValue / 10000000).toFixed(1)}Cr`;
  } else if (numValue >= 100000) {
    return `₹${(numValue / 100000).toFixed(1)}L`;
  } else {
    return `₹${numValue.toLocaleString("en-IN")}`;
  }
};

// Lifecycle
onMounted(() => {
  const today = new Date();
  rfqForm.value.rfqDate = today.toISOString().split("T")[0];

  const dueDate = new Date();
  dueDate.setDate(dueDate.getDate() + 7);
  rfqForm.value.quotationDueDate = dueDate.toISOString().split("T")[0];

  // Set delivery date to 2 weeks from today
  const deliveryDate = new Date();
  deliveryDate.setDate(deliveryDate.getDate() + 14);
  rfqForm.value.requiredDeliveryDate = deliveryDate.toISOString().split("T")[0];
});

// Watch for form changes to update validations
watch(
  () => rfqForm.value,
  () => {
    validateRFQDates();
  },
  { deep: true }
);

// Watch for step changes to load vendors when needed
watch(
  () => step.value,
  (newStep) => {
    if (newStep === 3 && vendors.value.length === 0) {
      loadVendors();
    }
  }
);
</script>

<style scoped>
.border-primary {
  border: 2px solid var(--q-primary) !important;
}

.q-stepper__step-inner {
  padding: 0;
}

.q-card--bordered {
  border: 1px solid rgba(0, 0, 0, 0.12);
}

.q-card--bordered.border-primary {
  border: 2px solid var(--q-primary) !important;
}

.bg-grey-1 {
  background-color: #f5f5f5;
}

.bg-positive-1 {
  background-color: rgba(76, 175, 80, 0.1);
}

.bg-blue-1 {
  background-color: #e3f2fd;
}

.bg-negative-1 {
  background-color: rgba(244, 67, 54, 0.1);
}

.bg-warning-1 {
  background-color: rgba(255, 193, 7, 0.1);
}

.cursor-pointer {
  cursor: pointer;
}

.cursor-pointer:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.text-truncate {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
