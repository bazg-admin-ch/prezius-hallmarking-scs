package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarkingdetail;

import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder(toBuilder = true)
record HallmarkingPositionDetailResponseDto(
        UUID id,
        UUID orderId,
        String orderBusinessId,
        int positionNumber,
        GoodsType goodsType,
        int batchCount,
        int pieceCount,
        boolean hasSilver,
        boolean hasGold,
        boolean hasPlatinum,
        boolean hasPalladium,
        Hallmarking.HallmarkingType hallmarkingType,
        Hallmarking.HallmarkingMethod hallmarkingMethod,
        boolean hallmarkingDone,
        List<HallmarkingListItemDto> hallmarkings) {

    @Builder(toBuilder = true)
    record HallmarkingListItemDto(UUID id,
                                  Hallmarking.HallmarkingType hallmarkingType,
                                  Hallmarking.HallmarkingMethod hallmarkingMethod,
                                  String hallmarkingToolReference) {}
}
