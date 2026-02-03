package com.aadarsh.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Builder;
import lombok.Data;

/**
 * Generic response wrapper for API responses.
 * 
 * @param <T> The type of data contained in the response.
 */
@Data
@Builder
public class GenericResponse<T> {

    @JsonProperty("statusCode")
    private int statusCode;

    @JsonProperty("errorMessage")
    private String errorMessage;

    @JsonProperty("errorDetails")
    private String errorDetails;

    @JsonProperty("data")
    private T data;
}
