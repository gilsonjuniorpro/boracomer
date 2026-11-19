package com.boracomer.core.cart.data

import com.boracomer.core.cart.domain.Cart

interface CartSnapshotStore {
    suspend fun read(): Cart?

    suspend fun write(cart: Cart)
}

object NoOpCartSnapshotStore : CartSnapshotStore {
    override suspend fun read(): Cart? = null

    override suspend fun write(cart: Cart) = Unit
}
