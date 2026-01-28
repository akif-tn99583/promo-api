package com.technonext.promo_engine.model.dto.request;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.promo_engine.model.enums.ServiceType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ZoneData {

	@JsonProperty("zone_city_country_responses")
	@Schema(description = "List of zone, city and country responses grouped by service type")
	private List<ZoneCityCountryResponse> zoneCityCountryResponses;

	@JsonProperty("stoppage_order")
	@Schema(description = "Order of stoppage for this zone configuration")
	private Integer stoppageOrder;

	// -------------------------------------------------------------------------
	// Inner DTOs
	// -------------------------------------------------------------------------

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	@Schema(description = "Zone, city and country information for a specific service type")
	public static class ZoneCityCountryResponse {

		@JsonProperty("service_type")
		@Schema(description = "Service type such as CAR, BIKE, CNG")
		private ServiceType serviceType;

		@JsonProperty("country")
		@Schema(description = "Geofence information of the country")
		private CountryDTO country;

		@JsonProperty("city")
		@Schema(description = "Geofence information of the city")
		private CityDTO city;

		@JsonProperty("zone_list")
		@Schema(description = "List of zones under the city")
		private List<ZoneDTO> zoneList;
	}

	// -------------------------------------------------------------------------
	// Base Geofence DTO
	// -------------------------------------------------------------------------

	@Data
	@SuperBuilder
	@NoArgsConstructor
	@AllArgsConstructor
	@Schema(description = "Base geofence information")
	public static abstract class Geofence {

		@JsonProperty("id")
		private Long id;

		@JsonProperty("name")
		private String name;

		@JsonProperty("code")
		private String code;
	}

	// -------------------------------------------------------------------------
	// Country DTO
	// -------------------------------------------------------------------------

	@Data
	@SuperBuilder
	@NoArgsConstructor
	@AllArgsConstructor
	@Schema(description = "Country geofence information")
	public static class CountryDTO extends Geofence {

		@JsonProperty("dialing_code")
		@Schema(description = "Country dialing code")
		private String dialingCode;
	}

	// -------------------------------------------------------------------------
	// City DTO
	// -------------------------------------------------------------------------

	@Data
	@SuperBuilder
	@NoArgsConstructor
	@AllArgsConstructor
	@Schema(description = "City geofence information")
	public static class CityDTO extends Geofence {

		@JsonProperty("global_code")
		@Schema(description = "Global city code")
		private String globalCode;
	}

	// -------------------------------------------------------------------------
	// Zone DTO
	// -------------------------------------------------------------------------

	@Data
	@SuperBuilder
	@NoArgsConstructor
	@Schema(description = "Zone geofence information")
	public static class ZoneDTO extends Geofence {
	}

}