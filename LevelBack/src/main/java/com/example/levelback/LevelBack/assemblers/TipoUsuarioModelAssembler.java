package com.example.levelback.LevelBack.assemblers;

import com.example.levelback.LevelBack.controller.TipoUsuarioController;
import com.example.levelback.LevelBack.model.TipoUsuario;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class TipoUsuarioModelAssembler implements RepresentationModelAssembler<TipoUsuario, EntityModel<TipoUsuario>> {
    
    @SuppressWarnings("null")
    @Override
    public EntityModel<TipoUsuario> toModel(TipoUsuario tipoUsuario) {
        return EntityModel.of(tipoUsuario,
                linkTo(methodOn(TipoUsuarioController.class).getTipoUsuarioById(tipoUsuario.getId().longValue())).withSelfRel(),
                linkTo(methodOn(TipoUsuarioController.class).getAllTipoUsuarios()).withRel("tipousuarios"),
                linkTo(methodOn(TipoUsuarioController.class).updateTipoUsuario(tipoUsuario.getId().longValue(), tipoUsuario)).withRel("actualizar"),
                linkTo(methodOn(TipoUsuarioController.class).patchTipoUsuario(tipoUsuario.getId().longValue(), tipoUsuario)).withRel("actualizar-parcial"),
                linkTo(methodOn(TipoUsuarioController.class).deleteTipoUsuario(tipoUsuario.getId().longValue())).withRel("eliminar"),
                linkTo(methodOn(TipoUsuarioController.class).getByNombre(tipoUsuario.getNombre())).withRel("buscar-por-nombre")
        );
    }
}
