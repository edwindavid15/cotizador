package com.cotizador.repository;

import com.cotizador.model.Cotizacion;
import com.cotizador.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CotizacionRepository extends JpaRepository<Cotizacion, Long> {

    @Query("""
           SELECT c FROM Cotizacion c
           WHERE c.usuario = :usuario
             AND (LOWER(c.clienteNombre) LIKE CONCAT('%', :q, '%')
                  OR LOWER(c.titulo) LIKE CONCAT('%', :q, '%'))
           ORDER BY c.numero DESC
           """)
    List<Cotizacion> buscar(@Param("usuario") Usuario usuario, @Param("q") String q);

    @Query("SELECT c FROM Cotizacion c LEFT JOIN FETCH c.items WHERE c.id = :id AND c.usuario = :usuario")
    Optional<Cotizacion> findConItems(@Param("id") Long id, @Param("usuario") Usuario usuario);

    @Query("SELECT COALESCE(MAX(c.numero), 0) FROM Cotizacion c WHERE c.usuario = :usuario")
    Integer maxNumero(@Param("usuario") Usuario usuario);
}
