package dev.sharely.app.interfaces

import dev.sharely.app.model.Item

interface MyItemCallback {
    fun editClicked(item: Item, position: Int)
    fun deleteClicked(item: Item, position: Int)
}
