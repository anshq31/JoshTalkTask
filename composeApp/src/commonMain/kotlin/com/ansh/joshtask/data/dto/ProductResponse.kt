package com.ansh.joshtask.data.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class ProductResponse(

    @SerialName("products")
    val products : List<ProductDto>
)