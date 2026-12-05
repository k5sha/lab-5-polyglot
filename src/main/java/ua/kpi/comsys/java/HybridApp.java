package ua.kpi.comsys.java;

import ua.kpi.comsys.polyglot.java.JavaProductRepository;
import ua.kpi.comsys.polyglot.java.PricingSummary;
import ua.kpi.comsys.polyglot.kotlin.ProductCatalogOptimizer;
import ua.kpi.comsys.polyglot.kotlin.ProductRepositoryExtensionsKt;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class HybridApp {
    public static void main(String[] args) {
        System.out.println("=== Java 25 <-> Kotlin Polyglot Interop Application ===");

        // Ініціалізація Java-репозиторію
        var repo = new JavaProductRepository();

        // Виклик Kotlin extension-функції через згенерований *Kt клас
        String badge = ProductRepositoryExtensionsKt.storeHeader(repo);
        System.out.println("Extension Result: " + badge);

        // Ініціалізація Kotlin-сервісу через @JvmStatic фабрику без .Companion
        try (var service = ProductCatalogOptimizer.of(repo)) {
            // Виклик асинхронного фасаду з параметром defaultPrice за замовчуванням (@JvmOverloads)
            CompletableFuture<PricingSummary> future =
                    service.calculateBatchValueAsync(List.of(1L, 2L, 999L, 3L));

            var result = future.join();
            System.out.println("Processed result: " + result);
        }
    }
}