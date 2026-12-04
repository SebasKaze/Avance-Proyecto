package com.supermarket.controller;

import com.supermarket.dto.CategoriaDtos;
import com.supermarket.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@Tag(name = "1. Categorías", description = "Administración del catálogo de categorías de productos")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    @Operation(summary = "Listar categorías", description = "Obtiene todas las categorías o únicamente las activas.")
    public List<CategoriaDtos.Response> listar(
            @Parameter(description = "Si es true, filtra únicamente categorías activas")
            @RequestParam(defaultValue = "false") boolean soloActivas
    ) {
        return categoriaService.findAll(soloActivas);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener categoría por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría encontrada"),
            @ApiResponse(responseCode = "404", description = "Categoría no encontrada")
    })
    public CategoriaDtos.Response obtenerPorId(@PathVariable Integer id) {
        return categoriaService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Crear categoría")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Categoría creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
    })
    public ResponseEntity<CategoriaDtos.Response> crear(@Valid @RequestBody CategoriaDtos.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar categoría")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría actualizada"),
            @ApiResponse(responseCode = "404", description = "Categoría no encontrada"),
            @ApiResponse(responseCode = "409", description = "Nombre duplicado")
    })
    public CategoriaDtos.Response actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody CategoriaDtos.Request request
    ) {
        return categoriaService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar categoría", description = "Falla con 409 Conflict si existen productos asociados (ON DELETE RESTRICT).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Categoría eliminada"),
            @ApiResponse(responseCode = "404", description = "Categoría no encontrada"),
            @ApiResponse(responseCode = "409", description = "No se puede eliminar porque tiene productos asociados")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        categoriaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
