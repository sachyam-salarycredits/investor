package com.monexo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@JsonPropertyOrder({
"statusCode",
"message",
"data"
})

@Getter
@Setter
@ToString
public class PartnerClientDTO{
    public int statusCode;
    public String message;
    @JsonProperty("data")
    public PartnerClientData data;
}