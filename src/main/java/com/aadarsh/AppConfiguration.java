package com.aadarsh;

import com.aadarsh.config.models.ZookeeperConfig;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.dropwizard.Configuration;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import javax.annotation.Nullable;
import javax.validation.constraints.NotEmpty;
import com.aadarsh.config.models.ActorConfiguration;
import com.aadarsh.config.models.MqttConfig;
import com.aadarsh.config.models.RmqConfiguration;
import com.aadarsh.rmq.ActionType;
import in.vectorpro.dropwizard.swagger.SwaggerBundleConfiguration;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class AppConfiguration extends Configuration {

    @Valid
    @NotEmpty
    private String template;

    @Valid
    @Nullable
    private String defaultName = "Thor";

    @Valid
    @NotNull
    private SwaggerBundleConfiguration swagger;

    @Valid
    @NotNull
    private RmqConfiguration rmqConfiguration;

    @Valid
    @NotNull
    private Map<ActionType, ActorConfiguration> actorsConfig;

    @Valid
    @NotNull
    @JsonProperty
    private MqttConfig mqttConfig;

    @Valid
    @NotNull
    @JsonProperty
    private ZookeeperConfig zookeeperConfig;
}
