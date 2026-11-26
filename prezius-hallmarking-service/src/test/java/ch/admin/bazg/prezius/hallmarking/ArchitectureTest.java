package ch.admin.bazg.prezius.hallmarking;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.Architectures;
import org.apache.avro.specific.AvroGenerated;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Repository;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@AnalyzeClasses(packages = "ch.admin.bazg.prezius.hallmarking..", importOptions = {ImportOption.DoNotIncludeTests.class})
class ArchitectureTest {

    private static final String DOMAIN_LAYER_PACKAGE = "..domain..";
    private static final String APPLICATION_LAYER_PACKAGE = "..application..";
    private static final String ADAPTER_LAYER_PACKAGE = "..adapter..";

    private static final String DOMAIN_LAYER_NAME = DOMAIN_LAYER_PACKAGE.replace("..", "").toUpperCase();
    private static final String APPLICATION_LAYER_NAME = APPLICATION_LAYER_PACKAGE.replace("..", "").toUpperCase();
    private static final String ADAPTER_LAYER_NAME = ADAPTER_LAYER_PACKAGE.replace("..", "").toUpperCase();

    private static final Architectures.LayeredArchitecture HEXAGONAL_ARCHITECTURE = layeredArchitecture().consideringOnlyDependenciesInLayers()
                                                                                                         .layer(DOMAIN_LAYER_NAME)
                                                                                                         .definedBy(DOMAIN_LAYER_PACKAGE)
                                                                                                         .layer(APPLICATION_LAYER_NAME)
                                                                                                         .definedBy(APPLICATION_LAYER_PACKAGE)
                                                                                                         .layer(ADAPTER_LAYER_NAME)
                                                                                                         .definedBy(ADAPTER_LAYER_PACKAGE)
                                                                                                         // Add constraints
                                                                                                         .whereLayer(ADAPTER_LAYER_NAME)
                                                                                                         .mayNotBeAccessedByAnyLayer()
                                                                                                         .whereLayer(APPLICATION_LAYER_NAME)
                                                                                                         .mayOnlyBeAccessedByLayers(ADAPTER_LAYER_NAME)
                                                                                                         .whereLayer(DOMAIN_LAYER_NAME)
                                                                                                         .mayOnlyBeAccessedByLayers(APPLICATION_LAYER_NAME, ADAPTER_LAYER_NAME);

    @ArchTest
    @SuppressWarnings("unused")
    private final ArchRule hexagonalArchitecture_layersAccessOnlyAllowedLayers = HEXAGONAL_ARCHITECTURE;


    // ---------- APPLICATION LAYER
    @ArchTest
    @SuppressWarnings("unused")
    private final ArchRule applicationLayer_shouldNotHaveAvroOrRestDtoDependencies = noClasses()
            .that().resideInAPackage(APPLICATION_LAYER_PACKAGE)
            .should().dependOnClassesThat().areAnnotatedWith(AvroGenerated.class)
            .orShould().dependOnClassesThat().haveSimpleNameEndingWith("Dto");

    @ArchTest
    @SuppressWarnings("unused")
    private final ArchRule applicationLayer_inputPortsShouldEndWithUseCaseOrQuery = classes()
            .that()
            .resideInAnyPackage("..application.ports.in..")
            .and().areInterfaces()
            .should().haveSimpleNameEndingWith("UseCase")
            .orShould().haveSimpleNameEndingWith("Query");

    @ArchTest
    @SuppressWarnings("unused")
    private final ArchRule applicationLayer_inputPortsShouldBeInterfaces = classes()
            .that().resideInAnyPackage("..application.ports.in..")
            .and().areNotRecords()
            .and().areNotEnums()
            .and().haveSimpleNameNotEndingWith("Input")
            .and().haveSimpleNameNotEndingWith("InputBuilder")
            .and().haveSimpleNameNotEndingWith("Output")
            .and().haveSimpleNameNotEndingWith("OutputBuilder")
            .should().beInterfaces();

    @SuppressWarnings("unused")
    @ArchTest final ArchRule applicationLayer_implementationClassesShouldBePackagePrivate = classes()
            .that().resideInAPackage("..application.implementation..")
            .should().bePackagePrivate();

    // ---------- ADAPTER LAYER

    @ArchTest
    @SuppressWarnings("unused")
    private final ArchRule adapterLayer_shouldNotCallServicesOrImplementationsDirectly = noClasses()
            .that().resideInAPackage(ADAPTER_LAYER_PACKAGE)
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("..application.implementation..", "..application.services..");


    @ArchTest
    @SuppressWarnings("unused")
    private final ArchRule adapterLayer_kafkaConsumerClassesShouldResideInKafkaConsumerPackage = methods()
            .that().areAnnotatedWith(KafkaListener.class)
            .should().beDeclaredInClassesThat().resideInAPackage("..adapter.in.kafka..");

    /* //todo: Activate as soon as all Controllers and kafkaConsumers are moved
    @ArchTest
    private final ArchRule adapterLayer_controllerClassesShouldResideInRestPackage
            = classes().that().areAnnotatedWith(Controller.class)
                       .or().areAnnotatedWith(RestController.class)
                       .should().resideInAPackage("..adapter.in.rest..");
     */

    @ArchTest
    @SuppressWarnings("unused")
    private final ArchRule adapterLayer_adapterClassesShouldBePackagePrivate = classes()
            .that().resideInAPackage(ADAPTER_LAYER_PACKAGE)
            .and().areNotAssignableTo(JpaRepository.class)
            .and().areNotAnnotatedWith(Repository.class)
            .and().haveSimpleNameNotEndingWith("DtoBuilder")
            .and().haveSimpleNameNotEndingWith("SwaggerTestData")
            .should().bePackagePrivate();

}
