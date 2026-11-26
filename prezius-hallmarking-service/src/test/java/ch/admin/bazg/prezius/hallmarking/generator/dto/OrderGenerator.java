package ch.admin.bazg.prezius.hallmarking.generator.dto;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.RiskProfile;
import ch.admin.bazg.prezius.common.publicEnum.OrderStatus;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Order;
import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Position;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.jeasy.random.FieldPredicates;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;

@Component
public class OrderGenerator {

    private final EasyRandom randomGenerator;
    private final BusinessPartnerDtoGenerator businessPartnerDtoGenerator = new BusinessPartnerDtoGenerator();
    private final PositionGenerator positionGenerator = new PositionGenerator();

    public OrderGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.excludeField(FieldPredicates.named("id"));
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    /**
     * @return randomized OrderDto object
     */
    public Order generate() {
        return this.generate(null);
    }

    /**
     * @param orderDtoDecorator to allow setting specific values for certain properties
     *
     * @return randomized OrderDto object
     */
    public Order generate(final Consumer<Order> orderDtoDecorator) {
        final Order order = this.randomGenerator.nextObject(Order.class);
        final BusinessPartner orderBusinessPartner = this.businessPartnerDtoGenerator.generate();
        final BusinessPartner intermediaryBusinessPartner = this.businessPartnerDtoGenerator.generate();
        final Position position = this.positionGenerator.generate();

        order.setOffice(ControlOffice.BASC);
        order.setBusinessPartner(orderBusinessPartner);
        order.setIntermediaryBusinessPartner(intermediaryBusinessPartner);
        order.setRiskProfile(RiskProfile.LOW);
        order.setStatus(OrderStatus.DRAFT);
        order.setPositions(List.of(position));

        if(orderDtoDecorator != null) {
            orderDtoDecorator.accept(order);
        }

        return order;
    }
}
