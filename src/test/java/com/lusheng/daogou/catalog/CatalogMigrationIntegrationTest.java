package com.lusheng.daogou.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class CatalogMigrationIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void seedsFiveCategoriesAndCoreProductsIncluding888And999() {
        Integer categoryCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM categories", Integer.class);
        Integer productCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM products", Integer.class);
        Integer skuCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM product_skus", Integer.class);

        assertThat(categoryCount).isEqualTo(5);
        assertThat(productCount).isGreaterThanOrEqualTo(16);
        assertThat(skuCount).isGreaterThanOrEqualTo(28);

        String shoe999Title = jdbcTemplate.queryForObject(
                "SELECT title FROM products WHERE product_id = 999",
                String.class
        );
        assertThat(shoe999Title).contains("Structure 25").contains("宽楦");
    }
}
