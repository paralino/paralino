package app.paralino.core.presentation.groups.member_profile

import app.paralino.core.db.AppPrefs
import app.paralino.core.domain.group.UpdateMemberProfileUseCase
import app.paralino.core.domain.image.ImageSelection
import app.paralino.core.domain.image.asSelection
import app.paralino.core.models.Payload
import app.paralino.core.models.base.ImageModel
import app.paralino.core.models.data
import app.paralino.core.models.mapSuccess
import app.paralino.core.models.settings.FormValidation
import app.paralino.core.presentation.CoreViewModel
import app.paralino.core.presentation.imagepicker.ImagePickerRequest
import app.paralino.core.presentation.imagepicker.ImagePickerRequestType
import app.paralino.core.presentation.imagepicker.ImagePickerResultsDistributor
import app.paralino.core.repo.group.UserGroupLocalDataSource
import app.paralino.core.utils.Emojis
import app.paralino.core.utils.extensions.errorString
import app.paralino.core.utils.extensions.getFormValidationErrorText
import app.paralino.core.utils.extensions.mapToPayload
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditMemberProfileViewModel(
    private val groupId: String,
    private val groupLocal: UserGroupLocalDataSource,
    private val appPrefs: AppPrefs,
    private val updateMemberProfile: UpdateMemberProfileUseCase,
    private val imagePickerResultsDistributor: ImagePickerResultsDistributor,
) : CoreViewModel() {

    private val _uiState = MutableStateFlow<Payload<EditMemberProfileScreenState>>(Payload.Loading)
    val uiState: StateFlow<Payload<EditMemberProfileScreenState>> = _uiState

    private val _eventChannel = Channel<EditMemberProfileScreenEvent?>()
    val events = _eventChannel.receiveAsFlow()

    private val imagePickerRequestKey = imagePickerResultsDistributor.newRequestKey()

    init {
        coroutineScope.launch {
            imagePickerResultsDistributor.results(imagePickerRequestKey).collect { updateImage(it) }
        }
        coroutineScope.launch {
            val member = groupLocal.getMemberOnce(groupId = groupId, userId = appPrefs.userId)
            val group = groupLocal.getGroupOnce(groupId)
            _uiState.value = if (member != null && group != null) {
                val data = member.memberData.data
                Payload.Success(
                    EditMemberProfileScreenState(
                        groupName = group.name,
                        groupImage = group.image,
                        image = (data?.image ?: ImageModel.emoji(Emojis.robot)).asSelection(),
                        name = data?.name ?: ""
                    )
                )
            } else {
                Payload.Error(NullPointerException("No such member"))
            }
        }
    }

    fun imagePickerRequest(): ImagePickerRequest {
        return ImagePickerRequest(imagePickerRequestKey, ImagePickerRequestType.USER, appPrefs.userId, _uiState.value.data?.image?.existingModel)
    }

    fun onEvent(event: EditMemberProfileScreenUiEvent) {
        when (event) {
            EditMemberProfileScreenUiEvent.Save -> save()
            is EditMemberProfileScreenUiEvent.OnNameChange -> updateName(event.name)
        }
    }

    private fun save() {
        val state = _uiState.value.data ?: return
        val name = state.name.trim().replace("\n", " ")

        val nameValidation = FormValidation.TextNotEmpty.validate(name)

        _uiState.update {
            it.mapSuccess { it.copy(hasNameError = !nameValidation.result) }
        }

        if (!nameValidation.result) {
            val errorText = getFormValidationErrorText(
                validation = nameValidation.type
            )
            messageDispatcher.showSnackbar(errorText)
        } else if (!updateMemberProfile.isProcessing(groupId)) {
            updateMemberProfile.updateOwnProfileInGroup(groupId = groupId, userName = name, image = state.image)
                .mapToPayload { it }
                .onEach { result ->
                    when (result) {
                        Payload.Loading -> {
                            _uiState.update { it.mapSuccess { it.copy(actionLoading = true) } }
                        }
                        is Payload.Error -> {
                            _uiState.update { it.mapSuccess { it.copy(actionLoading = null) } }
                            messageDispatcher.showSnackbar(result.exception.errorString())
                        }
                        is Payload.Success -> {
                            _uiState.update { it.mapSuccess { it.copy(actionLoading = false) } }
                            delay(400)
                            _eventChannel.send(EditMemberProfileScreenEvent.ProfileUpdated)
                        }
                    }
                }
                .launchIn(coroutineScope)
        }
    }

    private fun updateName(name: String) {
        if (name.trim().length > EditMemberProfileScreenState.profileNameLengthLimit) return
        updateIfIdle { it.copy(name = name, hasNameError = false) }
    }

    private fun updateImage(image: ImageSelection) {
        updateIfIdle { it.copy(image = image) }
    }

    private fun updateIfIdle(change: (EditMemberProfileScreenState) -> EditMemberProfileScreenState) {
        _uiState.update {
            it.mapSuccess { state -> if (state.actionLoading == true) state else change(state) }
        }
    }
}
