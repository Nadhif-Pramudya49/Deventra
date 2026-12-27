package com.deventra.feature.participant.tickets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deventra.data.local.OfflineTicketRepository
import com.deventra.data.model.DigitalTicket
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Keadaan layar Tiket Tersimpan. */
data class TiketOfflineUiState(
    val tickets: List<DigitalTicket> = emptyList(),
    val isLoading: Boolean = true
) {
    /** Nama pemilik tiket (akun terakhir yang login di HP ini). */
    val ownerName: String? get() = tickets.firstOrNull()?.participantName
}

/**
 * ViewModel layar Tiket Tersimpan: membaca tiket dari database Room lewat [OfflineTicketRepository].
 * Sumber datanya bisa diganti (parameter [source]) agar mudah diuji.
 */
class TiketOfflineViewModel(
    source: Flow<List<DigitalTicket>> = OfflineTicketRepository.tickets
) : ViewModel() {

    val uiState: StateFlow<TiketOfflineUiState> = source
        .map { tickets -> TiketOfflineUiState(tickets = tickets, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TiketOfflineUiState())
}
