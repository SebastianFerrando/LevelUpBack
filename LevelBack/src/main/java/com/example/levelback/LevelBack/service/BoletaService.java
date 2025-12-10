package com.example.levelback.LevelBack.service;

import com.example.levelback.LevelBack.model.*;
import com.example.levelback.LevelBack.repository.BoletaRepository;
import com.example.levelback.LevelBack.repository.ProductoRepository;
import com.example.levelback.LevelBack.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class BoletaService {
    
    @Autowired private BoletaRepository boletaRepository;
    @Autowired private ProductoRepository productoRepository;
    @Autowired private UsuarioRepository usuarioRepository;

    public Boleta generarCompra(String correoUsuario, List<Map<String, Object>> itemsCarrito) {
        Usuario usuario = usuarioRepository.findByCorreo(correoUsuario);
        if (usuario == null) throw new RuntimeException("Usuario no encontrado");

        Boleta boleta = new Boleta();
        boleta.setUsuario(usuario);
        boleta.setFechaCompra(new java.util.Date());

        List<DetalleBoleta> detalles = new ArrayList<>();
        BigDecimal totalCompra = BigDecimal.ZERO;

        for (Map<String, Object> item : itemsCarrito) {
            Long prodId = Long.valueOf(item.get("id").toString());
            Integer cantidad = Integer.valueOf(item.get("cantidad").toString());

            Producto producto = productoRepository.findById(prodId)
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            // Validar Stock
            if (producto.getStock() < cantidad) {
                throw new RuntimeException("Stock insuficiente para: " + producto.getNombre());
            }

            // Descontar Stock
            producto.setStock(producto.getStock() - cantidad);
            productoRepository.save(producto);

            // Crear Detalle
            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setBoleta(boleta);

            // Sumar al total
            BigDecimal subtotal = producto.getPrecio().multiply(new BigDecimal(cantidad));
            totalCompra = totalCompra.add(subtotal);
            
            detalles.add(detalle);
        }

        boleta.setDetalles(detalles);
        boleta.setTotal(totalCompra);

        return boletaRepository.save(boleta);
    }
    
    public List<Boleta> obtenerBoletasPorUsuario(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo);
        return boletaRepository.findByUsuarioId(usuario.getId());
    }
    
    public List<Boleta> obtenerTodas() {
        return boletaRepository.findAll();
    }
}
