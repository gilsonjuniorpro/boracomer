package com.boracomer.core.order.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class OrderStatusTransitionsTest {

    @Test
    fun nextRestaurantStatus_followsKitchenPath() {
        assertThat(OrderStatusTransitions.nextRestaurantStatus(OrderStatus.PLACED))
            .isEqualTo(OrderStatus.ACCEPTED)
        assertThat(OrderStatusTransitions.nextRestaurantStatus(OrderStatus.ACCEPTED))
            .isEqualTo(OrderStatus.PREPARING)
        assertThat(OrderStatusTransitions.nextRestaurantStatus(OrderStatus.PREPARING))
            .isEqualTo(OrderStatus.READY_FOR_PICKUP)
        assertThat(OrderStatusTransitions.nextRestaurantStatus(OrderStatus.READY_FOR_PICKUP))
            .isNull()
    }

    @Test
    fun canTransition_allowsCancelAndCourierHandoff() {
        assertThat(OrderStatusTransitions.canTransition(OrderStatus.PLACED, OrderStatus.CANCELLED)).isTrue()
        assertThat(
            OrderStatusTransitions.canTransition(OrderStatus.READY_FOR_PICKUP, OrderStatus.OUT_FOR_DELIVERY),
        ).isTrue()
        assertThat(
            OrderStatusTransitions.canTransition(OrderStatus.PLACED, OrderStatus.DELIVERED),
        ).isFalse()
    }
}
