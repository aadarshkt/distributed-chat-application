package com.aadarsh.mqtt;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

import com.aadarsh.managed.MqttManager;
import com.aadarsh.mqtt.interfaces.MqttService;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.eclipse.paho.mqttv5.client.*;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;

import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of MqttService.
 * Manages MQTT publishing and subscription.
 */
@Singleton
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class MqttServiceImpl implements MqttService {

    private final MqttManager mqttManager;

    /**
     * {@inheritDoc}
     */
    @Override
    public CompletableFuture<Void> publish(String topic, String payload, int qos) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        val client = mqttManager.getMqttClient();
        try {
            if (!client.isConnected()) {
                MqttException error = new MqttException(MqttException.REASON_CODE_CLIENT_EXCEPTION);
                log.error("Cannot publish to topic '{}', client is not connected.", topic, error);
                future.completeExceptionally(error);
                return future;
            }

            MqttMessage message = new MqttMessage(payload.getBytes());
            message.setQos(qos);

            IMqttToken token = client.publish(topic, message, null, new MqttActionListener() {
                @Override
                public void onSuccess(IMqttToken asyncActionToken) {
                    log.trace("Successfully published message to topic '{}'", topic);
                    future.complete(null);
                }

                @Override
                public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                    log.error("Failed to publish message to topic '{}'", topic, exception);
                    future.completeExceptionally(exception);
                }
            });
        } catch (MqttException e) {
            log.error("Exception while queuing publish message for topic '{}'", topic, e);
            future.completeExceptionally(e);
        }
        return future;
    }

    /**
     * Subscribes to one or more topic filters.
     *
     * @param topicFilters An array of topic filters (e.g., "devices/+/telemetry").
     * @param qos          An array of QoS levels corresponding to each topic
     *                     filter.
     */
    @Override
    public void subscribeToTopics(String[] topicFilters, int[] qos) {
        val client = mqttManager.getMqttClient();

        try {
            if (client != null && !client.isConnected()) {
                log.warn("Cannot subscribe to topics, client is not connected.");
            } else {
                log.info("Subscribing to topics: {}", Arrays.toString(topicFilters));
                assert client != null;
                client.subscribe(topicFilters, qos);
            }
        } catch (MqttException e) {
            log.error("Failed to subscribe to topics: {}", Arrays.toString(topicFilters), e);
        }
    }

    /**
     * Unsubscribes from one or more topic filters.
     *
     * @param topicFilters An array of topic filters to unsubscribe from.
     */
    @Override
    public void unsubscribeFromTopics(String[] topicFilters) {
        val client = mqttManager.getMqttClient();

        try {
            if (client != null && !client.isConnected()) {
                log.warn("Cannot unsubscribe from topics, client is not connected.");
            } else {
                log.info("Unsubscribing from topics: {}", Arrays.toString(topicFilters));
                assert client != null;
                client.unsubscribe(topicFilters);
            }
        } catch (MqttException e) {
            log.error("Failed to unsubscribe from topics: {}", Arrays.toString(topicFilters), e);
        }
    }

}
