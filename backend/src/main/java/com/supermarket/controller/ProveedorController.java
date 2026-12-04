package com.supermarket.controller;

import com.supermarket.dto.ProveedorDtos;
import com.supermarket.service.ProveedorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proveedores")
@Tag(name = "2. Proveedores", description = "Administración de proveedores mayoristas")
public class ProveedorController {

    private final ProveedorService proveedorService;

    public ProveedorController(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;
    }

    @GetMapping
    @Operation(summary = "Listar proveedores")
    public List<ProveedorDtos.Response> listar() {
        return proveedorService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener proveedor por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Proveedor encontrado"),
            @ApiResponse(responseCode = "404", description = "Proveedor no encontrado")
    })
    public ProveedorDtos.Response obtenerPorId(@PathVariable Integer id) {
        return proveedorService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Registrar proveedor")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Proveedor registrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "409", description = "RFC duplicado")
    })
    public ResponseEntity<ProveedorDtos.Response> crear(@Valid @RequestBody ProveedorDtos.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(proveedorService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar proveedor")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Proveedor actualizado"),
            @ApiResponse(responseCode = "404", description = "Proveedor no encontrado"),
            @ApiResponse(responseCode = "409", description = "RFC duplicado")
    })
    public ProveedorDtos.Response actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ProveedorDtos.Request request
    ) {
        return proveedorService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar proveedor", description = "Falla con 409 Conflict si existen productos asociados.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Proveedor eliminado"),
            @ApiResponse(responseCode = "404", description = "Proveedor no encontrado"),
            @ApiResponse(responseCode = "409", description = "No se puede eliminar porque tiene productos asociados")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        proveedorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
