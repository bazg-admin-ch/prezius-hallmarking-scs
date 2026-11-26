package ch.admin.bazg.prezius.hallmarking.domain.valueobject;

import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record Complaint(UUID complaintId,
                        UUID positionId,
                        Boolean immediateCompliance,
                        Integer contestedBatchCount,
                        Integer contestedPieceCount) {}
