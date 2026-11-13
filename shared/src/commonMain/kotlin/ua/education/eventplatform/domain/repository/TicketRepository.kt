package ua.education.eventplatform.domain.repository

import ua.education.eventplatform.domain.model.Ticket

interface TicketRepository {
    suspend fun getUserTickets(): Result<List<Ticket>>
    suspend fun getTicketById(id: String): Result<Ticket>
    suspend fun validateTicket(qrCode: String): Result<Ticket>
}
