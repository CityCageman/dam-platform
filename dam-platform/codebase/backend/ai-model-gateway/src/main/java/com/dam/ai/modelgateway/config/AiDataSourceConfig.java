package com.dam.ai.modelgateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

@Configuration
public class AiDataSourceConfig {

    @Bean
    @ConditionalOnExpression("'${dam.ai.db-url:}' != ''")
    public DataSource aiDataSource(@Value("${dam.ai.db-url}") String url,
                                   @Value("${dam.ai.db-username:postgres}") String username,
                                   @Value("${dam.ai.db-password:}") String password) {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        return dataSource;
    }
}
