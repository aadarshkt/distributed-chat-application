package com.aadarsh.mqtt;

import com.aadarsh.helper.ConsistentHashRing;
import com.aadarsh.mqtt.interfaces.MqttService;
import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class MqttRebalancer {
    private final MqttService mqttService;

    private Set<String> currentSubscriptions = new HashSet<>();

    public synchronized void rebalance(List<String> activeNodes, String myNodeId) {
        if(activeNodes == null || activeNodes.isEmpty()) {
            log.warn("No active nodes found for rebalancing.");
            return;
        }

        log.info("Starting Rebalance. Active Cluster Size: {}, My ID: {}", activeNodes.size(), myNodeId);

        ConsistentHashRing consistentHashRing = new ConsistentHashRing();

        for(String node : activeNodes) {
            consistentHashRing.addNode(node);
        }

        List<String> allDeviceIds = getAllKnownDeviceIds();

        Set<String> newTargetTopics = new HashSet<>();

        for(String deviceId : allDeviceIds) {
            String ownerNode = consistentHashRing.getOwner(deviceId);
            if(myNodeId.equals(ownerNode)) {
                String topic = "devices/in/TXN/" + deviceId;
                newTargetTopics.add(topic);
            }
        }

        log.info("Rebalance Calculation: I should own {} out of {} devices.",
                newTargetTopics.size(), allDeviceIds.size());

        // Topics I need to ADD (Target - Current)
        Set<String> topicsToSubscribe = new HashSet<>(newTargetTopics);
        topicsToSubscribe.removeAll(currentSubscriptions);

        // Topics I need to REMOVE (Current - Target)
        Set<String> topicsToUnsubscribe = new HashSet<>(currentSubscriptions);
        topicsToUnsubscribe.removeAll(newTargetTopics);

        if (!topicsToSubscribe.isEmpty()) {
            log.info("Subscribing to {} new topics...", topicsToSubscribe.size());
            String[] topicArray = topicsToSubscribe.toArray(new String[0]);

            // Create QoS array (assuming QoS 1 for all)
            int[] qos = new int[topicArray.length];
            Arrays.fill(qos, 1);

            mqttService.subscribeToTopics(topicArray, qos);
        }

        if (!topicsToUnsubscribe.isEmpty()) {
            log.info("Unsubscribing from {} old topics...", topicsToUnsubscribe.size());
            mqttService.unsubscribeFromTopics(topicsToUnsubscribe.toArray(new String[0]));
        }

        this.currentSubscriptions = newTargetTopics;

        log.info("Rebalance Complete. Currently holding {} subscriptions.", currentSubscriptions.size());
    }

    private List<String> getAllKnownDeviceIds() {
        // TODO: Replace with: return deviceRepository.findAllDeviceIds();

        // Simulating 100 devices for testing
        List<String> devices = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            devices.add("device-" + i);
        }
        return devices;
    }
}
