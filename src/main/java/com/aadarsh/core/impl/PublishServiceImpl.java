package com.aadarsh.core.impl;

import com.aadarsh.core.PublishService;
import com.aadarsh.rmq.ActionMessagePublisher;
import com.aadarsh.rmq.message.BaseRmqMessage;

import lombok.RequiredArgsConstructor;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

/**
 * Implementation of PublishService.
 * Publishes messages to RabbitMQ using ActionMessagePublisher.
 */
@RequiredArgsConstructor(onConstructor = @__(@Inject))
@Slf4j
public class PublishServiceImpl implements PublishService {

    private final ActionMessagePublisher actionMessagePublisher;

    /**
     * {@inheritDoc}
     */
    @Override
    public void publish(BaseRmqMessage message) {
        try {
            actionMessagePublisher.publish(message);
        } catch (IOException e) {
            log.error("Error Occured During Publishing Message : {}, to Rmq", message, e);
            throw new RuntimeException(e);
        }
    }
}
