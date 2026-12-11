package com.example.learn_androidstudio.data.repository

import com.example.learn_androidstudio.data.api.AppApiService
import com.example.learn_androidstudio.data.local.dao.AppDetailsDao
import com.example.learn_androidstudio.data.mapper.AppItemMapper
import com.example.learn_androidstudio.data.source.MockAppDataSource
import com.example.learn_androidstudio.domain.model.AppItem
import com.example.learn_androidstudio.domain.repository.AppRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.random.Random

class AppRepositoryImpl @Inject constructor(
    private val apiService: AppApiService,
    private val appDetailsDao: AppDetailsDao,
    private val mapper: AppItemMapper
) : AppRepository {

    private var cachedCatalog: List<AppItem> = emptyList()
    private val ratingsCache = mutableMapOf<String, Float>()
    private val installedAppIds = mutableSetOf<String>()

    override suspend fun getCatalog(): List<AppItem> {
        return try {
            val dtoList = apiService.getCatalog()
            val items = dtoList.map { mapper.mapDtoToDomain(it) }
            cachedCatalog = items
            // Сохраняем в БД при первом получении
            appDetailsDao.insertAll(items.map { mapper.mapDomainToEntity(it) })
            items.map { it.copy(rating = ratingsCache[it.id]) }
        } catch (e: Exception) {
            val mockItems = MockAppDataSource.getAppDtos().map { mapper.mapDtoToDomain(it) }
            cachedCatalog = mockItems
            appDetailsDao.insertAll(mockItems.map { mapper.mapDomainToEntity(it) })
            mockItems.map { it.copy(rating = ratingsCache[it.id]) }
        }
    }

    override suspend fun getAppDetail(id: String): AppItem {
        val baseApp = try {
            val dto = apiService.getAppDetail(id)
            mapper.mapDtoToDomain(dto)
        } catch (e: Exception) {
            cachedCatalog.find { it.id == id }
                ?: getCatalog().find { it.id == id }
                ?: MockAppDataSource.getAppDtos().find { it.id == id }
                    ?.let { mapper.mapDtoToDomain(it) }
                ?: throw e
        }
        val appWithRating = baseApp.copy(rating = ratingsCache[id] ?: baseApp.rating)
        // Сохраняем актуальные данные в БД, не перезатирая существующий статус isInWishlist
        val existingEntity = appDetailsDao.getAppDetails(id).firstOrNull()
        val isWishlisted = existingEntity?.isInWishlist ?: false
        appDetailsDao.insertOrUpdate(mapper.mapDomainToEntity(appWithRating.copy(isInWishlist = isWishlisted)))
        return appWithRating
    }

    override fun observeAppDetails(id: String): Flow<AppItem> {
        return appDetailsDao.getAppDetails(id)
            .filterNotNull()
            .map { mapper.mapEntityToDomain(it) }
    }

    override suspend fun toggleWishlist(id: String) {
        val currentEntity = appDetailsDao.getAppDetails(id).firstOrNull()
        if (currentEntity != null) {
            appDetailsDao.updateWishlistStatus(id, !currentEntity.isInWishlist)
        }
    }

    override suspend fun getRating(id: String): Float {
        delay(1500)
        val rating = Random.nextInt(30, 51) / 10f
        ratingsCache[id] = rating
        return rating
    }

    override suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float> {
        val result = mutableMapOf<String, Float>()
        for (id in ids) {
            result[id] = getRating(id)
        }
        return result
    }

    override suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float> =
        coroutineScope {
            ids.map { id ->
                async {
                    id to getRating(id)
                }
            }.awaitAll().toMap().also { ratingsCache.putAll(it) }
        }

    override fun isAppInstalled(id: String): Boolean = installedAppIds.contains(id)

    override fun setAppInstalled(id: String, isInstalled: Boolean) {
        if (isInstalled) {
            installedAppIds.add(id)
        } else {
            installedAppIds.remove(id)
        }
    }

    override fun observeWishlist(): Flow<List<AppItem>> {
        return appDetailsDao.getWishlist().map { entities ->
            entities.map { mapper.mapEntityToDomain(it) }
        }
    }
}
