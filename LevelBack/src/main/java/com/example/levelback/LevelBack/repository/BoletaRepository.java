package com.example.levelback.LevelBack.repository;

import com.example.levelback.LevelBack.model.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    
    List<Boleta> findByUsuarioId(Long usuarioId);
}
