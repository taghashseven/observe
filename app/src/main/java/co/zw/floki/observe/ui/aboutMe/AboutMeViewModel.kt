package co.zw.floki.observe.ui.aboutMe

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import co.zw.floki.observe.App
import co.zw.floki.observe.data.me.AboutMe
import co.zw.floki.observe.data.me.AboutMeRepository
import co.zw.floki.observe.data.me.AboutMeRepositoryImpl
import co.zw.floki.observe.data.me.mockAboutMeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class AboutMeState {
    object Loading : AboutMeState()
    data class Error(val message: String) : AboutMeState()
    object Success : AboutMeState()
}

enum class AboutMeScreen {
    Home,
    AboutMeEdit,
    AboutMeList,
}

data class AboutMeUiState(
    val screen: AboutMeScreen = AboutMeScreen.Home,
    val state: AboutMeDataState = AboutMeDataState(),
)

data class AboutMeDataState(
    val allAboutMeState: AboutMeState = AboutMeState.Loading,
    val eachLoading: Set<AboutMe> = emptySet(),
    val eachError: Map<AboutMe, String> = emptyMap(),
)

class AboutMeViewModel(
    private val repository: AboutMeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AboutMeUiState())
    val uiState: StateFlow<AboutMeUiState> = _uiState.asStateFlow()

    private var screenStack: List<AboutMeScreen> = listOf(AboutMeScreen.Home)

    private val _currentAboutMe = MutableStateFlow<AboutMe>(AboutMe())
    val currentAboutMe: StateFlow<AboutMe?> = _currentAboutMe.asStateFlow()

    val allAboutMe = repository.getAll()
        .onEach {
            _uiState.value = _uiState.value.copy(
                state = _uiState.value.state.copy(
                    allAboutMeState = AboutMeState.Success
                )
            )
        }
        .catch {
            _uiState.value = _uiState.value.copy(
                state = _uiState.value.state.copy(
                    allAboutMeState = AboutMeState.Error(it.message ?: "Unknown error")
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    fun insert(aboutMe: AboutMe) {
        _uiState.value = _uiState.value.copy(
            state = _uiState.value.state.copy(
                eachLoading = _uiState.value.state.eachLoading + aboutMe
            )
        )
        viewModelScope.launch {
            try {
                repository.insert(aboutMe)
                _uiState.value = _uiState.value.copy(
                    state = _uiState.value.state.copy(
                        eachError = _uiState.value.state.eachError - aboutMe,
                        eachLoading = _uiState.value.state.eachLoading - aboutMe
                    )
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    state = _uiState.value.state.copy(
                        eachError = _uiState.value.state.eachError + (aboutMe to "Error"),
                        eachLoading = _uiState.value.state.eachLoading - aboutMe
                    )
                )
            }
        }
    }

    fun delete(aboutMe: AboutMe) {
        _uiState.value = _uiState.value.copy(
            state = _uiState.value.state.copy(
                eachLoading = _uiState.value.state.eachLoading + aboutMe
            )
        )
        viewModelScope.launch {
            try {
                repository.delete(aboutMe)
                _uiState.value = _uiState.value.copy(
                    state = _uiState.value.state.copy(
                        eachError = _uiState.value.state.eachError - aboutMe,
                        eachLoading = _uiState.value.state.eachLoading - aboutMe
                    )
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    state = _uiState.value.state.copy(
                        eachError = _uiState.value.state.eachError + (aboutMe to "Error"),
                        eachLoading = _uiState.value.state.eachLoading - aboutMe
                    )
                )
            }
        }
    }

    fun navigateTo(screen: AboutMeScreen) {
        if (screen == AboutMeScreen.Home) {
            screenStack = listOf(AboutMeScreen.Home)
            _uiState.value = _uiState.value.copy(screen = screen)
        } else {
            screenStack = screenStack + screen
            _uiState.value = _uiState.value.copy(screen = screen)
        }
    }

    fun onBack() {
        if (screenStack.size > 1) {
            screenStack = screenStack.dropLast(1)
            _uiState.value = _uiState.value.copy(screen = screenStack.last())
        } else {
            navigateTo(AboutMeScreen.Home)
        }
    }

    fun updateCurrentAboutMe(aboutMe: AboutMe) {
        _currentAboutMe.value = aboutMe
        Log.d("AboutMeViewModel", "updateCurrentAboutMe: $aboutMe")
    }
}

class AboutMeViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AboutMeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            val repository = App.database.aboutMeDao()
            return AboutMeViewModel(AboutMeRepositoryImpl(repository)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

val mockAboutMeViewModel = AboutMeViewModel(mockAboutMeRepository)
