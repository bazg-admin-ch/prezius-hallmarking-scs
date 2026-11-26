package ch.admin.bazg.prezius.hallmarking.config;

import ch.admin.bazg.prezius.hallmarking.HallmarkingServiceApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationPropertiesScan(basePackageClasses = HallmarkingServiceApplication.class)
public class PropertiesScanConfig {
}
