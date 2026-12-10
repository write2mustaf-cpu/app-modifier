package com.webtoapp.core.crypto

import com.google.gson.annotations.SerializedName

data class EncryptionMetadataRuntime(
    @SerializedName("version")
    val version: Int = 1,

    @SerializedName("packageName")
    val packageName: String = "",

    @SerializedName("signatureHash")
    val signatureHash: String = "",

    @SerializedName("usesCustomPassword")
    val usesCustomPassword: Boolean = false,

    @SerializedName("keyMode")
    val keyMode: String? = null,

    @SerializedName("embeddedKey")
    val embeddedKey: String? = null
)
