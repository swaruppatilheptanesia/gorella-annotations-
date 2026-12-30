-- Node Tasks Update Log
CREATE TABLE NodeTasksUpdateLog (
    RecCode VARCHAR(36) PRIMARY KEY,
    TaskId VARCHAR(36) NOT NULL,
    NodeId VARCHAR(36) NOT NULL,
    UpdateType VARCHAR(50) NOT NULL, -- Status, Assignment, Properties, Created, Deleted
    UpdateCategory VARCHAR(50),
    
    -- Change tracking
    OldValue TEXT,
    NewValue TEXT,
    FieldsChanged JSON,
    ChangeDescription TEXT,
    
    -- Task specific fields
    PreviousStatus VARCHAR(50),
    NewStatus VARCHAR(50),
    PreviousAssignee VARCHAR(36),
    NewAssignee VARCHAR(36),
    AssigneeType VARCHAR(20),
    
    -- Context information
    UpdateReason VARCHAR(200),
    UpdateSource VARCHAR(50) DEFAULT 'Manual',
    BatchId VARCHAR(36),
    IsSystemGenerated BIT DEFAULT 0,
    IsMajorUpdate BIT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (TaskId) REFERENCES NodeTasks(RecCode) ON DELETE CASCADE,
    FOREIGN KEY (NodeId) REFERENCES ProjectNodes(RecCode) ON DELETE CASCADE,
    
    INDEX idx_task_updates (TaskId, InsertDate DESC),
    INDEX idx_node_task_updates (NodeId, InsertDate DESC),
    INDEX idx_task_major_updates (IsMajorUpdate, InsertDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Node Notes Update Log
CREATE TABLE NodeNotesUpdateLog (
    RecCode VARCHAR(36) PRIMARY KEY,
    NoteId VARCHAR(36) NOT NULL,
    NodeId VARCHAR(36) NOT NULL,
    UpdateType VARCHAR(50) NOT NULL, -- Created, Modified, Deleted, ImportanceChanged
    UpdateCategory VARCHAR(50),
    
    -- Change tracking
    OldValue TEXT,
    NewValue TEXT,
    FieldsChanged JSON,
    ChangeDescription TEXT,
    
    -- Note specific fields
    PreviousImportance BIT,
    NewImportance BIT,
    PreviousPrivacy BIT,
    NewPrivacy BIT,
    
    -- Context information
    UpdateReason VARCHAR(200),
    UpdateSource VARCHAR(50) DEFAULT 'Manual',
    BatchId VARCHAR(36),
    IsSystemGenerated BIT DEFAULT 0,
    IsMajorUpdate BIT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (NoteId) REFERENCES NodeNotes(RecCode) ON DELETE CASCADE,
    FOREIGN KEY (NodeId) REFERENCES ProjectNodes(RecCode) ON DELETE CASCADE,
    
    INDEX idx_note_updates (NoteId, InsertDate DESC),
    INDEX idx_node_note_updates (NodeId, InsertDate DESC),
    INDEX idx_note_major_updates (IsMajorUpdate, InsertDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Node Gallery Update Log
CREATE TABLE NodeGalleryUpdateLog (
    RecCode VARCHAR(36) PRIMARY KEY,
    GalleryId VARCHAR(36) NOT NULL,
    NodeId VARCHAR(36) NOT NULL,
    UpdateType VARCHAR(50) NOT NULL, -- Created, Modified, Deleted, CategoryChanged
    UpdateCategory VARCHAR(50),
    
    -- Change tracking
    OldValue TEXT,
    NewValue TEXT,
    FieldsChanged JSON,
    ChangeDescription TEXT,
    
    -- Gallery specific fields
    MediaType VARCHAR(20),
    FileName VARCHAR(255),
    PreviousCategory VARCHAR(50),
    NewCategory VARCHAR(50),
    
    -- Context information
    UpdateReason VARCHAR(200),
    UpdateSource VARCHAR(50) DEFAULT 'Manual',
    BatchId VARCHAR(36),
    IsSystemGenerated BIT DEFAULT 0,
    IsMajorUpdate BIT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (GalleryId) REFERENCES NodeGallery(RecCode) ON DELETE CASCADE,
    FOREIGN KEY (NodeId) REFERENCES ProjectNodes(RecCode) ON DELETE CASCADE,
    
    INDEX idx_gallery_updates (GalleryId, InsertDate DESC),
    INDEX idx_node_gallery_updates (NodeId, InsertDate DESC),
    INDEX idx_gallery_major_updates (IsMajorUpdate, InsertDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Node Assignments Update Log
CREATE TABLE NodeAssignmentsUpdateLog (
    RecCode VARCHAR(36) PRIMARY KEY,
    AssignmentId VARCHAR(36) NOT NULL,
    NodeId VARCHAR(36) NOT NULL,
    UpdateType VARCHAR(50) NOT NULL, -- Created, Modified, Deleted, StatusChanged
    UpdateCategory VARCHAR(50),
    
    -- Change tracking
    OldValue TEXT,
    NewValue TEXT,
    FieldsChanged JSON,
    ChangeDescription TEXT,
    
    -- Assignment specific fields
    AssigneeType VARCHAR(20),
    PreviousAssignee VARCHAR(36),
    NewAssignee VARCHAR(36),
    PreviousStatus BIT,
    NewStatus BIT,
    
    -- Context information
    UpdateReason VARCHAR(200),
    UpdateSource VARCHAR(50) DEFAULT 'Manual',
    BatchId VARCHAR(36),
    IsSystemGenerated BIT DEFAULT 0,
    IsMajorUpdate BIT DEFAULT 1, -- Assignment changes are always major
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (AssignmentId) REFERENCES NodeAssignments(RecCode) ON DELETE CASCADE,
    FOREIGN KEY (NodeId) REFERENCES ProjectNodes(RecCode) ON DELETE CASCADE,
    
    INDEX idx_assignment_updates (AssignmentId, InsertDate DESC),
    INDEX idx_node_assignment_updates (NodeId, InsertDate DESC),
    INDEX idx_assignment_major_updates (IsMajorUpdate, InsertDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Chat Messages Update Log
CREATE TABLE ChatMessagesUpdateLog (
    RecCode VARCHAR(36) PRIMARY KEY,
    MessageId VARCHAR(36) NOT NULL,
    ChatId VARCHAR(36) NOT NULL,
    NodeId VARCHAR(36), -- May be null for project-wide chats
    UpdateType VARCHAR(50) NOT NULL, -- Created, Modified, Deleted, Edited
    UpdateCategory VARCHAR(50),
    
    -- Change tracking
    OldValue TEXT,
    NewValue TEXT,
    FieldsChanged JSON,
    ChangeDescription TEXT,
    
    -- Chat specific fields
    MessageType VARCHAR(20),
    PreviousContent TEXT,
    NewContent TEXT,
    HasMentions BIT DEFAULT 0,
    
    -- Context information
    UpdateReason VARCHAR(200),
    UpdateSource VARCHAR(50) DEFAULT 'Manual',
    BatchId VARCHAR(36),
    IsSystemGenerated BIT DEFAULT 0,
    IsMajorUpdate BIT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (MessageId) REFERENCES ChatMessages(RecCode) ON DELETE CASCADE,
    FOREIGN KEY (ChatId) REFERENCES Chats(RecCode) ON DELETE CASCADE,
    FOREIGN KEY (NodeId) REFERENCES ProjectNodes(RecCode) ON DELETE SET NULL,
    
    INDEX idx_message_updates (MessageId, InsertDate DESC),
    INDEX idx_chat_message_updates (ChatId, InsertDate DESC),
    INDEX idx_node_chat_updates (NodeId, InsertDate DESC),
    INDEX idx_message_major_updates (IsMajorUpdate, InsertDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- Trigger to log updates when ProjectNodes table is modified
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
        
        -- Log status change
        INSERT INTO NodeUpdateLog (
            RecCode, NodeId, UpdateType, UpdateCategory, OldValue, NewValue,
            FieldsChanged, ChangeDescription, PreviousStatus, NewStatus,
            IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.RecCode, 'Status', 'Modified', OLD.Status, NEW.Status,
            JSON_ARRAY('Status'), CONCAT('Status changed from "', OLD.Status, '" to "', NEW.Status, '"'),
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
        
        -- Log progress change
        INSERT INTO NodeUpdateLog (
            RecCode, NodeId, UpdateType, UpdateCategory, OldValue, NewValue,
            FieldsChanged, ChangeDescription, PreviousCompletionPercentage, 
            NewCompletionPercentage, IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.RecCode, 'Progress', 'Modified', 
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
        
        -- Log assignment change
        INSERT INTO NodeUpdateLog (
            RecCode, NodeId, UpdateType, UpdateCategory, OldValue, NewValue,
            FieldsChanged, ChangeDescription, PreviousAssignee, NewAssignee,
            AssignmentType, IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.RecCode, 'Assignment', 'Modified', OLD.ProjectManager, NEW.ProjectManager,
            JSON_ARRAY('ProjectManager'), 'Project Manager assignment changed',
            OLD.ProjectManager, NEW.ProjectManager, 'User', 1, batch_uuid, NEW.UpdateUser
        );
    END IF;
    
    -- Log general update if multiple fields changed
    IF JSON_LENGTH(fields_changed) > 1 THEN
        INSERT INTO NodeUpdateLog (
            RecCode, NodeId, UpdateType, UpdateCategory, FieldsChanged,
            ChangeDescription, IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.RecCode, 'General', 'Modified', fields_changed,
            TRIM(change_desc), is_major, batch_uuid, NEW.UpdateUser
        );
    END IF;
END//

-- Trigger for new node creation
CREATE TRIGGER trg_log_node_creation
AFTER INSERT ON ProjectNodes
FOR EACH ROW
BEGIN
    INSERT INTO NodeUpdateLog (
        RecCode, NodeId, UpdateType, UpdateCategory, NewValue,
        ChangeDescription, NewStatus, NewCompletionPercentage,
        IsMajorUpdate, IsSystemGenerated, InsertUser
    ) VALUES (
        UUID(), NEW.RecCode, 'General', 'Created', 
        JSON_OBJECT('NodeName', NEW.NodeName, 'NodeType', NEW.NodeTypeId, 'Status', NEW.Status),
        CONCAT('Node "', NEW.NodeName, '" created'),
        NEW.Status, NEW.CompletionPercentage, 1, 0, NEW.InsertUser
    );
END//

DELIMITER ;

-- NodeTasks INSERT trigger
CREATE TRIGGER trg_log_task_creation
AFTER INSERT ON NodeTasks
FOR EACH ROW
BEGIN
    -- Log to specific NodeTasksUpdateLog
    INSERT INTO NodeTasksUpdateLog (
        RecCode, TaskId, NodeId, UpdateType, UpdateCategory, NewValue,
        ChangeDescription, NewStatus, NewAssignee, AssigneeType,
        IsMajorUpdate, IsSystemGenerated, InsertUser
    ) VALUES (
        UUID(), NEW.RecCode, NEW.NodeId, 'Created', 'TaskCreated',
        JSON_OBJECT('TaskName', NEW.TaskName, 'AssignedTo', NEW.AssignedTo, 'Status', NEW.Status),
        CONCAT('Task "', NEW.TaskName, '" created'),
        NEW.Status, NEW.AssignedTo, NEW.AssigneeType, 1, 0, NEW.InsertUser
    );
    
    -- Log to unified NodeUpdateLog
    INSERT INTO NodeUpdateLog (
        RecCode, NodeId, EntityType, EntityId, RelatedNodeId, UpdateType, UpdateCategory,
        NewValue, ChangeDescription, IsMajorUpdate, InsertUser
    ) VALUES (
        UUID(), NEW.NodeId, 'NodeTask', NEW.RecCode, NEW.NodeId, 'Created', 'TaskCreated',
        JSON_OBJECT('TaskName', NEW.TaskName, 'AssignedTo', NEW.AssignedTo, 'Status', NEW.Status),
        CONCAT('Task "', NEW.TaskName, '" created'), 1, NEW.InsertUser
    );
END//

-- NodeTasks UPDATE trigger
CREATE TRIGGER trg_log_task_updates
AFTER UPDATE ON NodeTasks
FOR EACH ROW
BEGIN
    DECLARE change_desc TEXT DEFAULT '';
    DECLARE fields_changed JSON DEFAULT JSON_ARRAY();
    DECLARE is_major BIT DEFAULT 0;
    DECLARE batch_uuid VARCHAR(36) DEFAULT UUID();
    
    IF OLD.Status != NEW.Status THEN
        SET change_desc = CONCAT(change_desc, 'Status changed from "', OLD.Status, '" to "', NEW.Status, '". ');
        SET fields_changed = JSON_ARRAY_APPEND(fields_changed, '$', 'Status');
        SET is_major = 1;
        
        -- Log to NodeTasksUpdateLog
        INSERT INTO NodeTasksUpdateLog (
            RecCode, TaskId, NodeId, UpdateType, UpdateCategory,
            OldValue, NewValue, FieldsChanged, ChangeDescription,
            PreviousStatus, NewStatus, IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.RecCode, NEW.NodeId, 'Status', 'StatusChanged',
            OLD.Status, NEW.Status, JSON_ARRAY('Status'),
            CONCAT('Task status changed from "', OLD.Status, '" to "', NEW.Status, '"'),
            OLD.Status, NEW.Status, 1, batch_uuid, NEW.UpdateUser
        );
    END IF;
    
    IF OLD.AssignedTo != NEW.AssignedTo THEN
        SET change_desc = CONCAT(change_desc, 'Assignment changed. ');
        SET fields_changed = JSON_ARRAY_APPEND(fields_changed, '$', 'AssignedTo');
        SET is_major = 1;
        
        -- Log to NodeTasksUpdateLog
        INSERT INTO NodeTasksUpdateLog (
            RecCode, TaskId, NodeId, UpdateType, UpdateCategory,
            OldValue, NewValue, FieldsChanged, ChangeDescription,
            PreviousAssignee, NewAssignee, AssigneeType, IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.RecCode, NEW.NodeId, 'Assignment', 'AssignmentChanged',
            OLD.AssignedTo, NEW.AssignedTo, JSON_ARRAY('AssignedTo'),
            'Task assignment changed',
            OLD.AssignedTo, NEW.AssignedTo, NEW.AssigneeType, 1, batch_uuid, NEW.UpdateUser
        );
    END IF;
    
    -- Log to unified NodeUpdateLog for major changes
    IF is_major = 1 THEN
        INSERT INTO NodeUpdateLog (
            RecCode, NodeId, EntityType, EntityId, RelatedNodeId, UpdateType, UpdateCategory,
            FieldsChanged, ChangeDescription, IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.NodeId, 'NodeTask', NEW.RecCode, NEW.NodeId, 'Modified', 'TaskUpdated',
            fields_changed, TRIM(change_desc), 1, batch_uuid, NEW.UpdateUser
        );
    END IF;
END//

-- NodeNotes INSERT trigger
CREATE TRIGGER trg_log_note_creation
AFTER INSERT ON NodeNotes
FOR EACH ROW
BEGIN
    -- Log to specific NodeNotesUpdateLog
    INSERT INTO NodeNotesUpdateLog (
        RecCode, NoteId, NodeId, UpdateType, UpdateCategory, NewValue,
        ChangeDescription, NewImportance, NewPrivacy,
        IsMajorUpdate, IsSystemGenerated, InsertUser
    ) VALUES (
        UUID(), NEW.RecCode, NEW.NodeId, 'Created', 'NoteCreated',
        JSON_OBJECT('Subject', NEW.Subject, 'NoteType', NEW.NoteType, 'IsImportant', NEW.IsImportant),
        CONCAT('Note "', COALESCE(NEW.Subject, 'Untitled'), '" created'),
        NEW.IsImportant, NEW.IsPrivate, 1, 0, NEW.InsertUser
    );
    
    -- Log to unified NodeUpdateLog
    INSERT INTO NodeUpdateLog (
        RecCode, NodeId, EntityType, EntityId, RelatedNodeId, UpdateType, UpdateCategory,
        NewValue, ChangeDescription, IsMajorUpdate, InsertUser
    ) VALUES (
        UUID(), NEW.NodeId, 'NodeNote', NEW.RecCode, NEW.NodeId, 'Created', 'NoteCreated',
        JSON_OBJECT('Subject', NEW.Subject, 'NoteType', NEW.NoteType),
        CONCAT('Note "', COALESCE(NEW.Subject, 'Untitled'), '" created'), 1, NEW.InsertUser
    );
END//

-- NodeNotes UPDATE trigger
CREATE TRIGGER trg_log_note_updates
AFTER UPDATE ON NodeNotes
FOR EACH ROW
BEGIN
    DECLARE change_desc TEXT DEFAULT '';
    DECLARE fields_changed JSON DEFAULT JSON_ARRAY();
    DECLARE is_major BIT DEFAULT 0;
    DECLARE batch_uuid VARCHAR(36) DEFAULT UUID();
    
    IF OLD.IsImportant != NEW.IsImportant THEN
        SET change_desc = CONCAT(change_desc, 'Importance changed. ');
        SET fields_changed = JSON_ARRAY_APPEND(fields_changed, '$', 'IsImportant');
        SET is_major = 1;
    END IF;
    
    IF OLD.NoteContent != NEW.NoteContent THEN
        SET change_desc = CONCAT(change_desc, 'Content updated. ');
        SET fields_changed = JSON_ARRAY_APPEND(fields_changed, '$', 'NoteContent');
        SET is_major = 1;
    END IF;
    
    -- Log to NodeNotesUpdateLog if any major changes
    IF is_major = 1 THEN
        INSERT INTO NodeNotesUpdateLog (
            RecCode, NoteId, NodeId, UpdateType, UpdateCategory,
            FieldsChanged, ChangeDescription,
            PreviousImportance, NewImportance, PreviousPrivacy, NewPrivacy,
            IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.RecCode, NEW.NodeId, 'Modified', 'NoteUpdated',
            fields_changed, TRIM(change_desc),
            OLD.IsImportant, NEW.IsImportant, OLD.IsPrivate, NEW.IsPrivate,
            1, batch_uuid, NEW.UpdateUser
        );
        
        -- Log to unified NodeUpdateLog
        INSERT INTO NodeUpdateLog (
            RecCode, NodeId, EntityType, EntityId, RelatedNodeId, UpdateType, UpdateCategory,
            FieldsChanged, ChangeDescription, IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.NodeId, 'NodeNote', NEW.RecCode, NEW.NodeId, 'Modified', 'NoteUpdated',
            fields_changed, TRIM(change_desc), 1, batch_uuid, NEW.UpdateUser
        );
    END IF;
END//

-- NodeGallery INSERT trigger
CREATE TRIGGER trg_log_gallery_creation
AFTER INSERT ON NodeGallery
FOR EACH ROW
BEGIN
    -- Log to specific NodeGalleryUpdateLog
    INSERT INTO NodeGalleryUpdateLog (
        RecCode, GalleryId, NodeId, UpdateType, UpdateCategory, NewValue,
        ChangeDescription, MediaType, FileName, NewCategory,
        IsMajorUpdate, IsSystemGenerated, InsertUser
    ) VALUES (
        UUID(), NEW.RecCode, NEW.NodeId, 'Created', 'MediaUploaded',
        JSON_OBJECT('FileName', NEW.FileName, 'MediaType', NEW.MediaType, 'MediaCategory', NEW.MediaCategory),
        CONCAT('Media file "', NEW.FileName, '" uploaded'),
        NEW.MediaType, NEW.FileName, NEW.MediaCategory, 1, 0, NEW.InsertUser
    );
    
    -- Log to unified NodeUpdateLog
    INSERT INTO NodeUpdateLog (
        RecCode, NodeId, EntityType, EntityId, RelatedNodeId, UpdateType, UpdateCategory,
        NewValue, ChangeDescription, IsMajorUpdate, InsertUser
    ) VALUES (
        UUID(), NEW.NodeId, 'NodeGallery', NEW.RecCode, NEW.NodeId, 'Created', 'MediaUploaded',
        JSON_OBJECT('FileName', NEW.FileName, 'MediaType', NEW.MediaType),
        CONCAT('Media file "', NEW.FileName, '" uploaded'), 1, NEW.InsertUser
    );
END//

-- NodeAssignments INSERT trigger
CREATE TRIGGER trg_log_assignment_creation
AFTER INSERT ON NodeAssignments
FOR EACH ROW
BEGIN
    DECLARE assignee_id VARCHAR(36);
    DECLARE assignee_type VARCHAR(20);
    
    -- Determine assignee details
    IF NEW.User IS NOT NULL THEN
        SET assignee_id = (SELECT RecCode FROM Users WHERE RecCode = NEW.User);
        SET assignee_type = 'USER';
    ELSE
        SET assignee_id = (SELECT RecCode FROM Stakeholders WHERE RecCode = NEW.Stakeholder);
        SET assignee_type = 'STAKEHOLDER';
    END IF;
    
    -- Log to specific NodeAssignmentsUpdateLog
    INSERT INTO NodeAssignmentsUpdateLog (
        RecCode, AssignmentId, NodeId, UpdateType, UpdateCategory, NewValue,
        ChangeDescription, AssigneeType, NewAssignee, NewStatus,
        IsMajorUpdate, IsSystemGenerated, InsertUser
    ) VALUES (
        UUID(), NEW.RecCode, NEW.Node, 'Created', 'AssignmentCreated',
        JSON_OBJECT('AssigneeType', assignee_type, 'AssigneeId', assignee_id, 'AssignmentType', NEW.AssignmentType),
        CONCAT('Assignment created for ', assignee_type),
        assignee_type, assignee_id, NEW.IsActive, 1, 0, NEW.InsertUser
    );
    
    -- Log to unified NodeUpdateLog
    INSERT INTO NodeUpdateLog (
        RecCode, NodeId, EntityType, EntityId, RelatedNodeId, UpdateType, UpdateCategory,
        NewValue, ChangeDescription, IsMajorUpdate, InsertUser
    ) VALUES (
        UUID(), NEW.Node, 'NodeAssignment', NEW.RecCode, NEW.Node, 'Created', 'AssignmentCreated',
        JSON_OBJECT('AssigneeType', assignee_type, 'AssigneeId', assignee_id),
        CONCAT('Assignment created for ', assignee_type), 1, NEW.InsertUser
    );
END//

-- NodeAssignments UPDATE trigger (for status changes)
CREATE TRIGGER trg_log_assignment_updates
AFTER UPDATE ON NodeAssignments
FOR EACH ROW
BEGIN
    DECLARE assignee_id VARCHAR(36);
    DECLARE assignee_type VARCHAR(20);
    DECLARE batch_uuid VARCHAR(36) DEFAULT UUID();
    
    -- Determine assignee details
    IF NEW.User IS NOT NULL THEN
        SET assignee_id = (SELECT RecCode FROM Users WHERE RecCode = NEW.User);
        SET assignee_type = 'USER';
    ELSE
        SET assignee_id = (SELECT RecCode FROM Stakeholders WHERE RecCode = NEW.Stakeholder);
        SET assignee_type = 'STAKEHOLDER';
    END IF;
    
    IF OLD.IsActive != NEW.IsActive THEN
        -- Log to specific NodeAssignmentsUpdateLog
        INSERT INTO NodeAssignmentsUpdateLog (
            RecCode, AssignmentId, NodeId, UpdateType, UpdateCategory,
            OldValue, NewValue, FieldsChanged, ChangeDescription,
            AssigneeType, NewAssignee, PreviousStatus, NewStatus,
            IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.RecCode, NEW.Node, 'Modified', 'StatusChanged',
            CAST(OLD.IsActive AS CHAR), CAST(NEW.IsActive AS CHAR), JSON_ARRAY('IsActive'),
            CONCAT('Assignment status changed to ', IF(NEW.IsActive, 'Active', 'Inactive')),
            assignee_type, assignee_id, OLD.IsActive, NEW.IsActive, 1, batch_uuid, NEW.UpdateUser
        );
        
        -- Log to unified NodeUpdateLog
        INSERT INTO NodeUpdateLog (
            RecCode, NodeId, EntityType, EntityId, RelatedNodeId, UpdateType, UpdateCategory,
            FieldsChanged, ChangeDescription, IsMajorUpdate, BatchId, InsertUser
        ) VALUES (
            UUID(), NEW.Node, 'NodeAssignment', NEW.RecCode, NEW.Node, 'Modified', 'StatusChanged',
            JSON_ARRAY('IsActive'), CONCAT('Assignment status changed to ', IF(NEW.IsActive, 'Active', 'Inactive')),
            1, batch_uuid, NEW.UpdateUser
        );
    END IF;
END//

-- ChatMessages INSERT trigger
CREATE TRIGGER trg_log_chat_creation
AFTER INSERT ON ChatMessages
FOR EACH ROW
BEGIN
    DECLARE related_node_id VARCHAR(36);
    
    -- Get NodeId from Chat if exists
    SET related_node_id = (SELECT NodeId FROM Chats WHERE RecCode = NEW.ChatId);
    
    -- Log to specific ChatMessagesUpdateLog
    INSERT INTO ChatMessagesUpdateLog (
        RecCode, MessageId, ChatId, NodeId, UpdateType, UpdateCategory, NewValue,
        ChangeDescription, MessageType, NewContent,
        IsMajorUpdate, IsSystemGenerated, InsertUser
    ) VALUES (
        UUID(), NEW.RecCode, NEW.ChatId, related_node_id, 'Created', 'MessageCreated',
        JSON_OBJECT('MessageType', NEW.MessageType, 'ChatId', NEW.ChatId),
        'New chat message created', NEW.MessageType, NEW.MessageContent,
        1, 0, NEW.InsertUser
    );
    
    -- Log to unified NodeUpdateLog only if associated with a node
    IF related_node_id IS NOT NULL THEN
        INSERT INTO NodeUpdateLog (
            RecCode, NodeId, EntityType, EntityId, RelatedNodeId, UpdateType, UpdateCategory,
            NewValue, ChangeDescription, IsMajorUpdate, InsertUser
        ) VALUES (
            UUID(), related_node_id, 'ChatMessage', NEW.RecCode, related_node_id, 'Created', 'MessageCreated',
            JSON_OBJECT('MessageType', NEW.MessageType, 'ChatId', NEW.ChatId),
            'New chat message created', 1, NEW.InsertUser
        );
    END IF;
END//

DELIMITER ;

DELIMITER //

-- This trigger fires after any insert into NodeUpdateLog and queues notifications
CREATE TRIGGER trg_queue_notifications_from_audit
AFTER INSERT ON NodeUpdateLog
FOR EACH ROW
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE subscriber_type VARCHAR(20);
    DECLARE subscriber_id VARCHAR(36);
    DECLARE notification_channels JSON;
    DECLARE notification_types JSON;
    DECLARE instant_notification BIT;
    DECLARE notification_title VARCHAR(200);
    DECLARE notification_content TEXT;
    DECLARE notification_data JSON;
    DECLARE template_content TEXT DEFAULT '';
    
    -- Cursor to iterate through all active subscribers for this node
    DECLARE subscriber_cursor CURSOR FOR
        SELECT ns.SubscriberType, ns.SubscriberId, ns.NotificationChannels, 
               ns.NotificationTypes, ns.InstantNotification
        FROM NodeSubscribers ns
        WHERE ns.NodeId = NEW.RelatedNodeId 
          AND ns.IsActive = 1 
          AND ns.ActiveFlag = 1
          AND (
              -- Check if subscriber wants this type of notification
              JSON_CONTAINS(ns.NotificationTypes, '"All"') OR
              (NEW.EntityType = 'ProjectNode' AND JSON_CONTAINS(ns.NotificationTypes, '"Progress"')) OR
              (NEW.EntityType = 'NodeTask' AND JSON_CONTAINS(ns.NotificationTypes, '"Assignment"')) OR
              (NEW.EntityType = 'NodeNote' AND JSON_CONTAINS(ns.NotificationTypes, '"Status"')) OR
              (NEW.EntityType = 'NodeGallery' AND JSON_CONTAINS(ns.NotificationTypes, '"Status"')) OR
              (NEW.EntityType = 'NodeAssignment' AND JSON_CONTAINS(ns.NotificationTypes, '"Assignment"')) OR
              (NEW.EntityType = 'ChatMessage' AND JSON_CONTAINS(ns.NotificationTypes, '"Status"'))
          );
    
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    -- Only process major updates or specific entity types
    IF NEW.IsMajorUpdate = 1 OR NEW.EntityType IN ('NodeAssignment', 'NodeTask') THEN
        
        -- Build notification content based on entity type
        CASE NEW.EntityType
            WHEN 'ProjectNode' THEN
                SET notification_title = CONCAT('Project Update: ', (SELECT NodeName FROM ProjectNodes WHERE RecCode = NEW.RelatedNodeId));
                SET notification_content = NEW.ChangeDescription;
            WHEN 'NodeTask' THEN
                SET notification_title = CONCAT('Task Update: ', (SELECT TaskName FROM NodeTasks WHERE RecCode = NEW.EntityId));
                SET notification_content = NEW.ChangeDescription;
            WHEN 'NodeNote' THEN
                SET notification_title = 'New Note Added';
                SET notification_content = NEW.ChangeDescription;
            WHEN 'NodeGallery' THEN
                SET notification_title = 'Media Updated';
                SET notification_content = NEW.ChangeDescription;
            WHEN 'NodeAssignment' THEN
                SET notification_title = 'Assignment Changed';
                SET notification_content = NEW.ChangeDescription;
            WHEN 'ChatMessage' THEN
                SET notification_title = 'New Message';
                SET notification_content = 'New message in project chat';
            ELSE
                SET notification_title = 'Project Update';
                SET notification_content = NEW.ChangeDescription;
        END CASE;
        
        -- Build notification data
        SET notification_data = JSON_OBJECT(
            'entityType', NEW.EntityType,
            'entityId', NEW.EntityId,
            'nodeId', NEW.RelatedNodeId,
            'updateType', NEW.UpdateType,
            'updateCategory', NEW.UpdateCategory,
            'isMajorUpdate', NEW.IsMajorUpdate,
            'timestamp', NEW.InsertDate,
            'updatedBy', NEW.InsertUser
        );
        
        -- Open cursor and iterate through subscribers
        OPEN subscriber_cursor;
        
        read_loop: LOOP
            FETCH subscriber_cursor INTO subscriber_type, subscriber_id, notification_channels, 
                                       notification_types, instant_notification;
            
            IF done THEN
                LEAVE read_loop;
            END IF;
            
            -- Filter based on subscriber type and entity type
            IF (subscriber_type = 'User' AND NEW.EntityType IN ('ProjectNode', 'NodeTask', 'NodeNote', 'NodeGallery', 'ChatMessage', 'NodeAssignment')) OR
               (subscriber_type = 'Stakeholder' AND NEW.EntityType IN ('NodeTask', 'NodeNote', 'NodeGallery', 'ChatMessage')) THEN
                
                -- Queue notifications for each channel the subscriber wants
                IF JSON_CONTAINS(notification_channels, '"InApp"') THEN
                    INSERT INTO NotificationQueue (
                        RecCode, SourceType, SourceId, RecipientType, RecipientId,
                        NotificationChannel, NotificationPriority, NotificationTitle, 
                        NotificationContent, NotificationData, ScheduledSendTime,
                        Status, InsertUser
                    ) VALUES (
                        UUID(), 'NodeUpdate', NEW.RecCode, subscriber_type, subscriber_id,
                        'InApp', 'Normal', notification_title, notification_content,
                        notification_data, 
                        IF(instant_notification = 1, NOW(), DATE_ADD(NOW(), INTERVAL 5 MINUTE)),
                        'Pending', NEW.InsertUser
                    );
                END IF;
                
                IF JSON_CONTAINS(notification_channels, '"Push"') THEN
                    INSERT INTO NotificationQueue (
                        RecCode, SourceType, SourceId, RecipientType, RecipientId,
                        NotificationChannel, NotificationPriority, NotificationTitle, 
                        NotificationContent, NotificationData, ScheduledSendTime,
                        Status, InsertUser
                    ) VALUES (
                        UUID(), 'NodeUpdate', NEW.RecCode, subscriber_type, subscriber_id,
                        'Push', 'Normal', notification_title, notification_content,
                        notification_data,
                        IF(instant_notification = 1, NOW(), DATE_ADD(NOW(), INTERVAL 2 MINUTE)),
                        'Pending', NEW.InsertUser
                    );
                END IF;
                
                IF JSON_CONTAINS(notification_channels, '"Email"') THEN
                    INSERT INTO NotificationQueue (
                        RecCode, SourceType, SourceId, RecipientType, RecipientId,
                        NotificationChannel, NotificationPriority, NotificationTitle, 
                        NotificationContent, NotificationData, ScheduledSendTime,
                        Status, InsertUser
                    ) VALUES (
                        UUID(), 'NodeUpdate', NEW.RecCode, subscriber_type, subscriber_id,
                        'Email', 'Normal', notification_title, notification_content,
                        notification_data,
                        IF(instant_notification = 1, DATE_ADD(NOW(), INTERVAL 5 MINUTE), DATE_ADD(NOW(), INTERVAL 30 MINUTE)),
                        'Pending', NEW.InsertUser
                    );
                END IF;
                
                IF JSON_CONTAINS(notification_channels, '"SMS"') THEN
                    INSERT INTO NotificationQueue (
                        RecCode, SourceType, SourceId, RecipientType, RecipientId,
                        NotificationChannel, NotificationPriority, NotificationTitle, 
                        NotificationContent, NotificationData, ScheduledSendTime,
                        Status, InsertUser
                    ) VALUES (
                        UUID(), 'NodeUpdate', NEW.RecCode, subscriber_type, subscriber_id,
                        'SMS', 'Normal', notification_title, notification_content,
                        notification_data,
                        IF(instant_notification = 1, DATE_ADD(NOW(), INTERVAL 10 MINUTE), DATE_ADD(NOW(), INTERVAL 1 HOUR)),
                        'Pending', NEW.InsertUser
                    );
                END IF;
                
            END IF;
            
        END LOOP;
        
        CLOSE subscriber_cursor;
        
    END IF;
END//

-- This trigger automatically subscribes users/stakeholders when they are assigned to a node
CREATE TRIGGER trg_auto_subscribe_on_assignment
AFTER INSERT ON NodeAssignments
FOR EACH ROW
BEGIN
    DECLARE assignee_id VARCHAR(36);
    DECLARE assignee_type VARCHAR(20);
    DECLARE existing_subscription INT DEFAULT 0;
    
    -- Determine assignee details
    IF NEW.UserId IS NOT NULL THEN
        SET assignee_id = NEW.UserId;
        SET assignee_type = 'User';
    ELSE
        SET assignee_id = NEW.StakeholderId;
        SET assignee_type = 'Stakeholder';
    END IF;
    
    -- Check if subscription already exists
    SELECT COUNT(*) INTO existing_subscription
    FROM NodeSubscribers 
    WHERE NodeId = NEW.NodeId 
      AND SubscriberType = assignee_type 
      AND SubscriberId = assignee_id;
    
    -- Create subscription if it doesn't exist
    IF existing_subscription = 0 THEN
        INSERT INTO NodeSubscribers (
            RecCode, NodeId, SubscriberType, SubscriberId,
            NotificationTypes, NotificationChannels,
            ProgressThreshold, StatusChangesOnly, MajorUpdatesOnly,
            NotificationSchedule, InstantNotification, BatchFrequency,
            SubscriptionReason, AutoSubscribed, CanUnsubscribe, IsActive,
            InsertUser, ActiveFlag
        ) VALUES (
            UUID(), NEW.NodeId, assignee_type, assignee_id,
            '["All"]', '["InApp", "Push"]', -- Default notification preferences
            5.00, 0, 0,
            '{"workingHours": "09:00-18:00", "days": ["Mon","Tue","Wed","Thu","Fri"], "timezone": "Asia/Kolkata"}',
            1, 'Immediate',
            'Assigned to node', 1, 1, 1,
            NEW.InsertUser, 1
        );
    ELSE
        -- Reactivate existing subscription if it was inactive
        UPDATE NodeSubscribers 
        SET IsActive = 1, 
            AutoSubscribed = 1,
            UpdateUser = NEW.InsertUser,
            UpdateDate = NOW()
        WHERE NodeId = NEW.NodeId 
          AND SubscriberType = assignee_type 
          AND SubscriberId = assignee_id;
    END IF;
END//

-- This trigger deactivates subscription when assignment is deactivated (if auto-subscribed)
CREATE TRIGGER trg_auto_unsubscribe_on_assignment_deactivation
AFTER UPDATE ON NodeAssignments
FOR EACH ROW
BEGIN
    DECLARE assignee_id VARCHAR(36);
    DECLARE assignee_type VARCHAR(20);
    
    -- Only process if assignment is being deactivated
    IF OLD.IsActive = 1 AND NEW.IsActive = 0 THEN
        
        -- Determine assignee details
        IF NEW.UserId IS NOT NULL THEN
            SET assignee_id = NEW.UserId;
            SET assignee_type = 'User';
        ELSE
            SET assignee_id = NEW.StakeholderId;
            SET assignee_type = 'Stakeholder';
        END IF;
        
        -- Deactivate subscription only if it was auto-subscribed
        UPDATE NodeSubscribers 
        SET IsActive = 0,
            UpdateUser = NEW.UpdateUser,
            UpdateDate = NOW()
        WHERE NodeId = NEW.Nodeid 
          AND SubscriberType = assignee_type 
          AND SubscriberId = assignee_id
          AND AutoSubscribed = 1;
    END IF;
END//
