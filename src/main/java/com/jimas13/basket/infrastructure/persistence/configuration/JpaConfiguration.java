package com.jimas13.basket.infrastructure.persistence.configuration;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.env.Environment;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.SharedEntityManagerCreator;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableTransactionManagement
public class JpaConfiguration {

    @Bean
    @DependsOn("flywayInitializer")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            DataSource dataSource,
            Environment environment) {

        var factory = new LocalContainerEntityManagerFactoryBean();

        factory.setDataSource(dataSource);

        factory.setPackagesToScan(
                "com.jimas13.basket.infrastructure.persistence.entities"
        );

        factory.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

        Map<String, Object> properties = new HashMap<>();

        properties.put(
                "hibernate.hbm2ddl.auto",
                environment.getProperty(
                        "app.persistence.hibernate.ddl-auto",
                        "validate"
                )
        );

        properties.put(
                "hibernate.show_sql",
                environment.getProperty(
                        "app.persistence.hibernate.show-sql",
                        Boolean.class,
                        false
                )
        );

        properties.put(
                "hibernate.format_sql",
                environment.getProperty(
                        "app.persistence.hibernate.format-sql",
                        Boolean.class,
                        true
                )
        );

        factory.setJpaPropertyMap(properties);

        return factory;
    }

    @Bean
    public EntityManager entityManager(EntityManagerFactory factory) {
        return SharedEntityManagerCreator.createSharedEntityManager(factory);
    }

    @Bean
    public PlatformTransactionManager transactionManager(
            EntityManagerFactory factory) {
        return new JpaTransactionManager(factory);
    }
}