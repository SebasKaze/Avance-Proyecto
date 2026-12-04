package com.supermarket.repository;

import com.supermarket.model.Venta;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface VentaRepository extends JpaRepository<Venta, Integer> {

    @EntityGraph(attributePaths = {"cliente", "detalles", "detalles.producto"})
    List<Venta> findAllByOrderByFechaRegistroDesc();

    @EntityGraph(attributePaths = {"cliente", "detalles", "detalles.producto"})
    Optional<Venta> findById(Integer id);

    @EntityGraph(attributePaths = {"cliente", "detalles", "detalles.producto"})
    Optional<Venta> findByFolio(String folio);

    @EntityGraph(attributePaths = {"cliente", "detalles", "detalles.producto"})
    List<Venta> findByClienteIdClienteOrderByFechaRegistroDesc(Integer idCliente);

    @Query("SELECT COALESCE(MAX(v.idVenta), 0) FROM Venta v")
    Integer findMaxIdVenta();
}
