package ch.admin.bazg.prezius.hallmarking.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Position {

    private UUID id;
    private UUID orderId;
    private String orderBusinessId;
    private int batchCount;
    private int number;
    private GoodsType goodsType;
    @JsonAlias("ag")
    private boolean silver;
    @JsonAlias("au")
    private boolean gold;
    @JsonAlias("pl")
    private boolean platinum;
    @JsonAlias("pd")
    private boolean palladium;
    private int pieceCount;
    private String tool;

    private boolean formalExamDone;
    private boolean materialExamDone;
    private boolean validationDone;
    private boolean complaintResolved;
    private boolean hallmarkingDone;
}
