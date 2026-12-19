package com.shopsphere.shopsphere.payment;

import com.shopsphere.shopsphere.dto.PaymentRequestDTO;
import com.shopsphere.shopsphere.dto.PaymentResponseDTO;


public interface PaymentService {

    PaymentResponseDTO initiatePayment(PaymentRequestDTO requestDTO, Integer userId);

    PaymentResponseDTO getPaymentByOrderId(Integer orderId, Integer userId);

    PaymentResponseDTO proceedPayment(Integer paymentId,Integer userId, PaymentResult paymentResult);
}
