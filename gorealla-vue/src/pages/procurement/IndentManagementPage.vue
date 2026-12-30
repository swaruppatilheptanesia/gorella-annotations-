<template>
  <q-page class="indent-management">
    <div class="page-container">
      <!-- Header -->
      <div class="page-header">
        <div class="header-content">
          <div class="header-info">
            <h4 class="page-title">Indent Management</h4>
            <p class="page-subtitle">
              Manage project material indents and requests
            </p>
          </div>
          <div class="header-actions">
            <q-btn
              icon="add"
              label="Create Indent"
              color="primary"
              @click="openCreateDialog"
              class="create-btn"
            />
            <q-btn
              icon="refresh"
              label="Refresh"
              outline
              color="primary"
              @click="loadIndents"
              :loading="isLoading"
              class="refresh-btn"
            />
          </div>
        </div>
      </div>

      <!-- Search Box -->
      <q-card flat class="search-card">
        <q-card-section>
          <q-input
            v-model="searchTerm"
            placeholder="Search indents by number, title, remarks..."
            filled
            dense
            debounce="500"
            @update:model-value="loadIndents"
          >
            <template v-slot:prepend>
              <q-icon name="search" />
            </template>
          </q-input>
        </q-card-section>
      </q-card>

      <!-- Indents Table -->
      <q-card flat class="table-card">
        <q-table
          :rows="indents"
          :columns="columns"
          :loading="isLoading"
          :pagination="pagination"
          row-key="recCode"
          flat
          @request="onTableRequest"
          class="indents-table"
        >
          <!-- Indent Number & Date -->
          <template v-slot:body-cell-indentNumber="props">
            <q-td :props="props">
              <div class="indent-info">
                <div class="indent-number">{{ props.row.indentNumber }}</div>
                <div class="indent-date">
                  {{ formatDate(props.row.requestedDate) }}
                </div>
              </div>
            </q-td>
          </template>

          <!-- Location -->
          <template v-slot:body-cell-location="props">
            <q-td :props="props">
              <div class="location-info">
                <q-icon name="location_on" size="xs" class="location-icon" />
                <span>{{ props.row.locationName || "-" }}</span>
              </div>
            </q-td>
          </template>

          <!-- Created By -->
          <template v-slot:body-cell-createdBy="props">
            <q-td :props="props">
              <div class="created-by">
                {{
                  props.row.createdByName || props.row.requestedByName || "-"
                }}
              </div>
            </q-td>
          </template>

          <!-- Items Count -->
          <template v-slot:body-cell-itemsCount="props">
            <q-td :props="props">
              <div class="items-count">
                <q-badge color="primary" rounded>
                  {{ props.row.totalItemsCount || 0 }} items
                </q-badge>
              </div>
            </q-td>
          </template>

          <!-- Status -->
          <template v-slot:body-cell-approvalStatus="props">
            <q-td :props="props">
              <q-chip
                :color="getStatusColor(props.row.approvalStatus)"
                text-color="white"
                size="sm"
                dense
                class="status-chip"
              >
                {{ props.row.approvalStatus }}
              </q-chip>
            </q-td>
          </template>

          <!-- Actions -->
          <template v-slot:body-cell-actions="props">
            <q-td :props="props">
              <div class="action-buttons-row">
                <q-btn
                  icon="edit"
                  size="sm"
                  flat
                  round
                  dense
                  color="primary"
                  @click="editIndent(props.row)"
                >
                  <q-tooltip>Edit Indent</q-tooltip>
                </q-btn>
                <q-btn
                  icon="visibility"
                  size="sm"
                  flat
                  round
                  dense
                  color="info"
                  @click="showIndentDetails(props.row)"
                >
                  <q-tooltip>View Details</q-tooltip>
                </q-btn>
              </div>
            </q-td>
          </template>

          <!-- Table Footer - Improved Version -->
          <template v-slot:bottom>
            <div class="row items-center full-width q-pa-md table-footer">
              <div class="col">
                <div class="text-caption text-grey-6 footer-info">
                  Showing
                  {{ (pagination.page - 1) * pagination.rowsPerPage + 1 }} to
                  {{
                    Math.min(
                      pagination.page * pagination.rowsPerPage,
                      pagination.rowsNumber
                    )
                  }}
                  of {{ pagination.rowsNumber }} indents
                </div>
              </div>
              <div class="col-auto">
                <div class="row items-center q-gutter-md footer-controls">
                  <q-pagination
                    v-model="pagination.page"
                    :max="
                      Math.ceil(pagination.rowsNumber / pagination.rowsPerPage)
                    "
                    :max-pages="6"
                    direction-links
                    flat
                    color="grey-7"
                    active-color="primary"
                    @update:model-value="onTableRequest({ pagination })"
                  />
                  <q-select
                    v-model="pagination.rowsPerPage"
                    :options="[10, 25, 50, 100]"
                    label="Rows per page"
                    dense
                    outlined
                    emit-value
                    map-options
                    style="min-width: 120px"
                    class="rows-per-page-select"
                    @update:model-value="onTableRequest({ pagination })"
                  />
                </div>
              </div>
            </div>
          </template>

          <!-- No Data -->
          <template v-slot:no-data>
            <div class="no-data">
              <q-icon size="3em" name="inventory_2" color="grey-4" />
              <div class="no-data-text">No indent data available yet</div>
              <q-btn
                color="primary"
                label="Create First Indent"
                @click="openCreateDialog"
                class="q-mt-md"
              />
            </div>
          </template>
        </q-table>
      </q-card>
    </div>

    <!-- Create/Edit Indent Dialog -->
    <q-dialog v-model="showCreateDialog" full-width full-height persistent>
      <q-card class="create-indent-dialog">
        <q-bar class="dialog-bar">
          <q-icon name="add_circle" />
          <div class="bar-title">
            {{ isEditing ? "Edit Indent" : "Create New Indent" }}
          </div>
          <q-space />
          <q-btn dense flat icon="close" @click="cancelIndent">
            <q-tooltip>Close</q-tooltip>
          </q-btn>
        </q-bar>

        <q-card-section class="dialog-content">
          <q-form @submit="saveIndent" class="indent-form">
            <!-- Basic Information Section -->
            <div class="form-section">
              <div class="section-title">Basic Information</div>
              <div class="form-grid">
                <q-input
                  v-model="indentForm.indentNumber"
                  label="Indent No."
                  filled
                  dense
                  readonly
                  :rules="[(val) => !!val || 'Indent number is required']"
                />

                <q-input
                  v-model="indentForm.requestedDate"
                  label="Indent Date *"
                  filled
                  dense
                  type="date"
                  :rules="[
                    (val) => !!val || 'Indent date is required',
                    (val) => !isPastDate(val) || 'Indent date cannot be in past',
                  ]"
                />

                <q-select
                  v-model="indentForm.locationId"
                  :options="filteredLocationOptions"
                  label="Location *"
                  filled
                  dense
                  emit-value
                  map-options
                  use-input
                  input-debounce="300"
                  @filter="filterLocations"
                  :rules="[(val) => !!val || 'Location is required']"
                >
                  <template v-slot:no-option>
                    <q-item>
                      <q-item-section class="text-grey">
                        No locations found
                      </q-item-section>
                    </q-item>
                  </template>
                </q-select>

                <!-- Remarks as single line input -->
                <q-input
                  v-model="indentForm.indentNotes"
                  label="Remarks"
                  filled
                  dense
                  type="textarea"
                  rows="2"
                />
              </div>
            </div>

            <!-- Indent Items Section -->
            <div class="form-section">
              <div class="section-title-with-action">
                <div class="section-title">Indent Items</div>
                <q-btn
                  icon="add"
                  label="Add Item"
                  color="primary"
                  @click="addNewItem"
                  size="sm"
                  outline
                />
              </div>

              <div class="items-container">
                <q-card
                  v-for="(item, index) in indentForm.indentItems"
                  :key="index"
                  flat
                  bordered
                  class="item-card"
                >
                  <q-card-section>
                    <div class="item-header">
                      <div class="item-title">Item {{ index + 1 }}</div>
                      <q-btn
                        icon="delete"
                        size="sm"
                        flat
                        round
                        dense
                        color="negative"
                        @click="removeItem(index)"
                        v-if="indentForm.indentItems.length > 1"
                      >
                        <q-tooltip>Remove Item</q-tooltip>
                      </q-btn>
                    </div>

                    <div class="form-grid">
                      <!-- Item selection - full width -->
                      <q-select
                        v-model="item.itemMasterId"
                        :options="filteredItemOptions"
                        label="Item *"
                        filled
                        dense
                        emit-value
                        map-options
                        use-input
                        input-debounce="300"
                        @filter="filterItems"
                        @update:model-value="onItemSelect(item, $event)"
                        :rules="[(val) => !!val || 'Item is required']"
                      >
                        <template v-slot:no-option>
                          <q-item>
                            <q-item-section class="text-grey">
                              No items found
                            </q-item-section>
                          </q-item>
                        </template>
                      </q-select>

                      <!-- Quantity, Unit in one row -->
                        <q-input
                          v-model.number="item.requiredQuantity"
                          label="Quantity *"
                          filled
                          dense
                          type="number"
                          :rules="[
                            (val) => val > 0 || 'Quantity must be greater than 0',
                          ]"
                          class="quantity-input"
                        />

                        <q-select
                          v-model="item.unit"
                          :options="filteredUnitOptions"
                          label="Unit *"
                          filled
                          dense
                          emit-value
                          map-options
                          use-input
                          input-debounce="300"
                          @filter="filterUnits"
                          :rules="[(val) => !!val || 'Unit is required']"
                          class="unit-select"
                        >
                          <template v-slot:no-option>
                            <q-item>
                              <q-item-section class="text-grey">
                                No units found
                              </q-item-section>
                            </q-item>
                          </template>
                        </q-select>

                      <!-- Required Date and Item Notes in one row -->
                        <q-input
                          v-model="item.requiredByDate"
                          label="Required By Date"
                          filled
                          dense
                          type="date"
                          :min="minRequiredDate"
                          :rules="[
                            (val) =>
                              !val ||
                              !isPastDate(val) ||
                              'Required by date cannot be in past',
                          ]"
                          class="date-input"
                        />

                        <q-input
                          v-model="item.itemNotes"
                          label="Item Notes"
                          filled
                          dense
                          type="textarea"
                          rows="2"
                          class="item-notes-input"
                          placeholder="Add any notes for this item..."
                        />
                    </div>
                  </q-card-section>
                </q-card>
              </div>
            </div>

            <!-- Form Actions -->
            <div class="form-actions">
              <q-btn
                type="submit"
                color="primary"
                :label="isEditing ? 'Update Indent' : 'Create Indent'"
                :loading="isSaving"
                icon="save"
              />
              <q-btn
                flat
                label="Cancel"
                @click="cancelIndent"
                :disable="isSaving"
              />
            </div>
          </q-form>
        </q-card-section>
      </q-card>
    </q-dialog>

    <!-- Indent Details Modal -->
    <q-dialog v-model="showDetailsDialog" full-width full-height persistent>
      <q-card class="indent-details-dialog">
        <q-bar class="dialog-bar">
          <q-icon name="description" />
          <div class="bar-title">
            Indent Details - {{ selectedIndent?.indentNumber }}
          </div>
          <q-space />
          <q-btn dense flat icon="close" v-close-popup>
            <q-tooltip>Close</q-tooltip>
          </q-btn>
        </q-bar>

        <q-card-section class="dialog-content" v-if="selectedIndent">
          <div class="overview-content">
            <div class="overview-details">
              <div class="detail-group">
                <label>Indent Number:</label>
                <span class="indent-number">{{
                  selectedIndent.indentNumber
                }}</span>
              </div>

              <div class="detail-group">
                <label>Indent Date:</label>
                <span>{{ formatDate(selectedIndent.requestedDate) }}</span>
              </div>

              <div class="detail-group">
                <label>Location:</label>
                <span>{{ selectedIndent.locationName || "-" }}</span>
              </div>

              <div class="detail-group">
                <label>Created By:</label>
                <span>{{
                  selectedIndent.createdByName ||
                  selectedIndent.requestedByName ||
                  "-"
                }}</span>
              </div>

              <div class="detail-group">
                <label>Status:</label>
                <q-chip
                  :color="getStatusColor(selectedIndent.approvalStatus)"
                  text-color="white"
                  size="sm"
                >
                  {{ selectedIndent.approvalStatus }}
                </q-chip>
              </div>

              <div
                v-if="selectedIndent.indentNotes"
                class="detail-group full-width"
              >
                <label>Remarks:</label>
                <span>{{ selectedIndent.indentNotes }}</span>
              </div>
            </div>

            <!-- Items Table -->
            <div class="items-section">
              <h6 class="section-title">
                Indent Items ({{ selectedIndentItems?.length || 0 }})
              </h6>
              <q-table
                :rows="selectedIndentItems || []"
                :columns="itemColumns"
                flat
                bordered
                class="items-table"
              >
                <template v-slot:body-cell-itemName="props">
                  <q-td :props="props">
                    <div class="item-info">
                      <div class="item-name">
                        {{ props.row.itemName || "N/A" }}
                      </div>
                    </div>
                  </q-td>
                </template>

                <template v-slot:body-cell-quantity="props">
                  <q-td :props="props">
                    <div class="quantity-info">
                      <span class="quantity">{{
                        props.row.requiredQuantity
                      }}</span>
                      <span class="unit">{{ props.row.unit }}</span>
                    </div>
                  </q-td>
                </template>

                <template v-slot:no-data>
                  <div class="no-items">
                    <q-icon name="inventory_2" size="2em" color="grey-4" />
                    <div>No items added to this indent</div>
                  </div>
                </template>
              </q-table>
            </div>
          </div>
        </q-card-section>
      </q-card>
    </q-dialog>
  </q-page>
</template>

<script>
import { ref, computed, onMounted } from "vue";
import { useQuasar } from "quasar";
import { useIndentsStore } from "stores/indents";
import { useLocationsStore } from "stores/locations";
import { useItemsStore } from "stores/items";
import { useUnitsStore } from "stores/units";
import { useAuthStore } from "stores/auth";
import { showSuccess, showError } from "src/utils/notification";

export default {
  name: "IndentManagement",

  setup() {
    const $q = useQuasar();
    const indentsStore = useIndentsStore();
    const locationsStore = useLocationsStore();
    const itemsStore = useItemsStore();
    const unitsStore = useUnitsStore();
    const authStore = useAuthStore();

    // Get current user from auth store
    const currentUser = computed(() => authStore.currentUser);
    const currentUserId = computed(
      () => currentUser.value?.id || currentUser.value?.recCode
    );

    // Reactive data
    const isLoading = ref(false);
    const isSaving = ref(false);
    const isEditing = ref(false);
    const searchTerm = ref("");

    // Dialogs
    const showCreateDialog = ref(false);
    const showDetailsDialog = ref(false);
    const selectedIndent = ref(null);
    const selectedIndentItems = ref([]);

    // Filter options for searchable dropdowns
    const filteredLocationOptions = ref([]);
    const filteredItemOptions = ref([]);
    const filteredUnitOptions = ref([]);

    // Utility function to get next day date
    const getNextDayDate = () => {
      const nextDay = new Date();
      nextDay.setDate(nextDay.getDate() + 1);
      return nextDay.toISOString().split('T')[0];
    };

    // Indent form
    const indentForm = ref({
      indentNumber: "NEW",
      indentTitle: "Material Indent",
      indentDescription: "Materials required for project work",
      indentType: "Material",
      priority: "Normal",
      projectNodeId: "",
      locationId: null,
      requestedById: currentUserId.value,
      requestorDepartment: "Engineering",
      requestedDate: new Date().toISOString().split("T")[0],
      requiredByDate: getNextDayDate(),
      purposeOfIndent: "Project requirements",
      workDescription: "General construction work",
      justification: "As per project schedule",
      estimatedBudget: 0,
      budgetCode: "PROJ-2025-001",
      requiresApproval: true,
      isUrgent: false,
      deliveryInstructions: "Deliver to site",
      qualityRequirements: "Standard quality materials",
      indentNotes: "",
      indentItems: [
        {
          itemMasterId: null,
          requiredQuantity: 1,
          unit: "",
          estimatedRate: 0,
          estimatedAmount: 0,
          requiredByDate: getNextDayDate(),
          isTestingRequired: false,
          purposeOfItem: "Project requirement",
          itemNotes: "",
        },
      ],
    });

    // Table configuration
    const pagination = ref({
      page: 1,
      rowsPerPage: 10,
      rowsNumber: 0,
      sortBy: "requestedDate",
      descending: true,
    });

    const columns = [
      {
        name: "indentNumber",
        required: true,
        label: "Indent No.",
        align: "left",
        field: "indentNumber",
        sortable: true,
      },
      {
        name: "requestedDate",
        align: "left",
        label: "Date",
        field: "requestedDate",
        sortable: true,
        format: (val) => formatDate(val),
      },
      {
        name: "location",
        align: "left",
        label: "Location",
        field: "locationName",
        sortable: true,
      },
      {
        name: "createdBy",
        align: "left",
        label: "Created By",
        field: "createdByName",
        sortable: true,
      },
      {
        name: "itemsCount",
        align: "center",
        label: "Total Items",
        field: "totalItemsCount",
        sortable: true,
      },
      {
        name: "indentNotes",
        align: "left",
        label: "Remarks",
        field: "indentNotes",
        sortable: true,
      },
      {
        name: "approvalStatus",
        align: "center",
        label: "Status",
        field: "approvalStatus",
        sortable: true,
      },
      {
        name: "actions",
        align: "center",
        label: "Actions",
        field: "actions",
        sortable: false,
      },
    ];

    const itemColumns = [
      {
        name: "itemName",
        label: "Item Name",
        field: "itemName",
        align: "left",
      },
      {
        name: "quantity",
        label: "Quantity",
        field: "requiredQuantity",
        align: "center",
      },
      {
        name: "unit",
        label: "Unit",
        field: "unit",
        align: "center",
      },
      {
        name: "requiredByDate",
        label: "Required By",
        field: "requiredByDate",
        align: "center",
        format: (val) => formatDate(val),
      },
      {
        name: "itemNotes",
        label: "Notes",
        field: "itemNotes",
        align: "left",
      },
    ];

    // Computed properties
    const indents = computed(() => indentsStore.indents || []);
    const locationOptions = computed(() => {
      return (locationsStore.locations || []).map((location) => ({
        label: location.locationName,
        value: location.recCode,
      }));
    });
    const itemOptions = computed(() => {
      return (itemsStore.items || []).map((item) => ({
        label: `${item.itemName}${item.itemCode ? ` (${item.itemCode})` : ''}`,
        value: item.recCode,
        baseUnit: item.baseUnitId || item.baseUnit,
        description: item.itemDescription,
      }));
    });
    const unitOptions = computed(() => {
      return (unitsStore.units || []).map((unit) => ({
        label: `${unit.unitName} (${unit.unitSymbol})`,
        value: unit.unitSymbol,
      }));
    });

    // Computed property for minimum required date
    const minRequiredDate = computed(() => {
      return new Date().toISOString().split('T')[0];
    });

    // Utility functions
    const formatDate = (dateString) => {
      if (!dateString) return "-";
      try {
        const date = new Date(dateString);
        return date.toLocaleDateString("en-IN", {
          day: "2-digit",
          month: "2-digit",
          year: "numeric",
        });
      } catch (error) {
        console.error("Date formatting error:", error);
        return "-";
      }
    };

    const isPastDate = (dateString) => {
      if (!dateString) return false;
      try {
        const inputDate = new Date(dateString);
        const today = new Date();
        today.setHours(0, 0, 0, 0);
        return inputDate < today;
      } catch (error) {
        console.error("Date formatting error:", error);
        return false;
      }
    };

    const getStatusColor = (status) => {
      const colorMap = {
        Pending: "orange",
        Approved: "green",
        Rejected: "red",
        InProgress: "blue",
        Cancelled: "grey",
      };
      return colorMap[status] || "primary";
    };

    const generateIndentNumber = async () => {
      try {
        const response = await indentsStore.generateIndentNumber();
        return (
          response.data ||
          `IND-${new Date().getFullYear()}${String(
            new Date().getMonth() + 1
          ).padStart(2, "0")}-${Math.floor(Math.random() * 1000)
            .toString()
            .padStart(3, "0")}`
        );
      } catch (error) {
        console.error("Failed to generate indent number:", error);
        const date = new Date();
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, "0");
        const random = Math.floor(Math.random() * 1000)
          .toString()
          .padStart(3, "0");
        return `IND-${year}${month}-${random}`;
      }
    };

    // Filter functions for searchable dropdowns
    const filterLocations = (val, update) => {
      update(() => {
        if (val === "") {
          filteredLocationOptions.value = locationOptions.value;
        } else {
          const needle = val.toLowerCase();
          filteredLocationOptions.value = locationOptions.value.filter(
            (v) => v.label.toLowerCase().indexOf(needle) > -1
          );
        }
      });
    };

    const filterItems = (val, update) => {
      update(() => {
        if (val === "") {
          filteredItemOptions.value = itemOptions.value;
        } else {
          const needle = val.toLowerCase();
          filteredItemOptions.value = itemOptions.value.filter(
            (v) => v.label.toLowerCase().indexOf(needle) > -1
          );
        }
      });
    };

    const filterUnits = (val, update) => {
      update(() => {
        if (val === "") {
          filteredUnitOptions.value = unitOptions.value;
        } else {
          const needle = val.toLowerCase();
          filteredUnitOptions.value = unitOptions.value.filter(
            (v) => v.label.toLowerCase().indexOf(needle) > -1
          );
        }
      });
    };

    // Initialize filtered options
    const initializeFilteredOptions = () => {
      filteredLocationOptions.value = locationOptions.value;
      filteredItemOptions.value = itemOptions.value;
      filteredUnitOptions.value = unitOptions.value;
    };

    // Form functions
    const addNewItem = () => {
      indentForm.value.indentItems.push({
        itemMasterId: null,
        requiredQuantity: 1,
        unit: "",
        estimatedRate: 0,
        estimatedAmount: 0,
        requiredByDate: getNextDayDate(),
        isTestingRequired: false,
        purposeOfItem: "Project requirement",
        itemNotes: "",
        _isNew: true,
      });
    };

    const removeItem = (index) => {
      if (indentForm.value.indentItems.length > 1) {
        indentForm.value.indentItems.splice(index, 1);
      }
    };

    const onItemSelect = (item, selectedItemId) => {
      if (selectedItemId) {
        // Check for duplicates before selecting
        const existingItemIds = indentForm.value.indentItems
          .filter((i) => i !== item) // exclude current item
          .map((i) => i.itemMasterId)
          .filter(Boolean);

        if (existingItemIds.includes(selectedItemId)) {
          showError("This item is already added to the indent");
          item.itemMasterId = null; // Reset selection
          return;
        }

        // Find the selected item from store
        const selectedItem = itemsStore.items.find(
          (item) => item.recCode === selectedItemId
        );
        
        if (selectedItem) {
          // Auto-fill the unit from item master's baseUnit
          if (selectedItem.baseUnitId || selectedItem.baseUnit) {
            const unitSymbol = selectedItem.baseUnit || selectedItem.baseUnitId;
            
            // Find the corresponding unit object
            const unitObj = unitsStore.units.find(
              unit => unit.unitSymbol === unitSymbol || unit.recCode === unitSymbol
            );
            
            if (unitObj) {
              item.unit = unitObj.unitSymbol;
              
              // Show notification using Quasar
              $q.notify({
                type: "info",
                message: `Unit auto-filled to: ${unitObj.unitSymbol}`,
                timeout: 2000,
                position: "top",
              });
            }
          }
        }
      }
    };

    // Reset form
    const resetIndentForm = async () => {
      indentForm.value = {
        indentNumber: "NEW",
        indentTitle: "Material Indent",
        indentDescription: "Materials required for project work",
        indentType: "Material",
        priority: "Normal",
        projectNodeId: "",
        locationId: null,
        requestedById: currentUserId.value,
        requestorDepartment: "Engineering",
        requestedDate: new Date().toISOString().split("T")[0],
        requiredByDate: getNextDayDate(),
        purposeOfIndent: "Project requirements",
        workDescription: "General construction work",
        justification: "As per project schedule",
        estimatedBudget: 0,
        budgetCode: "PROJ-2025-001",
        requiresApproval: true,
        isUrgent: false,
        deliveryInstructions: "Deliver to site",
        qualityRequirements: "Standard quality materials",
        indentNotes: "",
        indentItems: [
          {
            itemMasterId: null,
            requiredQuantity: 1,
            unit: "",
            estimatedRate: 0,
            estimatedAmount: 0,
            requiredByDate: getNextDayDate(),
            isTestingRequired: false,
            purposeOfItem: "Project requirement",
            itemNotes: "",
          },
        ],
      };
      initializeFilteredOptions();
    };

    // Data loading functions
    const loadIndents = async () => {
      isLoading.value = true;
      try {
        const params = {
          page: pagination.value.page - 1,
          size: pagination.value.rowsPerPage,
          sort: pagination.value.sortBy,
          direction: pagination.value.descending ? "DESC" : "ASC",
        };

        let response;
        if (searchTerm.value) {
          response = await indentsStore.searchIndents(searchTerm.value, params);
        } else {
          response = await indentsStore.fetchIndents(params);
        }

        if (response && response.data) {
          pagination.value.rowsNumber =
            response.data.totalElements || indents.value.length;
        }
      } catch (error) {
        showError("Failed to load indents");
        console.error("Error loading indents:", error);
      } finally {
        isLoading.value = false;
      }
    };

    const loadMasterData = async () => {
      try {
        await Promise.all([
          locationsStore.fetchLocations(),
          itemsStore.fetchItems(),
          unitsStore.fetchUnits(),
        ]);
        initializeFilteredOptions();
      } catch (error) {
        console.error("Failed to load master data:", error);
        // Use Quasar for error notification
        $q.notify({
          type: "negative",
          message: "Failed to load master data",
          caption: "Please check your connection and try again",
          timeout: 3000,
          position: "top",
        });
      }
    };

    // Table functions
    const onTableRequest = (props) => {
      if (props.pagination) {
        pagination.value.page = props.pagination.page;
        pagination.value.rowsPerPage = props.pagination.rowsPerPage;
        pagination.value.sortBy = props.pagination.sortBy;
        pagination.value.descending = props.pagination.descending;
        pagination.value.rowsNumber = props.pagination.rowsNumber;
      }
      loadIndents();
    };

    // Dialog functions
    const openCreateDialog = async () => {
      await resetIndentForm();
      isEditing.value = false;
      selectedIndent.value = null;
      showCreateDialog.value = true;
    };

    // Indent actions
    const showIndentDetails = async (indent) => {
      selectedIndent.value = indent;
      try {
        selectedIndentItems.value = await indentsStore.fetchIndentItems(
          indent.recCode
        );
      } catch (error) {
        console.error("Failed to load indent items:", error);
        selectedIndentItems.value = [];
        // Use Quasar for error notification
        $q.notify({
          type: "warning",
          message: "Could not load indent items",
          timeout: 2000,
          position: "top",
        });
      }
      showDetailsDialog.value = true;
    };

    const editIndent = async (indent) => {
      if (!indent) return;

      try {
        isEditing.value = true;
        selectedIndent.value = indent;

        // console.log("Editing indent:", indent);

        // Clear any cached data first
        indentsStore.clearCache();

        let fullIndentResponse;
        let itemsResponse;

        // Always fetch fresh data for editing
        try {
          if (typeof indentsStore.fetchIndentById === "function") {
            fullIndentResponse = await indentsStore.fetchIndentById(
              indent.recCode
            );
          } else {
            // Fallback to general fetch
            fullIndentResponse = await indentsStore.fetchIndent(indent.recCode);
          }
        } catch (indentError) {
          console.error("Failed to fetch indent:", indentError);
          fullIndentResponse = { success: true, data: indent };
        }

        // Get fresh items data
        try {
          itemsResponse = await indentsStore.fetchIndentItems(indent.recCode);
          // console.log("Fresh items loaded:", itemsResponse);
        } catch (itemsError) {
          console.warn(
            "Failed to fetch indent items, using empty array:",
            itemsError
          );
          itemsResponse = [];
        }

        // Handle response format
        const fullIndent =
          fullIndentResponse?.data || fullIndentResponse || indent;
        const items = itemsResponse?.data || itemsResponse || [];

        // console.log("Fresh indent data for editing:", fullIndent);
        // console.log("Fresh indent items for editing:", items);

        // Map the data to match form structure
        indentForm.value = {
          recCode: fullIndent.recCode,
          indentNumber: fullIndent.indentNumber,
          indentTitle: fullIndent.indentTitle || "Material Indent",
          indentDescription:
            fullIndent.indentDescription ||
            "Materials required for project work",
          indentType: fullIndent.indentType || "Material",
          priority: fullIndent.priority || "Normal",
          projectNodeId: fullIndent.projectNodeId,
          locationId: fullIndent.locationId,
          requestedById: currentUserId.value,
          requestorDepartment: fullIndent.requestorDepartment || "Engineering",
          requestedDate:
            fullIndent.requestedDate?.split("T")[0] ||
            new Date().toISOString().split("T")[0],
          requiredByDate:
            fullIndent.requiredByDate?.split("T")[0] ||
            getNextDayDate(),
          purposeOfIndent: fullIndent.purposeOfIndent || "Project requirements",
          workDescription:
            fullIndent.workDescription || "General construction work",
          justification: fullIndent.justification || "As per project schedule",
          estimatedBudget: fullIndent.estimatedBudget || 0,
          budgetCode: fullIndent.budgetCode || "PROJ-2025-001",
          requiresApproval: fullIndent.requiresApproval !== false,
          isUrgent: fullIndent.isUrgent || false,
          deliveryInstructions:
            fullIndent.deliveryInstructions || "Deliver to site",
          qualityRequirements:
            fullIndent.qualityRequirements || "Standard quality materials",
          indentNotes: fullIndent.indentNotes || "",
          approvalStatus: fullIndent.approvalStatus,

          // Map items with proper line numbers
          indentItems:
            items.length > 0
              ? items.map((item) => ({
                  recCode: item.recCode,
                  itemMasterId: item.itemMasterId,
                  requiredQuantity: item.requiredQuantity,
                  unit: item.unit,
                  estimatedRate: item.estimatedRate || 0,
                  estimatedAmount: item.estimatedAmount || 0,
                  requiredByDate: item.requiredByDate?.split("T")[0] || getNextDayDate(),
                  isTestingRequired: item.isTestingRequired || false,
                  purposeOfItem: item.purposeOfItem || "Project requirement",
                  itemNotes: item.itemNotes || "",
                  lineNumber: item.lineNumber, // Preserve line number
                  _isNew: false,
                }))
              : [
                  {
                    itemMasterId: null,
                    requiredQuantity: 1,
                    unit: "",
                    estimatedRate: 0,
                    estimatedAmount: 0,
                    requiredByDate: getNextDayDate(),
                    isTestingRequired: false,
                    purposeOfItem: "Project requirement",
                    itemNotes: "",
                    _isNew: true,
                  },
                ],
        };

        initializeFilteredOptions();
        showCreateDialog.value = true;

        // console.log("Edit form loaded with fresh data");
      } catch (error) {
        console.error("Failed to edit indent:", error);
        const errorMessage = error.message || "Unknown error";
        showError("Failed to load indent data: " + errorMessage);
        $q.notify({
          type: "negative",
          message: "Failed to load indent data",
          caption: errorMessage,
          timeout: 3000,
          position: "top",
        });
      }
    };

    // Save indent function
    const saveIndent = async () => {
      isSaving.value = true;
      try {
        // Validate form
        if (
          !indentForm.value.indentItems ||
          indentForm.value.indentItems.length === 0
        ) {
          showError("At least one item is required");
          return;
        }

        if (!indentForm.value.locationId) {
          showError("Please select a location");
          return;
        }

        // Check for duplicate items in the form
        const itemMasterIds = indentForm.value.indentItems
          .map((item) => item.itemMasterId)
          .filter(Boolean);
        const duplicateIds = itemMasterIds.filter(
          (id, index) => itemMasterIds.indexOf(id) !== index
        );

        if (duplicateIds.length > 0) {
          const duplicateNames = duplicateIds.map((id) => {
            const item = itemsStore.items.find((i) => i.recCode === id);
            return item?.itemName || id;
          });
          showError(
            `Duplicate items found: ${[...new Set(duplicateNames)].join(
              ", "
            )}. Please remove duplicate items before saving.`
          );
          return;
        }

        // Ensure we have a valid user ID
        if (!currentUserId.value) {
          showError("User not authenticated. Please login again.");
          return;
        }

        // Generate indent number if it's a new indent
        if (!isEditing.value && indentForm.value.indentNumber === "NEW") {
          indentForm.value.indentNumber = await generateIndentNumber();
        }

        // Get projectNodeId from selected location
        const location = locationsStore.locations.find(
          (loc) => loc.recCode === indentForm.value.locationId
        );
        if (!location || !location.projectNodeId) {
          showError("Selected location does not have a valid project node ID");
          return;
        }

        // Calculate total estimated budget from items
        const totalBudget = indentForm.value.indentItems.reduce(
          (total, item) => {
            return total + (item.estimatedAmount || 0);
          },
          0
        );

        const indentData = {
          ...indentForm.value,
          requestedById: currentUserId.value,
          projectNodeId: location.projectNodeId,
          estimatedBudget: totalBudget > 0 ? totalBudget : 10000,
          requestedDate: indentForm.value.requestedDate,
          requiredByDate: indentForm.value.requiredByDate,
        };

        let response;

        if (isEditing.value && selectedIndent.value) {
          // COMPLETE UPDATE - Include all fields
          const updateData = {
            // Basic Information
            indentTitle: indentData.indentTitle,
            indentDescription: indentData.indentDescription,
            indentType: indentData.indentType,
            priority: indentData.priority,

            // Location & Project
            locationId: indentData.locationId,
            projectNodeId: indentData.projectNodeId,

            // Dates
            requestedDate: indentData.requestedDate,
            requiredByDate: indentData.requiredByDate,

            // Budget & Financial
            estimatedBudget: indentData.estimatedBudget,
            budgetCode: indentData.budgetCode,

            // Status & Flags
            isUrgent: indentData.isUrgent,
            requiresApproval: indentData.requiresApproval,

            // Descriptions & Notes
            purposeOfIndent: indentData.purposeOfIndent,
            workDescription: indentData.workDescription,
            justification: indentData.justification,
            deliveryInstructions: indentData.deliveryInstructions,
            qualityRequirements: indentData.qualityRequirements,
            indentNotes: indentData.indentNotes,

            // Department & Requestor
            requestorDepartment: indentData.requestorDepartment,
            requestedById: indentData.requestedById,
          };

          // console.log("Update data being sent:", updateData);

          // First update the main indent
          response = await indentsStore.updateIndent(
            selectedIndent.value.recCode,
            updateData
          );

          // Then handle items update if main indent update was successful
          if (response && response.success) {
            await updateIndentItems(
              selectedIndent.value.recCode,
              indentData.indentItems
            );
          }
        } else {
          // Create new indent
          response = await indentsStore.createIndent(indentData);
        }

        if (response && response.success) {
          const successMessage = isEditing.value
            ? "Indent updated successfully"
            : "Indent created successfully";

          showSuccess(successMessage);
          $q.notify({
            type: "positive",
            message: successMessage,
            timeout: 2000,
            position: "top",
          });

          showCreateDialog.value = false;
          await resetIndentForm();
          isEditing.value = false;
          selectedIndent.value = null;
          await loadIndents();
        } else {
          const errorMessage = response?.message || "Failed to save indent";
          showError(errorMessage);
          $q.notify({
            type: "negative",
            message: errorMessage,
            timeout: 3000,
            position: "top",
          });
        }
      } catch (error) {
        const errorMessage = isEditing.value
          ? "Failed to update indent"
          : "Failed to create indent";

        showError(errorMessage);
        console.error("Save indent error:", error);
        $q.notify({
          type: "negative",
          message: errorMessage,
          caption: error.message || "Please try again",
          timeout: 3000,
          position: "top",
        });
      } finally {
        isSaving.value = false;
      }
    };

    const updateIndentItems = async (indentId, items) => {
      try {
        // console.log("Starting items update for indent:", indentId);
        // console.log("Items to process:", items);

        let currentItems = [];
        try {
          const response = await indentsStore.fetchIndentItems(indentId);
          currentItems = response.data || response || [];
        } catch (error) {
          console.error(" Failed to fetch current items:", error);
          currentItems = [];
        }

        const currentItemIds = currentItems.map((item) => item.recCode);
        const formItemIds = items.map((item) => item.recCode).filter(Boolean);

        const itemsToDelete = currentItemIds.filter(
          (id) => !formItemIds.includes(id)
        );
        const itemsToUpdate = items.filter(
          (item) => item.recCode && currentItemIds.includes(item.recCode)
        );
        const itemsToAdd = items.filter(
          (item) => !item.recCode || !currentItemIds.includes(item.recCode)
        );

        if (itemsToDelete.length > 0) {

          for (const itemId of itemsToDelete) {
            try {
              // console.log(` Deleting item: ${itemId} from indent: ${indentId}`);
              await indentsStore.removeIndentItem(indentId, itemId);
              // console.log(`Successfully deleted item: ${itemId}`);
            } catch (deleteError) {
              console.error(` Delete failed for ${itemId}:`, deleteError);
              throw new Error(`Failed to delete item: ${itemId}`);
            }
          }

          // Wait for deletions to process
          await new Promise((resolve) => setTimeout(resolve, 300));
        }

        // STEP 4: UPDATE operations
        if (itemsToUpdate.length > 0) {
          // console.log("✏️ Starting updates for items:", itemsToUpdate.length);

          for (const item of itemsToUpdate) {
            try {
              const updateData = {
                itemMasterId: item.itemMasterId,
                requiredQuantity: item.requiredQuantity,
                unit: item.unit,
                estimatedRate: item.estimatedRate || 0,
                estimatedAmount: item.estimatedAmount || 0,
                requiredByDate: item.requiredByDate || null,
                isTestingRequired: item.isTestingRequired || false,
                purposeOfItem: item.purposeOfItem || "Project requirement",
                itemNotes: item.itemNotes || "",
                lineNumber: item.lineNumber,
              };

              // console.log(`✏️ Updating item ${item.recCode}`);
              await indentsStore.updateIndentItem(
                indentId,
                item.recCode,
                updateData
              );
              // console.log(` Successfully updated item: ${item.recCode}`);
            } catch (updateError) {
              console.error(`Update failed for ${item.recCode}:`, updateError);
              throw new Error(`Failed to update item: ${item.recCode}`);
            }
          }
          // console.log("All updates completed");
        }

        // STEP 5: ADD operations - SIMPLIFIED to avoid multiple API calls
        if (itemsToAdd.length > 0) {
          // console.log("Starting addition of new items:", itemsToAdd.length);

          // Get current items after deletions to calculate proper line numbers
          let finalCurrentItems = [];
          try {
            const response = await indentsStore.fetchIndentItems(indentId);
            finalCurrentItems = response.data || response || [];
          } catch (error) {
            console.error("Failed to fetch final current items:", error);
            finalCurrentItems = [];
          }

          // Calculate next available line number
          let nextLineNumber = 1;
          if (finalCurrentItems.length > 0) {
            const maxLineNumber = Math.max(
              ...finalCurrentItems.map((item) => item.lineNumber || 0)
            );
            nextLineNumber = maxLineNumber + 1;
          }

          // Add all new items with sequential line numbers
          for (const item of itemsToAdd) {
            try {
              const newItemData = {
                itemMasterId: item.itemMasterId,
                requiredQuantity: item.requiredQuantity,
                unit: item.unit,
                estimatedRate: item.estimatedRate || 0,
                estimatedAmount: item.estimatedAmount || 0,
                requiredByDate: item.requiredByDate || null,
                isTestingRequired: item.isTestingRequired || false,
                purposeOfItem: item.purposeOfItem || "Project requirement",
                itemNotes: item.itemNotes || "",
                lineNumber: nextLineNumber,
              };


              // SINGLE API CALL per item - no retry mechanism
              await indentsStore.addIndentItem(indentId, newItemData);

              // Increment line number for next item
              nextLineNumber++;
            } catch (addError) {
              console.error("ADD OPERATION FAILED:", addError);

              // If there's a line number conflict, we'll handle it by refreshing and recalculating
              if (addError.response?.status === 500) {

                // Refresh current items
                const refreshedItems = await indentsStore.fetchIndentItems(
                  indentId
                );
                const refreshedLineNumbers =
                  refreshedItems.data?.map((item) => item.lineNumber) || [];
                const newLineNumber =
                  refreshedLineNumbers.length > 0
                    ? Math.max(...refreshedLineNumbers) + 1
                    : 1;


                // Update the line number and continue with next items
                nextLineNumber = newLineNumber;

                continue;
              } else {
                throw new Error(`Failed to add item: ${addError.message}`);
              }
            }
          }
        }

        return true;
      } catch (error) {
        console.error("CRITICAL ERROR in updateIndentItems:", error);
        throw error;
      }
    };

    const cancelIndent = () => {
      showCreateDialog.value = false;
      resetIndentForm();
      isEditing.value = false;
      selectedIndent.value = null;
    };

    // Lifecycle
    onMounted(async () => {
      await resetIndentForm();
      await loadMasterData();
      await loadIndents();
    });

    return {
      // State
      isLoading,
      isSaving,
      isEditing,
      indents,
      searchTerm,

      // Dialogs
      showCreateDialog,
      showDetailsDialog,
      selectedIndent,
      selectedIndentItems,

      // Forms
      indentForm,

      // Table
      pagination,
      columns,
      itemColumns,

      // Options
      locationOptions,
      itemOptions,
      unitOptions,
      filteredLocationOptions,
      filteredItemOptions,
      filteredUnitOptions,

      // User info
      currentUser,
      currentUserId,

      // Computed
      minRequiredDate,

      // Methods
      loadIndents,
      onTableRequest,

      // Utility
      formatDate,
      isPastDate,
      getStatusColor,

      // Filter methods
      filterLocations,
      filterItems,
      filterUnits,

      // Form actions
      addNewItem,
      removeItem,
      onItemSelect,
      saveIndent,
      cancelIndent,

      // Indent actions
      showIndentDetails,
      editIndent,
      openCreateDialog,
    };
  },
};
</script>

<style lang="scss" scoped>
.indent-management {
  background-color: #fafafa;
  min-height: 100vh;
}

.page-container {
  max-width: 100%;
  padding: 16px;
}

// Header
.page-header {
  margin-bottom: 24px;

  .header-content {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 16px;
  }

  .header-info {
    .page-title {
      font-size: 1.5rem;
      font-weight: 600;
      margin: 0 0 4px 0;
      color: #1a1a1a;
    }

    .page-subtitle {
      font-size: 0.9rem;
      color: #6b7280;
      margin: 0;
    }
  }

  .header-actions {
    display: flex;
    gap: 8px;
  }
}

// Search Card
.search-card {
  border-radius: 8px;
  margin-bottom: 16px;
  border: 1px solid #e5e7eb;
}

// Table Card
.table-card {
  border-radius: 8px;
  border: 1px solid #e5e7eb;

  .indents-table {
    ::v-deep(.q-table th) {
      font-weight: 600;
      background: #f9fafb;
    }

    .indent-info {
      .indent-number {
        font-weight: 600;
        color: #1f2937;
      }

      .indent-date {
        font-size: 12px;
        color: #6b7280;
      }
    }

    .location-info {
      display: flex;
      align-items: center;
      gap: 6px;
    }

    .created-by {
      font-weight: 500;
      color: #374151;
    }

    .items-count {
      display: flex;
      justify-content: center;
    }

    .action-buttons-row {
      display: flex;
      gap: 4px;
      justify-content: center;
    }
  }

  .no-data {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 40px 24px;
    gap: 12px;

    .no-data-text {
      color: #6b7280;
    }
  }
}

// Dialog Styling
.create-indent-dialog,
.indent-details-dialog {
  .dialog-bar {
    background: #1976d2;
    color: white;
    padding: 8px 12px;

    .bar-title {
      font-size: 1rem;
      font-weight: 600;
    }
  }

  .dialog-content {
    padding: 0;
    overflow-y: auto;
  }
}

// Indent Form Styling
.indent-form {
  padding: 20px;

  .form-section {
    margin-bottom: 24px;

    .section-title {
      font-size: 1rem;
      font-weight: 600;
      color: #1f2937;
      margin-bottom: 12px;
      padding-bottom: 6px;
      border-bottom: 1px solid #e5e7eb;
    }

    .section-title-with-action {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
    }

    .form-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
      gap: 16px;
      
      // Make remarks field full width
      .full-width-remarks {
        grid-column: 1 / -1;
      }
    }
  }

  .items-container {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .item-card {
    border: 1px solid #e5e7eb;
    border-radius: 8px;
    background: #fafafa;

    .item-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      padding-bottom: 8px;
      border-bottom: 1px solid #e5e7eb;

      .item-title {
        font-weight: 600;
        color: #374151;
        font-size: 1rem;
      }
    }

    .item-form-grid {
      display: flex;
      flex-direction: column;
      gap: 12px;
      
      .full-width-item {
        width: 100%;
      }
      
      .form-row-two {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 12px;
        
        @media (max-width: 768px) {
          grid-template-columns: 1fr;
        }
        
        .quantity-input,
        .unit-select,
        .date-input,
        .item-notes-input {
          width: 100%;
        }
      }
    }
  }

  .form-actions {
    display: flex;
    gap: 12px;
    justify-content: flex-end;
    margin-top: 24px;
    padding-top: 16px;
    border-top: 1px solid #e5e7eb;
  }
}

// Details Modal Styling
.overview-content {
  padding: 20px;

  .overview-details {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: 16px;
    margin-bottom: 24px;

    .detail-group {
      display: flex;
      flex-direction: column;
      gap: 6px;

      &.full-width {
        grid-column: 1 / -1;
      }

      label {
        font-weight: 600;
        color: #374151;
        font-size: 0.875rem;
      }

      span {
        color: #1f2937;
        font-size: 1rem;
      }

      .indent-number {
        font-weight: 600;
        color: #1976d2;
      }
    }
  }

  .table-footer {
    border-top: 1px solid $grey-3;
    background: #fafafa;
    min-height: 64px;

    .footer-info {
      font-size: 14px;
      color: $grey-7;
      font-weight: 500;
    }

    .footer-controls {
      .q-pagination {
        .q-btn {
          margin: 0 2px;
          min-height: 32px;
          min-width: 32px;
          font-size: 14px;

          &.q-btn--flat {
            background: white;
            border: 1px solid $grey-4;
          }

          &.q-btn--active {
            background: $primary;
            color: white;
            border-color: $primary;
          }
        }
      }

      .rows-per-page-select {
        .q-field__control {
          height: 32px;
          min-height: 32px;
        }

        .q-field__native {
          min-height: 32px;
          padding: 4px 8px;
        }
      }
    }
  }

  .items-section {
    .section-title {
      font-size: 1.1rem;
      font-weight: 600;
      color: #1f2937;
      margin: 0 0 16px 0;
    }

    .items-table {
      ::v-deep(.q-table th) {
        background: #f9fafb;
        font-weight: 600;
      }

      .item-info .item-name {
        font-weight: 500;
      }

      .quantity-info {
        display: flex;
        align-items: center;
        gap: 4px;
        justify-content: center;

        .quantity {
          font-weight: 600;
        }

        .unit {
          color: #6b7280;
          font-size: 12px;
        }
      }

      .no-items {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        padding: 40px;
        gap: 12px;
        color: #6b7280;
      }
    }
  }
}

// Responsive Design
@media (max-width: 768px) {
  .page-container {
    padding: 12px;
  }

  .page-header .header-content {
    flex-direction: column;
    gap: 12px;
  }

  .create-indent-dialog,
  .indent-details-dialog {
    margin: 0;
  }

  .indent-form {
    padding: 16px;

    .form-grid,
    .item-form-grid .form-row-two {
      grid-template-columns: 1fr;
    }
  }

  .overview-content {
    padding: 16px;

    .overview-details {
      grid-template-columns: 1fr;
    }
  }
}
</style>