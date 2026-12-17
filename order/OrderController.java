
package com.shopsphere.shopsphere.order;

import com.shopsphere.shopsphere.dto.OrderRequestDTO;
import com.shopsphere.shopsphere.dto.OrderResponseDTO;
import com.shopsphere.shopsphere.user.User;
import com.shopsphere.shopsphere.user.UserRepository;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    // Constructor injection
    public OrderController(
            OrderService orderService,
            UserRepository userRepository) {
        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    // Get logged-in user ID
    private Integer getLoggedInUserId(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User Not Found"));

        return user.getId();
    }

    // 1. Place Order
    @PostMapping
    public ResponseEntity<OrderResponseDTO> placeOrder(
            @Valid @RequestBody OrderRequestDTO orderRequestDTO,
            Authentication authentication) {

        Integer userId = getLoggedInUserId(authentication);

        OrderResponseDTO response =
                orderService.placeOrder(orderRequestDTO, userId);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 2. Get All Orders
    @GetMapping
    public ResponseEntity<List<OrderResponseDTO>> getAllOrders(
            Authentication authentication) {

        Integer userId = getLoggedInUserId(authentication);

        List<OrderResponseDTO> orders =
                orderService.getAllOrders(userId);

        return ResponseEntity.ok(orders);
    }

    // 3. Get Order By ID
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDTO> getOrderById(
            @PathVariable Integer orderId,
            Authentication authentication) {

        Integer userId = getLoggedInUserId(authentication);

        OrderResponseDTO response =
                orderService.getOrderById(orderId, userId);

        return ResponseEntity.ok(response);
    }

    // 4. Cancel Order
    @PatchMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponseDTO> cancelOrder(
            @PathVariable Integer orderId,
            Authentication authentication) {

        Integer userId = getLoggedInUserId(authentication);

        OrderResponseDTO response =
                orderService.cancelOrder(orderId, userId);

        return ResponseEntity.ok(response);
    }
}
