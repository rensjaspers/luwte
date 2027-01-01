package nl.rensjaspers.luwte.domain

import kotlinx.serialization.Serializable

@Serializable
data class HouseItem(val level: String = "info", val icon: String = "", val title: String, val text: String = "")

@Serializable
data class HouseFeed(val headline: String = "", val items: List<HouseItem> = emptyList())
