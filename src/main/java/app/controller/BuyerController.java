package app.controller;

import app.dto.BuyerCreateRequest;
import app.dto.BuyerUpdateRequest;
import app.dto.BuyerWithOrdersResponse;
import app.model.Buyer;
import app.model.BuyerStatus;
import app.service.BakeryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/buyers")
public class BuyerController {

    private final BakeryService service;

    public BuyerController(BakeryService service) {
        this.service = service;
    }

    @GetMapping
    public Object getBuyers(
            @RequestParam(required = false) Integer id,
            @RequestParam(required = false) BuyerStatus status) {
        if (id != null) {
            return service.getBuyerById(id);
        }
        if (status != null) {
            return service.getBuyersByStatus(status);
        }
        return service.getAllBuyers();
    }

    @GetMapping("/with-orders")
    public List<BuyerWithOrdersResponse> getBuyersWithOrders() {
        return service.getAllBuyersWithOrders();
    }

    @GetMapping("/{id}")
    public Buyer getBuyerById(@PathVariable int id) {
        return service.getBuyerById(id);
    }

    @GetMapping("/{id}/orders")
    public BuyerWithOrdersResponse getBuyerWithOrdersById(@PathVariable int id) {
        return service.getBuyerWithOrdersById(id);
    }

    @PostMapping
    public ResponseEntity<Buyer> createBuyer(
            @RequestHeader(value = "X-Admin-Token", required = false) String adminToken,
            @Valid @RequestBody BuyerCreateRequest request) {
        Buyer created = service.createBuyer(request.getStatus(), request.getWallet(), adminToken);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Buyer updateBuyer(
            @PathVariable int id,
            @RequestHeader(value = "X-Admin-Token", required = false) String adminToken,
            @Valid @RequestBody BuyerUpdateRequest request) {
        return service.updateBuyer(id, request.getStatus(), request.getWallet(), adminToken);
    }

    @PutMapping
    public Buyer updateBuyerByQuery(
            @RequestParam(required = false) Integer id,
            @RequestHeader(value = "X-Admin-Token", required = false) String adminToken,
            @Valid @RequestBody BuyerUpdateRequest request) {
        if (id == null) {
            throw new IllegalArgumentException("Укажите ID покупателя в пути (/buyers/{id})");
        }
        return service.updateBuyer(id, request.getStatus(), request.getWallet(), adminToken);
    }

    @DeleteMapping("/{id}")
    public List<Buyer> deleteBuyer(
            @PathVariable int id,
            @RequestHeader(value = "X-Admin-Token", required = false) String adminToken) {
        service.deleteBuyer(id, adminToken);
        return service.getAllBuyers();
    }

    @DeleteMapping
    public List<Buyer> deleteBuyerByQuery(
            @RequestParam(required = false) Integer id,
            @RequestHeader(value = "X-Admin-Token", required = false) String adminToken) {
        if (id == null) {
            throw new IllegalArgumentException("Укажите ID покупателя в пути (/buyers/{id})");
        }
        service.deleteBuyer(id, adminToken);
        return service.getAllBuyers();
    }
}