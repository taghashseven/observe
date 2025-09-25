package co.zw.floki.observe.ui.thing

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import co.zw.floki.observe.App
import co.zw.floki.observe.data.product.Thing
import co.zw.floki.observe.data.product.ThingRepository
import co.zw.floki.observe.data.product.ThingRepositoryImpl
import co.zw.floki.observe.data.product.mockThingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class State {
    object Loading : State()
    data class Error(val message: String) : State()
    object Success : State()
}


enum class ThingsScreen {
    Home ,
    ThingEditScreen ,
    ThingsList ,

}

data class ThingsUiState (
    val screen : ThingsScreen = ThingsScreen.Home ,
    val thingsState : ThingsState = ThingsState() ,
)

data class ThingsState (
    val allThingsState : State = State.Loading ,
    val eachThingLoading : Set<Thing> = emptySet() ,
    val eachThingError : Map<Thing , String> = emptyMap()  ,
)

class ThingsViewModel (
    private val repository : ThingRepository
): ViewModel(){

    private val _uiState = MutableStateFlow(ThingsUiState())
    val uiState : StateFlow<ThingsUiState> = _uiState.asStateFlow()

    private var screenStack : List<ThingsScreen> = listOf(ThingsScreen.Home)

    private val _currentThing = MutableStateFlow<Thing>(Thing())
    val currentThing : StateFlow<Thing?> = _currentThing.asStateFlow()

    val allThings = repository.getAll()
        .onEach {
            _uiState.value = _uiState.value.copy(
               thingsState = _uiState.value.thingsState.copy(
                   allThingsState = State.Success
               )
            )
        }
        .catch {
            _uiState.value = _uiState.value.copy(
                thingsState = _uiState.value.thingsState.copy(
                    allThingsState = State.Error(it.message ?: "Unknown error")
                )
            )
        }
        .stateIn(
            scope = viewModelScope ,
            started = SharingStarted.Eagerly ,
            initialValue = emptyList()
        )

    fun insert(thing : Thing){
        _uiState.value = _uiState.value.copy(
            thingsState = _uiState.value.thingsState.copy(
                eachThingLoading = _uiState.value.thingsState.eachThingLoading + thing
            )
        )
        viewModelScope.launch {
            repository.insert(thing)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        thingsState = _uiState.value.thingsState.copy(
                            eachThingError = _uiState.value.thingsState.eachThingError - thing ,
                            eachThingLoading = _uiState.value.thingsState.eachThingLoading - thing
                        )
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        thingsState = _uiState.value.thingsState.copy(
                            eachThingError = _uiState.value.thingsState.eachThingError + (thing to "Error"),
                            eachThingLoading = _uiState.value.thingsState.eachThingLoading - thing
                        )
                    )
                }
        }
    }

    fun delete(thing : Thing){

        _uiState.value = _uiState.value.copy(
            thingsState = _uiState.value.thingsState.copy(
                eachThingLoading = _uiState.value.thingsState.eachThingLoading + thing
            )
        )

        viewModelScope.launch {
            repository.delete(thing)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        thingsState = _uiState.value.thingsState.copy(
                            eachThingError = _uiState.value.thingsState.eachThingError - thing ,
                            eachThingLoading = _uiState.value.thingsState.eachThingLoading - thing
                        )
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        thingsState = _uiState.value.thingsState.copy(
                            eachThingError = _uiState.value.thingsState.eachThingError + (thing to "Error"),
                            eachThingLoading = _uiState.value.thingsState.eachThingLoading - thing
                        )
                    )
                }
        }
    }

    fun navigateTo(screen : ThingsScreen){
        if(screen == ThingsScreen.Home){
            screenStack = listOf(ThingsScreen.Home)
            _uiState.value = _uiState.value.copy(
                screen = screen
            )
        }
        else{
            screenStack = screenStack + screen
            _uiState.value = _uiState.value.copy(
                screen = screen
            )
        }

    }

    fun onBack(){
        if(screenStack.size > 1){
            screenStack = screenStack.dropLast(1)
            _uiState.value = _uiState.value.copy(
                screen = screenStack.last()
            )
        }
        else{
            navigateTo(ThingsScreen.Home)
        }
    }

    // current thing
    fun updateCurrentThing(thing : Thing){
        _currentThing.value = thing
        Log.d("ThingsViewModel", "updateCurrentThing: $thing")
    }
}

class ThingsViewModelFactory: ViewModelProvider.Factory {
    override fun <T : ViewModel> create (modelClass : Class<T>) : T {
        if (modelClass.isAssignableFrom(ThingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            val repository = App.database.thingDao()
            return ThingsViewModel(ThingRepositoryImpl(repository)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")

    }
}

val mockThingsViewModel = ThingsViewModel(mockThingsRepository)