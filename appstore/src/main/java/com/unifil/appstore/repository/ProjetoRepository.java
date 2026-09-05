package com.unifil.appstore.repository;

import com.unifil.appstore.models.Projeto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;



public interface ProjetoRepository extends JpaRepository<Projeto, Long> {

    List<Projeto> findAllByExcluidoEmIsNull();

    long countByExcluidoEmIsNull();

    List<Projeto> findAllByCriador_IdAndExcluidoEmIsNull(Long criadorId);

    List<Projeto> findAllByMembros_IdAndExcluidoEmIsNull(Long usuarioId);

    boolean existsByCriador_IdAndExcluidoEmIsNull(Long criadorId);


    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
            "FROM Projeto p " +
            "WHERE p.excluidoEm IS NULL " +
            "AND (p.criador.id = :usuarioId OR :usuarioId IN (SELECT m.id FROM p.membros m))")
    boolean possuiProjetoAtivoVinculado(@Param("usuarioId") Long usuarioId);
}