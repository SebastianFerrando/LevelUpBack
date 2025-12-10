package com.example.levelback.LevelBack.controller;

import com.example.levelback.LevelBack.model.Boleta;
import com.example.levelback.LevelBack.repository.BoletaRepository;
import com.example.levelback.LevelBack.service.BoletaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v2/boletas")
public class BoletaController {
    
    @Autowired
    private BoletaService boletaService;

    @Autowired
    private BoletaRepository boletaRepository;

    // Endpoint para COMPRAR (Recibe el carrito desde el frontend)
    @PostMapping("/comprar")
    public ResponseEntity<?> realizarCompra(@RequestBody List<Map<String, Object>> carrito) {
        try {
            // Obtenemos el correo del token JWT automáticamente
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String correo = auth.getName();

            Boleta nuevaBoleta = boletaService.generarCompra(correo, carrito);
            return ResponseEntity.ok(Map.of("mensaje", "Compra exitosa", "idBoleta", nuevaBoleta.getId()));
            
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Ver mis compras (Cliente)
    @GetMapping("/mis-compras")
    public ResponseEntity<List<Boleta>> misCompras() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return ResponseEntity.ok(boletaService.obtenerBoletasPorUsuario(auth.getName()));
    }
    
    // Ver todas (Admin)
    @GetMapping("/todas")
    public ResponseEntity<List<Boleta>> todasLasCompras() {
        return ResponseEntity.ok(boletaService.obtenerTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerBoletaPorId(@PathVariable Long id) {
        return boletaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
