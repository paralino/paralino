package app.paralino.core.models.settings

import app.paralino.core.resources.moko.*
import dev.icerock.moko.resources.StringResource

sealed interface MapsSDKProvider {
    val key: String
    val title: StringResource
    val description: StringResource
    val hasSatelliteMaps: Boolean

    data object GOOGLE : MapsSDKProvider {
        override val key: String = "google_maps"
        override val title = MR.strings.setting_mapsProvider_googleMaps_title
        override val description = MR.strings.setting_mapsProvider_googleMaps_info
        override val hasSatelliteMaps = true
    }

    data object NONE : MapsSDKProvider {
        override val key: String = "none"
        override val title = MR.strings.setting_mapsProvider_none_title
        override val description = MR.strings.setting_mapsProvider_none_info
        override val hasSatelliteMaps = false
    }

    data class MAPLIBRE(
        val lightStyle: MapStyle.Light = MapStyle.Light.OPEN_FREE_MAP_LIBERTY,
        val darkStyle: MapStyle.Dark = MapStyle.Dark.OPEN_FREE_MAP_DARK,
        val mapTilerStyleToken: String = "",
        val mapTilerSatelliteToken: String = "",
    ) : MapsSDKProvider {
        override val key: String = KEY
        override val title = MR.strings.setting_mapsProvider_mapLibre_title
        override val description = MR.strings.setting_mapsProvider_mapLibre_info
        override val hasSatelliteMaps = mapTilerSatelliteToken.isNotBlank()

        fun lightStyleUri(isSatelliteMaps: Boolean): String {
            if (isSatelliteMaps && hasSatelliteMaps) {
                return satelliteUri()
            }

            return when (lightStyle) {
                MapStyle.Light.MAPTILER_DATAVIZ_LIGHT -> "https://api.maptiler.com/maps/dataviz-v4/style.json?key=${mapTilerStyleToken}"
                MapStyle.Light.MAPTILER_OUTDOOR_LIGHT -> "https://api.maptiler.com/maps/outdoor-v4/style.json?key=${mapTilerStyleToken}"
                MapStyle.Light.MAPTILER_STREET_LIGHT -> "https://api.maptiler.com/maps/streets-v4/style.json?key=${mapTilerStyleToken}"
                MapStyle.Light.MAPTILER_BACKDROP_LIGHT -> "https://api.maptiler.com/maps/backdrop-v4-light/style.json?key=${mapTilerStyleToken}"
                MapStyle.Light.MAPTILER_BASE_LIGHT -> "https://api.maptiler.com/maps/base-v4-light/style.json?key=${mapTilerStyleToken}"
                MapStyle.Light.OPEN_FREE_MAP_LIBERTY -> "https://tiles.openfreemap.org/styles/liberty"
                MapStyle.Light.OPEN_FREE_MAP_BRIGHT -> "https://tiles.openfreemap.org/styles/bright"
                MapStyle.Light.OPEN_FREE_MAP_POSITRON -> "https://tiles.openfreemap.org/styles/positron"
            }
        }

        fun darkStyleUri(isSatelliteMaps: Boolean): String {
            if (isSatelliteMaps && hasSatelliteMaps) {
                return satelliteUri()
            }

            return when (darkStyle) {
                MapStyle.Dark.MAPTILER_DATAVIZ_DARK -> "https://api.maptiler.com/maps/dataviz-v4-dark/style.json?key=${mapTilerStyleToken}"
                MapStyle.Dark.MAPTILER_OUTDOOR_DARK -> "https://api.maptiler.com/maps/outdoor-v4-dark/style.json?key=${mapTilerStyleToken}"
                MapStyle.Dark.MAPTILER_STREET_DARK -> "https://api.maptiler.com/maps/streets-v4-dark/style.json?key=${mapTilerStyleToken}"
                MapStyle.Dark.MAPTILER_BACKDROP_DARK -> "https://api.maptiler.com/maps/backdrop-v4-dark/style.json?key=${mapTilerStyleToken}"
                MapStyle.Dark.MAPTILER_BASE_DARK -> "https://api.maptiler.com/maps/base-v4-dark/style.json?key=${mapTilerStyleToken}"
                MapStyle.Dark.OPEN_FREE_MAP_DARK -> "https://tiles.openfreemap.org/styles/dark"
                MapStyle.Dark.OPEN_FREE_MAP_FIORD -> "https://tiles.openfreemap.org/styles/fiord"
            }
        }

        private fun satelliteUri(): String {
            return "https://api.maptiler.com/maps/hybrid-v4/style.json?key=${mapTilerSatelliteToken}"
        }

        companion object {
            const val KEY = "maplibre"

            // keys stored before free and premium MapLibre were merged
            val allKeys = listOf(KEY, "maplibre_free", "maplibre_premium")
        }
    }
}
