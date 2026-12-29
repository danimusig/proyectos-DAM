package dam.unidad5.catalogopeliculas

import com.google.gson.annotations.SerializedName

data class MovieResponse(
    @SerializedName("Title")
    val title: String?,

    @SerializedName("Plot")
    val plot: String?,

    @SerializedName("Poster")
    val poster: String?,

    @SerializedName("Response")
    val response: String?, // OMDb devuelve True si la encuentra o False si no existe

    @SerializedName("Error")
    val error: String?
)