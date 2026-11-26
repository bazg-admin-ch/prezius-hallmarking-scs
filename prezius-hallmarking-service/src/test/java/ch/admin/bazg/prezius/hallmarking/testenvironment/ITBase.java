package ch.admin.bazg.prezius.hallmarking.testenvironment;

import ch.admin.bazg.prezius.hallmarking.adapter.out.jpa.HallmarkingRepository;
import ch.admin.bazg.prezius.hallmarking.adapter.out.jpa.PositionContextRepository;
import ch.admin.bazg.prezius.hallmarking.domain.StorageHelper;
import ch.admin.bazg.prezius.hallmarking.generator.PositionContextGenerator;
import ch.admin.bazg.prezius.hallmarking.generator.dto.AuditMetadataGenerator;
import ch.admin.bazg.prezius.hallmarking.generator.dto.ComplaintGenerator;
import ch.admin.bazg.prezius.hallmarking.generator.dto.HallmarkingGenerator;
import ch.admin.bazg.prezius.hallmarking.generator.dto.OrderGenerator;
import ch.admin.bazg.prezius.hallmarking.generator.dto.PositionGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import static ch.admin.bazg.prezius.hallmarking.testenvironment.mocks.MockProfiles.MOCK_JEAPRESTCLIENT;
import static ch.admin.bazg.prezius.hallmarking.testenvironment.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.hallmarking.testenvironment.mocks.MockProfiles.TEST;

@ActiveProfiles({TEST, MOCK_MESSAGESENDER, MOCK_JEAPRESTCLIENT})
@SpringBootTest(classes = ITMockConfiguration.class, properties = {"kafka.enabled=false"})
@Sql(scripts = {"/cleanup.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class ITBase {

    @Autowired
    protected StorageHelper storageHelper;

    @Autowired
    protected HallmarkingRepository hallmarkingRepository;

    @Autowired
    protected PositionContextRepository positionContextRepository;

    @Autowired
    protected HallmarkingGenerator hallmarkingGenerator;

    @Autowired
    protected PositionContextGenerator positionContextGenerator;

    @Autowired
    protected AuditMetadataGenerator auditMetadataGenerator;

    @Autowired
    protected OrderGenerator orderGenerator;

    @Autowired
    protected ComplaintGenerator complaintGenerator;

    @Autowired
    protected PositionGenerator positionGenerator;
}
