package com.example.levelback.LevelBack.assemblers;

import com.example.levelback.LevelBack.controller.CategoriaController;
import com.example.levelback.LevelBack.model.Categoria;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class CategoriaModelAssembler implements RepresentationModelAssembler<Categoria, EntityModel<Categoria>> {
    
    @SuppressWarnings("null")
    @Override
    public EntityModel<Categoria> toModel(Categoria categoria) {
        return EntityModel.of(categoria,
                linkTo(methodOn(CategoriaController.class).getCategoriaById(categoria.getId().longValue())).withSelfRel(),
                linkTo(methodOn(CategoriaController.class).getAllCategorias()).withRel("categorias"),
                linkTo(methodOn(CategoriaController.class).updateCategoria(categoria.getId().longValue(), categoria)).withRel("actualizar"),
                linkTo(methodOn(CategoriaController.class).patchCategoria(categoria.getId().longValue(), categoria)).withRel("actualizar-parcial"),
                linkTo(methodOn(CategoriaController.class).deleteCategoria(categoria.getId().longValue())).withRel("eliminar"),
                linkTo(methodOn(CategoriaController.class).getCategoriasByNombre(categoria.getNombre())).withRel("buscar-por-nombre")
        );
    }
}
