package com.aadarsh.rmq.message;

import com.aadarsh.rmq.ActionType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import javax.validation.constraints.NotEmpty;

/**
 * Base class for all RabbitMQ messages.
 * Contains common fields like action type and client ID.
 */
@Data
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "actionType")
@JsonSubTypes({
        // The name "TXN" now maps from the "@type" property in the JSON
        @JsonSubTypes.Type(value = TxnMessage.class, name = "TXN"),
        @JsonSubTypes.Type(value = TxnReplyMessage.class, name = "TXN_REPLY")
})
@AllArgsConstructor
@NoArgsConstructor
public class BaseRmqMessage {

    @NotNull
    private ActionType actionType;

    @NotEmpty
    private String clientId;

    public BaseRmqMessage(final ActionType actionType) {
        this.actionType = actionType;
    }

    @JsonIgnore
    public String getTopic() {
        return String.format("devices/" + actionType.name() + "/" + clientId);
    }
}
