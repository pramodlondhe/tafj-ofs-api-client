package com.dnyan.t24.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ResponseBody {
    @JsonProperty("ofsRequest")
    private String ofsRequest;

    @JsonProperty("ofsResponse")
    private String ofsResponse;
}
