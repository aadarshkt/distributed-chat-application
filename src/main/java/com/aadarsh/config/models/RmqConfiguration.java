package com.aadarsh.config.models;

import lombok.Data;

/**
 * Configuration model for RabbitMQ connection.
 * Includes host, port, credentials, and virtual host settings.
 */
@Data
public class RmqConfiguration {

    private String host;
    private int port;
    private String username;
    private String password;
    private String virtualHost;
    private String exchange;
    private String routingKey;

}
