package app.paralino.core.presentation.settings.editprofile

import app.paralino.core.domain.user.UpdateUserDataUseCase
import app.paralino.core.models.Payload
import app.paralino.core.models.base.ImageModel
import app.paralino.core.models.data
import app.paralino.core.models.settings.FormValidation
import app.paralino.core.models.user.UserMeData
import app.paralino.core.presentation.CoreViewModel
import app.paralino.core.presentation.imagepicker.ImagePickerRequest
import app.paralino.core.presentation.imagepicker.ImagePickerRequestType
import app.paralino.core.presentation.imagepicker.ImagePickerResultsDistributor
import app.paralino.core.presentation.imagepicker.ImageSelection
import app.paralino.core.repo.user.UserRepository
import app.paralino.core.utils.Emojis
import app.paralino.core.utils.extensions.errorString
import app.paralino.core.utils.extensions.getFormValidationErrorText
import app.paralino.core.utils.extensions.mapToPayload
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditProfileViewModel constructor(
    private val userRepository: UserRepository,
    private val updateUserData: UpdateUserDataUseCase,
    private val imagePickerResultsDistributor: ImagePickerResultsDistributor,
) : CoreViewModel() {

    private val _uiState = MutableStateFlow<EditProfileScreenState>(
        EditProfileScreenState.fromUser(userRepository.cachedUser?.data?.data)
    )
    val uiState: Flow<EditProfileScreenState> = _uiState

    private val _eventChannel = Channel<EditProfileScreenEvent?>()
    val events = _eventChannel.receiveAsFlow()

    private val userId = userRepository.cachedUser?.id

    private val imagePickerRequestKey = imagePickerResultsDistributor.newRequestKey()

    init {
        coroutineScope.launch {
            imagePickerResultsDistributor.results(imagePickerRequestKey).collect { onImageChange(it) }
        }
    }

    fun imagePickerRequest(): ImagePickerRequest {
        return ImagePickerRequest(imagePickerRequestKey, ImagePickerRequestType.USER, userId, _uiState.value.image.existingModel)
    }

    fun proceed() {
        val image = _uiState.value.image.modelForSaving(
            fallback = userRepository.cachedUser?.data?.data?.userImage ?: ImageModel.emoji(Emojis.robot)
        )
        val name = _uiState.value.name.trim().replace("\n", " ")

        val nameValidation = FormValidation.TextNotEmpty.validate(name)

        _uiState.update {
            it.copy(hasNameError = !nameValidation.result)
        }

        if (!nameValidation.result) {
            val errorText = getFormValidationErrorText(
                validation = nameValidation.type
            )
            messageDispatcher.showSnackbar(errorText)
        } else if (!updateUserData.isProcessingAny()){
            val userData = UserMeData(userImage = image, userName = name)
            updateUserData.updateUserData(userData)
                .mapToPayload { it }
                .onEach { result ->
                    when (result) {
                        Payload.Loading -> {
                            _uiState.update { it.copy(actionLoading = true) }
                        }
                        is Payload.Error -> {
                            _uiState.update { it.copy(actionLoading = null) }
                            messageDispatcher.showSnackbar(result.exception.errorString())
                        }
                        is Payload.Success -> {
                            _uiState.update { it.copy(actionLoading = false) }
                            delay(400)
                            _eventChannel.send(EditProfileScreenEvent.ProfileUpdated)
                        }
                    }
                }
                .launchIn(coroutineScope)
        }
    }

    fun onImageChange(image: ImageSelection) {
        if (_uiState.value.actionLoading == true) return
        _uiState.update { it.copy(image = image) }
    }

    fun onNameChange(name: String) {
        if (_uiState.value.actionLoading == true) return
        if (name.trim().length > EditProfileScreenState.profileNameLengthLimit) return

        _uiState.update { it.copy(name = name, hasNameError = false) }
    }
}