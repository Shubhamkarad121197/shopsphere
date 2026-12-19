package com.shopsphere.shopsphere.payment;

import com.shopsphere.shopsphere.dto.PaymentRequestDTO;
import com.shopsphere.shopsphere.dto.PaymentResponseDTO;
import com.shopsphere.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.shopsphere.order.Order;
import com.shopsphere.shopsphere.order.OrderRepository;
import com.shopsphere.shopsphere.order.OrderStatus;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;


    public PaymentServiceImpl(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;

    }


    @Override
    @Transactional
    public PaymentResponseDTO initiatePayment(PaymentRequestDTO requestDTO, Integer userId) {
        Order order = orderRepository.findByIdAndUser_Id(requestDTO.getOrderId(), userId).orElseThrow(() -> new ResourceNotFoundException("Order Not Found"));
        Optional<Payment> existingPayment = paymentRepository.findByOrder_Id(order.getId());
        if (existingPayment.isPresent()) {
            throw new IllegalStateException("Payment Already Initiated");

        }
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(requestDTO.getPaymentMethod());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setTransactionId(UUID.randomUUID().toString());
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUpdatedAt(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        PaymentResponseDTO responseDTO = new PaymentResponseDTO();
        responseDTO.setPaymentId(savedPayment.getId());
        responseDTO.setOrderId(order.getId());
        responseDTO.setAmount(savedPayment.getAmount());
        responseDTO.setPaymentMethod(savedPayment.getPaymentMethod());
        responseDTO.setPaymentStatus(savedPayment.getPaymentStatus());
        responseDTO.setTransactionId(savedPayment.getTransactionId());
        responseDTO.setCreatedAt(savedPayment.getCreatedAt());

        return responseDTO;

    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponseDTO getPaymentByOrderId(Integer orderId, Integer userId) {

        Order order = orderRepository.findByIdAndUser_Id(orderId, userId).orElseThrow(() -> new ResourceNotFoundException("Order not Found"));
        Payment payment = paymentRepository.findByOrder_Id(order.getId()).orElseThrow(() -> new ResourceNotFoundException("Payment is not found"));

        PaymentResponseDTO responseDTO = new PaymentResponseDTO();
        responseDTO.setPaymentId(payment.getId());
        responseDTO.setOrderId(order.getId());
        responseDTO.setAmount(payment.getAmount());
        responseDTO.setPaymentMethod(payment.getPaymentMethod());
        responseDTO.setPaymentStatus(payment.getPaymentStatus());
        responseDTO.setTransactionId(payment.getTransactionId());
        responseDTO.setCreatedAt(payment.getCreatedAt());
        return responseDTO;
    }

    @Override
    @Transactional
    public PaymentResponseDTO proceedPayment(
            Integer paymentId,
            Integer userId,
            PaymentResult paymentResult) {


        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));


        Order order = payment.getOrder();

        if (!order.getUser().getId().equals(userId)) {
            throw new IllegalStateException(
                    "You are not authorized to process this payment");
        }

        if (paymentResult == null) {
            throw new IllegalArgumentException(
                    "Payment result cannot be null");
        }


        if (payment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new IllegalStateException(
                    "Payment is already processed");
        }


        if (paymentResult == PaymentResult.SUCCESS) {

            payment.setPaymentStatus(PaymentStatus.SUCCESS);
            order.setOrderStatus(OrderStatus.CONFIRMED);

        } else if (paymentResult == PaymentResult.FAILED) {

            payment.setPaymentStatus(PaymentStatus.FAILED);
            order.setOrderStatus(OrderStatus.PENDING);
        }

        // 6. Update timestamp
        payment.setUpdatedAt(LocalDateTime.now());

        // 7. Save payment
        Payment savedPayment = paymentRepository.save(payment);

        // 8. Prepare response DTO
        PaymentResponseDTO responseDTO = new PaymentResponseDTO();

        responseDTO.setPaymentId(savedPayment.getId());
        responseDTO.setOrderId(order.getId());
        responseDTO.setAmount(savedPayment.getAmount());
        responseDTO.setPaymentMethod(savedPayment.getPaymentMethod());
        responseDTO.setPaymentStatus(savedPayment.getPaymentStatus());
        responseDTO.setTransactionId(savedPayment.getTransactionId());
        responseDTO.setCreatedAt(savedPayment.getCreatedAt());

        return responseDTO;
    }
}