package com.supermarket.repository;

import com.supermarket.model.Producto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    @EntityGraph(attributePaths = {"categoria", "proveedor"})
    List<Producto> findAll();

    @EntityGraph(attributePaths = {"categoria", "proveedor"})
    Optional<Producto> findById(Integer id);

    @EntityGraph(attributePaths = {"categoria", "proveedor"})
    Optional<Producto> findByCodigoBarras(String codigoBarras);

    boolean existsByCodigoBarras(String codigoBarras);

    @EntityGraph(attributePaths = {"categoria", "proveedor"})
    List<Producto> findByCategoriaIdCategoria(Integer idCategoria);

    @EntityGraph(attributePaths = {"categoria", "proveedor"})
    List<Producto> findByProveedorIdProveedor(Integer idProveedor);

    @EntityGraph(attributePaths = {"categoria", "proveedor"})
    @Query("SELECT p FROM Producto p WHERE p.stockActual <= p.stockMinimo ORDER BY p.stockActual ASC")
    List<Producto> findProductosConStockBajo();
}
