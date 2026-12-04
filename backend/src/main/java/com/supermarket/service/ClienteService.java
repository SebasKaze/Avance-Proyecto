package com.supermarket.service;

import com.supermarket.dto.ClienteDtos;
import com.supermarket.exception.ConflictException;
import com.supermarket.exception.ResourceNotFoundException;
import com.supermarket.model.Cliente;
import com.supermarket.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public List<ClienteDtos.Response> findAll() {
        return clienteRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ClienteDtos.Response findById(Integer id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public ClienteDtos.Response create(ClienteDtos.Request req) {
        String doc = req.rfcOCurp().trim().toUpperCase();
        if (clienteRepository.existsByRfcOCurpIgnoreCase(doc)) {
            throw new ConflictException("Ya existe un cliente registrado con RFC/CURP: " + doc);
        }
        Cliente entity = new Cliente();
        apply(entity, req, doc);
        return toResponse(clienteRepository.save(entity));
    }

    @Transactional
    public ClienteDtos.Response update(Integer id, ClienteDtos.Request req) {
        Cliente entity = getEntity(id);
        String doc = req.rfcOCurp().trim().toUpperCase();
        clienteRepository.findByRfcOCurpIgnoreCase(doc)
                .filter(existing -> !existing.getIdCliente().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("Ya existe otro cliente registrado con RFC/CURP: " + doc);
                });
        apply(entity, req, doc);
        return toResponse(clienteRepository.save(entity));
    }

    @Transactional
    public void delete(Integer id) {
        Cliente entity = getEntity(id);
        clienteRepository.delete(entity);
        clienteRepository.flush();
    }

    public Cliente getEntity(Integer id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + id));
    }

    private void apply(Cliente c, ClienteDtos.Request req, String doc) {
        c.setRfcOCurp(doc);
        c.setNombre(req.nombre().trim());
        c.setApellidoPaterno(req.apellidoPaterno().trim());
        c.setApellidoMaterno(req.apellidoMaterno() != null ? req.apellidoMaterno().trim() : null);
        c.setTelefono(req.telefono() != null ? req.telefono().trim() : null);
        c.setEmail(req.email() != null ? req.email().trim() : null);
    }

    private ClienteDtos.Response toResponse(Cliente c) {
        return new ClienteDtos.Response(
                c.getIdCliente(),
                c.getRfcOCurp(),
                c.getNombre(),
                c.getApellidoPaterno(),
                c.getApellidoMaterno(),
                c.getTelefono(),
                c.getEmail()
        );
    }
}
