package recursos.data.model
import java.io.Serializable

data class Resource(
    val id: String? = null,
    val title: String,
    val description: String,
    val type: String,
    val link: String,
    val imageUrl: String? = null
) : Serializable
