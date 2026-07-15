package com.vetnova.sedes.repository;

import com.vetnova.sedes.model.Sede;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SedeRepository extends JpaRepository<Sede, Long> {

    List<Sede> findByEstado(String estado);

    boolean existsByIdSedeAndEstado(Long idSede, String estado);
}
