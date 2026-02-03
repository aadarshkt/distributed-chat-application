package com.aadarsh.mqtt.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Context object for MQTT messages.
 * Contains the topic and payload of the message.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MqttMessageContext {

    private String topic;
    private byte[] payload;
}
