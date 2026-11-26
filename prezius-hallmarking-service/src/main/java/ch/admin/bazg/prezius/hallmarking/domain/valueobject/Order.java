package ch.admin.bazg.prezius.hallmarking.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.RiskProfile;
import ch.admin.bazg.prezius.common.publicEnum.OrderStatus;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
public class Order {

    private String id; // businessId
    private UUID orderId;
    private ControlOffice office;
    private BusinessPartner businessPartner;
    private BusinessPartner intermediaryBusinessPartner;
    private RiskProfile riskProfile;
    private OrderStatus status;
    private LocalDateTime creationDate;
    private List<Position> positions;
}
