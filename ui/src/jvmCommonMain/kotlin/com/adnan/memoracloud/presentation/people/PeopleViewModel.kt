package com.adnan.memoracloud.presentation.people

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adnan.memoracloud.domain.model.DeleteScope
import com.adnan.memoracloud.domain.model.DriveFile
import com.adnan.memoracloud.domain.model.Person
import com.adnan.memoracloud.domain.repository.FileRepository
import com.adnan.memoracloud.domain.repository.PeopleRepository
import com.adnan.memoracloud.core.people.FaceScanState
import com.adnan.memoracloud.core.people.PeopleScanner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PeopleViewModel(
    private val peopleRepository: PeopleRepository,
    private val scanner: PeopleScanner,
    private val fileRepository: FileRepository
) : ViewModel() {

    val people: StateFlow<List<Person>> = peopleRepository.observePeople()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val scanState: StateFlow<FaceScanState> = scanner.state

    private val _selectedId = MutableStateFlow<String?>(null)
    val selectedId: StateFlow<String?> = _selectedId.asStateFlow()

    private val _photos = MutableStateFlow<List<DriveFile>>(emptyList())
    val photos: StateFlow<List<DriveFile>> = _photos.asStateFlow()

    private val _askDelete = MutableStateFlow(false)
    val askDelete: StateFlow<Boolean> = _askDelete.asStateFlow()

    fun startScan() = scanner.requestScan()

    fun openPerson(id: String) {
        _selectedId.value = id
        viewModelScope.launch { _photos.value = peopleRepository.personPhotos(id) }
    }

    fun closePerson() {
        _selectedId.value = null
        _photos.value = emptyList()
    }

    fun requestDelete() {
        if (_photos.value.isNotEmpty()) _askDelete.value = true
    }

    fun dismissDelete() {
        _askDelete.value = false
    }

    /** Every photo of that person goes through the normal delete rules, then the group is pruned. */
    fun deletePhotos(scope: DeleteScope) {
        val personId = _selectedId.value ?: return
        _askDelete.value = false
        viewModelScope.launch {
            val ids = _photos.value.map { it.id }
            fileRepository.deleteFiles(ids, scope)
            peopleRepository.pruneEmptyPeople()
            _photos.value = peopleRepository.personPhotos(personId)
            if (_photos.value.isEmpty()) _selectedId.value = null
        }
    }

    fun useBestCover() {
        val personId = _selectedId.value ?: return
        viewModelScope.launch { peopleRepository.useBestCover(personId) }
    }
}
