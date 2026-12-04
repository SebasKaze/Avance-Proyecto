package com.supermarket.controller;

import com.supermarket.dto.VentaDtos;
import com.supermarket.service.VentaService;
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
@RequestMapping("/api/ventas")
@Tag(name = "5. Ventas y Detalles", description = "Registro transaccional de ventas, cálculo de IVA, descuento de inventario y envío de tickets por correo")
public class VentaController {

    private final VentaService ventaService;

    public VentaController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @GetMapping
    @Operation(summary = "Listar ventas", description = "Lista todas las ventas con sus partidas; opcionalmente filtra por cliente.")
    public List<VentaDtos.Response> listar(
            @Parameter(description = "Filtrar por ID de cliente")
            @RequestParam(required = false) Integer idCliente
    ) {
        return ventaService.findAll(idCliente);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener venta por ID (incluye detalle de partidas)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta encontrada"),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada")
    })
    public VentaDtos.Response obtenerPorId(@PathVariable Integer id) {
        return ventaService.findById(id);
    }

    @GetMapping("/folio/{folio}")
    @Operation(summary = "Buscar venta por folio", description = "Ejemplo de folio: V-2026-0001")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta encontrada"),
            @ApiResponse(responseCode = "404", description = "Folio no encontrado")
    })
    public VentaDtos.Response buscarPorFolio(@PathVariable String folio) {
        return ventaService.findByFolio(folio);
    }

    @PostMapping
    @Operation(
            summary = "Registrar una nueva venta",
            description = "Crea la venta y sus partidas de forma atómica, valida y descuenta stock, calcula subtotal/IVA (16%)/total, "
                    + "envía el ticket digital al correo del cliente vía Gmail SMTP y notifica si algún producto bajó de su stock mínimo."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Venta registrada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o stock insuficiente"),
            @ApiResponse(responseCode = "404", description = "Cliente o producto inexistente")
    })
    public ResponseEntity<VentaDtos.Response> crear(@Valid @RequestBody VentaDtos.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ventaService.create(request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar venta", description = "Elimina la venta y sus renglones en detalle_venta (ON DELETE CASCADE).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Venta eliminada"),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        ventaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
