package ua.kpi.comsys.polyglot;

import org.junit.jupiter.api.Test;
import ua.kpi.comsys.polyglot.java.JavaProductRepository;
import ua.kpi.comsys.polyglot.java.PricingSummary;
import ua.kpi.comsys.polyglot.java.ProductBatchQuery;
import ua.kpi.comsys.polyglot.kotlin.ProductCatalogOptimizer;
import ua.kpi.comsys.polyglot.kotlin.ProductRepositoryExtensionsKt;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PolyglotInteropTest {

    @Test
    void shouldCallKotlinExtensionAsStaticJavaMethod() {
        var repo = new JavaProductRepository();
        String header = ProductRepositoryExtensionsKt.storeHeader(repo);
        assertEquals("<< STORE: KPI-COMSYS-MAIN >>", header);
    }

    @Test
    void shouldHandleNullablePricesAndUseDefaultOverloadFromJava() {
        var repo = new JavaProductRepository();
        try (var optimizer = ProductCatalogOptimizer.of(repo)) {
            PricingSummary summary = optimizer
                    .calculateBatchValueAsync(List.of(1L, 2L, 999L))
                    .join();

            assertEquals(3, summary.processedCount());
            assertEquals(new BigDecimal("660.49"), summary.totalCatalogValue());
            assertEquals(List.of("GENERAL"), summary.categories());
        }
    }

    @Test
    void shouldUseCustomDefaultPriceWhenExplicitlyProvided() {
        var repo = new JavaProductRepository(Map.of(10L, new BigDecimal("50.00")));
        PricingSummary summary = ProductCatalogOptimizer
                .calculateBatchValueAsync(repo, List.of(10L, 20L), new BigDecimal("25.50"))
                .join();

        assertEquals(2, summary.processedCount());
        assertEquals(new BigDecimal("75.50"), summary.totalCatalogValue());
    }

    @Test
    void shouldExecuteBatchConcurrentlyOnVirtualThreads() {
        var repo = new JavaProductRepository();
        List<Long> ids = List.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);

        try (var optimizer = ProductCatalogOptimizer.of(repo)) {
            PricingSummary summary = assertTimeoutPreemptively(
                    Duration.ofMillis(700),
                    () -> optimizer.calculateBatchValueAsync(ids).join()
            );
            assertEquals(8, summary.processedCount());
        }
    }

    @Test
    void shouldValidateRecordsAndThrowIdiomaticExceptions() {
        assertThrows(NullPointerException.class, () -> new ProductBatchQuery(null, "TECH"));
        assertThrows(NullPointerException.class, () -> new ProductBatchQuery(List.of(1L), null));
        assertThrows(NullPointerException.class, () -> new PricingSummary(1, null, List.of("TECH")));
        assertThrows(NullPointerException.class, () -> new PricingSummary(1, BigDecimal.ONE, null));

        var repo = new JavaProductRepository();
        try (var optimizer = ProductCatalogOptimizer.of(repo)) {
            assertThrows(IllegalArgumentException.class,
                    () -> optimizer.calculateBatchValueAsync(List.of()));
            assertThrows(IllegalArgumentException.class,
                    () -> optimizer.calculateBatchValueAsync(List.of(1L), BigDecimal.ZERO));
        }
    }

    @Test
    void shouldPropagateInterruptionFromRepository() {
        var repo = new JavaProductRepository();
        Thread.currentThread().interrupt();
        try {
            assertThrows(IllegalStateException.class, () -> repo.findBasePrice(1L));
        } finally {
            Thread.interrupted();
        }
    }
}