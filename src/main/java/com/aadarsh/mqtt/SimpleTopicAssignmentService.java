package com.aadarsh.mqtt;

import com.aadarsh.mqtt.interfaces.MqttService;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * A service responsible for determining which MQTT topics this instance should
 * subscribe to.
 * It listens for a connection event and then subscribes.
 */
@Singleton
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class SimpleTopicAssignmentService implements MqttConnectionListener {

    private final MqttService mqttService;

    /**
     * {@inheritDoc}
     */
    @Override
    public void onConnectComplete(boolean isReconnect) {
        log.info("Connection complete (isReconnect={}). Assigning and subscribing to topics.", isReconnect);

        // todo: Add the logic for Zookeeper here
        String[] topicsToSubscribe = getTopicsForThisInstance();

        int[] qosLevels = new int[topicsToSubscribe.length];
        for (int i = 0; i < qosLevels.length; i++) {
            qosLevels[i] = 1; // Subscribe to all topics with QoS 1
        }

//        mqttService.subscribeToTopics(topicsToSubscribe, qosLevels);
    }

    /**
     * Mocks the process of getting a list of topics for this service instance.
     *
     * @return An array of topic filters.
     */
    private String[] getTopicsForThisInstance() {
        // TODO: Replace this with sharding logic
        // TODO: Currently this subscribes the same topic
        return new String[] { "devices/in/TXN/+" };
    }
}
