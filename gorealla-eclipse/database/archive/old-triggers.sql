DELIMITER //
-- Trigger to validate same project constraint for dependencies
CREATE TRIGGER trg_validate_dependency_project
BEFORE INSERT ON NodeDependencies
FOR EACH ROW
BEGIN
    DECLARE dep_root_id VARCHAR(36);
    DECLARE pre_root_id VARCHAR(36);
    
    -- Get root node IDs for both dependent and prerequisite nodes
    SELECT RootNodeId INTO dep_root_id 
    FROM ProjectNodes 
    WHERE RecCode = NEW.DependentNodeId AND ActiveFlag = 1;
    
    SELECT RootNodeId INTO pre_root_id 
    FROM ProjectNodes 
    WHERE RecCode = NEW.PrerequisiteNodeId AND ActiveFlag = 1;
    
    -- Ensure both nodes belong to the same project (root)
    IF dep_root_id != pre_root_id THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'Dependencies can only be created between nodes within the same project';
    END IF;
END//

-- Trigger to prevent circular dependencies
CREATE TRIGGER trg_prevent_circular_dependency
BEFORE INSERT ON NodeDependencies  
FOR EACH ROW
BEGIN
    DECLARE circular_count INT DEFAULT 0;
    
    -- Check if adding this dependency would create a circular reference
    -- This is a simplified check - in production, you'd want a more comprehensive algorithm
    SELECT COUNT(*) INTO circular_count
    FROM NodeDependencies nd
    WHERE nd.DependentNodeId = NEW.PrerequisiteNodeId 
      AND nd.PrerequisiteNodeId = NEW.DependentNodeId
      AND nd.ActiveFlag = 1 AND nd.IsActive = 1;
    
    IF circular_count > 0 THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'Circular dependency detected. Cannot create this dependency.';
    END IF;
END//

-- Create TreePath update trigger for UPDATE operations
CREATE TRIGGER trg_generate_tree_path_update
BEFORE UPDATE ON ProjectNodes
FOR EACH ROW
BEGIN
    DECLARE parent_path VARCHAR(2000);
    DECLARE parent_level INT;
    DECLARE parent_root_id VARCHAR(36);
    
    -- Only recalculate if ParentNodeId changed
    IF OLD.ParentNodeId != NEW.ParentNodeId OR (OLD.ParentNodeId IS NULL AND NEW.ParentNodeId IS NOT NULL) OR (OLD.ParentNodeId IS NOT NULL AND NEW.ParentNodeId IS NULL) THEN
        
        -- If changing to root node
        IF NEW.IsRootNode = 1 THEN
            SET NEW.TreePath = '[]';
            SET NEW.TreeLevel = 0;
            SET NEW.RootNodeId = NEW.RecCode;
        ELSEIF NEW.ParentNodeId IS NOT NULL THEN
            -- Get new parent's information
            SELECT TreePath, TreeLevel, RootNodeId 
            INTO parent_path, parent_level, parent_root_id
            FROM ProjectNodes 
            WHERE RecCode = NEW.ParentNodeId AND ActiveFlag = 1;
            
            SET NEW.RootNodeId = parent_root_id;
            SET NEW.TreeLevel = parent_level + 1;
            
            -- Build new TreePath
            IF parent_path = '[]' OR parent_path IS NULL THEN
                SET NEW.TreePath = JSON_ARRAY(JSON_OBJECT(
                    'recCode', NEW.ParentNodeId,
                    'nodeName', (SELECT NodeName FROM ProjectNodes WHERE RecCode = NEW.ParentNodeId),
                    'parentNodeId', (SELECT ParentNodeId FROM ProjectNodes WHERE RecCode = NEW.ParentNodeId)
                ));
            ELSE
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
            -- No parent, treat as root
            SET NEW.TreePath = '[]';
            SET NEW.TreeLevel = 0;
        END IF;
    END IF;
END//

-- Create trigger to cascade TreePath updates to children
CREATE TRIGGER trg_cascade_treepath_updates
AFTER UPDATE ON ProjectNodes
FOR EACH ROW
BEGIN
    -- Only cascade if ParentNodeId or NodeName changed (NodeName affects TreePath of children)
    IF OLD.ParentNodeId != NEW.ParentNodeId OR OLD.NodeName != NEW.NodeName OR 
       (OLD.ParentNodeId IS NULL AND NEW.ParentNodeId IS NOT NULL) OR 
       (OLD.ParentNodeId IS NOT NULL AND NEW.ParentNodeId IS NULL) THEN
        
        -- Update all direct children's TreePath
        UPDATE ProjectNodes 
        SET 
            UpdateDate = CURRENT_TIMESTAMP,
            TreePath = CASE 
                WHEN NEW.TreePath = '[]' THEN 
                    -- Parent is root, child gets simple path
                    JSON_ARRAY(JSON_OBJECT(
                        'recCode', NEW.RecCode,
                        'nodeName', NEW.NodeName,
                        'parentNodeId', NEW.ParentNodeId
                    ))
                ELSE 
                    -- Append parent to existing path
                    JSON_ARRAY_APPEND(
                        NEW.TreePath, 
                        '$', 
                        JSON_OBJECT(
                            'recCode', NEW.RecCode,
                            'nodeName', NEW.NodeName,
                            'parentNodeId', NEW.ParentNodeId
                        )
                    )
            END,
            TreeLevel = NEW.TreeLevel + 1,
            RootNodeId = NEW.RootNodeId
        WHERE ParentNodeId = NEW.RecCode AND ActiveFlag = 1;
        
    END IF;
END//

-- Create procedure to rebuild TreePath for all nodes (for data migration/repair)
CREATE PROCEDURE RebuildAllTreePaths()
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE node_id VARCHAR(36);
    
    -- Cursor for all nodes ordered by level (parents before children)
    DECLARE node_cursor CURSOR FOR 
        SELECT RecCode FROM ProjectNodes 
        WHERE ActiveFlag = 1 
        ORDER BY TreeLevel, InsertDate;
        
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    -- Disable triggers temporarily to avoid recursion
    SET @old_sql_mode = @@sql_mode;
    SET sql_mode = 'NO_AUTO_VALUE_ON_ZERO';
    
    OPEN node_cursor;
    
    read_loop: LOOP
        FETCH node_cursor INTO node_id;
        IF done THEN
            LEAVE read_loop;
        END IF;
        
        -- Force update each node to recalculate TreePath
        UPDATE ProjectNodes 
        SET UpdateDate = CURRENT_TIMESTAMP 
        WHERE RecCode = node_id;
        
    END LOOP;
    
    CLOSE node_cursor;
    SET sql_mode = @old_sql_mode;
END//

DELIMITER ;