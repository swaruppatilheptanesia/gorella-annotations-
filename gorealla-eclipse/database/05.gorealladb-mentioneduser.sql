-- Trigger to handle mention notifications when users are mentioned in notes/tasks/chats
DELIMITER //
DROP TRIGGER if exists trg_mention_notifications //
CREATE TRIGGER trg_mention_notifications
AFTER INSERT ON MentionedUsers
FOR EACH ROW
BEGIN
    DECLARE notification_title VARCHAR(200);
    DECLARE notification_content TEXT;
    DECLARE notification_data JSON;
    DECLARE node_name VARCHAR(200);
    DECLARE project_name VARCHAR(200);
    DECLARE node_id VARCHAR(36);
    DECLARE mention_context_text TEXT;
    DECLARE mentioned_user_name VARCHAR(200);
    DECLARE mention_author_name VARCHAR(200);
    DECLARE mention_author_id VARCHAR(36);
    DECLARE notification_type VARCHAR(50);
    
    -- Only process if notification hasn't been sent yet
    IF NEW.NotificationSent = 0 THEN
        
        -- Get context based on mention type
        CASE NEW.MentionType
            WHEN 'Comment' THEN
                -- Get node information from the note
                SELECT nn.NodeId, nn.Subject, nn.InsertUser, pn.NodeName
                INTO node_id, mention_context_text, mention_author_id, node_name
                FROM NodeNotes nn
                JOIN ProjectNodes pn ON nn.NodeId = pn.RecCode
                WHERE nn.RecCode = NEW.NodeNoteId;
                
                SET notification_type = 'NOTE_MENTION';
                
            WHEN 'Task' THEN
                -- Get node information from the task
                SELECT nt.NodeId, nt.TaskName, nt.InsertUser, pn.NodeName
                INTO node_id, mention_context_text, mention_author_id, node_name
                FROM NodeTasks nt
                JOIN ProjectNodes pn ON nt.NodeId = pn.RecCode
                WHERE nt.RecCode = NEW.NodeTaskId;
                
                SET notification_type = 'TASK_MENTION';
                
            WHEN 'Chat' THEN
                -- Get node information from chat message
                SELECT c.NodeId, cm.Content, cm.SenderId, pn.NodeName
                INTO node_id, mention_context_text, mention_author_id, node_name
                FROM ChatMessages cm
                JOIN Chats c ON cm.ChatId = c.RecCode
                JOIN ProjectNodes pn ON c.NodeId = pn.RecCode
                WHERE cm.RecCode = NEW.ChatMessageId;
                
                SET notification_type = 'CHAT_MENTION';
                
            ELSE
                -- Default case
                SET node_id = NULL;
                SET mention_context_text = 'Unknown mention context';
                SET notification_type = 'NOTE_MENTION';
                SET mention_author_id = NEW.InsertUser;
        END CASE;
        
        -- Get project name
        IF node_id IS NOT NULL THEN
            SELECT root.NodeName INTO project_name
            FROM ProjectNodes pn
            JOIN ProjectNodes root ON pn.RootNodeId = root.RecCode
            WHERE pn.RecCode = node_id;
        END IF;
        
        -- Get mentioned user name based on user type
        IF NEW.MentionedUserType = 'User' THEN
            SELECT CONCAT(FullName) INTO mentioned_user_name
            FROM Users 
            WHERE RecCode = NEW.MentionedUserId;
        ELSE
            SELECT ContactPersonName INTO mentioned_user_name
            FROM Stakeholders 
            WHERE RecCode = NEW.MentionedUserId;
        END IF;
        
        -- Get mention author name
        SELECT CONCAT(FullName) INTO mention_author_name
        FROM Users 
        WHERE RecCode = COALESCE(mention_author_id, NEW.InsertUser);
        
        -- Build notification title and content
        CASE NEW.MentionType
            WHEN 'Comment' THEN
                SET notification_title = CONCAT('Mentioned in Note: ', COALESCE(node_name, 'Node'));
                SET notification_content = CONCAT(COALESCE(mention_author_name, 'Someone'), ' mentioned you in a note: "', 
                                                 LEFT(COALESCE(mention_context_text, ''), 100), 
                                                 IF(LENGTH(COALESCE(mention_context_text, '')) > 100, '..."', '"'));
            WHEN 'Task' THEN
                SET notification_title = CONCAT('Mentioned in Task: ', COALESCE(node_name, 'Node'));
                SET notification_content = CONCAT(COALESCE(mention_author_name, 'Someone'), ' mentioned you in task: "', 
                                                 COALESCE(mention_context_text, 'Task'), '"');
            WHEN 'Chat' THEN
                SET notification_title = CONCAT('Mentioned in Chat: ', COALESCE(node_name, 'Node'));
                SET notification_content = CONCAT(COALESCE(mention_author_name, 'Someone'), ' mentioned you in chat: "', 
                                                 LEFT(COALESCE(mention_context_text, ''), 100), 
                                                 IF(LENGTH(COALESCE(mention_context_text, '')) > 100, '..."', '"'));
            ELSE
                SET notification_title = CONCAT('You were mentioned: ', COALESCE(node_name, 'Node'));
                SET notification_content = CONCAT(COALESCE(mention_author_name, 'Someone'), ' mentioned you');
        END CASE;
        
        -- Build notification data JSON
        SET notification_data = JSON_OBJECT(
            'mentionId', NEW.RecCode,
            'mentionType', NEW.MentionType,
            'nodeId', COALESCE(node_id, ''),
            'nodeName', COALESCE(node_name, ''),
            'projectName', COALESCE(project_name, ''),
            'mentionedUserId', NEW.MentionedUserId,
            'mentionedUserType', NEW.MentionedUserType,
            'mentionedUserName', COALESCE(mentioned_user_name, ''),
            'mentionAuthor', COALESCE(mention_author_name, ''),
            'mentionContext', COALESCE(mention_context_text, ''),
            'mentionPosition', NEW.MentionPosition,
            'sourceEntityId', COALESCE(NEW.NodeNoteId, NEW.NodeTaskId, NEW.ChatMessageId),
            'timestamp', NOW()
        );
        
        -- Generate batch ID for this mention notification
        SET @mention_batch_id = UUID();
        
        -- Check if user is already receiving notifications through node hierarchy
        -- This prevents duplicate notifications for users who are already stakeholders/assignees
        SET @already_notified = 0;
        
        IF node_id IS NOT NULL THEN
            -- Check direct node assignments
            SELECT COUNT(*) INTO @already_notified
            FROM NodeAssignments na
            WHERE na.NodeId = node_id
              AND na.IsActive = 1
              AND na.ActiveFlag = 1
              AND (
                  (NEW.MentionedUserType = 'User' AND na.UserId = NEW.MentionedUserId) OR
                  (NEW.MentionedUserType = 'Stakeholder' AND na.StakeholderId = NEW.MentionedUserId)
              );
            
            -- Check hierarchical assignments if not found in direct assignments
            IF @already_notified = 0 THEN
                SELECT COUNT(*) INTO @already_notified
                FROM ProjectNodes child
                JOIN ProjectNodes parent ON JSON_CONTAINS(child.TreePath, JSON_OBJECT('recCode', parent.RecCode))
                JOIN NodeAssignments na ON parent.RecCode = na.NodeId
                WHERE child.RecCode = node_id
                  AND child.ActiveFlag = 1
                  AND parent.ActiveFlag = 1
                  AND na.IsActive = 1
                  AND na.ActiveFlag = 1
                  AND (
                      (NEW.MentionedUserType = 'User' AND na.UserId = NEW.MentionedUserId) OR
                      (NEW.MentionedUserType = 'Stakeholder' AND na.StakeholderId = NEW.MentionedUserId)
                  )
                LIMIT 1;
            END IF;
            
            -- Check if user is project manager
            IF @already_notified = 0 AND NEW.MentionedUserType = 'User' THEN
                SELECT COUNT(*) INTO @already_notified
                FROM ProjectNodes pn
                WHERE pn.RecCode = (SELECT RootNodeId FROM ProjectNodes WHERE RecCode = node_id)
                  AND pn.ProjectManager = NEW.MentionedUserId
                  AND pn.ActiveFlag = 1
                LIMIT 1;
            END IF;
        END IF;
        
        -- Only create mention-specific notifications if user is NOT already getting notifications through hierarchy
        IF @already_notified = 0 THEN
            
            -- ALWAYS create InApp notification for mentions
            INSERT INTO NotificationQueue (
                RecCode, SourceType, SourceId, RecipientType, RecipientId,
                NotificationChannel, NotificationPriority, NotificationTitle, 
                NotificationContent, NotificationData, ScheduledSendTime,
                Status, BatchId, InsertUser, InsertDate, ActiveFlag
            ) VALUES (
                UUID(),
                'MentionNotification',
                NEW.RecCode,
                NEW.MentionedUserType,
                NEW.MentionedUserId,
                'InApp',
                'High', -- Mentions are high priority
                notification_title,
                notification_content,
                notification_data,
                NOW(),
                'Pending',
                @mention_batch_id,
                NEW.InsertUser,
                NOW(),
                1
            );
            
            -- Email notification (only if enabled in user settings)
            INSERT INTO NotificationQueue (
                RecCode, SourceType, SourceId, RecipientType, RecipientId,
                NotificationChannel, NotificationPriority, NotificationTitle, 
                NotificationContent, NotificationData, ScheduledSendTime,
                Status, BatchId, InsertUser, InsertDate, ActiveFlag
            )
            SELECT 
                UUID(),
                'MentionNotification',
                NEW.RecCode,
                NEW.MentionedUserType,
                NEW.MentionedUserId,
                'Email',
                'High',
                notification_title,
                notification_content,
                notification_data,
                DATE_ADD(NOW(), INTERVAL 2 MINUTE), -- Quick email for mentions
                'Pending',
                @mention_batch_id,
                NEW.InsertUser,
                NOW(),
                1
            FROM NotificationSettings ns
            WHERE ns.UserId = NEW.MentionedUserId
              AND ns.NotificationType = notification_type
              AND ns.Enabled = 1
              AND ns.EmailEnabled = 1
              AND ns.ActiveFlag = 1;
            
            -- SMS notification (only if enabled in user settings)  
            INSERT INTO NotificationQueue (
                RecCode, SourceType, SourceId, RecipientType, RecipientId,
                NotificationChannel, NotificationPriority, NotificationTitle, 
                NotificationContent, NotificationData, ScheduledSendTime,
                Status, BatchId, InsertUser, InsertDate, ActiveFlag
            )
            SELECT 
                UUID(),
                'MentionNotification',
                NEW.RecCode,
                NEW.MentionedUserType,
                NEW.MentionedUserId,
                'SMS',
                'High',
                notification_title,
                notification_content,
                notification_data,
                NOW(), -- Immediate SMS for mentions
                'Pending',
                @mention_batch_id,
                NEW.InsertUser,
                NOW(),
                1
            FROM NotificationSettings ns
            WHERE ns.UserId = NEW.MentionedUserId
              AND ns.NotificationType = notification_type
              AND ns.Enabled = 1
              AND ns.SmsEnabled = 1
              AND ns.ActiveFlag = 1;
            
            -- Push notification (only if enabled in user settings)
            INSERT INTO NotificationQueue (
                RecCode, SourceType, SourceId, RecipientType, RecipientId,
                NotificationChannel, NotificationPriority, NotificationTitle, 
                NotificationContent, NotificationData, ScheduledSendTime,
                Status, BatchId, InsertUser, InsertDate, ActiveFlag
            )
            SELECT 
                UUID(),
                'MentionNotification',
                NEW.RecCode,
                NEW.MentionedUserType,
                NEW.MentionedUserId,
                'Push',
                'High',
                notification_title,
                notification_content,
                notification_data,
                NOW(), -- Immediate push for mentions
                'Pending',
                @mention_batch_id,
                NEW.InsertUser,
                NOW(),
                1
            FROM NotificationSettings ns
            WHERE ns.UserId = NEW.MentionedUserId
              AND ns.NotificationType = notification_type
              AND ns.Enabled = 1
              AND ns.PushEnabled = 1
              AND ns.ActiveFlag = 1;
            
        END IF;
        
        -- Mark notification as sent in MentionedUsers table
        -- UPDATE MentionedUsers 
        -- SET NotificationSent = 1, 
        --     NotificationSentDate = NOW()
        -- WHERE RecCode = NEW.RecCode;
        
    END IF;
END//

DELIMITER ;

-- Additional UPDATE trigger on MentionedUsers to handle new mentions during note updates
-- This works alongside the existing INSERT trigger

DELIMITER //
DROP TRIGGER if exists trg_mention_updates//
CREATE TRIGGER trg_mention_updates
AFTER UPDATE ON MentionedUsers
FOR EACH ROW
BEGIN
    -- This trigger handles cases where existing mention records are updated
    -- but we want to treat them as "new" mentions if they weren't previously notified
    
    DECLARE notification_title VARCHAR(200);
    DECLARE notification_content TEXT;
    DECLARE notification_data JSON;
    DECLARE node_name VARCHAR(200);
    DECLARE project_name VARCHAR(200);
    DECLARE node_id VARCHAR(36);
    DECLARE mention_context_text TEXT;
    DECLARE mentioned_user_name VARCHAR(200);
    DECLARE mention_author_name VARCHAR(200);
    DECLARE mention_author_id VARCHAR(36);
    DECLARE notification_type VARCHAR(50);
    
    -- Only process if notification status changed from 0 to 0 (still not sent) 
    -- AND the record was updated (indicating it's part of a note update)
    -- AND we haven't sent notifications yet
    IF OLD.NotificationSent = 0 AND NEW.NotificationSent = 0 AND NEW.UpdateDate > OLD.UpdateDate THEN
        
        -- Get context based on mention type (same logic as INSERT trigger)
        CASE NEW.MentionType
            WHEN 'Comment' THEN
                SELECT nn.NodeId, nn.Subject, nn.InsertUser, pn.NodeName
                INTO node_id, mention_context_text, mention_author_id, node_name
                FROM NodeNotes nn
                JOIN ProjectNodes pn ON nn.NodeId = pn.RecCode
                WHERE nn.RecCode = NEW.NodeNoteId;
                
                SET notification_type = 'NOTE_MENTION';
                
            WHEN 'Task' THEN
                SELECT nt.NodeId, nt.TaskName, nt.InsertUser, pn.NodeName
                INTO node_id, mention_context_text, mention_author_id, node_name
                FROM NodeTasks nt
                JOIN ProjectNodes pn ON nt.NodeId = pn.RecCode
                WHERE nt.RecCode = NEW.NodeTaskId;
                
                SET notification_type = 'TASK_MENTION';
                
            WHEN 'Chat' THEN
                SELECT c.NodeId, cm.Content, cm.SenderId, pn.NodeName
                INTO node_id, mention_context_text, mention_author_id, node_name
                FROM ChatMessages cm
                JOIN Chats c ON cm.ChatId = c.RecCode
                JOIN ProjectNodes pn ON c.NodeId = pn.RecCode
                WHERE cm.RecCode = NEW.ChatMessageId;
                
                SET notification_type = 'CHAT_MENTION';
                
            ELSE
                SET node_id = NULL;
                SET mention_context_text = 'Unknown mention context';
                SET notification_type = 'NOTE_MENTION';
                SET mention_author_id = NEW.UpdateUser;
        END CASE;
        
        -- Get project name
        IF node_id IS NOT NULL THEN
            SELECT root.NodeName INTO project_name
            FROM ProjectNodes pn
            JOIN ProjectNodes root ON pn.RootNodeId = root.RecCode
            WHERE pn.RecCode = node_id;
        END IF;
        
        -- Get mentioned user name based on user type
        IF NEW.MentionedUserType = 'User' THEN
            SELECT CONCAT(FullName) INTO mentioned_user_name
            FROM Users 
            WHERE RecCode = NEW.MentionedUserId;
        ELSE
            SELECT ContactPersonName INTO mentioned_user_name
            FROM Stakeholders 
            WHERE RecCode = NEW.MentionedUserId;
        END IF;
        
        -- Get mention author name
        SELECT CONCAT(FullName) INTO mention_author_name
        FROM Users 
        WHERE RecCode = COALESCE(mention_author_id, NEW.UpdateUser);
        
        -- Build notification title and content
        CASE NEW.MentionType
            WHEN 'Comment' THEN
                SET notification_title = CONCAT('Mentioned in Updated Note: ', COALESCE(node_name, 'Node'));
                SET notification_content = CONCAT(COALESCE(mention_author_name, 'Someone'), ' mentioned you in an updated note: "', 
                                                 LEFT(COALESCE(mention_context_text, ''), 100), 
                                                 IF(LENGTH(COALESCE(mention_context_text, '')) > 100, '..."', '"'));
            WHEN 'Task' THEN
                SET notification_title = CONCAT('Mentioned in Updated Task: ', COALESCE(node_name, 'Node'));
                SET notification_content = CONCAT(COALESCE(mention_author_name, 'Someone'), ' mentioned you in updated task: "', 
                                                 COALESCE(mention_context_text, 'Task'), '"');
            WHEN 'Chat' THEN
                SET notification_title = CONCAT('Mentioned in Updated Chat: ', COALESCE(node_name, 'Node'));
                SET notification_content = CONCAT(COALESCE(mention_author_name, 'Someone'), ' mentioned you in updated chat: "', 
                                                 LEFT(COALESCE(mention_context_text, ''), 100), 
                                                 IF(LENGTH(COALESCE(mention_context_text, '')) > 100, '..."', '"'));
            ELSE
                SET notification_title = CONCAT('You were mentioned: ', COALESCE(node_name, 'Node'));
                SET notification_content = CONCAT(COALESCE(mention_author_name, 'Someone'), ' mentioned you');
        END CASE;
        
        -- Build notification data JSON
        SET notification_data = JSON_OBJECT(
            'mentionId', NEW.RecCode,
            'mentionType', NEW.MentionType,
            'nodeId', COALESCE(node_id, ''),
            'nodeName', COALESCE(node_name, ''),
            'projectName', COALESCE(project_name, ''),
            'mentionedUserId', NEW.MentionedUserId,
            'mentionedUserType', NEW.MentionedUserType,
            'mentionedUserName', COALESCE(mentioned_user_name, ''),
            'mentionAuthor', COALESCE(mention_author_name, ''),
            'mentionContext', COALESCE(mention_context_text, ''),
            'mentionPosition', NEW.MentionPosition,
            'sourceEntityId', COALESCE(NEW.NodeNoteId, NEW.NodeTaskId, NEW.ChatMessageId),
            'isUpdate', true,
            'timestamp', NOW()
        );
        
        -- Generate batch ID for this mention notification
        SET @mention_update_batch_id = UUID();
        
        -- Check if user is already receiving notifications through node hierarchy
        SET @already_notified = 0;
        
        IF node_id IS NOT NULL THEN
            -- Check direct node assignments
            SELECT COUNT(*) INTO @already_notified
            FROM NodeAssignments na
            WHERE na.NodeId = node_id
              AND na.IsActive = 1
              AND na.ActiveFlag = 1
              AND (
                  (NEW.MentionedUserType = 'User' AND na.UserId = NEW.MentionedUserId) OR
                  (NEW.MentionedUserType = 'Stakeholder' AND na.StakeholderId = NEW.MentionedUserId)
              );
            
            -- Check hierarchical assignments if not found in direct assignments
            IF @already_notified = 0 THEN
                SELECT COUNT(*) INTO @already_notified
                FROM ProjectNodes child
                JOIN ProjectNodes parent ON JSON_CONTAINS(child.TreePath, JSON_OBJECT('recCode', parent.RecCode))
                JOIN NodeAssignments na ON parent.RecCode = na.NodeId
                WHERE child.RecCode = node_id
                  AND child.ActiveFlag = 1
                  AND parent.ActiveFlag = 1
                  AND na.IsActive = 1
                  AND na.ActiveFlag = 1
                  AND (
                      (NEW.MentionedUserType = 'User' AND na.UserId = NEW.MentionedUserId) OR
                      (NEW.MentionedUserType = 'Stakeholder' AND na.StakeholderId = NEW.MentionedUserId)
                  )
                LIMIT 1;
            END IF;
            
            -- Check if user is project manager
            IF @already_notified = 0 AND NEW.MentionedUserType = 'User' THEN
                SELECT COUNT(*) INTO @already_notified
                FROM ProjectNodes pn
                WHERE pn.RecCode = (SELECT RootNodeId FROM ProjectNodes WHERE RecCode = node_id)
                  AND pn.ProjectManager = NEW.MentionedUserId
                  AND pn.ActiveFlag = 1
                LIMIT 1;
            END IF;
        END IF;
        
        -- Only create mention-specific notifications if user is NOT already getting notifications
        IF @already_notified = 0 THEN
            
            -- ALWAYS create InApp notification for mentions
            INSERT INTO NotificationQueue (
                RecCode, SourceType, SourceId, RecipientType, RecipientId,
                NotificationChannel, NotificationPriority, NotificationTitle, 
                NotificationContent, NotificationData, ScheduledSendTime,
                Status, BatchId, InsertUser, InsertDate, ActiveFlag
            ) VALUES (
                UUID(),
                'MentionNotification',
                NEW.RecCode,
                NEW.MentionedUserType,
                NEW.MentionedUserId,
                'InApp',
                'High',
                notification_title,
                notification_content,
                notification_data,
                NOW(),
                'Pending',
                @mention_update_batch_id,
                NEW.UpdateUser,
                NOW(),
                1
            );
            
            -- Email notification (only if enabled in user settings)
            INSERT INTO NotificationQueue (
                RecCode, SourceType, SourceId, RecipientType, RecipientId,
                NotificationChannel, NotificationPriority, NotificationTitle, 
                NotificationContent, NotificationData, ScheduledSendTime,
                Status, BatchId, InsertUser, InsertDate, ActiveFlag
            )
            SELECT 
                UUID(),
                'MentionNotification',
                NEW.RecCode,
                NEW.MentionedUserType,
                NEW.MentionedUserId,
                'Email',
                'High',
                notification_title,
                notification_content,
                notification_data,
                DATE_ADD(NOW(), INTERVAL 2 MINUTE),
                'Pending',
                @mention_update_batch_id,
                NEW.UpdateUser,
                NOW(),
                1
            FROM NotificationSettings ns
            WHERE ns.UserId = NEW.MentionedUserId
              AND ns.NotificationType = notification_type
              AND ns.Enabled = 1
              AND ns.EmailEnabled = 1
              AND ns.ActiveFlag = 1;
            
            -- SMS notification (only if enabled in user settings)  
            INSERT INTO NotificationQueue (
                RecCode, SourceType, SourceId, RecipientType, RecipientId,
                NotificationChannel, NotificationPriority, NotificationTitle, 
                NotificationContent, NotificationData, ScheduledSendTime,
                Status, BatchId, InsertUser, InsertDate, ActiveFlag
            )
            SELECT 
                UUID(),
                'MentionNotification',
                NEW.RecCode,
                NEW.MentionedUserType,
                NEW.MentionedUserId,
                'SMS',
                'High',
                notification_title,
                notification_content,
                notification_data,
                NOW(),
                'Pending',
                @mention_update_batch_id,
                NEW.UpdateUser,
                NOW(),
                1
            FROM NotificationSettings ns
            WHERE ns.UserId = NEW.MentionedUserId
              AND ns.NotificationType = notification_type
              AND ns.Enabled = 1
              AND ns.SmsEnabled = 1
              AND ns.ActiveFlag = 1;
            
            -- Push notification (only if enabled in user settings)
            INSERT INTO NotificationQueue (
                RecCode, SourceType, SourceId, RecipientType, RecipientId,
                NotificationChannel, NotificationPriority, NotificationTitle, 
                NotificationContent, NotificationData, ScheduledSendTime,
                Status, BatchId, InsertUser, InsertDate, ActiveFlag
            )
            SELECT 
                UUID(),
                'MentionNotification',
                NEW.RecCode,
                NEW.MentionedUserType,
                NEW.MentionedUserId,
                'Push',
                'High',
                notification_title,
                notification_content,
                notification_data,
                NOW(),
                'Pending',
                @mention_update_batch_id,
                NEW.UpdateUser,
                NOW(),
                1
            FROM NotificationSettings ns
            WHERE ns.UserId = NEW.MentionedUserId
              AND ns.NotificationType = notification_type
              AND ns.Enabled = 1
              AND ns.PushEnabled = 1
              AND ns.ActiveFlag = 1;
              
        END IF;
        
        -- Mark notification as sent in MentionedUsers table
        -- UPDATE MentionedUsers 
        -- SET NotificationSent = 1, 
        --     NotificationSentDate = NOW()
        -- WHERE RecCode = NEW.RecCode;
        
    END IF;
END//

DELIMITER ;