package ua.education.eventplatform.presentation.screen.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.education.eventplatform.data.utils.onFailure
import ua.education.eventplatform.data.utils.onSuccess
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.CatalogOrganizer
import ua.education.eventplatform.domain.model.CatalogTag
import ua.education.eventplatform.domain.model.CreateEventPayload
import ua.education.eventplatform.domain.model.EventVenue
import ua.education.eventplatform.domain.model.UpdateEventPayload
import ua.education.eventplatform.domain.repository.EventCatalogRepository

data class CreateEditEventUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isEditing: Boolean = false,
    val eventId: Long? = null,
    val eventStatus: String = "Draft",
    val categories: List<CatalogCategory> = emptyList(),
    val organizers: List<CatalogOrganizer> = emptyList(),
    val allTags: List<CatalogTag> = emptyList(),
    val attachedTagNames: Set<String> = emptySet(),
    val selectedOrganizerId: Long? = null,
    val selectedCategoryId: Long? = null,
    val title: String = "",
    val description: String = "",
    val startsAt: String = "2026-12-20T10:00:00Z",
    val endsAt: String = "2026-12-20T18:00:00Z",
    val venueName: String = "",
    val venueAddress: String = "",
    val venueCity: String = "",
    val venueCountry: String = "Україна",
    val venueCapacity: String = "200",
    val error: String? = null,
    val infoMessage: String? = null,
    val busyTagId: Long? = null,
    val savedEvent: CatalogEvent? = null,
    val isCompleted: Boolean = false
) {
    val canSubmit: Boolean
        get() = !isSaving &&
            !isLoading &&
            title.isNotBlank() &&
            selectedCategoryId != null &&
            (isEditing || selectedOrganizerId != null) &&
            startsAt.isNotBlank() &&
            endsAt.isNotBlank() &&
            venueName.isNotBlank() &&
            venueAddress.isNotBlank() &&
            venueCity.isNotBlank() &&
            venueCountry.isNotBlank() &&
            (venueCapacity.toIntOrNull() ?: 0) > 0
}

class CreateEditEventViewModel(
    private val catalogRepository: EventCatalogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateEditEventUiState())
    val uiState: StateFlow<CreateEditEventUiState> = _uiState.asStateFlow()

    private var loadedEventId: Long? = null
    private var hasInitialized: Boolean = false

    fun initialize(eventId: Long?) {
        if (hasInitialized && loadedEventId == eventId) return
        hasInitialized = true
        loadedEventId = eventId

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isEditing = eventId != null,
                    eventId = eventId,
                    error = null,
                    infoMessage = null,
                    isCompleted = false
                )
            }

            val categoriesDeferred = async { catalogRepository.getCategories() }
            val organizersDeferred = async { catalogRepository.getOrganizers() }
            val tagsDeferred = async { catalogRepository.getTags() }
            val eventDeferred = eventId?.let { id -> async { catalogRepository.getEventById(id) } }

            var loadError: String? = null
            var categories = emptyList<CatalogCategory>()
            var organizers = emptyList<CatalogOrganizer>()
            var tags = emptyList<CatalogTag>()
            var existingEvent: CatalogEvent? = null

            categoriesDeferred.await()
                .onSuccess { categories = it }
                .onFailure { loadError = it }
            organizersDeferred.await()
                .onSuccess { organizers = it }
                .onFailure { if (loadError == null) loadError = it }
            tagsDeferred.await()
                .onSuccess { tags = it }
                .onFailure { /* tags optional */ }
            eventDeferred?.await()
                ?.onSuccess { existingEvent = it }
                ?.onFailure { loadError = it }

            _uiState.update { current ->
                val e = existingEvent
                if (e != null) {
                    current.copy(
                        isLoading = false,
                        categories = categories,
                        organizers = organizers,
                        allTags = tags,
                        attachedTagNames = e.tags.toSet(),
                        eventStatus = e.status,
                        selectedOrganizerId = e.organizerId,
                        selectedCategoryId = e.categoryId,
                        title = e.title,
                        description = e.description.orEmpty(),
                        startsAt = e.startsAt,
                        endsAt = e.endsAt,
                        venueName = e.venue?.name.orEmpty(),
                        venueAddress = e.venue?.address.orEmpty(),
                        venueCity = e.venue?.city.orEmpty(),
                        venueCountry = e.venue?.country?.ifBlank { "Україна" } ?: "Україна",
                        venueCapacity = (e.venue?.capacity ?: 200).toString(),
                        error = loadError
                    )
                } else {
                    current.copy(
                        isLoading = false,
                        categories = categories,
                        organizers = organizers,
                        allTags = tags,
                        selectedOrganizerId = current.selectedOrganizerId ?: organizers.firstOrNull()?.id,
                        selectedCategoryId = current.selectedCategoryId ?: categories.firstOrNull()?.id,
                        error = loadError
                    )
                }
            }
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, error = null) }
    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value, error = null) }
    fun onOrganizerSelected(id: Long) = _uiState.update { it.copy(selectedOrganizerId = id, error = null) }
    fun onCategorySelected(id: Long) = _uiState.update { it.copy(selectedCategoryId = id, error = null) }
    fun onStartsAtChange(value: String) = _uiState.update { it.copy(startsAt = value, error = null) }
    fun onEndsAtChange(value: String) = _uiState.update { it.copy(endsAt = value, error = null) }
    fun onVenueNameChange(value: String) = _uiState.update { it.copy(venueName = value, error = null) }
    fun onVenueAddressChange(value: String) = _uiState.update { it.copy(venueAddress = value, error = null) }
    fun onVenueCityChange(value: String) = _uiState.update { it.copy(venueCity = value, error = null) }
    fun onVenueCountryChange(value: String) = _uiState.update { it.copy(venueCountry = value, error = null) }
    fun onVenueCapacityChange(value: String) = _uiState.update {
        it.copy(venueCapacity = value.filter { ch -> ch.isDigit() }, error = null)
    }

    fun clearFeedback() = _uiState.update { it.copy(error = null, infoMessage = null) }

    fun save() {
        val s = _uiState.value
        val categoryId = s.selectedCategoryId
        val capacity = s.venueCapacity.toIntOrNull()
        if (categoryId == null || capacity == null || capacity <= 0) {
            _uiState.update { it.copy(error = "Перевірте категорію та місткість локації (має бути > 0).") }
            return
        }

        val venue = EventVenue(
            name = s.venueName.trim(),
            address = s.venueAddress.trim(),
            city = s.venueCity.trim(),
            country = s.venueCountry.trim(),
            capacity = capacity
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null, infoMessage = null) }
            if (s.isEditing && s.eventId != null) {
                val payload = UpdateEventPayload(
                    categoryId = categoryId,
                    title = s.title.trim(),
                    description = s.description.trim().takeIf { it.isNotBlank() },
                    startsAt = s.startsAt.trim(),
                    endsAt = s.endsAt.trim(),
                    venue = venue
                )
                catalogRepository.updateEvent(s.eventId, payload)
                    .onSuccess {
                        _uiState.update {
                            it.copy(isSaving = false, infoMessage = "Зміни збережено.", isCompleted = true)
                        }
                    }
                    .onFailure { err ->
                        _uiState.update { it.copy(isSaving = false, error = err) }
                    }
            } else {
                val organizerId = s.selectedOrganizerId
                if (organizerId == null) {
                    _uiState.update { it.copy(isSaving = false, error = "Оберіть організатора.") }
                    return@launch
                }
                val payload = CreateEventPayload(
                    organizerId = organizerId,
                    categoryId = categoryId,
                    title = s.title.trim(),
                    description = s.description.trim().takeIf { it.isNotBlank() },
                    startsAt = s.startsAt.trim(),
                    endsAt = s.endsAt.trim(),
                    venue = venue
                )
                catalogRepository.createEvent(payload)
                    .onSuccess { created ->
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                savedEvent = created,
                                infoMessage = "Подію створено.",
                                isCompleted = true
                            )
                        }
                    }
                    .onFailure { err ->
                        _uiState.update { it.copy(isSaving = false, error = err) }
                    }
            }
        }
    }

    fun publishEvent() {
        val id = _uiState.value.eventId ?: return
        runLifecycleAction("Опубліковано", "Published") { catalogRepository.publishEvent(id) }
    }

    fun finishEvent() {
        val id = _uiState.value.eventId ?: return
        runLifecycleAction("Подію завершено", "Finished") { catalogRepository.finishEvent(id) }
    }

    fun cancelEvent() {
        val id = _uiState.value.eventId ?: return
        runLifecycleAction("Подію скасовано", "Cancelled") { catalogRepository.cancelEvent(id) }
    }

    fun deleteEvent() {
        val id = _uiState.value.eventId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null, infoMessage = null) }
            catalogRepository.deleteEvent(id)
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false, infoMessage = "Подію видалено.", isCompleted = true) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSaving = false, error = err) }
                }
        }
    }

    fun toggleTag(tag: CatalogTag) {
        val id = _uiState.value.eventId ?: return
        val currentlyAttached = tag.name in _uiState.value.attachedTagNames
        viewModelScope.launch {
            _uiState.update { it.copy(busyTagId = tag.id, error = null) }
            val result = if (currentlyAttached) {
                catalogRepository.removeTag(id, tag.id)
            } else {
                catalogRepository.addTag(id, tag.id)
            }
            result
                .onSuccess {
                    _uiState.update { state ->
                        val updated = if (currentlyAttached) {
                            state.attachedTagNames - tag.name
                        } else {
                            state.attachedTagNames + tag.name
                        }
                        state.copy(busyTagId = null, attachedTagNames = updated)
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(busyTagId = null, error = err) }
                }
        }
    }

    private fun runLifecycleAction(
        successText: String,
        newStatus: String,
        action: suspend () -> ua.education.eventplatform.data.utils.Result<Unit>
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null, infoMessage = null) }
            action()
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            eventStatus = newStatus,
                            infoMessage = successText
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSaving = false, error = err) }
                }
        }
    }
}
