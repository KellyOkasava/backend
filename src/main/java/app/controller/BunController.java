package app.controller;

import app.dto.BunRequest;
import app.model.Bun;
import app.service.BakeryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/buns")
public class BunController {

    private final BakeryService service;

    public BunController(BakeryService service) {
        this.service = service;
    }

    @GetMapping
    public Object getBuns(@RequestParam(required = false) Integer id) {
        if (id == null) {
            return service.getAllBunsInfo();
        }
        return service.getBunById(id);
    }

    @GetMapping("/{id}")
    public Bun getBunById(@PathVariable int id) {
        return service.getBunById(id);
    }

    @PostMapping
    public ResponseEntity<Bun> createBun(
            @RequestHeader(value = "X-Admin-Token", required = false) String adminToken,
            @Valid @RequestBody BunRequest request) {
        service.checkAdminAccess(adminToken);
        Bun created = service.createBun(request.getPrice(), request.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Bun updateBun(
            @PathVariable int id,
            @RequestHeader(value = "X-Admin-Token", required = false) String adminToken,
            @Valid @RequestBody BunRequest request) {
        service.checkAdminAccess(adminToken);
        return service.updateBun(id, request.getPrice(), request.getName());
    }

    @PutMapping
    public Bun updateBunByQuery(
            @RequestParam(required = false) Integer id,
            @RequestHeader(value = "X-Admin-Token", required = false) String adminToken,
            @Valid @RequestBody BunRequest request) {
        if (id == null) {
            throw new IllegalArgumentException("Укажите ID булочки в пути (/buns/{id})");
        }
        service.checkAdminAccess(adminToken);
        return service.updateBun(id, request.getPrice(), request.getName());
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteBun(
            @PathVariable int id,
            @RequestHeader(value = "X-Admin-Token", required = false) String adminToken) {
        service.checkAdminAccess(adminToken);
        service.deleteBun(id);
        return service.getAllBunsInfo();
    }

    @DeleteMapping
    public Map<String, Object> deleteBunByQuery(
            @RequestParam(required = false) Integer id,
            @RequestHeader(value = "X-Admin-Token", required = false) String adminToken) {
        if (id == null) {
            throw new IllegalArgumentException("Укажите ID булочки в пути (/buns/{id})");
        }
        service.checkAdminAccess(adminToken);
        service.deleteBun(id);
        return service.getAllBunsInfo();
    }
}