package ch.admin.bazg.prezius.hallmarking.domain;

import ch.admin.bazg.prezius.common.audit.AuditMetadata;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "hallmarking")
@SQLDelete(sql =
        "UPDATE hallmarking SET deletion_date = now() WHERE id = ?")
@SQLRestriction("deletion_date is null")
@EntityListeners(AuditingEntityListener.class)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@Builder(toBuilder = true)
public class Hallmarking {

    public enum HallmarkingType { SINGLE_SWISS, SINGLE_INTERNATIONAL, DOUBLE }
    public enum HallmarkingMethod { MECHANICAL, LASER, BOTH }

    @Id
    private final UUID id = UUID.randomUUID();

    @Enumerated(EnumType.STRING)
    private HallmarkingType hallmarkingType;

    @Enumerated(EnumType.STRING)
    private HallmarkingMethod hallmarkingMethod;

    private String hallmarkingToolReference;

    private LocalDateTime creationDate;
    @Setter
    private LocalDateTime deletionDate;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "position_context_id", nullable = false)
    @Setter
    private PositionContext positionContext;

    @Getter
    @Setter
    @Embedded
    private AuditMetadata auditMetadata = new AuditMetadata();

    public static Hallmarking createNew(
            final HallmarkingType hallmarkingType,
            final HallmarkingMethod hallmarkingMethod,
            final String hallmarkingToolReference,
            final PositionContext positionContext
    ) {
        return new Hallmarking(
                hallmarkingType,
                hallmarkingMethod, hallmarkingToolReference,
                LocalDateTime.now(), null,
                positionContext, new AuditMetadata()
        );
    }

    public void update(final HallmarkingType hallmarkingType,
                       HallmarkingMethod hallmarkingMethod,
                       String hallmarkingToolReference) {
        this.hallmarkingType = hallmarkingType;
        this.hallmarkingMethod = hallmarkingMethod;
        this.hallmarkingToolReference = hallmarkingToolReference;
    }
}
