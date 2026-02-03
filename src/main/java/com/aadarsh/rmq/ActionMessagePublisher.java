package com.aadarsh.rmq;

import com.aadarsh.config.ConfigManager;
import com.aadarsh.managed.RmqManager;
import com.aadarsh.rmq.message.BaseRmqMessage;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.rabbitmq.client.Channel;
import io.dropwizard.lifecycle.Managed;
import io.swagger.v3.core.util.Json;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import java.io.IOException;

/**
 * A high-throughput, managed RabbitMQ publisher.
 * This class implements Dropwizard's Managed interface to ensure that all
 * expensive
 * topology setup (exchanges, queues, bindings) is performed only ONCE at
 * application startup.
 * It uses a single, long-lived channel for all publish operations, dramatically
 * increasing performance.
 */
@Singleton
@Slf4j
public class ActionMessagePublisher implements Managed {

    private final RmqManager rmqManager;
    private final ConfigManager configManager;

    private ThreadLocal<Channel> channelPool;

    @Inject
    public ActionMessagePublisher(RmqManager rmqManager, ConfigManager configManager) {
        this.rmqManager = rmqManager;
        this.configManager = configManager;
    }

    @Override
    public void start() throws Exception {
        log.info("Starting ActionMessagePublisher...");

        log.info("Starting HighThroughputActionMessagePublisher...");

        // Initialize the ThreadLocal channel pool.
        // When a thread calls .get() for the first time, this supplier will be invoked
        // for it.
        this.channelPool = ThreadLocal.withInitial(() -> {
            try {
                log.info("Creating a new RMQ channel for thread: {}", Thread.currentThread().getName());
                return rmqManager.getConnection().createChannel();
            } catch (IOException e) {
                log.error("Failed to create a new channel for the thread pool.", e);
                throw new RuntimeException("Failed to create RMQ channel", e);
            }
        });

        try (Channel setupChannel = rmqManager.getConnection().createChannel()) {

            log.info("Declaring all RMQ topologies at startup...");

            for (ActionType actionType : ActionType.values()) {
                val actorConfig = configManager.getActorConfiguration(actionType);

                for (int i = 0; i < actorConfig.getConcurrency(); i++) {

                }
                if (actorConfig != null) {
                    log.info("Declaring topology for action type: {}", actionType);

                    // Declare exchange
                    setupChannel.exchangeDeclare(
                            actorConfig.getExchange(),
                            actorConfig.getExchangeType(),
                            actorConfig.isDurable());

                    // Declare queue
                    setupChannel.queueDeclare(
                            actorConfig.getQueue(),
                            actorConfig.isDurable(),
                            false,
                            actorConfig.isAutoDelete(),
                            actorConfig.getArguments());

                    // Bind queue to exchange
                    setupChannel.queueBind(
                            actorConfig.getQueue(),
                            actorConfig.getExchange(),
                            actorConfig.getRoutingKey());
                }
            }
            log.info("All RMQ topologies declared successfully.");

        } catch (IOException e) {
            log.error("Failed to start publisher and declare RMQ topology.", e);
            throw e;
        }
    }

    /**
     * This is the new, high-performance publish method.
     * It reuses the existing channel and only performs the basicPublish command.
     */
    public void publish(final BaseRmqMessage message) throws IOException {
        Channel channel = channelPool.get();

        if (channel == null || !channel.isOpen()) {
            throw new IOException("RMQ channel is not open. Cannot publish message.");
        }

        val actorConfig = configManager.getActorConfiguration(message.getActionType());
        val routingKey = actorConfig.getRoutingKey();
        val messageJson = Json.mapper().writeValueAsString(message);

        log.debug("Publishing message to exchange: {} with routing key: {}", actorConfig.getExchange(), routingKey);

        channel.basicPublish(actorConfig.getExchange(), routingKey, null, messageJson.getBytes());
    }

    @Override
    public void stop() throws Exception {
        log.info("Stopping ActionMessagePublisher...");
        if (channelPool != null) {
            channelPool.remove();
        }
    }
}
