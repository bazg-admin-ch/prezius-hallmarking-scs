package ch.admin.bazg.prezius.hallmarking.domain;

import ch.admin.bazg.prezius.hallmarking.adapter.out.jpa.PositionContextRepository;
import ch.admin.bazg.prezius.hallmarking.adapter.out.jpa.HallmarkingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Component
public class StorageHelper {

    private final HallmarkingRepository hallmarkingRepository;
    private final PositionContextRepository positionContextRepository;

    @Transactional
    public PositionContext store(final PositionContext positionContext) {
        if (positionContext == null){
            return null;
        }

        final List<Hallmarking> notStoredHallmarkings = positionContext.getHallmarkings();
        positionContext.setHallmarkings(List.of());
        final PositionContext storedPositionContext = this.positionContextRepository.save(positionContext);
        final List<Hallmarking> storedHallmarkings = notStoredHallmarkings
                .stream()
                .map(hallmarking -> {
                    hallmarking.setPositionContext(storedPositionContext);
                    return this.store(hallmarking);
                })
                .collect(Collectors.toCollection(ArrayList::new));
        storedPositionContext.setHallmarkings(storedHallmarkings);
        return positionContextRepository.save(storedPositionContext);
    }

    @Transactional
    public Hallmarking store(final Hallmarking hallmarking) {
        if (hallmarking == null) {
            return null;
        }
        return this.hallmarkingRepository.save(hallmarking);
    }
}

