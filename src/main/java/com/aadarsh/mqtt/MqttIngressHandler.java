package com.aadarsh.mqtt;

import com.aadarsh.mqtt.models.MqttMessageContext;

import com.aadarsh.rmq.ActionMessagePublisher;
import com.aadarsh.rmq.message.TxnMessage;
import com.aadarsh.rmq.message.TxnReplyMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutorService;

/**
 * Handler for incoming MQTT messages.
 * Processes messages and publishes replies to RabbitMQ.
 */
@Slf4j
@Singleton
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class MqttIngressHandler {

    private final ExecutorService workerPool;
    private final ObjectMapper mapper;

    private final ActionMessagePublisher actionMessagePublisher;

    /**
     * Processes an incoming MQTT message.
     * 
     * @param context The context of the MQTT message.
     */
    public void processMessage(MqttMessageContext context) {

        workerPool.submit(() -> {
            try {

                // TODO: Add business logic here (parse payload, db ops, etc)
                var txnMessage = mapper.readValue(context.getPayload(), TxnMessage.class);
                actionMessagePublisher.publish(
                        TxnReplyMessage.builder()
                                .clientId(txnMessage.getClientId())
                                .txnId(txnMessage.getTxnId())
                                .txnAmount(txnMessage.getTxnAmount())
                                .txnType(txnMessage.getTxnType())
                                .calledOut(true)
                                .build());

                log.debug("Finished processing message from topic '{}'", context.getTopic());

            } catch (Exception e) {

                log.error("An unexpected error occurred while processing message from topic '{}'", context.getTopic(),
                        e);
            }
        });
    }
}
