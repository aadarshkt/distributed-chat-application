package com.aadarsh.rmq;

import com.aadarsh.rmq.message.BaseRmqMessage;

/**
 * Interface for handling RabbitMQ messages.
 * 
 * @param <T> The type of message handled.
 */
public interface MessageHandler<T extends BaseRmqMessage> {
    void handle(T message);

    Class<T> getMessageType();
}
