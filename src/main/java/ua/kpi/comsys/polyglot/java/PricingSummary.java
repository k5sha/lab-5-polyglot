package ua.kpi.comsys.polyglot.java;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public record PricingSummary(
        int processedCount,
        BigDecimal totalCatalogValue,
        List<String> categories
) {
    public PricingSummary {
        Objects.requireNonNull(totalCatalogValue, "Total catalog value required");
        Objects.requireNonNull(categories, "Categories required");
        categories = List.copyOf(categories);
    }
}