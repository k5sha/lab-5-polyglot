package ua.kpi.comsys.polyglot.java;

import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class JavaProductRepository {

    private final Map<Long, BigDecimal> catalogPrices;

    public JavaProductRepository() {
        this(Map.of(
                1L, new BigDecimal("199.99"),
                2L, new BigDecimal("450.50"),
                3L, new BigDecimal("1299.00"),
                4L, new BigDecimal("89.90"),
                5L, new BigDecimal("320.00")
        ));
    }

    public JavaProductRepository(Map<Long, BigDecimal> catalogPrices) {
        this.catalogPrices = Map.copyOf(catalogPrices);
    }

    public @Nullable BigDecimal findBasePrice(long productId) {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(150, 251));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Repository I/O interrupted", e);
        }
        return catalogPrices.get(productId);
    }

    public String getStoreLocation() {
        return "KPI-COMSYS-MAIN";
    }
}