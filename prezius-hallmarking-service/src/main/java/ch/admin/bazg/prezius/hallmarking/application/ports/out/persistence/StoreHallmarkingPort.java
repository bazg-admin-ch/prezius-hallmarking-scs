package ch.admin.bazg.prezius.hallmarking.application.ports.out.persistence;

import ch.admin.bazg.prezius.hallmarking.domain.Hallmarking;

public interface StoreHallmarkingPort {

    Hallmarking store(Hallmarking hallmarking);
}
