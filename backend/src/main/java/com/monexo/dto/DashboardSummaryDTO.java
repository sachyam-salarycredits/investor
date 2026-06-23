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

@Setter
@Getter
@ToString
public class DashboardSummaryDTO {
	public int statusCode;
    public String message;
    @JsonProperty("data")
	public DashBoardSummeryData data;
}

