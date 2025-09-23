package co.zw.floki.observe.ui.roadMap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import co.zw.floki.observe.App
import co.zw.floki.observe.data.roadMap.Course
import co.zw.floki.observe.data.roadMap.CourseRepository
import co.zw.floki.observe.data.roadMap.CourseRepositoryImpl
import co.zw.floki.observe.data.roadMap.RoadmapNode
import co.zw.floki.observe.data.roadMap.RoadmapNodeRepository
import co.zw.floki.observe.data.roadMap.RoadmapNodeRepositoryImpl
import co.zw.floki.observe.data.roadMap.mockCourseRepository
import co.zw.floki.observe.data.roadMap.mockRoadmapNodeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class RoadMapScreen {
    Home ,
    ListAllCourseScreen ,
    EditCourseScreen ,
    RenderRoadmapScreen ,
    EditRoadmapNodeScreen ,
}

sealed class State {
    object Loading : State()
    data class Error(val message: String) : State()
    object Success : State()
}


data class CourseState (
    val allCourses : State = State.Loading ,
    val eachCourseLoading : Set<Course> = emptySet() ,
    val eachCourseError : Map<Course , String> = emptyMap()  ,
)

data class RoadmapNodeState (
    val allRoadmapNodes : State = State.Loading ,
    val eachRoadmapNodeLoading : Set<RoadmapNode> = emptySet() ,
    val eachRoadmapNodeError : Map<RoadmapNode , String> = emptyMap() ,
    val screen : RoadMapScreen = RoadMapScreen.Home
)

data class UiState (
    val courseState : CourseState = CourseState() ,
    val roadmapNodeState : RoadmapNodeState = RoadmapNodeState() ,
)


class RoadMapViewModel (
    private val roadMapNodeRepository : RoadmapNodeRepository ,
    private val courseRepository : CourseRepository
): ViewModel(){

    private val _uiState = MutableStateFlow(UiState())
    val uiState : StateFlow<UiState> = _uiState.asStateFlow()

    val allCourses = courseRepository.getAll()
        .onEach {
            // remove error
            _uiState.value = _uiState.value.copy(
                courseState = _uiState.value.courseState.copy(
                    allCourses = State.Success ,
                )
            )
        }
        .catch {
            _uiState.value = _uiState.value.copy(
                courseState = _uiState.value.courseState.copy(
                    allCourses = State.Error(it.message ?: "Unknown error")
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val allRoadmapNodes = roadMapNodeRepository.getAll()
        .onEach {
            // remove error
            _uiState.value = _uiState.value.copy(
                roadmapNodeState = _uiState.value.roadmapNodeState.copy(
                    allRoadmapNodes = State.Success ,
                )
            )
        }
        .catch {
            _uiState.value = _uiState.value.copy(
                roadmapNodeState = _uiState.value.roadmapNodeState.copy(
                    allRoadmapNodes = State.Error(it.message ?: "Unknown error")
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    // course related operations
    fun insertCourse(course : Course) {
        // set this course into loading state
        _uiState.value = _uiState.value.copy(
            courseState = _uiState.value.courseState.copy(
                eachCourseLoading = _uiState.value.courseState.eachCourseLoading + course
            )
        )
        viewModelScope.launch {
            courseRepository.insert(course)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        courseState = _uiState.value.courseState.copy(
                            eachCourseError = _uiState.value.courseState.eachCourseError - course
                        )
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        courseState = _uiState.value.courseState.copy(
                            eachCourseError = _uiState.value.courseState.eachCourseError + (course to "unknown error" )
                        )
                    )
                }

            // remove loading state
            _uiState.value = _uiState.value.copy(
                courseState = _uiState.value.courseState.copy(
                    eachCourseLoading = _uiState.value.courseState.eachCourseLoading - course
                )
            )
        }
    }

    fun deleteCourse(course : Course) {
        _uiState.value = _uiState.value.copy(
            courseState = _uiState.value.courseState.copy(
                eachCourseLoading = _uiState.value.courseState.eachCourseLoading + course
            )
        )

        viewModelScope.launch {
            courseRepository.delete(course)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        courseState = _uiState.value.courseState.copy(
                            eachCourseError = _uiState.value.courseState.eachCourseError - course
                        )
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        courseState = _uiState.value.courseState.copy(
                            eachCourseError = _uiState.value.courseState.eachCourseError + (course to "unknown error" )
                        )
                    )
                }

            // remove loading state
            _uiState.value = _uiState.value.copy(
                courseState = _uiState.value.courseState.copy(
                    eachCourseLoading = _uiState.value.courseState.eachCourseLoading - course
                )
            )

        }
    }

    // roadmap node related operations
    fun insertRoadmapNode(roadmapNode : RoadmapNode) {

        _uiState.value = _uiState.value.copy(
            roadmapNodeState = _uiState.value.roadmapNodeState.copy(
                eachRoadmapNodeLoading = _uiState.value.roadmapNodeState.eachRoadmapNodeLoading + roadmapNode
            )
        )

        viewModelScope.launch {
            roadMapNodeRepository.insert(roadmapNode)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        roadmapNodeState = _uiState.value.roadmapNodeState.copy(
                            eachRoadmapNodeError = _uiState.value.roadmapNodeState.eachRoadmapNodeError - roadmapNode
                        )
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        roadmapNodeState = _uiState.value.roadmapNodeState.copy(
                            eachRoadmapNodeError = _uiState.value.roadmapNodeState.eachRoadmapNodeError + (roadmapNode to "unknown error" )
                        )
                    )
                }

            // remove loading state
            _uiState.value = _uiState.value.copy(
                roadmapNodeState = _uiState.value.roadmapNodeState.copy(
                    eachRoadmapNodeLoading = _uiState.value.roadmapNodeState.eachRoadmapNodeLoading - roadmapNode
                )
            )

        }

    }

    fun deleteRoadmapNode(roadmapNode : RoadmapNode) {
        _uiState.value = _uiState
            .value.copy(
                roadmapNodeState = _uiState.value.roadmapNodeState.copy(
                    eachRoadmapNodeLoading = _uiState.value.roadmapNodeState.eachRoadmapNodeLoading + roadmapNode
                )
            )

        viewModelScope.launch {
            roadMapNodeRepository.delete(roadmapNode)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        roadmapNodeState = _uiState.value.roadmapNodeState.copy(
                            eachRoadmapNodeError = _uiState.value.roadmapNodeState.eachRoadmapNodeError - roadmapNode
                        )
                    )
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        roadmapNodeState = _uiState.value.roadmapNodeState.copy(
                            eachRoadmapNodeError = _uiState.value.roadmapNodeState.eachRoadmapNodeError + (roadmapNode to "unknown error" )
                        )
                    )
                }

            // remove loading state
            _uiState.value = _uiState.value.copy(
                roadmapNodeState = _uiState.value.roadmapNodeState.copy(
                    eachRoadmapNodeLoading = _uiState.value.roadmapNodeState.eachRoadmapNodeLoading - roadmapNode
                )
            )

        }
    }

    // navigation
    fun navigateTo(screen : RoadMapScreen) {
        _uiState.value = _uiState.value.copy(
            roadmapNodeState = _uiState.value.roadmapNodeState.copy(
                screen = screen
            )
        )
    }

}

class RoadMapViewModelFactory : ViewModelProvider.Factory{

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if(modelClass.isAssignableFrom(RoadMapViewModel::class.java)){
            @Suppress("UNCHECKED_CAST")
            val roadMapNodeRepository = RoadmapNodeRepositoryImpl(App.database.roadmapNodeDao())
            val courseRepository = CourseRepositoryImpl(App.database.courseDao())
            return RoadMapViewModel(roadMapNodeRepository , courseRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }

}


val mockRoadMapViewModel = RoadMapViewModel  (
    roadMapNodeRepository =  mockRoadmapNodeRepository ,
    courseRepository = mockCourseRepository
)