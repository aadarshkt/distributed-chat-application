package com.aadarsh.config.impl;

import com.aadarsh.config.ConfigManager;
import com.aadarsh.config.models.MqttConfig;
import com.aadarsh.config.models.RmqConfiguration;
import com.aadarsh.config.models.ZookeeperConfig;
import com.aadarsh.rmq.ActionType;
import com.google.inject.Inject;
import com.aadarsh.config.models.ActorConfiguration;
import java.util.Map;
import com.aadarsh.AppConfiguration;
import lombok.Data;
import lombok.RequiredArgsConstructor;

/**
 * Implementation of ConfigManager.
 * Uses AppConfiguration to retrieve configuration details.
 */
@Data
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class ConfigManagerImpl implements ConfigManager {

    private final AppConfiguration appConfiguration;

    /**
     * {@inheritDoc}
     */
    @Override
    public RmqConfiguration getRmqConfiguration() {
        return appConfiguration.getRmqConfiguration();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Map<ActionType, ActorConfiguration> getActorsConfig() {
        return appConfiguration.getActorsConfig();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public MqttConfig getMqttConfig() {
        return appConfiguration.getMqttConfig();
    }

    @Override
    public ZookeeperConfig getZookeeperConfig() {
        return appConfiguration.getZookeeperConfig();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ActorConfiguration getActorConfiguration(final ActionType actionType) {
        return appConfiguration.getActorsConfig().get(actionType);
    }
}
