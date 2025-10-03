package irk.staryo.irkl_repository.models.mata_kuliah

import kotlinx.serialization.Serializable

@Serializable
data class MataKuliahSlide(
    val title: String,
    val link: String
)