package com.aadarsh.rmq;

import akka.actor.ActorRef;
import com.aadarsh.config.ConfigManager;
import com.aadarsh.config.models.ActorConfiguration;
import com.aadarsh.managed.RmqManager;
import com.aadarsh.rmq.message.BaseRmqMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.DefaultConsumer;
import com.rabbitmq.client.Envelope;
import io.dropwizard.lifecycle.Managed;
import io.swagger.v3.core.util.Json;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import akka.actor.ActorSystem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import ru.vyarus.dropwizard.guice.module.installer.order.Order;

/**
 * Managed class for setting up and managing RabbitMQ consumers.
 * Handles parallel consumer setup based on configuration.
 */
@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Inject))
@Order(20)
public class RmqConsumerManager implements Managed {

    private final RmqManager rmqManager;
    private final ConfigManager configManager;
    private final ActorRef actionMessageDispatcherActor;
    private final ActorSystem actorSystem;

    // Keep track of all channels to close them later
    private final List<Channel> activeChannels = new ArrayList<>();
    private final ObjectMapper objectMapper = Json.mapper();

    @Override
    public void start() throws Exception {
        log.info("Starting RmqConsumerManager...");

        // No single channel here anymore. We create them per consumer.

        for (ActionType actionType : ActionType.values()) {
            try {
                val actorConfig = configManager.getActorConfiguration(actionType);
                if (actorConfig != null) {

                    // --- PARALLEL CONSUMER SETUP ---
                    int consumers = actorConfig.getConcurrency();

                    log.info("Spawning {} RabbitMQ consumers for ActionType: {}", consumers, actionType);

                    for (int i = 0; i < consumers; i++) {
                        setupConsumerForType(actorConfig, actionType, i);
                    }

                } else {
                    log.warn("No RMQ configuration found for ActionType: {}", actionType);
                }
            } catch (Exception e) {
                log.error("Failed to set up consumer for ActionType: {}", actionType, e);
            }
        }
        log.info("RmqConsumerManager started successfully.");
    }

    private void setupConsumerForType(ActorConfiguration actorConfig, ActionType actionType, int consumerIndex)
            throws IOException {

        // 1. Create a NEW Channel for this specific consumer (Maximum Throughput)
        // Sharing 1 channel for 10 consumers acts as a bottleneck.
        Channel consumerChannel = rmqManager.getConnection().createChannel();
        activeChannels.add(consumerChannel);

        // Declare exchange/queue (Idempotent - safe to call multiple times)
        if (consumerIndex == 0) {
            // Only log topology setup once to keep logs clean
            log.info("Declaring topology for Queue: {}", actorConfig.getQueue());
        }

        consumerChannel.exchangeDeclare(actorConfig.getExchange(), actorConfig.getExchangeType(),
                actorConfig.isDurable());
        consumerChannel.queueDeclare(actorConfig.getQueue(), actorConfig.isDurable(), false, actorConfig.isAutoDelete(),
                actorConfig.getArguments());
        consumerChannel.queueBind(actorConfig.getQueue(), actorConfig.getExchange(), actorConfig.getRoutingKey());

        // 2. Set QoS Prefetch
        // Since this is ONE consumer, a prefetch of 10-20 is usually good to keep the
        // internal buffer full.
        consumerChannel.basicQos(actorConfig.getPreFetchCount());

        // Create the consumer callback
        DefaultConsumer consumer = new DefaultConsumer(consumerChannel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties,
                    byte[] body) throws IOException {
                // This now runs on a thread form the RabbitMQ Consumer Thread Pool.
                // Since we have multiple consumers, we now have multiple threads doing this
                // JSON parsing concurrently!

                String messageBody = new String(body, "UTF-8");
                try {
                    // DESERIALIZATION HAPPENS PARALLEL NOW
                    Class<? extends BaseRmqMessage> msgClass = getMessageClassForType(actionType);
                    BaseRmqMessage message = objectMapper.readValue(messageBody, msgClass);

                    if (message.getActionType() != actionType) {
                        consumerChannel.basicAck(envelope.getDeliveryTag(), false);
                        return;
                    }

                    // Forward to the Router Actor
                    actionMessageDispatcherActor.tell(message, ActorRef.noSender());

                    consumerChannel.basicAck(envelope.getDeliveryTag(), false);

                } catch (Exception e) {
                    log.error("Error processing message", e);
                    consumerChannel.basicNack(envelope.getDeliveryTag(), false, false);
                }
            }
        };

        // Start consuming
        String consumerTag = consumerChannel.basicConsume(actorConfig.getQueue(), false, consumer);
        log.info("Started Consumer {}/{} for Queue: {}", consumerIndex + 1, actorConfig.getConcurrency(),
                actorConfig.getQueue());
    }

    // Helper to map Enum to Class (You need to implement this logic based on your
    // project structure)
    private Class<? extends BaseRmqMessage> getMessageClassForType(ActionType type) {
        // Ideally, add a field 'classType' to your ActionType Enum.
        // For now, assuming:
        switch (type) {
            case TXN_REPLY:
                return com.aadarsh.rmq.message.TxnReplyMessage.class;
            case TXN:
                return com.aadarsh.rmq.message.TxnMessage.class;
            default:
                return BaseRmqMessage.class;
        }
    }

    @Override
    public void stop() throws Exception {
        log.info("Stopping RmqConsumerManager...");
        for (Channel ch : activeChannels) {
            if (ch != null && ch.isOpen()) {
                try {
                    ch.close();
                } catch (Exception e) {
                    log.warn("Error closing channel", e);
                }
            }
        }
        activeChannels.clear();
        log.info("RmqConsumerManager stopped.");
    }
}