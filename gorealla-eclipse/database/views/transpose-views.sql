-- ============================================================================
-- FEATURE 3: Transposed Tree Views
-- ============================================================================

-- No major database changes needed - using views and queries

-- ============================================================================
-- STAKEHOLDER-CENTRIC VIEWS
-- ============================================================================

-- Stakeholder-centric hierarchical view
CREATE VIEW VW_StakeholderNodeHierarchy AS
WITH RECURSIVE StakeholderNodes AS (
    -- Base case: Get all nodes assigned to stakeholders
    SELECT 
        s.RecCode AS StakeholderId,
        s.CompanyName AS StakeholderName,
        s.StakeholderType,
        s.Specialization,
        pn.RecCode AS NodeId,
        pn.NodeName,
        pn.TreePath,
        pn.TreeLevel,
        pn.ParentNodeId,
        pn.Status,
        pn.CompletionPercentage,
        na.AssignmentType,
        na.StartDate,
        na.EndDate,
        na.ContractAmount,
        na.IsActive AS AssignmentActive,
        nt.TypeName AS NodeType,
        root_pn.NodeName AS ProjectName,
        root_pn.RecCode AS ProjectId,
        -- Create virtual hierarchy path for stakeholder view
        CONCAT('/stakeholder/', s.RecCode, '/project/', root_pn.RecCode, '/', pn.TreePath) AS StakeholderTreePath,
        0 AS StakeholderHierarchyLevel
    FROM Stakeholders s
    INNER JOIN NodeAssignments na ON s.RecCode = na.StakeholderId AND na.ActiveFlag = 1 AND na.IsActive = 1
    INNER JOIN ProjectNodes pn ON na.NodeId = pn.RecCode AND pn.ActiveFlag = 1
    INNER JOIN NodeTypes nt ON pn.NodeTypeId = nt.RecCode
    LEFT JOIN ProjectNodes root_pn ON pn.RootNodeId = root_pn.RecCode AND root_pn.IsRootNode = 1
    WHERE s.ActiveFlag = 1
    
    UNION ALL
    
    -- Recursive case: Get parent nodes to show complete hierarchy
    SELECT 
        sn.StakeholderId,
        sn.StakeholderName,
        sn.StakeholderType,
        sn.Specialization,
        parent_pn.RecCode AS NodeId,
        parent_pn.NodeName,
        parent_pn.TreePath,
        parent_pn.TreeLevel,
        parent_pn.ParentNodeId,
        parent_pn.Status,
        parent_pn.CompletionPercentage,
        NULL AS AssignmentType, -- Parent nodes are not directly assigned
        NULL AS StartDate,
        NULL AS EndDate,
        NULL AS ContractAmount,
        0 AS AssignmentActive,
        parent_nt.TypeName AS NodeType,
        sn.ProjectName,
        sn.ProjectId,
        CONCAT('/stakeholder/', sn.StakeholderId, '/project/', sn.ProjectId, '/', parent_pn.TreePath) AS StakeholderTreePath,
        sn.StakeholderHierarchyLevel + 1
    FROM StakeholderNodes sn
    INNER JOIN ProjectNodes parent_pn ON sn.ParentNodeId = parent_pn.RecCode AND parent_pn.ActiveFlag = 1
    INNER JOIN NodeTypes parent_nt ON parent_pn.NodeTypeId = parent_nt.RecCode
    WHERE sn.ParentNodeId IS NOT NULL
)
SELECT DISTINCT *
FROM StakeholderNodes
ORDER BY StakeholderId, ProjectId, TreeLevel, NodeName;

-- Simplified stakeholder assignment view
-- ERROR
CREATE VIEW VW_StakeholderAssignmentTree AS
SELECT 
    s.RecCode AS StakeholderId,
    s.CompanyName AS StakeholderName,
    s.ContactPersonName,
    s.StakeholderType,
    s.Specialization,
    s.Rating,
    
    -- Project grouping
    root_pn.RecCode AS ProjectId,
    root_pn.NodeName AS ProjectName,
    root_pn.ProjectLocation,
    
    -- Assignment details
    na.RecCode AS AssignmentId,
    na.AssignmentType,
    na.StartDate,
    na.EndDate,
    na.ContractAmount,
    na.IsActive AS AssignmentActive,
    
    -- Node details
    pn.RecCode AS NodeId,
    pn.NodeName,
    pn.TreePath,
    pn.TreeLevel,
    pn.Status,
    pn.CompletionPercentage,
    pn.StartDate AS NodeStartDate,
    pn.EndDate AS NodeEndDate,
    nt.TypeName AS NodeType,
    
    -- Hierarchy context for display
    CASE 
        WHEN pn.TreeLevel = 0 THEN pn.NodeName
        WHEN pn.TreeLevel = 1 THEN CONCAT('├─ ', pn.NodeName)
        WHEN pn.TreeLevel = 2 THEN CONCAT('│  ├─ ', pn.NodeName)
        WHEN pn.TreeLevel = 3 THEN CONCAT('│  │  ├─ ', pn.NodeName)
        WHEN pn.TreeLevel = 4 THEN CONCAT('│  │  │  ├─ ', pn.NodeName)
        ELSE CONCAT(REPEAT('│  ', pn.TreeLevel - 1), '├─ ', pn.NodeName)
    END AS HierarchicalNodeName,
    
    -- Summary metrics
    COUNT(DISTINCT na.RecCode) OVER (PARTITION BY s.RecCode, root_pn.RecCode) AS TotalAssignmentsInProject,
    AVG(pn.CompletionPercentage) OVER (PARTITION BY s.RecCode, root_pn.RecCode) AS AvgProgressInProject,
    SUM(na.ContractAmount) OVER (PARTITION BY s.RecCode, root_pn.RecCode) AS TotalContractValueInProject
    
FROM Stakeholders s
INNER JOIN NodeAssignments na ON s.RecCode = na.StakeholderId AND na.ActiveFlag = 1
INNER JOIN ProjectNodes pn ON na.NodeId = pn.RecCode AND pn.ActiveFlag = 1
INNER JOIN NodeTypes nt ON pn.NodeTypeId = nt.RecCode
LEFT JOIN ProjectNodes root_pn ON pn.RootNodeId = root_pn.RecCode AND root_pn.IsRootNode = 1
WHERE s.ActiveFlag = 1
ORDER BY s.CompanyName, root_pn.NodeName, pn.TreeLevel, pn.NodeOrder;

-- ============================================================================
-- NODE-TYPE CENTRIC VIEWS (e.g., All Bathrooms, All Kitchens, etc.)
-- ============================================================================

-- Node-type centric hierarchical view
CREATE VIEW VW_NodeTypeHierarchy AS
WITH NodeTypeGroups AS (
    SELECT 
        nt.RecCode AS NodeTypeId,
        nt.TypeName AS NodeTypeName,
        nt.TypeDescription,
        nt.IconName,
        nt.ColorCode,
        
        -- Project context
        root_pn.RecCode AS ProjectId,
        root_pn.NodeName AS ProjectName,
        root_pn.ProjectLocation,
        root_pn.ProjectType,
        
        -- Node details
        pn.RecCode AS NodeId,
        pn.NodeName,
        pn.TreePath,
        pn.TreeLevel,
        pn.ParentNodeId,
        pn.Status,
        pn.CompletionPercentage,
        pn.StartDate,
        pn.EndDate,
        pn.BudgetAmount,
        pn.ActualCost,
        
        -- Parent context for better understanding
        parent_pn.NodeName AS ParentNodeName,
        parent_nt.TypeName AS ParentNodeType,
        
        -- Build virtual hierarchy path for node-type view
        CONCAT('/nodetype/', nt.RecCode, '/project/', root_pn.RecCode, '/', pn.TreePath) AS NodeTypeTreePath,
        
        -- Hierarchy representation for same node type
        ROW_NUMBER() OVER (PARTITION BY nt.RecCode, root_pn.RecCode ORDER BY pn.TreePath) AS NodeTypeInstanceNumber,
        COUNT(*) OVER (PARTITION BY nt.RecCode, root_pn.RecCode) AS TotalInstancesInProject,
        COUNT(*) OVER (PARTITION BY nt.RecCode) AS TotalInstancesOverall,
        
        -- Progress aggregations
        AVG(pn.CompletionPercentage) OVER (PARTITION BY nt.RecCode, root_pn.RecCode) AS AvgProgressInProject,
        AVG(pn.CompletionPercentage) OVER (PARTITION BY nt.RecCode) AS AvgProgressOverall,
        
        -- Assignment information
        GROUP_CONCAT(DISTINCT s.CompanyName SEPARATOR ', ') AS AssignedStakeholders,
        COUNT(DISTINCT na.StakeholderId) AS UniqueStakeholdersAssigned
        
    FROM NodeTypes nt
    INNER JOIN ProjectNodes pn ON nt.RecCode = pn.NodeTypeId AND pn.ActiveFlag = 1
    LEFT JOIN ProjectNodes root_pn ON pn.RootNodeId = root_pn.RecCode AND root_pn.IsRootNode = 1
    LEFT JOIN ProjectNodes parent_pn ON pn.ParentNodeId = parent_pn.RecCode
    LEFT JOIN NodeTypes parent_nt ON parent_pn.NodeTypeId = parent_nt.RecCode
    LEFT JOIN NodeAssignments na ON pn.RecCode = na.NodeId AND na.ActiveFlag = 1 AND na.IsActive = 1
    LEFT JOIN Stakeholders s ON na.StakeholderId = s.RecCode AND s.ActiveFlag = 1
    WHERE nt.ActiveFlag = 1
    GROUP BY nt.RecCode, nt.TypeName, nt.TypeDescription, root_pn.RecCode, pn.RecCode
)
SELECT *
FROM NodeTypeGroups
ORDER BY NodeTypeName, ProjectName, TreeLevel, NodeName;

-- Specific view for room-level nodes (bathrooms, bedrooms, kitchens, etc.)
-- ERROR
CREATE VIEW VW_RoomTypeDistribution AS
SELECT 
    nt.TypeName AS RoomType,
    nt.TypeDescription,
    
    -- Project-wise distribution
    root_pn.RecCode AS ProjectId,
    root_pn.NodeName AS ProjectName,
    
    -- Hierarchy context - showing where these rooms are located
    building_pn.NodeName AS BuildingName,
    wing_pn.NodeName AS WingName,
    floor_pn.NodeName AS FloorName,
    unit_pn.NodeName AS UnitName,
    
    -- Room details
    pn.RecCode AS RoomId,
    pn.NodeName AS RoomName,
    pn.Status,
    pn.CompletionPercentage,
    
    -- Full location path for display
    CONCAT(
        COALESCE(building_pn.NodeName, ''), 
        CASE WHEN wing_pn.NodeName IS NOT NULL THEN CONCAT(' → ', wing_pn.NodeName) ELSE '' END,
        CASE WHEN floor_pn.NodeName IS NOT NULL THEN CONCAT(' → ', floor_pn.NodeName) ELSE '' END,
        CASE WHEN unit_pn.NodeName IS NOT NULL THEN CONCAT(' → ', unit_pn.NodeName) ELSE '' END,
        ' → ', pn.NodeName
    ) AS FullLocationPath,
    
    -- Properties from custom JSON
    JSON_EXTRACT(pn.CustomProperties, '$.area') AS RoomArea,
    JSON_EXTRACT(pn.CustomProperties, '$.dimensions') AS RoomDimensions,
    JSON_EXTRACT(pn.CustomProperties, '$.hasWindow') AS HasWindow,
    
    -- Assignment information
    s.CompanyName AS AssignedContractor,
    s.Specialization AS ContractorSpecialization,
    na.AssignmentType,
    na.StartDate AS AssignmentStartDate,
    na.EndDate AS AssignmentEndDate,
    
    -- Progress metrics
    CASE 
        WHEN pn.CompletionPercentage = 0 THEN 'Not Started'
        WHEN pn.CompletionPercentage < 25 THEN 'Early Stage'
        WHEN pn.CompletionPercentage < 50 THEN 'In Progress'
        WHEN pn.CompletionPercentage < 75 THEN 'Advanced'
        WHEN pn.CompletionPercentage < 100 THEN 'Near Completion'
        ELSE 'Completed'
    END AS ProgressStage
    
FROM NodeTypes nt
INNER JOIN ProjectNodes pn ON nt.RecCode = pn.NodeTypeId AND pn.ActiveFlag = 1
LEFT JOIN ProjectNodes root_pn ON pn.RootNodeId = root_pn.RecCode AND root_pn.IsRootNode = 1

-- Get hierarchy context by traversing up the tree
LEFT JOIN ProjectNodes unit_pn ON pn.ParentNodeId = unit_pn.RecCode 
    AND unit_pn.RecCode IN (SELECT RecCode FROM ProjectNodes pn2 INNER JOIN NodeTypes nt2 ON pn2.NodeTypeId = nt2.RecCode WHERE nt2.TypeName = 'Unit')
LEFT JOIN ProjectNodes floor_pn ON unit_pn.ParentNodeId = floor_pn.RecCode 
    AND floor_pn.RecCode IN (SELECT RecCode FROM ProjectNodes pn3 INNER JOIN NodeTypes nt3 ON pn3.NodeTypeId = nt3.RecCode WHERE nt3.TypeName = 'Floor')
LEFT JOIN ProjectNodes wing_pn ON floor_pn.ParentNodeId = wing_pn.RecCode 
    AND wing_pn.RecCode IN (SELECT RecCode FROM ProjectNodes pn4 INNER JOIN NodeTypes nt4 ON pn4.NodeTypeId = nt4.RecCode WHERE nt4.TypeName = 'Wing')
LEFT JOIN ProjectNodes building_pn ON wing_pn.ParentNodeId = building_pn.RecCode 
    AND building_pn.RecCode IN (SELECT RecCode FROM ProjectNodes pn5 INNER JOIN NodeTypes nt5 ON pn5.NodeTypeId = nt5.RecCode WHERE nt5.TypeName = 'Building')

-- Assignment details
LEFT JOIN NodeAssignments na ON pn.RecCode = na.NodeId AND na.ActiveFlag = 1 AND na.IsActive = 1
LEFT JOIN Stakeholders s ON na.StakeholderId = s.RecCode AND s.ActiveFlag = 1

WHERE nt.ActiveFlag = 1 
AND nt.TypeName IN ('Room', 'Bathroom', 'Kitchen', 'Bedroom', 'Living Room', 'Balcony') -- Focus on room-level nodes

ORDER BY RoomType, ProjectName, FullLocationPath;

-- ============================================================================
-- UTILITY VIEWS FOR EASY TRANSPOSED ACCESS
-- ============================================================================

-- Flattened view for easy filtering and searching across any dimension
CREATE VIEW VW_NodeDimensionalView AS
SELECT 
    -- Node identification
    pn.RecCode AS NodeId,
    pn.NodeName,
    pn.TreePath,
    pn.TreeLevel,
    pn.Status,
    pn.CompletionPercentage,
    
    -- Type dimension
    nt.RecCode AS NodeTypeId,
    nt.TypeName AS NodeType,
    nt.TypeDescription AS NodeTypeDescription,
    
    -- Project dimension
    root_pn.RecCode AS ProjectId,
    root_pn.NodeName AS ProjectName,
    root_pn.ProjectType,
    root_pn.ProjectLocation,
    
    -- Stakeholder dimension
    s.RecCode AS StakeholderId,
    s.CompanyName AS StakeholderName,
    s.StakeholderType,
    s.Specialization AS StakeholderSpecialization,
    na.AssignmentType,
    
    -- Tree category dimension
    tc.RecCode AS TreeCategoryId,
    tc.CategoryName AS TreeCategory,
    
    -- Geographic/Hierarchy dimension
    CASE WHEN pn.TreeLevel >= 1 THEN 
        (SELECT NodeName FROM ProjectNodes WHERE RecCode = 
            SUBSTRING_INDEX(SUBSTRING(pn.TreePath, 2), '/', 1)) 
    END AS Level1_Building,
    
    CASE WHEN pn.TreeLevel >= 2 THEN 
        (SELECT NodeName FROM ProjectNodes WHERE RecCode = 
            SUBSTRING_INDEX(SUBSTRING_INDEX(SUBSTRING(pn.TreePath, 2), '/', 2), '/', -1)) 
    END AS Level2_Wing,
    
    CASE WHEN pn.TreeLevel >= 3 THEN 
        (SELECT NodeName FROM ProjectNodes WHERE RecCode = 
            SUBSTRING_INDEX(SUBSTRING_INDEX(SUBSTRING(pn.TreePath, 2), '/', 3), '/', -1)) 
    END AS Level3_Floor,
    
    CASE WHEN pn.TreeLevel >= 4 THEN 
        (SELECT NodeName FROM ProjectNodes WHERE RecCode = 
            SUBSTRING_INDEX(SUBSTRING_INDEX(SUBSTRING(pn.TreePath, 2), '/', 4), '/', -1)) 
    END AS Level4_Unit,
    
    -- Status dimension
    CASE 
        WHEN pn.Status IN ('Completed', 'Done') THEN 'Completed'
        WHEN pn.Status IN ('In Progress', 'Started', 'Ongoing') THEN 'Active'
        WHEN pn.Status IN ('Pending', 'Not Started', 'Planned') THEN 'Pending'
        WHEN pn.Status IN ('On Hold', 'Paused', 'Blocked') THEN 'Blocked'
        ELSE 'Other'
    END AS StatusCategory,
    
    -- Progress dimension
    CASE 
        WHEN pn.CompletionPercentage = 0 THEN 'Not Started'
        WHEN pn.CompletionPercentage <= 25 THEN '0-25%'
        WHEN pn.CompletionPercentage <= 50 THEN '26-50%'
        WHEN pn.CompletionPercentage <= 75 THEN '51-75%'
        WHEN pn.CompletionPercentage < 100 THEN '76-99%'
        ELSE 'Completed'
    END AS ProgressBucket,
    
    -- Time dimension
    DATE(pn.StartDate) AS StartDate,
    DATE(pn.EndDate) AS EndDate,
    YEAR(pn.StartDate) AS StartYear,
    QUARTER(pn.StartDate) AS StartQuarter,
    MONTH(pn.StartDate) AS StartMonth,
    
    -- Additional metadata
    pn.BudgetAmount,
    pn.ActualCost,
    pn.Priority,
    pn.InsertDate AS CreatedDate,
    pn.UpdateDate AS LastModifiedDate
    
FROM ProjectNodes pn
INNER JOIN NodeTypes nt ON pn.NodeTypeId = nt.RecCode AND nt.ActiveFlag = 1
LEFT JOIN ProjectNodes root_pn ON pn.RootNodeId = root_pn.RecCode AND root_pn.IsRootNode = 1
LEFT JOIN TreeCategories tc ON root_pn.TreeCategoryId = tc.RecCode
LEFT JOIN NodeAssignments na ON pn.RecCode = na.NodeId AND na.ActiveFlag = 1 AND na.IsActive = 1
LEFT JOIN Stakeholders s ON na.StakeholderId = s.RecCode AND s.ActiveFlag = 1
WHERE pn.ActiveFlag = 1;

-- ============================================================================
-- SAMPLE QUERIES FOR TRANSPOSED VIEWS
-- ============================================================================

/*
-- Example 1: Get all bathrooms across all projects with their location and status
SELECT 
    RoomType,
    ProjectName,
    FullLocationPath,
    RoomName,
    Status,
    CompletionPercentage,
    AssignedContractor,
    ProgressStage
FROM VW_RoomTypeDistribution 
WHERE RoomType = 'Bathroom'
ORDER BY ProjectName, FullLocationPath;

-- Example 2: Get all nodes assigned to a specific stakeholder grouped by project
SELECT 
    StakeholderName,
    ProjectName,
    HierarchicalNodeName,
    NodeType,
    Status,
    CompletionPercentage,
    AssignmentType,
    ContractAmount
FROM VW_StakeholderAssignmentTree 
WHERE StakeholderName = 'ABC Construction Co.'
ORDER BY ProjectName, TreeLevel;

-- Example 3: Get progress summary by node type across projects
SELECT 
    NodeType,
    COUNT(*) as TotalNodes,
    AVG(CompletionPercentage) as AvgProgress,
    COUNT(CASE WHEN StatusCategory = 'Completed' THEN 1 END) as CompletedNodes,
    COUNT(CASE WHEN StatusCategory = 'Active' THEN 1 END) as ActiveNodes,
    COUNT(CASE WHEN StatusCategory = 'Pending' THEN 1 END) as PendingNodes
FROM VW_NodeDimensionalView
GROUP BY NodeType
ORDER BY AvgProgress DESC;

-- Example 4: Get all kitchens that are behind schedule or blocked
SELECT 
    ProjectName,
    FullLocationPath,
    RoomName,
    Status,
    CompletionPercentage,
    AssignedContractor,
    AssignmentStartDate,
    AssignmentEndDate
FROM VW_RoomTypeDistribution 
WHERE RoomType = 'Kitchen' 
AND (Status IN ('Blocked', 'On Hold') OR AssignmentEndDate < CURRENT_DATE)
ORDER BY ProjectName, FullLocationPath;

-- Example 5: Stakeholder workload analysis
SELECT 
    StakeholderName,
    StakeholderType,
    Specialization,
    COUNT(DISTINCT ProjectId) as ProjectsInvolved,
    COUNT(DISTINCT NodeId) as TotalAssignments,
    AVG(CompletionPercentage) as AvgProgress,
    SUM(ContractAmount) as TotalContractValue
FROM VW_StakeholderAssignmentTree
WHERE AssignmentActive = 1
GROUP BY StakeholderId, StakeholderName, StakeholderType, Specialization
ORDER BY TotalContractValue DESC;
*/