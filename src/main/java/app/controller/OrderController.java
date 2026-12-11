package app.controller;

import app.dto.OrderCreateRequest;
import app.dto.OrderResponse;
import app.dto.OrderUpdateRequest;
import app.service.BakeryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final BakeryService service;

    public OrderController(BakeryService service) {
        this.service = service;
    }

    @GetMapping
    public List<OrderResponse> getAllOrders() {
        return service.getAllOrders();
    }

    @GetMapping("/{id}")
    public OrderResponse getOrderById(@PathVariable int id) {
        return service.getOrderById(id);
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderCreateRequest request) {
        OrderResponse created = service.createOrder(
                request.getBuyerId(),
                request.getBunId(),
                request.getComment()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public OrderResponse updateOrder(
            @PathVariable int id,
            @Valid @RequestBody OrderUpdateRequest request) {
        return service.updateOrder(
                id,
                request.getBuyerId(),
                request.getBunId(),
                request.getComment()
        );
    }

    @DeleteMapping("/{id}")
    public List<OrderResponse> deleteOrder(
            @PathVariable int id,
            @RequestHeader(value = "X-Admin-Token", required = false) String adminToken) {
        service.deleteOrder(id, adminToken);
        return service.getAllOrders();
    }
}