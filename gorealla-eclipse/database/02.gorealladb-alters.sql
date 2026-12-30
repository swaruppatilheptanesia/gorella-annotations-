-- ============================================================================
-- GOREALLA DATABASE MIGRATION v1.1
-- Unified Authentication and Assignment System
-- ============================================================================

-- Step 1: Add authentication fields to Stakeholders table
ALTER TABLE Stakeholders 
ADD COLUMN Password VARCHAR(255) COMMENT 'Encrypted password for stakeholder login',
ADD COLUMN IsEmailVerified BIT DEFAULT 0 COMMENT 'Email verification status',
ADD COLUMN IsMobileVerified BIT DEFAULT 0 COMMENT 'Mobile verification status', 
ADD COLUMN Otp VARCHAR(10) COMMENT 'Current OTP for verification',
ADD COLUMN OtpExpiry TIMESTAMP NULL COMMENT 'OTP expiration time',
ADD COLUMN LastLoginDate TIMESTAMP NULL COMMENT 'Last successful login timestamp',
ADD COLUMN LoginAttempts INT DEFAULT 0 COMMENT 'Failed login attempt counter',
ADD COLUMN IsAccountLocked BIT DEFAULT 0 COMMENT 'Account lock status',
ADD COLUMN AccountLockedUntil TIMESTAMP NULL COMMENT 'Account unlock time',
ADD COLUMN UserStatus VARCHAR(20) DEFAULT 'Active' COMMENT 'Account status: Active, Suspended, Inactive',
ADD COLUMN StakeholderRole VARCHAR(50) DEFAULT 'Contractor' COMMENT 'Simple roles: Contractor, Supplier, Consultant, Architect';

-- Step 2: Update existing Stakeholders table constraints
-- Make email and phone fields required for authentication
ALTER TABLE Stakeholders 
MODIFY COLUMN Email VARCHAR(100) NOT NULL COMMENT 'Email address - required for authentication',
MODIFY COLUMN Phone VARCHAR(20) NOT NULL COMMENT 'Phone number - required for authentication';

-- Step 3: Add unique constraints for stakeholder authentication
ALTER TABLE Stakeholders 
ADD CONSTRAINT uk_stakeholder_email UNIQUE (Email),
ADD CONSTRAINT uk_stakeholder_phone UNIQUE (Phone);

-- Step 4: Add indexes for stakeholder authentication
CREATE INDEX idx_stakeholder_email ON Stakeholders (Email, UserStatus, ActiveFlag);
CREATE INDEX idx_stakeholder_phone ON Stakeholders (Phone, UserStatus, ActiveFlag);
CREATE INDEX idx_stakeholder_otp ON Stakeholders (OtpExpiry);
CREATE INDEX idx_stakeholder_login ON Stakeholders (LastLoginDate DESC);
CREATE INDEX idx_stakeholder_role ON Stakeholders (StakeholderRole, UserStatus);

-- Step 5: Extend NodeAssignments table for unified assignments
ALTER TABLE NodeAssignments 
ADD COLUMN AssigneeType VARCHAR(20) NOT NULL DEFAULT 'Stakeholder' COMMENT 'User or Stakeholder',
ADD COLUMN UserId VARCHAR(36) NULL COMMENT 'Reference to Users table when AssigneeType=User';

-- Step 6: Make StakeholderId nullable since we now support Users too
ALTER TABLE NodeAssignments 
MODIFY COLUMN StakeholderId VARCHAR(36) NULL COMMENT 'Reference to Stakeholders table when AssigneeType=Stakeholder';

-- Step 7: Add foreign key constraint for UserId
ALTER TABLE NodeAssignments 
ADD CONSTRAINT fk_node_assignments_user FOREIGN KEY (UserId) REFERENCES Users(RecCode);

-- Step 8: Add constraint to ensure proper assignee type consistency
ALTER TABLE NodeAssignments
ADD CONSTRAINT chk_assignee_type_consistency CHECK (
    (AssigneeType = 'User' AND UserId IS NOT NULL AND StakeholderId IS NULL) OR
    (AssigneeType = 'Stakeholder' AND StakeholderId IS NOT NULL AND UserId IS NULL)
);

-- Step 9: Add indexes for unified assignments
CREATE INDEX idx_node_assignments_user ON NodeAssignments (UserId, IsActive, ActiveFlag);
CREATE INDEX idx_node_assignments_assignee_type ON NodeAssignments (AssigneeType, IsActive, ActiveFlag);
CREATE INDEX idx_node_assignments_unified ON NodeAssignments (NodeId, AssigneeType, IsActive, ActiveFlag);

-- Step 10: Update existing data to set AssigneeType for current assignments
UPDATE NodeAssignments 
SET AssigneeType = 'Stakeholder' 
WHERE StakeholderId IS NOT NULL AND AssigneeType = 'Stakeholder';

-- Step 11: Add default stakeholder roles for existing records
UPDATE Stakeholders 
SET StakeholderRole = 
    CASE 
        WHEN StakeholderType = 'Contractor' THEN 'Contractor'
        WHEN StakeholderType = 'Supplier' THEN 'Supplier'
        WHEN StakeholderType = 'Consultant' THEN 'Consultant'
        ELSE 'Contractor'
    END
WHERE StakeholderRole IS NULL OR StakeholderRole = '';

-- Step 12: Add check constraint for stakeholder roles
ALTER TABLE Stakeholders
ADD CONSTRAINT chk_stakeholder_role CHECK (
    StakeholderRole IN ('Contractor', 'Supplier', 'Consultant', 'Architect')
);

-- Step 13: Add check constraint for user status
ALTER TABLE Stakeholders
ADD CONSTRAINT chk_stakeholder_user_status CHECK (
    UserStatus IN ('Active', 'Suspended', 'Inactive')
);

-- First, let's add the new columns to existing NodeUpdateLog table
ALTER TABLE NodeUpdateLog 
ADD COLUMN EntityType VARCHAR(50) NOT NULL DEFAULT 'ProjectNode' AFTER NodeId,
ADD COLUMN EntityId VARCHAR(36) NOT NULL DEFAULT '' AFTER EntityType,
ADD COLUMN RelatedNodeId VARCHAR(36) NULL AFTER EntityId;

-- Update existing records to have proper EntityType and EntityId
UPDATE NodeUpdateLog 
SET EntityType = 'ProjectNode', 
    EntityId = NodeId, 
    RelatedNodeId = NodeId 
WHERE EntityType = 'ProjectNode';

-- Add new indexes for the enhanced structure
CREATE INDEX idx_entity_updates ON NodeUpdateLog (EntityType, EntityId, InsertDate DESC);
CREATE INDEX idx_related_node_updates ON NodeUpdateLog (RelatedNodeId, EntityType, InsertDate DESC);
CREATE INDEX idx_notification_queue_lookup ON NodeUpdateLog (EntityType, IsMajorUpdate, InsertDate DESC);

-- Add foreign key constraint for RelatedNodeId
ALTER TABLE NodeUpdateLog 
ADD CONSTRAINT fk_nodeupdate_relatednode 
FOREIGN KEY (RelatedNodeId) REFERENCES ProjectNodes(RecCode) ON DELETE CASCADE;

-- User Device Tokens for Firebase Cloud Messaging
/* CREATE TABLE UserDeviceTokens (
    RecCode VARCHAR(36) PRIMARY KEY,
    UserId VARCHAR(36) NOT NULL,
    DeviceToken VARCHAR(255) NOT NULL,
    DeviceType VARCHAR(20) NOT NULL, -- Android, iOS, Web
    DeviceName VARCHAR(100),
    AppVersion VARCHAR(20),
    IsActive BIT DEFAULT 1,
    LastUsedDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (UserId) REFERENCES Users(RecCode) ON DELETE CASCADE,
    
    UNIQUE KEY uk_user_device_token (UserId, DeviceToken),
    INDEX idx_user_active_tokens (UserId, IsActive, ActiveFlag),
    INDEX idx_device_type (DeviceType, IsActive),
    INDEX idx_last_used (LastUsedDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Stakeholder Device Tokens for Firebase Cloud Messaging
CREATE TABLE StakeholderDeviceTokens (
    RecCode VARCHAR(36) PRIMARY KEY,
    StakeholderId VARCHAR(36) NOT NULL,
    DeviceToken VARCHAR(255) NOT NULL,
    DeviceType VARCHAR(20) NOT NULL, -- Android, iOS, Web
    DeviceName VARCHAR(100),
    AppVersion VARCHAR(20),
    IsActive BIT DEFAULT 1,
    LastUsedDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (StakeholderId) REFERENCES Stakeholders(RecCode) ON DELETE CASCADE,
    
    UNIQUE KEY uk_stakeholder_device_token (StakeholderId, DeviceToken),
    INDEX idx_stakeholder_active_tokens (StakeholderId, IsActive, ActiveFlag),
    INDEX idx_stakeholder_device_type (DeviceType, IsActive),
    INDEX idx_stakeholder_last_used (LastUsedDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4; */

-- ============================================================================
-- UNIFIED DEVICE TOKENS TABLE
-- Replaces UserDeviceTokens and StakeholderDeviceTokens tables
-- ============================================================================

CREATE TABLE DeviceTokens (
    RecCode VARCHAR(36) PRIMARY KEY,
    OwnerType VARCHAR(20) NOT NULL, -- User, Stakeholder
    OwnerId VARCHAR(36) NOT NULL,
    DeviceToken VARCHAR(255) NOT NULL,
    DeviceType VARCHAR(20) NOT NULL, -- Android, iOS, Web
    DeviceName VARCHAR(100),
    AppVersion VARCHAR(20),
    IsActive BIT NOT NULL DEFAULT 1,
    LastUsedDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Default Fields (BaseEntity)
    InsertUser VARCHAR(36),
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT NOT NULL DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT uk_owner_device_token UNIQUE (OwnerType, OwnerId, DeviceToken),
    CONSTRAINT chk_owner_type CHECK (OwnerType IN ('User', 'Stakeholder')),
    CONSTRAINT chk_device_type CHECK (DeviceType IN ('Android', 'iOS', 'Web')),
    
    -- Indexes for optimal performance
    INDEX idx_owner_active_tokens (OwnerType, OwnerId, IsActive, ActiveFlag),
    INDEX idx_device_type (DeviceType, IsActive),
    INDEX idx_last_used (LastUsedDate DESC),
    INDEX idx_active_tokens (IsActive, DeviceType, ActiveFlag),
    INDEX idx_owner_lookup (OwnerType, OwnerId),
    INDEX idx_device_token (DeviceToken),
    INDEX idx_cleanup_tokens (IsActive, LastUsedDate, ActiveFlag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Unified device tokens for push notifications';

-- ============================================================================
-- FOREIGN KEY CONSTRAINTS (Optional - depends on referential integrity needs)
-- ============================================================================

-- Note: These are optional constraints. You can add them if you want strict referential integrity
-- or omit them if you prefer more flexibility in your application logic

-- Add foreign key for Users when OwnerType = 'User'
-- ALTER TABLE DeviceTokens 
-- ADD CONSTRAINT fk_device_tokens_user 
-- FOREIGN KEY (OwnerId) REFERENCES Users(RecCode) ON DELETE CASCADE;

-- Add foreign key for Stakeholders when OwnerType = 'Stakeholder' 
-- ALTER TABLE DeviceTokens 
-- ADD CONSTRAINT fk_device_tokens_stakeholder 
-- FOREIGN KEY (OwnerId) REFERENCES Stakeholders(RecCode) ON DELETE CASCADE;

-- ============================================================================
-- DROP REDUNDANT TABLES (Run these after migrating data if needed)
-- ============================================================================

-- After migrating existing data to DeviceTokens table, you can drop these:
-- DROP TABLE IF EXISTS UserDeviceTokens;
-- DROP TABLE IF EXISTS StakeholderDeviceTokens;

-- ============================================================================
-- SAMPLE DATA MIGRATION SCRIPT (if you have existing data)
-- ============================================================================

-- Migrate data from UserDeviceTokens to DeviceTokens
-- INSERT INTO DeviceTokens (
--     RecCode, OwnerType, OwnerId, DeviceToken, DeviceType, DeviceName, 
--     AppVersion, IsActive, LastUsedDate, InsertUser, InsertDate, 
--     DeviceId, IpAddress, ActiveFlag, UpdateUser, UpdateDate
-- )
-- SELECT 
--     RecCode, 'User' as OwnerType, UserId as OwnerId, DeviceToken, DeviceType, 
--     DeviceName, AppVersion, IsActive, LastUsedDate, InsertUser, InsertDate,
--     DeviceId, IpAddress, ActiveFlag, UpdateUser, UpdateDate
-- FROM UserDeviceTokens
-- WHERE ActiveFlag = 1;

-- Migrate data from StakeholderDeviceTokens to DeviceTokens
-- INSERT INTO DeviceTokens (
--     RecCode, OwnerType, OwnerId, DeviceToken, DeviceType, DeviceName, 
--     AppVersion, IsActive, LastUsedDate, InsertUser, InsertDate, 
--     DeviceId, IpAddress, ActiveFlag, UpdateUser, UpdateDate
-- )
-- SELECT 
--     RecCode, 'Stakeholder' as OwnerType, StakeholderId as OwnerId, DeviceToken, DeviceType, 
--     DeviceName, AppVersion, IsActive, LastUsedDate, InsertUser, InsertDate,
--     DeviceId, IpAddress, ActiveFlag, UpdateUser, UpdateDate
-- FROM StakeholderDeviceTokens
-- WHERE ActiveFlag = 1;

-- ============================================================================
-- PERFORMANCE OPTIMIZATION NOTES
-- ============================================================================

/*
INDEX STRATEGY:
1. idx_owner_active_tokens: Primary lookup for finding active tokens for a specific owner
2. idx_device_type: For querying by device type (useful for platform-specific operations)
3. idx_last_used: For cleanup operations and activity tracking
4. idx_active_tokens: For general active token queries
5. idx_device_token: For token validation and duplicate detection
6. idx_cleanup_tokens: Optimized for maintenance operations

UNIQUE CONSTRAINT:
- uk_owner_device_token ensures one token per owner per device
- Prevents duplicate registrations
- Enables efficient upsert operations

CHECK CONSTRAINTS:
- Ensures data integrity for OwnerType and DeviceType enums
- Prevents invalid enum values at database level

PERFORMANCE BENEFITS:
- Single table reduces JOIN complexity
- Unified queries for both Users and Stakeholders
- Optimized indexes for common query patterns
- Better for horizontal scaling and partitioning
*/

