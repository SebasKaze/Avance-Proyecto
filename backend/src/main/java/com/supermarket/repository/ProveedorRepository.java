package com.supermarket.repository;

import com.supermarket.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProveedorRepository extends JpaRepository<Proveedor, Integer> {
    Optional<Proveedor> findByRfcIgnoreCase(String rfc);
    boolean existsByRfcIgnoreCase(String rfc);
}
