package com.aadarsh.resources;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

import com.aadarsh.rmq.message.BaseRmqMessage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import com.aadarsh.core.PublishService;
import com.aadarsh.models.GenericResponse;
import com.google.inject.Inject;

@Path("/publish")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Publish Resource", description = "Publish Resource")
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class PublishResource {

    private final PublishService publishService;

    @POST
    @Operation(summary = "Publish Message", description = "Publish Message to RMQ/MQTT")
    @ApiResponse(responseCode = "200", description = "Message Published")
    public GenericResponse<Object> publishMessage(
            BaseRmqMessage message
    ) {


        publishService.publish(message);

        return GenericResponse.builder()
            .statusCode(200)
            .data(String.format("Message Published for ClientId : %s and type: %s", message.getClientId(), message.getActionType()))
            .build();
    }
}