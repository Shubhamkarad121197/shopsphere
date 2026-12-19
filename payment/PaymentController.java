package com.shopsphere.shopsphere.payment;

import com.shopsphere.shopsphere.dto.PaymentRequestDTO;
import com.shopsphere.shopsphere.dto.PaymentResponseDTO;
import com.shopsphere.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.shopsphere.user.User;
import com.shopsphere.shopsphere.user.UserRepository;
import com.shopsphere.shopsphere.user.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService paymentService;

    private final UserRepository userRepository;

    public PaymentController(PaymentService paymentService,UserRepository userRepository){
        this.paymentService=paymentService;

        this.userRepository=userRepository;
    }

    private Integer isLoginUser(Authentication authentication){
        String email=authentication.getName();
        User user=userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User not found"));

        return user.getId();
    }
    @PostMapping("/")
    public PaymentResponseDTO initiatePayment(@Valid @RequestBody PaymentRequestDTO requestDTO,Authentication authentication){

    Integer userId=isLoginUser(authentication);
    return paymentService.initiatePayment(requestDTO,userId);

    }

    @GetMapping("/order/{orderId}")
    public PaymentResponseDTO getPaymentByOrderId(@PathVariable Integer orderId,Authentication authentication){
        Integer userId=isLoginUser(authentication);
        return paymentService.getPaymentByOrderId(orderId,userId);
    }

    @PatchMapping("/{paymentId}/process")
    public PaymentResponseDTO proceedPayment(@PathVariable Integer paymentId,@RequestParam PaymentResult paymentResult, Authentication authentication){
        Integer userId=isLoginUser(authentication);
        return paymentService.proceedPayment(paymentId,userId,paymentResult);
    }

}
