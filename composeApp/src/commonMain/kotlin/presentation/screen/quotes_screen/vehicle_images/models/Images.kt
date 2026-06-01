package presentation.screen.quotes_screen.vehicle_images.models

data class Images(
    var label: String,
    var type: String,
    var url: String?,
    var selected: Boolean,
    var byteArray: ByteArray?,
    var uploading: Boolean = false,
    var progress: Float = 0f
) {
    // Important for proper equality comparison
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Images) return false

        return label == other.label &&
                type == other.type &&
                url == other.url &&
                selected == other.selected &&
                byteArray.contentEquals(other.byteArray) &&
                uploading == other.uploading &&
                progress == other.progress
    }

    override fun hashCode(): Int {
        var result = label.hashCode()
        result = 31 * result + type.hashCode()
        result = 31 * result + (url?.hashCode() ?: 0)
        result = 31 * result + selected.hashCode()
        result = 31 * result + (byteArray?.contentHashCode() ?: 0)
        result = 31 * result + uploading.hashCode()
        result = 31 * result + progress.hashCode()
        return result
    }
}