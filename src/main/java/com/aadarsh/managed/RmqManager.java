package com.aadarsh.managed;

import com.aadarsh.config.models.RmqConfiguration;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import io.dropwizard.lifecycle.Managed;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.vyarus.dropwizard.guice.module.installer.order.Order;

import com.google.inject.Inject;

/**
 * Managed class for the RabbitMQ connection.
 * Handles connection creation and closure.
 */
@Slf4j
@Data
@RequiredArgsConstructor(onConstructor = @__(@Inject))
@Order(10)
public class RmqManager implements Managed {

    private final ConnectionFactory connectionFactory;
    private Connection connection;

    public RmqManager(RmqConfiguration configuration) {
        this.connectionFactory = new ConnectionFactory();
        this.connectionFactory.setHost(configuration.getHost());
        this.connectionFactory.setPort(configuration.getPort());
        this.connectionFactory.setUsername(configuration.getUsername());
        this.connectionFactory.setPassword(configuration.getPassword());
        this.connectionFactory.setVirtualHost(configuration.getVirtualHost());

    }

    @Override
    public void start() throws Exception {
        connection = connectionFactory.newConnection();
        System.out.println("RmqManager started");
    }

    @Override
    public void stop() throws Exception {
        log.info("Stopping RmqManager and closing connection.");
        if (connection != null && connection.isOpen()) {
            connection.close();
        }
    }

}
