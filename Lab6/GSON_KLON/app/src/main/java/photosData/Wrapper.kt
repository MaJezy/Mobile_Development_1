package photosData

import com.google.gson.annotations.SerializedName

data class Wrapper(
    @SerializedName("photos") val photos: PhotoPage,
    @SerializedName("stat") val stat: String
)