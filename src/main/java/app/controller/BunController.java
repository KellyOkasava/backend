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
            @RequestParam(required = false) Integer adminId,
            @Valid @RequestBody BunRequest request) {
        service.checkAdminAccess(adminId);
        Bun created = service.createBun(request.getPrice());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Bun updateBun(
            @PathVariable int id,
            @RequestParam(required = false) Integer adminId,
            @Valid @RequestBody BunRequest request) {
        service.checkAdminAccess(adminId);
        return service.updateBunPrice(id, request.getPrice());
    }

    @PutMapping
    public Bun updateBunByQuery(
            @RequestParam(required = false) Integer id,
            @RequestParam(required = false) Integer adminId,
            @Valid @RequestBody BunRequest request) {
        if (id == null) {
            throw new IllegalArgumentException("Укажите ID булочки в пути (/buns/{id})");
        }
        service.checkAdminAccess(adminId);
        return service.updateBunPrice(id, request.getPrice());
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteBun(
            @PathVariable int id,
            @RequestParam(required = false) Integer adminId) {
        service.checkAdminAccess(adminId);
        service.deleteBun(id);
        return service.getAllBunsInfo();
    }

    @DeleteMapping
    public Map<String, Object> deleteBunByQuery(
            @RequestParam(required = false) Integer id,
            @RequestParam(required = false) Integer adminId) {
        if (id == null) {
            throw new IllegalArgumentException("Укажите ID булочки в пути (/buns/{id})");
        }
        service.checkAdminAccess(adminId);
        service.deleteBun(id);
        return service.getAllBunsInfo();
    }
}
