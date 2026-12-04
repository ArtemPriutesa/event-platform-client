package ua.education.eventplatform.presentation.screen.management

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.education.eventplatform.data.utils.onFailure
import ua.education.eventplatform.data.utils.onSuccess
import ua.education.eventplatform.domain.model.PlatformUser
import ua.education.eventplatform.domain.repository.UsersRepository

data class UsersManagementUiState(
    val users: List<PlatformUser> = emptyList(),
    val isLoading: Boolean = false,
    val busyUserId: String? = null,
    val error: String? = null,
    val infoMessage: String? = null
)

class UsersManagementViewModel(
    private val usersRepository: UsersRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UsersManagementUiState())
    val uiState: StateFlow<UsersManagementUiState> = _uiState.asStateFlow()

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            usersRepository.getUsers()
                .onSuccess { list ->
                    _uiState.update { it.copy(users = list, isLoading = false, error = null) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, error = err) }
                }
        }
    }

    fun toggleRole(user: PlatformUser, role: String) {
        val hasRole = user.roles.any { it.equals(role, ignoreCase = true) }
        viewModelScope.launch {
            _uiState.update { it.copy(busyUserId = user.id, error = null, infoMessage = null) }
            val result = if (hasRole) {
                usersRepository.removeRole(user.id, role)
            } else {
                usersRepository.assignRole(user.id, role)
            }

            result
                .onSuccess { updatedRoles ->
                    _uiState.update { state ->
                        state.copy(
                            busyUserId = null,
                            users = state.users.map { item ->
                                if (item.id == user.id) item.copy(roles = updatedRoles) else item
                            },
                            infoMessage = if (hasRole) {
                                "Роль $role знято з ${user.userName}"
                            } else {
                                "Роль $role призначено для ${user.userName}"
                            }
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(busyUserId = null, error = err) }
                }
        }
    }

    fun deleteUser(user: PlatformUser) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyUserId = user.id, error = null, infoMessage = null) }
            usersRepository.deleteUser(user.id)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            busyUserId = null,
                            users = state.users.filterNot { it.id == user.id },
                            infoMessage = "Користувача ${user.userName} видалено"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(busyUserId = null, error = err) }
                }
        }
    }
}
