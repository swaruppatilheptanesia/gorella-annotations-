package com.heptanesia.gorealla.model;

/**
 * Enums for Notification System
 */
public class NotificationEnums {

    /**
     * Types of subscribers (User or Stakeholder)
     */
    public enum SubscriberType {
        User,
        Stakeholder,
        ExternalPerson
    }

    /**
     * Types of notifications
     */
    public enum NotificationType {
        Progress("Progress Updates"),
        Status("Status Changes"), 
        Assignment("Assignment Changes"),
        All("All Notifications");

        private final String description;

        NotificationType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Notification delivery channels
     */
    public enum NotificationChannel {
        InApp("In-App Notification"),
        Email("Email Notification"),
        SMS("SMS Notification"),
        Push("Push Notification");

        private final String description;

        NotificationChannel(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Notification priority levels
     */
    public enum NotificationPriority {
        Low("Low Priority"),
        Normal("Normal Priority"),
        High("High Priority"),
        Urgent("Urgent Priority");

        private final String description;

        NotificationPriority(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Batch frequency for notifications
     */
    public enum BatchFrequency {
        Immediate("Send Immediately"),
        Hourly("Send Every Hour"),
        Daily("Send Daily"),
        Weekly("Send Weekly");

        private final String description;

        BatchFrequency(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Notification status in queue
     */
    public enum NotificationStatus {
        Pending("Pending"),
        Sent("Sent"),
        Failed("Failed"),
        Expired("Expired"),
        Cancelled("Cancelled");

        private final String description;

        NotificationStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Device types for push notifications
     */
    public enum DeviceType {
        Android("Android Device"),
        iOS("iOS Device"),
        Web("Web Browser");

        private final String description;

        DeviceType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Source types for notifications
     */
    public enum NotificationSourceType {
        NodeUpdate("NodeUpdate_NodeNote"),
        TaskUpdate("NodeUpdate_NodeTask"),
        MentionNotification("NodeUpdate_NoteMention"),
        Assignment("NodeUpdate_NodeAssignment"),
        ChatMessage("NodeUpdate_ChatMessage"),
        SystemNotification("System Notification");

        private final String description;

        NotificationSourceType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}