package app.paralino.core.presentation.settings.editprofile

import app.paralino.core.db.AppPrefs
import app.paralino.core.domain.image.ImageSelection
import app.paralino.core.domain.image.ResolveEncryptedImageFileUseCase
import app.paralino.core.domain.user.UpdateUserDataUseCase
import app.paralino.core.models.Payload
import app.paralino.core.models.base.ImageModel
import app.paralino.core.models.base.ImageType
import app.paralino.core.models.data
import app.paralino.core.models.settings.FormValidation
import app.paralino.core.presentation.CoreViewModel
import app.paralino.core.presentation.imagepicker.ImagePickerRequest
import app.paralino.core.presentation.imagepicker.ImagePickerRequestType
import app.paralino.core.presentation.imagepicker.ImagePickerResultsDistributor
import app.paralino.core.repo.group.UserGroupLocalDataSource
import app.paralino.core.repo.user.UserRepository
import app.paralino.core.utils.Emojis
import app.paralino.core.utils.extensions.errorString
import app.paralino.core.utils.extensions.getFormValidationErrorText
import app.paralino.core.utils.extensions.mapToPayload
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditProfileViewModel constructor(
    private val userRepository: UserRepository,
    private val updateUserData: UpdateUserDataUseCase,
    private val imagePickerResultsDistributor: ImagePickerResultsDistributor,
    private val groupLocal: UserGroupLocalDataSource,
    private val appPrefs: AppPrefs,
    private val resolveImage: ResolveEncryptedImageFileUseCase,
) : CoreViewModel() {

    private val _uiState = MutableStateFlow<EditProfileScreenState>(
        EditProfileScreenState.fromUser(userRepository.cachedUser?.data?.data)
    )
    val uiState: Flow<EditProfileScreenState> = _uiState

    private val _eventChannel = Channel<EditProfileScreenEvent?>()
    val events = _eventChannel.receiveAsFlow()

    private val userId = userRepository.cachedUser?.id

    val currentUserId: String get() = appPrefs.userId

    private val imagePickerRequestKey = imagePickerResultsDistributor.newRequestKey()

    init {
        coroutineScope.launch {
            imagePickerResultsDistributor.results(imagePickerRequestKey)
                .collect { onImageChange(it) }
        }
        coroutineScope.launch {
            combine(
                userRepository.localUser,
                groupLocal.getMembersWithGroupForUser(appPrefs.userId)
            ) { user, members ->
                val userData = user.data?.data?.data ?: return@combine emptyList()
                members.mapNotNull { item ->
                    val memberData = item.member.member.memberData.data ?: return@mapNotNull null
                    EditProfileOtherGroupItem(
                        groupId = item.group.id,
                        groupName = item.group.name,
                        memberName = memberData.name,
                        memberImage = memberData.image ?: ImageModel.emoji(Emojis.robot),
                        isSameAsDefault = memberData.name == userData.userName && isSameImage(
                            memberData.image,
                            userData.userImage
                        )
                    )
                }.sortedBy { it.groupName }
            }.collect { otherGroups ->
                _uiState.update { state ->
                    // groups same as default are preselected, keep user's choice for already known ones
                    val knownIds = state.otherGroups.map { it.groupId }.toSet()
                    val newSelected =
                        otherGroups.filter { it.groupId !in knownIds && it.isSameAsDefault }
                            .map { it.groupId }
                    val groupIds = otherGroups.map { it.groupId }.toSet()
                    state.copy(
                        otherGroups = otherGroups,
                        selectedGroupIds = (state.selectedGroupIds + newSelected).filter { it in groupIds }
                            .toSet()
                    )
                }
            }
        }
    }

    private suspend fun isSameImage(a: ImageModel?, b: ImageModel?): Boolean {
        if (a?.getImageType() != ImageType.fileWithKey || b?.getImageType() != ImageType.fileWithKey) {
            return a?.image == b?.image
        }
        val aBytes = resolveImage.observe(a).first() ?: return true
        val bBytes = resolveImage.observe(b).first() ?: return true
        return aBytes.contentEquals(bBytes)
    }

    fun imagePickerRequest(): ImagePickerRequest {
        return ImagePickerRequest(
            requestKey = imagePickerRequestKey,
            type = ImagePickerRequestType.USER,
            resourceId = userId,
            selectedImage = _uiState.value.image.existingModel
        )
    }

    fun proceed() {
        val image = _uiState.value.image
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
        } else if (!updateUserData.isProcessingAny()) {
            val state = _uiState.value
            val user = userRepository.cachedUser
            val saved = EditProfileScreenState.fromUser(user?.data?.data)
            val hasChanges =
                user?.hasValidData != true || name != saved.name || image != saved.image
            val groupIds = when {
                state.otherGroups.isEmpty() || user?.hasValidData != true -> null
                hasChanges -> state.selectedGroupIds
                else -> state.otherGroups
                    .filter { it.groupId in state.selectedGroupIds && !it.isSameAsDefault }
                    .map { it.groupId }
                    .toSet()
            }

            if (!hasChanges && groupIds.isNullOrEmpty()) {
                _eventChannel.trySend(EditProfileScreenEvent.ProfileUpdated)
                return
            }

            updateUserData.updateUserData(
                userName = name,
                image = image,
                groupIds = groupIds,
                updateDefaultProfile = hasChanges
            )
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

    fun onGroupToggle(groupId: String) {
        if (_uiState.value.actionLoading == true) return
        _uiState.update {
            val selected = if (groupId in it.selectedGroupIds) {
                it.selectedGroupIds - groupId
            } else {
                it.selectedGroupIds + groupId
            }
            it.copy(selectedGroupIds = selected)
        }
    }

    fun onAllGroupsToggle() {
        if (_uiState.value.actionLoading == true) return
        _uiState.update {
            it.copy(
                selectedGroupIds = if (it.areAllGroupsSelected) {
                    emptySet()
                } else {
                    it.otherGroups.map { it.groupId }.toSet()
                }
            )
        }
    }

    fun onNameChange(name: String) {
        if (_uiState.value.actionLoading == true) return
        if (name.trim().length > EditProfileScreenState.profileNameLengthLimit) return

        _uiState.update { it.copy(name = name, hasNameError = false) }
    }
}