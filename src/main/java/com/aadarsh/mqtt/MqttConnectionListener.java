package com.aadarsh.mqtt;

/**
 * Listener interface for MQTT connection events.
 */
@FunctionalInterface
public interface MqttConnectionListener {
    /**
     * Called when the MQTT connection is complete.
     * 
     * @param reconnect True if this is a reconnection, false otherwise.
     */
    void onConnectComplete(boolean reconnect);
}
