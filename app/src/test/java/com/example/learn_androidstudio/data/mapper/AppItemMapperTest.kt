package com.example.learn_androidstudio.data.mapper

import com.example.learn_androidstudio.data.dto.AppItemDto
import com.example.learn_androidstudio.data.local.entity.AppEntity
import com.example.learn_androidstudio.domain.model.AppItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AppItemMapperTest {

    private lateinit var mapper: AppItemMapper

    @Before
    fun setUp() {
        mapper = AppItemMapper()
    }

    @Test
    fun `mapDtoToDomain maps fields correctly and adds server host prefix to relative icon url`() {
        val dto = AppItemDto(
            id = "app_1",
            name = "VK Мессенджер",
            description = "Общение",
            category = "Социальные",
            iconUrl = "/static/icons/vk.png",
            developer = "VK",
            ageRating = "12+",
            size = "100 МБ"
        )

        val domain = mapper.mapDtoToDomain(dto, isInWishlist = true)

        assertEquals("app_1", domain.id)
        assertEquals("VK Мессенджер", domain.name)
        assertEquals("http://185.103.109.134/static/icons/vk.png", domain.iconUrl)
        assertTrue(domain.isInWishlist)
    }

    @Test
    fun `mapDtoToDomain applies fallback default values when dto fields are blank or null`() {
        val dto = AppItemDto(
            id = "app_2",
            name = "App",
            developer = null,
            ageRating = "",
            size = null
        )

        val domain = mapper.mapDtoToDomain(dto)

        assertEquals("VK Team", domain.developer)
        assertEquals("12+", domain.ageRating)
        assertEquals("95 МБ", domain.size)
        assertFalse(domain.isInWishlist)
    }

    @Test
    fun `mapDomainToDto maps domain item to dto correctly`() {
        val domain = AppItem(
            id = "app_3",
            name = "Госуслуги",
            description = "Сервисы",
            category = "Государственные",
            iconUrl = "http://example.com/icon.png",
            developer = "Минцифры",
            ageRating = "0+",
            size = "80 МБ"
        )

        val dto = mapper.mapDomainToDto(domain)

        assertEquals("app_3", dto.id)
        assertEquals("Госуслуги", dto.name)
        assertEquals("Минцифры", dto.developer)
    }

    @Test
    fun `mapEntityToDomain maps entity to domain correctly`() {
        val entity = AppEntity(
            id = "app_4",
            name = "СберБанк",
            description = "Финансы",
            category = "Банки",
            iconUrl = "icon_url",
            developer = "Сбер",
            ageRating = "6+",
            size = "120 МБ",
            rating = 4.8f,
            isInWishlist = true
        )

        val domain = mapper.mapEntityToDomain(entity)

        assertEquals("app_4", domain.id)
        assertEquals(4.8f, domain.rating)
        assertTrue(domain.isInWishlist)
    }

    @Test
    fun `mapDomainToEntity maps domain to entity correctly`() {
        val domain = AppItem(
            id = "app_5",
            name = "2ГИС",
            description = "Карты",
            category = "Навигация",
            iconUrl = "icon_url",
            developer = "2GIS",
            ageRating = "0+",
            size = "150 МБ",
            rating = 4.7f,
            isInWishlist = true
        )

        val entity = mapper.mapDomainToEntity(domain)

        assertEquals("app_5", entity.id)
        assertEquals(4.7f, entity.rating)
        assertTrue(entity.isInWishlist)
    }
}