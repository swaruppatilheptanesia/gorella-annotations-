-- ============================================================================
-- ENHANCED VIEWS
-- ============================================================================

-- View: Node Properties Combined (Hybrid view showing both JSON and EAV properties)
CREATE VIEW VW_NodePropertiesCombined AS
SELECT 
    pn.RecCode AS NodeId,
    pn.NodeName,
    pn.CustomProperties AS JsonProperties,
    
    -- EAV Properties as JSON object
    JSON_OBJECT(
        GROUP_CONCAT(
            JSON_QUOTE(pd.PropertyName),
            CASE 
                WHEN pd.PropertyType = 'Number' THEN np.NumericValue
                WHEN pd.PropertyType = 'Currency' THEN np.NumericValue  
                WHEN pd.PropertyType = 'Date' THEN JSON_QUOTE(np.DateValue)
                WHEN pd.PropertyType = 'Boolean' THEN np.BooleanValue
                ELSE JSON_QUOTE(np.TextValue)
            END
        )
    ) AS StructuredProperties,
    
    pn.TreePath,
    pn.TreeLevel,
    root_pn.NodeName AS ProjectName,
    
    -- Tags summary
    GROUP_CONCAT(DISTINCT nt_struct.TagValue SEPARATOR ', ') AS StructuredTags,
    GROUP_CONCAT(DISTINCT nt_free.FreeFormTagValue SEPARATOR ', ') AS FreeFormTags
    
FROM ProjectNodes pn
LEFT JOIN NodeProperties np ON pn.RecCode = np.NodeId AND np.ActiveFlag = 1
LEFT JOIN PropertyDefinitions pd ON np.PropertyDefinitionId = pd.RecCode AND pd.ActiveFlag = 1
LEFT JOIN ProjectNodes root_pn ON pn.RootNodeId = root_pn.RecCode AND root_pn.IsRootNode = 1
LEFT JOIN NodeTags nt_struct ON pn.RecCode = nt_struct.NodeId AND nt_struct.TagType = 'Structured' AND nt_struct.ActiveFlag = 1
LEFT JOIN TagDefinitions td ON nt_struct.TagDefinitionId = td.RecCode
LEFT JOIN NodeTags nt_free ON pn.RecCode = nt_free.NodeId AND nt_free.TagType = 'FreeForm' AND nt_free.ActiveFlag = 1
WHERE pn.ActiveFlag = 1
GROUP BY pn.RecCode, pn.NodeName, pn.CustomProperties, pn.TreePath, pn.TreeLevel, root_pn.NodeName;

-- View: Tagged Nodes (For tag-based queries and grouping)
CREATE VIEW VW_TaggedNodes AS
SELECT 
    pn.RecCode AS NodeId,
    pn.NodeName,
    pn.TreePath,
    pn.TreeLevel,
    pn.Status,
    pn.CompletionPercentage,
    
    -- Tag information
    nt.TagType,
    tc.CategoryName AS TagCategory,
    td.TagDisplayName AS TagName,
    td.TagValue AS TagValue,
    nt.FreeFormTagValue,
    td.ColorCode AS TagColor,
    nt.TaggedDate,
    u.ShortName AS TaggedBy,
    
    -- Project context
    root_pn.NodeName AS ProjectName,
    tree_cat.CategoryName AS TreeCategory
    
FROM NodeTags nt
INNER JOIN ProjectNodes pn ON nt.NodeId = pn.RecCode AND pn.ActiveFlag = 1
LEFT JOIN TagDefinitions td ON nt.TagDefinitionId = td.RecCode AND td.ActiveFlag = 1
LEFT JOIN TagCategories tc ON td.TagCategoryId = tc.RecCode AND tc.ActiveFlag = 1
LEFT JOIN Users u ON nt.TaggedBy = u.RecCode
LEFT JOIN ProjectNodes root_pn ON pn.RootNodeId = root_pn.RecCode AND root_pn.IsRootNode = 1
LEFT JOIN TreeCategories tree_cat ON root_pn.TreeCategoryId = tree_cat.RecCode
WHERE nt.ActiveFlag = 1;

-- View: Mentioned Users Summary
CREATE VIEW VW_MentionedUsersSummary AS
SELECT 
    mu.MentionedUserId,
    u.ShortName AS MentionedUserName,
    u.Email AS MentionedUserEmail,
    
    -- Mention counts
    COUNT(*) AS TotalMentions,
    COUNT(CASE WHEN mu.MentionType = 'Comment' THEN 1 END) AS CommentMentions,
    COUNT(CASE WHEN mu.MentionType = 'Task' THEN 1 END) AS TaskMentions,
    COUNT(CASE WHEN mu.MentionType = 'Chat' THEN 1 END) AS ChatMentions,
    
    -- Notification status
    COUNT(CASE WHEN mu.NotificationSent = 1 THEN 1 END) AS NotificationsSent,
    COUNT(CASE WHEN mu.IsRead = 0 THEN 1 END) AS UnreadMentions,
    
    -- Auto-task creation
    COUNT(CASE WHEN mu.AutoTaskCreated = 1 THEN 1 END) AS AutoTasksCreated,
    
    -- Latest mention
    MAX(mu.InsertDate) AS LatestMentionDate,
    
    -- Project context
    COUNT(DISTINCT pn.RootNodeId) AS ProjectsInvolved
    
FROM MentionedUsers mu
INNER JOIN Users u ON mu.MentionedUserId = u.RecCode
LEFT JOIN NodeNotes nn ON mu.NodeNoteId = nn.RecCode
LEFT JOIN NodeTasks nt ON mu.NodeTaskId = nt.RecCode  
LEFT JOIN ChatMessages cm ON mu.ChatMessageId = cm.RecCode
LEFT JOIN Chats c ON cm.ChatId = c.RecCode
LEFT JOIN ProjectNodes pn ON COALESCE(nn.NodeId, nt.NodeId, c.NodeId) = pn.RecCode
WHERE mu.ActiveFlag = 1
GROUP BY mu.MentionedUserId, u.ShortName, u.Email;

-- View: Chat Summary
CREATE VIEW VW_ChatSummary AS
SELECT 
    c.RecCode AS ChatId,
    c.ChatTitle,
    c.ChatType,
    c.IsGroupChat,
    u.ShortName AS CreatedBy,
    
    -- Message statistics
    COUNT(cm.RecCode) AS TotalMessages,
    COUNT(CASE WHEN cm.MessageType = 'Text' THEN 1 END) AS TextMessages,
    COUNT(CASE WHEN cm.MessageType = 'Image' THEN 1 END) AS ImageMessages,
    COUNT(CASE WHEN cm.MessageType = 'File' THEN 1 END) AS FileMessages,
    
    -- Latest activity
    MAX(cm.InsertDate) AS LastMessageDate,
    
    -- Mention statistics
    COUNT(DISTINCT mu.MentionedUserId) AS UniqueUsersMentioned,
    COUNT(mu.RecCode) AS TotalMentions,
    
    -- Project/Node context
    pn.NodeName AS AssociatedNode,
    root_pn.NodeName AS ProjectName
    
FROM Chats c
LEFT JOIN ChatMessages cm ON c.RecCode = cm.ChatId AND cm.ActiveFlag = 1
LEFT JOIN MentionedUsers mu ON cm.RecCode = mu.ChatMessageId AND mu.ActiveFlag = 1
LEFT JOIN Users u ON c.CreatedBy = u.RecCode
LEFT JOIN ProjectNodes pn ON c.NodeId = pn.RecCode
LEFT JOIN ProjectNodes root_pn ON c.ProjectId = root_pn.RecCode OR pn.RootNodeId = root_pn.RecCode
WHERE c.ActiveFlag = 1
GROUP BY c.RecCode, c.ChatTitle, c.ChatType, c.IsGroupChat, u.ShortName, pn.NodeName, root_pn.NodeName;

-- Views for reporting and timeline
CREATE VIEW VW_NodeTimeline AS
SELECT 
    nul.RecCode AS LogId,
    nul.NodeId,
    pn.NodeName,
    pn.TreePath,
    pn.TreeLevel,
    root_pn.NodeName AS ProjectName,
    
    -- Update details
    nul.UpdateType,
    nul.UpdateCategory,
    nul.ChangeDescription,
    nul.UpdateReason,
    nul.UpdateSource,
    
    -- Change values
    nul.OldValue,
    nul.NewValue,
    nul.PreviousCompletionPercentage,
    nul.NewCompletionPercentage,
    nul.PreviousStatus,
    nul.NewStatus,
    
    -- User context
    u.ShortName AS UpdatedBy,
    nul.InsertDate AS UpdatedAt,
    DATE(nul.InsertDate) AS UpdateDate,
    TIME(nul.InsertDate) AS UpdateTime,
    
    -- Flags
    nul.IsMajorUpdate,
    nul.IsSystemGenerated,
    
    -- Metadata
    nul.BatchId,
    nul.UpdateMetadata
    
FROM NodeUpdateLog nul
INNER JOIN ProjectNodes pn ON nul.NodeId = pn.RecCode AND pn.ActiveFlag = 1
INNER JOIN Users u ON nul.InsertUser = u.RecCode
LEFT JOIN ProjectNodes root_pn ON pn.RootNodeId = root_pn.RecCode AND root_pn.IsRootNode = 1
WHERE nul.ActiveFlag = 1
ORDER BY nul.InsertDate DESC;

-- Daily progress view
CREATE VIEW VW_DailyNodeProgress AS
SELECT 
    nus.NodeId,
    pn.NodeName,
    root_pn.NodeName AS ProjectName,
    nus.SummaryDate,
    
    -- Progress metrics
    nus.StartOfDayProgress,
    nus.EndOfDayProgress,
    nus.ProgressDelta,
    
    -- Activity metrics
    nus.TotalUpdates,
    nus.StatusChanges,
    nus.ProgressUpdates,
    nus.ActiveHours,
    nus.UniqueUpdaters,
    
    -- Status tracking
    nus.StartOfDayStatus,
    nus.EndOfDayStatus,
    nus.StatusChanged,
    
    -- Milestones
    nus.MilestonesReached,
    nus.CriticalUpdates
    
FROM NodeUpdateSummary nus
INNER JOIN ProjectNodes pn ON nus.NodeId = pn.RecCode AND pn.ActiveFlag = 1
LEFT JOIN ProjectNodes root_pn ON pn.RootNodeId = root_pn.RecCode AND root_pn.IsRootNode = 1
WHERE nus.ActiveFlag = 1
ORDER BY nus.SummaryDate DESC, nus.ProgressDelta DESC;