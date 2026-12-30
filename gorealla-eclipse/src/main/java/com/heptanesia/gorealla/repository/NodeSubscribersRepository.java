/* package com.heptanesia.gorealla.repository;

import com.heptanesia.gorealla.model.NodeSubscribers;
import com.heptanesia.gorealla.model.NotificationEnums;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NodeSubscribersRepository extends JpaRepository<NodeSubscribers, String> {
    
    // ===== BASIC SUBSCRIPTION QUERIES =====
    
    // Find subscription by node, subscriber type and ID
    Optional<NodeSubscribers> findByNodeRecCodeAndSubscriberTypeAndSubscriberIdAndActiveFlag(
        String nodeId, NotificationEnums.SubscriberType subscriberType, String subscriberId, Boolean activeFlag);
    
    // Find all active subscriptions for a node
    List<NodeSubscribers> findByNodeRecCodeAndIsActiveAndActiveFlag(
        String nodeId, Boolean isActive, Boolean activeFlag);
    
    // Find all active subscriptions for a subscriber
    List<NodeSubscribers> findBySubscriberTypeAndSubscriberIdAndIsActiveAndActiveFlag(
        NotificationEnums.SubscriberType subscriberType, String subscriberId, Boolean isActive, Boolean activeFlag);
    
    // Check if subscription exists
    boolean existsByNodeRecCodeAndSubscriberTypeAndSubscriberIdAndIsActiveAndActiveFlag(
        String nodeId, NotificationEnums.SubscriberType subscriberType, String subscriberId, 
        Boolean isActive, Boolean activeFlag);
    
    // ===== SUBSCRIPTION FILTERING =====
    
    // Find subscriptions by notification types (JSON contains check)
    @Query("SELECT ns FROM NodeSubscribers ns WHERE ns.nodeId = :nodeId " +
           "AND JSON_CONTAINS(ns.notificationTypes, :notificationType) " +
           "AND ns.isActive = true AND ns.activeFlag = true")
    List<NodeSubscribers> findSubscribersByNotificationType(@Param("nodeId") String nodeId,
                                                            @Param("notificationType") String notificationType);
    
    // Find subscriptions by notification channels
    @Query("SELECT ns FROM NodeSubscribers ns WHERE ns.nodeId = :nodeId " +
           "AND JSON_CONTAINS(ns.notificationChannels, :notificationChannel) " +
           "AND ns.isActive = true AND ns.activeFlag = true")
    List<NodeSubscribers> findSubscribersByNotificationChannel(@Param("nodeId") String nodeId,
                                                               @Param("notificationChannel") String notificationChannel);
    
    // Find subscribers who want instant notifications
    List<NodeSubscribers> findByNodeRecCodeAndInstantNotificationAndIsActiveAndActiveFlag(
        String nodeId, Boolean instantNotification, Boolean isActive, Boolean activeFlag);
    
    // Find subscribers by batch frequency
    List<NodeSubscribers> findByBatchFrequencyAndIsActiveAndActiveFlag(
        NotificationEnums.BatchFrequency batchFrequency, Boolean isActive, Boolean activeFlag);
    
    // ===== AUTO-SUBSCRIPTION QUERIES =====
    
    // Find auto-subscribed subscribers for a node
    List<NodeSubscribers> findByNodeRecCodeAndAutoSubscribedAndIsActiveAndActiveFlag(
        String nodeId, Boolean autoSubscribed, Boolean isActive, Boolean activeFlag);
    
    // Find subscriptions that can be unsubscribed
    List<NodeSubscribers> findByNodeRecCodeAndCanUnsubscribeAndIsActiveAndActiveFlag(
        String nodeId, Boolean canUnsubscribe, Boolean isActive, Boolean activeFlag);
    
    // Find auto-subscribed users/stakeholders across all nodes
    @Query("SELECT ns FROM NodeSubscribers ns WHERE ns.subscriberType = :subscriberType " +
           "AND ns.subscriberId = :subscriberId AND ns.autoSubscribed = true " +
           "AND ns.isActive = true AND ns.activeFlag = true")
    List<NodeSubscribers> findAutoSubscriptionsForSubscriber(@Param("subscriberType") NotificationEnums.SubscriberType subscriberType,
                                                             @Param("subscriberId") String subscriberId);
    
    // ===== BULK OPERATIONS =====
    
    // Find subscriptions for multiple nodes
    @Query("SELECT ns FROM NodeSubscribers ns WHERE ns.nodeId IN :nodeIds " +
           "AND ns.subscriberType = :subscriberType AND ns.subscriberId = :subscriberId " +
           "AND ns.isActive = true AND ns.activeFlag = true")
    List<NodeSubscribers> findSubscriptionsForNodes(@Param("nodeIds") List<String> nodeIds,
                                                    @Param("subscriberType") NotificationEnums.SubscriberType subscriberType,
                                                    @Param("subscriberId") String subscriberId);
    
    // Find all subscribers for multiple nodes
    @Query("SELECT ns FROM NodeSubscribers ns WHERE ns.nodeId IN :nodeIds " +
           "AND ns.isActive = true AND ns.activeFlag = true")
    List<NodeSubscribers> findAllSubscribersForNodes(@Param("nodeIds") List<String> nodeIds);
    
    // ===== MAINTENANCE OPERATIONS =====
    
    // Update notification count and last sent time
    @Modifying
    @Transactional
    @Query("UPDATE NodeSubscribers ns SET ns.totalNotificationsSent = ns.totalNotificationsSent + 1, " +
           "ns.lastNotificationSent = CURRENT_TIMESTAMP, ns.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ns.recCode = :subscriptionId")
    int incrementNotificationCount(@Param("subscriptionId") String subscriptionId);
    
    // Deactivate subscription
    @Modifying
    @Transactional
    @Query("UPDATE NodeSubscribers ns SET ns.isActive = false, ns.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ns.nodeId = :nodeId AND ns.subscriberType = :subscriberType " +
           "AND ns.subscriberId = :subscriberId")
    int deactivateSubscription(@Param("nodeId") String nodeId,
                              @Param("subscriberType") NotificationEnums.SubscriberType subscriberType,
                              @Param("subscriberId") String subscriberId);
    
    // Reactivate subscription
    @Modifying
    @Transactional
    @Query("UPDATE NodeSubscribers ns SET ns.isActive = true, ns.updateDate = CURRENT_TIMESTAMP " +
           "WHERE ns.nodeId = :nodeId AND ns.subscriberType = :subscriberType " +
           "AND ns.subscriberId = :subscriberId")
    int reactivateSubscription(@Param("nodeId") String nodeId,
                              @Param("subscriberType") NotificationEnums.SubscriberType subscriberType,
                              @Param("subscriberId") String subscriberId);
    
    // ===== SUBSCRIPTION PREFERENCES =====
    
    // Find subscribers with specific progress threshold
    @Query("SELECT ns FROM NodeSubscribers ns WHERE ns.nodeId = :nodeId " +
           "AND ns.progressThreshold <= :progressChange " +
           "AND ns.isActive = true AND ns.activeFlag = true")
    List<NodeSubscribers> findSubscribersForProgressChange(@Param("nodeId") String nodeId,
                                                           @Param("progressChange") BigDecimal progressChange);
    
    // Find subscribers who only want status changes
    List<NodeSubscribers> findByNodeRecCodeAndStatusChangesOnlyAndIsActiveAndActiveFlag(
        String nodeId, Boolean statusChangesOnly, Boolean isActive, Boolean activeFlag);
    
    // Find subscribers who only want major updates
    List<NodeSubscribers> findByNodeRecCodeAndMajorUpdatesOnlyAndIsActiveAndActiveFlag(
        String nodeId, Boolean majorUpdatesOnly, Boolean isActive, Boolean activeFlag);
    
    // ===== STATISTICS =====
    
    // Count subscriptions by subscriber type
    @Query("SELECT ns.subscriberType, COUNT(ns) FROM NodeSubscribers ns " +
           "WHERE ns.isActive = true AND ns.activeFlag = true " +
           "GROUP BY ns.subscriberType")
    List<Object[]> countSubscriptionsBySubscriberType();
    
    // Count subscriptions for a node
    @Query("SELECT COUNT(ns) FROM NodeSubscribers ns WHERE ns.nodeId = :nodeId " +
           "AND ns.isActive = true AND ns.activeFlag = true")
    long countActiveSubscriptionsForNode(@Param("nodeId") String nodeId);
    
    // Count total notifications sent by node
    @Query("SELECT ns.nodeId, SUM(ns.totalNotificationsSent) FROM NodeSubscribers ns " +
           "WHERE ns.isActive = true AND ns.activeFlag = true " +
           "GROUP BY ns.nodeId ORDER BY SUM(ns.totalNotificationsSent) DESC")
    List<Object[]> getNotificationStatsByNode();
    
    // Find most active subscribers (by notification count)
    @Query("SELECT ns FROM NodeSubscribers ns WHERE ns.isActive = true AND ns.activeFlag = true " +
           "ORDER BY ns.totalNotificationsSent DESC")
    List<NodeSubscribers> findMostActiveSubscribers(Pageable pageable);
    
    // ===== SEARCH AND FILTER =====
    
    // Search subscriptions by subscription reason
    @Query("SELECT ns FROM NodeSubscribers ns WHERE " +
           "LOWER(ns.subscriptionReason) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "AND ns.isActive = true AND ns.activeFlag = true")
    List<NodeSubscribers> searchBySubscriptionReason(@Param("searchTerm") String searchTerm);
    
    // Find subscriptions created in date range
    @Query("SELECT ns FROM NodeSubscribers ns WHERE ns.insertDate BETWEEN :startDate AND :endDate " +
           "AND ns.activeFlag = true ORDER BY ns.insertDate DESC")
    List<NodeSubscribers> findSubscriptionsCreatedBetween(@Param("startDate") LocalDateTime startDate,
                                                          @Param("endDate") LocalDateTime endDate);
    
    // Find recent subscriptions for a subscriber
    @Query("SELECT ns FROM NodeSubscribers ns WHERE ns.subscriberType = :subscriberType " +
           "AND ns.subscriberId = :subscriberId AND ns.activeFlag = true " +
           "ORDER BY ns.insertDate DESC")
    List<NodeSubscribers> findRecentSubscriptionsForSubscriber(@Param("subscriberType") NotificationEnums.SubscriberType subscriberType,
                                                               @Param("subscriberId") String subscriberId,
                                                               Pageable pageable);
    
    // ===== CLEANUP OPERATIONS =====
    
    // Find subscriptions for inactive nodes (requires join with TreeNodes)
    @Query("SELECT ns FROM NodeSubscribers ns JOIN TreeNodes pn ON ns.nodeId = pn.recCode " +
           "WHERE pn.activeFlag = false AND ns.activeFlag = true")
    List<NodeSubscribers> findSubscriptionsForInactiveNodes();
    
    // Deactivate subscriptions for a subscriber (when user/stakeholder is deleted)
    @Modifying
    @Transactional
    @Query("UPDATE NodeSubscribers ns SET ns.isActive = false, ns.activeFlag = false, " +
           "ns.updateDate = CURRENT_TIMESTAMP WHERE ns.subscriberType = :subscriberType " +
           "AND ns.subscriberId = :subscriberId")
    int deactivateSubscriptionsForSubscriber(@Param("subscriberType") NotificationEnums.SubscriberType subscriberType,
                                            @Param("subscriberId") String subscriberId);
    
    // Find subscriptions with no recent notifications (potentially stale)
    @Query("SELECT ns FROM NodeSubscribers ns WHERE " +
           "(ns.lastNotificationSent IS NULL OR ns.lastNotificationSent < :cutoffDate) " +
           "AND ns.insertDate < :oldDate AND ns.isActive = true")
    List<NodeSubscribers> findStaleSubscriptions(@Param("cutoffDate") LocalDateTime cutoffDate,
                                                 @Param("oldDate") LocalDateTime oldDate);
    
    // ===== ADMIN QUERIES =====
    
    // Get subscription summary with node details
    @Query("SELECT pn.nodeName, ns.subscriberType, COUNT(ns), " +
           "AVG(ns.totalNotificationsSent), MAX(ns.lastNotificationSent) " +
           "FROM NodeSubscribers ns JOIN TreeNodes pn ON ns.nodeId = pn.recCode " +
           "WHERE ns.isActive = true AND ns.activeFlag = true AND pn.activeFlag = true " +
           "GROUP BY pn.nodeName, ns.subscriberType " +
           "ORDER BY pn.nodeName, ns.subscriberType")
    List<Object[]> getSubscriptionSummary();
    
    // Find nodes with most subscribers
    @Query("SELECT ns.nodeId, COUNT(ns) as subscriberCount FROM NodeSubscribers ns " +
           "WHERE ns.isActive = true AND ns.activeFlag = true " +
           "GROUP BY ns.nodeId ORDER BY subscriberCount DESC")
    List<Object[]> findNodesWithMostSubscribers(Pageable pageable);
    
    // Find subscribers with most subscriptions
    @Query("SELECT ns.subscriberType, ns.subscriberId, COUNT(ns) as subscriptionCount " +
           "FROM NodeSubscribers ns WHERE ns.isActive = true AND ns.activeFlag = true " +
           "GROUP BY ns.subscriberType, ns.subscriberId ORDER BY subscriptionCount DESC")
    List<Object[]> findSubscribersWithMostSubscriptions(Pageable pageable);
} */