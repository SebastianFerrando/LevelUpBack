package com.example.levelback.LevelBack.service;


import com.example.levelback.LevelBack.model.Usuario;
import com.example.levelback.LevelBack.model.Producto;
import com.example.levelback.LevelBack.repository.UsuarioRepository;
import com.example.levelback.LevelBack.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.transaction.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService {
   @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    public List<Usuario> findAll() {
        return usuarioRepository.findAll();
    }

    public Usuario findById(Long id) {
        return usuarioRepository.findById(id).orElse(null);
    }

    public Usuario save(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    public void delete(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario con id " + id + " no encontrado"));
        List<Producto> productos = productoRepository.findByUsuario_id(id.intValue());
        for (Producto p : productos) {
            productoRepository.delete(p);
        }
        usuarioRepository.delete(usuario);
    }

    public Usuario patchUsuario(Long id, Usuario parcialUsuario) {
        return usuarioRepository.findById(id)
                .map(usuarioToUpdate -> {
                    if (parcialUsuario.getNombre() != null) {
                        usuarioToUpdate.setNombre(parcialUsuario.getNombre());
                    }
                    if (parcialUsuario.getApellidos() != null) {
                        usuarioToUpdate.setApellidos(parcialUsuario.getApellidos());
                    }
                    if (parcialUsuario.getCorreo() != null) {
                        usuarioToUpdate.setCorreo(parcialUsuario.getCorreo());
                    }
                    return usuarioRepository.save(usuarioToUpdate);
                })
                .orElse(null);
    }

    public List<Usuario> findByApellidos(String apellidos) {
        return usuarioRepository.findByApellidos(apellidos);
    }

    public Usuario findByCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }

    public List<Usuario> findByNombreAndApellidos(String nombre, String apellidos) {
        return usuarioRepository.findByNombreAndApellidos(nombre, apellidos);
    }

    public Usuario findByNombreAndCorreo(String nombre, String correo) {
        return usuarioRepository.findByNombreAndCorreo(nombre, correo);
    }

    public List<Usuario> buscarPorTipoYCategoriaDeProducto(String tipoNombre, String categoriaNombre) {
        return usuarioRepository.buscarPorTipoYCategoriaDeProducto(tipoNombre, categoriaNombre);
    }
}
