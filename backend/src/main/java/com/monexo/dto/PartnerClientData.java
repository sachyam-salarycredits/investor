package com.monexo.dto;

import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/*@JsonPropertyOrder({
"totalClients",
"Refferes"
})
*/

@Getter
@Setter
@ToString
public class PartnerClientData {
	 	public int totalClients;
	    @JsonProperty("Refferes")
	    public List<Reffer> refferes = new ArrayList<Reffer>();
    
}