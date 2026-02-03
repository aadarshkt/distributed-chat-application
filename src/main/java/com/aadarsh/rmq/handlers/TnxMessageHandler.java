package com.aadarsh.rmq.handlers;

import com.aadarsh.mqtt.interfaces.MqttService;
import com.aadarsh.rmq.MessageHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import com.aadarsh.rmq.message.TxnMessage;
import lombok.RequiredArgsConstructor;
import com.google.inject.Inject;

/**
 * Handler for Transaction messages.
 * Publishes the message to MQTT.
 */
@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Inject))
@Singleton
public class TnxMessageHandler implements MessageHandler<TxnMessage> {

    private final MqttService mqttService;
    private final ObjectMapper objectMapper;

    @Override
    public void handle(TxnMessage message) {
        log.info("Handling tnx message: {}", message);
        try {
            mqttService.publish(
                    message.getTopic(),
                    objectMapper.writeValueAsString(message),
                    message.getActionType().getQos());
        } catch (Exception e) {
            log.error("Recieved Exception During publishing MqttMessage ", e);
            throw new RuntimeException(e);
        }

    }

    @Override
    public Class<TxnMessage> getMessageType() {
        return TxnMessage.class;
    }
}