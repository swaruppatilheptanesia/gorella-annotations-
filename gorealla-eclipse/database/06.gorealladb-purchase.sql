-- ============================================================================
-- PROCUREMENT MODULE - MASTER DATA TABLES
-- ============================================================================

-- Vendor Master with Rating and Performance Tracking
CREATE TABLE Vendors (
    RecCode VARCHAR(36) PRIMARY KEY,
    VendorCode VARCHAR(50) NOT NULL, -- Auto-generated unique code
    CompanyName VARCHAR(200) NOT NULL,
    VendorType VARCHAR(50) NOT NULL, -- Supplier, Contractor, Manufacturer, Trader
    VendorCategory VARCHAR(100), -- Electrical, Plumbing, Civil, Steel, etc.
    
    -- Contact Information
    ContactPersonName VARCHAR(100),
    Email VARCHAR(100),
    Phone VARCHAR(20),
    AlternatePhone VARCHAR(20),
    Website VARCHAR(200),
    
    -- Address Information
    RegisteredAddress TEXT,
    BillingAddress TEXT,
    DeliveryAddress TEXT,
    City VARCHAR(100),
    State VARCHAR(100),
    Country VARCHAR(100) DEFAULT 'India',
    PinCode VARCHAR(10),
    
    -- Business Information
    GSTNumber VARCHAR(15),
    PANNumber VARCHAR(10),
    LicenseNumber VARCHAR(50),
    RegistrationNumber VARCHAR(100),
    TradeLicenseNumber VARCHAR(50),
    
    -- Banking Information
    BankName VARCHAR(100),
    BankAccountNumber VARCHAR(50),
    IFSCCode VARCHAR(15),
    BankBranch VARCHAR(100),
    
    -- Business Terms
    PaymentTerms VARCHAR(100), -- Net 30, Net 45, Advance, etc.
    CreditLimit DECIMAL(15,2) DEFAULT 0.00,
    DeliveryTerms VARCHAR(200), -- FOB, CIF, Door Delivery, etc.
    WarrantyPeriod VARCHAR(50),
    
    -- Performance Tracking
    OverallRating DECIMAL(3,2) DEFAULT 0.00, -- 0.00 to 5.00
    QualityRating DECIMAL(3,2) DEFAULT 0.00,
    DeliveryRating DECIMAL(3,2) DEFAULT 0.00,
    ServiceRating DECIMAL(3,2) DEFAULT 0.00,
    TotalOrders INT DEFAULT 0,
    CompletedOrders INT DEFAULT 0,
    OnTimeDeliveries INT DEFAULT 0,
    QualityIssues INT DEFAULT 0,
    
    -- Status and Approval
    VendorStatus VARCHAR(20) DEFAULT 'Provisional', -- Provisional, Approved, Suspended, Blocked
    ApprovalStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, Approved, Rejected
    ApprovedBy VARCHAR(36),
    ApprovedDate TIMESTAMP NULL,
    RejectionReason TEXT,
    
    -- Verification Status
    IsGSTVerified BIT DEFAULT 0,
    IsPANVerified BIT DEFAULT 0,
    IsAddressVerified BIT DEFAULT 0,
    IsBankDetailsVerified BIT DEFAULT 0,
    
    -- Preferences
    IsPreferredVendor BIT DEFAULT 0,
    Specialization TEXT, -- Key products/services
    Certifications TEXT, -- ISO, BIS, etc.
    VendorNotes TEXT,
    
    -- Metadata
    OnboardingSource VARCHAR(50), -- Direct, RFQ Link, Reference, etc.
    ProvisionApprovalExpiryDate DATE, -- For provisional vendors
    LastTransactionDate DATE,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (ApprovedBy) REFERENCES Users(RecCode),
    
    UNIQUE KEY uk_vendor_code (VendorCode),
    UNIQUE KEY uk_gst_number (GSTNumber),
    UNIQUE KEY uk_pan_number (PANNumber),
    INDEX idx_vendor_status (VendorStatus, ApprovalStatus, ActiveFlag),
    INDEX idx_vendor_category (VendorCategory, VendorType),
    INDEX idx_vendor_rating (OverallRating DESC, IsPreferredVendor DESC),
    INDEX idx_vendor_location (City, State),
    INDEX idx_approval_status (ApprovalStatus, ApprovedDate),
    INDEX idx_verification_status (IsGSTVerified, IsPANVerified, IsAddressVerified)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Item Categories Master
CREATE TABLE ItemCategories (
    RecCode VARCHAR(36) PRIMARY KEY,
    CategoryCode VARCHAR(50) NOT NULL,
    CategoryName VARCHAR(100) NOT NULL,
    ParentCategoryId VARCHAR(36), -- For hierarchical categories
    CategoryDescription TEXT,
    CategoryLevel INT DEFAULT 0, -- 0 = Root, 1 = Sub-category, etc.
    
    -- Category Properties
    IconName VARCHAR(50),
    ColorCode VARCHAR(7),
    IsTestingRequired BIT DEFAULT 0, -- Default testing requirement for this category
    IsSampleRequired BIT DEFAULT 0, -- Default sample requirement
    IsQRTrackingRequired BIT DEFAULT 0, -- Default QR tracking requirement
    DefaultUnit VARCHAR(20), -- Default unit of measurement
    
    -- Compliance and Quality
    ComplianceStandards TEXT, -- BIS, ISI, etc.
    QualityCheckPoints TEXT, -- What to check during GRN
    StorageRequirements TEXT, -- Special storage needs
    
    DisplayOrder INT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (ParentCategoryId) REFERENCES ItemCategories(RecCode),
    
    UNIQUE KEY uk_category_code (CategoryCode),
    INDEX idx_parent_category (ParentCategoryId, DisplayOrder),
    INDEX idx_category_level (CategoryLevel, DisplayOrder),
    INDEX idx_testing_requirements (IsTestingRequired, IsSampleRequired, IsQRTrackingRequired)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Units of Measurement Master
CREATE TABLE UnitsMaster (
    RecCode VARCHAR(36) PRIMARY KEY,
    UnitCode VARCHAR(10) NOT NULL,
    UnitName VARCHAR(50) NOT NULL,
    UnitType VARCHAR(30) NOT NULL, -- Length, Weight, Volume, Area, Count, Time
    UnitCategory VARCHAR(30), -- Metric, Imperial, Local
    
    -- Conversion to Base Unit
    BaseUnitId VARCHAR(36), -- Reference to base unit for this type
    ConversionFactor DECIMAL(15,6) DEFAULT 1.00, -- Factor to convert to base unit
    ConversionFormula VARCHAR(200), -- For complex conversions
    
    -- Display Properties
    UnitSymbol VARCHAR(10), -- Kg, m, sqft, etc.
    UnitDescription TEXT,
    IsSystemUnit BIT DEFAULT 1,
    DisplayOrder INT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (BaseUnitId) REFERENCES UnitsMaster(RecCode),
    
    UNIQUE KEY uk_unit_code (UnitCode),
    UNIQUE KEY uk_unit_name (UnitName),
    INDEX idx_unit_type (UnitType, UnitCategory),
    INDEX idx_base_unit (BaseUnitId, ConversionFactor)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Items Master Catalog
CREATE TABLE ItemsMaster (
    RecCode VARCHAR(36) PRIMARY KEY,
    ItemCode VARCHAR(50) NOT NULL, -- Auto-generated unique code
    ItemName VARCHAR(200) NOT NULL,
    ItemCategoryId VARCHAR(36) NOT NULL,
    
    -- Basic Properties
    ItemDescription TEXT,
    TechnicalSpecifications TEXT,
    BaseUnitId VARCHAR(36) NOT NULL, -- Nos, Kg, Meter, SqFt, etc.
    AlternateUnits JSON, -- [{unit: "Box", conversion: 12}, {unit: "Dozen", conversion: 12}]
    
    -- Physical Properties
    Dimensions VARCHAR(100), -- L x W x H
    Weight DECIMAL(10,3), -- In Kg
    Volume DECIMAL(10,3), -- In cubic meters
    Material VARCHAR(100), -- Steel, Concrete, Wood, etc.
    Color VARCHAR(50),
    Grade VARCHAR(50), -- A, B, C or specific grades
    
    -- Standards and Compliance
    ISIStandard VARCHAR(50),
    BISStandard VARCHAR(50),
    OtherStandards TEXT,
    HSNCode VARCHAR(10), -- For GST
    
    -- Procurement Properties
    IsTestingRequired BIT DEFAULT 0,
    IsSampleRequired BIT DEFAULT 0,
    IsQRTrackingRequired BIT DEFAULT 0,
    IsSerialNumberRequired BIT DEFAULT 0,
    ShelfLife INT, -- In days
    MinOrderQuantity DECIMAL(10,3) DEFAULT 1,
    
    -- Cost Information (Reference only)
    EstimatedCost DECIMAL(15,2), -- Market rate reference
    LastPurchaseRate DECIMAL(15,2),
    LastPurchaseDate DATE,
    PreferredVendorId VARCHAR(36),
    
    -- Inventory Properties
    ReorderLevel DECIMAL(10,3) DEFAULT 0,
    MaxStockLevel DECIMAL(10,3),
    SafetyStock DECIMAL(10,3) DEFAULT 0,
    
    -- Status
    ItemStatus VARCHAR(20) DEFAULT 'Active', -- Active, Discontinued, UnderReview
    IsSystemItem BIT DEFAULT 0, -- System defined vs user defined
    
    -- Metadata
    ItemNotes TEXT,
    ItemMetadata JSON, -- Additional flexible properties
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (ItemCategoryId) REFERENCES ItemCategories(RecCode),
    FOREIGN KEY (PreferredVendorId) REFERENCES Vendors(RecCode),
    FOREIGN KEY (BaseUnitId) REFERENCES UnitsMaster (RecCode),
    
    UNIQUE KEY uk_item_code (ItemCode),
    INDEX idx_item_category (ItemCategoryId, ItemStatus),
    INDEX idx_item_name (ItemName),
    INDEX idx_hsn_code (HSNCode),
    INDEX idx_testing_requirements (IsTestingRequired, IsSampleRequired, IsQRTrackingRequired),
    INDEX idx_preferred_vendor (PreferredVendorId),
    INDEX idx_item_status (ItemStatus, ActiveFlag),
    FULLTEXT KEY ft_item_search (ItemName, ItemDescription, TechnicalSpecifications)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Item Specifications (for variants of same item)
CREATE TABLE ItemSpecifications (
    RecCode VARCHAR(36) PRIMARY KEY,
    ItemMasterId VARCHAR(36) NOT NULL,
    SpecificationName VARCHAR(100) NOT NULL, -- Size, Color, Grade, Brand, etc.
    SpecificationValue VARCHAR(200) NOT NULL,
    SpecificationUnit VARCHAR(20),
    
    -- Extended Properties
    SpecificationDescription TEXT,
    IsStandardSpec BIT DEFAULT 1, -- Standard vs Custom specification
    SpecificationGroup VARCHAR(50), -- Physical, Chemical, Performance, etc.
    DisplayOrder INT DEFAULT 0,
    
    -- Impact on Cost/Procurement
    CostImpactPercentage DECIMAL(5,2) DEFAULT 0.00, -- +/- percentage impact on base cost
    LeadTimeImpact INT DEFAULT 0, -- Additional days needed for this spec
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (ItemMasterId) REFERENCES ItemsMaster(RecCode),
    
    UNIQUE KEY uk_item_specification (ItemMasterId, SpecificationName, SpecificationValue),
    INDEX idx_specification_group (SpecificationGroup, DisplayOrder),
    INDEX idx_standard_specs (IsStandardSpec, SpecificationName)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Location Master (Projects + Office + Departments)
-- This extends your existing ProjectNodes to include Office and Departments
CREATE TABLE Locations (
    RecCode VARCHAR(36) PRIMARY KEY,
    LocationCode VARCHAR(50) NOT NULL,
    LocationName VARCHAR(200) NOT NULL,
    LocationType VARCHAR(30) NOT NULL, -- Project, Office, Department, Warehouse
    
    -- Hierarchy (if not using ProjectNodes)
    ParentLocationId VARCHAR(36),
    ProjectNodeId VARCHAR(36), -- Link to existing ProjectNodes if it's a project
    
    -- Address Information
    Address TEXT,
    City VARCHAR(100),
    State VARCHAR(100),
    Country VARCHAR(100) DEFAULT 'India',
    PinCode VARCHAR(10),
    Latitude DECIMAL(10,8),
    Longitude DECIMAL(11,8),
    
    -- Contact Information
    ContactPersonName VARCHAR(100),
    ContactPhone VARCHAR(20),
    ContactEmail VARCHAR(100),
    
    -- Operational Details
    IsInventoryLocation BIT DEFAULT 1, -- Can this location hold inventory
    IsReceivingLocation BIT DEFAULT 1, -- Can materials be delivered here
    IsIssuingLocation BIT DEFAULT 1, -- Can materials be issued from here
    StorageCapacity DECIMAL(10,2), -- In square meters
    SecurityLevel VARCHAR(20) DEFAULT 'Standard', -- High, Standard, Basic
    
    -- Operational Hours
    WorkingHours JSON, -- {"monday": {"start": "09:00", "end": "18:00"}, ...}
    TimezoneId VARCHAR(50) DEFAULT 'Asia/Kolkata',
    
    -- Status
    LocationStatus VARCHAR(20) DEFAULT 'Active', -- Active, Inactive, UnderConstruction
    
    -- Metadata
    LocationNotes TEXT,
    FacilitiesAvailable TEXT, -- Crane, Loading dock, etc.
    AccessRestrictions TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (ParentLocationId) REFERENCES Locations(RecCode),
    FOREIGN KEY (ProjectNodeId) REFERENCES ProjectNodes(RecCode),
    
    UNIQUE KEY uk_location_code (LocationCode),
    INDEX idx_location_type (LocationType, LocationStatus),
    INDEX idx_parent_location (ParentLocationId),
    INDEX idx_project_node (ProjectNodeId),
    INDEX idx_inventory_capabilities (IsInventoryLocation, IsReceivingLocation, IsIssuingLocation),
    INDEX idx_location_coordinates (Latitude, Longitude)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Approval Workflows Configuration
CREATE TABLE ApprovalWorkflows (
    RecCode VARCHAR(36) PRIMARY KEY,
    WorkflowName VARCHAR(100) NOT NULL,
    WorkflowType VARCHAR(50) NOT NULL, -- Indent, RFQ, PO, GRN, StockTransfer, etc.
    WorkflowDescription TEXT,
    
    -- Conditions for triggering this workflow
    TriggerConditions JSON, -- Amount thresholds, item categories, locations, etc.
    WorkflowSteps JSON, -- Array of steps with roles, sequence, parallel/sequential
    
    -- Configuration
    IsActive BIT DEFAULT 1,
    IsDefault BIT DEFAULT 0, -- Default workflow for this type
    Priority INT DEFAULT 0, -- Higher priority workflows are evaluated first
    
    -- Metadata
    WorkflowNotes TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    UNIQUE KEY uk_workflow_name (WorkflowName),
    INDEX idx_workflow_type (WorkflowType, IsActive, Priority),
    INDEX idx_default_workflows (WorkflowType, IsDefault, IsActive)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================================
-- INITIAL DATA INSERT SCRIPTS
-- ============================================================================

-- Insert default units
INSERT INTO UnitsMaster (RecCode, UnitCode, UnitName, UnitType, UnitSymbol, IsSystemUnit, InsertUser) VALUES
(UUID(), 'NOS', 'Numbers', 'Count', 'Nos', 1, 'SYSTEM'),
(UUID(), 'KG', 'Kilogram', 'Weight', 'Kg', 1, 'SYSTEM'),
(UUID(), 'MTR', 'Meter', 'Length', 'm', 1, 'SYSTEM'),
(UUID(), 'SQFT', 'Square Feet', 'Area', 'sqft', 1, 'SYSTEM'),
(UUID(), 'SQMTR', 'Square Meter', 'Area', 'm²', 1, 'SYSTEM'),
(UUID(), 'CFT', 'Cubic Feet', 'Volume', 'cft', 1, 'SYSTEM'),
(UUID(), 'LTR', 'Liter', 'Volume', 'L', 1, 'SYSTEM'),
(UUID(), 'BAG', 'Bag', 'Count', 'Bag', 1, 'SYSTEM'),
(UUID(), 'BOX', 'Box', 'Count', 'Box', 1, 'SYSTEM'),
(UUID(), 'ROLL', 'Roll', 'Count', 'Roll', 1, 'SYSTEM');

-- Insert default item categories
INSERT INTO ItemCategories (RecCode, CategoryCode, CategoryName, CategoryDescription, IsTestingRequired, InsertUser) VALUES
(UUID(), 'CIVIL', 'Civil Materials', 'Cement, Steel, Aggregates, etc.', 1, 'SYSTEM'),
(UUID(), 'ELEC', 'Electrical Materials', 'Cables, Switches, Fixtures, etc.', 1, 'SYSTEM'),
(UUID(), 'PLUMB', 'Plumbing Materials', 'Pipes, Fittings, Fixtures, etc.', 1, 'SYSTEM'),
(UUID(), 'PAINT', 'Paints & Finishes', 'Paints, Primers, Textures, etc.', 0, 'SYSTEM'),
(UUID(), 'HARD', 'Hardware', 'Nuts, Bolts, Fasteners, etc.', 0, 'SYSTEM'),
(UUID(), 'TOOLS', 'Tools & Equipment', 'Hand tools, Power tools, etc.', 0, 'SYSTEM');

-- Sample Office Nodes in ProjectNodes
INSERT INTO ProjectNodes (RecCode, ParentNodeId, NodeTypeId, TreeCategoryId, NodeName, NodeDescription, IsRootNode, RootNodeId, TreeLevel, TreePath, Status, InsertUser) VALUES
-- Main Office Node
(UUID(), NULL, (SELECT RecCode FROM NodeTypes WHERE TypeName = 'Office' LIMIT 1), NULL, 'Head Office', 'Main Office Location', 1, NULL, 0, '[]', 'Active', 'SYSTEM'),
-- Department Nodes under Office
(UUID(), @office_id := (SELECT RecCode FROM ProjectNodes WHERE NodeName = 'Head Office' AND IsRootNode = 1 LIMIT 1), 
 (SELECT RecCode FROM NodeTypes WHERE TypeName = 'Department' LIMIT 1), NULL, 'Procurement Department', 'Handles all procurement activities', 0, @office_id, 1, 
 JSON_ARRAY(JSON_OBJECT('recCode', @office_id, 'nodeName', 'Head Office', 'parentNodeId', NULL)), 'Active', 'SYSTEM'),
(UUID(), @office_id, (SELECT RecCode FROM NodeTypes WHERE TypeName = 'Department' LIMIT 1), NULL, 'Accounts Department', 'Financial operations', 0, @office_id, 1,
 JSON_ARRAY(JSON_OBJECT('recCode', @office_id, 'nodeName', 'Head Office', 'parentNodeId', NULL)), 'Active', 'SYSTEM'),
(UUID(), @office_id, (SELECT RecCode FROM NodeTypes WHERE TypeName = 'Department' LIMIT 1), NULL, 'Administration', 'General administration', 0, @office_id, 1,
 JSON_ARRAY(JSON_OBJECT('recCode', @office_id, 'nodeName', 'Head Office', 'parentNodeId', NULL)), 'Active', 'SYSTEM');

-- Insert Office and Department Node Types if not exists
INSERT IGNORE INTO NodeTypes (RecCode, TypeName, TypeDescription, IconName, ColorCode, IsSystemType, InsertUser) VALUES
(UUID(), 'Office', 'Office Location', 'building', '#2563eb', 1, 'SYSTEM'),
(UUID(), 'Department', 'Department within Office', 'users', '#059669', 1, 'SYSTEM');

-- Performance Indexes
CREATE INDEX idx_vendors_performance ON Vendors (OverallRating DESC, OnTimeDeliveries DESC, QualityIssues ASC);
CREATE INDEX idx_items_procurement ON ItemsMaster (IsTestingRequired, IsSampleRequired, ItemStatus);
CREATE INDEX idx_locations_operational ON Locations (LocationType, IsInventoryLocation, LocationStatus);

-- ============================================================================
-- PROCUREMENT MODULE - INDENT AND RFQ TABLES
-- ============================================================================

-- Indents Master (Material Requisition)
CREATE TABLE Indents (
    RecCode VARCHAR(36) PRIMARY KEY,
    IndentNumber VARCHAR(50) NOT NULL, -- Auto-generated unique number
    ProjectNodeId VARCHAR(36) NOT NULL, -- Always project-specific
    LocationId VARCHAR(36), -- Delivery location (can be different from project)
    
    -- Indent Details
    IndentTitle VARCHAR(200) NOT NULL,
    IndentDescription TEXT,
    IndentType VARCHAR(30) DEFAULT 'Material', -- Material, Service, Both
    Priority VARCHAR(20) DEFAULT 'Normal', -- Urgent, High, Normal, Low
    
    -- Requestor Information
    RequestedBy VARCHAR(36) NOT NULL,
    RequestorDepartment VARCHAR(100),
    RequestedDate DATE NOT NULL,
    RequiredByDate DATE, -- When materials are needed
    
    -- Purpose and Justification
    PurposeOfIndent TEXT,
    WorkDescription TEXT, -- What work these materials are for
    Justification TEXT, -- Why these materials are needed
    
    -- Budget Information
    EstimatedBudget DECIMAL(15,2),
    BudgetCode VARCHAR(50), -- For budget allocation tracking
    IsBudgetApproved BIT DEFAULT 0,
    BudgetApprovedBy VARCHAR(36),
    BudgetApprovedDate TIMESTAMP NULL,
    
    -- Approval Workflow
    RequiresApproval BIT DEFAULT 1,
    ApprovalWorkflowId VARCHAR(36),
    CurrentApprovalStep INT DEFAULT 0,
    ApprovalStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, InProgress, Approved, Rejected, Cancelled
    ApprovedBy VARCHAR(36),
    ApprovedDate TIMESTAMP NULL,
    RejectionReason TEXT,
    
    -- Procurement Status
    ProcurementStatus VARCHAR(30) DEFAULT 'Open', -- Open, PartiallyProcessed, FullyProcessed, Cancelled, Closed
    TotalItemsCount INT DEFAULT 0,
    ProcessedItemsCount INT DEFAULT 0,
    
    -- Special Instructions
    DeliveryInstructions TEXT,
    QualityRequirements TEXT,
    SpecialTerms TEXT,
    
    -- Dates and Timeline
    ExpectedRFQDate DATE,
    ExpectedPODate DATE,
    ExpectedDeliveryDate DATE,
    
    -- Status and Tracking
    IndentStatus VARCHAR(20) DEFAULT 'Draft', -- Draft, Submitted, Processing, Completed, Cancelled
    IsUrgent BIT DEFAULT 0,
    
    -- Metadata
    IndentNotes TEXT,
    AttachmentCount INT DEFAULT 0,
    LastStatusUpdate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (ProjectNodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (LocationId) REFERENCES Locations(RecCode),
    FOREIGN KEY (RequestedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ApprovalWorkflowId) REFERENCES ApprovalWorkflows(RecCode),
    FOREIGN KEY (BudgetApprovedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ApprovedBy) REFERENCES Users(RecCode),
    
    UNIQUE KEY uk_indent_number (IndentNumber),
    INDEX idx_project_indents (ProjectNodeId, IndentStatus, ProcurementStatus),
    INDEX idx_requestor_indents (RequestedBy, RequestedDate DESC),
    INDEX idx_approval_status (ApprovalStatus, CurrentApprovalStep),
    INDEX idx_procurement_status (ProcurementStatus, RequiredByDate),
    INDEX idx_urgent_indents (IsUrgent, RequiredByDate),
    INDEX idx_location_indents (LocationId, IndentStatus),
    INDEX idx_budget_tracking (BudgetCode, IsBudgetApproved),
    INDEX idx_date_ranges (RequestedDate, RequiredByDate, ExpectedDeliveryDate)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Indent Items (Line items in each indent)
CREATE TABLE IndentItems (
    RecCode VARCHAR(36) PRIMARY KEY,
    IndentId VARCHAR(36) NOT NULL,
    LineNumber INT NOT NULL, -- Sequential line number within indent
    
    -- Item Information
    ItemMasterId VARCHAR(36), -- NULL if custom item not in master
    CustomItemName VARCHAR(200), -- For items not in master catalog
    CustomItemDescription TEXT,
    ItemSpecifications TEXT, -- Additional specs beyond master
    
    -- Quantity and Units
    RequiredQuantity DECIMAL(12,3) NOT NULL,
    Unit VARCHAR(20) NOT NULL,
    AlternateUnit VARCHAR(20),
    AlternateQuantity DECIMAL(12,3),
    
    -- Quality and Testing Requirements
    QualitySpecifications TEXT,
    IsTestingRequired BIT DEFAULT 0,
    TestingRequirements TEXT,
    IsSampleRequired BIT DEFAULT 0,
    SampleQuantity DECIMAL(12,3),
    
    -- Preferred Vendor and Estimates
    PreferredVendorId VARCHAR(36),
    EstimatedRate DECIMAL(15,2),
    EstimatedAmount DECIMAL(15,2),
    
    -- Technical Requirements
    TechnicalDrawingRequired BIT DEFAULT 0,
    TechnicalDrawingPath VARCHAR(500),
    BrandPreference VARCHAR(100),
    GradePreference VARCHAR(50),
    IsExactSpecRequired BIT DEFAULT 0, -- Can alternatives be considered
    
    -- Timeline
    RequiredByDate DATE,
    IsUrgentItem BIT DEFAULT 0,
    
    -- Procurement Tracking
    ProcessingStatus VARCHAR(30) DEFAULT 'Pending', -- Pending, InRFQ, Quoted, Ordered, Received, Closed
    QuantityOrdered DECIMAL(12,3) DEFAULT 0,
    QuantityReceived DECIMAL(12,3) DEFAULT 0,
    QuantityPending DECIMAL(12,3) DEFAULT 0,
    
    -- Approval
    IsApproved BIT DEFAULT 0,
    ApprovedQuantity DECIMAL(12,3),
    ApprovalNotes TEXT,
    
    -- Purpose and Justification
    PurposeOfItem TEXT,
    ConsumptionPlan TEXT, -- How will this item be used
    
    -- Metadata
    ItemNotes TEXT,
    LineItemMetadata JSON,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (IndentId) REFERENCES Indents(RecCode),
    FOREIGN KEY (ItemMasterId) REFERENCES ItemsMaster(RecCode),
    FOREIGN KEY (PreferredVendorId) REFERENCES Vendors(RecCode),
    
    UNIQUE KEY uk_indent_line (IndentId, LineNumber),
    INDEX idx_indent_items (IndentId, LineNumber),
    INDEX idx_item_master (ItemMasterId, ProcessingStatus),
    INDEX idx_processing_status (ProcessingStatus, RequiredByDate),
    INDEX idx_preferred_vendor (PreferredVendorId),
    INDEX idx_testing_requirements (IsTestingRequired, IsSampleRequired),
    INDEX idx_urgent_items (IsUrgentItem, RequiredByDate),
    INDEX idx_approval_status (IsApproved, ProcessingStatus)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- RFQ Master (Request for Quotation)
CREATE TABLE RFQs (
    RecCode VARCHAR(36) PRIMARY KEY,
    RFQNumber VARCHAR(50) NOT NULL, -- Auto-generated unique number
    RFQTitle VARCHAR(200) NOT NULL,
    RFQDescription TEXT,
    
    -- Source Information
    SourceType VARCHAR(20) DEFAULT 'Indent', -- Indent, Direct, Emergency
    SourceIndentId VARCHAR(36), -- Primary source indent
    ProjectNodeId VARCHAR(36) NOT NULL,
    LocationId VARCHAR(36), -- Delivery location
    
    -- RFQ Details
    RFQType VARCHAR(30) DEFAULT 'Material', -- Material, Service, Both
    RFQCategory VARCHAR(50), -- Civil, Electrical, Plumbing, etc.
    
    -- Timeline
    RFQDate DATE NOT NULL,
    QuotationDueDate DATE NOT NULL,
    QuotationValidityDays INT DEFAULT 30,
    
    -- Delivery Requirements
    RequiredDeliveryDate DATE,
    TentativeDeliverySchedule TEXT,
    DeliveryTerms TEXT, -- FOB, CIF, Door Delivery, etc.
    PaymentTerms TEXT, -- Net 30, Advance, etc.
    
    -- Quality and Compliance
    QualityRequirements TEXT,
    ComplianceRequirements TEXT,
    TestingRequirements TEXT,
    SampleRequirements TEXT,
    
    -- Commercial Terms
    PriceValidityPeriod INT DEFAULT 30, -- Days
    WarrantyRequirements TEXT,
    PackagingRequirements TEXT,
    TransportationRequirements TEXT,
    
    -- Status and Workflow
    RFQStatus VARCHAR(20) DEFAULT 'Draft', -- Draft, Sent, QuotationsReceived, Evaluated, Closed, Cancelled
    ApprovalStatus VARCHAR(20) DEFAULT 'Pending',
    RequiresApproval BIT DEFAULT 1,
    ApprovalWorkflowId VARCHAR(36),
    ApprovedBy VARCHAR(36),
    ApprovedDate TIMESTAMP NULL,
    
    -- Vendor Management
    TotalVendorsInvited INT DEFAULT 0,
    QuotationsReceived INT DEFAULT 0,
    EvaluationStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, InProgress, Completed
    
    -- Financial Information
    EstimatedBudget DECIMAL(15,2),
    CurrencyCode VARCHAR(3) DEFAULT 'INR',
    
    -- Special Instructions
    BiddingInstructions TEXT,
    SpecialTermsAndConditions TEXT,
    
    -- Dates
    SentDate TIMESTAMP NULL,
    ClosingDate TIMESTAMP NULL,
    EvaluationCompletedDate TIMESTAMP NULL,
    
    -- Metadata
    RFQNotes TEXT,
    AttachmentCount INT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (SourceIndentId) REFERENCES Indents(RecCode),
    FOREIGN KEY (ProjectNodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (LocationId) REFERENCES Locations(RecCode),
    FOREIGN KEY (ApprovalWorkflowId) REFERENCES ApprovalWorkflows(RecCode),
    FOREIGN KEY (ApprovedBy) REFERENCES Users(RecCode),
    
    UNIQUE KEY uk_rfq_number (RFQNumber),
    INDEX idx_source_indent (SourceIndentId),
    INDEX idx_project_rfqs (ProjectNodeId, RFQStatus),
    INDEX idx_rfq_status (RFQStatus, EvaluationStatus),
    INDEX idx_timeline (RFQDate, QuotationDueDate, RequiredDeliveryDate),
    INDEX idx_approval_status (ApprovalStatus, ApprovedDate),
    INDEX idx_vendor_response (TotalVendorsInvited, QuotationsReceived)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
alter table RFQs add TotalEstimatedValue DECIMAL(10,2) after ApprovedDate;
alter table RFQs add TotalItems INT after TotalEstimatedValue;

-- RFQ Items (Line items in each RFQ)
CREATE TABLE RFQItems (
    RecCode VARCHAR(36) PRIMARY KEY,
    RFQId VARCHAR(36) NOT NULL,
    LineNumber INT NOT NULL,
    
    -- Source Information
    SourceIndentItemId VARCHAR(36), -- If created from indent item
    ItemMasterId VARCHAR(36),
    CustomItemName VARCHAR(200),
    CustomItemDescription TEXT,
    
    -- Item Specifications
    ItemSpecifications TEXT,
    TechnicalSpecifications TEXT,
    QualityRequirements TEXT,
    
    -- Quantity Requirements
    RequiredQuantity DECIMAL(12,3) NOT NULL,
    Unit VARCHAR(20) NOT NULL,
    AlternateUnit VARCHAR(20),
    AlternateQuantity DECIMAL(12,3),
    
    -- Quality and Testing
    IsTestingRequired BIT DEFAULT 0,
    TestingDetails TEXT,
    IsSampleRequired BIT DEFAULT 0,
    SampleQuantity DECIMAL(12,3),
    SampleDeadline DATE,
    
    -- Commercial Requirements
    EstimatedRate DECIMAL(15,2),
    MaxBudgetRate DECIMAL(15,2), -- Maximum acceptable rate
    
    -- Technical Requirements
    BrandPreference VARCHAR(100),
    GradeRequirement VARCHAR(50),
    IsAlternativeAllowed BIT DEFAULT 1,
    TechnicalDrawingPath VARCHAR(500),
    
    -- Delivery Requirements
    RequiredDeliveryDate DATE,
    PartialDeliveryAllowed BIT DEFAULT 1,
    DeliveryInstructions TEXT,
    
    -- Evaluation Criteria
    EvaluationCriteria TEXT, -- Price 40%, Quality 30%, Delivery 20%, Service 10%
    
    -- Status
    ItemStatus VARCHAR(20) DEFAULT 'Active', -- Active, Cancelled, Modified
    QuotationsReceivedCount INT DEFAULT 0,
    
    -- Metadata
    ItemNotes TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (RFQId) REFERENCES RFQs(RecCode),
    FOREIGN KEY (SourceIndentItemId) REFERENCES IndentItems(RecCode),
    FOREIGN KEY (ItemMasterId) REFERENCES ItemsMaster(RecCode),
    
    UNIQUE KEY uk_rfq_line (RFQId, LineNumber),
    INDEX idx_rfq_items (RFQId, LineNumber),
    INDEX idx_source_indent_item (SourceIndentItemId),
    INDEX idx_item_master (ItemMasterId),
    INDEX idx_item_status (ItemStatus, RequiredDeliveryDate),
    INDEX idx_testing_requirements (IsTestingRequired, IsSampleRequired),
    INDEX idx_quotation_status (QuotationsReceivedCount)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- RFQ Vendors (Vendors invited for each RFQ)
CREATE TABLE RFQVendors (
    RecCode VARCHAR(36) PRIMARY KEY,
    RFQId VARCHAR(36) NOT NULL,
    VendorId VARCHAR(36) NOT NULL,
    
    -- Invitation Details
    InvitationDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    InvitedBy VARCHAR(36) NOT NULL,
    InvitationMethod VARCHAR(20) DEFAULT 'Email', -- Email, Portal, Phone, InPerson
    
    -- Vendor Response
    VendorStatus VARCHAR(20) DEFAULT 'Invited', -- Invited, Viewed, Quoted, Declined, NoResponse
    ResponseDate TIMESTAMP NULL,
    DeclineReason TEXT,
    
    -- Quotation Status
    QuotationSubmitted BIT DEFAULT 0,
    QuotationSubmittedDate TIMESTAMP NULL,
    QuotationValidUntil DATE,
    
    -- Evaluation
    EvaluationStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, InProgress, Completed, Rejected
    EvaluationScore DECIMAL(5,2), -- Overall score out of 100
    EvaluationNotes TEXT,
    EvaluatedBy VARCHAR(36),
    EvaluatedDate TIMESTAMP NULL,
    
    -- Selection Status
    IsSelected BIT DEFAULT 0,
    SelectionReason TEXT,
    IsRejected BIT DEFAULT 0,
    RejectionReason TEXT,
    
    -- Communication
    LastCommunicationDate TIMESTAMP NULL,
    CommunicationNotes TEXT,
    FollowUpRequired BIT DEFAULT 0,
    NextFollowUpDate DATE,
    
    -- Vendor Access (for provisional vendors)
    AccessToken VARCHAR(100), -- For vendor portal access
    AccessTokenExpiry TIMESTAMP NULL,
    VendorPortalAccessed BIT DEFAULT 0,
    LastAccessDate TIMESTAMP NULL,
    
    -- Metadata
    VendorNotes TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (RFQId) REFERENCES RFQs(RecCode),
    FOREIGN KEY (VendorId) REFERENCES Vendors(RecCode),
    FOREIGN KEY (InvitedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (EvaluatedBy) REFERENCES Users(RecCode),
    
    UNIQUE KEY uk_rfq_vendor (RFQId, VendorId),
    INDEX idx_rfq_vendors (RFQId, VendorStatus),
    INDEX idx_vendor_rfqs (VendorId, QuotationSubmitted),
    INDEX idx_evaluation_status (EvaluationStatus, EvaluationScore DESC),
    INDEX idx_selection_status (IsSelected, IsRejected),
    INDEX idx_communication (LastCommunicationDate, FollowUpRequired),
    INDEX idx_vendor_access (AccessToken, AccessTokenExpiry)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================================
-- TRIGGERS FOR AUTO-CALCULATIONS
-- ============================================================================

DELIMITER //

-- Trigger to update Indent totals when IndentItems change
CREATE TRIGGER trg_update_indent_totals
AFTER INSERT ON IndentItems
FOR EACH ROW
BEGIN
    UPDATE Indents 
    SET TotalItemsCount = (
        SELECT COUNT(*) 
        FROM IndentItems 
        WHERE IndentId = NEW.IndentId AND ActiveFlag = 1
    ),
    EstimatedBudget = COALESCE((
        SELECT SUM(EstimatedAmount) 
        FROM IndentItems 
        WHERE IndentId = NEW.IndentId AND ActiveFlag = 1
    ), 0)
    WHERE RecCode = NEW.IndentId;
END//

-- Trigger to update RFQ vendor counts
CREATE TRIGGER trg_update_rfq_vendor_count
AFTER INSERT ON RFQVendors
FOR EACH ROW
BEGIN
    UPDATE RFQs 
    SET TotalVendorsInvited = (
        SELECT COUNT(*) 
        FROM RFQVendors 
        WHERE RFQId = NEW.RFQId AND ActiveFlag = 1
    )
    WHERE RecCode = NEW.RFQId;
END//

-- Trigger to update quotation received count
CREATE TRIGGER trg_update_quotation_count
AFTER UPDATE ON RFQVendors
FOR EACH ROW
BEGIN
    IF NEW.QuotationSubmitted = 1 AND OLD.QuotationSubmitted = 0 THEN
        UPDATE RFQs 
        SET QuotationsReceived = (
            SELECT COUNT(*) 
            FROM RFQVendors 
            WHERE RFQId = NEW.RFQId AND QuotationSubmitted = 1 AND ActiveFlag = 1
        )
        WHERE RecCode = NEW.RFQId;
        
        -- Update item-wise quotation count
        UPDATE RFQItems 
        SET QuotationsReceivedCount = (
            SELECT COUNT(DISTINCT rv.VendorId)
            FROM RFQVendors rv
            WHERE rv.RFQId = NEW.RFQId AND rv.QuotationSubmitted = 1 AND rv.ActiveFlag = 1
        )
        WHERE RFQId = NEW.RFQId;
    END IF;
END//

DELIMITER ;

-- ============================================================================
-- PERFORMANCE INDEXES
-- ============================================================================

-- Composite indexes for common query patterns
CREATE INDEX idx_indent_workflow ON Indents (ApprovalStatus, CurrentApprovalStep, RequiredByDate);
CREATE INDEX idx_rfq_timeline ON RFQs (RFQDate, QuotationDueDate, RequiredDeliveryDate);
CREATE INDEX idx_vendor_performance_rfq ON RFQVendors (VendorId, QuotationSubmitted, EvaluationScore DESC);

-- Indexes for reporting and analytics
CREATE INDEX idx_indent_monthly ON Indents (RequestedDate, ProjectNodeId, IndentStatus);
CREATE INDEX idx_rfq_evaluation ON RFQs (EvaluationStatus, EvaluationCompletedDate);
CREATE INDEX idx_item_processing ON IndentItems (ProcessingStatus, RequiredByDate, ItemMasterId);

-- ============================================================================
-- PROCUREMENT MODULE - QUOTATION AND COMPARISON TABLES
-- ============================================================================

-- Quotations Master
CREATE TABLE Quotations (
    RecCode VARCHAR(36) PRIMARY KEY,
    QuotationNumber VARCHAR(50) NOT NULL, -- Vendor's quotation number
    RFQId VARCHAR(36) NOT NULL,
    VendorId VARCHAR(36) NOT NULL,
    
    -- Quotation Details
    QuotationDate DATE NOT NULL,
    QuotationValidUntil DATE NOT NULL,
    QuotationStatus VARCHAR(20) DEFAULT 'Active', -- Active, Expired, Withdrawn, Superseded
    RevisionNumber INT DEFAULT 1, -- For revised quotations
    ParentQuotationId VARCHAR(36), -- Reference to original if this is a revision
    
    -- Commercial Terms
    PaymentTerms TEXT,
    DeliveryTerms TEXT,
    WarrantyPeriod VARCHAR(50),
    PackagingDetails TEXT,
    TransportationDetails TEXT,
    FreightCharges DECIMAL(15,2) DEFAULT 0.00,
    PackagingCharges DECIMAL(15,2) DEFAULT 0.00,
    
    -- Delivery Information
    ProposedDeliveryDate DATE,
    DeliverySchedule TEXT, -- Detailed delivery timeline
    PartialDeliveryAllowed BIT DEFAULT 0,
    
    -- Financial Summary
    TotalAmount DECIMAL(15,2) DEFAULT 0.00,
    TotalTaxAmount DECIMAL(15,2) DEFAULT 0.00,
    GrandTotal DECIMAL(15,2) DEFAULT 0.00,
    CurrencyCode VARCHAR(3) DEFAULT 'INR',
    
    -- Evaluation Status
    EvaluationStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, InProgress, Completed, Rejected, Selected
    TechnicalScore DECIMAL(5,2) DEFAULT 0.00, -- Out of 100
    CommercialScore DECIMAL(5,2) DEFAULT 0.00,
    DeliveryScore DECIMAL(5,2) DEFAULT 0.00,
    OverallScore DECIMAL(5,2) DEFAULT 0.00,
    EvaluationNotes TEXT,
    EvaluatedBy VARCHAR(36),
    EvaluatedDate TIMESTAMP NULL,
    
    -- Sample Management
    SampleRequired BIT DEFAULT 0,
    SampleSubmitted BIT DEFAULT 0,
    SampleSubmittedDate DATE,
    SampleApprovalStatus VARCHAR(20), -- Pending, Approved, Rejected
    SampleApprovedBy VARCHAR(36),
    SampleApprovedDate DATE,
    SampleRemarks TEXT,
    
    -- Testing Management
    TestingRequired BIT DEFAULT 0,
    TestCertificateSubmitted BIT DEFAULT 0,
    TestCertificateStatus VARCHAR(20), -- Pending, Approved, Rejected
    TestCertificatePath VARCHAR(500),
    TestApprovedBy VARCHAR(36),
    TestApprovedDate DATE,
    TestRemarks TEXT,
    
    -- Selection Status
    IsSelected BIT DEFAULT 0,
    SelectionReason TEXT,
    SelectedDate TIMESTAMP NULL,
    SelectedBy VARCHAR(36),
    IsRejected BIT DEFAULT 0,
    RejectionReason TEXT,
    RejectedDate TIMESTAMP NULL,
    RejectedBy VARCHAR(36),
    
    -- Communication
    VendorNotes TEXT, -- Notes from vendor
    InternalNotes TEXT, -- Internal evaluation notes
    ClarificationSought BIT DEFAULT 0,
    ClarificationDetails TEXT,
    ClarificationResponse TEXT,
    
    -- Expiry Status (Regular column instead of generated)
    IsExpired BIT DEFAULT 0,
    
    -- Attachments
    AttachmentCount INT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (RFQId) REFERENCES RFQs(RecCode),
    FOREIGN KEY (VendorId) REFERENCES Vendors(RecCode),
    FOREIGN KEY (ParentQuotationId) REFERENCES Quotations(RecCode),
    FOREIGN KEY (EvaluatedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (SampleApprovedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (TestApprovedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (SelectedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (RejectedBy) REFERENCES Users(RecCode),
    
    UNIQUE KEY uk_quotation_number_vendor (QuotationNumber, VendorId),
    INDEX idx_rfq_quotations (RFQId, QuotationStatus, EvaluationStatus),
    INDEX idx_vendor_quotations (VendorId, QuotationDate DESC),
    INDEX idx_evaluation_status (EvaluationStatus, OverallScore DESC),
    INDEX idx_selection_status (IsSelected, IsRejected),
    INDEX idx_validity (QuotationValidUntil, IsExpired),
    INDEX idx_sample_status (SampleRequired, SampleApprovalStatus),
    INDEX idx_test_status (TestingRequired, TestCertificateStatus),
    INDEX idx_revision_tracking (ParentQuotationId, RevisionNumber)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Quotation Items (Line items in each quotation)
CREATE TABLE QuotationItems (
    RecCode VARCHAR(36) PRIMARY KEY,
    QuotationId VARCHAR(36) NOT NULL,
    RFQItemId VARCHAR(36) NOT NULL, -- Links to RFQ line item
    LineNumber INT NOT NULL,
    
    -- Item Information
    ItemDescription TEXT NOT NULL,
    OfferedSpecifications TEXT, -- What vendor is offering
    OfferedBrand VARCHAR(100),
    OfferedModel VARCHAR(100),
    OfferedGrade VARCHAR(50),
    IsExactMatch BIT DEFAULT 1, -- Does offered item match RFQ specs exactly
    AlternativeDetails TEXT, -- If offering alternative
    
    -- Quantity and Pricing
    QuotedQuantity DECIMAL(12,3) NOT NULL,
    Unit VARCHAR(20) NOT NULL,
    UnitRate DECIMAL(15,2) NOT NULL,
    TotalAmount DECIMAL(15,2) NOT NULL,
    
    -- Tax Information
    TaxRate DECIMAL(5,2) DEFAULT 0.00, -- GST percentage
    TaxAmount DECIMAL(15,2) DEFAULT 0.00,
    LineTotal DECIMAL(15,2) NOT NULL,
    
    -- Delivery Information
    DeliveryDays INT, -- Days from PO
    ProposedDeliveryDate DATE,
    PartialDeliveryAllowed BIT DEFAULT 0,
    
    -- Quality and Compliance
    WarrantyPeriod VARCHAR(50),
    ComplianceCertificates TEXT, -- BIS, ISI, etc.
    TechnicalDataSheet VARCHAR(500), -- File path
    
    -- Sample and Testing
    SampleProvided BIT DEFAULT 0,
    SampleQuantity DECIMAL(12,3),
    TestCertificateProvided BIT DEFAULT 0,
    TestCertificateDetails TEXT,
    
    -- Evaluation Scores
    TechnicalScore DECIMAL(5,2) DEFAULT 0.00,
    PriceScore DECIMAL(5,2) DEFAULT 0.00,
    DeliveryScore DECIMAL(5,2) DEFAULT 0.00,
    QualityScore DECIMAL(5,2) DEFAULT 0.00,
    ItemScore DECIMAL(5,2) DEFAULT 0.00,
    
    -- Status
    ItemStatus VARCHAR(20) DEFAULT 'Active', -- Active, Rejected, Selected
    RejectionReason TEXT,
    SelectionReason TEXT,
    
    -- Additional Costs
    FreightPerUnit DECIMAL(15,2) DEFAULT 0.00,
    PackagingPerUnit DECIMAL(15,2) DEFAULT 0.00,
    OtherCharges DECIMAL(15,2) DEFAULT 0.00,
    
    -- Notes
    VendorNotes TEXT,
    EvaluationNotes TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (QuotationId) REFERENCES Quotations(RecCode),
    FOREIGN KEY (RFQItemId) REFERENCES RFQItems(RecCode),
    
    UNIQUE KEY uk_quotation_line (QuotationId, LineNumber),
    INDEX idx_quotation_items (QuotationId, LineNumber),
    INDEX idx_rfq_item (RFQItemId, ItemStatus),
    INDEX idx_item_scores (ItemScore DESC, TechnicalScore DESC),
    INDEX idx_unit_rates (UnitRate, QuotedQuantity),
    INDEX idx_delivery_timeline (ProposedDeliveryDate, DeliveryDays)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Quotation Comparison Summary
CREATE TABLE QuotationComparisons (
    RecCode VARCHAR(36) PRIMARY KEY,
    RFQId VARCHAR(36) NOT NULL,
    ComparisonTitle VARCHAR(200) NOT NULL,
    ComparisonDescription TEXT,
    
    -- Comparison Configuration
    ComparisonCriteria JSON, -- Weightages: {"technical": 40, "price": 35, "delivery": 15, "service": 10}
    EvaluationParameters JSON, -- Detailed scoring parameters
    
    -- Status
    ComparisonStatus VARCHAR(20) DEFAULT 'InProgress', -- InProgress, Completed, Approved
    ComparisonDate DATE NOT NULL,
    CompletedDate DATE,
    
    -- Evaluation Team
    EvaluatedBy VARCHAR(36) NOT NULL, -- Primary evaluator
    ReviewedBy VARCHAR(36), -- Secondary reviewer
    ApprovedBy VARCHAR(36), -- Final approver
    EvaluationTeam JSON, -- Array of evaluator user IDs
    
    -- Results
    RecommendedVendorId VARCHAR(36), -- Top recommended vendor
    RecommendationReason TEXT,
    AlternativeVendors JSON, -- Array of backup options with reasons
    
    -- Financial Analysis
    LowestQuoteAmount DECIMAL(15,2),
    HighestQuoteAmount DECIMAL(15,2),
    AverageQuoteAmount DECIMAL(15,2),
    RecommendedQuoteAmount DECIMAL(15,2),
    CostSavings DECIMAL(15,2), -- Vs budget or highest quote
    
    -- Summary
    TotalQuotationsCompared INT DEFAULT 0,
    ComparisonSummary TEXT,
    KeyFindings TEXT,
    RiskAnalysis TEXT,
    
    -- Approval Workflow
    RequiresApproval BIT DEFAULT 1,
    ApprovalStatus VARCHAR(20) DEFAULT 'Pending',
    ApprovalWorkflowId VARCHAR(36),
    ApprovedDate TIMESTAMP NULL,
    ApprovalNotes TEXT,
    
    -- Metadata
    ComparisonNotes TEXT,
    AttachmentCount INT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (RFQId) REFERENCES RFQs(RecCode),
    FOREIGN KEY (EvaluatedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ReviewedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ApprovedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (RecommendedVendorId) REFERENCES Vendors(RecCode),
    FOREIGN KEY (ApprovalWorkflowId) REFERENCES ApprovalWorkflows(RecCode),
    
    INDEX idx_rfq_comparisons (RFQId, ComparisonStatus),
    INDEX idx_comparison_dates (ComparisonDate, CompletedDate),
    INDEX idx_evaluator (EvaluatedBy, ComparisonDate DESC),
    INDEX idx_approval_status (ApprovalStatus, ApprovedDate),
    INDEX idx_recommended_vendor (RecommendedVendorId, RecommendedQuoteAmount)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Item-wise Comparison Details
CREATE TABLE ComparisonItems (
    RecCode VARCHAR(36) PRIMARY KEY,
    ComparisonId VARCHAR(36) NOT NULL,
    RFQItemId VARCHAR(36) NOT NULL,
    
    -- Analysis Results
    TotalQuotationsReceived INT DEFAULT 0,
    LowestRate DECIMAL(15,2),
    HighestRate DECIMAL(15,2),
    AverageRate DECIMAL(15,2),
    RecommendedVendorId VARCHAR(36),
    RecommendedRate DECIMAL(15,2),
    
    -- Comparison Matrix (JSON array of vendor evaluations)
    VendorComparison JSON, -- Detailed comparison data for this item
    
    -- Technical Evaluation
    TechnicalCompliance TEXT, -- Which vendors meet technical specs
    QualityAssessment TEXT,
    
    -- Commercial Evaluation
    PriceAnalysis TEXT,
    PaymentTermsComparison TEXT,
    
    -- Delivery Evaluation
    DeliveryComparison TEXT,
    
    -- Sample/Testing Results
    SampleTestResults TEXT,
    
    -- Recommendation
    ItemRecommendation TEXT,
    RiskFactors TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (ComparisonId) REFERENCES QuotationComparisons(RecCode),
    FOREIGN KEY (RFQItemId) REFERENCES RFQItems(RecCode),
    FOREIGN KEY (RecommendedVendorId) REFERENCES Vendors(RecCode),
    
    UNIQUE KEY uk_comparison_item (ComparisonId, RFQItemId),
    INDEX idx_rfq_item_comparison (RFQItemId),
    INDEX idx_recommended_vendor (RecommendedVendorId, RecommendedRate),
    INDEX idx_rate_analysis (LowestRate, HighestRate, AverageRate)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================================
-- AUTO-EXPIRY AND SCORING TRIGGERS
-- ============================================================================

DELIMITER //

-- Trigger to auto-update quotation status based on validity
CREATE TRIGGER trg_check_quotation_expiry
BEFORE UPDATE ON Quotations
FOR EACH ROW
BEGIN
    IF NEW.QuotationValidUntil < CURRENT_DATE() AND OLD.QuotationStatus = 'Active' THEN
        SET NEW.QuotationStatus = 'Expired';
    END IF;
END//

-- Trigger to calculate quotation totals
CREATE TRIGGER trg_calculate_quotation_totals
AFTER INSERT ON QuotationItems
FOR EACH ROW
BEGIN
    UPDATE Quotations 
    SET TotalAmount = (
        SELECT COALESCE(SUM(TotalAmount), 0) 
        FROM QuotationItems 
        WHERE QuotationId = NEW.QuotationId AND ActiveFlag = 1
    ),
    TotalTaxAmount = (
        SELECT COALESCE(SUM(TaxAmount), 0) 
        FROM QuotationItems 
        WHERE QuotationId = NEW.QuotationId AND ActiveFlag = 1
    ),
    GrandTotal = (
        SELECT COALESCE(SUM(LineTotal), 0) + COALESCE(FreightCharges, 0) + COALESCE(PackagingCharges, 0)
        FROM QuotationItems qi, Quotations q
        WHERE qi.QuotationId = NEW.QuotationId AND q.RecCode = NEW.QuotationId AND qi.ActiveFlag = 1
    )
    WHERE RecCode = NEW.QuotationId;
END//

-- Trigger to update RFQ vendor status when quotation is submitted
CREATE TRIGGER trg_update_rfq_vendor_on_quotation
AFTER INSERT ON Quotations
FOR EACH ROW
BEGIN
    UPDATE RFQVendors 
    SET QuotationSubmitted = 1,
        QuotationSubmittedDate = NEW.InsertDate,
        VendorStatus = 'Quoted'
    WHERE RFQId = NEW.RFQId AND VendorId = NEW.VendorId;
END//

-- Trigger to calculate comparison summary
CREATE TRIGGER trg_update_comparison_summary
AFTER INSERT ON ComparisonItems
FOR EACH ROW
BEGIN
    UPDATE QuotationComparisons 
    SET TotalQuotationsCompared = (
        SELECT COUNT(DISTINCT q.VendorId)
        FROM Quotations q
        WHERE q.RFQId = (SELECT RFQId FROM QuotationComparisons WHERE RecCode = NEW.ComparisonId)
        AND q.EvaluationStatus = 'Completed'
        AND q.ActiveFlag = 1
    ),
    LowestQuoteAmount = (
        SELECT MIN(q.GrandTotal)
        FROM Quotations q
        WHERE q.RFQId = (SELECT RFQId FROM QuotationComparisons WHERE RecCode = NEW.ComparisonId)
        AND q.EvaluationStatus = 'Completed'
        AND q.ActiveFlag = 1
    ),
    HighestQuoteAmount = (
        SELECT MAX(q.GrandTotal)
        FROM Quotations q
        WHERE q.RFQId = (SELECT RFQId FROM QuotationComparisons WHERE RecCode = NEW.ComparisonId)
        AND q.EvaluationStatus = 'Completed'
        AND q.ActiveFlag = 1
    ),
    AverageQuoteAmount = (
        SELECT AVG(q.GrandTotal)
        FROM Quotations q
        WHERE q.RFQId = (SELECT RFQId FROM QuotationComparisons WHERE RecCode = NEW.ComparisonId)
        AND q.EvaluationStatus = 'Completed'
        AND q.ActiveFlag = 1
    )
    WHERE RecCode = NEW.ComparisonId;
END//

DELIMITER ;

-- ============================================================================
-- VIEWS FOR EASY REPORTING
-- ============================================================================

-- View for quotation comparison dashboard
CREATE VIEW vw_quotation_comparison AS
SELECT 
    q.RecCode AS QuotationId,
    q.QuotationNumber,
    q.QuotationDate,
    q.QuotationValidUntil,
    q.IsExpired,
    v.CompanyName AS VendorName,
    v.OverallRating AS VendorRating,
    r.RFQNumber,
    r.RFQTitle,
    q.GrandTotal,
    q.OverallScore,
    q.EvaluationStatus,
    q.IsSelected,
    q.IsRejected,
    DATEDIFF(q.QuotationValidUntil, CURRENT_DATE()) AS DaysToExpiry
FROM Quotations q
JOIN Vendors v ON q.VendorId = v.RecCode
JOIN RFQs r ON q.RFQId = r.RecCode
WHERE q.ActiveFlag = 1 AND v.ActiveFlag = 1 AND r.ActiveFlag = 1;

-- View for expired quotations (for cleanup/follow-up)
CREATE VIEW vw_expired_quotations AS
SELECT 
    q.RecCode,
    q.QuotationNumber,
    q.QuotationValidUntil,
    v.CompanyName AS VendorName,
    v.ContactPersonName,
    v.Email,
    v.Phone,
    r.RFQNumber,
    DATEDIFF(CURRENT_DATE(), q.QuotationValidUntil) AS DaysExpired
FROM Quotations q
JOIN Vendors v ON q.VendorId = v.RecCode
JOIN RFQs r ON q.RFQId = r.RecCode
WHERE q.IsExpired = 1 AND q.QuotationStatus = 'Active'
AND q.ActiveFlag = 1;

-- ============================================================================
-- PERFORMANCE INDEXES
-- ============================================================================

-- Indexes for quotation analysis and reporting
CREATE INDEX idx_quotation_evaluation ON Quotations (EvaluationStatus, OverallScore DESC, GrandTotal ASC);
CREATE INDEX idx_quotation_validity_check ON Quotations (QuotationValidUntil, QuotationStatus, ActiveFlag);
CREATE INDEX idx_vendor_quotation_performance ON Quotations (VendorId, QuotationDate DESC, OverallScore DESC);

-- Indexes for comparison and analysis
CREATE INDEX idx_comparison_workflow ON QuotationComparisons (ApprovalStatus, ComparisonDate DESC);
CREATE INDEX idx_item_rate_comparison ON QuotationItems (RFQItemId, UnitRate ASC, TechnicalScore DESC);

-- ============================================================================
-- PROCUREMENT MODULE - PURCHASE ORDER AND DELIVERY SCHEDULE TABLES
-- ============================================================================

-- Purchase Orders Master
CREATE TABLE PurchaseOrders (
    RecCode VARCHAR(36) PRIMARY KEY,
    PONumber VARCHAR(50) NOT NULL, -- Auto-generated unique PO number
    RFQId VARCHAR(36), -- Source RFQ (can be NULL for direct POs)
    QuotationId VARCHAR(36), -- Selected quotation (can be NULL for direct POs)
    VendorId VARCHAR(36) NOT NULL,
    ProjectNodeId VARCHAR(36) NOT NULL,
    LocationId VARCHAR(36), -- Delivery location
    
    -- PO Details
    PODate DATE NOT NULL,
    POTitle VARCHAR(200) NOT NULL,
    PODescription TEXT,
    POType VARCHAR(30) DEFAULT 'Material', -- Material, Service, Both
    
    -- Reference Information
    VendorQuotationNumber VARCHAR(50), -- Vendor's quotation reference
    VendorQuotationDate DATE,
    
    -- Commercial Terms
    PaymentTerms TEXT NOT NULL,
    DeliveryTerms TEXT NOT NULL,
    WarrantyPeriod VARCHAR(50),
    RetentionPercentage DECIMAL(5,2) DEFAULT 0.00, -- Security deposit %
    AdvancePercentage DECIMAL(5,2) DEFAULT 0.00, -- Advance payment %
    
    -- Financial Information
    SubTotal DECIMAL(15,2) DEFAULT 0.00,
    TotalTaxAmount DECIMAL(15,2) DEFAULT 0.00,
    FreightCharges DECIMAL(15,2) DEFAULT 0.00,
    PackagingCharges DECIMAL(15,2) DEFAULT 0.00,
    OtherCharges DECIMAL(15,2) DEFAULT 0.00,
    DiscountAmount DECIMAL(15,2) DEFAULT 0.00,
    GrandTotal DECIMAL(15,2) DEFAULT 0.00,
    CurrencyCode VARCHAR(3) DEFAULT 'INR',
    
    -- Delivery Information
    ExpectedDeliveryStartDate DATE,
    ExpectedDeliveryEndDate DATE,
    DeliveryInstructions TEXT,
    PartialDeliveryAllowed BIT DEFAULT 1,
    
    -- Quality Requirements
    QualityRequirements TEXT,
    TestingRequired BIT DEFAULT 0,
    TestingRequirements TEXT,
    SampleRequired BIT DEFAULT 0,
    InspectionRequired BIT DEFAULT 0,
    InspectionDetails TEXT,
    
    -- Approval Workflow
    RequiresApproval BIT DEFAULT 1,
    ApprovalWorkflowId VARCHAR(36),
    CurrentApprovalStep INT DEFAULT 0,
    ApprovalStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, InProgress, Approved, Rejected
    ApprovedBy VARCHAR(36),
    ApprovedDate TIMESTAMP NULL,
    RejectionReason TEXT,
    
    -- PO Status and Tracking
    POStatus VARCHAR(20) DEFAULT 'Draft', -- Draft, Approved, Sent, Acknowledged, InProgress, Completed, Cancelled, Closed
    VendorAcknowledgment BIT DEFAULT 0,
    VendorAcknowledgedDate TIMESTAMP NULL,
    VendorAcknowledgedBy VARCHAR(100), -- Vendor contact person
    
    -- Delivery Tracking
    TotalQuantityOrdered DECIMAL(12,3) DEFAULT 0.00,
    TotalQuantityDelivered DECIMAL(12,3) DEFAULT 0.00,
    TotalQuantityAccepted DECIMAL(12,3) DEFAULT 0.00,
    TotalQuantityRejected DECIMAL(12,3) DEFAULT 0.00,
    TotalQuantityPending DECIMAL(12,3) DEFAULT 0.00,
    DeliveryCompletionPercentage DECIMAL(5,2) DEFAULT 0.00,
    
    -- Amendment Tracking
    OriginalPOId VARCHAR(36), -- Reference to original PO if this is an amendment
    AmendmentNumber INT DEFAULT 0, -- 0 = Original, 1+ = Amendment number
    AmendmentReason TEXT,
    AmendmentType VARCHAR(30), -- Quantity, Rate, Delivery, Terms, Addition, Cancellation
    AmendmentDate DATE,
    AmendmentApprovedBy VARCHAR(36),
    
    -- Closure Information
    POClosedDate DATE,
    POClosedBy VARCHAR(36),
    ClosureReason TEXT,
    FinalSettlementAmount DECIMAL(15,2),
    
    -- Special Terms
    SpecialTermsAndConditions TEXT,
    PenaltyClause TEXT,
    LiquidatedDamages TEXT,
    ForceManjeureClause TEXT,
    
    -- Communication
    VendorContactPerson VARCHAR(100),
    VendorContactPhone VARCHAR(20),
    VendorContactEmail VARCHAR(100),
    
    -- Metadata
    PONotes TEXT,
    AttachmentCount INT DEFAULT 0,
    LastStatusUpdate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (RFQId) REFERENCES RFQs(RecCode),
    FOREIGN KEY (QuotationId) REFERENCES Quotations(RecCode),
    FOREIGN KEY (VendorId) REFERENCES Vendors(RecCode),
    FOREIGN KEY (ProjectNodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (LocationId) REFERENCES Locations(RecCode),
    FOREIGN KEY (ApprovalWorkflowId) REFERENCES ApprovalWorkflows(RecCode),
    FOREIGN KEY (ApprovedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (OriginalPOId) REFERENCES PurchaseOrders(RecCode),
    FOREIGN KEY (AmendmentApprovedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (POClosedBy) REFERENCES Users(RecCode),
    
    UNIQUE KEY uk_po_number (PONumber),
    INDEX idx_vendor_pos (VendorId, PODate DESC),
    INDEX idx_project_pos (ProjectNodeId, POStatus),
    INDEX idx_po_status (POStatus, ApprovalStatus),
    INDEX idx_approval_workflow (ApprovalStatus, CurrentApprovalStep),
    INDEX idx_delivery_tracking (DeliveryCompletionPercentage, ExpectedDeliveryEndDate),
    INDEX idx_amendment_tracking (OriginalPOId, AmendmentNumber),
    INDEX idx_po_dates (PODate, ExpectedDeliveryStartDate, ExpectedDeliveryEndDate),
    INDEX idx_vendor_acknowledgment (VendorAcknowledgment, VendorAcknowledgedDate)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Purchase Order Items
CREATE TABLE POItems (
    RecCode VARCHAR(36) PRIMARY KEY,
    POId VARCHAR(36) NOT NULL,
    LineNumber INT NOT NULL,
    
    -- Source Information
    RFQItemId VARCHAR(36), -- Source RFQ item
    QuotationItemId VARCHAR(36), -- Source quotation item
    ItemMasterId VARCHAR(36),
    
    -- Item Details
    ItemDescription TEXT NOT NULL,
    ItemSpecifications TEXT,
    TechnicalSpecifications TEXT,
    Brand VARCHAR(100),
    Model VARCHAR(100),
    Grade VARCHAR(50),
    
    -- Quantity and Units
    OrderedQuantity DECIMAL(12,3) NOT NULL,
    Unit VARCHAR(20) NOT NULL,
    UnitRate DECIMAL(15,2) NOT NULL,
    TotalAmount DECIMAL(15,2) NOT NULL,
    
    -- Tax Information
    TaxRate DECIMAL(5,2) DEFAULT 0.00,
    TaxAmount DECIMAL(15,2) DEFAULT 0.00,
    LineTotal DECIMAL(15,2) NOT NULL,
    
    -- Delivery Information
    RequiredByDate DATE,
    ExpectedDeliveryDate DATE,
    DeliveryInstructions TEXT,
    
    -- Quality Requirements
    QualitySpecifications TEXT,
    WarrantyPeriod VARCHAR(50),
    TestingRequired BIT DEFAULT 0,
    TestCertificateRequired BIT DEFAULT 0,
    InspectionRequired BIT DEFAULT 0,
    
    -- Delivery Tracking
    QuantityDelivered DECIMAL(12,3) DEFAULT 0.00,
    QuantityAccepted DECIMAL(12,3) DEFAULT 0.00,
    QuantityRejected DECIMAL(12,3) DEFAULT 0.00,
    QuantityPending DECIMAL(12,3) DEFAULT 0.00,
    DeliveryStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, PartiallyDelivered, FullyDelivered, Overdelivered
    
    -- Status
    LineStatus VARCHAR(20) DEFAULT 'Active', -- Active, Cancelled, Completed, Closed
    CancellationReason TEXT,
    CancelledDate DATE,
    CancelledBy VARCHAR(36),
    
    -- Amendment Tracking
    OriginalQuantity DECIMAL(12,3), -- For tracking quantity amendments
    OriginalRate DECIMAL(15,2), -- For tracking rate amendments
    AmendmentHistory JSON, -- Track all changes
    
    -- Notes
    ItemNotes TEXT,
    VendorNotes TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (POId) REFERENCES PurchaseOrders(RecCode),
    FOREIGN KEY (RFQItemId) REFERENCES RFQItems(RecCode),
    FOREIGN KEY (QuotationItemId) REFERENCES QuotationItems(RecCode),
    FOREIGN KEY (ItemMasterId) REFERENCES ItemsMaster(RecCode),
    FOREIGN KEY (CancelledBy) REFERENCES Users(RecCode),
    
    UNIQUE KEY uk_po_line (POId, LineNumber),
    INDEX idx_po_items (POId, LineNumber),
    INDEX idx_item_master (ItemMasterId, DeliveryStatus),
    INDEX idx_delivery_status (DeliveryStatus, RequiredByDate),
    INDEX idx_delivery_tracking (QuantityDelivered, QuantityPending),
    INDEX idx_line_status (LineStatus, CancelledDate)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- PO Delivery Schedule (Quantity-based delivery milestones)
CREATE TABLE PODeliverySchedule (
    RecCode VARCHAR(36) PRIMARY KEY,
    POItemId VARCHAR(36) NOT NULL,
    DeliverySequence INT NOT NULL, -- 1, 2, 3, etc.
    
    -- Delivery Details
    ScheduledQuantity DECIMAL(12,3) NOT NULL,
    ScheduledDeliveryDate DATE NOT NULL,
    DeliveryInstructions TEXT,
    
    -- Delivery Window
    EarliestDeliveryDate DATE,
    LatestDeliveryDate DATE,
    
    -- Status Tracking
    DeliveryStatus VARCHAR(20) DEFAULT 'Scheduled', -- Scheduled, InTransit, Delivered, Delayed, Cancelled
    ActualQuantityDelivered DECIMAL(12,3) DEFAULT 0.00,
    ActualDeliveryDate DATE,
    DeliveryVariance DECIMAL(12,3) DEFAULT 0.00, -- Actual - Scheduled
    
    -- Quality Control
    QCRequired BIT DEFAULT 0,
    QCStatus VARCHAR(20), -- Pending, Passed, Failed, Waived
    QCCompletedDate DATE,
    QCNotes TEXT,
    
    -- Acceptance
    AcceptanceStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, Accepted, Rejected, ConditionallyAccepted
    AcceptedQuantity DECIMAL(12,3) DEFAULT 0.00,
    RejectedQuantity DECIMAL(12,3) DEFAULT 0.00,
    AcceptanceDate DATE,
    AcceptedBy VARCHAR(36),
    RejectionReason TEXT,
    
    -- Delivery Logistics
    TransportMode VARCHAR(30), -- Truck, Rail, Air, Ship, Courier
    VehicleNumber VARCHAR(20),
    DriverName VARCHAR(100),
    DriverPhone VARCHAR(20),
    TransportVendor VARCHAR(200),
    AWBNumber VARCHAR(50), -- Airway Bill / Transport document number
    
    -- Delivery Confirmation
    DeliveredBy VARCHAR(100), -- Vendor representative
    ReceivedBy VARCHAR(36), -- Our staff who received
    SecurityGuardName VARCHAR(100),
    DeliveryPhotoPath VARCHAR(500),
    DeliveryTime TIME,
    
    -- Delays and Issues
    IsDelayed BIT DEFAULT 0,
    DelayReason TEXT,
    DelayDays INT DEFAULT 0,
    DelayPenalty DECIMAL(15,2) DEFAULT 0.00,
    
    -- Follow-up
    FollowUpRequired BIT DEFAULT 0,
    NextFollowUpDate DATE,
    
    -- Notes
    DeliveryNotes TEXT,
    SpecialInstructions TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (POItemId) REFERENCES POItems(RecCode),
    FOREIGN KEY (AcceptedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ReceivedBy) REFERENCES Users(RecCode),
    
    UNIQUE KEY uk_po_delivery_sequence (POItemId, DeliverySequence),
    INDEX idx_delivery_schedule (POItemId, DeliverySequence),
    INDEX idx_scheduled_dates (ScheduledDeliveryDate, DeliveryStatus),
    INDEX idx_delivery_status (DeliveryStatus, ActualDeliveryDate),
    INDEX idx_acceptance_status (AcceptanceStatus, AcceptanceDate),
    INDEX idx_delayed_deliveries (IsDelayed, DelayDays DESC),
    INDEX idx_qc_status (QCRequired, QCStatus),
    INDEX idx_follow_up (FollowUpRequired, NextFollowUpDate)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- PO Amendments (Track all changes to POs)
CREATE TABLE POAmendments (
    RecCode VARCHAR(36) PRIMARY KEY,
    OriginalPOId VARCHAR(36) NOT NULL,
    AmendedPOId VARCHAR(36) NOT NULL, -- New PO created after amendment
    AmendmentNumber INT NOT NULL,
    
    -- Amendment Details
    AmendmentDate DATE NOT NULL,
    AmendmentType VARCHAR(30) NOT NULL, -- Quantity, Rate, Delivery, Terms, Addition, Cancellation, Combined
    AmendmentReason TEXT NOT NULL,
    AmendmentDescription TEXT,
    
    -- Approval Information
    RequestedBy VARCHAR(36) NOT NULL,
    ApprovedBy VARCHAR(36),
    ApprovedDate DATE,
    ApprovalStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, Approved, Rejected
    RejectionReason TEXT,
    
    -- Financial Impact
    OriginalValue DECIMAL(15,2),
    AmendedValue DECIMAL(15,2),
    ValueVariance DECIMAL(15,2), -- Amended - Original
    ValueVariancePercentage DECIMAL(5,2),
    
    -- Timeline Impact
    OriginalDeliveryDate DATE,
    AmendedDeliveryDate DATE,
    DeliveryDateVariance INT, -- Days difference
    
    -- Change Details (JSON for flexibility)
    ChangeDetails JSON, -- Detailed breakdown of what changed
    
    -- Vendor Communication
    VendorNotified BIT DEFAULT 0,
    VendorNotifiedDate DATE,
    VendorAcceptance BIT DEFAULT 0,
    VendorAcceptanceDate DATE,
    VendorComments TEXT,
    
    -- Status
    AmendmentStatus VARCHAR(20) DEFAULT 'Draft', -- Draft, Pending, Approved, Implemented, Cancelled
    ImplementedDate DATE,
    
    -- Metadata
    AmendmentNotes TEXT,
    AttachmentCount INT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (OriginalPOId) REFERENCES PurchaseOrders(RecCode),
    FOREIGN KEY (AmendedPOId) REFERENCES PurchaseOrders(RecCode),
    FOREIGN KEY (RequestedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ApprovedBy) REFERENCES Users(RecCode),
    
    INDEX idx_original_po (OriginalPOId, AmendmentNumber),
    INDEX idx_amendment_status (AmendmentStatus, AmendmentDate DESC),
    INDEX idx_approval_status (ApprovalStatus, ApprovedDate),
    INDEX idx_amendment_type (AmendmentType, AmendmentDate DESC),
    INDEX idx_financial_impact (ValueVariance DESC, ValueVariancePercentage DESC),
    INDEX idx_vendor_response (VendorNotified, VendorAcceptance)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================================
-- TRIGGERS FOR AUTO-CALCULATIONS AND UPDATES
-- ============================================================================

DELIMITER //

-- Trigger to calculate PO totals when items are added/updated
CREATE TRIGGER trg_calculate_po_totals
AFTER INSERT ON POItems
FOR EACH ROW
BEGIN
    UPDATE PurchaseOrders 
    SET SubTotal = (
        SELECT COALESCE(SUM(TotalAmount), 0) 
        FROM POItems 
        WHERE POId = NEW.POId AND ActiveFlag = 1
    ),
    TotalTaxAmount = (
        SELECT COALESCE(SUM(TaxAmount), 0) 
        FROM POItems 
        WHERE POId = NEW.POId AND ActiveFlag = 1
    ),
    GrandTotal = (
        SELECT COALESCE(SUM(LineTotal), 0) 
        FROM POItems 
        WHERE POId = NEW.POId AND ActiveFlag = 1
    ) + COALESCE(FreightCharges, 0) + COALESCE(PackagingCharges, 0) + COALESCE(OtherCharges, 0) - COALESCE(DiscountAmount, 0),
    TotalQuantityOrdered = (
        SELECT COALESCE(SUM(OrderedQuantity), 0) 
        FROM POItems 
        WHERE POId = NEW.POId AND ActiveFlag = 1
    )
    WHERE RecCode = NEW.POId;
END//

-- Trigger to update delivery tracking when delivery schedule is updated
CREATE TRIGGER trg_update_delivery_tracking
AFTER UPDATE ON PODeliverySchedule
FOR EACH ROW
BEGIN
    DECLARE total_delivered DECIMAL(12,3);
    DECLARE total_accepted DECIMAL(12,3);
    DECLARE total_rejected DECIMAL(12,3);
    DECLARE ordered_qty DECIMAL(12,3);
    DECLARE completion_pct DECIMAL(5,2);
    
    -- Calculate totals for the PO Item
    SELECT 
        COALESCE(SUM(ActualQuantityDelivered), 0),
        COALESCE(SUM(AcceptedQuantity), 0),
        COALESCE(SUM(RejectedQuantity), 0)
    INTO total_delivered, total_accepted, total_rejected
    FROM PODeliverySchedule 
    WHERE POItemId = NEW.POItemId AND ActiveFlag = 1;
    
    -- Get ordered quantity
    SELECT OrderedQuantity INTO ordered_qty
    FROM POItems 
    WHERE RecCode = NEW.POItemId;
    
    -- Calculate completion percentage
    SET completion_pct = CASE 
        WHEN ordered_qty > 0 THEN (total_delivered / ordered_qty) * 100 
        ELSE 0 
    END;
    
    -- Update PO Item
    UPDATE POItems 
    SET QuantityDelivered = total_delivered,
        QuantityAccepted = total_accepted,
        QuantityRejected = total_rejected,
        QuantityPending = ordered_qty - total_delivered,
        DeliveryStatus = CASE 
            WHEN total_delivered = 0 THEN 'Pending'
            WHEN total_delivered < ordered_qty THEN 'PartiallyDelivered'
            WHEN total_delivered = ordered_qty THEN 'FullyDelivered'
            WHEN total_delivered > ordered_qty THEN 'Overdelivered'
            ELSE 'Pending'
        END
    WHERE RecCode = NEW.POItemId;
    
    -- Update PO Master
    UPDATE PurchaseOrders 
    SET TotalQuantityDelivered = (
        SELECT COALESCE(SUM(QuantityDelivered), 0) 
        FROM POItems 
        WHERE POId = (SELECT POId FROM POItems WHERE RecCode = NEW.POItemId)
        AND ActiveFlag = 1
    ),
    TotalQuantityAccepted = (
        SELECT COALESCE(SUM(QuantityAccepted), 0) 
        FROM POItems 
        WHERE POId = (SELECT POId FROM POItems WHERE RecCode = NEW.POItemId)
        AND ActiveFlag = 1
    ),
    TotalQuantityRejected = (
        SELECT COALESCE(SUM(QuantityRejected), 0) 
        FROM POItems 
        WHERE POId = (SELECT POId FROM POItems WHERE RecCode = NEW.POItemId)
        AND ActiveFlag = 1
    ),
    TotalQuantityPending = (
        SELECT COALESCE(SUM(QuantityPending), 0) 
        FROM POItems 
        WHERE POId = (SELECT POId FROM POItems WHERE RecCode = NEW.POItemId)
        AND ActiveFlag = 1
    ),
    DeliveryCompletionPercentage = (
        SELECT AVG(
            CASE 
                WHEN OrderedQuantity > 0 THEN (QuantityDelivered / OrderedQuantity) * 100 
                ELSE 0 
            END
        )
        FROM POItems 
        WHERE POId = (SELECT POId FROM POItems WHERE RecCode = NEW.POItemId)
        AND ActiveFlag = 1
    )
    WHERE RecCode = (SELECT POId FROM POItems WHERE RecCode = NEW.POItemId);
END//

-- Trigger to update RFQ and Indent status when PO is created
CREATE TRIGGER trg_update_source_status_on_po
AFTER INSERT ON PurchaseOrders
FOR EACH ROW
BEGIN
    -- Update RFQ status
    IF NEW.RFQId IS NOT NULL THEN
        UPDATE RFQs 
        SET RFQStatus = 'Closed'
        WHERE RecCode = NEW.RFQId;
    END IF;
    
    -- Update Indent items processing status
    UPDATE IndentItems 
    SET ProcessingStatus = 'Ordered',
        QuantityOrdered = QuantityOrdered + (
            SELECT COALESCE(SUM(poi.OrderedQuantity), 0)
            FROM POItems poi
            JOIN RFQItems ri ON poi.RFQItemId = ri.RecCode
            WHERE poi.POId = NEW.RecCode 
            AND ri.SourceIndentItemId = IndentItems.RecCode
        )
    WHERE RecCode IN (
        SELECT DISTINCT ri.SourceIndentItemId
        FROM POItems poi
        JOIN RFQItems ri ON poi.RFQItemId = ri.RecCode
        WHERE poi.POId = NEW.RecCode
        AND ri.SourceIndentItemId IS NOT NULL
    );
END//

DELIMITER ;

-- ============================================================================
-- VIEWS FOR REPORTING AND DASHBOARDS
-- ============================================================================

-- PO Summary View
CREATE VIEW vw_po_summary AS
SELECT 
    po.RecCode AS POId,
    po.PONumber,
    po.PODate,
    po.POStatus,
    po.ApprovalStatus,
    v.CompanyName AS VendorName,
    pn.NodeName AS ProjectName,
    po.GrandTotal,
    po.DeliveryCompletionPercentage,
    po.ExpectedDeliveryStartDate,
    po.ExpectedDeliveryEndDate,
    po.VendorAcknowledgment,
    CASE 
        WHEN po.ExpectedDeliveryEndDate < CURRENT_DATE() AND po.DeliveryCompletionPercentage < 100 THEN 'Overdue'
        WHEN po.ExpectedDeliveryEndDate <= DATE_ADD(CURRENT_DATE(), INTERVAL 7 DAY) AND po.DeliveryCompletionPercentage < 100 THEN 'Due Soon'
        ELSE 'On Track'
    END AS DeliveryStatus
FROM PurchaseOrders po
JOIN Vendors v ON po.VendorId = v.RecCode
JOIN ProjectNodes pn ON po.ProjectNodeId = pn.RecCode
WHERE po.ActiveFlag = 1;

-- Delivery Schedule Dashboard View
CREATE VIEW vw_delivery_dashboard AS
SELECT 
    pds.RecCode AS ScheduleId,
    po.PONumber,
    poi.LineNumber,
    poi.ItemDescription,
    pds.DeliverySequence,
    pds.ScheduledQuantity,
    pds.ScheduledDeliveryDate,
    pds.ActualQuantityDelivered,
    pds.ActualDeliveryDate,
    pds.DeliveryStatus,
    pds.AcceptanceStatus,
    v.CompanyName AS VendorName,
    pn.NodeName AS ProjectName,
    DATEDIFF(pds.ActualDeliveryDate, pds.ScheduledDeliveryDate) AS DeliveryVarianceDays,
    CASE 
        WHEN pds.ScheduledDeliveryDate < CURRENT_DATE() AND pds.DeliveryStatus = 'Scheduled' THEN 'Overdue'
        WHEN pds.ScheduledDeliveryDate <= DATE_ADD(CURRENT_DATE(), INTERVAL 3 DAY) AND pds.DeliveryStatus = 'Scheduled' THEN 'Due Soon'
        ELSE 'On Track'
    END AS DeliveryAlertStatus
FROM PODeliverySchedule pds
JOIN POItems poi ON pds.POItemId = poi.RecCode
JOIN PurchaseOrders po ON poi.POId = po.RecCode
JOIN Vendors v ON po.VendorId = v.RecCode
JOIN ProjectNodes pn ON po.ProjectNodeId = pn.RecCode
WHERE pds.ActiveFlag = 1 AND poi.ActiveFlag = 1 AND po.ActiveFlag = 1;

-- ============================================================================
-- PERFORMANCE INDEXES
-- ============================================================================

-- Indexes for PO workflow and tracking
CREATE INDEX idx_po_workflow ON PurchaseOrders (POStatus, ApprovalStatus, PODate DESC);
CREATE INDEX idx_po_delivery_tracking ON PurchaseOrders (DeliveryCompletionPercentage, ExpectedDeliveryEndDate);
CREATE INDEX idx_po_vendor_performance ON PurchaseOrders (VendorId, PODate DESC, DeliveryCompletionPercentage DESC);

-- Indexes for delivery schedule tracking
CREATE INDEX idx_delivery_alerts ON PODeliverySchedule (ScheduledDeliveryDate, DeliveryStatus, ActiveFlag);
-- CREATE INDEX idx_overdue_deliveries ON PODeliverySchedule (ScheduledDeliveryDate, DeliveryStatus) 
--    WHERE ScheduledDeliveryDate < CURRENT_DATE() AND DeliveryStatus = 'Scheduled';

-- Indexes for amendment tracking
CREATE INDEX idx_amendment_workflow ON POAmendments (AmendmentStatus, AmendmentDate DESC);
CREATE INDEX idx_po_amendment_history ON POAmendments (OriginalPOId, AmendmentNumber DESC);

-- ============================================================================
-- PROCUREMENT MODULE - GRN AND RETURNS TABLES
-- ============================================================================

-- Goods Receipt Note (GRN) Master
CREATE TABLE GRNs (
    RecCode VARCHAR(36) PRIMARY KEY,
    GRNNumber VARCHAR(50) NOT NULL, -- Auto-generated unique GRN number
    GRNQRCode VARCHAR(100) GENERATED ALWAYS AS (CONCAT('GRN-', RecCode)) STORED, -- QR Code format
    POId VARCHAR(36) NOT NULL,
    VendorId VARCHAR(36) NOT NULL,
    LocationId VARCHAR(36) NOT NULL, -- Receiving location
    ProjectNodeId VARCHAR(36) NOT NULL,
    
    -- GRN Details
    GRNDate DATE NOT NULL,
    GRNTime TIME NOT NULL,
    GRNType VARCHAR(20) DEFAULT 'Full', -- Full, Partial, Excess, Emergency
    DeliveryNote VARCHAR(50), -- Vendor's delivery note/challan number
    InvoiceNumber VARCHAR(50),
    InvoiceDate DATE,
    TransportDocumentNumber VARCHAR(50), -- LR/AWB number
    
    -- Delivery Information
    VehicleNumber VARCHAR(20) NOT NULL,
    DriverName VARCHAR(100),
    DriverPhone VARCHAR(20),
    TransportVendor VARCHAR(200),
    DeliveryMode VARCHAR(30), -- Truck, Tempo, Auto, Manual, Crane, etc.
    
    -- Security Guard Information (Mobile App Integration)
    SecurityGuardName VARCHAR(100) NOT NULL,
    SecurityGuardPhone VARCHAR(20),
    SecurityGuardId VARCHAR(50),
    DeliveryTimeIn TIME,
    DeliveryTimeOut TIME,
    SecurityRemarks TEXT,
    
    -- Photo Documentation
    DeliveryPhotoCount INT DEFAULT 0,
    VehiclePhotoPath VARCHAR(500),
    MaterialPhotoPath VARCHAR(500),
    DocumentPhotoPath VARCHAR(500),
    SecurityCheckPhotoPath VARCHAR(500),
    
    -- GPS and Device Information
    DeliveryLatitude DECIMAL(10,8),
    DeliveryLongitude DECIMAL(11,8),
    GeoLocation VARCHAR(200), -- Readable address
    MobileDeviceId VARCHAR(100),
    AppVersion VARCHAR(20),
    
    -- Quality Control and Inspection
    QCRequired BIT DEFAULT 0,
    QCStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, InProgress, Passed, Failed, PartiallyPassed
    QCStartedDate TIMESTAMP NULL,
    QCCompletedDate TIMESTAMP NULL,
    QCInspectorId VARCHAR(36),
    OverallQCResult VARCHAR(20), -- Pass, Fail, ConditionalPass
    QCRemarks TEXT,
    QCCertificatePath VARCHAR(500),
    
    -- Testing Requirements
    TestingRequired BIT DEFAULT 0,
    TestingStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, Scheduled, InProgress, Completed, Failed
    TestingScheduledDate DATE,
    TestingCompletedDate DATE,
    TestCertificateReceived BIT DEFAULT 0,
    TestCertificatePath VARCHAR(500),
    TestResults TEXT,
    TestingRemarks TEXT,
    
    -- Acceptance Status
    GRNStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, PartiallyAccepted, FullyAccepted, Rejected, UnderReview
    AcceptanceDate DATE,
    AcceptedBy VARCHAR(36),
    RejectionReason TEXT,
    ConditionalAcceptanceTerms TEXT,
    
    -- Financial Information
    TotalInvoiceAmount DECIMAL(15,2),
    TotalAcceptedAmount DECIMAL(15,2),
    TotalRejectedAmount DECIMAL(15,2),
    FreightCharges DECIMAL(15,2) DEFAULT 0.00,
    UnloadingCharges DECIMAL(15,2) DEFAULT 0.00,
    OtherCharges DECIMAL(15,2) DEFAULT 0.00,
    TotalCharges DECIMAL(15,2) DEFAULT 0.00,
    
    -- Quantity Summary
    TotalOrderedQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalReceivedQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalAcceptedQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalRejectedQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalExcessQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalShortageQuantity DECIMAL(12,3) DEFAULT 0.00,
    
    -- Delivery Performance
    ScheduledDeliveryDate DATE,
    ActualDeliveryDate DATE,
    DeliveryVarianceDays INT,
    IsDelayed BIT DEFAULT 0,
    DelayReason TEXT,
    DeliveryRating DECIMAL(3,2) DEFAULT 0.00, -- 1-5 rating
    
    -- Approval Workflow
    RequiresApproval BIT DEFAULT 1,
    ApprovalStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, Approved, Rejected
    ApprovedBy VARCHAR(36),
    ApprovedDate TIMESTAMP NULL,
    ApprovalRemarks TEXT,
    
    -- Storage and Inventory
    StorageLocationDetails TEXT,
    StorageInstructions TEXT,
    MaterialHandlingNotes TEXT,
    InventoryUpdated BIT DEFAULT 0,
    InventoryUpdateDate TIMESTAMP NULL,
    
    -- Communication and Follow-up
    VendorNotified BIT DEFAULT 0,
    VendorNotificationDate TIMESTAMP NULL,
    VendorResponse TEXT,
    FollowUpRequired BIT DEFAULT 0,
    NextFollowUpDate DATE,
    
    -- Metadata
    GRNNotes TEXT,
    InternalRemarks TEXT,
    AttachmentCount INT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (POId) REFERENCES PurchaseOrders(RecCode),
    FOREIGN KEY (VendorId) REFERENCES Vendors(RecCode),
    FOREIGN KEY (LocationId) REFERENCES Locations(RecCode),
    FOREIGN KEY (ProjectNodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (QCInspectorId) REFERENCES Users(RecCode),
    FOREIGN KEY (AcceptedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ApprovedBy) REFERENCES Users(RecCode),
    
    UNIQUE KEY uk_grn_number (GRNNumber),
    UNIQUE KEY uk_grn_qr (GRNQRCode),
    INDEX idx_po_grns (POId, GRNDate DESC),
    INDEX idx_vendor_grns (VendorId, GRNDate DESC),
    INDEX idx_location_grns (LocationId, GRNDate DESC),
    INDEX idx_grn_status (GRNStatus, QCStatus, TestingStatus),
    INDEX idx_delivery_performance (ActualDeliveryDate, IsDelayed),
    INDEX idx_security_guard (SecurityGuardName, GRNDate),
    INDEX idx_qc_workflow (QCRequired, QCStatus, QCCompletedDate),
    INDEX idx_testing_workflow (TestingRequired, TestingStatus, TestingCompletedDate),
    INDEX idx_approval_workflow (ApprovalStatus, ApprovedDate),
    INDEX idx_geo_location (DeliveryLatitude, DeliveryLongitude)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- GRN Items (Line items with individual QR codes)
CREATE TABLE GRNItems (
    RecCode VARCHAR(36) PRIMARY KEY,
    GRNItemQRCode VARCHAR(100) GENERATED ALWAYS AS (CONCAT('GRNITEM-', RecCode)) STORED, -- Individual QR Code
    GRNId VARCHAR(36) NOT NULL,
    POItemId VARCHAR(36) NOT NULL,
    DeliveryScheduleId VARCHAR(36), -- Link to specific delivery schedule if applicable
    LineNumber INT NOT NULL,
    
    -- Item Information
    ItemMasterId VARCHAR(36),
    ItemDescription TEXT NOT NULL,
    ItemSpecifications TEXT,
    ReceivedSpecifications TEXT, -- What was actually received
    
    -- Quantity Information
    OrderedQuantity DECIMAL(12,3) NOT NULL,
    ReceivedQuantity DECIMAL(12,3) NOT NULL,
    AcceptedQuantity DECIMAL(12,3) DEFAULT 0.00,
    RejectedQuantity DECIMAL(12,3) DEFAULT 0.00,
    ExcessQuantity DECIMAL(12,3) DEFAULT 0.00, -- Over delivery
    ShortageQuantity DECIMAL(12,3) DEFAULT 0.00, -- Under delivery
    Unit VARCHAR(20) NOT NULL,
    
    -- Quality and Specifications Compliance
    SpecificationCompliance VARCHAR(20) DEFAULT 'Pending', -- Compliant, NonCompliant, PartiallyCompliant, Pending
    QualityGrade VARCHAR(20), -- A, B, C or Pass, Fail
    VisualInspectionResult VARCHAR(20), -- Pass, Fail, Acceptable, NotAcceptable
    DimensionalCheck VARCHAR(20), -- Pass, Fail, NA
    PackagingCondition VARCHAR(20), -- Good, Damaged, Poor
    
    -- Brand and Material Details
    ReceivedBrand VARCHAR(100),
    ReceivedModel VARCHAR(100),
    ReceivedGrade VARCHAR(50),
    ManufacturingDate DATE,
    BatchNumber VARCHAR(50),
    SerialNumbers TEXT, -- For serialized items
    ExpiryDate DATE, -- For items with shelf life
    
    -- Testing and Certification
    TestingRequired BIT DEFAULT 0,
    TestCertificateRequired BIT DEFAULT 0,
    TestCertificateReceived BIT DEFAULT 0,
    TestCertificateNumber VARCHAR(50),
    TestCertificatePath VARCHAR(500),
    TestResults TEXT,
    TestStatus VARCHAR(20), -- Pass, Fail, Pending, NA
    
    -- Acceptance Decision
    AcceptanceStatus VARCHAR(20) DEFAULT 'Pending', -- Accepted, Rejected, ConditionallyAccepted, Pending
    AcceptanceDate DATE,
    AcceptedBy VARCHAR(36),
    RejectionReason TEXT,
    ConditionalAcceptanceConditions TEXT,
    
    -- Storage and Tracking
    StorageLocation VARCHAR(100), -- Rack/Bin/Area where stored
    StorageBatch VARCHAR(50), -- Internal batch for tracking
    IsQRTrackingEnabled BIT DEFAULT 0,
    QRTrackingDetails JSON, -- Additional tracking metadata
    
    -- Pricing Information
    InvoicedRate DECIMAL(15,2),
    InvoicedAmount DECIMAL(15,2),
    AcceptedValue DECIMAL(15,2),
    RejectedValue DECIMAL(15,2),
    
    -- Quality Issues and Defects
    DefectDetails TEXT,
    DefectPhotos VARCHAR(500),
    QualityIssueCategory VARCHAR(50), -- Dimensional, Visual, Material, Packaging, Documentation
    SeverityLevel VARCHAR(20), -- Critical, Major, Minor
    
    -- Vendor Information
    VendorBatchNumber VARCHAR(50),
    VendorInvoiceLineNumber INT,
    
    -- Return Processing
    IsMarkedForReturn BIT DEFAULT 0,
    ReturnReason TEXT,
    ReturnQuantity DECIMAL(12,3) DEFAULT 0.00,
    ReturnInitiatedDate DATE,
    
    -- Notes and Remarks
    InspectorNotes TEXT,
    VendorNotes TEXT,
    ItemRemarks TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (GRNId) REFERENCES GRNs(RecCode),
    FOREIGN KEY (POItemId) REFERENCES POItems(RecCode),
    FOREIGN KEY (DeliveryScheduleId) REFERENCES PODeliverySchedule(RecCode),
    FOREIGN KEY (ItemMasterId) REFERENCES ItemsMaster(RecCode),
    FOREIGN KEY (AcceptedBy) REFERENCES Users(RecCode),
    
    UNIQUE KEY uk_grn_line (GRNId, LineNumber),
    UNIQUE KEY uk_grn_item_qr (GRNItemQRCode),
    INDEX idx_grn_items (GRNId, LineNumber),
    INDEX idx_po_item_grn (POItemId, AcceptanceStatus),
    INDEX idx_acceptance_status (AcceptanceStatus, AcceptanceDate),
    INDEX idx_quality_compliance (SpecificationCompliance, QualityGrade),
    INDEX idx_testing_status (TestingRequired, TestStatus),
    INDEX idx_qr_tracking (IsQRTrackingEnabled),
    INDEX idx_return_tracking (IsMarkedForReturn, ReturnInitiatedDate),
    INDEX idx_defect_tracking (QualityIssueCategory, SeverityLevel),
    INDEX idx_storage_location (StorageLocation, StorageBatch)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Returns Master (For both GRN and Issue Returns)
CREATE TABLE Returns (
    RecCode VARCHAR(36) PRIMARY KEY,
    ReturnNumber VARCHAR(50) NOT NULL, -- Auto-generated return number
    ReturnType VARCHAR(20) NOT NULL, -- GRNReturn, IssueReturn, StockReturn
    
    -- Source Information
    SourceGRNId VARCHAR(36), -- For GRN returns
    SourceIssueId VARCHAR(36), -- For issue returns (will be created later)
    SourcePOId VARCHAR(36),
    VendorId VARCHAR(36), -- For vendor returns
    
    -- Return Details
    ReturnDate DATE NOT NULL,
    ReturnReason VARCHAR(50) NOT NULL, -- QualityIssue, Defective, OverDelivery, WrongItem, Damaged, Expired, etc.
    ReturnCategory VARCHAR(30), -- Technical, Commercial, Quality, Quantity, Documentation
    ReturnDescription TEXT,
    DetailedReason TEXT,
    
    -- Location Information
    ReturnFromLocationId VARCHAR(36) NOT NULL,
    ReturnToLocationId VARCHAR(36), -- Where material goes back (vendor, scrap, etc.)
    ProjectNodeId VARCHAR(36),
    
    -- Quality Classification
    IsQualityReturn BIT DEFAULT 0, -- Quality-related return (doesn't impact inventory immediately)
    RequiresScrapApproval BIT DEFAULT 0,
    ScrapApprovalStatus VARCHAR(20), -- Pending, Approved, Rejected
    ScrapApprovedBy VARCHAR(36),
    ScrapApprovedDate DATE,
    
    -- Return Status
    ReturnStatus VARCHAR(20) DEFAULT 'Initiated', -- Initiated, Approved, InTransit, Completed, Cancelled
    ReturnInitiatedBy VARCHAR(36) NOT NULL,
    ReturnApprovedBy VARCHAR(36),
    ReturnApprovedDate DATE,
    
    -- Vendor Communication
    VendorNotified BIT DEFAULT 0,
    VendorNotificationDate DATE,
    VendorAcceptance BIT DEFAULT 0,
    VendorAcceptanceDate DATE,
    VendorResponse TEXT,
    DebitNoteNumber VARCHAR(50),
    DebitNoteDate DATE,
    CreditNoteReceived BIT DEFAULT 0,
    CreditNoteNumber VARCHAR(50),
    CreditNoteDate DATE,
    
    -- Financial Impact
    TotalReturnValue DECIMAL(15,2) DEFAULT 0.00,
    TransportationCost DECIMAL(15,2) DEFAULT 0.00,
    HandlingCharges DECIMAL(15,2) DEFAULT 0.00,
    PenaltyAmount DECIMAL(15,2) DEFAULT 0.00,
    NetReturnValue DECIMAL(15,2) DEFAULT 0.00,
    
    -- Replacement Information
    ReplacementRequired BIT DEFAULT 0,
    ReplacementPOId VARCHAR(36), -- New PO for replacement
    ReplacementDeadline DATE,
    ReplacementReceived BIT DEFAULT 0,
    ReplacementReceivedDate DATE,
    
    -- Transport and Logistics
    ReturnVehicleNumber VARCHAR(20),
    ReturnDriverName VARCHAR(100),
    ReturnDriverPhone VARCHAR(20),
    PickupScheduledDate DATE,
    ActualPickupDate DATE,
    DeliveredToVendorDate DATE,
    TransportDocumentNumber VARCHAR(50),
    
    -- Photo Documentation
    ReturnPhotoCount INT DEFAULT 0,
    DefectPhotoPaths TEXT, -- Comma-separated photo paths
    PackagingPhotoPaths TEXT,
    TransportPhotoPaths TEXT,
    
    -- Follow-up and Resolution
    FollowUpRequired BIT DEFAULT 1,
    NextFollowUpDate DATE,
    ResolutionStatus VARCHAR(20) DEFAULT 'Open', -- Open, InProgress, Resolved, Escalated
    ResolutionDate DATE,
    ResolutionNotes TEXT,
    
    -- Vendor Performance Impact
    AffectsVendorRating BIT DEFAULT 1,
    VendorRatingImpact DECIMAL(3,2) DEFAULT 0.00, -- Negative impact score
    
    -- Metadata
    ReturnNotes TEXT,
    InternalRemarks TEXT,
    AttachmentCount INT DEFAULT 0,
    LessonsLearned TEXT, -- For future prevention
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (SourceGRNId) REFERENCES GRNs(RecCode),
    FOREIGN KEY (SourcePOId) REFERENCES PurchaseOrders(RecCode),
    FOREIGN KEY (VendorId) REFERENCES Vendors(RecCode),
    FOREIGN KEY (ReturnFromLocationId) REFERENCES Locations(RecCode),
    FOREIGN KEY (ReturnToLocationId) REFERENCES Locations(RecCode),
    FOREIGN KEY (ProjectNodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (ReturnInitiatedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ReturnApprovedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ScrapApprovedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ReplacementPOId) REFERENCES PurchaseOrders(RecCode),
    
    UNIQUE KEY uk_return_number (ReturnNumber),
    INDEX idx_return_type (ReturnType, ReturnStatus),
    INDEX idx_source_grn (SourceGRNId, ReturnDate DESC),
    INDEX idx_vendor_returns (VendorId, ReturnDate DESC, ReturnReason),
    INDEX idx_quality_returns (IsQualityReturn, RequiresScrapApproval),
    INDEX idx_return_status (ReturnStatus, ResolutionStatus),
    INDEX idx_vendor_communication (VendorNotified, VendorAcceptance),
    INDEX idx_replacement_tracking (ReplacementRequired, ReplacementReceived),
    INDEX idx_follow_up (FollowUpRequired, NextFollowUpDate),
    INDEX idx_location_returns (ReturnFromLocationId, ReturnDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Return Items (Line items for returns)
CREATE TABLE ReturnItems (
    RecCode VARCHAR(36) PRIMARY KEY,
    ReturnId VARCHAR(36) NOT NULL,
    LineNumber INT NOT NULL,
    
    -- Source Item Information
    SourceGRNItemId VARCHAR(36), -- For GRN returns
    SourceIssueItemId VARCHAR(36), -- For issue returns (will be created later)
    ItemMasterId VARCHAR(36),
    
    -- Item Details
    ItemDescription TEXT NOT NULL,
    ItemSpecifications TEXT,
    
    -- Quantity Information
    OriginalQuantity DECIMAL(12,3) NOT NULL, -- Originally received/issued
    ReturnQuantity DECIMAL(12,3) NOT NULL,
    Unit VARCHAR(20) NOT NULL,
    
    -- Quality and Condition
    ReturnCondition VARCHAR(20) NOT NULL, -- Good, Damaged, Defective, Expired, Unusable
    DefectDescription TEXT,
    QualityIssueDetails TEXT,
    
    -- Identification Information
    BatchNumber VARCHAR(50),
    SerialNumbers TEXT,
    QRCode VARCHAR(100), -- Reference to original QR code
    
    -- Financial Information
    OriginalRate DECIMAL(15,2),
    ReturnValue DECIMAL(15,2),
    
    -- Return Decision
    ReturnDisposition VARCHAR(30) NOT NULL, -- ReturnToVendor, Scrap, Repair, Rework, UseAsIs
    DispositionReason TEXT,
    DispositionApprovedBy VARCHAR(36),
    DispositionDate DATE,
    
    -- Replacement Information
    ReplacementRequired BIT DEFAULT 0,
    ReplacementQuantity DECIMAL(12,3) DEFAULT 0.00,
    ReplacementReceived BIT DEFAULT 0,
    ReplacementGRNItemId VARCHAR(36), -- Link to replacement GRN item
    
    -- Photo Evidence
    DefectPhotoPath VARCHAR(500),
    ConditionPhotoPath VARCHAR(500),
    
    -- Notes
    ItemReturnNotes TEXT,
    InspectorRemarks TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (ReturnId) REFERENCES Returns(RecCode),
    FOREIGN KEY (SourceGRNItemId) REFERENCES GRNItems(RecCode),
    FOREIGN KEY (ItemMasterId) REFERENCES ItemsMaster(RecCode),
    FOREIGN KEY (DispositionApprovedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ReplacementGRNItemId) REFERENCES GRNItems(RecCode),
    
    UNIQUE KEY uk_return_line (ReturnId, LineNumber),
    INDEX idx_return_items (ReturnId, LineNumber),
    INDEX idx_source_grn_item (SourceGRNItemId),
    INDEX idx_return_condition (ReturnCondition, ReturnDisposition),
    INDEX idx_replacement_tracking (ReplacementRequired, ReplacementReceived),
    INDEX idx_item_master (ItemMasterId, ReturnQuantity),
    INDEX idx_qr_tracking (QRCode)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================================
-- TRIGGERS FOR AUTO-CALCULATIONS AND QR CODE MANAGEMENT
-- ============================================================================

DELIMITER //

-- Trigger to update GRN totals when GRN items are added/updated
CREATE TRIGGER trg_calculate_grn_totals
AFTER INSERT ON GRNItems
FOR EACH ROW
BEGIN
    UPDATE GRNs 
    SET TotalReceivedQuantity = (
        SELECT COALESCE(SUM(ReceivedQuantity), 0) 
        FROM GRNItems 
        WHERE GRNId = NEW.GRNId AND ActiveFlag = 1
    ),
    TotalAcceptedQuantity = (
        SELECT COALESCE(SUM(AcceptedQuantity), 0) 
        FROM GRNItems 
        WHERE GRNId = NEW.GRNId AND ActiveFlag = 1
    ),
    TotalRejectedQuantity = (
        SELECT COALESCE(SUM(RejectedQuantity), 0) 
        FROM GRNItems 
        WHERE GRNId = NEW.GRNId AND ActiveFlag = 1
    ),
    TotalExcessQuantity = (
        SELECT COALESCE(SUM(ExcessQuantity), 0) 
        FROM GRNItems 
        WHERE GRNId = NEW.GRNId AND ActiveFlag = 1
    ),
    TotalShortageQuantity = (
        SELECT COALESCE(SUM(ShortageQuantity), 0) 
        FROM GRNItems 
        WHERE GRNId = NEW.GRNId AND ActiveFlag = 1
    ),
    TotalAcceptedAmount = (
        SELECT COALESCE(SUM(AcceptedValue), 0) 
        FROM GRNItems 
        WHERE GRNId = NEW.GRNId AND ActiveFlag = 1
    ),
    TotalRejectedAmount = (
        SELECT COALESCE(SUM(RejectedValue), 0) 
        FROM GRNItems 
        WHERE GRNId = NEW.GRNId AND ActiveFlag = 1
    )
    WHERE RecCode = NEW.GRNId;
END//

-- Trigger to update PO delivery schedule when GRN is created
CREATE TRIGGER trg_update_delivery_schedule_on_grn
AFTER INSERT ON GRNItems
FOR EACH ROW
BEGIN
    -- Update the delivery schedule if linked
    IF NEW.DeliveryScheduleId IS NOT NULL THEN
        UPDATE PODeliverySchedule 
        SET ActualQuantityDelivered = NEW.ReceivedQuantity,
            ActualDeliveryDate = (SELECT GRNDate FROM GRNs WHERE RecCode = NEW.GRNId),
            DeliveryStatus = CASE 
                WHEN NEW.ReceivedQuantity >= ScheduledQuantity THEN 'Delivered'
                WHEN NEW.ReceivedQuantity > 0 THEN 'PartiallyDelivered'
                ELSE 'Scheduled'
            END,
            AcceptedQuantity = NEW.AcceptedQuantity,
            RejectedQuantity = NEW.RejectedQuantity,
            AcceptanceStatus = NEW.AcceptanceStatus,
            AcceptanceDate = NEW.AcceptanceDate,
            ReceivedBy = NEW.AcceptedBy
        WHERE RecCode = NEW.DeliveryScheduleId;
    END IF;
    
    -- Update PO Item delivery status
    UPDATE POItems 
    SET QuantityDelivered = QuantityDelivered + NEW.ReceivedQuantity,
        QuantityAccepted = QuantityAccepted + NEW.AcceptedQuantity,
        QuantityRejected = QuantityRejected + NEW.RejectedQuantity,
        QuantityPending = OrderedQuantity - (QuantityDelivered + NEW.ReceivedQuantity),
        DeliveryStatus = CASE 
            WHEN (QuantityDelivered + NEW.ReceivedQuantity) >= OrderedQuantity THEN 'FullyDelivered'
            WHEN (QuantityDelivered + NEW.ReceivedQuantity) > 0 THEN 'PartiallyDelivered'
            ELSE 'Pending'
        END
    WHERE RecCode = NEW.POItemId;
END//

-- Trigger to update vendor performance on returns
CREATE TRIGGER trg_update_vendor_performance_on_return
AFTER INSERT ON Returns
FOR EACH ROW
BEGIN
    IF NEW.AffectsVendorRating = 1 AND NEW.VendorId IS NOT NULL THEN
        UPDATE Vendors 
        SET QualityIssues = QualityIssues + 1,
            OverallRating = GREATEST(0, OverallRating - NEW.VendorRatingImpact)
        WHERE RecCode = NEW.VendorId;
    END IF;
END//

-- Trigger to update return totals when return items are added
CREATE TRIGGER trg_calculate_return_totals
AFTER INSERT ON ReturnItems
FOR EACH ROW
BEGIN
    UPDATE Returns 
    SET TotalReturnValue = (
        SELECT COALESCE(SUM(ReturnValue), 0) 
        FROM ReturnItems 
        WHERE ReturnId = NEW.ReturnId AND ActiveFlag = 1
    )
    WHERE RecCode = NEW.ReturnId;
END//

DELIMITER ;

-- ============================================================================
-- VIEWS FOR MOBILE APP AND REPORTING
-- ============================================================================

-- View for Security Guard Mobile App
CREATE VIEW vw_security_delivery_log AS
SELECT 
    g.RecCode AS GRNId,
    g.GRNNumber,
    g.GRNQRCode,
    g.GRNDate,
    g.GRNTime,
    g.VehicleNumber,
    g.DriverName,
    g.DriverPhone,
    g.SecurityGuardName,
    g.DeliveryMode,
    v.CompanyName AS VendorName,
    v.ContactPersonName AS VendorContact,
    l.LocationName,
    pn.NodeName AS ProjectName,
    g.DeliveryPhotoCount,
    g.SecurityRemarks,
    g.GRNStatus
FROM GRNs g
JOIN Vendors v ON g.VendorId = v.RecCode
JOIN Locations l ON g.LocationId = l.RecCode
JOIN ProjectNodes pn ON g.ProjectNodeId = pn.RecCode
WHERE g.ActiveFlag = 1
ORDER BY g.GRNDate DESC, g.GRNTime DESC;

-- View for QR Code Tracking
CREATE VIEW vw_qr_tracking AS
SELECT 
    gi.GRNItemQRCode,
    gi.RecCode AS GRNItemId,
    g.GRNQRCode,
    g.GRNNumber,
    gi.ItemDescription,
    gi.ReceivedQuantity,
    gi.AcceptedQuantity,
    gi.Unit,
    gi.StorageLocation,
    gi.StorageBatch,
    gi.AcceptanceStatus,
    l.LocationName,
    pn.NodeName AS ProjectName,
    gi.BatchNumber,
    gi.SerialNumbers,
    gi.ExpiryDate
FROM GRNItems gi
JOIN GRNs g ON gi.GRNId = g.RecCode
JOIN Locations l ON g.LocationId = l.RecCode
JOIN ProjectNodes pn ON g.ProjectNodeId = pn.RecCode
WHERE gi.IsQRTrackingEnabled = 1 AND gi.ActiveFlag = 1;

-- View for Quality Control Dashboard
CREATE VIEW vw_quality_control_dashboard AS
SELECT 
    g.RecCode AS GRNId,
    g.GRNNumber,
    g.GRNDate,
    g.QCStatus,
    g.TestingStatus,
    v.CompanyName AS VendorName,
    COUNT(gi.RecCode) AS TotalItems,
    SUM(CASE WHEN gi.AcceptanceStatus = 'Accepted' THEN 1 ELSE 0 END) AS AcceptedItems,
    SUM(CASE WHEN gi.AcceptanceStatus = 'Rejected' THEN 1 ELSE 0 END) AS RejectedItems,
    SUM(CASE WHEN gi.AcceptanceStatus = 'Pending' THEN 1 ELSE 0 END) AS PendingItems,
    g.QCInspectorId,
    g.QCRemarks
FROM GRNs g
JOIN Vendors v ON g.VendorId = v.RecCode
LEFT JOIN GRNItems gi ON g.RecCode = gi.GRNId AND gi.ActiveFlag = 1
WHERE g.QCRequired = 1 AND g.ActiveFlag = 1
GROUP BY g.RecCode, g.GRNNumber, g.GRNDate, g.QCStatus, g.TestingStatus, v.CompanyName, g.QCInspectorId, g.QCRemarks;

-- ============================================================================
-- PERFORMANCE INDEXES
-- ============================================================================

-- Indexes for mobile app performance
CREATE INDEX idx_security_mobile_lookup ON GRNs (GRNDate DESC, SecurityGuardName, LocationId);
CREATE INDEX idx_qr_code_lookup ON GRNItems (GRNItemQRCode, IsQRTrackingEnabled);
CREATE INDEX idx_grn_qr_lookup ON GRNs (GRNQRCode);

-- Indexes for quality control workflow
-- CREATE INDEX idx_qc_workflow ON GRNs (QCRequired, QCStatus, QCCompletedDate);
-- CREATE INDEX idx_testing_workflow ON GRNs (TestingRequired, TestingStatus, TestingCompletedDate);
CREATE INDEX idx_item_acceptance ON GRNItems (AcceptanceStatus, AcceptanceDate);

-- Indexes for returns management
CREATE INDEX idx_return_workflow ON Returns (ReturnStatus, ResolutionStatus, NextFollowUpDate);
CREATE INDEX idx_vendor_return_analysis ON Returns (VendorId, ReturnReason, ReturnDate DESC);
CREATE INDEX idx_quality_return_tracking ON Returns (IsQualityReturn, RequiresScrapApproval, ScrapApprovalStatus);

-- ============================================================================
-- PROCUREMENT MODULE - STOCK TRANSFER, ISSUES, AND INVENTORY TABLES
-- ============================================================================

-- Stock Transfers Master
CREATE TABLE StockTransfers (
    RecCode VARCHAR(36) PRIMARY KEY,
    TransferNumber VARCHAR(50) NOT NULL, -- Auto-generated unique transfer number
    TransferType VARCHAR(30) DEFAULT 'Location', -- Location, Project, Emergency, Balancing
    
    -- Transfer Locations
    FromLocationId VARCHAR(36) NOT NULL,
    ToLocationId VARCHAR(36) NOT NULL,
    FromProjectNodeId VARCHAR(36), -- Source project (if applicable)
    ToProjectNodeId VARCHAR(36), -- Destination project (if applicable)
    
    -- Transfer Details
    TransferDate DATE NOT NULL,
    TransferReason TEXT NOT NULL,
    TransferPurpose VARCHAR(100), -- ProjectRequirement, Balancing, Emergency, Relocation
    Priority VARCHAR(20) DEFAULT 'Normal', -- Urgent, High, Normal, Low
    
    -- Requestor Information
    RequestedBy VARCHAR(36) NOT NULL,
    RequestedDate DATE NOT NULL,
    Justification TEXT,
    WorkDescription TEXT, -- What work requires this transfer
    
    -- Approval Workflow
    RequiresApproval BIT DEFAULT 1,
    ApprovalWorkflowId VARCHAR(36),
    CurrentApprovalStep INT DEFAULT 0,
    ApprovalStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, InProgress, Approved, Rejected
    ApprovedBy VARCHAR(36),
    ApprovedDate TIMESTAMP NULL,
    RejectionReason TEXT,
    
    -- Transfer Status and Timeline
    TransferStatus VARCHAR(20) DEFAULT 'Draft', -- Draft, Approved, InTransit, Completed, Cancelled
    DispatchDate DATE,
    ExpectedReceiptDate DATE,
    ActualReceiptDate DATE,
    CompletionDate DATE,
    
    -- Transport Information
    TransportMode VARCHAR(30), -- Manual, Truck, Tempo, Internal, Crane
    VehicleNumber VARCHAR(20),
    DriverName VARCHAR(100),
    DriverPhone VARCHAR(20),
    TransportCost DECIMAL(15,2) DEFAULT 0.00,
    TransportVendor VARCHAR(200),
    
    -- Dispatch Information
    DispatchedBy VARCHAR(36),
    DispatchTime TIME,
    DispatchNotes TEXT,
    DispatchPhotoCount INT DEFAULT 0,
    
    -- Receipt Information
    ReceivedBy VARCHAR(36),
    ReceiptTime TIME,
    ReceiptNotes TEXT,
    ReceiptPhotoCount INT DEFAULT 0,
    MaterialConditionOnReceipt VARCHAR(20), -- Good, Damaged, Mixed
    
    -- Quantity Summary
    TotalItemsCount INT DEFAULT 0,
    TotalTransferQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalReceivedQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalDamagedQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalShortageQuantity DECIMAL(12,3) DEFAULT 0.00,
    
    -- Financial Information
    TotalTransferValue DECIMAL(15,2) DEFAULT 0.00,
    InsuranceValue DECIMAL(15,2) DEFAULT 0.00,
    HandlingCharges DECIMAL(15,2) DEFAULT 0.00,
    TotalCost DECIMAL(15,2) DEFAULT 0.00,
    
    -- Quality and Condition
    QualityCheckRequired BIT DEFAULT 0,
    QualityCheckStatus VARCHAR(20), -- Pending, Passed, Failed, Waived
    QualityCheckedBy VARCHAR(36),
    QualityCheckDate DATE,
    QualityRemarks TEXT,
    
    -- Follow-up and Issues
    IssuesReported BIT DEFAULT 0,
    IssueDescription TEXT,
    FollowUpRequired BIT DEFAULT 0,
    NextFollowUpDate DATE,
    
    -- Metadata
    TransferNotes TEXT,
    SpecialInstructions TEXT,
    AttachmentCount INT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (FromLocationId) REFERENCES Locations(RecCode),
    FOREIGN KEY (ToLocationId) REFERENCES Locations(RecCode),
    FOREIGN KEY (FromProjectNodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (ToProjectNodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (RequestedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ApprovalWorkflowId) REFERENCES ApprovalWorkflows(RecCode),
    FOREIGN KEY (ApprovedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (DispatchedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ReceivedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (QualityCheckedBy) REFERENCES Users(RecCode),
    
    UNIQUE KEY uk_transfer_number (TransferNumber),
    INDEX idx_transfer_locations (FromLocationId, ToLocationId, TransferDate DESC),
    INDEX idx_transfer_status (TransferStatus, ApprovalStatus),
    INDEX idx_transfer_timeline (TransferDate, ExpectedReceiptDate, ActualReceiptDate),
    INDEX idx_approval_workflow (ApprovalStatus, CurrentApprovalStep),
    INDEX idx_requestor_transfers (RequestedBy, RequestedDate DESC),
    INDEX idx_quality_check (QualityCheckRequired, QualityCheckStatus),
    INDEX idx_follow_up (FollowUpRequired, NextFollowUpDate)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Stock Transfer Items
CREATE TABLE StockTransferItems (
    RecCode VARCHAR(36) PRIMARY KEY,
    TransferId VARCHAR(36) NOT NULL,
    LineNumber INT NOT NULL,
    
    -- Item Information
    ItemMasterId VARCHAR(36) NOT NULL,
    ItemDescription TEXT NOT NULL,
    ItemSpecifications TEXT,
    
    -- Source Information (From which stock)
    SourceGRNItemId VARCHAR(36), -- Original GRN item being transferred
    SourceBatchNumber VARCHAR(50),
    SourceStorageLocation VARCHAR(100),
    
    -- Quantity Information
    TransferQuantity DECIMAL(12,3) NOT NULL,
    ReceivedQuantity DECIMAL(12,3) DEFAULT 0.00,
    DamagedQuantity DECIMAL(12,3) DEFAULT 0.00,
    ShortageQuantity DECIMAL(12,3) DEFAULT 0.00,
    Unit VARCHAR(20) NOT NULL,
    
    -- Quality and Condition
    ConditionAtDispatch VARCHAR(20) DEFAULT 'Good', -- Good, Fair, Damaged
    ConditionAtReceipt VARCHAR(20), -- Good, Fair, Damaged, Mixed
    QualityGrade VARCHAR(20), -- A, B, C or Pass, Fail
    
    -- Identification and Tracking
    BatchNumber VARCHAR(50),
    SerialNumbers TEXT,
    QRCode VARCHAR(100), -- Reference to original QR code
    NewQRCode VARCHAR(100), -- New QR code if applicable
    
    -- Financial Information
    UnitValue DECIMAL(15,2),
    TotalValue DECIMAL(15,2),
    
    -- Destination Information
    DestinationStorageLocation VARCHAR(100),
    DestinationBatchNumber VARCHAR(50),
    
    -- Status
    ItemStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, Dispatched, Received, Damaged, Lost
    TransferDate DATE,
    ReceiptDate DATE,
    
    -- Issues and Remarks
    IssuesAtDispatch TEXT,
    IssuesAtReceipt TEXT,
    DamageDescription TEXT,
    ItemRemarks TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (TransferId) REFERENCES StockTransfers(RecCode),
    FOREIGN KEY (ItemMasterId) REFERENCES ItemsMaster(RecCode),
    FOREIGN KEY (SourceGRNItemId) REFERENCES GRNItems(RecCode),
    
    UNIQUE KEY uk_transfer_line (TransferId, LineNumber),
    INDEX idx_transfer_items (TransferId, LineNumber),
    INDEX idx_item_master (ItemMasterId, ItemStatus),
    INDEX idx_source_grn_item (SourceGRNItemId),
    INDEX idx_tracking_codes (QRCode, NewQRCode),
    INDEX idx_item_condition (ConditionAtDispatch, ConditionAtReceipt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Issues Master (Material issued to users/stakeholders for work)
CREATE TABLE Issues (
    RecCode VARCHAR(36) PRIMARY KEY,
    IssueNumber VARCHAR(50) NOT NULL, -- Auto-generated unique issue number
    IssueType VARCHAR(30) DEFAULT 'Work', -- Work, Consumption, Tool, Emergency, Maintenance
    
    -- Issue Location and Project
    IssueFromLocationId VARCHAR(36) NOT NULL,
    ProjectNodeId VARCHAR(36) NOT NULL,
    RoodtNodeId VARCHAR(36) NOT NULL,
    WorkLocationDescription TEXT, -- Where the work will be done
    
    -- Issue Details
    IssueDate DATE NOT NULL,
    IssueTime TIME,
    IssuePurpose TEXT NOT NULL,
    WorkDescription TEXT,
    WorkOrderNumber VARCHAR(50), -- External work order reference
    ExpectedWorkCompletionDate DATE,
    
    -- Issuee Information (Who receives the material)
    IssuedToType VARCHAR(20) NOT NULL, -- User, Stakeholder
    IssuedToUserId VARCHAR(36), -- Internal user
    IssuedToStakeholderId VARCHAR(36), -- External stakeholder/contractor
    IssuedToName VARCHAR(100), -- Name of person receiving
    IssuedToDesignation VARCHAR(100), -- Supervisor, Engineer, Contractor, etc.
    IssuedToPhone VARCHAR(20),
    IssuedToCompany VARCHAR(200), -- For stakeholders
    
    -- Issuer Information
    IssuedBy VARCHAR(36) NOT NULL,
    AuthorizedBy VARCHAR(36), -- Who authorized this issue
    
    -- Approval Workflow
    RequiresApproval BIT DEFAULT 1,
    ApprovalStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, Approved, Rejected
    ApprovedBy VARCHAR(36),
    ApprovedDate TIMESTAMP NULL,
    RejectionReason TEXT,
    
    -- Issue Status
    IssueStatus VARCHAR(20) DEFAULT 'Draft', -- Draft, Approved, Issued, InUse, Completed, PartiallyReturned, Closed
    MaterialHandedOverDate DATE,
    MaterialHandedOverTime TIME,
    
    -- Work and Return Expectations
    IsReturnRequired BIT DEFAULT 1,
    ExpectedReturnDate DATE,
    ReturnConditionExpected VARCHAR(20) DEFAULT 'Used', -- Unused, PartiallyUsed, Used, Consumed
    
    -- Quantity Summary
    TotalItemsCount INT DEFAULT 0,
    TotalIssuedQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalReturnedQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalConsumedQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalDamagedQuantity DECIMAL(12,3) DEFAULT 0.00,
    
    -- Financial Information
    TotalIssueValue DECIMAL(15,2) DEFAULT 0.00,
    SecurityDepositRequired BIT DEFAULT 0,
    SecurityDepositAmount DECIMAL(15,2) DEFAULT 0.00,
    SecurityDepositCollected BIT DEFAULT 0,
    SecurityDepositRefunded BIT DEFAULT 0,
    
    -- Work Progress Tracking
    WorkStartDate DATE,
    WorkCompletionDate DATE,
    WorkStatus VARCHAR(20) DEFAULT 'NotStarted', -- NotStarted, InProgress, Completed, OnHold, Cancelled
    WorkCompletionPercentage DECIMAL(5,2) DEFAULT 0.00,
    WorkQualityRating DECIMAL(3,2) DEFAULT 0.00, -- 1-5 rating
    
    -- Return Tracking
    ReturnStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, PartiallyReturned, FullyReturned, NotRequired, Overdue
    FirstReturnDate DATE,
    LastReturnDate DATE,
    TotalReturnsCount INT DEFAULT 0,
    
    -- Follow-up and Communication
    FollowUpRequired BIT DEFAULT 1,
    NextFollowUpDate DATE,
    LastCommunicationDate DATE,
    CommunicationNotes TEXT,
    
    -- Performance Tracking
    IsDelayed BIT DEFAULT 0,
    DelayReason TEXT,
    DelayDays INT DEFAULT 0,
    PerformanceRating DECIMAL(3,2) DEFAULT 0.00, -- Overall performance rating
    
    -- Photo Documentation
    IssuePhotoCount INT DEFAULT 0,
    WorkProgressPhotoCount INT DEFAULT 0,
    CompletionPhotoCount INT DEFAULT 0,
    
    -- Metadata
    IssueNotes TEXT,
    SpecialInstructions TEXT,
    SafetyInstructions TEXT,
    AttachmentCount INT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (IssueFromLocationId) REFERENCES Locations(RecCode),
    FOREIGN KEY (ProjectNodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (IssuedToUserId) REFERENCES Users(RecCode),
    FOREIGN KEY (IssuedToStakeholderId) REFERENCES Stakeholders(RecCode),
    FOREIGN KEY (IssuedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (AuthorizedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ApprovedBy) REFERENCES Users(RecCode),
    
    -- Ensure either user or stakeholder is specified
    CONSTRAINT chk_issued_to_type CHECK (
        (IssuedToType = 'User' AND IssuedToUserId IS NOT NULL AND IssuedToStakeholderId IS NULL) OR
        (IssuedToType = 'Stakeholder' AND IssuedToStakeholderId IS NOT NULL AND IssuedToUserId IS NULL)
    ),
    
    UNIQUE KEY uk_issue_number (IssueNumber),
    INDEX idx_issue_location (IssueFromLocationId, IssueDate DESC),
    INDEX idx_project_issues (ProjectNodeId, IssueStatus),
    INDEX idx_issued_to_user (IssuedToUserId, IssueDate DESC),
    INDEX idx_issued_to_stakeholder (IssuedToStakeholderId, IssueDate DESC),
    INDEX idx_issue_status (IssueStatus, WorkStatus, ReturnStatus),
    INDEX idx_approval_status (ApprovalStatus, ApprovedDate),
    INDEX idx_work_tracking (WorkStatus, WorkCompletionDate),
    INDEX idx_return_tracking (ReturnStatus, ExpectedReturnDate),
    INDEX idx_follow_up (FollowUpRequired, NextFollowUpDate),
    INDEX idx_delayed_issues (IsDelayed, DelayDays DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Issue Items
CREATE TABLE IssueItems (
    RecCode VARCHAR(36) PRIMARY KEY,
    IssueId VARCHAR(36) NOT NULL,
    LineNumber INT NOT NULL,
    
    -- Item Information
    ItemMasterId VARCHAR(36) NOT NULL,
    ItemDescription TEXT NOT NULL,
    ItemSpecifications TEXT,
    
    -- Source Information
    SourceGRNItemId VARCHAR(36), -- Original source of material
    SourceStockTransferItemId VARCHAR(36), -- If from stock transfer
    SourceBatchNumber VARCHAR(50),
    SourceStorageLocation VARCHAR(100),
    
    -- Quantity Information
    IssuedQuantity DECIMAL(12,3) NOT NULL,
    ReturnedQuantity DECIMAL(12,3) DEFAULT 0.00,
    ConsumedQuantity DECIMAL(12,3) DEFAULT 0.00,
    DamagedQuantity DECIMAL(12,3) DEFAULT 0.00,
    WastedQuantity DECIMAL(12,3) DEFAULT 0.00,
    Unit VARCHAR(20) NOT NULL,
    
    -- Quality and Condition
    ConditionAtIssue VARCHAR(20) DEFAULT 'Good', -- Good, Fair, Used
    ExpectedUsage VARCHAR(20) DEFAULT 'FullConsumption', -- FullConsumption, PartialConsumption, Returnable, Tool
    
    -- Identification and Tracking
    BatchNumber VARCHAR(50),
    SerialNumbers TEXT,
    QRCode VARCHAR(100),
    IsQRTrackingRequired BIT DEFAULT 0,
    
    -- Financial Information
    UnitValue DECIMAL(15,2),
    TotalValue DECIMAL(15,2),
    
    -- Work and Return Details
    WorkPurpose TEXT, -- Specific use of this item
    ExpectedConsumptionRate DECIMAL(12,3), -- Expected daily/weekly consumption
    IsReturnRequired BIT DEFAULT 1,
    ReturnConditionExpected VARCHAR(20) DEFAULT 'Used',
    
    -- Return Tracking
    ReturnStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, PartiallyReturned, FullyReturned, NotRequired, Lost, Damaged
    FirstReturnDate DATE,
    LastReturnDate DATE,
    TotalReturnsCount INT DEFAULT 0,
    
    -- Work Progress
    WorkStartDate DATE,
    WorkCompletionDate DATE,
    UsageStartDate DATE,
    ConsumptionTrackingRequired BIT DEFAULT 0,
    DailyConsumptionLog JSON, -- Track daily usage if required
    
    -- Issues and Remarks
    IssueRemarks TEXT,
    UsageRemarks TEXT,
    ReturnRemarks TEXT,
    QualityIssues TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (IssueId) REFERENCES Issues(RecCode),
    FOREIGN KEY (ItemMasterId) REFERENCES ItemsMaster(RecCode),
    FOREIGN KEY (SourceGRNItemId) REFERENCES GRNItems(RecCode),
    FOREIGN KEY (SourceStockTransferItemId) REFERENCES StockTransferItems(RecCode),
    
    UNIQUE KEY uk_issue_line (IssueId, LineNumber),
    INDEX idx_issue_items (IssueId, LineNumber),
    INDEX idx_item_master (ItemMasterId, ReturnStatus),
    INDEX idx_source_tracking (SourceGRNItemId, SourceStockTransferItemId),
    INDEX idx_return_status (ReturnStatus, FirstReturnDate),
    INDEX idx_qr_tracking (QRCode, IsQRTrackingRequired),
    INDEX idx_work_progress (WorkStartDate, WorkCompletionDate)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Issue Returns (When work is completed and materials are returned)
CREATE TABLE IssueReturns (
    RecCode VARCHAR(36) PRIMARY KEY,
    ReturnNumber VARCHAR(50) NOT NULL, -- Auto-generated return number
    IssueId VARCHAR(36) NOT NULL,
    
    -- Return Details
    ReturnDate DATE NOT NULL,
    ReturnTime TIME,
    ReturnType VARCHAR(20) DEFAULT 'WorkCompletion', -- WorkCompletion, Excess, Damaged, Emergency, EarlyReturn
    ReturnReason TEXT,
    
    -- Work Information
    WorkCompletionStatus VARCHAR(20) NOT NULL, -- Completed, PartiallyCompleted, Suspended, Cancelled
    WorkQualityAssessment VARCHAR(20), -- Excellent, Good, Satisfactory, Poor
    WorkCompletionPercentage DECIMAL(5,2) DEFAULT 0.00,
    WorkCompletionRemarks TEXT,
    ActualWorkDuration INT, -- Days taken for work
    
    -- Return Processing
    ReturnedBy VARCHAR(100) NOT NULL, -- Person returning (can be name)
    ReturnedToUserId VARCHAR(36) NOT NULL, -- Our staff receiving the return
    ReturnVerifiedBy VARCHAR(36), -- Who verified the return
    
    -- Quality Assessment of Returned Materials
    OverallReturnCondition VARCHAR(20) DEFAULT 'Mixed', -- Good, Fair, Poor, Mixed, Unusable
    QualityCheckRequired BIT DEFAULT 1,
    QualityCheckStatus VARCHAR(20) DEFAULT 'Pending', -- Pending, Passed, Failed, PartiallyPassed
    QualityCheckedBy VARCHAR(36),
    QualityCheckDate DATE,
    QualityRemarks TEXT,
    
    -- Return Status
    ReturnStatus VARCHAR(20) DEFAULT 'Draft', -- Draft, Verified, Accepted, PartiallyAccepted, Rejected
    ProcessingDate DATE,
    ProcessedBy VARCHAR(36),
    
    -- Quantity Summary
    TotalItemsReturned INT DEFAULT 0,
    TotalReturnedQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalAcceptedQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalRejectedQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalDamagedQuantity DECIMAL(12,3) DEFAULT 0.00,
    TotalWastedQuantity DECIMAL(12,3) DEFAULT 0.00,
    
    -- Financial Information
    TotalReturnValue DECIMAL(15,2) DEFAULT 0.00,
    SecurityDepositRefund DECIMAL(15,2) DEFAULT 0.00,
    DamagePenalty DECIMAL(15,2) DEFAULT 0.00,
    WastagePenalty DECIMAL(15,2) DEFAULT 0.00,
    NetRefund DECIMAL(15,2) DEFAULT 0.00,
    
    -- Work Performance Rating
    TimelyCompletion BIT DEFAULT 1,
    QualityOfWork DECIMAL(3,2) DEFAULT 0.00, -- 1-5 rating
    MaterialUsageEfficiency DECIMAL(3,2) DEFAULT 0.00, -- 1-5 rating
    OverallPerformanceRating DECIMAL(3,2) DEFAULT 0.00, -- 1-5 rating
    PerformanceRemarks TEXT,
    
    -- Follow-up Actions
    PenaltyActions TEXT,
    RecommendationsForFuture TEXT,
    BlacklistRecommendation BIT DEFAULT 0,
    
    -- Photo Documentation
    ReturnPhotoCount INT DEFAULT 0,
    WorkCompletionPhotoCount INT DEFAULT 0,
    DamagePhotoCount INT DEFAULT 0,
    
    -- Inventory Update
    InventoryUpdated BIT DEFAULT 0,
    InventoryUpdateDate TIMESTAMP NULL,
    
    -- Metadata
    ReturnNotes TEXT,
    InternalRemarks TEXT,
    AttachmentCount INT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (IssueId) REFERENCES Issues(RecCode),
    FOREIGN KEY (ReturnedToUserId) REFERENCES Users(RecCode),
    FOREIGN KEY (ReturnVerifiedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (QualityCheckedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ProcessedBy) REFERENCES Users(RecCode),
    
    UNIQUE KEY uk_issue_return_number (ReturnNumber),
    INDEX idx_issue_returns (IssueId, ReturnDate DESC),
    INDEX idx_return_status (ReturnStatus, ProcessingDate),
    INDEX idx_work_completion (WorkCompletionStatus, WorkCompletionPercentage),
    INDEX idx_quality_check (QualityCheckRequired, QualityCheckStatus),
    INDEX idx_performance_rating (OverallPerformanceRating DESC, TimelyCompletion),
    INDEX idx_returned_to (ReturnedToUserId, ReturnDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Issue Return Items
CREATE TABLE IssueReturnItems (
    RecCode VARCHAR(36) PRIMARY KEY,
    IssueReturnId VARCHAR(36) NOT NULL,
    IssueItemId VARCHAR(36) NOT NULL,
    LineNumber INT NOT NULL,
    
    -- Item Information
    ItemDescription TEXT NOT NULL,
    OriginalIssuedQuantity DECIMAL(12,3) NOT NULL,
    
    -- Return Quantities
    ReturnedQuantity DECIMAL(12,3) NOT NULL,
    AcceptedQuantity DECIMAL(12,3) DEFAULT 0.00,
    RejectedQuantity DECIMAL(12,3) DEFAULT 0.00,
    DamagedQuantity DECIMAL(12,3) DEFAULT 0.00,
    ConsumedQuantity DECIMAL(12,3) DEFAULT 0.00, -- Calculated: Issued - Returned
    WastedQuantity DECIMAL(12,3) DEFAULT 0.00,
    Unit VARCHAR(20) NOT NULL,
    
    -- Condition Assessment
    ReturnCondition VARCHAR(20) NOT NULL, -- Good, Fair, Poor, Damaged, Unusable
    UsageLevel VARCHAR(20), -- Unused, LightlyUsed, ModeratelyUsed, HeavilyUsed, Consumed
    QualityGrade VARCHAR(20), -- A, B, C, Reject
    
    -- Usage Analysis
    ExpectedConsumption DECIMAL(12,3), -- What was expected to be consumed
    ActualConsumption DECIMAL(12,3), -- What was actually consumed
    ConsumptionVariance DECIMAL(12,3), -- Actual - Expected
    ConsumptionEfficiency DECIMAL(5,2), -- Efficiency percentage
    UsageRemarks TEXT,
    
    -- Condition Details
    VisualInspectionResult VARCHAR(20), -- Pass, Fail
    FunctionalTestResult VARCHAR(20), -- Pass, Fail, NA
    DamageDescription TEXT,
    WastageReason TEXT,
    
    -- Identification and Tracking
    BatchNumber VARCHAR(50),
    SerialNumbers TEXT,
    QRCode VARCHAR(100),
    
    -- Financial Information
    OriginalValue DECIMAL(15,2),
    ReturnValue DECIMAL(15,2),
    DamageValue DECIMAL(15,2),
    WastageValue DECIMAL(15,2),
    
    -- Acceptance Decision
    AcceptanceStatus VARCHAR(20) DEFAULT 'Pending', -- Accepted, Rejected, ConditionallyAccepted
    AcceptanceDate DATE,
    AcceptedBy VARCHAR(36),
    RejectionReason TEXT,
    
    -- Storage Information
    ReturnStorageLocation VARCHAR(100),
    ReturnStorageBatch VARCHAR(50),
    
    -- Reuse Assessment
    IsReusable BIT DEFAULT 1,
    ReusabilityGrade VARCHAR(20), -- Excellent, Good, Limited, NotReusable
    RecommendedUse TEXT, -- Future recommended usage
    
    -- Notes
    ItemReturnNotes TEXT,
    InspectorRemarks TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (IssueReturnId) REFERENCES IssueReturns(RecCode),
    FOREIGN KEY (IssueItemId) REFERENCES IssueItems(RecCode),
    FOREIGN KEY (AcceptedBy) REFERENCES Users(RecCode),
    
    UNIQUE KEY uk_issue_return_line (IssueReturnId, LineNumber),
    INDEX idx_issue_return_items (IssueReturnId, LineNumber),
    INDEX idx_issue_item (IssueItemId),
    INDEX idx_acceptance_status (AcceptanceStatus, AcceptanceDate),
    INDEX idx_condition_grade (ReturnCondition, QualityGrade),
    INDEX idx_reusability (IsReusable, ReusabilityGrade),
    INDEX idx_consumption_analysis (ConsumptionEfficiency DESC, ConsumptionVariance)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Inventory Master (Location/Project-wise stock tracking)
CREATE TABLE Inventory (
    RecCode VARCHAR(36) PRIMARY KEY,
    LocationId VARCHAR(36) NOT NULL,
    ProjectNodeId VARCHAR(36), -- Project reference (top-level node)
    ItemMasterId VARCHAR(36) NOT NULL,
    
    -- Stock Quantities
    CurrentStock DECIMAL(12,3) DEFAULT 0.00,
    AvailableStock DECIMAL(12,3) DEFAULT 0.00, -- Current - Reserved
    ReservedStock DECIMAL(12,3) DEFAULT 0.00, -- Reserved for pending issues
    MinimumStock DECIMAL(12,3) DEFAULT 0.00, -- Reorder level
    MaximumStock DECIMAL(12,3) DEFAULT 0.00, -- Maximum stock level
    
    -- Stock Movement Summary
    TotalReceived DECIMAL(12,3) DEFAULT 0.00, -- Total received via GRN + Transfers In
    TotalIssued DECIMAL(12,3) DEFAULT 0.00, -- Total issued for work
    TotalReturned DECIMAL(12,3) DEFAULT 0.00, -- Total returned from issues
    TotalTransferredOut DECIMAL(12,3) DEFAULT 0.00, -- Transferred to other locations
    TotalTransferredIn DECIMAL(12,3) DEFAULT 0.00, -- Received from other locations
    TotalAdjustments DECIMAL(12,3) DEFAULT 0.00, -- Manual adjustments (+ or -)
    TotalConsumed DECIMAL(12,3) DEFAULT 0.00, -- Net consumption
    TotalWastage DECIMAL(12,3) DEFAULT 0.00, -- Wastage/damage
    TotalScrapped DECIMAL(12,3) DEFAULT 0.00, -- Scrapped material
    
    -- Financial Information
    TotalStockValue DECIMAL(15,2) DEFAULT 0.00,
    AverageUnitCost DECIMAL(15,2) DEFAULT 0.00,
    LastPurchaseCost DECIMAL(15,2) DEFAULT 0.00,
    
    -- Stock Status
    StockStatus VARCHAR(20) DEFAULT 'Normal', -- Normal, LowStock, OutOfStock, OverStock, Critical
    IsActive BIT DEFAULT 1,
    
    -- Last Movement Information
    LastMovementDate DATE,
    LastMovementType VARCHAR(20), -- GRN, Issue, Return, Transfer, Adjustment
    LastMovementQuantity DECIMAL(12,3),
    LastCountDate DATE, -- Last physical count
    LastCountBy VARCHAR(36),
    
    -- Storage Information
    PrimaryStorageLocation VARCHAR(100),
    StorageLocations JSON, -- Multiple storage locations with quantities
    StorageNotes TEXT,
    
    -- Item Condition Summary
    GoodConditionStock DECIMAL(12,3) DEFAULT 0.00,
    FairConditionStock DECIMAL(12,3) DEFAULT 0.00,
    PoorConditionStock DECIMAL(12,3) DEFAULT 0.00,
    DamagedStock DECIMAL(12,3) DEFAULT 0.00,
    
    -- Batch and Expiry Tracking
    BatchDetails JSON, -- Array of batch information with quantities and expiry dates
    ExpiringStock DECIMAL(12,3) DEFAULT 0.00, -- Stock expiring in next 30 days
    ExpiredStock DECIMAL(12,3) DEFAULT 0.00, -- Already expired stock
    
    -- Usage Statistics
    AverageMonthlyConsumption DECIMAL(12,3) DEFAULT 0.00,
    AverageMonthlyIssue DECIMAL(12,3) DEFAULT 0.00,
    StockTurnoverRatio DECIMAL(8,2) DEFAULT 0.00,
    DaysOfStockAvailable INT DEFAULT 0, -- Based on average consumption
    
    -- Alerts and Flags
    IsLowStock BIT DEFAULT 0,
    IsOverStock BIT DEFAULT 0,
    HasExpiringItems BIT DEFAULT 0,
    HasDamagedItems BIT DEFAULT 0,
    RequiresPhysicalCount BIT DEFAULT 0,
    
    -- Metadata
    InventoryNotes TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (LocationId) REFERENCES Locations(RecCode),
    FOREIGN KEY (ProjectNodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (ItemMasterId) REFERENCES ItemsMaster(RecCode),
    FOREIGN KEY (LastCountBy) REFERENCES Users(RecCode),
    
    UNIQUE KEY uk_location_item (LocationId, ItemMasterId),
    INDEX idx_project_inventory (ProjectNodeId, ItemMasterId),
    INDEX idx_stock_status (StockStatus, IsLowStock, IsOverStock),
    INDEX idx_stock_alerts (IsLowStock, HasExpiringItems, HasDamagedItems),
    INDEX idx_last_movement (LastMovementDate DESC, LastMovementType),
    INDEX idx_physical_count (RequiresPhysicalCount, LastCountDate),
    INDEX idx_stock_value (TotalStockValue DESC),
    INDEX idx_turnover_analysis (StockTurnoverRatio DESC, AverageMonthlyConsumption DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Inventory Movements (Detailed transaction log)
CREATE TABLE InventoryMovements (
    RecCode VARCHAR(36) PRIMARY KEY,
    InventoryId VARCHAR(36) NOT NULL,
    
    -- Movement Details
    MovementDate DATE NOT NULL,
    MovementTime TIME,
    MovementType VARCHAR(20) NOT NULL, -- GRN, Issue, Return, Transfer_In, Transfer_Out, Adjustment, Scrap
    MovementCategory VARCHAR(30), -- Receipt, Issue, Return, Transfer, Adjustment, Consumption, Wastage
    
    -- Reference Information
    ReferenceType VARCHAR(20), -- GRN, Issue, Return, Transfer, Adjustment
    ReferenceId VARCHAR(36), -- Reference to source transaction
    ReferenceNumber VARCHAR(50), -- Human readable reference
    
    -- Quantity Information
    MovementQuantity DECIMAL(12,3) NOT NULL, -- Positive for IN, Negative for OUT
    PreviousStock DECIMAL(12,3) NOT NULL,
    NewStock DECIMAL(12,3) NOT NULL,
    Unit VARCHAR(20) NOT NULL,
    
    -- Quality and Condition
    MaterialCondition VARCHAR(20), -- Good, Fair, Poor, Damaged
    QualityGrade VARCHAR(20), -- A, B, C
    
    -- Batch and Tracking
    BatchNumber VARCHAR(50),
    SerialNumbers TEXT,
    QRCode VARCHAR(100),
    ExpiryDate DATE,
    
    -- Financial Information
    UnitCost DECIMAL(15,2),
    TotalValue DECIMAL(15,2),
    PreviousStockValue DECIMAL(15,2),
    NewStockValue DECIMAL(15,2),
    
    -- Location and Storage
    StorageLocation VARCHAR(100),
    FromLocation VARCHAR(100), -- For transfers
    ToLocation VARCHAR(100), -- For transfers
    
    -- Movement Details
    MovementReason TEXT,
    MovementRemarks TEXT,
    MovementApprovedBy VARCHAR(36),
    
    -- Person Information
    MovementBy VARCHAR(36) NOT NULL, -- User who made the movement
    ReceivedBy VARCHAR(36), -- For issues and transfers
    AuthorizedBy VARCHAR(36), -- Who authorized this movement
    
    -- Auto-generated flags
    IsSystemGenerated BIT DEFAULT 0, -- System vs manual movement
    IsReversed BIT DEFAULT 0, -- If this movement was reversed
    ReversalReason TEXT,
    ReversedBy VARCHAR(36),
    ReversedDate DATE,
    
    -- Metadata
    MovementNotes TEXT,
    TransactionMetadata JSON, -- Additional transaction details
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (InventoryId) REFERENCES Inventory(RecCode),
    FOREIGN KEY (MovementBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ReceivedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (AuthorizedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (MovementApprovedBy) REFERENCES Users(RecCode),
    FOREIGN KEY (ReversedBy) REFERENCES Users(RecCode),
    
    INDEX idx_inventory_movements (InventoryId, MovementDate DESC),
    INDEX idx_movement_type (MovementType, MovementCategory, MovementDate DESC),
    INDEX idx_reference_tracking (ReferenceType, ReferenceId),
    INDEX idx_movement_by (MovementBy, MovementDate DESC),
    INDEX idx_batch_tracking (BatchNumber, QRCode),
    INDEX idx_value_tracking (TotalValue DESC, MovementDate DESC),
    INDEX idx_system_movements (IsSystemGenerated, IsReversed),
    INDEX idx_reversal_tracking (IsReversed, ReversedDate)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Update Returns table to link to Issues (completing the circle)
ALTER TABLE Returns 
ADD COLUMN SourceIssueId VARCHAR(36),
ADD CONSTRAINT fk_returns_source_issue FOREIGN KEY (SourceIssueId) REFERENCES Issues(RecCode),
ADD INDEX idx_source_issue (SourceIssueId);

-- Update ReturnItems to link to IssueItems
ALTER TABLE ReturnItems 
ADD COLUMN SourceIssueItemId VARCHAR(36),
ADD CONSTRAINT fk_return_items_source_issue_item FOREIGN KEY (SourceIssueItemId) REFERENCES IssueItems(RecCode),
ADD INDEX idx_source_issue_item (SourceIssueItemId);

-- ============================================================================
-- COMPREHENSIVE TRIGGERS FOR INVENTORY MANAGEMENT
-- ============================================================================

DELIMITER //

-- Trigger to update inventory when GRN items are accepted
CREATE TRIGGER trg_update_inventory_on_grn_acceptance
AFTER UPDATE ON GRNItems
FOR EACH ROW
BEGIN
    DECLARE inv_id VARCHAR(36);
    
    IF NEW.AcceptanceStatus = 'Accepted' AND OLD.AcceptanceStatus != 'Accepted' THEN
        -- Get or create inventory record
        SELECT RecCode INTO inv_id
        FROM Inventory 
        WHERE LocationId = (SELECT LocationId FROM GRNs WHERE RecCode = NEW.GRNId)
        AND ItemMasterId = NEW.ItemMasterId;
        
        IF inv_id IS NULL THEN
            SET inv_id = UUID();
            INSERT INTO Inventory (
                RecCode, LocationId, ProjectNodeId, ItemMasterId, 
                CurrentStock, AvailableStock, TotalReceived, 
                LastMovementDate, LastMovementType, LastMovementQuantity,
                InsertUser
            ) VALUES (
                inv_id,
                (SELECT LocationId FROM GRNs WHERE RecCode = NEW.GRNId),
                (SELECT ProjectNodeId FROM GRNs WHERE RecCode = NEW.GRNId),
                NEW.ItemMasterId,
                NEW.AcceptedQuantity,
                NEW.AcceptedQuantity,
                NEW.AcceptedQuantity,
                CURRENT_DATE(),
                'GRN',
                NEW.AcceptedQuantity,
                NEW.UpdateUser
            );
        ELSE
            UPDATE Inventory 
            SET CurrentStock = CurrentStock + NEW.AcceptedQuantity,
                AvailableStock = AvailableStock + NEW.AcceptedQuantity,
                TotalReceived = TotalReceived + NEW.AcceptedQuantity,
                LastMovementDate = CURRENT_DATE(),
                LastMovementType = 'GRN',
                LastMovementQuantity = NEW.AcceptedQuantity,
                UpdateUser = NEW.UpdateUser,
                UpdateDate = CURRENT_TIMESTAMP()
            WHERE RecCode = inv_id;
        END IF;
        
        -- Create inventory movement record
        INSERT INTO InventoryMovements (
            RecCode, InventoryId, MovementDate, MovementType, MovementCategory,
            ReferenceType, ReferenceId, ReferenceNumber, MovementQuantity,
            PreviousStock, NewStock, Unit, MaterialCondition, QualityGrade,
            BatchNumber, SerialNumbers, QRCode, UnitCost, TotalValue,
            StorageLocation, MovementReason, MovementBy, IsSystemGenerated,
            InsertUser
        ) VALUES (
            UUID(), inv_id, CURRENT_DATE(), 'GRN', 'Receipt',
            'GRN', NEW.GRNId, (SELECT GRNNumber FROM GRNs WHERE RecCode = NEW.GRNId),
            NEW.AcceptedQuantity,
            (SELECT CurrentStock - NEW.AcceptedQuantity FROM Inventory WHERE RecCode = inv_id),
            (SELECT CurrentStock FROM Inventory WHERE RecCode = inv_id),
            NEW.Unit, 'Good', NEW.QualityGrade,
            NEW.BatchNumber, NEW.SerialNumbers, NEW.GRNItemQRCode,
            NEW.InvoicedRate, NEW.AcceptedValue,
            NEW.StorageLocation, 'GRN Acceptance', NEW.AcceptedBy, 1,
            NEW.UpdateUser
        );
    END IF;
END//

-- Trigger to update inventory when materials are issued
CREATE TRIGGER trg_update_inventory_on_issue
AFTER UPDATE ON Issues
FOR EACH ROW
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE item_id VARCHAR(36);
    DECLARE item_master_id VARCHAR(36);
    DECLARE issued_qty DECIMAL(12,3);
    DECLARE item_unit VARCHAR(20);
    DECLARE inv_id VARCHAR(36);
    
    DECLARE issue_cursor CURSOR FOR
        SELECT RecCode, ItemMasterId, IssuedQuantity, Unit
        FROM IssueItems 
        WHERE IssueId = NEW.RecCode AND ActiveFlag = 1;
    
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    IF NEW.IssueStatus = 'Issued' AND OLD.IssueStatus != 'Issued' THEN
        OPEN issue_cursor;
        
        read_loop: LOOP
            FETCH issue_cursor INTO item_id, item_master_id, issued_qty, item_unit;
            IF done THEN
                LEAVE read_loop;
            END IF;
            
            -- Update inventory
            SELECT RecCode INTO inv_id
            FROM Inventory 
            WHERE LocationId = NEW.IssueFromLocationId AND ItemMasterId = item_master_id;
            
            IF inv_id IS NOT NULL THEN
                UPDATE Inventory 
                SET CurrentStock = CurrentStock - issued_qty,
                    AvailableStock = AvailableStock - issued_qty,
                    TotalIssued = TotalIssued + issued_qty,
                    LastMovementDate = NEW.MaterialHandedOverDate,
                    LastMovementType = 'Issue',
                    LastMovementQuantity = -issued_qty,
                    UpdateUser = NEW.UpdateUser,
                    UpdateDate = CURRENT_TIMESTAMP()
                WHERE RecCode = inv_id;
                
                -- Create movement record
                INSERT INTO InventoryMovements (
                    RecCode, InventoryId, MovementDate, MovementType, MovementCategory,
                    ReferenceType, ReferenceId, ReferenceNumber, MovementQuantity,
                    PreviousStock, NewStock, Unit, MovementReason, MovementBy, 
                    ReceivedBy, IsSystemGenerated, InsertUser
                ) VALUES (
                    UUID(), inv_id, NEW.MaterialHandedOverDate, 'Issue', 'Issue',
                    'Issue', NEW.RecCode, NEW.IssueNumber, -issued_qty,
                    (SELECT CurrentStock + issued_qty FROM Inventory WHERE RecCode = inv_id),
                    (SELECT CurrentStock FROM Inventory WHERE RecCode = inv_id),
                    item_unit, CONCAT('Issued for: ', NEW.IssuePurpose), NEW.IssuedBy,
                    CASE NEW.IssuedToType 
                        WHEN 'User' THEN NEW.IssuedToUserId 
                        ELSE NULL 
                    END,
                    1, NEW.UpdateUser
                );
            END IF;
        END LOOP;
        
        CLOSE issue_cursor;
    END IF;
END//

-- Trigger to update inventory when materials are returned from issues
CREATE TRIGGER trg_update_inventory_on_issue_return
AFTER INSERT ON IssueReturnItems
FOR EACH ROW
BEGIN
    DECLARE inv_id VARCHAR(36);
    DECLARE item_master_id VARCHAR(36);
    DECLARE issue_location_id VARCHAR(36);
    
    -- Get item master and location information
    SELECT ii.ItemMasterId, i.IssueFromLocationId
    INTO item_master_id, issue_location_id
    FROM IssueItems ii
    JOIN Issues i ON ii.IssueId = i.RecCode
    WHERE ii.RecCode = NEW.IssueItemId;
    
    -- Update inventory if material is accepted back
    IF NEW.AcceptanceStatus = 'Accepted' THEN
        SELECT RecCode INTO inv_id
        FROM Inventory 
        WHERE LocationId = issue_location_id AND ItemMasterId = item_master_id;
        
        IF inv_id IS NOT NULL THEN
            UPDATE Inventory 
            SET CurrentStock = CurrentStock + NEW.AcceptedQuantity,
                AvailableStock = AvailableStock + NEW.AcceptedQuantity,
                TotalReturned = TotalReturned + NEW.AcceptedQuantity,
                TotalConsumed = TotalConsumed + NEW.ConsumedQuantity,
                TotalWastage = TotalWastage + NEW.WastedQuantity,
                LastMovementDate = (SELECT ReturnDate FROM IssueReturns WHERE RecCode = NEW.IssueReturnId),
                LastMovementType = 'Return',
                LastMovementQuantity = NEW.AcceptedQuantity,
                UpdateUser = NEW.UpdateUser,
                UpdateDate = CURRENT_TIMESTAMP()
            WHERE RecCode = inv_id;
            
            -- Create movement record for return
            INSERT INTO InventoryMovements (
                RecCode, InventoryId, MovementDate, MovementType, MovementCategory,
                ReferenceType, ReferenceId, ReferenceNumber, MovementQuantity,
                PreviousStock, NewStock, Unit, MaterialCondition,
                MovementReason, MovementBy, IsSystemGenerated, InsertUser
            ) VALUES (
                UUID(), inv_id, 
                (SELECT ReturnDate FROM IssueReturns WHERE RecCode = NEW.IssueReturnId),
                'Return', 'Return',
                'IssueReturn', NEW.IssueReturnId, 
                (SELECT ReturnNumber FROM IssueReturns WHERE RecCode = NEW.IssueReturnId),
                NEW.AcceptedQuantity,
                (SELECT CurrentStock - NEW.AcceptedQuantity FROM Inventory WHERE RecCode = inv_id),
                (SELECT CurrentStock FROM Inventory WHERE RecCode = inv_id),
                NEW.Unit, NEW.ReturnCondition,
                'Material returned from issue', NEW.AcceptedBy, 1, NEW.UpdateUser
            );
        END IF;
    END IF;
END//

-- Trigger to update inventory on stock transfers
CREATE TRIGGER trg_update_inventory_on_stock_transfer
AFTER UPDATE ON StockTransfers
FOR EACH ROW
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE transfer_item_id VARCHAR(36);
    DECLARE item_master_id VARCHAR(36);
    DECLARE transfer_qty DECIMAL(12,3);
    DECLARE received_qty DECIMAL(12,3);
    DECLARE item_unit VARCHAR(20);
    DECLARE from_inv_id VARCHAR(36);
    DECLARE to_inv_id VARCHAR(36);
    
    DECLARE transfer_cursor CURSOR FOR
        SELECT RecCode, ItemMasterId, TransferQuantity, ReceivedQuantity, Unit
        FROM StockTransferItems 
        WHERE TransferId = NEW.RecCode AND ActiveFlag = 1;
    
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    -- Handle dispatch (outgoing inventory update)
    IF NEW.TransferStatus = 'InTransit' AND OLD.TransferStatus != 'InTransit' THEN
        OPEN transfer_cursor;
        
        read_loop: LOOP
            FETCH transfer_cursor INTO transfer_item_id, item_master_id, transfer_qty, received_qty, item_unit;
            IF done THEN
                LEAVE read_loop;
            END IF;
            
            -- Reduce from source location
            SELECT RecCode INTO from_inv_id
            FROM Inventory 
            WHERE LocationId = NEW.FromLocationId AND ItemMasterId = item_master_id;
            
            IF from_inv_id IS NOT NULL THEN
                UPDATE Inventory 
                SET CurrentStock = CurrentStock - transfer_qty,
                    AvailableStock = AvailableStock - transfer_qty,
                    TotalTransferredOut = TotalTransferredOut + transfer_qty,
                    LastMovementDate = NEW.DispatchDate,
                    LastMovementType = 'Transfer_Out',
                    LastMovementQuantity = -transfer_qty
                WHERE RecCode = from_inv_id;
                
                -- Create outgoing movement record
                INSERT INTO InventoryMovements (
                    RecCode, InventoryId, MovementDate, MovementType, MovementCategory,
                    ReferenceType, ReferenceId, ReferenceNumber, MovementQuantity,
                    PreviousStock, NewStock, Unit, FromLocation, ToLocation,
                    MovementReason, MovementBy, IsSystemGenerated, InsertUser
                ) VALUES (
                    UUID(), from_inv_id, NEW.DispatchDate, 'Transfer_Out', 'Transfer',
                    'StockTransfer', NEW.RecCode, NEW.TransferNumber, -transfer_qty,
                    (SELECT CurrentStock + transfer_qty FROM Inventory WHERE RecCode = from_inv_id),
                    (SELECT CurrentStock FROM Inventory WHERE RecCode = from_inv_id),
                    item_unit, 
                    (SELECT LocationName FROM Locations WHERE RecCode = NEW.FromLocationId),
                    (SELECT LocationName FROM Locations WHERE RecCode = NEW.ToLocationId),
                    NEW.TransferReason, NEW.DispatchedBy, 1, NEW.UpdateUser
                );
            END IF;
        END LOOP;
        
        CLOSE transfer_cursor;
    END IF;
    
    -- Handle receipt (incoming inventory update)
    IF NEW.TransferStatus = 'Completed' AND OLD.TransferStatus != 'Completed' THEN
        SET done = FALSE;
        OPEN transfer_cursor;
        
        read_loop2: LOOP
            FETCH transfer_cursor INTO transfer_item_id, item_master_id, transfer_qty, received_qty, item_unit;
            IF done THEN
                LEAVE read_loop2;
            END IF;
            
            -- Add to destination location
            SELECT RecCode INTO to_inv_id
            FROM Inventory 
            WHERE LocationId = NEW.ToLocationId AND ItemMasterId = item_master_id;
            
            IF to_inv_id IS NULL THEN
                SET to_inv_id = UUID();
                INSERT INTO Inventory (
                    RecCode, LocationId, ProjectNodeId, ItemMasterId, 
                    CurrentStock, AvailableStock, TotalTransferredIn,
                    LastMovementDate, LastMovementType, LastMovementQuantity,
                    InsertUser
                ) VALUES (
                    to_inv_id, NEW.ToLocationId, NEW.ToProjectNodeId, item_master_id,
                    received_qty, received_qty, received_qty,
                    NEW.ActualReceiptDate, 'Transfer_In', received_qty, NEW.UpdateUser
                );
            ELSE
                UPDATE Inventory 
                SET CurrentStock = CurrentStock + received_qty,
                    AvailableStock = AvailableStock + received_qty,
                    TotalTransferredIn = TotalTransferredIn + received_qty,
                    LastMovementDate = NEW.ActualReceiptDate,
                    LastMovementType = 'Transfer_In',
                    LastMovementQuantity = received_qty
                WHERE RecCode = to_inv_id;
            END IF;
            
            -- Create incoming movement record
            INSERT INTO InventoryMovements (
                RecCode, InventoryId, MovementDate, MovementType, MovementCategory,
                ReferenceType, ReferenceId, ReferenceNumber, MovementQuantity,
                PreviousStock, NewStock, Unit, FromLocation, ToLocation,
                MovementReason, MovementBy, ReceivedBy, IsSystemGenerated, InsertUser
            ) VALUES (
                UUID(), to_inv_id, NEW.ActualReceiptDate, 'Transfer_In', 'Transfer',
                'StockTransfer', NEW.RecCode, NEW.TransferNumber, received_qty,
                (SELECT CurrentStock - received_qty FROM Inventory WHERE RecCode = to_inv_id),
                (SELECT CurrentStock FROM Inventory WHERE RecCode = to_inv_id),
                item_unit,
                (SELECT LocationName FROM Locations WHERE RecCode = NEW.FromLocationId),
                (SELECT LocationName FROM Locations WHERE RecCode = NEW.ToLocationId),
                NEW.TransferReason, NEW.DispatchedBy, NEW.ReceivedBy, 1, NEW.UpdateUser
            );
        END LOOP;
        
        CLOSE transfer_cursor;
    END IF;
END//

DELIMITER ;

-- ============================================================================
-- COMPREHENSIVE VIEWS FOR DASHBOARD AND REPORTING
-- ============================================================================

-- Complete Inventory Dashboard
CREATE VIEW vw_inventory_dashboard AS
SELECT 
    i.RecCode AS InventoryId,
    l.LocationName,
    l.LocationType,
    pn.NodeName AS ProjectName,
    im.ItemCode,
    im.ItemName,
    ic.CategoryName AS ItemCategory,
    i.CurrentStock,
    i.AvailableStock,
    i.ReservedStock,
    i.MinimumStock,
    i.MaximumStock,
    im.BaseUnit,
    i.StockStatus,
    i.TotalStockValue,
    i.AverageUnitCost,
    i.LastMovementDate,
    i.LastMovementType,
    i.DaysOfStockAvailable,
    i.AverageMonthlyConsumption,
    CASE 
        WHEN i.CurrentStock <= i.MinimumStock THEN 'Low Stock'
        WHEN i.CurrentStock >= i.MaximumStock THEN 'Over Stock'
        WHEN i.HasExpiringItems = 1 THEN 'Expiring Items'
        WHEN i.HasDamagedItems = 1 THEN 'Damaged Items'
        ELSE 'Normal'
    END AS AlertStatus,
    i.IsLowStock,
    i.IsOverStock,
    i.HasExpiringItems,
    i.HasDamagedItems
FROM Inventory i
JOIN Locations l ON i.LocationId = l.RecCode
LEFT JOIN ProjectNodes pn ON i.ProjectNodeId = pn.RecCode
JOIN ItemsMaster im ON i.ItemMasterId = im.RecCode
JOIN ItemCategories ic ON im.ItemCategoryId = ic.RecCode
WHERE i.ActiveFlag = 1 AND i.IsActive = 1;

-- Material Flow Tracking View
CREATE VIEW vw_material_flow_tracking AS
SELECT 
    im.ItemCode,
    im.ItemName,
    l.LocationName,
    COALESCE(SUM(CASE WHEN im_mov.MovementType = 'GRN' THEN im_mov.MovementQuantity ELSE 0 END), 0) AS TotalReceived,
    COALESCE(SUM(CASE WHEN im_mov.MovementType = 'Issue' THEN ABS(im_mov.MovementQuantity) ELSE 0 END), 0) AS TotalIssued,
    COALESCE(SUM(CASE WHEN im_mov.MovementType = 'Return' THEN im_mov.MovementQuantity ELSE 0 END), 0) AS TotalReturned,
    COALESCE(SUM(CASE WHEN im_mov.MovementType = 'Transfer_In' THEN im_mov.MovementQuantity ELSE 0 END), 0) AS TotalTransferIn,
    COALESCE(SUM(CASE WHEN im_mov.MovementType = 'Transfer_Out' THEN ABS(im_mov.MovementQuantity) ELSE 0 END), 0) AS TotalTransferOut,
    i.CurrentStock,
    MAX(im_mov.MovementDate) AS LastMovementDate
FROM ItemsMaster im
JOIN Inventory i ON im.RecCode = i.ItemMasterId
JOIN Locations l ON i.LocationId = l.RecCode
LEFT JOIN InventoryMovements im_mov ON i.RecCode = im_mov.InventoryId AND im_mov.ActiveFlag = 1
WHERE im.ActiveFlag = 1 AND i.ActiveFlag = 1
GROUP BY im.RecCode, im.ItemCode, im.ItemName, l.LocationName, i.CurrentStock;

-- Work Performance Analysis View
CREATE VIEW vw_work_performance_analysis AS
SELECT 
    i.RecCode AS IssueId,
    i.IssueNumber,
    i.IssuedToType,
    COALESCE(u.FullName, s.CompanyName) AS IssuedToName,
    i.IssuePurpose,
    i.WorkDescription,
    i.IssueDate,
    i.ExpectedWorkCompletionDate,
    i.WorkStartDate,
    i.WorkCompletionDate,
    i.WorkStatus,
    i.WorkCompletionPercentage,
    i.WorkQualityRating,
    i.PerformanceRating,
    DATEDIFF(i.WorkCompletionDate, i.WorkStartDate) AS ActualWorkDays,
    DATEDIFF(i.ExpectedWorkCompletionDate, i.IssueDate) AS ExpectedWorkDays,
    CASE 
        WHEN i.WorkCompletionDate <= i.ExpectedWorkCompletionDate THEN 'On Time'
        WHEN i.WorkCompletionDate IS NULL AND CURRENT_DATE() > i.ExpectedWorkCompletionDate THEN 'Overdue'
        WHEN i.WorkCompletionDate > i.ExpectedWorkCompletionDate THEN 'Delayed'
        ELSE 'In Progress'
    END AS DeliveryStatus,
    i.TotalIssueValue,
    i.ReturnStatus,
    ir.OverallPerformanceRating AS ReturnPerformanceRating,
    COUNT(iri.RecCode) AS ItemsReturned
FROM Issues i
LEFT JOIN Users u ON i.IssuedToUserId = u.RecCode
LEFT JOIN Stakeholders s ON i.IssuedToStakeholderId = s.RecCode
LEFT JOIN IssueReturns ir ON i.RecCode = ir.IssueId
LEFT JOIN IssueReturnItems iri ON ir.RecCode = iri.IssueReturnId AND iri.ActiveFlag = 1
WHERE i.ActiveFlag = 1
GROUP BY i.RecCode, i.IssueNumber, i.IssuedToType, u.FullName, s.CompanyName, 
         i.IssuePurpose, i.WorkDescription, i.IssueDate, i.ExpectedWorkCompletionDate,
         i.WorkStartDate, i.WorkCompletionDate, i.WorkStatus, i.WorkCompletionPercentage,
         i.WorkQualityRating, i.PerformanceRating, i.TotalIssueValue, i.ReturnStatus,
         ir.OverallPerformanceRating;

-- ============================================================================
-- FINAL PERFORMANCE INDEXES
-- ============================================================================

-- Stock Transfer Performance
CREATE INDEX idx_transfer_workflow ON StockTransfers (TransferStatus, ApprovalStatus, TransferDate DESC);
CREATE INDEX idx_transfer_locations_flow ON StockTransfers (FromLocationId, ToLocationId, TransferDate DESC);

-- Issues Performance
CREATE INDEX idx_issues_workflow ON Issues (IssueStatus, WorkStatus, ReturnStatus);
CREATE INDEX idx_issues_performance ON Issues (IssuedToType, IssuedToUserId, IssuedToStakeholderId, IssueDate DESC);
CREATE INDEX idx_issues_work_tracking ON Issues (WorkStatus, ExpectedWorkCompletionDate, WorkCompletionDate);

-- Issue Returns Performance
CREATE INDEX idx_issue_returns_workflow ON IssueReturns (ReturnStatus, WorkCompletionStatus);
CREATE INDEX idx_issue_returns_performance ON IssueReturns (OverallPerformanceRating DESC, TimelyCompletion);

-- Inventory Performance
CREATE INDEX idx_inventory_alerts ON Inventory (IsLowStock, IsOverStock, HasExpiringItems, StockStatus);
CREATE INDEX idx_inventory_value_analysis ON Inventory (TotalStockValue DESC, StockTurnoverRatio DESC);
CREATE INDEX idx_inventory_movement_analysis ON InventoryMovements (MovementDate DESC, MovementType, MovementCategory);

-- ============================================================================
-- SUMMARY STATISTICS VIEW
-- ============================================================================

CREATE VIEW vw_procurement_summary_statistics AS
SELECT 
    'Vendors' AS Category,
    COUNT(*) AS TotalCount,
    SUM(CASE WHEN VendorStatus = 'Approved' THEN 1 ELSE 0 END) AS ApprovedCount,
    AVG(OverallRating) AS AverageRating
FROM Vendors WHERE ActiveFlag = 1

UNION ALL

SELECT 
    'Purchase Orders' AS Category,
    COUNT(*) AS TotalCount,
    SUM(CASE WHEN POStatus = 'Completed' THEN 1 ELSE 0 END) AS CompletedCount,
    AVG(DeliveryCompletionPercentage) AS AverageCompletion
FROM PurchaseOrders WHERE ActiveFlag = 1

UNION ALL

SELECT 
    'GRNs' AS Category,
    COUNT(*) AS TotalCount,
    SUM(CASE WHEN GRNStatus = 'FullyAccepted' THEN 1 ELSE 0 END) AS AcceptedCount,
    AVG(CASE WHEN GRNStatus = 'FullyAccepted' THEN 100 ELSE 0 END) AS AcceptanceRate
FROM GRNs WHERE ActiveFlag = 1

UNION ALL

SELECT 
    'Issues' AS Category,
    COUNT(*) AS TotalCount,
    SUM(CASE WHEN WorkStatus = 'Completed' THEN 1 ELSE 0 END) AS CompletedCount,
    AVG(WorkCompletionPercentage) AS AverageCompletion
FROM Issues WHERE ActiveFlag = 1

UNION ALL

SELECT 
    'Stock Transfers' AS Category,
    COUNT(*) AS TotalCount,
    SUM(CASE WHEN TransferStatus = 'Completed' THEN 1 ELSE 0 END) AS CompletedCount,
    AVG(CASE WHEN TransferStatus = 'Completed' THEN 100 ELSE 0 END) AS CompletionRate
FROM StockTransfers WHERE ActiveFlag = 1

UNION ALL

SELECT 
    'Returns' AS Category,
    COUNT(*) AS TotalCount,
    SUM(CASE WHEN ResolutionStatus = 'Resolved' THEN 1 ELSE 0 END) AS ResolvedCount,
    AVG(CASE WHEN ResolutionStatus = 'Resolved' THEN 100 ELSE 0 END) AS ResolutionRate
FROM Returns WHERE ActiveFlag = 1;

-- ============================================================================
-- COMPREHENSIVE STORED PROCEDURES FOR COMMON OPERATIONS
-- ============================================================================

DELIMITER //

-- Procedure to get complete material traceability
CREATE PROCEDURE sp_GetMaterialTraceability(
    IN p_qr_code VARCHAR(100)
)
BEGIN
    DECLARE v_grn_item_id VARCHAR(36);
    DECLARE v_grn_id VARCHAR(36);
    
    -- Find the GRN item from QR code
    SELECT RecCode, GRNId INTO v_grn_item_id, v_grn_id
    FROM GRNItems 
    WHERE GRNItemQRCode = p_qr_code OR QRCode = p_qr_code;
    
    IF v_grn_item_id IS NOT NULL THEN
        -- Return complete traceability chain
        SELECT 
            'Original Receipt' AS Stage,
            g.GRNNumber AS DocumentNumber,
            g.GRNDate AS TransactionDate,
            v.CompanyName AS Party,
            po.PONumber AS ReferenceDocument,
            gi.ReceivedQuantity AS Quantity,
            gi.AcceptedQuantity AS ProcessedQuantity,
            gi.Unit,
            gi.BatchNumber,
            gi.StorageLocation AS Location
        FROM GRNItems gi
        JOIN GRNs g ON gi.GRNId = g.RecCode
        JOIN Vendors v ON g.VendorId = v.RecCode
        JOIN PurchaseOrders po ON g.POId = po.RecCode
        WHERE gi.RecCode = v_grn_item_id
        
        UNION ALL
        
        -- Stock transfers where this item was moved
        SELECT 
            'Stock Transfer Out' AS Stage,
            st.TransferNumber AS DocumentNumber,
            st.TransferDate AS TransactionDate,
            l_to.LocationName AS Party,
            '' AS ReferenceDocument,
            sti.TransferQuantity AS Quantity,
            sti.ReceivedQuantity AS ProcessedQuantity,
            sti.Unit,
            sti.BatchNumber,
            sti.DestinationStorageLocation AS Location
        FROM StockTransferItems sti
        JOIN StockTransfers st ON sti.TransferId = st.RecCode
        JOIN Locations l_to ON st.ToLocationId = l_to.RecCode
        WHERE sti.SourceGRNItemId = v_grn_item_id
        
        UNION ALL
        
        -- Issues where this material was used
        SELECT 
            'Material Issue' AS Stage,
            i.IssueNumber AS DocumentNumber,
            i.IssueDate AS TransactionDate,
            COALESCE(u.FullName, s.CompanyName) AS Party,
            i.WorkOrderNumber AS ReferenceDocument,
            ii.IssuedQuantity AS Quantity,
            ii.ReturnedQuantity AS ProcessedQuantity,
            ii.Unit,
            ii.BatchNumber,
            'Issued for Work' AS Location
        FROM IssueItems ii
        JOIN Issues i ON ii.IssueId = i.RecCode
        LEFT JOIN Users u ON i.IssuedToUserId = u.RecCode
        LEFT JOIN Stakeholders s ON i.IssuedToStakeholderId = s.RecCode
        WHERE ii.SourceGRNItemId = v_grn_item_id
        
        ORDER BY TransactionDate;
    ELSE
        SELECT 'QR Code not found' AS Error;
    END IF;
END//

-- Procedure to calculate inventory valuation
CREATE PROCEDURE sp_CalculateInventoryValuation(
    IN p_location_id VARCHAR(36),
    IN p_as_of_date DATE
)
BEGIN
    SELECT 
        im.ItemCode,
        im.ItemName,
        ic.CategoryName,
        i.CurrentStock,
        i.Unit,
        i.AverageUnitCost,
        (i.CurrentStock * i.AverageUnitCost) AS TotalValue,
        i.LastMovementDate,
        l.LocationName
    FROM Inventory i
    JOIN ItemsMaster im ON i.ItemMasterId = im.RecCode
    JOIN ItemCategories ic ON im.ItemCategoryId = ic.RecCode
    JOIN Locations l ON i.LocationId = l.RecCode
    WHERE (p_location_id IS NULL OR i.LocationId = p_location_id)
    AND i.LastMovementDate <= p_as_of_date
    AND i.CurrentStock > 0
    AND i.ActiveFlag = 1
    ORDER BY TotalValue DESC;
    
    -- Summary totals
    SELECT 
        COUNT(*) AS TotalItems,
        SUM(i.CurrentStock * i.AverageUnitCost) AS TotalInventoryValue,
        AVG(i.StockTurnoverRatio) AS AverageStockTurnover
    FROM Inventory i
    WHERE (p_location_id IS NULL OR i.LocationId = p_location_id)
    AND i.LastMovementDate <= p_as_of_date
    AND i.CurrentStock > 0
    AND i.ActiveFlag = 1;
END//

-- Procedure to get vendor performance report
CREATE PROCEDURE sp_GetVendorPerformanceReport(
    IN p_vendor_id VARCHAR(36),
    IN p_from_date DATE,
    IN p_to_date DATE
)
BEGIN
    SELECT 
        v.CompanyName,
        v.OverallRating,
        COUNT(DISTINCT po.RecCode) AS TotalPOs,
        SUM(po.GrandTotal) AS TotalPOValue,
        AVG(po.DeliveryCompletionPercentage) AS AvgDeliveryCompletion,
        COUNT(DISTINCT g.RecCode) AS TotalGRNs,
        AVG(DATEDIFF(g.GRNDate, po.ExpectedDeliveryStartDate)) AS AvgDeliveryDelayDays,
        COUNT(DISTINCT r.RecCode) AS TotalReturns,
        SUM(r.TotalReturnValue) AS TotalReturnValue,
        AVG(CASE WHEN g.GRNDate <= po.ExpectedDeliveryEndDate THEN 1 ELSE 0 END) * 100 AS OnTimeDeliveryPercentage,
        AVG(g.DeliveryRating) AS AvgDeliveryRating,
        v.QualityIssues,
        v.OnTimeDeliveries,
        v.TotalOrders
    FROM Vendors v
    LEFT JOIN PurchaseOrders po ON v.RecCode = po.VendorId 
        AND po.PODate BETWEEN p_from_date AND p_to_date
        AND po.ActiveFlag = 1
    LEFT JOIN GRNs g ON po.RecCode = g.POId AND g.ActiveFlag = 1
    LEFT JOIN Returns r ON v.RecCode = r.VendorId 
        AND r.ReturnDate BETWEEN p_from_date AND p_to_date
        AND r.ActiveFlag = 1
    WHERE (p_vendor_id IS NULL OR v.RecCode = p_vendor_id)
    AND v.ActiveFlag = 1
    GROUP BY v.RecCode, v.CompanyName, v.OverallRating, v.QualityIssues, 
             v.OnTimeDeliveries, v.TotalOrders
    ORDER BY v.OverallRating DESC, TotalPOValue DESC;
END//

-- Procedure to get material consumption analysis
CREATE PROCEDURE sp_GetMaterialConsumptionAnalysis(
    IN p_project_id VARCHAR(36),
    IN p_item_category_id VARCHAR(36),
    IN p_from_date DATE,
    IN p_to_date DATE
)
BEGIN
    SELECT 
        im.ItemCode,
        im.ItemName,
        ic.CategoryName,
        SUM(ii.IssuedQuantity) AS TotalIssued,
        SUM(ii.ReturnedQuantity) AS TotalReturned,
        SUM(ii.ConsumedQuantity) AS TotalConsumed,
        SUM(ii.WastedQuantity) AS TotalWasted,
        im.Unit,
        AVG(ii.IssuedQuantity - ii.ReturnedQuantity) AS AvgNetConsumption,
        COUNT(DISTINCT i.RecCode) AS NumberOfIssues,
        SUM(ii.TotalValue) AS TotalValue,
        (SUM(ii.WastedQuantity) / NULLIF(SUM(ii.IssuedQuantity), 0)) * 100 AS WastagePercentage,
        (SUM(ii.ReturnedQuantity) / NULLIF(SUM(ii.IssuedQuantity), 0)) * 100 AS ReturnPercentage
    FROM IssueItems ii
    JOIN Issues i ON ii.IssueId = i.RecCode
    JOIN ItemsMaster im ON ii.ItemMasterId = im.RecCode
    JOIN ItemCategories ic ON im.ItemCategoryId = ic.RecCode
    WHERE i.IssueDate BETWEEN p_from_date AND p_to_date
    AND (p_project_id IS NULL OR i.ProjectNodeId = p_project_id)
    AND (p_item_category_id IS NULL OR im.ItemCategoryId = p_item_category_id)
    AND i.ActiveFlag = 1 AND ii.ActiveFlag = 1
    GROUP BY im.RecCode, im.ItemCode, im.ItemName, ic.CategoryName, im.Unit
    HAVING TotalIssued > 0
    ORDER BY TotalConsumed DESC, WastagePercentage DESC;
END//

DELIMITER ;

-- ============================================================================
-- FINAL SUMMARY AND COMPLETION MESSAGE
-- ============================================================================

-- Create a master workflow status view
CREATE VIEW vw_procurement_workflow_status AS
SELECT 
    'Indents' AS Stage,
    COUNT(*) AS Total,
    SUM(CASE WHEN IndentStatus = 'Completed' THEN 1 ELSE 0 END) AS Completed,
    SUM(CASE WHEN ApprovalStatus = 'Pending' THEN 1 ELSE 0 END) AS PendingApproval,
    SUM(CASE WHEN ProcurementStatus = 'Open' THEN 1 ELSE 0 END) AS Open
FROM Indents WHERE ActiveFlag = 1

UNION ALL

SELECT 
    'RFQs' AS Stage,
    COUNT(*) AS Total,
    SUM(CASE WHEN RFQStatus = 'Closed' THEN 1 ELSE 0 END) AS Completed,
    SUM(CASE WHEN ApprovalStatus = 'Pending' THEN 1 ELSE 0 END) AS PendingApproval,
    SUM(CASE WHEN EvaluationStatus = 'Pending' THEN 1 ELSE 0 END) AS Open
FROM RFQs WHERE ActiveFlag = 1

UNION ALL

SELECT 
    'Purchase Orders' AS Stage,
    COUNT(*) AS Total,
    SUM(CASE WHEN POStatus = 'Completed' THEN 1 ELSE 0 END) AS Completed,
    SUM(CASE WHEN ApprovalStatus = 'Pending' THEN 1 ELSE 0 END) AS PendingApproval,
    SUM(CASE WHEN POStatus IN ('Draft', 'Approved', 'Sent', 'InProgress') THEN 1 ELSE 0 END) AS Open
FROM PurchaseOrders WHERE ActiveFlag = 1

UNION ALL

SELECT 
    'GRNs' AS Stage,
    COUNT(*) AS Total,
    SUM(CASE WHEN GRNStatus = 'FullyAccepted' THEN 1 ELSE 0 END) AS Completed,
    SUM(CASE WHEN ApprovalStatus = 'Pending' THEN 1 ELSE 0 END) AS PendingApproval,
    SUM(CASE WHEN GRNStatus IN ('Pending', 'PartiallyAccepted', 'UnderReview') THEN 1 ELSE 0 END) AS Open
FROM GRNs WHERE ActiveFlag = 1

UNION ALL

SELECT 
    'Issues' AS Stage,
    COUNT(*) AS Total,
    SUM(CASE WHEN IssueStatus = 'Closed' THEN 1 ELSE 0 END) AS Completed,
    SUM(CASE WHEN ApprovalStatus = 'Pending' THEN 1 ELSE 0 END) AS PendingApproval,
    SUM(CASE WHEN IssueStatus IN ('Draft', 'Approved', 'Issued', 'InUse') THEN 1 ELSE 0 END) AS Open
FROM Issues WHERE ActiveFlag = 1

UNION ALL

SELECT 
    'Stock Transfers' AS Stage,
    COUNT(*) AS Total,
    SUM(CASE WHEN TransferStatus = 'Completed' THEN 1 ELSE 0 END) AS Completed,
    SUM(CASE WHEN ApprovalStatus = 'Pending' THEN 1 ELSE 0 END) AS PendingApproval,
    SUM(CASE WHEN TransferStatus IN ('Draft', 'Approved', 'InTransit') THEN 1 ELSE 0 END) AS Open
FROM StockTransfers WHERE ActiveFlag = 1;

