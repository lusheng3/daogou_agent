package com.lusheng.daogou.catalog.api;

import com.lusheng.daogou.catalog.application.CatalogFilterQuery;
import com.lusheng.daogou.catalog.application.CatalogService;
import com.lusheng.daogou.catalog.domain.Category;
import com.lusheng.daogou.catalog.domain.ProductSku;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 商品目录与可售 SKU 查询接口。
 */
@RestController
@RequestMapping("/api/v1")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/categories")
    public List<Category> listCategories() {
        return catalogService.listCategories();
    }

    @GetMapping("/products")
    public List<ProductView> listProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal priceMin,
            @RequestParam(required = false) BigDecimal priceMax,
            @RequestParam(defaultValue = "false") boolean inStockOnly,
            @RequestParam(defaultValue = "50") int limit
    ) {
        CatalogFilterQuery query = new CatalogFilterQuery(
                category,
                keyword,
                priceMin,
                priceMax,
                inStockOnly,
                Map.of(),
                Map.of(),
                Math.min(Math.max(limit, 1), 100)
        );
        return catalogService.searchByStructuredFilters(query).stream()
                .map(ProductView::fromDomain)
                .toList();
    }

    @GetMapping("/products/{productId}")
    public ProductView getProduct(@PathVariable long productId) {
        return ProductView.fromDomain(catalogService.getProductOrThrow(productId));
    }

    @GetMapping("/products/{productId}/skus")
    public List<ProductSku> listProductSkus(@PathVariable long productId) {
        return catalogService.listSkusByProductId(productId);
    }
}
