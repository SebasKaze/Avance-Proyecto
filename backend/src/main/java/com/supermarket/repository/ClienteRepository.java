package com.supermarket.repository;

import com.supermarket.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
    Optional<Cliente> findByRfcOCurpIgnoreCase(String rfcOCurp);
    boolean existsByRfcOCurpIgnoreCase(String rfcOCurp);
}
