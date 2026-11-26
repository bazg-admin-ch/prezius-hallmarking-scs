package ch.admin.bazg.prezius.hallmarking.generator.dto;

import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Complaint;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Function;

@Component
public class ComplaintGenerator {
    public Complaint generate() {
        return this.generate(null);
    }

    public Complaint generate(final Function<Complaint.ComplaintBuilder, Complaint.ComplaintBuilder> decorator) {
        final Complaint.ComplaintBuilder complaintBuilder = Complaint.builder()
                                                                     .complaintId(UUID.randomUUID())
                                                                     .positionId(UUID.randomUUID())
                                                                     .immediateCompliance(true)
                                                                     .contestedBatchCount(0)
                                                                     .contestedPieceCount(0);

        if (decorator != null) {
            return decorator.apply(complaintBuilder).build();
        }
        return complaintBuilder.build();
    }
}
