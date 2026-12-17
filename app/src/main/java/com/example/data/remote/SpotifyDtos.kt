package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SpotifyTokenResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "token_type") val tokenType: String,
    @Json(name = "expires_in") val expiresIn: Long,
    @Json(name = "refresh_token") val refreshToken: String? = null,
    @Json(name = "scope") val scope: String? = null
)

@JsonClass(generateAdapter = true)
data class SpotifyImageDto(
    @Json(name = "url") val url: String,
    @Json(name = "width") val width: Int? = null,
    @Json(name = "height") val height: Int? = null
)

@JsonClass(generateAdapter = true)
data class SpotifyUserProfileDto(
    @Json(name = "id") val id: String = "",
    @Json(name = "display_name") val displayName: String? = null,
    @Json(name = "email") val email: String? = null,
    @Json(name = "images") val images: List<SpotifyImageDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpotifyArtistDto(
    @Json(name = "id") val id: String = "",
    @Json(name = "name") val name: String = ""
)

@JsonClass(generateAdapter = true)
data class SpotifyAlbumDto(
    @Json(name = "id") val id: String = "",
    @Json(name = "name") val name: String = "",
    @Json(name = "images") val images: List<SpotifyImageDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpotifyTrackDto(
    @Json(name = "id") val id: String = "",
    @Json(name = "name") val name: String = "",
    @Json(name = "duration_ms") val durationMs: Long = 0L,
    @Json(name = "preview_url") val previewUrl: String? = null,
    @Json(name = "uri") val uri: String? = null,
    @Json(name = "artists") val artists: List<SpotifyArtistDto> = emptyList(),
    @Json(name = "album") val album: SpotifyAlbumDto? = null
)

@JsonClass(generateAdapter = true)
data class SpotifySavedTrackItemDto(
    @Json(name = "track") val track: SpotifyTrackDto? = null,
    @Json(name = "item") val item: SpotifyTrackDto? = null
) {
    fun resolvedTrack(): SpotifyTrackDto? =
        (track ?: item)?.takeIf { it.id.isNotBlank() && it.name.isNotBlank() }
}

@JsonClass(generateAdapter = true)
data class SpotifySavedTracksResponse(
    @Json(name = "items") val items: List<SpotifySavedTrackItemDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpotifyPlaylistDto(
    @Json(name = "id") val id: String = "",
    @Json(name = "name") val name: String = "",
    @Json(name = "description") val description: String? = null,
    @Json(name = "images") val images: List<SpotifyImageDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpotifyPlaylistsResponse(
    @Json(name = "items") val items: List<SpotifyPlaylistDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpotifyPlaylistTracksResponse(
    @Json(name = "items") val items: List<SpotifySavedTrackItemDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpotifySearchTracksPageDto(
    @Json(name = "items") val items: List<SpotifyTrackDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpotifySearchResponse(
    @Json(name = "tracks") val tracks: SpotifySearchTracksPageDto? = null
)
