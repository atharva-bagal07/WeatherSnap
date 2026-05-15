data class City(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String,
    val state: String,
    val displayName: String = buildString {
        append(name)
        if (country.isNotBlank()) append(", $country")
    }
)