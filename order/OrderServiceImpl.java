
package com.shopsphere.shopsphere.order;

import com.shopsphere.shopsphere.address.Address;
import com.shopsphere.shopsphere.address.AddressRepository;
import com.shopsphere.shopsphere.cart.Cart;
import com.shopsphere.shopsphere.cart.CartItem;
import com.shopsphere.shopsphere.cart.CartItemRepository;
import com.shopsphere.shopsphere.cart.CartRepository;
import com.shopsphere.shopsphere.coupon.CouponService;
import com.shopsphere.shopsphere.dto.ApplyCouponRequestDTO;
import com.shopsphere.shopsphere.dto.ApplyCouponResponseDTO;
import com.shopsphere.shopsphere.dto.OrderItemResponseDTO;
import com.shopsphere.shopsphere.dto.OrderRequestDTO;
import com.shopsphere.shopsphere.dto.OrderResponseDTO;
import com.shopsphere.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.shopsphere.model.Product;
import com.shopsphere.shopsphere.repository.ProductRepository;
import com.shopsphere.shopsphere.user.User;
import com.shopsphere.shopsphere.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final CouponService couponService;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            AddressRepository addressRepository,
            UserRepository userRepository,
            CouponService couponService) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.couponService = couponService;
    }

    @Override
    @Transactional
    public OrderResponseDTO placeOrder(
            OrderRequestDTO orderRequestDTO,
            Integer userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Address address = addressRepository
                .findByIdAndUserId(orderRequestDTO.getAddressId(), userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Address not found"));

        Cart cart = cartRepository.findByUser_Id(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        List<CartItem> cartItems =
                cartItemRepository.findByCartId(cart.getId());

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot place order with an empty cart");
        }

        Order order = new Order();

        order.setUser(user);
        order.setShippingAddress(String.join(",",
                address.getAddressLine(),
                address.getCity(),
                address.getState(),
                address.getCountry(),
                address.getPincode()));

        order.setOrderStatus(OrderStatus.PENDING);

        LocalDateTime now = LocalDateTime.now();

        order.setOrderDate(now);
        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        BigDecimal subtotalAmount = BigDecimal.ZERO;

        // Calculate cart subtotal and prepare order items
        for (CartItem cartItem : cartItems) {

            Product product = productRepository
                    .findById(cartItem.getProduct().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Product not found"));

            Integer quantity = cartItem.getQuantity();

            if (quantity == null || quantity <= 0) {
                throw new IllegalArgumentException(
                        "Invalid product quantity");
            }

            if (product.getStockQuantity() < quantity) {
                throw new IllegalArgumentException(
                        "Insufficient stock for product: "
                                + product.getName());
            }

            BigDecimal price = product.getPrice();

            BigDecimal subTotal = price.multiply(
                    BigDecimal.valueOf(quantity));

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setPrice(price);
            orderItem.setSubTotal(subTotal);

            order.getOrderItems().add(orderItem);

            subtotalAmount = subtotalAmount.add(subTotal);
        }

        // Calculate coupon discount
        BigDecimal discountAmount = BigDecimal.ZERO;
        String couponCode = orderRequestDTO.getCouponCode();

        if (couponCode != null && !couponCode.isBlank()) {

            ApplyCouponRequestDTO couponRequest =
                    new ApplyCouponRequestDTO();

            couponRequest.setCouponCode(couponCode);
            couponRequest.setOrderAmount(subtotalAmount);

            ApplyCouponResponseDTO couponResponse =
                    couponService.applyCoupon(couponRequest);

            discountAmount = couponResponse.getDiscountAmount();

            // Redeem coupon within the order transaction
            couponService.redeemCoupon(couponCode);

            order.setCouponCode(couponCode);
        }

        BigDecimal finalAmount =
                subtotalAmount.subtract(discountAmount);

        order.setSubtotalAmount(subtotalAmount);
        order.setDiscountAmount(discountAmount);
        order.setTotalAmount(finalAmount);

        // Deduct product stock
        for (CartItem cartItem : cartItems) {

            Product product = productRepository
                    .findById(cartItem.getProduct().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Product not found"));

            product.setStockQuantity(
                    product.getStockQuantity()
                            - cartItem.getQuantity());

            productRepository.save(product);
        }

        // Save order and its items
        Order savedOrder = orderRepository.save(order);

        // Delete only this customer's cart items
        cartItemRepository.deleteAll(cartItems);

        return mapToOrderResponseDTO(savedOrder);
    }

    @Override
    public List<OrderResponseDTO> getAllOrders(Integer userId) {

        List<Order> orders = orderRepository.findByUser_Id(userId);

        return orders.stream()
                .map(this::mapToOrderResponseDTO)
                .toList();
    }

    @Override
    public OrderResponseDTO getOrderById(
            Integer orderId,
            Integer userId) {

        Order order = orderRepository
                .findByIdAndUser_Id(orderId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        return mapToOrderResponseDTO(order);
    }

    @Override
    @Transactional
    public OrderResponseDTO cancelOrder(
            Integer orderId,
            Integer userId) {

        Order order = orderRepository
                .findByIdAndUser_Id(orderId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        if (order.getOrderStatus() != OrderStatus.PENDING &&
                order.getOrderStatus() != OrderStatus.CONFIRMED) {

            throw new IllegalStateException(
                    "Order cannot be cancelled");
        }

        // Restore product stock
        for (OrderItem item : order.getOrderItems()) {

            Product product = item.getProduct();

            product.setStockQuantity(
                    product.getStockQuantity()
                            + item.getQuantity());

            productRepository.save(product);
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);

        return mapToOrderResponseDTO(savedOrder);
    }

    private OrderResponseDTO mapToOrderResponseDTO(Order order) {

        OrderResponseDTO response = new OrderResponseDTO();

        response.setOrderId(order.getId());
        response.setTotalAmount(order.getTotalAmount());
        response.setOrderStatus(order.getOrderStatus());
        response.setOrderDate(order.getOrderDate());
        response.setShippingAddress(order.getShippingAddress());

        List<OrderItemResponseDTO> responseItems =
                order.getOrderItems().stream()
                        .map(item -> {

                            OrderItemResponseDTO itemDTO =
                                    new OrderItemResponseDTO();

                            itemDTO.setProductId(
                                    item.getProduct().getId());

                            itemDTO.setProductName(
                                    item.getProduct().getName());

                            itemDTO.setQuantity(item.getQuantity());
                            itemDTO.setPrice(item.getPrice());
                            itemDTO.setSubTotal(item.getSubTotal());

                            return itemDTO;
                        })
                        .toList();

        response.setOrderItemsList(responseItems);

        return response;
    }
}
