package com.nexus.placement.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.lang.NonNull;

import javax.sql.DataSource;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;

/**
 * Spring Boot Configuration for dual database connections:
 * 1. existingDataSource / existingJdbcTemplate -> placement_management (Primary)
 * 2. naukriDataSource / naukriJdbcTemplate     -> naukri_jobs (Secondary for imported 30,000 dataset)
 */
@Configuration
public class NaukriDatabaseConfig {

    private static String resolvePassword(String configuredPassword) {
        if (configuredPassword != null && !configuredPassword.trim().isEmpty() && !configuredPassword.contains("${")) {
            return configuredPassword.trim();
        }
        // 1. Check environment variable
        String envPwd = System.getenv("DB_PASSWORD");
        if (envPwd != null && !envPwd.trim().isEmpty()) {
            return envPwd.trim();
        }
        // 2. Check classpath db.properties
        try (InputStream in = NaukriDatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                Properties props = new Properties();
                props.load(in);
                String p = props.getProperty("db.password");
                if (p != null && !p.trim().isEmpty()) {
                    return p.trim();
                }
            }
        } catch (Exception ignored) {}

        // 3. Check .env file in workspace root and parent directories
        for (String candidate : new String[]{
                ".env", "../.env", "Backend/.env",
                System.getProperty("user.dir") + "/.env",
                System.getProperty("user.dir") + "/../.env"
        }) {
            File f = new File(candidate);
            if (f.exists() && f.isFile()) {
                try (InputStream fin = new FileInputStream(f)) {
                    Properties envProps = new Properties();
                    envProps.load(fin);
                    String p = envProps.getProperty("DB_PASSWORD");
                    if (p != null && !p.trim().isEmpty()) {
                        return p.trim();
                    }
                } catch (Exception ignored) {}
            }
        }
        return "";
    }

    // Connection 1: placement_management (Primary)
    @Primary
    @Bean(name = "existingDataSource")
    @NonNull
    public DataSource existingDataSource(
            @Value("${spring.datasource.url:jdbc:mysql://localhost:3306/placement_management?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true}") String url,
            @Value("${spring.datasource.username:root}") String username,
            @Value("${spring.datasource.password:}") String password,
            @Value("${spring.datasource.driver-class-name:com.mysql.cj.jdbc.Driver}") String driver) {

        String effectivePassword = resolvePassword(password);
        return Objects.requireNonNull(DataSourceBuilder.create()
                .url(url)
                .username(username)
                .password(effectivePassword)
                .driverClassName(driver)
                .build());
    }

    @Primary
    @Bean(name = "existingJdbcTemplate")
    @NonNull
    public JdbcTemplate existingJdbcTemplate(@Qualifier("existingDataSource") @NonNull DataSource dataSource) {
        return new JdbcTemplate(Objects.requireNonNull(dataSource, "existingDataSource must not be null"));
    }

    // Connection 2: naukri_jobs (Secondary)
    @Bean(name = "naukriDataSource")
    @NonNull
    public DataSource naukriDataSource(
            @Value("${naukri.datasource.url:jdbc:mysql://localhost:3306/naukri_jobs?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true}") String url,
            @Value("${naukri.datasource.username:root}") String username,
            @Value("${naukri.datasource.password:}") String password,
            @Value("${naukri.datasource.driver-class-name:com.mysql.cj.jdbc.Driver}") String driver) {

        String effectivePassword = resolvePassword(password);
        return Objects.requireNonNull(DataSourceBuilder.create()
                .url(url)
                .username(username)
                .password(effectivePassword)
                .driverClassName(driver)
                .build());
    }

    @Bean(name = "naukriJdbcTemplate")
    @NonNull
    public JdbcTemplate naukriJdbcTemplate(@Qualifier("naukriDataSource") @NonNull DataSource dataSource) {
        return new JdbcTemplate(Objects.requireNonNull(dataSource, "naukriDataSource must not be null"));
    }
}
