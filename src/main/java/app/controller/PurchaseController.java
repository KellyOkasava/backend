package app.controller;

import app.dto.PurchaseRequest;
import app.dto.PurchaseResponse;
import app.service.BakeryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/buy")
public class PurchaseController {

    private final BakeryService service;

    public PurchaseController(BakeryService service) {
        this.service = service;
    }

    @PostMapping
    public PurchaseResponse buyBuns(@Valid @RequestBody PurchaseRequest request) {
        return service.buyBuns(request.getBuyerId(), request.getBunId(), request.getQuantity());
    }
}
