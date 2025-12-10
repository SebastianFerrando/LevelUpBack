package com.example.levelback.LevelBack.controller;

import com.example.levelback.LevelBack.assemblers.UsuarioModelAssembler;
import com.example.levelback.LevelBack.model.Usuario;
import com.example.levelback.LevelBack.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;

import org.springframework.security.crypto.password.PasswordEncoder;

@RestController
@RequestMapping("/api/v2/usuarios")
@Tag(name = "Usuarios v2", description = "Operaciones con representación HATEOAS para usuarios")
public class UsuarioController {
    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioModelAssembler assembler;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Listar usuarios con HATEOAS", description = "Devuelve una colección HATEOAS de todos los usuarios registrados")
    public ResponseEntity<CollectionModel<EntityModel<Usuario>>> getAllUsuarios() {
        List<EntityModel<Usuario>> usuarios = usuarioService.findAll().stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());

        if (usuarios.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(CollectionModel.of(
                usuarios,
                WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(UsuarioController.class).getAllUsuarios())
                        .withSelfRel()));
    }

    @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Obtener usuario por ID con HATEOAS", description = "Recupera un usuario específico usando su ID con enlaces HATEOAS")
    public ResponseEntity<EntityModel<Usuario>> getUsuarioByCodigo(@PathVariable Long id) {
        Usuario usuario = usuarioService.findById(id);
        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(assembler.toModel(usuario));
    }


    @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Actualizar un usuario con HATEOAS", description = "Reemplaza completamente los datos de un usuario dado su ID y devuelve su nueva representación HATEOAS")
    public ResponseEntity<EntityModel<Usuario>> updateUsuario(@PathVariable Long id, @RequestBody Usuario usuario) {
        usuario.setId(id);
        Usuario updatedUsuario = usuarioService.save(usuario);
        return ResponseEntity.ok(assembler.toModel(updatedUsuario));
    }

    @PatchMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Actualizar parcialmente un usuario con HATEOAS", description = "Modifica uno o más campos de un usuario existente y devuelve su representación actualizada HATEOAS")
    public ResponseEntity<EntityModel<Usuario>> patchUsuario(@PathVariable Long id, @RequestBody Usuario usuario) {
        Usuario updatedUsuario = usuarioService.patchUsuario(id, usuario);
        if (updatedUsuario == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(assembler.toModel(updatedUsuario));
    }

    @DeleteMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Eliminar un usuario con HATEOAS", description = "Borra un usuario del sistema dado su ID")
    public ResponseEntity<Void> deleteUsuario(@PathVariable Long id) {
        Usuario usuario = usuarioService.findById(id);
        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }
        usuarioService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/correo/{correo}")
    @Operation(summary = "Obtener un usuario por su correo con HATEOAS", description = "Recupera un usuario específico usando su correo con enlaces HATEOAS")
    public ResponseEntity<EntityModel<Usuario>> getUsuarioByCorreo(@PathVariable String correo) {
        Usuario usuario = usuarioService.findByCorreo(correo);
        if (usuario == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(assembler.toModel(usuario));
    }

    @GetMapping("/buscar/nombre-apellidos")
    @Operation(summary = "Obtener un usuario por su nombre y apellido con HATEOAS", description = "Recupera un usuario específico usando su nombre y apellido con enlaces HATEOAS")
    public ResponseEntity<CollectionModel<EntityModel<Usuario>>> getUsuariosByNombreAndApellidos(
            @RequestParam String nombre, @RequestParam String apellidos) {
        List<EntityModel<Usuario>> usuarios = usuarioService.findByNombreAndApellidos(nombre, apellidos).stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());

        if (usuarios.isEmpty())
            return ResponseEntity.noContent().build();

        return ResponseEntity.ok(CollectionModel.of(usuarios));
    }

    @GetMapping("/buscar/nombre-correo")
    @Operation(summary = "Obtener un usuario por su nombre y correo con HATEOAS", description = "Recupera un usuario específico usando su nombre y correo con enlaces HATEOAS")
    public ResponseEntity<EntityModel<Usuario>> getUsuarioByNombreAndCorreo(
            @RequestParam String nombre, @RequestParam String correo) {
        Usuario usuario = usuarioService.findByNombreAndCorreo(nombre, correo);
        if (usuario == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(assembler.toModel(usuario));
    }

    @GetMapping("/buscar/tipo-categoria")
    @Operation(summary = "Obtener un usuario por su tipoUsuario y categoria con HATEOAS", description = "Recupera un usuario específico usando su tipoUsuario y categoria con enlaces HATEOAS")
    public ResponseEntity<CollectionModel<EntityModel<Usuario>>> getUsuariosPorTipoYCategoria(
            @RequestParam String tipo, @RequestParam String categoria) {
        List<EntityModel<Usuario>> usuarios = usuarioService.buscarPorTipoYCategoriaDeProducto(tipo, categoria).stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());

        if (usuarios.isEmpty())
            return ResponseEntity.noContent().build();

        return ResponseEntity.ok(CollectionModel.of(usuarios));
    }

    @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<EntityModel<Usuario>> createUsuarioAdmin(@RequestBody Usuario usuario) {

        // 1. Encriptar la contraseña antes de guardar (OBLIGATORIO)
        String passEncriptada = passwordEncoder.encode(usuario.getContraseña());
        usuario.setContraseña(passEncriptada);

        // 2. Guardar el usuario tal cual viene (con el Rol que eligió el admin)
        Usuario nuevoUsuario = usuarioService.save(usuario);

        return ResponseEntity
                .created(WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(UsuarioController.class)
                        .getUsuarioByCodigo(nuevoUsuario.getId())).toUri())
                .body(assembler.toModel(nuevoUsuario));
    }
}
