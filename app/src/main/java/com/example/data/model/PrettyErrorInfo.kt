package com.example.data.model

data class PrettyErrorInfo(
    val title: String,
    val message: String,
    val canRetry: Boolean = true,
    val retryAction: (() -> Unit)? = null
)
