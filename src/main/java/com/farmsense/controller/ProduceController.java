package com.farmsense.controller;

import com.farmsense.dto.ProduceRequest;
import com.farmsense.model.ProduceItem;
import com.farmsense.service.ProduceService;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/produce")
public class ProduceController {

    private final ProduceService produceService;

    public ProduceController(ProduceService produceService) {
        this.produceService = produceService;
    }

    @GetMapping
    public ResponseEntity<?> list(Authentication authentication) {
        String uid = getUid(authentication);
        List<ProduceItem> items = produceService.getByUser(uid);
        return ResponseEntity.ok(Map.of("produce", items));
    }

    /** POST /produce — uses ProduceRequest DTO instead of raw Map */
    @PostMapping
    public ResponseEntity<?> add(@RequestBody ProduceRequest request,
                                  Authentication authentication) {
        String uid = getUid(authentication);

        if (request.getName() == null || request.getQuantity() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "name and quantity are required"));
        }
        if (request.getQuantity() < 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "quantity must be a non-negative number"));
        }

        ProduceItem item = produceService.add(uid, request.getName(), request.getQuantity());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("item", item));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id, Authentication authentication) {
        String uid = getUid(authentication);
        boolean deleted = produceService.delete(id, uid);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Listing not found"));
        }
        return ResponseEntity.ok(Map.of("message", "Deleted"));
    }

    private String getUid(Authentication auth) {
        Claims claims = (Claims) auth.getPrincipal();
        return claims.get("uid", String.class);
    }
}
