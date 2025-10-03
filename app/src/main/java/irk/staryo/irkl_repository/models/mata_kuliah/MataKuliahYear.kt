package irk.staryo.irkl_repository.models.mata_kuliah

import kotlinx.serialization.Serializable

@Serializable
data class MataKuliahYear(
    val title: String,
    val link: String,
    val slides: List<MataKuliahSlide> = emptyList()
)