package com.example.levelback.LevelBack.repository;

import com.example.levelback.LevelBack.model.Estado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EstadoRepository extends JpaRepository<Estado, Long>{
    Estado findByNombre(String nombre);
}
