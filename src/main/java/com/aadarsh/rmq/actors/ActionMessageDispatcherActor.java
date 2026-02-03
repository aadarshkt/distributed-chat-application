package com.aadarsh.rmq.actors;

import akka.actor.AbstractActor;
import akka.actor.ActorRef;
import akka.actor.Props;
import akka.routing.RoundRobinPool;
import com.aadarsh.config.ConfigManager;
import com.aadarsh.rmq.message.BaseRmqMessage;
import com.google.inject.Inject;

import lombok.RequiredArgsConstructor;
import java.util.HashMap;
import java.util.Map;
import com.aadarsh.rmq.ActionMessageHandlerActor;
import com.aadarsh.rmq.ActionType;
import com.aadarsh.rmq.MessageHandler;

import lombok.extern.slf4j.Slf4j;

/**
 * Actor that dispatches messages to appropriate handlers based on ActionType.
 * Manages a pool of worker actors for each action type.
 */
@Slf4j
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class ActionMessageDispatcherActor extends AbstractActor {

    Map<ActionType, ActorRef> actionMessagePublisherMap = new HashMap<>();

    private final Map<ActionType, MessageHandler<? extends BaseRmqMessage>> handlers;
    private final ConfigManager configManager;

    public static Props props(Map<ActionType, MessageHandler<? extends BaseRmqMessage>> handlers,
            final ConfigManager configManager) {
        return Props.create(ActionMessageDispatcherActor.class,
                () -> new ActionMessageDispatcherActor(handlers, configManager));
    }

    @Override
    public Receive createReceive() {
        return receiveBuilder()
                .match(BaseRmqMessage.class, message -> {

                    ActionType type = message.getActionType();

                    log.info("Received message: {} of type: {}", message, type);

                    ActorRef handler = actionMessagePublisherMap.computeIfAbsent(type, at -> {

                        log.info("Creating new handler for action type: {}", at);
                        MessageHandler<? extends BaseRmqMessage> messageHandler = this.handlers.get(at);
                        var actorConfig = configManager.getActorConfiguration(at);
                        log.debug("Message handler: {}", messageHandler);
                        log.debug("Boolean vlaue : {}",
                                messageHandler.getMessageType().isAssignableFrom(message.getClass()));
                        log.debug("Message type: {}", message.getClass());
                        log.debug("Message handler type: {}", messageHandler.getMessageType());

                        // 2. Create the Props for the actual worker
                        Props workerProps = ActionMessageHandlerActor.props(at, messageHandler);

                        // 3. WRAP it in a RoundRobinPool
                        return getContext().actorOf(
                                new RoundRobinPool(actorConfig.getConcurrency()).props(workerProps),
                                "handler-" + at.name());

                    });

                    if (handler != null) {
                        log.debug("Sending message to handler: {}", handler);
                        handler.tell(message, getSelf());
                    } else {
                        log.warn("Message of type {} dropped due to missing handler",
                                message.getClass().getSimpleName());
                    }

                })
                .build();
    }
}
