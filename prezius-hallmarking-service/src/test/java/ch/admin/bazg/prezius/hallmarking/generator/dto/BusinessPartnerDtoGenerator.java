package ch.admin.bazg.prezius.hallmarking.generator.dto;

import ch.admin.bazg.prezius.hallmarking.domain.valueobject.BusinessPartner;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.jeasy.random.FieldPredicates;

import java.util.function.Consumer;

public class BusinessPartnerDtoGenerator {

    private final EasyRandom randomGenerator;

    public BusinessPartnerDtoGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.excludeField(FieldPredicates.named("id"));
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    /**
     * @return randomized OrderBusinessPartnerDto object
     */
    public BusinessPartner generate() {
        return this.generate(null);
    }

    /**
     * @param businessPartnerDecorator to allow setting specific values for certain properties
     *
     * @return randomized OrderBusinessPartnerDto object
     */
    public BusinessPartner generate(final Consumer<BusinessPartner> businessPartnerDecorator) {
        final BusinessPartner orderBusinessPartner = this.randomGenerator.nextObject(BusinessPartner.class);
        orderBusinessPartner.setName("BusinessPartnerName");

        if(businessPartnerDecorator != null) {
            businessPartnerDecorator.accept(orderBusinessPartner);
        }

        return orderBusinessPartner;
    }
}
