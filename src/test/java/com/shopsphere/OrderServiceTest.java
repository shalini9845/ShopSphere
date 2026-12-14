package com.shopsphere;

import com.shopsphere.service.OrderService;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.OrderItemRepository;
import com.shopsphere.repository.CartRepository;
import com.shopsphere.repository.UserRepository;
import com.shopsphere.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import com.shopsphere.entity.User;
import com.shopsphere.entity.Product;
import com.shopsphere.entity.CartItem;
import com.shopsphere.entity.Order;
import com.shopsphere.entity.OrderItem;
import com.shopsphere.dto.OrderResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void testPlaceOrder() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Product product = new Product();
        product.setId(1L);
        product.setName("Samsung Mobile");
        product.setPrice(new BigDecimal("20000"));
        product.setStock(10);

        CartItem cartItem = new CartItem();
        cartItem.setProduct(product);
        cartItem.setQuantity(2);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(cartRepository.findByUserId(1L))
                .thenReturn(List.of(cartItem));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order order = invocation.getArgument(0);
                    order.setId(101L);
                    return order;
                });

        OrderResponse response = orderService.placeOrder("test@example.com");

        assertNotNull(response);
        assertEquals(101L, response.getOrderId());
        assertEquals(new BigDecimal("40000"), response.getTotalAmount());
        assertEquals("PLACED", response.getOrderStatus());
        assertEquals(8, product.getStock());
        assertEquals(1, response.getItems().size());

        verify(productRepository, times(1)).save(product);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(cartRepository, times(1)).deleteByUserId(1L);
    }

    @Test
    void testPlaceOrderWithEmptyCart() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(cartRepository.findByUserId(1L))
                .thenReturn(List.of());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.placeOrder("test@example.com"));

        assertEquals(400, exception.getStatusCode().value());

        verify(orderRepository, never()).save(any(Order.class));
        verify(cartRepository, never()).deleteByUserId(1L);
    }

    @Test
    void testPlaceOrderUserNotFound() {

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.placeOrder("unknown@example.com"));

        assertEquals(404, exception.getStatusCode().value());

        verify(cartRepository, never()).findByUserId(anyLong());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testPlaceOrderInsufficientStock() {

        User user = new User();
        user.setId(1L);

        Product product = new Product();
        product.setId(1L);
        product.setName("Samsung Mobile");
        product.setPrice(new BigDecimal("20000"));
        product.setStock(1);

        CartItem cartItem = new CartItem();
        cartItem.setProduct(product);
        cartItem.setQuantity(2);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(cartRepository.findByUserId(1L))
                .thenReturn(List.of(cartItem));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.placeOrder("test@example.com"));

        assertEquals(409, exception.getStatusCode().value());

        verify(orderRepository, never()).save(any(Order.class));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testGetMyOrders() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Product product = new Product();
        product.setId(1L);
        product.setName("Samsung Mobile");

        Order order = new Order();
        order.setId(101L);
        order.setUser(user);
        order.setTotalAmount(new BigDecimal("40000"));
        order.setOrderStatus("PLACED");

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(2);
        orderItem.setPrice(new BigDecimal("20000"));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByUserId(1L))
                .thenReturn(List.of(order));

        when(orderItemRepository.findByOrderId(101L))
                .thenReturn(List.of(orderItem));

        List<OrderResponse> responses = orderService.getMyOrders("test@example.com");

        assertNotNull(responses);
        assertEquals(1, responses.size());

        assertEquals(101L, responses.get(0).getOrderId());
        assertEquals(new BigDecimal("40000"),
                responses.get(0).getTotalAmount());
        assertEquals("PLACED", responses.get(0).getOrderStatus());

        assertEquals(1, responses.get(0).getItems().size());
        assertEquals("Samsung Mobile",
                responses.get(0).getItems().get(0).getProductName());
        assertEquals(2,
                responses.get(0).getItems().get(0).getQuantity());
        assertEquals(new BigDecimal("40000"),
                responses.get(0).getItems().get(0).getSubtotal());

        verify(orderRepository, times(1)).findByUserId(1L);
        verify(orderItemRepository, times(1)).findByOrderId(101L);
    }

    @Test
    void testGetMyOrdersUserNotFound() {

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.getMyOrders("unknown@example.com"));

        assertEquals(404, exception.getStatusCode().value());

        verify(orderRepository, never()).findByUserId(anyLong());
    }

    @Test
    void testGetOrderById() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Product product = new Product();
        product.setId(1L);
        product.setName("Samsung Mobile");

        Order order = new Order();
        order.setId(101L);
        order.setUser(user);
        order.setTotalAmount(new BigDecimal("40000"));
        order.setOrderStatus("PLACED");

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(2);
        orderItem.setPrice(new BigDecimal("20000"));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(101L, 1L))
                .thenReturn(Optional.of(order));

        when(orderItemRepository.findByOrderId(101L))
                .thenReturn(List.of(orderItem));

        OrderResponse response = orderService.getOrderById("test@example.com", 101L);

        assertNotNull(response);
        assertEquals(101L, response.getOrderId());
        assertEquals(new BigDecimal("40000"), response.getTotalAmount());
        assertEquals("PLACED", response.getOrderStatus());

        assertEquals(1, response.getItems().size());
        assertEquals("Samsung Mobile",
                response.getItems().get(0).getProductName());
        assertEquals(2, response.getItems().get(0).getQuantity());

        verify(orderRepository, times(1))
                .findByIdAndUserId(101L, 1L);
    }

    @Test
    void testGetOrderByIdNotFound() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(999L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.getOrderById("test@example.com", 999L));

        assertEquals(404, exception.getStatusCode().value());

        verify(orderItemRepository, never()).findByOrderId(anyLong());
    }

    @Test
    void testCancelOrder() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Product product = new Product();
        product.setId(1L);
        product.setName("Samsung Mobile");
        product.setStock(8);

        Order order = new Order();
        order.setId(101L);
        order.setUser(user);
        order.setOrderStatus("PLACED");

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(2);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(101L, 1L))
                .thenReturn(Optional.of(order));

        when(orderItemRepository.findByOrderId(101L))
                .thenReturn(List.of(orderItem));

        String result = orderService.cancelOrder("test@example.com", 101L);

        assertEquals("Order cancelled successfully", result);
        assertEquals("CANCELLED", order.getOrderStatus());
        assertEquals(10, product.getStock());

        verify(productRepository, times(1)).save(product);
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    void testCancelAlreadyCancelledOrder() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Order order = new Order();
        order.setId(101L);
        order.setOrderStatus("CANCELLED");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(101L, 1L))
                .thenReturn(Optional.of(order));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.cancelOrder("test@example.com", 101L));

        assertEquals(400, exception.getStatusCode().value());

        verify(orderItemRepository, never()).findByOrderId(anyLong());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCancelOrderNotFound() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(999L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.cancelOrder("test@example.com", 999L));

        assertEquals(404, exception.getStatusCode().value());

        verify(orderItemRepository, never()).findByOrderId(anyLong());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testGetAllOrders() {

        User user = new User();
        user.setId(1L);

        Product product = new Product();
        product.setId(1L);
        product.setName("Samsung Mobile");

        Order order = new Order();
        order.setId(101L);
        order.setUser(user);
        order.setTotalAmount(new BigDecimal("40000"));
        order.setOrderStatus("PLACED");

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(2);
        orderItem.setPrice(new BigDecimal("20000"));

        when(orderRepository.findAll())
                .thenReturn(List.of(order));

        when(orderItemRepository.findByOrderId(101L))
                .thenReturn(List.of(orderItem));

        List<OrderResponse> responses = orderService.getAllOrders();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(101L, responses.get(0).getOrderId());
        assertEquals(new BigDecimal("40000"),
                responses.get(0).getTotalAmount());
        assertEquals("PLACED", responses.get(0).getOrderStatus());

        assertEquals(1, responses.get(0).getItems().size());
        assertEquals("Samsung Mobile",
                responses.get(0).getItems().get(0).getProductName());

        verify(orderRepository, times(1)).findAll();
        verify(orderItemRepository, times(1)).findByOrderId(101L);
    }

}
