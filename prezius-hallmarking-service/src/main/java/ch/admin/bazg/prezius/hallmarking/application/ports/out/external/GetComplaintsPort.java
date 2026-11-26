package ch.admin.bazg.prezius.hallmarking.application.ports.out.external;

import ch.admin.bazg.prezius.hallmarking.domain.valueobject.Complaint;

import java.util.List;
import java.util.UUID;

public interface GetComplaintsPort {

    List<Complaint> getAllByOrderId(UUID orderBusinessId);
}
