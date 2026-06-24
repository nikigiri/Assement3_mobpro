package com.nikigiri00058.stylevault.model

data class Pakaian(
        val id: String = "",
        val nama: String = "",
        val kategori: String = "",
        val imageId: String = "",
        val userId: String = ""
)

data class PakaianRequest(
        val nama: String,
        val kategori: String,
        val imageId: String,
        val userId: String
)

data class PakaianUpdate(
        val nama: String,
        val kategori: String
)