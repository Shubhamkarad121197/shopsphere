package com.shopsphere.shopsphere.dto;

import com.shopsphere.shopsphere.payment.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public class PaymentRequestDTO {
    @NotNull
    private Integer orderId;
    @NotNull
    private PaymentMethod paymentMethod;

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
