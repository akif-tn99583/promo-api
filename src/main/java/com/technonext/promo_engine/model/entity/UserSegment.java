package com.technonext.promo_engine.model.entity;

import com.technonext.promo_engine.model.entity.base.PublicIdEntity;
import com.technonext.promo_engine.model.enums.SegmentType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "user_segments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"name"}),
        indexes = {
                @Index(name = "idx_segments_active", columnList = "isActive"),
                @Index(name = "idx_segments_type", columnList = "segmentType")
        }
        , schema = "promo")
@Data
@EqualsAndHashCode(callSuper = true)
public class UserSegment extends PublicIdEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "segment_type", nullable = false, length = 50)
    private SegmentType segmentType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "criteria", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> criteria;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "used_for_points", nullable = false)
    private Boolean usedForPoints = false;
}
