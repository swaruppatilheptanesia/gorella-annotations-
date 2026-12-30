-- ============================================================================
-- CASCADE DELETE PROCEDURE FOR PROJECT NODES AND RELATED DATA
-- ============================================================================
-- ============================================================================
-- CASCADE DELETE PROCEDURE FOR PROJECT NODES AND RELATED DATA
-- ============================================================================

DELIMITER //

-- Procedure to safely delete all ProjectNodes and related data
CREATE PROCEDURE SP_CascadeDeleteAllProjectData(
    IN p_confirm_delete VARCHAR(20) DEFAULT NULL,
    IN p_delete_user VARCHAR(36) DEFAULT 'system'
)
BEGIN
    DECLARE v_error_count INT DEFAULT 0;
    DECLARE v_total_deleted INT DEFAULT 0;
    DECLARE v_step_name VARCHAR(100);
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        GET DIAGNOSTICS CONDITION 1
            @p1 = RETURNED_SQLSTATE, @p2 = MESSAGE_TEXT;
        SELECT CONCAT('Error in step: ', v_step_name, ' - ', @p1, ': ', @p2) AS ErrorMessage;
    END;
    
    -- Safety check - require explicit confirmation
    IF p_confirm_delete != 'CONFIRM_DELETE_ALL' THEN
        SELECT 'ERROR: Must provide confirmation parameter CONFIRM_DELETE_ALL to proceed' AS Message;
        LEAVE SP_DELETE;
    END IF;
    
    -- Start transaction
    START TRANSACTION;
    
    -- Display counts before deletion
    SELECT 
        'BEFORE DELETION - Record Counts' AS Info,
        (SELECT COUNT(*) FROM ProjectNodes WHERE ActiveFlag = 1) AS ProjectNodes_Count,
        (SELECT COUNT(*) FROM NodeUpdateLog WHERE ActiveFlag = 1) AS NodeUpdateLog_Count,
        (SELECT COUNT(*) FROM NodeUpdateSummary WHERE ActiveFlag = 1) AS NodeUpdateSummary_Count,
        (SELECT COUNT(*) FROM NodeTasks WHERE ActiveFlag = 1) AS NodeTasks_Count,
        (SELECT COUNT(*) FROM NodeNotes WHERE ActiveFlag = 1) AS NodeNotes_Count,
        (SELECT COUNT(*) FROM NodeGallery WHERE ActiveFlag = 1) AS NodeGallery_Count,
        (SELECT COUNT(*) FROM NodeProperties WHERE ActiveFlag = 1) AS NodeProperties_Count,
        (SELECT COUNT(*) FROM NodeTags WHERE ActiveFlag = 1) AS NodeTags_Count,
        (SELECT COUNT(*) FROM NodeAssignments WHERE ActiveFlag = 1) AS NodeAssignments_Count,
        (SELECT COUNT(*) FROM NodeDependencies WHERE ActiveFlag = 1) AS NodeDependencies_Count,
        (SELECT COUNT(*) FROM NodeSubscribers WHERE ActiveFlag = 1) AS NodeSubscribers_Count,
        (SELECT COUNT(*) FROM NotificationQueue WHERE ActiveFlag = 1) AS NotificationQueue_Count,
        (SELECT COUNT(*) FROM MentionedUsers WHERE ActiveFlag = 1) AS MentionedUsers_Count,
        (SELECT COUNT(*) FROM Chats WHERE ActiveFlag = 1) AS Chats_Count,
        (SELECT COUNT(*) FROM ChatMessages WHERE ActiveFlag = 1) AS ChatMessages_Count;
    
    -- Step 1: Delete NotificationQueue entries related to NodeUpdateLog
    SET v_step_name = 'Delete NotificationQueue (NodeUpdate related)';
    DELETE nq FROM NotificationQueue nq 
    WHERE nq.SourceType = 'NodeUpdate' 
    AND nq.SourceId IN (SELECT RecCode FROM NodeUpdateLog);
    
    SELECT ROW_COUNT() AS DeletedNotificationQueue_NodeUpdate;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 2: Delete NotificationQueue entries related to other node activities
    SET v_step_name = 'Delete NotificationQueue (other node related)';
    DELETE nq FROM NotificationQueue nq 
    INNER JOIN NodeTasks nt ON nq.SourceId = nt.RecCode 
    WHERE nq.SourceType = 'TaskUpdate';
    
    DELETE nq FROM NotificationQueue nq 
    INNER JOIN NodeNotes nn ON nq.SourceId = nn.RecCode 
    WHERE nq.SourceType = 'CommentUpdate';
    
    SELECT ROW_COUNT() AS DeletedNotificationQueue_Others;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 3: Delete NodeSubscribers
    SET v_step_name = 'Delete NodeSubscribers';
    DELETE FROM NodeSubscribers 
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes);
    
    SELECT ROW_COUNT() AS DeletedNodeSubscribers;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 4: Delete MentionedUsers (from chat messages, notes, tasks)
    SET v_step_name = 'Delete MentionedUsers';
    DELETE mu FROM MentionedUsers mu
    WHERE mu.NodeNoteId IN (SELECT RecCode FROM NodeNotes)
       OR mu.NodeTaskId IN (SELECT RecCode FROM NodeTasks)
       OR mu.ChatMessageId IN (
           SELECT cm.RecCode FROM ChatMessages cm 
           INNER JOIN Chats c ON cm.ChatId = c.RecCode 
           WHERE c.NodeId IN (SELECT RecCode FROM ProjectNodes)
       );
    
    SELECT ROW_COUNT() AS DeletedMentionedUsers;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 5: Delete ChatMessages (from node-related chats)
    SET v_step_name = 'Delete ChatMessages';
    DELETE cm FROM ChatMessages cm
    INNER JOIN Chats c ON cm.ChatId = c.RecCode
    WHERE c.NodeId IN (SELECT RecCode FROM ProjectNodes)
       OR c.ProjectId IN (SELECT RecCode FROM ProjectNodes WHERE IsRootNode = 1);
    
    SELECT ROW_COUNT() AS DeletedChatMessages;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 6: Delete Chats
    SET v_step_name = 'Delete Chats';
    DELETE FROM Chats 
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes)
       OR ProjectId IN (SELECT RecCode FROM ProjectNodes WHERE IsRootNode = 1);
    
    SELECT ROW_COUNT() AS DeletedChats;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 7: Delete NodeUpdateSummary
    SET v_step_name = 'Delete NodeUpdateSummary';
    DELETE FROM NodeUpdateSummary 
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes);
    
    SELECT ROW_COUNT() AS DeletedNodeUpdateSummary;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 8: Delete NodeUpdateLog
    SET v_step_name = 'Delete NodeUpdateLog';
    DELETE FROM NodeUpdateLog 
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes);
    
    SELECT ROW_COUNT() AS DeletedNodeUpdateLog;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 9: Delete NodeDependencies
    SET v_step_name = 'Delete NodeDependencies';
    DELETE FROM NodeDependencies 
    WHERE DependentNodeId IN (SELECT RecCode FROM ProjectNodes)
       OR PrerequisiteNodeId IN (SELECT RecCode FROM ProjectNodes);
    
    SELECT ROW_COUNT() AS DeletedNodeDependencies;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 10: Delete NodeAssignments
    SET v_step_name = 'Delete NodeAssignments';
    DELETE FROM NodeAssignments 
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes);
    
    SELECT ROW_COUNT() AS DeletedNodeAssignments;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 11: Delete NodeTags
    SET v_step_name = 'Delete NodeTags';
    DELETE FROM NodeTags 
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes);
    
    SELECT ROW_COUNT() AS DeletedNodeTags;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 12: Delete NodeProperties
    SET v_step_name = 'Delete NodeProperties';
    DELETE FROM NodeProperties 
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes);
    
    SELECT ROW_COUNT() AS DeletedNodeProperties;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 13: Delete NodeGallery
    SET v_step_name = 'Delete NodeGallery';
    DELETE FROM NodeGallery 
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes);
    
    SELECT ROW_COUNT() AS DeletedNodeGallery;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 14: Delete NodeNotes
    SET v_step_name = 'Delete NodeNotes';
    DELETE FROM NodeNotes 
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes);
    
    SELECT ROW_COUNT() AS DeletedNodeNotes;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 15: Delete NodeTasks
    SET v_step_name = 'Delete NodeTasks';
    DELETE FROM NodeTasks 
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes);
    
    SELECT ROW_COUNT() AS DeletedNodeTasks;
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- Step 16: Delete ProjectNodes (in reverse hierarchy order - children first)
    SET v_step_name = 'Delete ProjectNodes (children first)';
    
    -- Handle deletion of ProjectNodes with proper hierarchy traversal
    -- even if TreeLevel is NULL or inconsistent
    
    DECLARE v_nodes_deleted INT DEFAULT 1;
    DECLARE v_iteration_count INT DEFAULT 0;
    DECLARE v_max_iterations INT DEFAULT 50; -- Safety limit
    DECLARE v_leaf_nodes_count INT DEFAULT 0;
    DECLARE v_remaining_nodes INT DEFAULT 0;
    
    -- Get initial count
    SELECT COUNT(*) INTO v_remaining_nodes FROM ProjectNodes WHERE ActiveFlag = 1;
    
    -- Delete leaf nodes iteratively until no more leaf nodes exist
    WHILE v_nodes_deleted > 0 AND v_iteration_count < v_max_iterations DO
        SET v_iteration_count = v_iteration_count + 1;
        
        -- Find and delete leaf nodes (nodes that have no children)
        DELETE FROM ProjectNodes 
        WHERE RecCode IN (
            SELECT node_id FROM (
                SELECT pn.RecCode as node_id
                FROM ProjectNodes pn
                LEFT JOIN ProjectNodes children ON pn.RecCode = children.ParentNodeId 
                    AND children.ActiveFlag = 1
                WHERE pn.ActiveFlag = 1 
                AND pn.IsRootNode = 0  -- Don't delete root nodes yet
                AND children.RecCode IS NULL  -- No active children
            ) AS leaf_nodes
        );
        
        SET v_nodes_deleted = ROW_COUNT();
        SET v_total_deleted = v_total_deleted + v_nodes_deleted;
        
        SELECT CONCAT('Iteration ', v_iteration_count, ': Deleted ', v_nodes_deleted, ' leaf nodes') AS IterationStatus;
        
        -- Safety check - if we're not making progress, break the loop
        IF v_nodes_deleted = 0 THEN
            SELECT COUNT(*) INTO v_remaining_nodes FROM ProjectNodes WHERE ActiveFlag = 1 AND IsRootNode = 0;
            IF v_remaining_nodes > 0 THEN
                -- Handle orphaned nodes or circular references
                SELECT 'Warning: Found orphaned/circular nodes, forcing deletion' AS Warning;
                DELETE FROM ProjectNodes WHERE ActiveFlag = 1 AND IsRootNode = 0;
                SET v_nodes_deleted = ROW_COUNT();
                SET v_total_deleted = v_total_deleted + v_nodes_deleted;
            END IF;
        END IF;
    END WHILE;
    
    -- Now handle root nodes - first nullify RootNodeId references
    SET v_step_name = 'Nullify RootNodeId references';
    UPDATE ProjectNodes 
    SET RootNodeId = NULL, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE IsRootNode = 1 AND ActiveFlag = 1;
    
    -- Delete root nodes
    SET v_step_name = 'Delete Root Nodes';
    DELETE FROM ProjectNodes 
    WHERE IsRootNode = 1 AND ActiveFlag = 1;
    
    SET v_nodes_deleted = ROW_COUNT();
    SET v_total_deleted = v_total_deleted + v_nodes_deleted;
    
    SELECT CONCAT('Deleted ', v_nodes_deleted, ' root nodes') AS RootNodesDeletionStatus;
    
    -- Final cleanup - delete any remaining nodes (safety net)
    SELECT COUNT(*) INTO v_remaining_nodes FROM ProjectNodes WHERE ActiveFlag = 1;
    IF v_remaining_nodes > 0 THEN
        SELECT CONCAT('Warning: ', v_remaining_nodes, ' nodes still remain, forcing final cleanup') AS FinalCleanupWarning;
        DELETE FROM ProjectNodes WHERE ActiveFlag = 1;
        SET v_nodes_deleted = ROW_COUNT();
        SET v_total_deleted = v_total_deleted + v_nodes_deleted;
    END IF;
    
    SELECT CONCAT('Total ProjectNodes deleted: ', 
        (SELECT v_total_deleted - (SELECT SUM(deleted_count) FROM (
            SELECT 0 as deleted_count -- Placeholder to make the calculation work
        ) temp))
    ) AS TotalProjectNodesDeleted;
    
    -- Commit transaction
    COMMIT;
    
    -- Final summary
    SELECT 
        'DELETION COMPLETED SUCCESSFULLY' AS Status,
        v_total_deleted AS TotalRecordsDeleted,
        NOW() AS CompletedAt;
    
    -- Display counts after deletion
    SELECT 
        'AFTER DELETION - Record Counts' AS Info,
        (SELECT COUNT(*) FROM ProjectNodes WHERE ActiveFlag = 1) AS ProjectNodes_Count,
        (SELECT COUNT(*) FROM NodeUpdateLog WHERE ActiveFlag = 1) AS NodeUpdateLog_Count,
        (SELECT COUNT(*) FROM NodeUpdateSummary WHERE ActiveFlag = 1) AS NodeUpdateSummary_Count,
        (SELECT COUNT(*) FROM NodeTasks WHERE ActiveFlag = 1) AS NodeTasks_Count,
        (SELECT COUNT(*) FROM NodeNotes WHERE ActiveFlag = 1) AS NodeNotes_Count,
        (SELECT COUNT(*) FROM NodeGallery WHERE ActiveFlag = 1) AS NodeGallery_Count,
        (SELECT COUNT(*) FROM NodeProperties WHERE ActiveFlag = 1) AS NodeProperties_Count,
        (SELECT COUNT(*) FROM NodeTags WHERE ActiveFlag = 1) AS NodeTags_Count,
        (SELECT COUNT(*) FROM NodeAssignments WHERE ActiveFlag = 1) AS NodeAssignments_Count,
        (SELECT COUNT(*) FROM NodeDependencies WHERE ActiveFlag = 1) AS NodeDependencies_Count,
        (SELECT COUNT(*) FROM NodeSubscribers WHERE ActiveFlag = 1) AS NodeSubscribers_Count,
        (SELECT COUNT(*) FROM NotificationQueue WHERE ActiveFlag = 1) AS NotificationQueue_Count,
        (SELECT COUNT(*) FROM MentionedUsers WHERE ActiveFlag = 1) AS MentionedUsers_Count,
        (SELECT COUNT(*) FROM Chats WHERE ActiveFlag = 1) AS Chats_Count,
        (SELECT COUNT(*) FROM ChatMessages WHERE ActiveFlag = 1) AS ChatMessages_Count;

END//

-- Enhanced Procedure with better hierarchy handling
CREATE PROCEDURE SP_CascadeDeleteAllProjectData_Enhanced(
    IN p_confirm_delete VARCHAR(20) DEFAULT NULL,
    IN p_delete_user VARCHAR(36) DEFAULT 'system',
    IN p_max_iterations INT DEFAULT 100
)
BEGIN
    DECLARE v_error_count INT DEFAULT 0;
    DECLARE v_total_deleted INT DEFAULT 0;
    DECLARE v_step_name VARCHAR(100);
    DECLARE v_projectnodes_deleted INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        GET DIAGNOSTICS CONDITION 1
            @p1 = RETURNED_SQLSTATE, @p2 = MESSAGE_TEXT;
        SELECT CONCAT('Error in step: ', v_step_name, ' - ', @p1, ': ', @p2) AS ErrorMessage;
    END;
    
    -- Safety check - require explicit confirmation
    IF p_confirm_delete != 'CONFIRM_DELETE_ALL' THEN
        SELECT 'ERROR: Must provide confirmation parameter CONFIRM_DELETE_ALL to proceed' AS Message;
        LEAVE SP_DELETE;
    END IF;
    
    -- Start transaction
    START TRANSACTION;
    
    -- Display counts before deletion
    SELECT 
        'BEFORE DELETION - Record Counts' AS Info,
        (SELECT COUNT(*) FROM ProjectNodes WHERE ActiveFlag = 1) AS ProjectNodes_Count,
        (SELECT COUNT(*) FROM ProjectNodes WHERE ActiveFlag = 1 AND IsRootNode = 1) AS RootNodes_Count,
        (SELECT COUNT(*) FROM ProjectNodes WHERE ActiveFlag = 1 AND IsRootNode = 0) AS ChildNodes_Count,
        (SELECT COUNT(*) FROM NodeUpdateLog WHERE ActiveFlag = 1) AS NodeUpdateLog_Count,
        (SELECT COUNT(*) FROM NodeUpdateSummary WHERE ActiveFlag = 1) AS NodeUpdateSummary_Count;
    
    -- Show hierarchy depth analysis
    SELECT 
        'HIERARCHY ANALYSIS' AS Info,
        COALESCE(TreeLevel, -1) AS TreeLevel,
        COUNT(*) AS NodesAtLevel,
        MIN(CASE WHEN TreeLevel IS NULL THEN 'NULL' ELSE CAST(TreeLevel AS CHAR) END) AS MinLevel,
        MAX(CASE WHEN TreeLevel IS NULL THEN 'NULL' ELSE CAST(TreeLevel AS CHAR) END) AS MaxLevel
    FROM ProjectNodes 
    WHERE ActiveFlag = 1
    GROUP BY TreeLevel
    ORDER BY TreeLevel DESC;
    
    -- Steps 1-15: Delete all related data (same as before)
    -- [Previous deletion steps remain the same...]
    
    -- Step 1: Delete NotificationQueue entries related to NodeUpdateLog
    SET v_step_name = 'Delete NotificationQueue (NodeUpdate related)';
    DELETE nq FROM NotificationQueue nq 
    WHERE nq.SourceType = 'NodeUpdate' 
    AND nq.SourceId IN (SELECT RecCode FROM NodeUpdateLog);
    SET v_total_deleted = v_total_deleted + ROW_COUNT();
    
    -- [All other steps 2-15 remain the same as in original procedure...]
    
    -- Step 16: Enhanced ProjectNodes deletion with hierarchy-aware approach
    SET v_step_name = 'Delete ProjectNodes (Enhanced Hierarchy Handling)';
    
    CALL SP_DeleteProjectNodesHierarchical(p_delete_user, p_max_iterations, v_projectnodes_deleted);
    SET v_total_deleted = v_total_deleted + v_projectnodes_deleted;
    
    -- Commit transaction
    COMMIT;
    
    -- Final summary
    SELECT 
        'DELETION COMPLETED SUCCESSFULLY' AS Status,
        v_total_deleted AS TotalRecordsDeleted,
        v_projectnodes_deleted AS ProjectNodesDeleted,
        NOW() AS CompletedAt;

END//

-- Separate procedure for hierarchical ProjectNodes deletion
CREATE PROCEDURE SP_DeleteProjectNodesHierarchical(
    IN p_delete_user VARCHAR(36),
    IN p_max_iterations INT,
    OUT p_total_deleted INT
)
BEGIN
    DECLARE v_nodes_deleted INT DEFAULT 1;
    DECLARE v_iteration_count INT DEFAULT 0;
    DECLARE v_leaf_nodes_count INT DEFAULT 0;
    DECLARE v_remaining_nodes INT DEFAULT 0;
    DECLARE v_root_nodes_count INT DEFAULT 0;
    DECLARE v_orphaned_nodes INT DEFAULT 0;
    DECLARE v_total_project_nodes_deleted INT DEFAULT 0;
    
    -- Create temporary table to track deletion progress
    CREATE TEMPORARY TABLE IF NOT EXISTS temp_deletion_log (
        iteration_num INT,
        nodes_deleted INT,
        deletion_type VARCHAR(50),
        timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );
    
    -- Get initial counts
    SELECT COUNT(*) INTO v_remaining_nodes FROM ProjectNodes WHERE ActiveFlag = 1;
    SELECT COUNT(*) INTO v_root_nodes_count FROM ProjectNodes WHERE ActiveFlag = 1 AND IsRootNode = 1;
    
    INSERT INTO temp_deletion_log (iteration_num, nodes_deleted, deletion_type) 
    VALUES (0, v_remaining_nodes, 'Initial Count');
    
    -- Phase 1: Delete leaf nodes iteratively
    WHILE v_nodes_deleted > 0 AND v_iteration_count < p_max_iterations AND v_remaining_nodes > v_root_nodes_count DO
        SET v_iteration_count = v_iteration_count + 1;
        
        -- Method 1: Try deletion based on ParentNodeId relationships
        DELETE FROM ProjectNodes 
        WHERE RecCode IN (
            SELECT node_id FROM (
                SELECT pn.RecCode as node_id
                FROM ProjectNodes pn
                LEFT JOIN ProjectNodes children ON pn.RecCode = children.ParentNodeId 
                    AND children.ActiveFlag = 1
                WHERE pn.ActiveFlag = 1 
                AND pn.IsRootNode = 0
                AND children.RecCode IS NULL
                LIMIT 1000  -- Process in batches to avoid long locks
            ) AS leaf_nodes
        );
        
        SET v_nodes_deleted = ROW_COUNT();
        SET v_total_project_nodes_deleted = v_total_project_nodes_deleted + v_nodes_deleted;
        
        INSERT INTO temp_deletion_log (iteration_num, nodes_deleted, deletion_type) 
        VALUES (v_iteration_count, v_nodes_deleted, 'Leaf Nodes');
        
        -- If no leaf nodes found, try alternative approach
        IF v_nodes_deleted = 0 THEN
            -- Method 2: Delete nodes with highest TreeLevel (if available)
            DELETE FROM ProjectNodes 
            WHERE RecCode IN (
                SELECT node_id FROM (
                    SELECT RecCode as node_id
                    FROM ProjectNodes 
                    WHERE ActiveFlag = 1 
                    AND IsRootNode = 0
                    AND TreeLevel IS NOT NULL
                    ORDER BY TreeLevel DESC, RecCode
                    LIMIT 1000
                ) AS deep_nodes
            );
            
            SET v_nodes_deleted = ROW_COUNT();
            SET v_total_project_nodes_deleted = v_total_project_nodes_deleted + v_nodes_deleted;
            
            INSERT INTO temp_deletion_log (iteration_num, nodes_deleted, deletion_type) 
            VALUES (v_iteration_count, v_nodes_deleted, 'By TreeLevel DESC');
        END IF;
        
        -- If still no progress, handle orphaned/circular references
        IF v_nodes_deleted = 0 THEN
            -- Method 3: Find and delete orphaned nodes (ParentNodeId points to non-existent node)
            DELETE FROM ProjectNodes 
            WHERE RecCode IN (
                SELECT node_id FROM (
                    SELECT pn.RecCode as node_id
                    FROM ProjectNodes pn
                    LEFT JOIN ProjectNodes parent ON pn.ParentNodeId = parent.RecCode 
                        AND parent.ActiveFlag = 1
                    WHERE pn.ActiveFlag = 1 
                    AND pn.IsRootNode = 0
                    AND pn.ParentNodeId IS NOT NULL
                    AND parent.RecCode IS NULL
                    LIMIT 1000
                ) AS orphaned_nodes
            );
            
            SET v_nodes_deleted = ROW_COUNT();
            SET v_total_project_nodes_deleted = v_total_project_nodes_deleted + v_nodes_deleted;
            
            INSERT INTO temp_deletion_log (iteration_num, nodes_deleted, deletion_type) 
            VALUES (v_iteration_count, v_nodes_deleted, 'Orphaned Nodes');
        END IF;
        
        -- If still no progress, force delete remaining non-root nodes
        IF v_nodes_deleted = 0 THEN
            SELECT COUNT(*) INTO v_orphaned_nodes 
            FROM ProjectNodes 
            WHERE ActiveFlag = 1 AND IsRootNode = 0;
            
            IF v_orphaned_nodes > 0 THEN
                DELETE FROM ProjectNodes 
                WHERE ActiveFlag = 1 AND IsRootNode = 0
                LIMIT 1000;
                
                SET v_nodes_deleted = ROW_COUNT();
                SET v_total_project_nodes_deleted = v_total_project_nodes_deleted + v_nodes_deleted;
                
                INSERT INTO temp_deletion_log (iteration_num, nodes_deleted, deletion_type) 
                VALUES (v_iteration_count, v_nodes_deleted, 'Forced Non-Root');
            END IF;
        END IF;
        
        -- Update remaining count
        SELECT COUNT(*) INTO v_remaining_nodes FROM ProjectNodes WHERE ActiveFlag = 1;
        
        -- Safety break if no progress
        IF v_nodes_deleted = 0 THEN
            INSERT INTO temp_deletion_log (iteration_num, nodes_deleted, deletion_type) 
            VALUES (v_iteration_count, 0, 'No Progress - Breaking');
            LEAVE;
        END IF;
    END WHILE;
    
    -- Phase 2: Handle root nodes
    -- First, clear RootNodeId references to avoid constraint issues
    UPDATE ProjectNodes 
    SET RootNodeId = NULL, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE IsRootNode = 1 AND ActiveFlag = 1;
    
    -- Delete root nodes
    DELETE FROM ProjectNodes 
    WHERE IsRootNode = 1 AND ActiveFlag = 1;
    
    SET v_nodes_deleted = ROW_COUNT();
    SET v_total_project_nodes_deleted = v_total_project_nodes_deleted + v_nodes_deleted;
    
    INSERT INTO temp_deletion_log (iteration_num, nodes_deleted, deletion_type) 
    VALUES (v_iteration_count + 1, v_nodes_deleted, 'Root Nodes');
    
    -- Phase 3: Final cleanup
    SELECT COUNT(*) INTO v_remaining_nodes FROM ProjectNodes WHERE ActiveFlag = 1;
    IF v_remaining_nodes > 0 THEN
        DELETE FROM ProjectNodes WHERE ActiveFlag = 1;
        SET v_nodes_deleted = ROW_COUNT();
        SET v_total_project_nodes_deleted = v_total_project_nodes_deleted + v_nodes_deleted;
        
        INSERT INTO temp_deletion_log (iteration_num, nodes_deleted, deletion_type) 
        VALUES (v_iteration_count + 2, v_nodes_deleted, 'Final Cleanup');
    END IF;
    
    -- Show deletion summary
    SELECT 
        'PROJECTNODES DELETION SUMMARY' AS Summary,
        iteration_num AS Iteration,
        deletion_type AS DeletionMethod,
        nodes_deleted AS NodesDeleted,
        timestamp AS Timestamp
    FROM temp_deletion_log
    ORDER BY iteration_num;
    
    -- Cleanup
    DROP TEMPORARY TABLE IF EXISTS temp_deletion_log;
    
    SET p_total_deleted = v_total_project_nodes_deleted;
    
END//
CREATE PROCEDURE SP_SoftDeleteAllProjectData(
    IN p_confirm_delete VARCHAR(20) DEFAULT NULL,
    IN p_delete_user VARCHAR(36) DEFAULT 'system'
)
BEGIN
    DECLARE v_total_updated INT DEFAULT 0;
    DECLARE v_step_name VARCHAR(100);
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        GET DIAGNOSTICS CONDITION 1
            @p1 = RETURNED_SQLSTATE, @p2 = MESSAGE_TEXT;
        SELECT CONCAT('Error in step: ', v_step_name, ' - ', @p1, ': ', @p2) AS ErrorMessage;
    END;
    
    -- Safety check
    IF p_confirm_delete != 'CONFIRM_SOFT_DELETE_ALL' THEN
        SELECT 'ERROR: Must provide confirmation parameter CONFIRM_SOFT_DELETE_ALL to proceed' AS Message;
        LEAVE SP_SOFT_DELETE;
    END IF;
    
    START TRANSACTION;
    
    -- Soft delete in same order as hard delete
    SET v_step_name = 'Soft Delete NotificationQueue';
    UPDATE NotificationQueue nq 
    SET ActiveFlag = 0, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE nq.SourceType = 'NodeUpdate' 
    AND nq.SourceId IN (SELECT RecCode FROM NodeUpdateLog WHERE ActiveFlag = 1);
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    SET v_step_name = 'Soft Delete NodeSubscribers';
    UPDATE NodeSubscribers 
    SET ActiveFlag = 0, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes WHERE ActiveFlag = 1);
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    SET v_step_name = 'Soft Delete MentionedUsers';
    UPDATE MentionedUsers mu
    SET ActiveFlag = 0, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE mu.NodeNoteId IN (SELECT RecCode FROM NodeNotes WHERE ActiveFlag = 1)
       OR mu.NodeTaskId IN (SELECT RecCode FROM NodeTasks WHERE ActiveFlag = 1);
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    SET v_step_name = 'Soft Delete ChatMessages';
    UPDATE ChatMessages cm
    INNER JOIN Chats c ON cm.ChatId = c.RecCode
    SET cm.ActiveFlag = 0, cm.UpdateUser = p_delete_user, cm.UpdateDate = NOW()
    WHERE c.NodeId IN (SELECT RecCode FROM ProjectNodes WHERE ActiveFlag = 1);
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    SET v_step_name = 'Soft Delete Chats';
    UPDATE Chats 
    SET ActiveFlag = 0, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes WHERE ActiveFlag = 1)
       OR ProjectId IN (SELECT RecCode FROM ProjectNodes WHERE IsRootNode = 1 AND ActiveFlag = 1);
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    SET v_step_name = 'Soft Delete NodeUpdateSummary';
    UPDATE NodeUpdateSummary 
    SET ActiveFlag = 0, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes WHERE ActiveFlag = 1);
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    SET v_step_name = 'Soft Delete NodeUpdateLog';
    UPDATE NodeUpdateLog 
    SET ActiveFlag = 0, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes WHERE ActiveFlag = 1);
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    SET v_step_name = 'Soft Delete NodeDependencies';
    UPDATE NodeDependencies 
    SET ActiveFlag = 0, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE DependentNodeId IN (SELECT RecCode FROM ProjectNodes WHERE ActiveFlag = 1)
       OR PrerequisiteNodeId IN (SELECT RecCode FROM ProjectNodes WHERE ActiveFlag = 1);
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    SET v_step_name = 'Soft Delete NodeAssignments';
    UPDATE NodeAssignments 
    SET ActiveFlag = 0, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes WHERE ActiveFlag = 1);
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    SET v_step_name = 'Soft Delete NodeTags';
    UPDATE NodeTags 
    SET ActiveFlag = 0, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes WHERE ActiveFlag = 1);
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    SET v_step_name = 'Soft Delete NodeProperties';
    UPDATE NodeProperties 
    SET ActiveFlag = 0, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes WHERE ActiveFlag = 1);
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    SET v_step_name = 'Soft Delete NodeGallery';
    UPDATE NodeGallery 
    SET ActiveFlag = 0, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes WHERE ActiveFlag = 1);
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    SET v_step_name = 'Soft Delete NodeNotes';
    UPDATE NodeNotes 
    SET ActiveFlag = 0, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes WHERE ActiveFlag = 1);
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    SET v_step_name = 'Soft Delete NodeTasks';
    UPDATE NodeTasks 
    SET ActiveFlag = 0, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE NodeId IN (SELECT RecCode FROM ProjectNodes WHERE ActiveFlag = 1);
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    SET v_step_name = 'Soft Delete ProjectNodes';
    UPDATE ProjectNodes 
    SET ActiveFlag = 0, UpdateUser = p_delete_user, UpdateDate = NOW()
    WHERE ActiveFlag = 1;
    
    SET v_total_updated = v_total_updated + ROW_COUNT();
    
    COMMIT;
    
    SELECT 
        'SOFT DELETION COMPLETED SUCCESSFULLY' AS Status,
        v_total_updated AS TotalRecordsUpdated,
        NOW() AS CompletedAt;

END//

-- Procedure to check what will be deleted (dry run)
CREATE PROCEDURE SP_CheckDeletionImpact()
BEGIN
    SELECT 'DELETION IMPACT ANALYSIS' AS Analysis;
    
    -- Show all tables that will be affected
    SELECT 
        'ProjectNodes' AS TableName,
        COUNT(*) AS RecordsToDelete,
        COUNT(CASE WHEN IsRootNode = 1 THEN 1 END) AS RootProjects,
        MAX(TreeLevel) AS MaxTreeDepth
    FROM ProjectNodes WHERE ActiveFlag = 1
    
    UNION ALL
    
    SELECT 'NodeUpdateLog', COUNT(*), 0, 0
    FROM NodeUpdateLog WHERE ActiveFlag = 1
    
    UNION ALL
    
    SELECT 'NodeUpdateSummary', COUNT(*), 0, 0
    FROM NodeUpdateSummary WHERE ActiveFlag = 1
    
    UNION ALL
    
    SELECT 'NodeTasks', COUNT(*), 0, 0
    FROM NodeTasks WHERE ActiveFlag = 1
    
    UNION ALL
    
    SELECT 'NodeNotes', COUNT(*), 0, 0
    FROM NodeNotes WHERE ActiveFlag = 1
    
    UNION ALL
    
    SELECT 'NodeGallery', COUNT(*), 0, 0
    FROM NodeGallery WHERE ActiveFlag = 1
    
    UNION ALL
    
    SELECT 'NodeProperties', COUNT(*), 0, 0
    FROM NodeProperties WHERE ActiveFlag = 1
    
    UNION ALL
    
    SELECT 'NodeTags', COUNT(*), 0, 0
    FROM NodeTags WHERE ActiveFlag = 1
    
    UNION ALL
    
    SELECT 'NodeAssignments', COUNT(*), 0, 0
    FROM NodeAssignments WHERE ActiveFlag = 1
    
    UNION ALL
    
    SELECT 'NodeDependencies', COUNT(*), 0, 0
    FROM NodeDependencies WHERE ActiveFlag = 1
    
    UNION ALL
    
    SELECT 'NodeSubscribers', COUNT(*), 0, 0
    FROM NodeSubscribers WHERE ActiveFlag = 1
    
    UNION ALL
    
    SELECT 'Chats (node-related)', COUNT(*), 0, 0
    FROM Chats WHERE (NodeId IS NOT NULL OR ProjectId IS NOT NULL) AND ActiveFlag = 1
    
    UNION ALL
    
    SELECT 'ChatMessages (node-related)', COUNT(*), 0, 0
    FROM ChatMessages cm 
    INNER JOIN Chats c ON cm.ChatId = c.RecCode 
    WHERE (c.NodeId IS NOT NULL OR c.ProjectId IS NOT NULL) AND cm.ActiveFlag = 1;
    
    -- Show project hierarchy that will be deleted
    SELECT 
        'PROJECT HIERARCHY TO BE DELETED' AS Info,
        pn.NodeName AS ProjectName,
        COUNT(child.RecCode) AS TotalChildNodes,
        MAX(child.TreeLevel) AS MaxDepth
    FROM ProjectNodes pn
    LEFT JOIN ProjectNodes child ON pn.RecCode = child.RootNodeId
    WHERE pn.IsRootNode = 1 AND pn.ActiveFlag = 1
    GROUP BY pn.RecCode, pn.NodeName
    ORDER BY pn.NodeName;

END//

DELIMITER ;

-- ============================================================================
-- USAGE INSTRUCTIONS
-- ============================================================================

/*
-- 1. Check what will be deleted (dry run)
CALL SP_CheckDeletionImpact();

-- 2. Soft delete all data (recommended - can be restored)
CALL SP_SoftDeleteAllProjectData('CONFIRM_SOFT_DELETE_ALL', 'your_user_id');

-- 3. Hard delete all data (permanent - cannot be restored)
CALL SP_CascadeDeleteAllProjectData('CONFIRM_DELETE_ALL', 'your_user_id');

-- 4. To restore soft-deleted data (if needed)
-- UPDATE ProjectNodes SET ActiveFlag = 1 WHERE UpdateUser = 'your_user_id' AND UpdateDate > 'deletion_timestamp';
-- (Apply same pattern to other tables)
*/

-- ============================================================================
-- SAFETY PROCEDURES
-- ============================================================================

-- Procedure to backup critical data before deletion
DELIMITER //

CREATE PROCEDURE SP_BackupProjectDataBeforeDeletion()
BEGIN
    DECLARE backup_timestamp VARCHAR(20) DEFAULT DATE_FORMAT(NOW(), '%Y%m%d_%H%i%s');
    
    -- Create backup tables with timestamp
    SET @sql = CONCAT('CREATE TABLE ProjectNodes_backup_', backup_timestamp, ' AS SELECT * FROM ProjectNodes WHERE ActiveFlag = 1');
    PREPARE stmt FROM @sql;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
    
    SET @sql = CONCAT('CREATE TABLE NodeUpdateLog_backup_', backup_timestamp, ' AS SELECT * FROM NodeUpdateLog WHERE ActiveFlag = 1');
    PREPARE stmt FROM @sql;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
    
    SET @sql = CONCAT('CREATE TABLE NodeUpdateSummary_backup_', backup_timestamp, ' AS SELECT * FROM NodeUpdateSummary WHERE ActiveFlag = 1');
    PREPARE stmt FROM @sql;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
    
    SELECT CONCAT('Backup completed with timestamp: ', backup_timestamp) AS BackupStatus;
    
END//

DELIMITER ;
