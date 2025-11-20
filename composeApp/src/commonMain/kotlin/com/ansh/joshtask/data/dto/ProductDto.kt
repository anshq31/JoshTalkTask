package com.ansh.joshtask.data.dto
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class ProductDto(
    @SerialName("id")
    val id : Int,

    @SerialName("description")
    val description : String
)
