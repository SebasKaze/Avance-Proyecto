package com.supermarket.service;

import com.supermarket.dto.CategoriaDtos;
import com.supermarket.exception.ConflictException;
import com.supermarket.exception.ResourceNotFoundException;
import com.supermarket.model.Categoria;
import com.supermarket.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaDtos.Response> findAll(boolean soloActivas) {
        List<Categoria> list = soloActivas
                ? categoriaRepository.findByEstadoTrue()
                : categoriaRepository.findAll();
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaDtos.Response findById(Integer id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public CategoriaDtos.Response create(CategoriaDtos.Request req) {
        if (categoriaRepository.existsByNombreIgnoreCase(req.nombre().trim())) {
            throw new ConflictException("Ya existe una categoría con el nombre: " + req.nombre());
        }
        Categoria entity = new Categoria();
        entity.setNombre(req.nombre().trim());
        entity.setDescripcion(req.descripcion());
        entity.setEstado(req.estado() != null ? req.estado() : Boolean.TRUE);
        return toResponse(categoriaRepository.save(entity));
    }

    @Transactional
    public CategoriaDtos.Response update(Integer id, CategoriaDtos.Request req) {
        Categoria entity = getEntity(id);
        categoriaRepository.findByNombreIgnoreCase(req.nombre().trim())
                .filter(existing -> !existing.getIdCategoria().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("Ya existe otra categoría con el nombre: " + req.nombre());
                });
        entity.setNombre(req.nombre().trim());
        entity.setDescripcion(req.descripcion());
        if (req.estado() != null) {
            entity.setEstado(req.estado());
        }
        return toResponse(categoriaRepository.save(entity));
    }

    @Transactional
    public void delete(Integer id) {
        Categoria entity = getEntity(id);
        categoriaRepository.delete(entity);
        categoriaRepository.flush();
    }

    public Categoria getEntity(Integer id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + id));
    }

    private CategoriaDtos.Response toResponse(Categoria c) {
        return new CategoriaDtos.Response(c.getIdCategoria(), c.getNombre(), c.getDescripcion(), c.getEstado());
    }
}
