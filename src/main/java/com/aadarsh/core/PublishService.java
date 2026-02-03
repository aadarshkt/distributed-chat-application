package com.aadarsh.core;

import com.aadarsh.rmq.message.BaseRmqMessage;

/**
 * Service interface for publishing messages.
 */
public interface PublishService {
    /**
     * Publishes a message to the underlying messaging system.
     * 
     * @param message The message to publish.
     */
    void publish(BaseRmqMessage message);
}
