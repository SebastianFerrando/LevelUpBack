package com.example.levelback.LevelBack.model;

import java.math.BigDecimal;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "detalle_boleta")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DetalleBoleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_bol")
    @JsonIgnore // <--- AGREGAR ESTA LÍNEA
    private Boleta boleta;

    @ManyToOne(fetch = FetchType.EAGER) // <--- AGREGAR ESTO
    @JoinColumn(name = "id_prod")
    private Producto producto;
}
