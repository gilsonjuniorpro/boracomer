package com.boracomer.core.order.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class OrderStatusTimelineTest {

    @Test
    fun customerVisibleSteps_followHappyPathOrder() {
        assertThat(OrderStatusTimeline.customerVisibleSteps).containsExactly(
            OrderStatus.PLACED,
            OrderStatus.ACCEPTED,
            OrderStatus.PREPARING,
            OrderStatus.READY_FOR_PICKUP,
            OrderStatus.OUT_FOR_DELIVERY,
            OrderStatus.DELIVERED,
        ).inOrder()
    }

    @Test
    fun indexOf_returnsStepPosition() {
        assertThat(OrderStatusTimeline.indexOf(OrderStatus.PREPARING)).isEqualTo(2)
        assertThat(OrderStatusTimeline.indexOf(OrderStatus.CANCELLED)).isEqualTo(-1)
    }
}
