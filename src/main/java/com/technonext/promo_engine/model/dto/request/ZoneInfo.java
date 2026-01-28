package com.technonext.promo_engine.model.dto.request;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ZoneInfo{

	@JsonProperty("drop")
	private ZoneData drop;

	@JsonProperty("source_location")
	private ZoneData sourceLocation;

	@JsonProperty("stoppages")
	private List<ZoneData> stoppages;

	@JsonProperty("destination")
	private ZoneData destination;

	@JsonProperty("pickup")
	private ZoneData pickup;

}