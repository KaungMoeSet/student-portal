package org.manulife.studentportal.initializer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;

@Component
@Order(2)
@RequiredArgsConstructor
@Slf4j
public class ViewInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        Resource[] resources;
        try {
            resources = new PathMatchingResourcePatternResolver().getResources("classpath:sql/views/*.sql");
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load SQL view scripts", e);
        }

        Arrays.sort(resources, Comparator.comparing(Resource::getFilename, Comparator.nullsLast(String::compareToIgnoreCase)));

        for (Resource resource : resources) {
            try {
                String sql = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
                if (sql.isEmpty()) {
                    continue;
                }
                jdbcTemplate.execute(sql);
                log.info("Initialized DB view from {}", resource.getFilename());
            } catch (Exception e) {
                throw new IllegalStateException("Failed to execute SQL view script: " + resource.getFilename(), e);
            }
        }

        log.info("View initialization completed.");
    }
}
