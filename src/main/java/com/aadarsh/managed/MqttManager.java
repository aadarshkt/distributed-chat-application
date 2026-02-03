package com.aadarsh.managed;

import com.aadarsh.config.ConfigManager;
import com.aadarsh.mqtt.MqttConnectionListener;
import com.aadarsh.mqtt.models.MqttMessageContext;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import io.dropwizard.lifecycle.Managed;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.eclipse.paho.mqttv5.client.*;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;

import java.util.UUID;
import java.util.function.Consumer;

/**
 * Managed class for the MQTT client.
 * Handles connection, disconnection, and callbacks.
 */
@Singleton
@Slf4j
public class MqttManager implements Managed {

    private final ConfigManager configManager;
    private final Consumer<MqttMessageContext> messageContextConsumer;
    private final MqttConnectionListener connectionListener;
    private IMqttAsyncClient client;

    @Inject
    public MqttManager(
            ConfigManager configManager,
            @Named("IngressMessageConsumer") Consumer<MqttMessageContext> messageContextConsumer,
            MqttConnectionListener connectionListener) {

        this.configManager = configManager;
        this.messageContextConsumer = messageContextConsumer;
        this.connectionListener = connectionListener;
    }

    @Override
    public void start() throws Exception {
        log.info("Starting MQTT Client Manager ");

        try {
            val mqttConfig = configManager.getMqttConfig();
            val uniqueClientId = mqttConfig.getClientId() + UUID.randomUUID();
            this.client = new MqttAsyncClient(mqttConfig.getBrokerUrl(), uniqueClientId);
            MqttConnectionOptions options = new MqttConnectionOptions();

            options.setAutomaticReconnect(mqttConfig.isAutomaticReconnect());
            options.setConnectionTimeout((int) mqttConfig.getConnectionTimeout().toSeconds());
            options.setUserName(mqttConfig.getUsername());
            options.setPassword(mqttConfig.getPassword().getBytes());

            setupCallbacks();

            IMqttToken token = client.connect(options);
            log.info("Connecting To mqtt client ");
            token.waitForCompletion();
            log.info("Connected to MqttClient for token : {}", token);

        } catch (Exception e) {
            log.error("Failed to start MQTT Client", e);
            throw e;
        }

    }

    @Override
    public void stop() throws Exception {
        log.info("Stopping MQTT Manager");

        if (client != null && client.isConnected()) {
            try {
                // Disconnect gracefully.
                client.disconnect().waitForCompletion();
                client.close();
                log.info("MQTT client disconnected and closed.");
            } catch (MqttException e) {
                log.error("Error while disconnecting MQTT client", e);
                throw e;
            }
        }
    }

    private void setupCallbacks() {
        client.setCallback(new MqttCallback() {
            @Override
            public void disconnected(MqttDisconnectResponse disconnectResponse) {
                log.warn("MQTT connection lost. Reason: {}", disconnectResponse.getReasonString(),
                        disconnectResponse.getException());
            }

            @Override
            public void mqttErrorOccurred(MqttException exception) {
                log.error("An MQTT error occurred.", exception);
            }

            @Override
            public void messageArrived(String topic, MqttMessage message) {
                // A message has arrived. Pass it to the registered messageContextConsumer.
                if (messageContextConsumer != null) {
                    try {
                        MqttMessageContext context = MqttMessageContext.builder()
                                .topic(topic)
                                .payload(message.getPayload())
                                .build();

                        messageContextConsumer.accept(context);
                    } catch (Exception e) {
                        log.error("Error dispatching incoming message for topic '{}'", topic, e);
                    }
                } else {
                    log.warn("Message arrived on topic '{}' but no message messageContextConsumer is registered.",
                            topic);
                }
            }

            @Override
            public void deliveryComplete(IMqttToken token) {
                // This callback confirms that a message has been delivered to the broker.
                log.trace("Delivery complete for message: {}", token.getMessageId());
            }

            @Override
            public void connectComplete(boolean reconnect, String serverURI) {
                log.info("MQTT Connection complete. Reconnect: {}. Server: {}", reconnect, serverURI);
                // Notify any registered listener that we are ready to subscribe/publish.
                if (connectionListener != null) {
                    try {
                        connectionListener.onConnectComplete(reconnect);
                    } catch (Exception e) {
                        log.error("Error in connection listener 'onConnectComplete'", e);
                    }
                }
            }

            @Override
            public void authPacketArrived(int reasonCode, MqttProperties properties) {
                log.info("AUTH packet arrived. Reason Code: {}", reasonCode);
            }
        });
    }

    public IMqttAsyncClient getMqttClient() {
        return client;
    }

}
