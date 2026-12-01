package com.example.learn_androidstudio.domain.usecase

import com.example.learn_androidstudio.domain.model.AppItem
import com.example.learn_androidstudio.domain.repository.AppRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UseCasesTest {

    private val repository: AppRepository = mockk(relaxed = true)

    private lateinit var getAppsUseCase: GetAppsUseCase
    private lateinit var getAppDetailUseCase: GetAppDetailUseCase
    private lateinit var observeAppDetailsUseCase: ObserveAppDetailsUseCase
    private lateinit var toggleWishlistUseCase: ToggleWishlistUseCase

    private val sampleApp = AppItem(
        id = "test_app_1",
        name = "RuStore Test",
        description = "Description",
        category = "Tools",
        developer = "VK",
        ageRating = "12+",
        size = "10 МБ",
        rating = 4.5f,
        isInWishlist = false
    )

    @Before
    fun setUp() {
        getAppsUseCase = GetAppsUseCase(repository)
        getAppDetailUseCase = GetAppDetailUseCase(repository)
        observeAppDetailsUseCase = ObserveAppDetailsUseCase(repository)
        toggleWishlistUseCase = ToggleWishlistUseCase(repository)
    }

    // --- Тесты для GetAppsUseCase ---

    @Test
    fun `GetAppsUseCase should return list of apps from repository`() = runTest {
        val expectedList = listOf(sampleApp, sampleApp.copy(id = "test_app_2", name = "App 2"))
        coEvery { repository.getCatalog() } returns expectedList

        val result = getAppsUseCase()

        assertEquals(2, result.size)
        assertEquals(expectedList, result)
        coVerify(exactly = 1) { repository.getCatalog() }
    }

    @Test
    fun `GetAppsUseCase should return empty list when repository returns empty list`() = runTest {
        coEvery { repository.getCatalog() } returns emptyList()

        val result = getAppsUseCase()

        assertTrue(result.isEmpty())
        coVerify(exactly = 1) { repository.getCatalog() }
    }

    @Test(expected = RuntimeException::class)
    fun `GetAppsUseCase should rethrow exception when repository fails`() = runTest {
        coEvery { repository.getCatalog() } throws RuntimeException("Database error")

        getAppsUseCase()
    }

    // --- Тесты для GetAppDetailUseCase ---

    @Test
    fun `GetAppDetailUseCase should return app detail by id from repository`() = runTest {
        coEvery { repository.getAppDetail("test_app_1") } returns sampleApp

        val result = getAppDetailUseCase("test_app_1")

        assertEquals("test_app_1", result.id)
        assertEquals("RuStore Test", result.name)
        coVerify(exactly = 1) { repository.getAppDetail("test_app_1") }
    }

    @Test
    fun `GetAppDetailUseCase should invoke repository with exact requested id argument`() = runTest {
        val targetId = "target_app_42"
        val expectedApp = sampleApp.copy(id = targetId)
        coEvery { repository.getAppDetail(targetId) } returns expectedApp

        val result = getAppDetailUseCase(targetId)

        assertEquals(targetId, result.id)
        coVerify(exactly = 1) { repository.getAppDetail(targetId) }
    }

    @Test(expected = IllegalStateException::class)
    fun `GetAppDetailUseCase should rethrow exception when repository throws error`() = runTest {
        coEvery { repository.getAppDetail("not_found") } throws IllegalStateException("App not found")

        getAppDetailUseCase("not_found")
    }

    // --- Тесты для Wishlist и Flow UseCase (ПЗ 11) ---

    @Test
    fun `ObserveAppDetailsUseCase should return reactive flow of app details from repository`() = runTest {
        val appWithWishlist = sampleApp.copy(isInWishlist = true)
        every { repository.observeAppDetails("test_app_1") } returns flowOf(appWithWishlist)

        val result = observeAppDetailsUseCase("test_app_1").first()

        assertEquals("test_app_1", result.id)
        assertTrue(result.isInWishlist)
    }

    @Test
    fun `ToggleWishlistUseCase should call repository toggleWishlist with specified id`() = runTest {
        toggleWishlistUseCase("test_app_1")

        coVerify(exactly = 1) { repository.toggleWishlist("test_app_1") }
    }
}