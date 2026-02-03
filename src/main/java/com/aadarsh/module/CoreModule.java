package com.aadarsh.module;

import akka.actor.ActorRef;
import akka.actor.ActorSystem;
import akka.actor.Props;
import com.aadarsh.AppConfiguration;
import com.aadarsh.config.ConfigManager;
import com.aadarsh.config.impl.ConfigManagerImpl;
import com.aadarsh.core.PublishService;
import com.aadarsh.core.impl.PublishServiceImpl;
import com.aadarsh.health.TemplateHealthCheck;
import com.aadarsh.managed.MqttManager;
import com.aadarsh.managed.RmqManager;
import com.aadarsh.mqtt.MqttConnectionListener;
import com.aadarsh.mqtt.MqttIngressHandler;
import com.aadarsh.mqtt.MqttRebalancer;
import com.aadarsh.mqtt.MqttServiceImpl;
import com.aadarsh.mqtt.SimpleTopicAssignmentService;
import com.aadarsh.mqtt.interfaces.MqttService;
import com.aadarsh.mqtt.models.MqttMessageContext;
import com.aadarsh.resources.PublishResource;
import com.aadarsh.rmq.ActionType;
import com.aadarsh.rmq.MessageHandler;
import com.aadarsh.rmq.actors.ActionMessageDispatcherActor;
import com.aadarsh.rmq.handlers.TnxMessageHandler;
import com.aadarsh.rmq.handlers.TxnReplyMessageHandler;
import com.aadarsh.rmq.message.BaseRmqMessage;
import com.aadarsh.zookeeper.ClusterCoordinator;
import com.google.inject.*;
import com.google.inject.multibindings.MapBinder;
import com.google.inject.name.Named;
import io.dropwizard.setup.Environment;
import lombok.RequiredArgsConstructor;
import org.eclipse.paho.mqttv5.client.IMqttAsyncClient;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

/**
 * Guice module for configuring application bindings.
 */
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class CoreModule extends AbstractModule {

    @Inject
    @Override
    protected void configure() {

        bind(PublishResource.class).in(Scopes.SINGLETON);
        bind(TemplateHealthCheck.class).in(Scopes.SINGLETON);
        bind(PublishService.class).to(PublishServiceImpl.class).in(Scopes.SINGLETON);
        bind(ConfigManager.class).to(ConfigManagerImpl.class).in(Scopes.SINGLETON);

        MapBinder<ActionType, MessageHandler<? extends BaseRmqMessage>> binder = MapBinder.newMapBinder(
                binder(),
                new TypeLiteral<>() {
                },
                new TypeLiteral<>() {
                });

        binder.addBinding(ActionType.TXN).to(TnxMessageHandler.class);
        binder.addBinding(ActionType.TXN_REPLY).to(TxnReplyMessageHandler.class);

        // Bind the main application services as eager singletons
        bind(MqttService.class).to(MqttServiceImpl.class);
        bind(MqttConnectionListener.class).to(SimpleTopicAssignmentService.class);

        // Bind the interfaces to their implementations
        bind(MqttConnectionListener.class).to(SimpleTopicAssignmentService.class);

        bind(MqttRebalancer.class).in(Scopes.SINGLETON);

    }

    @Singleton
    @Provides
    public RmqManager provideRmqManager(AppConfiguration appConfiguration) {
        return new RmqManager(appConfiguration.getRmqConfiguration());
    }

    @Provides
    @Singleton
    public ActorSystem provideActorSystem() {
        return ActorSystem.create("rmq-actor-system");
    }

    @Provides
    @Singleton
    public ActorRef provideActionMessageDispatcherActor(
            ActorSystem actorSystem,
            Map<ActionType, MessageHandler<? extends BaseRmqMessage>> handlers,
            ConfigManager configManager) {
        return actorSystem.actorOf(Props.create(ActionMessageDispatcherActor.class, handlers, configManager),
                "actionMessageDispatcherActor");
    }

    /**
     * Provides the raw, connected IMqttAsyncClient to the application.
     * This is the factory method. Guice will run this when a dependency asks for an
     * IMqttAsyncClient.
     * It depends on the MqttManager, ensuring the manager is created and started
     * first.
     */
    @Provides
    @Singleton
    public IMqttAsyncClient provideMqttClient(final MqttManager manager) {
        return manager.getMqttClient();
    }

    /**
     * Provides the message consumer logic from the MqttIngressHandler.
     * This allows us to inject the specific functional interface implementation.
     */
    @Provides
    @Singleton
    @Named("IngressMessageConsumer")
    public Consumer<MqttMessageContext> provideMessageConsumer(MqttIngressHandler ingressHandler) {
        return ingressHandler::processMessage;
    }

    /**
     * Creates a dedicated, managed thread pool for processing incoming MQTT
     * messages.
     */

    @Provides
    @Singleton
    public ExecutorService provideIngressExecutor(Environment environment, AppConfiguration appConfiguration) {
        return environment.lifecycle()
                .executorService("mqtt-ingress-worker-%d")
                .maxThreads(appConfiguration.getMqttConfig().getIngressConcurrency())
                .build();
    }

    @Provides
    @Singleton
    public ClusterCoordinator providesClusterCoordinator(MqttRebalancer mqttRebalancer, ConfigManager configManager) {
        return new ClusterCoordinator(mqttRebalancer, configManager);
    }
}
