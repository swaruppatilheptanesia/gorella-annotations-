-- Updated PdfDocumentPin with node status update capability
CREATE TABLE PdfDocumentPin (
    RecCode VARCHAR(36) PRIMARY KEY,
    NodeGalleryId VARCHAR(36) NOT NULL,
    PdfCoordinates JSON NOT NULL,        -- {x: float, y: float, page: int}
    PinColor VARCHAR(20) NOT NULL,       -- RED, BLUE, GREEN, YELLOW, ORANGE
    PinStatus VARCHAR(20) DEFAULT 'ACTIVE', -- ACTIVE, RESOLVED, ARCHIVED
    PinType VARCHAR(20) NOT NULL,        -- ISSUE, IN_PROGRESS, COMPLETE, NOTE
    PageNumber INT NOT NULL,
    DisplayOrder INT DEFAULT 0,
    
    -- Node Status Update Fields
    AffectedNodeId VARCHAR(36),          -- Specific node to update (optional)
    UpdateNodeStatus BOOLEAN DEFAULT FALSE, -- Whether to update node status
    TargetNodeStatus VARCHAR(50),        -- Target status for the node
    
    -- Audit fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (NodeGalleryId) REFERENCES NodeGallery(RecCode),
    FOREIGN KEY (AffectedNodeId) REFERENCES ProjectNodes(RecCode),
    
    INDEX idx_node_gallery_pin (NodeGalleryId, PageNumber, ActiveFlag),
    INDEX idx_pin_status (PinStatus, InsertDate DESC),
    INDEX idx_pin_type (PinType, InsertDate DESC),
    INDEX idx_pin_color (PinColor, InsertDate DESC),
    INDEX idx_pin_user (InsertUser, InsertDate DESC),
    INDEX idx_pin_page (PageNumber, DisplayOrder),
    INDEX idx_affected_node (AffectedNodeId, PinType)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- PdfPinNote remains the same with edit restrictions
CREATE TABLE PdfPinNote (
    RecCode VARCHAR(36) PRIMARY KEY,
    PinId VARCHAR(36) NOT NULL,
    NoteText TEXT NOT NULL,
    NoteOrder INT DEFAULT 0,
    IsEditable BIT DEFAULT 1,            -- Becomes false when new note added
    
    -- Audit fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (PinId) REFERENCES PdfDocumentPin(RecCode),
    
    INDEX idx_pin_notes (PinId, NoteOrder, ActiveFlag),
    INDEX idx_note_user (InsertUser, InsertDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
