package com.aadarsh.config.models;

import java.time.Duration;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * Configuration model for MQTT connection.
 * Includes broker URL, credentials, and connection settings.
 */
@Data
public class MqttConfig {

    @NotEmpty
    private String brokerUrl;

    @NotEmpty
    private String clientId;

    @NotEmpty
    private String username;

    @NotEmpty
    private String password;

    private boolean automaticReconnect = true;

    private boolean cleanSession = true;

    private int ingressConcurrency = 20;

    private Duration connectionTimeout = Duration.ofSeconds(30);
}
