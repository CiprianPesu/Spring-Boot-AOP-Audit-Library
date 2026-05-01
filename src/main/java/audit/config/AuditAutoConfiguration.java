package audit.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import org.springframework.boot.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import tools.jackson.databind.ObjectMapper;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableConfigurationProperties(AuditDataSourceProperties.class)
@EnableJpaRepositories(
        basePackages = "audit.repository",
        entityManagerFactoryRef = "auditEntityManagerFactory"
)
@EnableAspectJAutoProxy(proxyTargetClass = true)
@ComponentScan(basePackages = "audit")
public class AuditAutoConfiguration {

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean(name = "auditDataSource")
    @ConfigurationProperties("audit.datasource.hikari")
    public DataSource auditDataSource(AuditDataSourceProperties props) {
        return props.initializeDataSourceBuilder().build();
    }

    @Bean(name = "auditTransactionManager")
    public PlatformTransactionManager auditTransactionManager(
            @Qualifier("auditEntityManagerFactory") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean auditEntityManagerFactory(
            EntityManagerFactoryBuilder builder, @Qualifier("auditDataSource") DataSource auditDataSource) {

        Map<String, Object> properties = new HashMap<>();

        properties.put("hibernate.hbm2ddl.auto", "update");

        return builder
                .dataSource(auditDataSource)
                .packages("audit.model") // Path to your AuditEvent entity
                .persistenceUnit("audit")
                .properties(properties)
                .build();
    }


}