package com.example.myexpenses.domain.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.myexpenses.domain.model.CentroDeCusto;
import com.example.myexpenses.domain.model.Usuario;

@Repository
public interface CentroDeCustoRepository extends JpaRepository<CentroDeCusto, Long> {
    
    List<CentroDeCusto> findByUsuario(Usuario usuario);

}
