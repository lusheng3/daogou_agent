package com.lusheng.daogou.catalog.infrastructure;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lusheng.daogou.catalog.domain.Category;
import com.lusheng.daogou.catalog.domain.Product;
import com.lusheng.daogou.catalog.domain.ProductSku;
import com.lusheng.daogou.catalog.domain.ProductStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 基于 Spring JDBC 的商品目录事实库仓储。
 */
@Repository
public class JdbcCatalogRepository {

    private static final TypeReference<Map<String, String>> ATTR_MAP_TYPE = new TypeReference<>() {
    };
    private static final TypeReference<List<String>> TAG_LIST_TYPE = new TypeReference<>() {
    };

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public JdbcCatalogRepository(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    public List<Category> findAllCategories() {
        return jdbcTemplate.query(
                "SELECT category_code, name, sort_order FROM categories ORDER BY sort_order ASC, category_code ASC",
                (rs, rowNum) -> new Category(
                        rs.getString("category_code"),
                        rs.getString("name"),
                        rs.getInt("sort_order")
                )
        );
    }

    public List<Product> findAllProducts(boolean includeOffShelf) {
        String sql = includeOffShelf
                ? "SELECT * FROM products ORDER BY product_id ASC"
                : "SELECT * FROM products WHERE status = 'ON_SALE' ORDER BY product_id ASC";
        List<RawProductRow> rows = jdbcTemplate.query(sql, this::mapProductRow);
        return attachSkus(rows);
    }

    public Optional<Product> findProductById(long productId) {
        List<RawProductRow> rows = jdbcTemplate.query(
                "SELECT * FROM products WHERE product_id = ?",
                this::mapProductRow,
                productId
        );
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return attachSkus(rows).stream().findFirst();
    }

    public List<Product> findProductsByIds(Collection<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return List.of();
        }
        String placeholders = productIds.stream().map(id -> "?").collect(Collectors.joining(","));
        List<RawProductRow> rows = jdbcTemplate.query(
                "SELECT * FROM products WHERE product_id IN (" + placeholders + ")",
                this::mapProductRow,
                productIds.toArray()
        );
        return attachSkus(rows);
    }

    public Optional<ProductSku> findSkuById(String skuId) {
        List<ProductSku> skus = jdbcTemplate.query(
                "SELECT sku_id, product_id, sku_name, color, size_spec, price, stock, status FROM product_skus WHERE sku_id = ?",
                this::mapSkuRow,
                skuId
        );
        return skus.stream().findFirst();
    }

    public List<ProductSku> findSkusByProductId(long productId) {
        return jdbcTemplate.query(
                "SELECT sku_id, product_id, sku_name, color, size_spec, price, stock, status FROM product_skus WHERE product_id = ? ORDER BY price ASC, sku_id ASC",
                this::mapSkuRow,
                productId
        );
    }

    private List<Product> attachSkus(List<RawProductRow> productRows) {
        if (productRows.isEmpty()) {
            return List.of();
        }
        List<Long> ids = productRows.stream().map(RawProductRow::productId).toList();
        String placeholders = ids.stream().map(id -> "?").collect(Collectors.joining(","));
        List<ProductSku> allSkus = jdbcTemplate.query(
                "SELECT sku_id, product_id, sku_name, color, size_spec, price, stock, status FROM product_skus WHERE product_id IN (" + placeholders + ") ORDER BY price ASC, sku_id ASC",
                this::mapSkuRow,
                ids.toArray()
        );

        Map<Long, List<ProductSku>> skusByProduct = new LinkedHashMap<>();
        for (ProductSku sku : allSkus) {
            skusByProduct.computeIfAbsent(sku.productId(), k -> new ArrayList<>()).add(sku);
        }

        List<Product> result = new ArrayList<>(productRows.size());
        for (RawProductRow row : productRows) {
            List<ProductSku> skus = List.copyOf(skusByProduct.getOrDefault(row.productId(), List.of()));
            result.add(new Product(
                    row.productId(),
                    row.categoryCode(),
                    row.title(),
                    row.brand(),
                    row.modelName(),
                    row.shopName(),
                    row.status(),
                    row.minPrice(),
                    row.coverImage(),
                    row.summary(),
                    row.attributes(),
                    row.tags(),
                    skus
            ));
        }
        return result;
    }

    private RawProductRow mapProductRow(ResultSet rs, int rowNum) throws SQLException {
        return new RawProductRow(
                rs.getLong("product_id"),
                rs.getString("category_code"),
                rs.getString("title"),
                rs.getString("brand"),
                rs.getString("model_name"),
                rs.getString("shop_name"),
                ProductStatus.fromDatabase(rs.getString("status")),
                rs.getBigDecimal("min_price"),
                rs.getString("cover_image"),
                rs.getString("summary"),
                parseAttributes(rs.getString("attributes_json")),
                parseTags(rs.getString("tags_json"))
        );
    }

    private ProductSku mapSkuRow(ResultSet rs, int rowNum) throws SQLException {
        return new ProductSku(
                rs.getString("sku_id"),
                rs.getLong("product_id"),
                rs.getString("sku_name"),
                rs.getString("color"),
                rs.getString("size_spec"),
                rs.getBigDecimal("price"),
                rs.getInt("stock"),
                rs.getString("status")
        );
    }

    private Map<String, String> parseAttributes(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            return Collections.unmodifiableMap(objectMapper.readValue(json, ATTR_MAP_TYPE));
        } catch (Exception e) {
            return Map.of();
        }
    }

    private List<String> parseTags(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return List.copyOf(objectMapper.readValue(json, TAG_LIST_TYPE));
        } catch (Exception e) {
            return List.of();
        }
    }

    private record RawProductRow(
            long productId,
            String categoryCode,
            String title,
            String brand,
            String modelName,
            String shopName,
            ProductStatus status,
            java.math.BigDecimal minPrice,
            String coverImage,
            String summary,
            Map<String, String> attributes,
            List<String> tags
    ) {
    }
}
