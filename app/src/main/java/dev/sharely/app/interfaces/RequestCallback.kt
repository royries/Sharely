package dev.sharely.app.interfaces

import dev.sharely.app.model.BorrowRequest

interface RequestCallback {
    fun requestClicked(request: BorrowRequest, position: Int)
    fun acceptClicked(request: BorrowRequest, position: Int)
    fun declineClicked(request: BorrowRequest, position: Int)
    fun rateClicked(request: BorrowRequest, position: Int)
}
