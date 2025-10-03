package irk.staryo.irkl_repository.models.mata_kuliah

import kotlinx.serialization.Serializable

@Serializable
data class MataKuliahIRK(
    val title: String,
    val link: String,
    val years: List<MataKuliahYear> = emptyList()
)