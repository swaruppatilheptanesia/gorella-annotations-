-- ============================================================================
-- SALES/EXHIBITION MODULE - GOREALLA DEVELOPER PLATFORM
-- Multi-Company Architecture: Separate Database per Company
-- UTF8MB4 compatible for multilingual support
-- ============================================================================

-- ============================================================================
-- SECTION 1: EVENTS & EXHIBITIONS MANAGEMENT
-- ============================================================================

-- Events/Exhibitions Master Table (Independent of ProjectNodes)
CREATE TABLE Events (
    RecCode VARCHAR(36) PRIMARY KEY,
    EventName VARCHAR(200) NOT NULL,
    EventDescription TEXT,
    EventType VARCHAR(50) DEFAULT 'Exhibition', -- Exhibition, Trade Show, Conference, Fair
    
    -- Optional link to existing projects
    LinkedProjectId VARCHAR(36), -- Optional reference to ProjectNodes
    
    -- Event Details
    EventLocation VARCHAR(500),
    VenueDetails TEXT,
    StartDate DATE NOT NULL,
    EndDate DATE NOT NULL,
    TimeZone VARCHAR(50) DEFAULT 'Asia/Kolkata',
    
    -- Event Configuration
    EventStatus VARCHAR(50) DEFAULT 'Planning', -- Planning, Ongoing, Completed, Cancelled
    EventManager VARCHAR(36), -- User who manages this event
    
    -- Checklist Configuration
    HasChecklist BIT DEFAULT 1,
    ChecklistTemplateId VARCHAR(36), -- Reference to template used
    AllowChecklistModification BIT DEFAULT 1, -- Can Head modify after event starts
    
    -- Event Metadata
    BoothNumber VARCHAR(50),
    ExpectedFootfall INT,
    TargetLeads INT,
    EventBudget DECIMAL(15,2),
    EventTags JSON, -- Additional categorization
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (LinkedProjectId) REFERENCES ProjectNodes(RecCode),
    FOREIGN KEY (EventManager) REFERENCES Users(RecCode),
    
    INDEX idx_event_status (EventStatus, ActiveFlag),
    INDEX idx_event_dates (StartDate, EndDate),
    INDEX idx_event_manager (EventManager, EventStatus),
    INDEX idx_linked_project (LinkedProjectId, ActiveFlag),
    INDEX idx_event_type (EventType, EventStatus)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- External People (Non-Users who need app access for sales)
CREATE TABLE ExternalPeople (
    RecCode VARCHAR(36) PRIMARY KEY,
    Email VARCHAR(100) NOT NULL UNIQUE,
    Mobile VARCHAR(20) NOT NULL UNIQUE,
    Password VARCHAR(255) NOT NULL, -- Encrypted password
    
    -- Personal Details
    FullName VARCHAR(150) NOT NULL,
    ShortName VARCHAR(50),
    CompanyName VARCHAR(200), -- Their company (consultant, contractor, etc.)
    Designation VARCHAR(100),
    ProfilePicture VARCHAR(500),
    
    -- Contact Details
    AlternateEmail VARCHAR(100),
    AlternateMobile VARCHAR(20),
    Address TEXT,
    City VARCHAR(100),
    State VARCHAR(100),
    Country VARCHAR(100) DEFAULT 'India',
    
    -- Authentication
    IsEmailVerified BIT DEFAULT 0,
    IsMobileVerified BIT DEFAULT 0,
    Otp VARCHAR(10),
    OtpExpiry TIMESTAMP NULL,
    LastLoginDate TIMESTAMP NULL,
    LoginAttempts INT DEFAULT 0,
    IsAccountLocked BIT DEFAULT 0,
    AccountLockedUntil TIMESTAMP NULL,
    
    -- Status
    PersonStatus VARCHAR(20) DEFAULT 'Active', -- Active, Suspended, Inactive
    Timezone VARCHAR(50) DEFAULT 'Asia/Kolkata',
    Language VARCHAR(10) DEFAULT 'en',
    
    -- Preferences
    UserPreferences JSON, -- UI preferences, notification settings
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_email (Email),
    INDEX idx_mobile (Mobile),
    INDEX idx_person_status (PersonStatus, ActiveFlag),
    INDEX idx_otp_expiry (OtpExpiry),
    INDEX idx_last_login (LastLoginDate DESC),
    INDEX idx_company_name (CompanyName)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Event Teams (Mix of internal Users and ExternalPeople)
CREATE TABLE EventTeams (
    RecCode VARCHAR(36) PRIMARY KEY,
    EventId VARCHAR(36) NOT NULL,
    
    -- Team Member (Either User or ExternalPerson)
    MemberType VARCHAR(20) NOT NULL, -- User, ExternalPerson
    UserId VARCHAR(36), -- If MemberType = User
    ExternalPersonId VARCHAR(36), -- If MemberType = ExternalPerson
    
    -- Role in this event
    EventRole VARCHAR(50) NOT NULL, -- SalesRep, Supervisor, Head
    
    -- Assignment Details
    AssignmentDate DATE NOT NULL,
    RemovedDate DATE,
    IsActive BIT DEFAULT 1,
    AssignmentNotes TEXT,
    
    -- Performance Targets
    TargetLeads INT,
    TargetQuality VARCHAR(20), -- Hot, Warm leads expected
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (EventId) REFERENCES Events(RecCode),
    FOREIGN KEY (UserId) REFERENCES Users(RecCode),
    FOREIGN KEY (ExternalPersonId) REFERENCES ExternalPeople(RecCode),
    
    -- Ensure either UserId or ExternalPersonId is provided, not both
    CONSTRAINT chk_member_type_consistency CHECK (
        (MemberType = 'User' AND UserId IS NOT NULL AND ExternalPersonId IS NULL) OR
        (MemberType = 'ExternalPerson' AND ExternalPersonId IS NOT NULL AND UserId IS NULL)
    ),
    
    -- One person can have only one active role per event
    UNIQUE KEY uk_event_user_active (EventId, UserId, IsActive),
    UNIQUE KEY uk_event_external_active (EventId, ExternalPersonId, IsActive),
    
    INDEX idx_event_teams (EventId, IsActive, ActiveFlag),
    INDEX idx_user_events (UserId, IsActive),
    INDEX idx_external_events (ExternalPersonId, IsActive),
    INDEX idx_event_role (EventId, EventRole, IsActive),
    INDEX idx_member_type (MemberType, IsActive)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================================
-- SECTION 2: CHECKLIST MANAGEMENT
-- ============================================================================

-- Checklist Templates (Reusable question sets)
CREATE TABLE ChecklistTemplates (
    RecCode VARCHAR(36) PRIMARY KEY,
    TemplateName VARCHAR(150) NOT NULL,
    TemplateDescription TEXT,
    
    -- Template Configuration
    Industry VARCHAR(100), -- Real Estate, Technology, Healthcare, etc.
    EventTypeTarget VARCHAR(50), -- Which event types this suits
    IsSystemTemplate BIT DEFAULT 0, -- System vs User created
    
    -- Template Metadata
    UsageCount INT DEFAULT 0, -- How many times used
    AverageCompletionTime INT, -- Minutes
    TemplateVersion INT DEFAULT 1,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    UNIQUE KEY uk_template_name (TemplateName, ActiveFlag),
    INDEX idx_industry (Industry, ActiveFlag),
    INDEX idx_system_templates (IsSystemTemplate, ActiveFlag),
    INDEX idx_usage_count (UsageCount DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Checklist Questions (Both for templates and event-specific)
CREATE TABLE ChecklistQuestions (
    RecCode VARCHAR(36) PRIMARY KEY,
    
    -- Belongs to either Template or Event
    SourceType VARCHAR(20) NOT NULL, -- Template, Event
    ChecklistTemplateId VARCHAR(36),
    EventId VARCHAR(36),
    
    -- Question Details
    QuestionText TEXT NOT NULL,
    QuestionType VARCHAR(20) NOT NULL, -- Text, Number, Date, SingleChoice, MultipleChoice
    IsRequired BIT DEFAULT 0,
    DisplayOrder INT DEFAULT 0,
    
    -- For Choice-based questions
    ChoiceOptions JSON, -- Array of options for Single/Multi choice
    
    -- Validation Rules
    ValidationRules JSON, -- {min, max, regex, maxLength, etc.}
    HelpText TEXT,
    PlaceholderText VARCHAR(200),
    
    -- Scoring/Weighting for AI analysis
    QuestionWeight DECIMAL(5,2) DEFAULT 1.00, -- Importance in lead scoring
    ScoringRules JSON, -- Rules for how answers affect lead temperature
    
    -- Question Metadata
    QuestionCategory VARCHAR(50), -- Budget, Timeline, DecisionMaker, Pain Points
    IsAIAnalyzed BIT DEFAULT 1, -- Should this feed into AI analysis
    
    -- Version tracking (for event checklists)
    QuestionVersion INT DEFAULT 1,
    ModifiedAfterEventStart BIT DEFAULT 0,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (ChecklistTemplateId) REFERENCES ChecklistTemplates(RecCode),
    FOREIGN KEY (EventId) REFERENCES Events(RecCode),
    
    CONSTRAINT chk_source_type_consistency CHECK (
        (SourceType = 'Template' AND ChecklistTemplateId IS NOT NULL AND EventId IS NULL) OR
        (SourceType = 'Event' AND EventId IS NOT NULL AND ChecklistTemplateId IS NULL)
    ),
    
    INDEX idx_template_questions (ChecklistTemplateId, DisplayOrder, ActiveFlag),
    INDEX idx_event_questions (EventId, DisplayOrder, ActiveFlag),
    INDEX idx_question_type (QuestionType, ActiveFlag),
    INDEX idx_required_questions (IsRequired, DisplayOrder),
    INDEX idx_ai_analyzed (IsAIAnalyzed, QuestionWeight DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================================
-- SECTION 3: LEADS MANAGEMENT
-- ============================================================================

-- Leads Master (Deduplicated across events)
CREATE TABLE Leads (
    RecCode VARCHAR(36) PRIMARY KEY,
    
    -- Contact Information (from OCR or manual entry)
    FullName VARCHAR(150),
    Email VARCHAR(100),
    Mobile VARCHAR(20),
    AlternateMobile VARCHAR(20),
    
    -- Professional Details
    CompanyName VARCHAR(200),
    Designation VARCHAR(100),
    Department VARCHAR(100),
    Industry VARCHAR(100),
    
    -- Additional Contact Info
    LinkedInProfile VARCHAR(500),
    Website VARCHAR(500),
    
    -- Address
    Address TEXT,
    City VARCHAR(100),
    State VARCHAR(100),
    Country VARCHAR(100) DEFAULT 'India',
    
    -- Data Source
    OriginalSource VARCHAR(50) DEFAULT 'Manual', -- Manual, OCR, Import
    FirstCapturedEventId VARCHAR(36), -- First event where lead was captured
    
    -- Lead Metadata
    LeadTags JSON,
    LeadNotes TEXT, -- General notes about this lead across all events
    
    -- Deduplication fields
    EmailHash VARCHAR(64), -- SHA256 of lowercase email for matching
    MobileHash VARCHAR(64), -- SHA256 of mobile for matching
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (FirstCapturedEventId) REFERENCES Events(RecCode),
    
    UNIQUE KEY uk_lead_email (Email),
    UNIQUE KEY uk_lead_mobile (Mobile),
    INDEX idx_lead_company (CompanyName),
    INDEX idx_lead_name (FullName),
    INDEX idx_email_hash (EmailHash),
    INDEX idx_mobile_hash (MobileHash),
    INDEX idx_first_captured (FirstCapturedEventId),
    FULLTEXT KEY ft_lead_search (FullName, CompanyName, Email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Event Leads (Junction - Same lead can appear in multiple events)
CREATE TABLE EventLeads (
    RecCode VARCHAR(36) PRIMARY KEY,
    EventId VARCHAR(36) NOT NULL,
    LeadId VARCHAR(36) NOT NULL,
    
    -- Lead Temperature (Both categorical and numeric)
    TemperatureCategory VARCHAR(20) DEFAULT 'Cold', -- Hot, Warm, Cold
    TemperatureScore DECIMAL(5,2) DEFAULT 0.00, -- 0-100 numeric score
    
    -- Event-specific lead status
    LeadStatus VARCHAR(50) DEFAULT 'New', -- New, InProgress, FollowUp, Qualified, Converted, Lost
    LeadPriority VARCHAR(20) DEFAULT 'Medium', -- High, Medium, Low
    
    -- Assignment
    AssignedTeamMemberId VARCHAR(36), -- EventTeams.RecCode
    AssignmentDate TIMESTAMP NULL,
    
    -- Interaction Summary
    FirstInteractionDate TIMESTAMP NULL,
    LastInteractionDate TIMESTAMP NULL,
    TotalInteractions INT DEFAULT 0,
    TotalDuration INT DEFAULT 0, -- Total seconds across all interactions
    
    -- Checklist Completion
    ChecklistCompletionPercentage DECIMAL(5,2) DEFAULT 0.00,
    MandatoryQuestionsAnswered INT DEFAULT 0,
    TotalQuestionsAnswered INT DEFAULT 0,
    
    -- AI Analysis Status
    LastAnalyzedDate TIMESTAMP NULL,
    AnalysisVersion INT DEFAULT 0,
    RequiresReanalysis BIT DEFAULT 0,
    
    -- Follow-up tracking
    NextFollowUpDate DATE,
    FollowUpNotes TEXT,
    
    -- Event-specific notes
    EventSpecificNotes TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (EventId) REFERENCES Events(RecCode),
    FOREIGN KEY (LeadId) REFERENCES Leads(RecCode),
    FOREIGN KEY (AssignedTeamMemberId) REFERENCES EventTeams(RecCode),
    
    UNIQUE KEY uk_event_lead (EventId, LeadId),
    INDEX idx_event_leads (EventId, LeadStatus, ActiveFlag),
    INDEX idx_lead_events (LeadId, EventId),
    INDEX idx_temperature_category (TemperatureCategory, TemperatureScore DESC),
    INDEX idx_lead_status (LeadStatus, LeadPriority),
    INDEX idx_assigned_member (AssignedTeamMemberId, LeadStatus),
    INDEX idx_reanalysis_required (RequiresReanalysis, LastAnalyzedDate),
    INDEX idx_follow_up (NextFollowUpDate, LeadStatus)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================================
-- SECTION 4: INTERACTIONS & CONVERSATIONS
-- ============================================================================

-- Lead Interactions (Each conversation session with a lead)
CREATE TABLE LeadInteractions (
    RecCode VARCHAR(36) PRIMARY KEY,
    EventLeadId VARCHAR(36) NOT NULL, -- Reference to EventLeads
    
    -- Interaction Details
    InteractionType VARCHAR(50) DEFAULT 'ChatSession', -- ChatSession, FollowUp, PhoneCall
    InteractionStatus VARCHAR(20) DEFAULT 'Active', -- Active, Completed, Abandoned
    
    -- Team Member conducting interaction
    TeamMemberType VARCHAR(20) NOT NULL, -- User, ExternalPerson
    UserId VARCHAR(36),
    ExternalPersonId VARCHAR(36),
    
    -- Timing
    StartTime TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    EndTime TIMESTAMP NULL,
    Duration INT, -- Seconds
    
    -- Interaction Summary
    MessageCount INT DEFAULT 0,
    QuestionsAsked INT DEFAULT 0,
    QuestionsAnswered INT DEFAULT 0,
    MediaUploaded INT DEFAULT 0,
    AudioNotesCount INT DEFAULT 0,
    
    -- Quality Metrics
    CompletionQuality VARCHAR(20), -- Excellent, Good, Fair, Poor
    MissedMandatoryQuestions INT DEFAULT 0,
    
    -- Interaction Context
    InteractionLocation VARCHAR(200), -- Booth location, virtual, etc.
    SummaryHistory JSON,

    DeviceType VARCHAR(50), -- Mobile, Tablet, Desktop
    InteractionNotes TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (EventLeadId) REFERENCES EventLeads(RecCode),
    FOREIGN KEY (UserId) REFERENCES Users(RecCode),
    FOREIGN KEY (ExternalPersonId) REFERENCES ExternalPeople(RecCode),
    
    CONSTRAINT chk_team_member_type CHECK (
        (TeamMemberType = 'User' AND UserId IS NOT NULL AND ExternalPersonId IS NULL) OR
        (TeamMemberType = 'ExternalPerson' AND ExternalPersonId IS NOT NULL AND UserId IS NULL)
    ),
    
    INDEX idx_event_lead_interactions (EventLeadId, StartTime DESC),
    INDEX idx_interaction_status (InteractionStatus, StartTime DESC),
    INDEX idx_user_interactions (UserId, StartTime DESC),
    INDEX idx_external_interactions (ExternalPersonId, StartTime DESC),
    INDEX idx_interaction_duration (Duration DESC),
    INDEX idx_completion_quality (CompletionQuality, StartTime DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Lead Messages (Message-by-message chat storage)
CREATE TABLE LeadMessages (
    RecCode VARCHAR(36) PRIMARY KEY,
    InteractionId VARCHAR(36) NOT NULL,
    
    -- Message Details
    MessageType VARCHAR(20) NOT NULL, -- Text, Audio, Image, System
    MessageContent TEXT, -- Text content or transcription
    
    -- Sender Information
    SenderType VARCHAR(20) NOT NULL, -- TeamMember, ChatBot, System
    SenderId VARCHAR(36), -- User or ExternalPerson RecCode
    
    -- Media Reference (if applicable)
    MediaType VARCHAR(20), -- Audio, Image, Video
    MediaPath VARCHAR(500),
    MediaSize BIGINT,
    MediaDuration INT, -- For audio/video in seconds
    MediaThumbnailPath VARCHAR(500),
    
    -- Message Metadata
    MessageTimestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    MessageMetadata varchar(255),
    IsEdited BIT DEFAULT 0,
    EditedTimestamp TIMESTAMP NULL,
    IsDeleted BIT DEFAULT 0,
    DeletedTimestamp TIMESTAMP NULL,
    
    -- Threading (for replies)
    ParentMessageId VARCHAR(36),
    
    -- AI Processing
    IsProcessedByAI BIT DEFAULT 0,
    AISentimentScore DECIMAL(5,2), -- -1 to +1
    AIExtractedKeywords JSON,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (InteractionId) REFERENCES LeadInteractions(RecCode),
    FOREIGN KEY (ParentMessageId) REFERENCES LeadMessages(RecCode),
    
    INDEX idx_interaction_messages (InteractionId, MessageTimestamp ASC),
    INDEX idx_message_type (MessageType, MessageTimestamp DESC),
    INDEX idx_sender (SenderType, SenderId, MessageTimestamp DESC),
    INDEX idx_parent_message (ParentMessageId, MessageTimestamp ASC),
    INDEX idx_ai_processed (IsProcessedByAI, MessageTimestamp DESC),
    FULLTEXT KEY ft_message_content (MessageContent)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Lead Responses (Structured answers to checklist questions)
CREATE TABLE LeadResponses (
    RecCode VARCHAR(36) PRIMARY KEY,
    EventLeadId VARCHAR(36) NOT NULL,
    InteractionId VARCHAR(36) NOT NULL,
    QuestionId VARCHAR(36) NOT NULL, -- ChecklistQuestions.RecCode
    
    -- Response Values (use appropriate field based on question type)
    TextResponse TEXT,
    NumericResponse DECIMAL(15,4),
    DateResponse DATE,
    SingleChoiceResponse VARCHAR(200),
    MultipleChoiceResponse JSON, -- Array of selected choices
    
    -- Response Metadata
    ResponseType VARCHAR(20) NOT NULL, -- Text, Number, Date, SingleChoice, MultipleChoice
    ResponseTimestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ResponseDuration INT, -- Seconds taken to answer
    
    -- Data Source
    ResponseSource VARCHAR(20) DEFAULT 'Manual', -- Manual, Voice, OCR
    IsEdited BIT DEFAULT 0,
    EditHistory JSON, -- Array of previous values with timestamps
    
    -- Confidence & Quality
    ConfidenceScore DECIMAL(5,2), -- For OCR/AI extracted responses
    ResponseQuality VARCHAR(20), -- Complete, Partial, Unclear
    
    -- AI Scoring
    ContributionToScore DECIMAL(5,2), -- How much this response affects lead temperature
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (EventLeadId) REFERENCES EventLeads(RecCode),
    FOREIGN KEY (InteractionId) REFERENCES LeadInteractions(RecCode),
    FOREIGN KEY (QuestionId) REFERENCES ChecklistQuestions(RecCode),
    
    UNIQUE KEY uk_interaction_question (InteractionId, QuestionId),
    INDEX idx_event_lead_responses (EventLeadId, ResponseTimestamp DESC),
    INDEX idx_question_responses (QuestionId, ResponseType),
    INDEX idx_response_quality (ResponseQuality, ConfidenceScore DESC),
    INDEX idx_response_source (ResponseSource, ResponseTimestamp DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================================
-- SECTION 5: MEDIA & NOTES
-- ============================================================================

-- Lead Media (Contact cards, photos, documents)
CREATE TABLE LeadMedia (
    RecCode VARCHAR(36) PRIMARY KEY,
    EventLeadId VARCHAR(36) NOT NULL,
    InteractionId VARCHAR(36), -- Can be NULL if uploaded outside interaction
    
    -- Media Details
    MediaType VARCHAR(20) NOT NULL, -- ContactCard, Photo, Document, Audio, Video
    MediaCategory VARCHAR(50) DEFAULT 'General', -- ContactCard, BusinessCard, Product, Meeting, Other
    FileName VARCHAR(255) NOT NULL,
    OriginalFileName VARCHAR(255),
    FilePath VARCHAR(500),
    FileSize BIGINT,
    MimeType VARCHAR(100),
    
    -- Thumbnail
    ThumbnailPath VARCHAR(500),
    
    -- Media Metadata
    UploadedTimestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    MediaDuration INT, -- For audio/video in seconds
    MediaDimensions VARCHAR(50), -- For images: "1920x1080"
    MediaMetadata JSON, -- EXIF, GPS, etc.
    
    -- OCR Processing (for contact cards)
    IsOCRProcessed BIT DEFAULT 0,
    OCRProcessedDate TIMESTAMP NULL,
    OCRStatus VARCHAR(20), -- Pending, Processing, Completed, Failed
    OCRConfidence DECIMAL(5,2),
    OCRExtractedData JSON, -- Structured data extracted
    OCRRawText TEXT,
    
    -- Manual Override
    IsManuallyVerified BIT DEFAULT 0,
    ManualVerificationDate TIMESTAMP NULL,
    ManualOverrideData JSON, -- Manual corrections to OCR data
    
    -- Caption & Notes
    Caption TEXT,
    MediaNotes TEXT,
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (EventLeadId) REFERENCES EventLeads(RecCode),
    FOREIGN KEY (InteractionId) REFERENCES LeadInteractions(RecCode),
    
    INDEX idx_event_lead_media (EventLeadId, MediaType, UploadedTimestamp DESC),
    INDEX idx_interaction_media (InteractionId, MediaType),
    INDEX idx_media_category (MediaCategory, MediaType),
    INDEX idx_ocr_status (IsOCRProcessed, OCRStatus),
    INDEX idx_media_type (MediaType, UploadedTimestamp DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Lead Notes (Audio/Text notes with perception, gut feelings)
CREATE TABLE LeadNotes (
    RecCode VARCHAR(36) PRIMARY KEY,
    EventLeadId VARCHAR(36) NOT NULL,
    InteractionId VARCHAR(36), -- Can be NULL if added outside interaction
    
    -- Note Details
    NoteType VARCHAR(20) NOT NULL, -- Audio, Text
    NoteCategory VARCHAR(50) DEFAULT 'General', -- Perception, GutFeeling, FollowUp, Technical, Budget
    
    -- Text Note
    NoteText TEXT,
    
    -- Audio Note
    AudioPath VARCHAR(500),
    AudioDuration INT, -- Seconds
    AudioTranscription TEXT, -- AI transcribed text
    TranscriptionConfidence DECIMAL(5,2),
    
    -- Note Metadata
    NoteTimestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    IsPrivate BIT DEFAULT 0, -- Visible only to creator
    IsImportant BIT DEFAULT 0,
    
    -- AI Analysis of Note
    IsAnalyzedByAI BIT DEFAULT 0,
    AISentimentScore DECIMAL(5,2), -- -1 to +1 (negative to positive sentiment)
    AIKeyInsights JSON, -- Key points extracted by AI
    AIBuyingSignals JSON, -- Detected buying signals
    AIPainPoints JSON, -- Detected pain points
    AIContributionToScore DECIMAL(5,2), -- Impact on lead temperature
    
    -- Tags
    NoteTags JSON, -- User-defined tags
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (EventLeadId) REFERENCES EventLeads(RecCode),
    FOREIGN KEY (InteractionId) REFERENCES LeadInteractions(RecCode),
    
    INDEX idx_event_lead_notes (EventLeadId, NoteTimestamp DESC),
    INDEX idx_interaction_notes (InteractionId, NoteTimestamp DESC),
    INDEX idx_note_type (NoteType, NoteCategory),
    INDEX idx_important_notes (IsImportant, NoteTimestamp DESC),
    INDEX idx_ai_analyzed (IsAnalyzedByAI, AISentimentScore DESC),
    FULLTEXT KEY ft_note_text (NoteText, AudioTranscription)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================================
-- SECTION 6: AI ANALYSIS & TRACKING
-- ============================================================================

-- Lead Analysis (Versioned AI temperature analysis)
CREATE TABLE LeadAnalysis (
    RecCode VARCHAR(36) PRIMARY KEY,
    EventLeadId VARCHAR(36) NOT NULL,
    
    -- Analysis Version
    AnalysisVersion INT NOT NULL,
    AnalysisTimestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Temperature Results
    PreviousTemperatureCategory VARCHAR(20),
    CurrentTemperatureCategory VARCHAR(20) NOT NULL, -- Hot, Warm, Cold
    PreviousTemperatureScore DECIMAL(5,2),
    CurrentTemperatureScore DECIMAL(5,2) NOT NULL, -- 0-100
    
    -- Score Breakdown
    ChecklistScore DECIMAL(5,2), -- Score from checklist responses
    ConversationScore DECIMAL(5,2), -- Score from chat analysis
    NotesScore DECIMAL(5,2), -- Score from perception notes
    BehavioralScore DECIMAL(5,2), -- Score from interaction patterns
    
    -- Weighted Final Score
    WeightedScore DECIMAL(5,2), -- Final calculated score
    
    -- AI Insights
    AIConfidenceLevel DECIMAL(5,2), -- How confident is the AI (0-100)
    KeyPositiveSignals JSON, -- Array of positive indicators
    KeyNegativeSignals JSON, -- Array of negative indicators
    BuyingIntent VARCHAR(20), -- High, Medium, Low, None
    DecisionMakerLikelihood VARCHAR(20), -- Confirmed, Likely, Unlikely, Unknown
    
    -- Recommendations
    AIRecommendedActions JSON, -- Suggested next steps
    PredictedConversionProbability DECIMAL(5,2), -- 0-100
    EstimatedDealValue DECIMAL(15,2),
    EstimatedClosingTimeline VARCHAR(50), -- Immediate, 1-3 months, 3-6 months, 6+ months
    
    -- Trigger Information
    TriggeredBy VARCHAR(50), -- Manual, AutoNewData, Scheduled
    TriggerDetails JSON, -- What data triggered this analysis
    
    -- Processing Info
    ProcessingDuration INT, -- Milliseconds
    AIModelVersion VARCHAR(50),
    DataPointsAnalyzed INT, -- How many data points were considered
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (EventLeadId) REFERENCES EventLeads(RecCode),
    
    UNIQUE KEY uk_event_lead_version (EventLeadId, AnalysisVersion),
    INDEX idx_event_lead_analysis (EventLeadId, AnalysisTimestamp DESC),
    INDEX idx_temperature_scores (CurrentTemperatureScore DESC, CurrentTemperatureCategory),
    INDEX idx_buying_intent (BuyingIntent, PredictedConversionProbability DESC),
    INDEX idx_analysis_timestamp (AnalysisTimestamp DESC),
    INDEX idx_confidence_level (AIConfidenceLevel DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Analysis History (Tracking temperature changes over time)
CREATE TABLE AnalysisHistory (
    RecCode VARCHAR(36) PRIMARY KEY,
    EventLeadId VARCHAR(36) NOT NULL,
    AnalysisId VARCHAR(36) NOT NULL, -- Reference to LeadAnalysis
    
    -- Change Details
    ChangeType VARCHAR(50), -- TemperatureIncrease, TemperatureDecrease, CategoryChange, FirstAnalysis
    ChangeTimestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Before/After
    OldTemperatureCategory VARCHAR(20),
    NewTemperatureCategory VARCHAR(20),
    OldScore DECIMAL(5,2),
    NewScore DECIMAL(5,2),
    ScoreDelta DECIMAL(5,2), -- Change in score
    
    -- Change Reason
    ChangeReason TEXT,
    TriggeringDataType VARCHAR(50), -- NewResponse, NewNote, NewInteraction, Manual
    TriggeringDataId VARCHAR(36), -- RecCode of the triggering record
    
    -- Impact Analysis
    ImpactLevel VARCHAR(20), -- Major, Moderate, Minor
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (EventLeadId) REFERENCES EventLeads(RecCode),
    FOREIGN KEY (AnalysisId) REFERENCES LeadAnalysis(RecCode),
    
    INDEX idx_event_lead_history (EventLeadId, ChangeTimestamp DESC),
    INDEX idx_change_type (ChangeType, ChangeTimestamp DESC),
    INDEX idx_score_changes (ScoreDelta DESC),
    INDEX idx_impact_level (ImpactLevel, ChangeTimestamp DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Lead Activity Log (Detailed activity tracking)
CREATE TABLE LeadActivityLog (
    RecCode VARCHAR(36) PRIMARY KEY,
    EventLeadId VARCHAR(36) NOT NULL,
    
    -- Activity Details
    ActivityType VARCHAR(50) NOT NULL, -- Created, Updated, Viewed, InteractionStarted, InteractionEnded, NoteAdded, MediaUploaded, etc.
    ActivityCategory VARCHAR(50), -- DataEntry, Analysis, Communication, FollowUp
    ActivityTimestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Actor Information
    ActorType VARCHAR(20) NOT NULL, -- User, ExternalPerson, System, AI
    ActorId VARCHAR(36),
    
    -- Activity Details
    ActivityDescription TEXT,
    RelatedEntityType VARCHAR(50), -- Interaction, Message, Note, Media, Response
    RelatedEntityId VARCHAR(36),
    
    -- Activity Metadata
    ActivityMetadata JSON, -- Additional context
    ActivityDuration INT, -- Seconds (if applicable)
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (EventLeadId) REFERENCES EventLeads(RecCode),
    
    INDEX idx_event_lead_activity (EventLeadId, ActivityTimestamp DESC),
    INDEX idx_activity_type (ActivityType, ActivityTimestamp DESC),
    INDEX idx_actor (ActorType, ActorId, ActivityTimestamp DESC),
    INDEX idx_related_entity (RelatedEntityType, RelatedEntityId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================================
-- SECTION 7: PERFORMANCE TRACKING
-- ============================================================================

-- Team Member Performance (Aggregated metrics per event)
CREATE TABLE TeamMemberPerformance (
    RecCode VARCHAR(36) PRIMARY KEY,
    EventId VARCHAR(36) NOT NULL,
    EventTeamId VARCHAR(36) NOT NULL, -- Reference to EventTeams
    
    -- Performance Period
    PeriodType VARCHAR(20) NOT NULL, -- Daily, Weekly, EventTotal
    PeriodStartDate DATE NOT NULL,
    PeriodEndDate DATE NOT NULL,
    
    -- Lead Metrics
    TotalLeadsAssigned INT DEFAULT 0,
    TotalLeadsContacted INT DEFAULT 0,
    HotLeads INT DEFAULT 0,
    WarmLeads INT DEFAULT 0,
    ColdLeads INT DEFAULT 0,
    QualifiedLeads INT DEFAULT 0,
    ConvertedLeads INT DEFAULT 0,
    
    -- Conversion Rates
    ContactRate DECIMAL(5,2), -- % of assigned leads contacted
    HotLeadRate DECIMAL(5,2), -- % of contacted leads that are hot
    QualificationRate DECIMAL(5,2), -- % of leads qualified
    ConversionRate DECIMAL(5,2), -- % of leads converted
    
    -- Interaction Metrics
    TotalInteractions INT DEFAULT 0,
    AverageInteractionDuration INT, -- Seconds
    TotalInteractionTime INT, -- Total seconds
    CompletedInteractions INT DEFAULT 0,
    AbandonedInteractions INT DEFAULT 0,
    
    -- Checklist Metrics
    AverageChecklistCompletion DECIMAL(5,2), -- %
    MandatoryQuestionsMissed INT DEFAULT 0,
    AverageQuestionsAnswered DECIMAL(5,2),
    
    -- Quality Metrics
    AverageLeadQualityScore DECIMAL(5,2), -- Average temperature score of leads
    HighQualityInteractions INT DEFAULT 0, -- Interactions rated Excellent/Good
    MediaUploadCount INT DEFAULT 0,
    NotesCreatedCount INT DEFAULT 0,
    
    -- Time Metrics
    AverageTimeToFirstContact INT, -- Minutes from lead assignment to first interaction
    AverageTimeToComplete INT, -- Minutes from start to completion of interaction
    ActiveHoursLogged DECIMAL(8,2), -- Hours
    
    -- Ranking
    RankInEvent INT, -- Rank among team members
    PerformanceRating VARCHAR(20), -- Excellent, Good, Average, NeedsImprovement
    
    -- Targets vs Actuals
    TargetLeads INT,
    LeadsVariance INT, -- Actual - Target
    TargetQualityScore DECIMAL(5,2),
    QualityScoreVariance DECIMAL(5,2),
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (EventId) REFERENCES Events(RecCode),
    FOREIGN KEY (EventTeamId) REFERENCES EventTeams(RecCode),
    
    UNIQUE KEY uk_team_period (EventTeamId, PeriodType, PeriodStartDate),
    INDEX idx_event_performance (EventId, PeriodType, PeriodStartDate),
    INDEX idx_performance_rating (PerformanceRating, ConversionRate DESC),
    INDEX idx_conversion_metrics (ConversionRate DESC, HotLeadRate DESC),
    INDEX idx_quality_metrics (AverageLeadQualityScore DESC),
    INDEX idx_period_type (PeriodType, PeriodStartDate DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Interaction Metrics (Detailed metrics per interaction)
CREATE TABLE InteractionMetrics (
    RecCode VARCHAR(36) PRIMARY KEY,
    InteractionId VARCHAR(36) NOT NULL,
    EventLeadId VARCHAR(36) NOT NULL,
    
    -- Time Tracking
    StartTimestamp TIMESTAMP NOT NULL,
    EndTimestamp TIMESTAMP,
    TotalDuration INT, -- Seconds from chat start to completion
    ActiveDuration INT, -- Seconds of actual activity (excluding idle time)
    IdleDuration INT, -- Seconds of idle time
    
    -- Message Metrics
    TotalMessages INT DEFAULT 0,
    TeamMemberMessages INT DEFAULT 0,
    ChatBotMessages INT DEFAULT 0,
    AverageResponseTime INT, -- Seconds between messages
    
    -- Question Metrics
    TotalQuestionsInChecklist INT DEFAULT 0,
    QuestionsAnswered INT DEFAULT 0,
    MandatoryQuestionsAsked INT DEFAULT 0,
    MandatoryQuestionsMissed INT DEFAULT 0,
    OptionalQuestionsAsked INT DEFAULT 0,
    CompletionPercentage DECIMAL(5,2),
    
    -- Media & Notes
    PhotosUploaded INT DEFAULT 0,
    AudioNotesRecorded INT DEFAULT 0,
    TextNotesCreated INT DEFAULT 0,
    ContactCardsScanned INT DEFAULT 0,
    
    -- Quality Assessment
    InteractionQuality VARCHAR(20), -- Excellent, Good, Fair, Poor
    QualityScore DECIMAL(5,2), -- 0-100
    DataCompletenessScore DECIMAL(5,2), -- How complete is the data captured
    
    -- Efficiency Metrics
    TimeToFirstQuestion INT, -- Seconds from start to first question asked
    AverageTimePerQuestion INT, -- Seconds per question
    QuestionAnswerRatio DECIMAL(5,2), -- Ratio of answered to asked
    
    -- Behavioral Metrics
    InteractionPauses INT DEFAULT 0, -- Number of times conversation paused
    LongestPauseDuration INT, -- Seconds
    DeviceSwitches INT DEFAULT 0, -- If team member switched devices
    
    -- Default Fields
    InsertUser VARCHAR(36) NOT NULL,
    InsertDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    DeviceId VARCHAR(100),
    IpAddress VARCHAR(50),
    ActiveFlag BIT DEFAULT 1,
    UpdateUser VARCHAR(36),
    UpdateDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (InteractionId) REFERENCES LeadInteractions(RecCode),
    FOREIGN KEY (EventLeadId) REFERENCES EventLeads(RecCode),
    
    UNIQUE KEY uk_interaction_metrics (InteractionId),
    INDEX idx_event_lead_metrics (EventLeadId, StartTimestamp DESC),
    INDEX idx_quality_scores (QualityScore DESC, InteractionQuality),
    INDEX idx_completion (CompletionPercentage DESC),
    INDEX idx_duration_metrics (TotalDuration DESC, ActiveDuration DESC),
    INDEX idx_efficiency_metrics (TimeToFirstQuestion ASC, AverageTimePerQuestion ASC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================================
-- PERFORMANCE INDEXES
-- ============================================================================

-- Additional compound indexes for common query patterns
CREATE INDEX idx_events_active_dates ON Events (EventStatus, ActiveFlag, StartDate, EndDate);
CREATE INDEX idx_event_teams_active_role ON EventTeams (EventId, EventRole, IsActive, ActiveFlag);
CREATE INDEX idx_event_leads_temp_status ON EventLeads (EventId, TemperatureCategory, LeadStatus, ActiveFlag);
CREATE INDEX idx_leads_dedup ON Leads (Email, Mobile, ActiveFlag);
CREATE INDEX idx_interactions_team_status ON LeadInteractions (EventLeadId, InteractionStatus, StartTime DESC);
CREATE INDEX idx_messages_interaction_time ON LeadMessages (InteractionId, MessageTimestamp ASC, ActiveFlag);
CREATE INDEX idx_responses_lead_question ON LeadResponses (EventLeadId, QuestionId, ResponseTimestamp DESC);
CREATE INDEX idx_media_ocr_status ON LeadMedia (EventLeadId, IsOCRProcessed, OCRStatus);
CREATE INDEX idx_notes_ai_analysis ON LeadNotes (EventLeadId, IsAnalyzedByAI, AISentimentScore DESC);
CREATE INDEX idx_analysis_current_scores ON LeadAnalysis (EventLeadId, AnalysisVersion DESC, CurrentTemperatureScore DESC);
CREATE INDEX idx_performance_event_period ON TeamMemberPerformance (EventId, PeriodType, PeriodStartDate DESC);

-- ============================================================================
-- TRIGGERS FOR AUTOMATIC UPDATES
-- ============================================================================

DELIMITER //

-- Trigger to update EventLeads summary when interaction completes
DROP TRIGGER IF EXISTS trg_update_event_lead_summary//
CREATE TRIGGER trg_update_event_lead_summary
AFTER UPDATE ON LeadInteractions
FOR EACH ROW
BEGIN
    IF NEW.InteractionStatus = 'Completed' AND OLD.InteractionStatus != 'Completed' THEN
        UPDATE EventLeads 
        SET 
            LastInteractionDate = NEW.EndTime,
            TotalInteractions = TotalInteractions + 1,
            TotalDuration = TotalDuration + COALESCE(NEW.Duration, 0),
            UpdateUser = NEW.UpdateUser,
            UpdateDate = CURRENT_TIMESTAMP
        WHERE RecCode = NEW.EventLeadId;
    END IF;
END//

-- Trigger to mark lead for reanalysis when new data added
DROP TRIGGER IF EXISTS trg_mark_lead_for_reanalysis//
CREATE TRIGGER trg_mark_lead_for_reanalysis
AFTER INSERT ON LeadResponses
FOR EACH ROW
BEGIN
    UPDATE EventLeads 
    SET 
        RequiresReanalysis = 1,
        UpdateUser = NEW.InsertUser,
        UpdateDate = CURRENT_TIMESTAMP
    WHERE RecCode = NEW.EventLeadId;
END//

-- Trigger to update checklist completion percentage
DROP TRIGGER IF EXISTS trg_update_checklist_completion//
CREATE TRIGGER trg_update_checklist_completion
AFTER INSERT ON LeadResponses
FOR EACH ROW
BEGIN
    DECLARE total_questions INT;
    DECLARE answered_questions INT;
    DECLARE mandatory_answered INT;
    DECLARE completion_pct DECIMAL(5,2);
    
    -- Get total questions for this event
    SELECT COUNT(*) INTO total_questions
    FROM ChecklistQuestions cq
    INNER JOIN EventLeads el ON cq.EventId = el.EventId
    WHERE el.RecCode = NEW.EventLeadId AND cq.ActiveFlag = 1;
    
    -- Get answered questions
    SELECT COUNT(DISTINCT QuestionId) INTO answered_questions
    FROM LeadResponses
    WHERE EventLeadId = NEW.EventLeadId AND ActiveFlag = 1;
    
    -- Get mandatory questions answered
    SELECT COUNT(DISTINCT lr.QuestionId) INTO mandatory_answered
    FROM LeadResponses lr
    INNER JOIN ChecklistQuestions cq ON lr.QuestionId = cq.RecCode
    WHERE lr.EventLeadId = NEW.EventLeadId 
    AND cq.IsRequired = 1 
    AND lr.ActiveFlag = 1 
    AND cq.ActiveFlag = 1;
    
    -- Calculate completion percentage
    IF total_questions > 0 THEN
        SET completion_pct = (answered_questions * 100.0) / total_questions;
    ELSE
        SET completion_pct = 0;
    END IF;
    
    -- Update EventLeads
    UPDATE EventLeads 
    SET 
        ChecklistCompletionPercentage = completion_pct,
        TotalQuestionsAnswered = answered_questions,
        MandatoryQuestionsAnswered = mandatory_answered,
        UpdateUser = NEW.InsertUser,
        UpdateDate = CURRENT_TIMESTAMP
    WHERE RecCode = NEW.EventLeadId;
END//

DELIMITER ;

-- ============================================================================
-- END OF SALES/EXHIBITION MODULE SCHEMA
-- ============================================================================