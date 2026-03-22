package dev.sharely.app.interfaces

import dev.sharely.app.model.Item

interface ItemCallback {
    fun itemClicked(item: Item, position: Int)
    fun requestClicked(item: Item, position: Int)
}
