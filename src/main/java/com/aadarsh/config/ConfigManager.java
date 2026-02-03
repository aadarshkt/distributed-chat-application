package com.aadarsh.config;

import java.util.Map;

import com.aadarsh.config.models.ActorConfiguration;
import com.aadarsh.config.models.MqttConfig;
import com.aadarsh.config.models.RmqConfiguration;
import com.aadarsh.config.models.ZookeeperConfig;
import com.aadarsh.rmq.ActionType;

/**
 * Interface for managing application configurations.
 * Provides access to RMQ, Actor, and MQTT configurations.
 */
public interface ConfigManager {

    /**
     * Retrieves the RMQ configuration.
     * 
     * @return RmqConfiguration object.
     */
    RmqConfiguration getRmqConfiguration();

    /**
     * Retrieves the configuration for a specific actor based on action type.
     * 
     * @param actionType The action type for the actor.
     * @return ActorConfiguration object.
     */
    ActorConfiguration getActorConfiguration(final ActionType actionType);

    /**
     * Retrieves the map of all actor configurations.
     * 
     * @return Map of ActionType to ActorConfiguration.
     */
    Map<ActionType, ActorConfiguration> getActorsConfig();

    /**
     * Retrieves the MQTT configuration.
     * 
     * @return MqttConfig object.
     */
    MqttConfig getMqttConfig();

    /**
     * Retrieves the Zookeeper configuration.
     *
     * @return ZookeeperConfig object.
     */
    ZookeeperConfig getZookeeperConfig();

}
