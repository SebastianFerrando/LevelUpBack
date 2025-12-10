package com.example.levelback.LevelBack.assemblers;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import com.example.levelback.LevelBack.controller.ProductoController;
import com.example.levelback.LevelBack.model.Producto;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

@Component
public class ProductoModelAssembler implements RepresentationModelAssembler<Producto, EntityModel<Producto>>{
    
    @SuppressWarnings("null")
    @Override
    public EntityModel<Producto> toModel(Producto producto) {
        return EntityModel.of(producto,
                linkTo(methodOn(ProductoController.class).getProductoById(producto.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).getAllProductos()).withRel("productos"),
                linkTo(methodOn(ProductoController.class).updateProducto(producto.getId(), producto)).withRel("actualizar"),
                linkTo(methodOn(ProductoController.class).patchProducto(producto.getId(), producto)).withRel("actualizar-parcial"),
                linkTo(methodOn(ProductoController.class).deleteProducto(producto.getId())).withRel("eliminar"),
                linkTo(methodOn(ProductoController.class).getProductosByNombre(producto.getNombre())).withRel("buscar-por-nombre"),
                linkTo(methodOn(ProductoController.class).getProductosByUsuarioId(producto.getUsuario() != null ? producto.getUsuario().getId().intValue() : null)).withRel("buscar-por-usuario")
        );
    }
}
