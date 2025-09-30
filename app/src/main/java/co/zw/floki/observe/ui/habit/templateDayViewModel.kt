package co.zw.floki.observe.ui.habit


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import co.zw.floki.observe.App
import co.zw.floki.observe.data.habits.DayTemplate
import co.zw.floki.observe.data.habits.DayTemplateRepository
import co.zw.floki.observe.data.habits.DayTemplateRepositoryImpl
import co.zw.floki.observe.data.habits.mockDayTemplateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DayTemplateUiState(
    val eachTemplateLoading: Set<DayTemplate> = emptySet(),
    val eachTemplateError: Map<DayTemplate, String> = emptyMap(),
    val allTemplatesState: State = State.Loading,
)

class DayTemplateViewModel(
    private val templateRepository: DayTemplateRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DayTemplateUiState())
    val uiState: StateFlow<DayTemplateUiState> = _uiState.asStateFlow()

    private val _currentTemplate = MutableStateFlow<DayTemplate>(
        DayTemplate(name = "", routine = emptyList())
    )
    val currentTemplate: StateFlow<DayTemplate> = _currentTemplate.asStateFlow()

    val dayTemplates = templateRepository.getAll()
        .onEach {
            _uiState.value = _uiState.value.copy(
                allTemplatesState = State.Success ,
            )
        }
        .catch {
            _uiState.value = _uiState.value.copy(
                allTemplatesState = State.Error("error loading templates")
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    fun setCurrentTemplate(template: DayTemplate) {
        _currentTemplate.value = template
    }

    fun insert(template: DayTemplate) {
        _currentTemplate.value = template
        _uiState.value = _uiState.value.copy(
            eachTemplateLoading = _uiState.value.eachTemplateLoading + template
        )
        viewModelScope.launch {
            templateRepository.insert(template)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        eachTemplateError = _uiState.value.eachTemplateError - template,
                        eachTemplateLoading = _uiState.value.eachTemplateLoading - template
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        eachTemplateError = _uiState.value.eachTemplateError + (template to "Error"),
                        eachTemplateLoading = _uiState.value.eachTemplateLoading - template
                    )
                }
        }
    }

   fun delete(template: DayTemplate) {

        _uiState.value = _uiState.value.copy(
            eachTemplateLoading = _uiState.value.eachTemplateLoading + template
        )

        viewModelScope.launch {
            templateRepository.delete(template)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        eachTemplateError = _uiState.value.eachTemplateError - template,
                        eachTemplateLoading = _uiState.value.eachTemplateLoading - template
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        eachTemplateError = _uiState.value.eachTemplateError + (template to "Error"),
                        eachTemplateLoading = _uiState.value.eachTemplateLoading - template
                    )
                }
        }

    }

    suspend fun getTemplate(name: String): DayTemplate? {
        return templateRepository.get(name)
    }
}

class DayTemplateViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DayTemplateViewModel::class.java)) {
            val repository = DayTemplateRepositoryImpl(App.database.dayTemplateDao())
            return DayTemplateViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

val mockDayTemplateViewModel = DayTemplateViewModel(
    mockDayTemplateRepository
)