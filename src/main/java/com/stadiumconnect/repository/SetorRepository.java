package com.stadiumconnect.repository;

import com.stadiumconnect.model.Setor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SetorRepository extends JpaRepository<Setor, Long> {

    List<Setor> findBySetorPaiIsNullOrderByNome();

    List<Setor> findBySetorPaiIdOrderByNome(Long paiId);

    boolean existsByNome(String nome);

    Optional<Setor> findFirstByNome(String nome);

    @Query("select distinct s.setorPai.id from Setor s where s.setorPai is not null")
    List<Long> idsQueSaoPai();
}
