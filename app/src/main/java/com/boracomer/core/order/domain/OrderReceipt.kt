package com.boracomer.core.order.domain

import com.boracomer.core.money.Money

data class OrderReceiptLine(
    val label: String,
    val quantity: Int,
    val lineTotal: Money,
)

data class OrderReceipt(
    val orderId: OrderId,
    val restaurantName: String,
    val paymentMethodTitle: String,
    val addressShortLine: String,
    val lines: List<OrderReceiptLine>,
    val tip: Money,
    val promoCode: String,
    val promoDiscount: Money,
    val total: Money,
    val fulfillment: OrderFulfillment,
) {
    init {
        require(restaurantName.isNotBlank())
        require(paymentMethodTitle.isNotBlank())
        require(lines.isNotEmpty())
    }
}

object OrderReceiptMapper {
    fun from(order: PlacedOrder): OrderReceipt = OrderReceipt(
        orderId = order.id,
        restaurantName = order.restaurantName,
        paymentMethodTitle = order.paymentMethodTitle,
        addressShortLine = order.addressShortLine,
        lines = order.lines.map { line ->
            OrderReceiptLine(
                label = line.name,
                quantity = line.quantity,
                lineTotal = Money(
                    amountMinor = line.unitPrice.amountMinor * line.quantity,
                    currencyCode = line.unitPrice.currencyCode,
                ),
            )
        },
        tip = order.tip,
        promoCode = order.promoCode,
        promoDiscount = order.promoDiscount,
        total = order.total,
        fulfillment = order.fulfillment,
    )
}
