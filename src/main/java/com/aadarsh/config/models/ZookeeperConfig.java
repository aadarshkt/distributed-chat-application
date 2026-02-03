package com.aadarsh.config.models;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
public class ZookeeperConfig {
    @NotEmpty
    public String connectString;

    @NotEmpty
    public String namespace;

    @NotNull
    @Min(1)
    public Integer sessionTimeoutMs;
}
