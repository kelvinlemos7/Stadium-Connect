package com.stadiumconnect.repository;

import com.stadiumconnect.model.Sinal;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface SinalRepository extends JpaRepository<Sinal, Long> {

    @Query("select avg(s.valorDbm) from Sinal s where s.setor.id in :ids and s.medidoEm >= :desde")
    Double mediaDesde(@Param("ids") Collection<Long> ids, @Param("desde") LocalDateTime desde);

    @Query("select count(s) from Sinal s where s.setor.id in :ids and s.medidoEm >= :desde")
    long contarDesde(@Param("ids") Collection<Long> ids, @Param("desde") LocalDateTime desde);

    List<Sinal> findBySetorIdOrderByMedidoEmDesc(Long setorId, Pageable pageable);

    @Modifying
    @Query("delete from Sinal s where s.medidoEm < :limite")
    void apagarAntesDe(@Param("limite") LocalDateTime limite);

    @Modifying
    @Query("delete from Sinal s where s.setor.id in :ids")
    void apagarPorSetores(@Param("ids") Collection<Long> ids);
}
