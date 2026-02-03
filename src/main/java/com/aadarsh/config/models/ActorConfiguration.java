package com.aadarsh.config.models;

import java.util.Map;
import lombok.Data;

/**
 * Configuration model for Actors.
 * Contains settings for RabbitMQ exchange, queue, routing, and concurrency.
 */
@Data
public class ActorConfiguration {
    private String exchange;
    private String routingKey;
    private String queue;
    private boolean durable;
    private boolean autoDelete;
    private Map<String, Object> arguments;
    private String exchangeType;
    private int concurrency = 10;
    private int preFetchCount = 10;
}
