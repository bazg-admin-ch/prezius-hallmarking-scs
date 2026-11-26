package ch.admin.bazg.prezius.hallmarking.domain;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "position_context")
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PositionContext {

    @Id
    private UUID positionId;

    private UUID orderId;
    private String orderBusinessId;
    @Enumerated(EnumType.STRING)
    private ControlOffice controlOffice;
    private LocalDateTime creationDate = LocalDateTime.now();

    @OneToMany(mappedBy = "positionContext")
    private List<Hallmarking> hallmarkings = new ArrayList<>();

    public static PositionContext createNew(
            final UUID positionId,
            final UUID orderId,
            final String orderBusinessId,
            final ControlOffice controlOffice
    ) {
        return new PositionContext(
                positionId, orderId,
                orderBusinessId, controlOffice,
                LocalDateTime.now(), new ArrayList<>()
        );
    }

    void setHallmarkings(List<Hallmarking> hallmarkings) {
        this.hallmarkings = hallmarkings;
    }
}
