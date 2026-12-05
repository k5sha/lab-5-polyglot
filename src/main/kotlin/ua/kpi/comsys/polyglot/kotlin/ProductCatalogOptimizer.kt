package ua.kpi.comsys.polyglot.kotlin

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.future.future
import ua.kpi.comsys.polyglot.java.JavaProductRepository
import ua.kpi.comsys.polyglot.java.PricingSummary
import ua.kpi.comsys.polyglot.java.ProductBatchQuery
import java.math.BigDecimal
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors

class ProductCatalogOptimizer(
    private val repository: JavaProductRepository
) : AutoCloseable {

    private val virtualExecutor = Executors.newVirtualThreadPerTaskExecutor()
    private val loomDispatcher = virtualExecutor.asCoroutineDispatcher()

    suspend fun calculateBatchValue(
        query: ProductBatchQuery,
        defaultPrice: BigDecimal
    ): PricingSummary = coroutineScope {
        require(defaultPrice > BigDecimal.ZERO) { "Default price must be positive" }

        val prices = query.productIds().map { id ->
            async(loomDispatcher) {
                repository.findBasePrice(id) ?: defaultPrice
            }
        }.awaitAll()

        val sum = prices.fold(BigDecimal.ZERO, BigDecimal::add)
        PricingSummary(prices.size, sum, listOf(query.categoryFilter()))
    }

    @JvmOverloads
    @Throws(IllegalArgumentException::class)
    fun calculateBatchValueAsync(
        productIds: List<Long>,
        defaultPrice: BigDecimal = BigDecimal.TEN
    ): CompletableFuture<PricingSummary> {
        if (productIds.isEmpty()) {
            throw IllegalArgumentException("Product IDs list must not be empty")
        }
        if (defaultPrice <= BigDecimal.ZERO) {
            throw IllegalArgumentException("Default price must be positive")
        }

        val query = ProductBatchQuery(productIds, "GENERAL")
        return CoroutineScope(loomDispatcher).future {
            calculateBatchValue(query, defaultPrice)
        }
    }

    override fun close() {
        loomDispatcher.close()
        virtualExecutor.close()
    }

    companion object {
        @JvmStatic
        fun of(repository: JavaProductRepository): ProductCatalogOptimizer =
            ProductCatalogOptimizer(repository)

        @JvmStatic
        @JvmOverloads
        @Throws(IllegalArgumentException::class)
        fun calculateBatchValueAsync(
            repository: JavaProductRepository,
            productIds: List<Long>,
            defaultPrice: BigDecimal = BigDecimal.TEN
        ): CompletableFuture<PricingSummary> {
            val optimizer = ProductCatalogOptimizer(repository)
            return optimizer.calculateBatchValueAsync(productIds, defaultPrice)
                .whenComplete { _, _ -> optimizer.close() }
        }
    }
}