package com.example.mywaktusolat.data.model

import com.google.gson.annotations.SerializedName

data class ZoneItem(
    @SerializedName("jakimCode") val jakimCode: String,
    @SerializedName("negeri") val negeri: String,
    @SerializedName("daerah") val daerah: String
)
