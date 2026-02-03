package com.aadarsh.mqtt.interfaces;

import java.util.concurrent.CompletableFuture;

/**
 * Service interface for MQTT operations.
 */
public interface MqttService {
    /**
     * Publishes a message to an MQTT topic.
     * 
     * @param topic   The topic to publish to.
     * @param payload The message payload.
     * @param qos     The Quality of Service level.
     * @return A CompletableFuture representing the completion of the publish
     *         operation.
     */
    CompletableFuture<Void> publish(String topic, String payload, int qos);

    void subscribeToTopics(String[] topicFilters, int[] qos);

    void unsubscribeFromTopics(String[] topicFilters);
}
