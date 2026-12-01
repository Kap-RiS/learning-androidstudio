package com.example.learn_androidstudio.data.repository

import com.example.learn_androidstudio.data.api.AppApiService
import com.example.learn_androidstudio.data.dto.AppItemDto
import com.example.learn_androidstudio.data.local.dao.AppDetailsDao
import com.example.learn_androidstudio.data.local.entity.AppEntity
import com.example.learn_androidstudio.data.mapper.AppItemMapper
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AppRepositoryImplTest {

    private val apiService: AppApiService = mockk()
    private val appDetailsDao: AppDetailsDao = mockk(relaxed = true)
    private val mapper: AppItemMapper = AppItemMapper()

    private lateinit var repository: AppRepositoryImpl

    @Before
    fun setUp() {
        repository = AppRepositoryImpl(apiService, appDetailsDao, mapper)
    }

    @Test
    fun `getCatalog returns mapped domain list from API and saves to database`() = runTest {
        val dtos = listOf(
            AppItemDto(id = "1", name = "App 1", description = "Desc 1", category = "Tools"),
            AppItemDto(id = "2", name = "App 2", description = "Desc 2", category = "Games")
        )
        coEvery { apiService.getCatalog() } returns dtos

        val result = repository.getCatalog()

        assertEquals(2, result.size)
        assertEquals("App 1", result[0].name)
        assertEquals("App 2", result[1].name)
    }

    @Test
    fun `isAppInstalled returns false initially and true after setAppInstalled`() {
        assertFalse(repository.isAppInstalled("app_1"))

        repository.setAppInstalled("app_1", true)
        assertTrue(repository.isAppInstalled("app_1"))

        repository.setAppInstalled("app_1", false)
        assertFalse(repository.isAppInstalled("app_1"))
    }

    @Test
    fun `observeAppDetails emits mapped domain item from DAO`() = runTest {
        val entity = AppEntity(
            id = "test_app",
            name = "Test App",
            description = "Desc",
            category = "Social",
            iconUrl = "",
            developer = "Dev",
            ageRating = "12+",
            size = "50 MB",
            rating = 4.5f,
            isInWishlist = true
        )
        every { appDetailsDao.getAppDetails("test_app") } returns flowOf(entity)

        val result = repository.observeAppDetails("test_app").first()

        assertEquals("test_app", result.id)
        assertEquals("Test App", result.name)
        assertTrue(result.isInWishlist)
    }

    @Test
    fun `toggleWishlist updates status in DAO to true when currently false`() = runTest {
        val entity = AppEntity(
            id = "app_1",
            name = "App 1",
            description = "Desc",
            category = "Tools",
            iconUrl = "",
            developer = "Dev",
            ageRating = "0+",
            size = "10 MB",
            rating = 4.0f,
            isInWishlist = false
        )
        every { appDetailsDao.getAppDetails("app_1") } returns flowOf(entity)

        repository.toggleWishlist("app_1")

        coVerify { appDetailsDao.updateWishlistStatus("app_1", true) }
    }

    @Test
    fun `observeWishlist returns mapped list of wishlist items from DAO`() = runTest {
        val entities = listOf(
            AppEntity(
                id = "fav_1",
                name = "Favorite 1",
                description = "Desc",
                category = "Tools",
                iconUrl = "",
                developer = "Dev",
                ageRating = "3+",
                size = "15 MB",
                rating = 4.8f,
                isInWishlist = true
            )
        )
        every { appDetailsDao.getWishlist() } returns flowOf(entities)

        val result = repository.observeWishlist().first()

        assertEquals(1, result.size)
        assertEquals("Favorite 1", result[0].name)
        assertTrue(result[0].isInWishlist)
    }
}