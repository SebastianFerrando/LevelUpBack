package com.example.levelback.LevelBack.assemblers;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import com.example.levelback.LevelBack.controller.UsuarioController;
import com.example.levelback.LevelBack.model.Usuario;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

@Component
public class UsuarioModelAssembler implements RepresentationModelAssembler<Usuario, EntityModel<Usuario>>{
    @SuppressWarnings("null")
    @Override
    public EntityModel<Usuario> toModel(Usuario usuario) {
        return EntityModel.of(usuario,
                linkTo(methodOn(UsuarioController.class).getUsuarioByCodigo(usuario.getId().longValue())).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).getAllUsuarios()).withRel("usuarios"),
                linkTo(methodOn(UsuarioController.class).updateUsuario(usuario.getId().longValue(), usuario)).withRel("actualizar"),
                linkTo(methodOn(UsuarioController.class).patchUsuario(usuario.getId(), usuario)).withRel("actualizar-parcial"),
                linkTo(methodOn(UsuarioController.class).deleteUsuario(usuario.getId())).withRel("eliminar"),
                linkTo(methodOn(UsuarioController.class).getUsuarioByCorreo(usuario.getCorreo())).withRel("buscar-por-correo"),
                linkTo(methodOn(UsuarioController.class).getUsuariosByNombreAndApellidos(usuario.getNombre(), usuario.getApellidos())).withRel("buscar-por-nombre-y-apellidos"),
                linkTo(methodOn(UsuarioController.class).getUsuarioByNombreAndCorreo(usuario.getNombre(), usuario.getCorreo())).withRel("buscar-por-nombre-y-correo"),
                linkTo(methodOn(UsuarioController.class).getUsuariosPorTipoYCategoria(usuario.getTipoUsuario() != null ? usuario.getTipoUsuario().getNombre() : "tipo","categoria")).withRel("buscar-por-tipo-y-categoria")
        );
    }
}
