package com.example.catagentprofile

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ImageResultData(
    @SerialName("url") val imageUrl: String,
    @SerialName("breeds") val breeds: List<CatBreedData> = emptyList()
)

@Serializable
data class CatBreedData(
    @SerialName("name") val name: String,
    @SerialName("temperament") val temperament: String
)
