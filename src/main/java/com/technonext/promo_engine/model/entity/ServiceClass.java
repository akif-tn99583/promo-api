package com.technonext.promo_engine.model.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.technonext.promo_engine.model.enums.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "service_class", schema = "promo")
public class ServiceClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;
    private String normalizedName;
    @Enumerated(EnumType.STRING)
    private ServiceType serviceType;
    @Enumerated(EnumType.STRING)
    private ServiceOption serviceOption;
    @Enumerated(EnumType.STRING)
    private ScheduleType scheduleType;
    @Enumerated(EnumType.STRING)
    private TripType tripType;
    @Enumerated(EnumType.STRING)
    private BookingType bookingType;
    @Enumerated(EnumType.STRING)
    private ServiceCategory serviceCategory;
}
