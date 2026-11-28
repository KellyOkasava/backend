package app.controller;

import app.dto.BuyerCreateRequest;
import app.dto.BuyerUpdateRequest;
import app.model.Buyer;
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
    public Object getBuyers(@RequestParam(required = false) Integer id) {
        if (id == null) {
            return service.getAllBuyers();
        }
        return service.getBuyerById(id);
    }

    @GetMapping("/{id}")
    public Buyer getBuyerById(@PathVariable int id) {
        return service.getBuyerById(id);
    }

    @PostMapping
    public ResponseEntity<Buyer> createBuyer(
            @RequestParam(required = false) Integer adminId,
            @Valid @RequestBody BuyerCreateRequest request) {
        Buyer created = service.createBuyer(request.getStatus(), request.getWallet(), adminId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Buyer updateBuyer(
            @PathVariable int id,
            @RequestParam(required = false) Integer adminId,
            @Valid @RequestBody BuyerUpdateRequest request) {
        return service.updateBuyer(id, request.getStatus(), request.getWallet(), adminId);
    }

    @PutMapping
    public Buyer updateBuyerByQuery(
            @RequestParam(required = false) Integer id,
            @RequestParam(required = false) Integer adminId,
            @Valid @RequestBody BuyerUpdateRequest request) {
        if (id == null) {
            throw new IllegalArgumentException("Укажите ID покупателя в пути (/buyers/{id})");
        }
        return service.updateBuyer(id, request.getStatus(), request.getWallet(), adminId);
    }

    @DeleteMapping("/{id}")
    public List<Buyer> deleteBuyer(@PathVariable int id) {
        service.deleteBuyer(id);
        return service.getAllBuyers();
    }

    @DeleteMapping
    public List<Buyer> deleteBuyerByQuery(@RequestParam(required = false) Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("Укажите ID покупателя в пути (/buyers/{id})");
        }
        service.deleteBuyer(id);
        return service.getAllBuyers();
    }
}
