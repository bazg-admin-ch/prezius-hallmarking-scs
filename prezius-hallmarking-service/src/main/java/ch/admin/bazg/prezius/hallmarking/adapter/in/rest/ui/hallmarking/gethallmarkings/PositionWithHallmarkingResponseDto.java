package ch.admin.bazg.prezius.hallmarking.adapter.in.rest.ui.hallmarking.gethallmarkings;

import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;
import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
record PositionWithHallmarkingResponseDto(
        UUID id,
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
        int singleMechanicalHallmarkingCount,
        int doubleMechanicalHallmarkingCount,
        int singleLaserHallmarkingCount,
        int doubleLaserHallmarkingCount,
        boolean hallmarkable) {}
