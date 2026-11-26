package ch.admin.bazg.prezius.hallmarking.application.ports.in.query;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;

import java.util.List;

public interface GetHallmarkingsByOrderBusinessIdQuery {

    List<Hallmarking> process(String orderBusinessId);
}
