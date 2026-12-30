package com.heptanesia.gorealla.util;

public final class AppConstants {
    
    private AppConstants() {
        // Private constructor to prevent instantiation
    }
    
    // User Roles
    public static final String ROLE_ADMIN = "Admin";
    public static final String ROLE_PROJECT_MANAGER = "ProjectManager";
    public static final String ROLE_USER = "User";
    public static final String ROLE_VIEWER = "Viewer";
    
    // User Status
    public static final String USER_STATUS_ACTIVE = "Active";
    public static final String USER_STATUS_SUSPENDED = "Suspended";
    public static final String USER_STATUS_INACTIVE = "Inactive";
    
    // Node Status
    public static final String STATUS_NOT_STARTED = "Not Started";
    public static final String STATUS_IN_PROGRESS = "In Progress";
    public static final String STATUS_COMPLETED = "Completed";
    public static final String STATUS_ON_HOLD = "On Hold";
    public static final String STATUS_CANCELLED = "Cancelled";
    
    // Priority Levels
    public static final String PRIORITY_URGENT = "Urgent";
    public static final String PRIORITY_HIGH = "High";
    public static final String PRIORITY_MEDIUM = "Medium";
    public static final String PRIORITY_LOW = "Low";
    
    // Bulk operation constants
    public static final int BULK_OPERATION_MAX_ITEMS = 1000;
    public static final int BULK_OPERATION_CHUNK_SIZE = 100;
    public static final int BULK_OPERATION_TIMEOUT_MINUTES = 30;
    
    // Tag Types
    public static final String TAG_TYPE_STRUCTURED = "Structured";
    public static final String TAG_TYPE_FREEFORM = "FreeForm";
    
    // Chat Types
    public static final String CHAT_TYPE_GENERAL = "General";
    public static final String CHAT_TYPE_NODE_SPECIFIC = "NodeSpecific";
    public static final String CHAT_TYPE_PROJECT_WIDE = "ProjectWide";
    public static final String CHAT_TYPE_DIRECT = "Direct";
    
    // Message Types
    public static final String MESSAGE_TYPE_TEXT = "Text";
    public static final String MESSAGE_TYPE_IMAGE = "Image";
    public static final String MESSAGE_TYPE_FILE = "File";
    public static final String MESSAGE_TYPE_SYSTEM = "System";
    
    // Mention Types
    public static final String MENTION_TYPE_COMMENT = "Comment";
    public static final String MENTION_TYPE_TASK = "Task";
    public static final String MENTION_TYPE_CHAT = "Chat";
    
    // Default Values
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    public static final int OTP_LENGTH = 6;
    public static final int OTP_EXPIRY_MINUTES = 5;
    public static final int MAX_LOGIN_ATTEMPTS = 5;
    public static final int ACCOUNT_LOCK_DURATION_MINUTES = 30;
    
    // Header Names
    public static final String HEADER_DEVICE_ID = "X-Device-Id";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String HEADER_BEARER_PREFIX = "Bearer ";
    
    // Error Codes
    public static final String ERROR_RESOURCE_NOT_FOUND = "RESOURCE_NOT_FOUND";
    public static final String ERROR_VALIDATION = "VALIDATION_ERROR";
    public static final String ERROR_AUTHENTICATION = "AUTHENTICATION_ERROR";
    public static final String ERROR_AUTHORIZATION = "AUTHORIZATION_ERROR";
    public static final String ERROR_OTP = "OTP_ERROR";
    public static final String ERROR_BUSINESS = "BUSINESS_ERROR";
    public static final String ERROR_DUPLICATE_RESOURCE = "DUPLICATE_RESOURCE";
    public static final String ERROR_INTERNAL_SERVER = "INTERNAL_SERVER_ERROR";
    
    // Error codes for bulk operations
    public static final String ERROR_VALIDATION_FAILED = "VALIDATION_FAILED";
    public static final String ERROR_DUPLICATE_NAME = "DUPLICATE_NAME";
    public static final String ERROR_INVALID_PARENT = "INVALID_PARENT";
    public static final String ERROR_INVALID_NODE_TYPE = "INVALID_NODE_TYPE";
    public static final String ERROR_INVALID_USER = "INVALID_USER";
    public static final String ERROR_CANNOT_DELETE = "CANNOT_DELETE";
    public static final String ERROR_DEPENDENCY_VIOLATION = "DEPENDENCY_VIOLATION";
    public static final String ERROR_TREE_STRUCTURE_VIOLATION = "TREE_STRUCTURE_VIOLATION";
    
    // Bulk operation types
    public static final String BULK_OP_CREATE = "BULK_CREATE";
    public static final String BULK_OP_UPDATE = "BULK_UPDATE";
    public static final String BULK_OP_DELETE = "BULK_DELETE";
    
    // Tree path constants
    public static final String TREE_PATH_SEPARATOR = "/";
    public static final int MAX_TREE_DEPTH = 10;
    public static final int MAX_TREE_PATH_LENGTH = 1000;
    
    // Regex Patterns
    public static final String MOBILE_REGEX = "^[6-9]\\d{9}$";
    public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@(.+)$";
    public static final String UUID_REGEX = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";
    
	// User Types for Mentions (NEW - add to existing file)
	public static final String USER_TYPE_USER = "User";
	public static final String USER_TYPE_STAKEHOLDER = "Stakeholder";
	
	// Mention Status (NEW - add to existing file)
	public static final Boolean MENTION_READ = true;
	public static final Boolean MENTION_UNREAD = false;
	public static final Boolean NOTIFICATION_SENT = true;
	public static final Boolean NOTIFICATION_PENDING = false;
	public static final Boolean AUTO_TASK_CREATED = true;
	public static final Boolean AUTO_TASK_NOT_CREATED = false;
	
	// Validation Constants for Mentions (NEW - add to existing file)
	public static final int MAX_MENTION_CONTEXT_LENGTH = 1000;
	public static final int MAX_MENTIONS_PER_NOTE = 50;
	public static final int MIN_MENTION_POSITION = 0;
	
	// Default Values for Mentions (NEW - add to existing file)
	public static final Boolean DEFAULT_NOTIFICATION_SENT = false;
	public static final Boolean DEFAULT_IS_READ = false;
	public static final Boolean DEFAULT_AUTO_TASK_CREATED = false;
	public static final String DEFAULT_USER_TYPE = USER_TYPE_USER;
	
	// Mention Query Limits (NEW - add to existing file)
	public static final int DEFAULT_MENTION_PAGE_SIZE = 20;
	public static final int MAX_MENTION_PAGE_SIZE = 100;
	public static final int DEFAULT_RECENT_MENTIONS_LIMIT = 10;
	public static final int MAX_RECENT_MENTIONS_LIMIT = 50;
	
	// Notification Constants for Mentions (NEW - add to existing file)
	public static final int MENTION_NOTIFICATION_DELAY_MINUTES = 5;
	public static final int MENTION_NOTIFICATION_BATCH_SIZE = 100;
	
	// Analytics Constants for Mentions (NEW - add to existing file)
	public static final int TOP_MENTIONED_USERS_LIMIT = 10;
	public static final int TOP_MENTIONERS_LIMIT = 10;
	public static final int MENTION_ANALYTICS_DAYS = 30;
}