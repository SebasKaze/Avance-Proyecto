package com.supermarket.service;

import com.supermarket.dto.ProveedorDtos;
import com.supermarket.exception.ConflictException;
import com.supermarket.exception.ResourceNotFoundException;
import com.supermarket.model.Proveedor;
import com.supermarket.repository.ProveedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;

    public ProveedorService(ProveedorRepository proveedorRepository) {
        this.proveedorRepository = proveedorRepository;
    }

    @Transactional(readOnly = true)
    public List<ProveedorDtos.Response> findAll() {
        return proveedorRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProveedorDtos.Response findById(Integer id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public ProveedorDtos.Response create(ProveedorDtos.Request req) {
        String rfc = req.rfc().trim().toUpperCase();
        if (proveedorRepository.existsByRfcIgnoreCase(rfc)) {
            throw new ConflictException("Ya existe un proveedor registrado con el RFC: " + rfc);
        }
        Proveedor entity = new Proveedor();
        apply(entity, req, rfc);
        return toResponse(proveedorRepository.save(entity));
    }

    @Transactional
    public ProveedorDtos.Response update(Integer id, ProveedorDtos.Request req) {
        Proveedor entity = getEntity(id);
        String rfc = req.rfc().trim().toUpperCase();
        proveedorRepository.findByRfcIgnoreCase(rfc)
                .filter(existing -> !existing.getIdProveedor().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("Ya existe otro proveedor registrado con el RFC: " + rfc);
                });
        apply(entity, req, rfc);
        return toResponse(proveedorRepository.save(entity));
    }

    @Transactional
    public void delete(Integer id) {
        Proveedor entity = getEntity(id);
        proveedorRepository.delete(entity);
        proveedorRepository.flush();
    }

    public Proveedor getEntity(Integer id) {
        return proveedorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con ID: " + id));
    }

    private void apply(Proveedor p, ProveedorDtos.Request req, String rfc) {
        p.setRfc(rfc);
        p.setRazonSocial(req.razonSocial().trim());
        p.setTelefono(req.telefono().trim());
        p.setEmail(req.email().trim());
        p.setDireccion(req.direccion());
    }

    private ProveedorDtos.Response toResponse(Proveedor p) {
        return new ProveedorDtos.Response(
                p.getIdProveedor(),
                p.getRfc(),
                p.getRazonSocial(),
                p.getTelefono(),
                p.getEmail(),
                p.getDireccion()
        );
    }
}
