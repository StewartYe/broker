package vip.bitcove.nexus.web.config;


import com.zaxxer.hikari.HikariDataSource;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.persistence.EntityManager;
import javax.sql.DataSource;


@Configuration
@EnableAutoConfiguration
@EnableTransactionManagement
@MapperScan("vip.bitcove.nexus.dao.repository")
@EntityScan("vip.bitcove.nexus.core.dto")
@EnableJpaRepositories(value = "vip.bitcove.nexus.dao.repository", entityManagerFactoryRef = "nexusEntityManagerFactory", transactionManagerRef = "nexusTxManager")
@EnableConfigurationProperties(DataSourceProperties.class)
public class DatasourceConfig {

    @Autowired
    private DataSourceProperties properties;

    @Bean(name = "dataSource")
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource dataSource() {
        HikariDataSource dataSource = DataSourceBuilder
                .create()
                .url(properties.getUrl())
                .username(properties.getUsername())
                .password(properties.getPassword())
                .driverClassName(properties.getDriverClassName())
                .type(HikariDataSource.class)
                .build();
        dataSource.setPoolName("hikari");
        dataSource.setAutoCommit(true);
        return dataSource;
    }

    @Bean(name = "nexusEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(EntityManagerFactoryBuilder builder) {
        return builder.dataSource(dataSource())
                .packages("vip.bitcove.nexus.core.dto")
                .persistenceUnit("PersistenceUnit")
                .build();
    }

    @Bean
    public EntityManager entityManager(EntityManagerFactoryBuilder builder) {
        return entityManagerFactory(builder).getObject().createEntityManager();
    }

    @Bean("nexusTxManager")
    public PlatformTransactionManager txManager(EntityManagerFactoryBuilder builder) {
        return new JpaTransactionManager(entityManagerFactory(builder).getObject());
    }
}
