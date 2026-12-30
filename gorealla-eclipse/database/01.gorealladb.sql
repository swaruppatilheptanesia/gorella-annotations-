-- Enhanced Gorealla Developer Platform Database Schema
-- Multi-Company Architecture: Separate Database per Company
-- UTF8MB4 compatible for multilingual support

-- ============================================================================
-- ENHANCEMENT 3: Users Table
-- ============================================================================

-- Users Master Table
CREATE TABLE Users (
    RecCode VARCHAR(36) PRIMARY KEY,
    Email VARCHAR(100) NOT NULL UNIQUE,
    Mobile VARCHAR(20),
    Password VARCHAR(255) NOT NULL, -- Encrypted password
    ShortName VARCHAR(50) NOT NULL,
    FullName VARCHAR(150),
    UserRole VARCHAR(50) DEFAULT 'User', -- Admin, ProjectManager, User, Viewer
    ProfilePicture VARCHAR(500),
    IsEmailVerified BIT DEFAULT 0,
    IsMobileVerified BIT DEFAULT 0,
    Otp VARCHAR(10),
    OtpExpiry TIMESTAMP NULL,
    LastLoginDate TIMESTAMP NULL,
    LoginAttempts INT DEFAULT 0,
    IsAccountLocked BIT DEFAULT 0,
    AccountLockedUntil TIMESTAMP NULL,
    UserStatus VARCHAR(20) DEFAULT 'Active', -- Active, Suspended, Inactive
    Timezone VARCHAR(50) DEFAULT 'Asia/Kolkata',
    Language VARCHAR(10) DEFAULT 'en',
    UserPreferences JSON, -- UI preferences, notification settings
    
    -- Default Fields
    InsertUser VARCHAR(36),
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    UNIQUE KEY uk_user_mobile (Mobile),

    INDEX idx_mobile (Mobile),
    INDEX idx_user_role (UserRole, UserStatus),
    INDEX idx_user_status (UserStatus, ActiveFlag),
    INDEX idx_otp_expiry (OtpExpiry),
    INDEX idx_last_login (LastLoginDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tree Categories Definition (RCC, Semifinished, Finished, etc.)
CREATE TABLE TreeCategories (
    RecCode VARCHAR(36) PRIMARY KEY,
    CategoryName VARCHAR(100) NOT NULL,
    CategoryDescription TEXT,
    IconName VARCHAR(50),
    ColorCode VARCHAR(7), -- Hex color code
    IsSystemCategory BIT DEFAULT 0, -- System vs User defined
    DisplayOrder INT DEFAULT 0,
    CategoryMetadata JSON, -- Additional category-specific settings
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    
    UNIQUE KEY uk_category_name (CategoryName, ActiveFlag),
    INDEX idx_system_categories (IsSystemCategory, DisplayOrder)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tag Categories Master (Structured Tags)
CREATE TABLE TagCategories (
    RecCode VARCHAR(36) PRIMARY KEY,
    CategoryName VARCHAR(100) NOT NULL,
    CategoryDescription TEXT,
    CategoryType VARCHAR(20) DEFAULT 'Structured', -- Structured, FreeForm
    IconName VARCHAR(50),
    ColorCode VARCHAR(7), -- Hex color code
    IsSystemCategory BIT DEFAULT 0,
    IsMultiSelect BIT DEFAULT 1, -- Allow multiple values per category
    DisplayOrder INT DEFAULT 0,
    CategoryMetadata JSON, -- Additional settings
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    
    UNIQUE KEY uk_tag_category_name (CategoryName, ActiveFlag),
    INDEX idx_category_type (CategoryType, DisplayOrder),
    INDEX idx_system_categories (IsSystemCategory, DisplayOrder)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tag Definitions (Controlled Values for Structured Tags)
CREATE TABLE TagDefinitions (
    RecCode VARCHAR(36) PRIMARY KEY,
    TagCategoryId VARCHAR(36) NOT NULL,
    TagName VARCHAR(100) NOT NULL,
    TagDisplayName VARCHAR(150),
    TagDescription TEXT,
    TagValue VARCHAR(200) NOT NULL, -- The actual tag value
    IconName VARCHAR(50),
    ColorCode VARCHAR(7),
    IsDefault BIT DEFAULT 0,
    DisplayOrder INT DEFAULT 0,
    TagMetadata JSON,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (TagCategoryId) REFERENCES TagCategories(RecCode),
    
    UNIQUE KEY uk_tag_value_category (TagCategoryId, TagValue, ActiveFlag),
    INDEX idx_tag_category (TagCategoryId, DisplayOrder),
    INDEX idx_tag_value (TagValue),
    INDEX idx_default_tags (IsDefault, DisplayOrder)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tag Permissions (Role-based access control for tags)
CREATE TABLE TagPermissions (
    RecCode VARCHAR(36) PRIMARY KEY,
    TagCategoryId VARCHAR(36),
    TagDefinitionId VARCHAR(36),
    UserRole VARCHAR(50) NOT NULL,
    PermissionType VARCHAR(20) NOT NULL, -- View, Create, Edit, Delete
    IsAllowed BIT DEFAULT 1,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (TagCategoryId) REFERENCES TagCategories(RecCode),
    FOREIGN KEY (TagDefinitionId) REFERENCES TagDefinitions(RecCode),
    
    UNIQUE KEY uk_tag_permission (TagCategoryId, TagDefinitionId, UserRole, PermissionType),
    INDEX idx_user_role_permission (UserRole, PermissionType, IsAllowed),
    INDEX idx_tag_permissions (TagCategoryId, TagDefinitionId, PermissionType)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Node Types
CREATE TABLE NodeTypes (
    RecCode VARCHAR(36) PRIMARY KEY,
    TypeName VARCHAR(100) NOT NULL,
    TypeDescription TEXT,
    IconName VARCHAR(50),
    ColorCode VARCHAR(7), -- Hex color code
    DefaultProperties JSON, -- Template for properties
    IsSystemType BIT DEFAULT 0, -- System vs User defined
    DisplayOrder INT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    
    UNIQUE KEY uk_typename (TypeName, ActiveFlag),
    INDEX idx_system_types (IsSystemType, DisplayOrder)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Unified Project Tree Nodes (Projects are root nodes)
CREATE TABLE ProjectNodes (
    RecCode VARCHAR(36) PRIMARY KEY,
    ParentNodeId VARCHAR(36), -- NULL for root nodes (Projects)
    NodeTypeId VARCHAR(36) NOT NULL,
    TreeCategoryId VARCHAR(36), -- RCC, Semifinished, Finished trees (only for root nodes)
    NodeName VARCHAR(200) NOT NULL,
    NodeDescription TEXT,
    NodeOrder INT DEFAULT 0, -- Order among siblings
    TreePath VARCHAR(1000), -- Materialized path for efficient queries
    TreeLevel INT DEFAULT 0, -- Depth level in tree (0 = Project root)
    
    -- Project-specific Fields (for root nodes only)
    ProjectType VARCHAR(50), -- Residential, Commercial, Mixed-use
    ProjectManager VARCHAR(36),
    ProjectLocation VARCHAR(500),
    Currency VARCHAR(3) DEFAULT 'INR',
    
    -- Common Progress Fields
    CompletionPercentage DECIMAL(5,2) DEFAULT 0.00,
    StartDate DATE,
    EndDate DATE,
    ActualStartDate DATE,
    ActualEndDate DATE,
    Status VARCHAR(50) DEFAULT 'Not Started',
    Priority VARCHAR(20) DEFAULT 'Medium',
    
    -- Financial Fields
    BudgetAmount DECIMAL(15,2) DEFAULT 0.00,
    ActualCost DECIMAL(15,2) DEFAULT 0.00,
    
    -- Dynamic Properties (Hybrid Approach)
    CustomProperties JSON, -- Simple, unstructured properties for flexibility
    -- Structured properties stored in NodeProperties table via foreign key
    
    -- Tree Management
    IsRootNode BIT DEFAULT 0, -- TRUE for Project roots
    RootNodeId VARCHAR(36), -- Reference to root project (for performance)
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (ParentNodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (NodeTypeId) REFERENCES NodeTypes(RecCode),
    FOREIGN KEY (TreeCategoryId) REFERENCES TreeCategories(RecCode),
    FOREIGN KEY (RootNodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (ProjectManager) REFERENCES Users(RecCode),
    
    INDEX idx_parent_hierarchy (ParentNodeId, TreeLevel, ActiveFlag),
    -- INDEX idx_tree_path (TreePath),
    INDEX idx_node_type (NodeTypeId),
    INDEX idx_completion (CompletionPercentage),
    INDEX idx_status_priority (Status, Priority),
    INDEX idx_tree_level (TreeLevel),
    INDEX idx_root_nodes (IsRootNode, TreeCategoryId, ActiveFlag),
    INDEX idx_tree_category (TreeCategoryId, IsRootNode),
    INDEX idx_root_reference (RootNodeId, TreeLevel),
    INDEX idx_project_manager (ProjectManager, Status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Property Definitions (Metadata for structured properties)
CREATE TABLE PropertyDefinitions (
    RecCode VARCHAR(36) PRIMARY KEY,
    NodeTypeId VARCHAR(36), -- Optional: Property specific to node type, NULL = global
    PropertyName VARCHAR(100) NOT NULL,
    PropertyDisplayName VARCHAR(150), -- User-friendly display name
    PropertyType VARCHAR(20) NOT NULL, -- Text, Number, Date, Boolean, Dropdown, Currency, Email, Phone
    IsRequired BIT DEFAULT 0,
    IsSearchable BIT DEFAULT 1,
    IsSystemProperty BIT DEFAULT 0, -- System vs User defined
    DefaultValue TEXT,
    ValidationRules JSON, -- {"min": 0, "max": 1000, "regex": "pattern", "options": ["A","B","C"]}
    DisplayOrder INT DEFAULT 0,
    PropertyGroup VARCHAR(50), -- Grouping for UI (Financial, Physical, Contact, etc.)
    HelpText TEXT, -- User guidance
    PropertyUnit VARCHAR(20), -- sqft, meters, days, etc.
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (NodeTypeId) REFERENCES NodeTypes(RecCode),
    
    UNIQUE KEY uk_property_name_nodetype (NodeTypeId, PropertyName, ActiveFlag),
    INDEX idx_property_type (PropertyType, IsSearchable),
    INDEX idx_system_properties (IsSystemProperty, DisplayOrder),
    INDEX idx_property_group (PropertyGroup, DisplayOrder)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Node Properties (EAV for structured/validated properties)
CREATE TABLE NodeProperties (
    RecCode VARCHAR(36) PRIMARY KEY,
    NodeId VARCHAR(36) NOT NULL,
    PropertyDefinitionId VARCHAR(36) NOT NULL,
    
    -- Value storage (use appropriate field based on PropertyType)
    TextValue TEXT,
    NumericValue DECIMAL(15,4),
    DateValue DATE,
    DateTimeValue TIMESTAMP,
    BooleanValue BIT,
    
    -- Metadata
    LastValidatedDate TIMESTAMP,
    ValidationStatus VARCHAR(20) DEFAULT 'Valid', -- Valid, Invalid, Pending
    ValidationErrors JSON, -- Array of validation error messages
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (NodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (PropertyDefinitionId) REFERENCES PropertyDefinitions(RecCode),
    
    UNIQUE KEY uk_node_property (NodeId, PropertyDefinitionId),
    INDEX idx_node_properties (NodeId, ActiveFlag),
    INDEX idx_property_definition (PropertyDefinitionId, ValidationStatus),
    INDEX idx_searchable_text (TextValue(255)), -- For text searches
    INDEX idx_searchable_numeric (NumericValue),
    INDEX idx_searchable_date (DateValue),
    INDEX idx_validation_status (ValidationStatus, LastValidatedDate)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Node Tags (Actual tag assignments to nodes)
CREATE TABLE NodeTags (
    RecCode VARCHAR(36) PRIMARY KEY,
    NodeId VARCHAR(36) NOT NULL,
    TagType VARCHAR(20) NOT NULL, -- Structured, FreeForm
    
    -- For Structured Tags
    TagCategoryId VARCHAR(36),
    TagDefinitionId VARCHAR(36),
    
    -- For Free-form Tags
    FreeFormTagValue VARCHAR(200),
    
    -- Common Fields
    TaggedBy VARCHAR(36) NOT NULL,
    TaggedDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    TagNotes TEXT, -- Optional notes about why this tag was applied
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (NodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (TagCategoryId) REFERENCES TagCategories(RecCode),
    FOREIGN KEY (TagDefinitionId) REFERENCES TagDefinitions(RecCode),
    FOREIGN KEY (TaggedBy) REFERENCES Users(RecCode),
    
    -- Ensure either structured or free-form tag is provided
    CONSTRAINT chk_tag_type_consistency CHECK (
        (TagType = 'Structured' AND TagDefinitionId IS NOT NULL AND FreeFormTagValue IS NULL) OR
        (TagType = 'FreeForm' AND FreeFormTagValue IS NOT NULL AND TagDefinitionId IS NULL)
    ),
    
    UNIQUE KEY uk_node_structured_tag (NodeId, TagDefinitionId),
    UNIQUE KEY uk_node_freeform_tag (NodeId, FreeFormTagValue),
    INDEX idx_node_tags (NodeId, TagType, ActiveFlag),
    INDEX idx_structured_tags (TagDefinitionId, TaggedDate DESC),
    INDEX idx_freeform_tags (FreeFormTagValue, TaggedDate DESC),
    INDEX idx_tagged_by (TaggedBy, TaggedDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ENHANCEMENT 4: Node Tasks with Start Date
CREATE TABLE NodeTasks (
    RecCode VARCHAR(36) PRIMARY KEY,
    NodeId VARCHAR(36) NOT NULL,
    TaskName VARCHAR(200) NOT NULL,
    TaskDescription TEXT,
    TaskType VARCHAR(50), -- Milestone, Delivery, Review, etc.
    Priority VARCHAR(20) DEFAULT 'Medium',
    Status VARCHAR(50) DEFAULT 'Pending',
    AssignedTo VARCHAR(36), -- Can be User or Stakeholder
    AssigneeType VARCHAR(20), -- User, Stakeholder
    StartDate DATE, -- ENHANCEMENT 4: Added Start Date
    DueDate DATE,
    CompletedDate DATE,
    EstimatedHours DECIMAL(8,2),
    ActualHours DECIMAL(8,2),
    TaskOrder INT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (NodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (AssignedTo) REFERENCES Users(RecCode),
    
    INDEX idx_node_tasks (NodeId, Status, ActiveFlag),
    INDEX idx_assigned_tasks (AssignedTo, AssigneeType, Status),
    INDEX idx_start_date (StartDate),
    INDEX idx_due_date (DueDate),
    INDEX idx_task_priority (Priority, Status),
    INDEX idx_task_type (TaskType, Status),
    INDEX idx_task_dates (StartDate, DueDate, Status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

alter table NodeTasks add PercentageCompleted int after Priority;

-- Node Gallery/Media
CREATE TABLE NodeGallery (
    RecCode VARCHAR(36) PRIMARY KEY,
    NodeId VARCHAR(36) NOT NULL,
    MediaType VARCHAR(20) NOT NULL, -- Image, Video, Document, Audio
    FileName VARCHAR(255) NOT NULL,
    OriginalFileName VARCHAR(255),
    FilePath VARCHAR(500),
    FileSize BIGINT,
    MimeType VARCHAR(100),
    Caption TEXT,
    MediaCategory VARCHAR(50), -- Progress, Issue, Before, After, Blueprint
    ThumbnailPath VARCHAR(500),
    UploadedDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    IsPublic BIT DEFAULT 1,
    SortOrder INT DEFAULT 0,
    Metadata JSON, -- EXIF data, GPS coordinates, etc.
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (NodeId) REFERENCES ProjectNodes(RecCode),
    
    INDEX idx_node_media (NodeId, MediaType, ActiveFlag),
    INDEX idx_media_category (MediaCategory, UploadedDate DESC),
    INDEX idx_public_media (IsPublic, MediaType),
    INDEX idx_media_type (MediaType, UploadedDate DESC),
    INDEX idx_uploaded_by (InsertUser, UploadedDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Node Notes/Comments
CREATE TABLE NodeNotes (
    RecCode VARCHAR(36) PRIMARY KEY,
    NodeId VARCHAR(36) NOT NULL,
    NoteType VARCHAR(50) DEFAULT 'General', -- General, Issue, Progress, Quality, Gallery
    Subject VARCHAR(200),
    NoteContent TEXT NOT NULL,
    IsImportant BIT DEFAULT 0,
    IsPrivate BIT DEFAULT 0, -- Visible only to creator
    ParentNoteId VARCHAR(36), -- For threaded comments
    AttachmentCount INT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (NodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (ParentNoteId) REFERENCES NodeNotes(RecCode),
    
    INDEX idx_node_notes (NodeId, NoteType, ActiveFlag),
    INDEX idx_note_thread (ParentNoteId),
    INDEX idx_important_notes (IsImportant, InsertDate DESC),
    INDEX idx_note_type (NoteType, InsertDate DESC),
    INDEX idx_user_notes (InsertUser, InsertDate DESC),
    FULLTEXT KEY ft_note_content (Subject, NoteContent)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
alter table NodeNotes add NodeGalleryId VARCHAR(36) after NodeId;
alter table NodeNotes add constraint fk_nodenodes_nodegallery FOREIGN key (NodeGalleryId) REFERENCES NodeGallery (RecCode);
alter table NodeNotes add FlagId VARCHAR(36) after NodeGalleryId;
create index idx_nodegallery_notes on NodeNotes (NodeId, NodeGalleryId);

-- Chats Table for messaging functionality
CREATE TABLE Chats (
    RecCode VARCHAR(36) PRIMARY KEY,
    NodeId VARCHAR(36), -- Optional: Chat can be associated with a specific node
    ProjectId VARCHAR(36), -- Optional: Chat can be project-wide
    ChatType VARCHAR(50) DEFAULT 'General', -- General, NodeSpecific, ProjectWide, Direct
    ChatTitle VARCHAR(200),
    ChatDescription TEXT,
    IsGroupChat BIT DEFAULT 1,
    CreatedBy VARCHAR(36) NOT NULL,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (NodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (ProjectId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (CreatedBy) REFERENCES Users(RecCode),
    
    INDEX idx_node_chats (NodeId, ChatType, ActiveFlag),
    INDEX idx_project_chats (ProjectId, ChatType, ActiveFlag),
    INDEX idx_chat_type (ChatType, InsertDate DESC),
    INDEX idx_created_by (CreatedBy, InsertDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Chat Messages
CREATE TABLE ChatMessages (
    RecCode VARCHAR(36) PRIMARY KEY,
    ChatId VARCHAR(36) NOT NULL,
    MessageContent TEXT NOT NULL,
    MessageType VARCHAR(20) DEFAULT 'Text', -- Text, Image, File, System
    ParentMessageId VARCHAR(36), -- For threaded replies
    IsEdited BIT DEFAULT 0,
    EditedDate TIMESTAMP NULL,
    IsDeleted BIT DEFAULT 0,
    DeletedDate TIMESTAMP NULL,
    AttachmentCount INT DEFAULT 0,
    MessageMetadata JSON, -- File info, image dimensions, etc.
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (ChatId) REFERENCES Chats(RecCode),
    FOREIGN KEY (ParentMessageId) REFERENCES ChatMessages(RecCode),
    
    INDEX idx_chat_messages (ChatId, InsertDate DESC),
    INDEX idx_threaded_messages (ParentMessageId, InsertDate ASC),
    INDEX idx_message_type (MessageType, InsertDate DESC),
    INDEX idx_user_messages (InsertUser, InsertDate DESC),
    FULLTEXT KEY ft_message_content (MessageContent)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- @Mentions Table (for Comments, Tasks, and Chats)
CREATE TABLE MentionedUsers (
    RecCode VARCHAR(36) PRIMARY KEY,
    MentionType VARCHAR(20) NOT NULL, -- Comment, Task, Chat
    
    -- Reference to source record
    NodeNoteId VARCHAR(36), -- For comments
    NodeTaskId VARCHAR(36), -- For tasks
    ChatMessageId VARCHAR(36), -- For chat messages
    
    MentionedUserId VARCHAR(36) NOT NULL,
    MentionContext TEXT, -- The text around the mention for context
    MentionPosition INT, -- Position in the text where mention occurs
    
    -- Notification tracking
    NotificationSent BIT DEFAULT 0,
    NotificationSentDate TIMESTAMP NULL,
    IsRead BIT DEFAULT 0,
    ReadDate TIMESTAMP NULL,
    
    -- Auto-task creation
    AutoTaskCreated BIT DEFAULT 0,
    CreatedTaskId VARCHAR(36), -- Reference to auto-created task
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (NodeNoteId) REFERENCES NodeNotes(RecCode),
    FOREIGN KEY (NodeTaskId) REFERENCES NodeTasks(RecCode),
    FOREIGN KEY (ChatMessageId) REFERENCES ChatMessages(RecCode),
    FOREIGN KEY (MentionedUserId) REFERENCES Users(RecCode),
    FOREIGN KEY (CreatedTaskId) REFERENCES NodeTasks(RecCode),
    
    -- Ensure only one type of mention per record
    CONSTRAINT chk_mention_type_consistency CHECK (
        (MentionType = 'Comment' AND NodeNoteId IS NOT NULL AND NodeTaskId IS NULL AND ChatMessageId IS NULL) OR
        (MentionType = 'Task' AND NodeTaskId IS NOT NULL AND NodeNoteId IS NULL AND ChatMessageId IS NULL) OR
        (MentionType = 'Chat' AND ChatMessageId IS NOT NULL AND NodeNoteId IS NULL AND NodeTaskId IS NULL)
    ),
    
    INDEX idx_mentioned_user (MentionedUserId, IsRead, InsertDate DESC),
    INDEX idx_mention_type (MentionType, NotificationSent),
    INDEX idx_comment_mentions (NodeNoteId, MentionedUserId),
    INDEX idx_task_mentions (NodeTaskId, MentionedUserId),
    INDEX idx_chat_mentions (ChatMessageId, MentionedUserId),
    INDEX idx_notification_status (NotificationSent, NotificationSentDate),
    INDEX idx_auto_tasks (AutoTaskCreated, CreatedTaskId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
ALTER TABLE MentionedUsers ADD COLUMN MentionedUserType VARCHAR(20) NOT NULL DEFAULT 'User'; -- Values: 'User' or 'Stakeholder'
CREATE INDEX idx_mentioned_user_type ON MentionedUsers(MentionedUserType, MentionedUserId);
ALTER TABLE MentionedUsers 
ADD CONSTRAINT chk_mentioned_user_type 
CHECK (MentionedUserType IN ('User', 'Stakeholder'));

-- Contractor/Stakeholder Master
CREATE TABLE Stakeholders (
    RecCode VARCHAR(36) PRIMARY KEY,
    StakeholderType VARCHAR(50) NOT NULL, -- Contractor, Supplier, Consultant, etc.
    CompanyName VARCHAR(200),
    ContactPersonName VARCHAR(100),
    Email VARCHAR(100),
    Phone VARCHAR(20),
    Address TEXT,
    Specialization VARCHAR(200), -- e.g., Electrical, Plumbing, Civil
    LicenseNumber VARCHAR(50),
    Rating DECIMAL(3,2) DEFAULT 0.00,
    IsPreferred BIT DEFAULT 0,
    PaymentTerms VARCHAR(100),
    Metadata JSON,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    
    INDEX idx_stakeholder_type (StakeholderType, ActiveFlag),
    INDEX idx_specialization (Specialization),
    INDEX idx_rating (Rating DESC),
    INDEX idx_preferred (IsPreferred, Rating DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Node Assignments (Multiple contractors can work on same node)
CREATE TABLE NodeAssignments (
    RecCode VARCHAR(36) PRIMARY KEY,
    NodeId VARCHAR(36) NOT NULL,
    StakeholderId VARCHAR(36) NOT NULL,
    AssignmentType VARCHAR(50) NOT NULL, -- Primary, Secondary, Consultant
    StartDate DATE NOT NULL,
    EndDate DATE,
    ContractAmount DECIMAL(15,2),
    Notes TEXT,
    IsActive BIT DEFAULT 1,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (NodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (StakeholderId) REFERENCES Stakeholders(RecCode),
    
    INDEX idx_node_assignments (NodeId, IsActive, ActiveFlag),
    INDEX idx_stakeholder_assignments (StakeholderId, IsActive, ActiveFlag),
    INDEX idx_assignment_dates (StartDate, EndDate),
    INDEX idx_assignment_type (AssignmentType, IsActive)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Node Dependencies (Workflow Dependencies)
CREATE TABLE NodeDependencies (
    RecCode VARCHAR(36) PRIMARY KEY,
    DependentNodeId VARCHAR(36) NOT NULL, -- Node that depends on another
    PrerequisiteNodeId VARCHAR(36) NOT NULL, -- Node that must be completed first
    DependencyType VARCHAR(50) NOT NULL, -- Must Finish Before, Can Start After, Must Start Together
    LagDays INT DEFAULT 0, -- Days delay between dependent tasks
    DependencyStrength VARCHAR(20) DEFAULT 'Hard', -- Hard, Soft
    IsActive BIT DEFAULT 1,
    CreatedReason TEXT, -- Why this dependency exists
    
    -- Validation fields
    CanOverride BIT DEFAULT 0, -- Can this dependency be overridden
    OverrideReason TEXT,
    OverriddenBy VARCHAR(36),
    OverriddenDate TIMESTAMP NULL,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (DependentNodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (PrerequisiteNodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (OverriddenBy) REFERENCES Users(RecCode),
    
    -- Prevent circular dependencies and self-dependencies
    CONSTRAINT chk_no_self_dependency CHECK (DependentNodeId != PrerequisiteNodeId),
    
    -- Unique constraint to prevent duplicate dependencies
    UNIQUE KEY uk_node_dependency (DependentNodeId, PrerequisiteNodeId, DependencyType),
    
    INDEX idx_dependent_node (DependentNodeId, IsActive, ActiveFlag),
    INDEX idx_prerequisite_node (PrerequisiteNodeId, IsActive, ActiveFlag),
    INDEX idx_dependency_type (DependencyType, DependencyStrength),
    INDEX idx_dependency_validation (IsActive, CanOverride, DependencyStrength),
    INDEX idx_overridden_by (OverriddenBy, OverriddenDate)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DELIMITER //

-- Updated TreePath Triggers for ProjectNodes Table
-- Drop existing triggers first
DROP TRIGGER IF EXISTS trg_generate_tree_path//

-- Create updated TreePath generation trigger for INSERT
DELIMITER //
CREATE TRIGGER trg_generate_tree_path_insert
BEFORE INSERT ON ProjectNodes
FOR EACH ROW
BEGIN
    DECLARE parent_path VARCHAR(2000);
    DECLARE parent_level INT;
    DECLARE parent_root_id VARCHAR(36);
    
    -- If it's a root node (project)
    IF NEW.IsRootNode = 1 THEN
        SET NEW.TreePath = '[]';  -- Empty JSON array for root nodes
        SET NEW.TreeLevel = 0;
        SET NEW.RootNodeId = NEW.RecCode;
    ELSEIF NEW.ParentNodeId IS NOT NULL THEN
        -- Get parent's information
        SELECT TreePath, TreeLevel, RootNodeId 
        INTO parent_path, parent_level, parent_root_id
        FROM ProjectNodes 
        WHERE RecCode = NEW.ParentNodeId AND ActiveFlag = 1;
        
        -- Set RootNodeId from parent
        SET NEW.RootNodeId = parent_root_id;
        SET NEW.TreeLevel = parent_level + 1;
        
        -- Build TreePath as JSON array
        IF parent_path = '[]' OR parent_path IS NULL THEN
            -- Parent is root node, start new path
            SET NEW.TreePath = JSON_ARRAY(JSON_OBJECT(
                'recCode', NEW.ParentNodeId,
                'nodeName', (SELECT NodeName FROM ProjectNodes WHERE RecCode = NEW.ParentNodeId),
                'parentNodeId', (SELECT ParentNodeId FROM ProjectNodes WHERE RecCode = NEW.ParentNodeId)
            ));
        ELSE
            -- Append to existing path
            SET NEW.TreePath = JSON_ARRAY_APPEND(
                parent_path, 
                '$', 
                JSON_OBJECT(
                    'recCode', NEW.ParentNodeId,
                    'nodeName', (SELECT NodeName FROM ProjectNodes WHERE RecCode = NEW.ParentNodeId),
                    'parentNodeId', (SELECT ParentNodeId FROM ProjectNodes WHERE RecCode = NEW.ParentNodeId)
                )
            );
        END IF;
    ELSE
        -- No parent specified, treat as root
        SET NEW.TreePath = '[]';
        SET NEW.TreeLevel = 0;
    END IF;
END//

DELIMITER ;

-- ============================================================================
-- PERFORMANCE INDEXES
-- ============================================================================

-- Additional compound indexes for common query patterns
CREATE INDEX idx_project_nodes_status_completion ON ProjectNodes (Status, CompletionPercentage);
CREATE INDEX idx_node_assignments_active_dates ON NodeAssignments (IsActive, StartDate, EndDate);
CREATE INDEX idx_stakeholder_rating_type ON Stakeholders (StakeholderType, Rating DESC, IsPreferred);

-- Tag-specific indexes
CREATE INDEX idx_node_tags_type_value ON NodeTags (TagType, TagDefinitionId, FreeFormTagValue);
CREATE INDEX idx_tag_definitions_category_value ON TagDefinitions (TagCategoryId, TagValue);

-- Mention-specific indexes  
CREATE INDEX idx_mentions_user_read_status ON MentionedUsers (MentionedUserId, IsRead, InsertDate DESC);
CREATE INDEX idx_mentions_notification_status ON MentionedUsers (NotificationSent, NotificationSentDate);

-- Chat-specific indexes
CREATE INDEX idx_chat_messages_chat_date ON ChatMessages (ChatId, InsertDate DESC);
CREATE INDEX idx_chats_type_activity ON Chats (ChatType, UpdateDate DESC);

-- User-specific indexes
CREATE INDEX idx_users_role_status ON Users (UserRole, UserStatus, ActiveFlag);
CREATE INDEX idx_users_login_activity ON Users (LastLoginDate DESC, UserStatus);

CREATE TABLE NodeUpdateLog (
    RecCode VARCHAR(36) PRIMARY KEY,
    NodeId VARCHAR(36) NOT NULL,
    UpdateType VARCHAR(50) NOT NULL, -- Status, Progress, Properties, Assignment, General
    UpdateCategory VARCHAR(50), -- Created, Modified, Deleted, Assigned, Completed, etc.
    
    -- Change tracking
    OldValue TEXT, -- JSON or text representation of old value
    NewValue TEXT, -- JSON or text representation of new value
    FieldsChanged JSON, -- Array of field names that changed
    ChangeDescription TEXT, -- Human readable description
    
    -- Context information
    UpdateReason VARCHAR(200), -- Why was the update made
    UpdateSource VARCHAR(50) DEFAULT 'Manual', -- Manual, System, Import, API, Mobile
    BatchId VARCHAR(36), -- For grouping related updates
    
    -- Progress tracking specific fields
    PreviousCompletionPercentage DECIMAL(5,2),
    NewCompletionPercentage DECIMAL(5,2),
    PreviousStatus VARCHAR(50),
    NewStatus VARCHAR(50),
    
    -- Assignment tracking
    PreviousAssignee VARCHAR(36),
    NewAssignee VARCHAR(36),
    AssignmentType VARCHAR(50), -- User, Stakeholder
    
    -- Metadata
    UpdateMetadata JSON, -- Additional context like device info, location, etc.
    IsSystemGenerated BIT DEFAULT 0,
    IsMajorUpdate BIT DEFAULT 0, -- Flag for significant changes
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (NodeId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (PreviousAssignee) REFERENCES Users(RecCode),
    FOREIGN KEY (NewAssignee) REFERENCES Users(RecCode),
    
    INDEX idx_node_updates (NodeId, InsertDate DESC),
    INDEX idx_update_type (UpdateType, UpdateCategory),
    INDEX idx_update_date (InsertDate DESC),
    INDEX idx_batch_updates (BatchId),
    INDEX idx_major_updates (IsMajorUpdate, InsertDate DESC),
    INDEX idx_system_updates (IsSystemGenerated, UpdateType),
    INDEX idx_progress_changes (NodeId, NewCompletionPercentage, InsertDate DESC),
    INDEX idx_status_changes (NodeId, NewStatus, InsertDate DESC),
    INDEX idx_assignment_changes (NodeId, NewAssignee, InsertDate DESC),
    INDEX idx_user_updates (InsertUser, InsertDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Node Update Summary Table - Daily aggregated data for performance
CREATE TABLE NodeUpdateSummary (
    RecCode VARCHAR(36) PRIMARY KEY,
    NodeId VARCHAR(36) NOT NULL,
    SummaryDate DATE NOT NULL,
    
    -- Daily counts
    TotalUpdates INT DEFAULT 0,
    StatusChanges INT DEFAULT 0,
    ProgressUpdates INT DEFAULT 0,
    AssignmentChanges INT DEFAULT 0,
    PropertyChanges INT DEFAULT 0,
    
    -- Progress tracking
    StartOfDayProgress DECIMAL(5,2),
    EndOfDayProgress DECIMAL(5,2),
    ProgressDelta DECIMAL(5,2), -- Net change for the day
    
    -- Status tracking
    StartOfDayStatus VARCHAR(50),
    EndOfDayStatus VARCHAR(50),
    StatusChanged BIT DEFAULT 0,
    
    -- Activity metrics
    FirstUpdateTime TIME,
    LastUpdateTime TIME,
    ActiveHours DECIMAL(4,2), -- Hours of activity
    PeakActivityHour INT, -- Hour with most updates (0-23)
    
    -- User activity
    UpdatedByUsers JSON, -- Array of user IDs who made updates
    UniqueUpdaters INT DEFAULT 0,
    
    -- Key milestones reached
    MilestonesReached JSON, -- Array of milestone percentages reached
    CriticalUpdates INT DEFAULT 0, -- Count of major updates
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (NodeId) REFERENCES ProjectNodes(RecCode),
    
    UNIQUE KEY uk_node_date (NodeId, SummaryDate),
    INDEX idx_summary_date (SummaryDate DESC),
    INDEX idx_progress_delta (ProgressDelta DESC, SummaryDate DESC),
    INDEX idx_activity_metrics (ActiveHours DESC, TotalUpdates DESC)
    -- INDEX idx_milestone_days (NodeId, SummaryDate) WHERE JSON_LENGTH(MilestonesReached) > 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Triggers for automatic logging
DELIMITER //

-- Drop existing triggers first
DROP TRIGGER IF EXISTS trg_log_node_updates//
DROP TRIGGER IF EXISTS trg_log_node_creation//

-- Enhanced ProjectNodes UPDATE trigger
CREATE TRIGGER trg_log_node_updates
AFTER UPDATE ON ProjectNodes
FOR EACH ROW
BEGIN
    DECLARE change_desc TEXT DEFAULT '';
    DECLARE fields_changed JSON DEFAULT JSON_ARRAY();
    DECLARE is_major BIT DEFAULT 0;
    DECLARE batch_uuid VARCHAR(36) DEFAULT UUID();
    
    -- Check what fields changed and build description
    IF OLD.Status != NEW.Status THEN
        SET change_desc = CONCAT(change_desc, 'Status changed from "', OLD.Status, '" to "', NEW.Status, '". ');
        SET fields_changed = JSON_ARRAY_APPEND(fields_changed, '$', 'Status');
        SET is_major = 1;
        
        -- Log to enhanced NodeUpdateLog
        INSERT INTO NodeUpdateLog (
            RecCode, NodeId, EntityType, EntityId, RelatedNodeId, UpdateType, UpdateCategory, 
            OldValue, NewValue, FieldsChanged, ChangeDescription, 
            PreviousStatus, NewStatus, IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.RecCode, 'ProjectNode', NEW.RecCode, NEW.RecCode, 'Status', 'Modified', 
            OLD.Status, NEW.Status, JSON_ARRAY('Status'), 
            CONCAT('Status changed from "', OLD.Status, '" to "', NEW.Status, '"'),
            OLD.Status, NEW.Status, 1, batch_uuid, NEW.UpdateUser
        );
    END IF;
    
    IF OLD.CompletionPercentage != NEW.CompletionPercentage THEN
        SET change_desc = CONCAT(change_desc, 'Progress updated from ', OLD.CompletionPercentage, '% to ', NEW.CompletionPercentage, '%. ');
        SET fields_changed = JSON_ARRAY_APPEND(fields_changed, '$', 'CompletionPercentage');
        
        -- Mark as major if progress increase is significant (>10%)
        IF (NEW.CompletionPercentage - OLD.CompletionPercentage) >= 10 THEN
            SET is_major = 1;
        END IF;
        
        -- Log to enhanced NodeUpdateLog
        INSERT INTO NodeUpdateLog (
            RecCode, NodeId, EntityType, EntityId, RelatedNodeId, UpdateType, UpdateCategory, 
            OldValue, NewValue, FieldsChanged, ChangeDescription, 
            PreviousCompletionPercentage, NewCompletionPercentage, IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.RecCode, 'ProjectNode', NEW.RecCode, NEW.RecCode, 'Progress', 'Modified', 
            CAST(OLD.CompletionPercentage AS CHAR), CAST(NEW.CompletionPercentage AS CHAR),
            JSON_ARRAY('CompletionPercentage'), 
            CONCAT('Progress updated from ', OLD.CompletionPercentage, '% to ', NEW.CompletionPercentage, '%'),
            OLD.CompletionPercentage, NEW.CompletionPercentage, is_major, batch_uuid, NEW.UpdateUser
        );
    END IF;
    
    IF OLD.ProjectManager != NEW.ProjectManager THEN
        SET change_desc = CONCAT(change_desc, 'Project Manager changed. ');
        SET fields_changed = JSON_ARRAY_APPEND(fields_changed, '$', 'ProjectManager');
        SET is_major = 1;
        
        -- Log to enhanced NodeUpdateLog
        INSERT INTO NodeUpdateLog (
            RecCode, NodeId, EntityType, EntityId, RelatedNodeId, UpdateType, UpdateCategory, 
            OldValue, NewValue, FieldsChanged, ChangeDescription, 
            PreviousAssignee, NewAssignee, AssignmentType, IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.RecCode, 'ProjectNode', NEW.RecCode, NEW.RecCode, 'Assignment', 'Modified', 
            OLD.ProjectManager, NEW.ProjectManager, JSON_ARRAY('ProjectManager'), 
            'Project Manager assignment changed', OLD.ProjectManager, NEW.ProjectManager, 
            'User', 1, batch_uuid, NEW.UpdateUser
        );
    END IF;
    
    -- Log general update if multiple fields changed
    IF JSON_LENGTH(fields_changed) > 1 THEN
        INSERT INTO NodeUpdateLog (
            RecCode, NodeId, EntityType, EntityId, RelatedNodeId, UpdateType, UpdateCategory, 
            FieldsChanged, ChangeDescription, IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.RecCode, 'ProjectNode', NEW.RecCode, NEW.RecCode, 'General', 'Modified', 
            fields_changed, TRIM(change_desc), is_major, batch_uuid, NEW.UpdateUser
        );
    END IF;
END//

-- Enhanced ProjectNodes INSERT trigger
CREATE TRIGGER trg_log_node_creation
AFTER INSERT ON ProjectNodes
FOR EACH ROW
BEGIN
    INSERT INTO NodeUpdateLog (
        RecCode, NodeId, EntityType, EntityId, RelatedNodeId, UpdateType, UpdateCategory, 
        NewValue, ChangeDescription, NewStatus, NewCompletionPercentage,
        IsMajorUpdate, IsSystemGenerated, InsertUser
    ) VALUES (
        UUID(), NEW.RecCode, 'ProjectNode', NEW.RecCode, NEW.RecCode, 'General', 'Created', 
        JSON_OBJECT('NodeName', NEW.NodeName, 'NodeType', NEW.NodeTypeId, 'Status', NEW.Status),
        CONCAT('Node "', NEW.NodeName, '" created'),
        NEW.Status, NEW.CompletionPercentage, 1, 0, NEW.InsertUser
    );
END//

DELIMITER ;
