package app.paralino.core.presentation.settings.generic.maps

import androidx.compose.ui.unit.dp
import app.paralino.core.resources.moko.*
import app.paralino.core.db.AppPrefs
import app.paralino.core.domain.user.GetMapSDKProviderUseCase
import app.paralino.core.domain.user.PremiumStatusManager
import app.paralino.core.models.location.LatLng
import app.paralino.core.models.settings.MapStyle
import app.paralino.core.models.settings.MapsSDKProvider
import app.paralino.core.presentation.settings.generic.BaseGenericSettingViewModel
import app.paralino.core.presentation.settings.generic.GenericSettingListItem
import app.paralino.core.presentation.settings.generic.GenericSettingsScreenState
import app.paralino.core.presentation.settings.generic.GenericSettingsScreenStateContent
import app.paralino.core.presentation.settings.generic.GenericSettingsScreenUiEvent
import app.paralino.core.presentation.settings.generic.GroupOptionItem
import app.paralino.core.provider.localizedString
import app.paralino.core.repo.base.AppConfigRepository
import app.paralino.core.repo.user.UserConfigRepository
import app.paralino.core.repo.user.UserRepository
import app.paralino.core.presentation.common.MainAlertDialog
import app.paralino.core.resources.CoreAppIcons
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.minutes

class MapsProviderViewModel(
    private val appPrefs: AppPrefs,
    private val premiumStatusManager: PremiumStatusManager,
    private val userRepository: UserRepository,
    private val appConfigRepo: AppConfigRepository,
    private val userConfigRepo: UserConfigRepository,
    private val getMapSDKProvider: GetMapSDKProviderUseCase,
) : BaseGenericSettingViewModel(
    initialScreenTitle = MR.strings.setting_mapsProvider_title.localizedString()
) {

    private var configRefreshJob: Job? = null
    private var selectedStyleTab = TAB_LIGHT

    init {
        _uiState.update { createInitialState() }
        coroutineScope.launch {
            try {
                userConfigRepo.refreshMaybeAndGetConfig(cacheTime = 1.minutes)
            } catch (e: Exception) {
            }

            try {
                premiumStatusManager.adjustDeviceSettingsForPlan()
            } catch (e: Exception) {
            }

            _uiState.update { createInitialState() }
        }
    }

    override fun createInitialState(): GenericSettingsScreenState {
        val currentOption = currentMapProvider()

        val options = buildList {
            if (appConfigRepo.hasGoogleMaps) {
                add(MapsSDKProvider.GOOGLE)
            }

            if (appConfigRepo.canUseMapLibre) {
                add(MapsSDKProvider.MAPLIBRE())
            }
        }

        val contentItems = if (options.isEmpty()) {
            buildList {
                add(GenericSettingListItem.Spacer(20.dp, keyId = "top_space"))
                if (options.isEmpty()) {
                    add(
                        GenericSettingListItem.Notice(
                            content = MR.strings.setting_mapsProvider_none_info.localizedString(),
                            icon = CoreAppIcons.InfoCircle
                        )
                    )
                    add(GenericSettingListItem.Spacer(spacing = 40.dp, keyId = "bottom_space"))
                }
            }
        } else {
            buildList {
                add(GenericSettingListItem.Spacer(20.dp, keyId = "top_space"))

                add(GenericSettingListItem.Subtitle(MR.strings.setting_mapsProvider_info.localizedString()))
                add(
                    GenericSettingListItem.GroupOptions(
                        defaultId = currentOption.key,
                        keyId = "mapProvider",
                        items = options.map {
                            GroupOptionItem(
                                key = it,
                                id = it.key,
                                title = it.title.localizedString(),
                                description = it.description.localizedString(),
                                tag = null,
                                isTagWarning = false,
                                isPremiumFeatureEnabled = true,
                                isSelected = it.key == currentOption.key
                            )
                        }
                    )
                )

                if (currentOption is MapsSDKProvider.MAPLIBRE) {
                    add(GenericSettingListItem.Spacer(30.dp, keyId = "style_tabs_space"))
                    add(
                        GenericSettingListItem.Tabs(
                            keyId = "style_tabs",
                            tabs = listOf(
                                TAB_LIGHT to MR.strings.setting_mapsProvider_tab_light,
                                TAB_DARK to MR.strings.setting_mapsProvider_tab_dark,
                                TAB_SATELLITE to MR.strings.setting_mapsProvider_tab_satellite,
                            ).map { (id, title) ->
                                GenericSettingListItem.Tabs.Tab(
                                    id = id,
                                    title = title.localizedString(),
                                    isSelected = id == selectedStyleTab
                                )
                            }
                        )
                    )
                    add(GenericSettingListItem.Spacer(20.dp, keyId = "style_tab_content_space"))

                    when (selectedStyleTab) {
                        TAB_LIGHT -> {
                            addStyleSection(
                                prefix = "light",
                                title = MR.strings.setting_mapsProvider_style_light_title.localizedString(),
                                styles = MapStyle.Light.allLightStyles,
                                selectedStyle = currentOption.lightStyle,
                                isCustomSelected = currentOption.lightStyle == MapStyle.Light.CUSTOM,
                                customUrl = currentOption.customLightStyleUrl,
                                canUsePremium = canUserHavePremiumMaps()
                            )
                            add(
                                previewMap(
                                    keyId = "lightMap_${currentOption.lightStyleUri(isSatelliteMaps = false).hashCode()}",
                                    provider = currentOption,
                                    isDarkMode = false,
                                    isSatelliteMode = false
                                )
                            )
                        }

                        TAB_DARK -> {
                            addStyleSection(
                                prefix = "dark",
                                title = MR.strings.setting_mapsProvider_style_dark_title.localizedString(),
                                styles = MapStyle.Dark.allDarkStyles,
                                selectedStyle = currentOption.darkStyle,
                                isCustomSelected = currentOption.darkStyle == MapStyle.Dark.CUSTOM,
                                customUrl = currentOption.customDarkStyleUrl,
                                canUsePremium = canUserHavePremiumMaps()
                            )
                            add(
                                previewMap(
                                    keyId = "darkMap_${currentOption.darkStyleUri(isSatelliteMaps = false).hashCode()}",
                                    provider = currentOption,
                                    isDarkMode = true,
                                    isSatelliteMode = false
                                )
                            )
                        }

                        TAB_SATELLITE -> {
                            addStyleSection(
                                prefix = "satellite",
                                title = MR.strings.setting_mapsProvider_style_satellite_title.localizedString(),
                                styles = MapStyle.Satellite.allSatelliteStyles,
                                selectedStyle = currentOption.satelliteStyle,
                                isCustomSelected = currentOption.satelliteStyle == MapStyle.Satellite.CUSTOM,
                                customUrl = currentOption.customSatelliteStyleUrl,
                                canUsePremium = userRepository.userPlans.value.highestValidPlanConfig.hasPremiumMapStyles
                            )
                            if (currentOption.hasSatelliteMaps) {
                                add(
                                    previewMap(
                                        keyId = "satelliteMap_${currentOption.lightStyleUri(isSatelliteMaps = true).hashCode()}",
                                        provider = currentOption,
                                        isDarkMode = false,
                                        isSatelliteMode = true
                                    )
                                )
                            } else {
                                add(GenericSettingListItem.Spacer(10.dp, keyId = "satellite_unavailable_space"))
                                add(
                                    GenericSettingListItem.Notice(
                                        content = MR.strings.setting_mapsProvider_style_satellite_unavailable.localizedString(),
                                        icon = CoreAppIcons.InfoCircle,
                                        keyId = "satellite_unavailable"
                                    )
                                )
                            }
                        }
                    }
                }

                add(GenericSettingListItem.Spacer(spacing = 80.dp, keyId = "bottom_space"))
            }
        }

        return GenericSettingsScreenState(
            screenTitle = initialScreenTitle,
            alertDialog = null,
            content = GenericSettingsScreenStateContent.ListItems(
                items = contentItems
            )
        )
    }

    override fun handleUiEvent(event: GenericSettingsScreenUiEvent) {
        when (event) {
            is GenericSettingsScreenUiEvent.SelectOptionItem -> {
                if (!event.option.isPremiumFeatureEnabled) {
                    _uiState.update {
                        it.copy(alertDialog = MainAlertDialog.LocationPerformancePremiumInfo)
                    }
                    return
                }

                val currentState = _uiState.value
                val currentItems =
                    (currentState.content as? GenericSettingsScreenStateContent.ListItems)?.items
                        ?: return

                val currentOption = currentMapProvider()

                when (event.option.key) {
                    is MapsSDKProvider -> {
                        val newProvider = event.option.key as MapsSDKProvider
                        if (newProvider.key == currentOption.key) return

                        appPrefs.setAndroidMapSDKProvider(newProvider)
                        _uiState.update { createInitialState() }
                        refreshUserConfig()
                    }

                    is MapStyle -> {
                        val newStyle = event.option.key as MapStyle

                        val mapLibre = currentOption as? MapsSDKProvider.MAPLIBRE ?: return
                        when (newStyle) {
                            is MapStyle.Dark -> appPrefs.setAndroidMapSDKProvider(mapLibre.copy(darkStyle = newStyle))
                            is MapStyle.Light -> appPrefs.setAndroidMapSDKProvider(mapLibre.copy(lightStyle = newStyle))
                            is MapStyle.Satellite -> appPrefs.mapSatelliteStyleKey = newStyle.key
                        }

                        _uiState.update { createInitialState() }
                        refreshUserConfig()
                    }
                }
            }

            is GenericSettingsScreenUiEvent.SelectTab -> {
                selectedStyleTab = event.tab.id
                _uiState.update { createInitialState() }
            }

            is GenericSettingsScreenUiEvent.SubmitTextInput -> {
                val url = event.text.trim()
                when (event.item.keyId) {
                    "light_custom_url" -> appPrefs.mapCustomLightStyleUrl = url
                    "dark_custom_url" -> appPrefs.mapCustomDarkStyleUrl = url
                    "satellite_custom_url" -> appPrefs.mapCustomSatelliteStyleUrl = url
                }
                _uiState.update { createInitialState() }
            }

            is GenericSettingsScreenUiEvent.OnMapInteraction -> {
                _uiState.update { state ->
                    state.copy(
                        content = when (val stateContent = state.content) {
                            is GenericSettingsScreenStateContent.ListItems -> {
                                stateContent.copy(isUserScrollEnabled = !event.isTouchingMap)
                            }

                            else -> state.content
                        }
                    )
                }
            }

            else -> {}
        }
    }

    private fun refreshUserConfig() {
        configRefreshJob?.cancel()
        configRefreshJob = coroutineScope.launch {
            try {
                userConfigRepo.refreshMaybeAndGetConfig(cacheTime = 1.minutes)
            } catch (e: Exception) {
            }

            _uiState.update { createInitialState() }
        }
    }

    private fun MutableList<GenericSettingListItem>.addStyleSection(
        prefix: String,
        title: String,
        styles: List<MapStyle>,
        selectedStyle: MapStyle,
        isCustomSelected: Boolean,
        customUrl: String,
        canUsePremium: Boolean,
    ) {
        add(GenericSettingListItem.Subtitle(content = title, bottomPadding = 10.dp))
        add(
            GenericSettingListItem.GroupOptions(
                defaultId = "${prefix}_${selectedStyle.key}",
                keyId = "${prefix}_styles",
                items = styles.map {
                    GroupOptionItem(
                        key = it,
                        id = "${prefix}_${it.key}",
                        title = it.title,
                        description = null,
                        isSelected = it == selectedStyle,
                        tag = null,
                        isTagWarning = false,
                        isPremiumFeatureEnabled = !it.isPremium || canUsePremium,
                    )
                }
            )
        )

        // the url stays saved when another style is selected, the field is only hidden
        if (isCustomSelected) {
            add(GenericSettingListItem.Spacer(10.dp, keyId = "${prefix}_custom_url_space"))
            add(
                GenericSettingListItem.TextInput(
                    keyId = "${prefix}_custom_url",
                    text = customUrl,
                    hint = MR.strings.setting_mapsProvider_custom_url_hint.localizedString(),
                    placeholder = if (prefix == "satellite") {
                        "https://example.com/{z}/{x}/{y}.jpg"
                    } else {
                        "https://example.com/style.json"
                    },
                    hasError = customUrl.isNotBlank() && MapsSDKProvider.MAPLIBRE.validUrlOrNull(customUrl) == null
                )
            )
            add(GenericSettingListItem.Spacer(10.dp, keyId = "${prefix}_custom_privacy_space"))
            add(
                GenericSettingListItem.Notice(
                    content = MR.strings.setting_mapsProvider_custom_url_privacy.localizedString(),
                    icon = CoreAppIcons.InfoCircle,
                    keyId = "${prefix}_custom_privacy"
                )
            )
        }
    }

    private fun previewMap(
        keyId: String,
        provider: MapsSDKProvider.MAPLIBRE,
        isDarkMode: Boolean,
        isSatelliteMode: Boolean,
    ) = GenericSettingListItem.Map(
        keyId = keyId,
        mapSDKProvider = provider,
        isDarkMode = isDarkMode,
        isSatelliteMode = isSatelliteMode,
        height = 150.dp,
        // hardcoded to Salzburg, Austria
        centerLocation = LatLng(lat = 47.798478, lng = 13.046638),
        zoomLevel = 14f,
        isVisible = true
    )

    private fun currentMapProvider(): MapsSDKProvider {
        return getMapSDKProvider.getProvider()
    }

    private fun canUserHavePremiumMaps(): Boolean {
        return userRepository.userPlans.value.highestValidPlanConfig.hasPremiumMapStyles && !(appPrefs.mapTilerStylesToken ?: appPrefs.mapTilerTokenV1).isNullOrBlank()
    }

    companion object {
        private const val TAB_LIGHT = "light"
        private const val TAB_DARK = "dark"
        private const val TAB_SATELLITE = "satellite"
    }
}
