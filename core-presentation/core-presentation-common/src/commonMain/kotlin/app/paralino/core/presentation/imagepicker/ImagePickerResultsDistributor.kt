package app.paralino.core.presentation.imagepicker

import app.paralino.core.models.base.ImageModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlin.uuid.Uuid

class ImagePickerResultsDistributor {

    private val results = MutableSharedFlow<Pair<String, ImageModel>>(extraBufferCapacity = 1)
    private val pendingRequestKeys = MutableStateFlow<Set<String>>(emptySet())

    fun newRequestKey(): String {
        return Uuid.random().toString()
    }

    fun hasPendingRequest(request: ImagePickerRequest): Boolean {
        return request.requestKey in pendingRequestKeys.value
    }

    fun send(request: ImagePickerRequest, image: ImageModel) {
        results.tryEmit(request.requestKey to image)
    }

    fun results(requestKey: String): Flow<ImageModel> {
        return results
            .onStart { pendingRequestKeys.update { it + requestKey } }
            .onCompletion { pendingRequestKeys.update { it - requestKey } }
            .filter { it.first == requestKey }
            .map { it.second }
    }
}
