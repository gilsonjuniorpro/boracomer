package com.boracomer.androidtest

import com.boracomer.core.catalog.domain.MenuItemId
import com.boracomer.core.catalog.domain.RestaurantId
import com.boracomer.core.money.Money
import com.boracomer.core.order.domain.OrderId
import com.boracomer.core.order.domain.OrderLine
import com.boracomer.core.order.domain.OrderStatus
import com.boracomer.core.order.domain.PlacedOrder
import com.boracomer.core.payment.domain.PaymentMethodId

fun sampleOrderLine(
    name: String = "Bolinho",
    quantity: Int = 1,
) = OrderLine(
    menuItemId = MenuItemId("itm_demo"),
    name = name,
    unitPrice = Money.brl(2_000),
    quantity = quantity,
)

fun samplePlacedOrder(
    id: String = "ord_demo",
    status: OrderStatus = OrderStatus.PLACED,
    restaurantName: String = "Boteco Demo",
    lines: List<OrderLine> = emptyList(),
) = PlacedOrder(
    id = OrderId(id),
    restaurantId = RestaurantId("rst_demo"),
    restaurantName = restaurantName,
    addressShortLine = "Rua Direita, 100 — Centro",
    paymentMethodId = PaymentMethodId("pay_pix_demo"),
    paymentMethodTitle = "PIX",
    total = Money.brl(2_998),
    etaMinutesMin = 25,
    etaMinutesMax = 45,
    placedAtEpochMillis = 1_700_000_004_000L,
    status = status,
    lines = lines,
)
