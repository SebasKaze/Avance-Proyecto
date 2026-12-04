package com.supermarket.controller;

import com.supermarket.dto.ProductoDtos;
import com.supermarket.service.ProductoService;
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
@RequestMapping("/api/productos")
@Tag(name = "3. Productos", description = "Catálogo de productos y control de inventario")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Listar productos", description = "Permite filtrar por categoría, proveedor o productos con stock bajo.")
    public List<ProductoDtos.Response> listar(
            @Parameter(description = "Filtrar por ID de categoría")
            @RequestParam(required = false) Integer idCategoria,
            @Parameter(description = "Filtrar por ID de proveedor")
            @RequestParam(required = false) Integer idProveedor,
            @Parameter(description = "Si es true, devuelve solo productos con stock_actual <= stock_minimo")
            @RequestParam(defaultValue = "false") boolean soloStockBajo
    ) {
        return productoService.findAll(idCategoria, idProveedor, soloStockBajo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public ProductoDtos.Response obtenerPorId(@PathVariable Integer id) {
        return productoService.findById(id);
    }

    @GetMapping("/codigo/{codigoBarras}")
    @Operation(summary = "Buscar producto por código de barras")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "Código de barras no registrado")
    })
    public ProductoDtos.Response buscarPorCodigo(@PathVariable String codigoBarras) {
        return productoService.findByCodigoBarras(codigoBarras);
    }

    @PostMapping
    @Operation(summary = "Registrar producto")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto registrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Categoría o proveedor inexistente"),
            @ApiResponse(responseCode = "409", description = "Código de barras duplicado")
    })
    public ResponseEntity<ProductoDtos.Response> crear(@Valid @RequestBody ProductoDtos.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado"),
            @ApiResponse(responseCode = "404", description = "Producto, categoría o proveedor no encontrado"),
            @ApiResponse(responseCode = "409", description = "Código de barras duplicado")
    })
    public ProductoDtos.Response actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ProductoDtos.Request request
    ) {
        return productoService.update(id, request);
    }

    @PatchMapping("/{id}/stock")
    @Operation(summary = "Ajustar stock de producto", description = "Suma (positivo) o resta (negativo) unidades al stock actual validando que no sea negativo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock actualizado"),
            @ApiResponse(responseCode = "400", description = "Stock resultante negativo"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    public ProductoDtos.Response ajustarStock(
            @PathVariable Integer id,
            @Valid @RequestBody ProductoDtos.StockAdjustRequest request
    ) {
        return productoService.adjustStock(id, request.delta());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto", description = "Falla con 409 Conflict si el producto ya figura en ventas registradas.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
            @ApiResponse(responseCode = "409", description = "El producto tiene ventas históricas asociadas")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        productoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
