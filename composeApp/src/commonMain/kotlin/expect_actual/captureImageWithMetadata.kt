package expect_actual

expect fun captureImageWithMetadata(
    latitude: Double,
    longitude: Double,
    onResult: (ByteArray) -> Unit,
    onError: (Throwable) -> Unit
)
