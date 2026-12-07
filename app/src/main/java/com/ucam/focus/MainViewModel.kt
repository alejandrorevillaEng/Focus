package com.ucam.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.focus.data.repository.UsuarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Sabe si hay alguien con la sesión iniciada para decidir si se empieza en Login o en Inicio. */
@HiltViewModel
class MainViewModel @Inject constructor(usuarios: UsuarioRepository) : ViewModel() {

    val sesionIniciada: StateFlow<Boolean> = usuarios.usuarioId
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, usuarios.usuarioId.value != null)
}
