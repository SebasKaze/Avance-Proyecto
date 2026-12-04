package com.supermarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public final class ProductoDtos {

    private ProductoDtos() {
    }

    @Schema(description = "Datos para registrar o actualizar un producto")
    public record Request(
            @Schema(description = "Código de barras EAN/UPC único", example = "7501055300075")
            @NotBlank(message = "El código de barras es obligatorio")
            @Size(max = 30)
            String codigoBarras,

            @Schema(description = "Nombre comercial del producto", example = "Yogurt Natural 1kg")
            @NotBlank(message = "El nombre del producto es obligatorio")
            @Size(max = 100)
            String nombre,

            @Schema(description = "Precio unitario de venta (> 0)", example = "45.50")
            @NotNull(message = "El precio unitario es obligatorio")
            @DecimalMin(value = "0.01", message = "El precio unitario debe ser mayor a 0")
            @Digits(integer = 8, fraction = 2)
            BigDecimal precioUnitario,

            @Schema(description = "Existencia actual en inventario (>= 0)", example = "60")
            @NotNull(message = "El stock actual es obligatorio")
            @Min(value = 0, message = "El stock actual no puede ser negativo")
            Integer stockActual,

            @Schema(description = "Umbral mínimo de alerta de reabastecimiento (>= 0)", example = "10")
            @Min(value = 0, message = "El stock mínimo no puede ser negativo")
            Integer stockMinimo,

            @Schema(description = "ID de la categoría a la que pertenece", example = "1")
            @NotNull(message = "La categoría es obligatoria")
            Integer idCategoria,

            @Schema(description = "ID del proveedor que suministra el producto", example = "1")
            @NotNull(message = "El proveedor es obligatorio")
            Integer idProveedor
    ) {
    }

    @Schema(description = "Petición para ajustar stock (positivo para entradas, negativo para salidas)")
    public record StockAdjustRequest(
            @Schema(description = "Cantidad a sumar (positivo) o restar (negativo)", example = "25")
            @NotNull(message = "El ajuste de cantidad es obligatorio")
            Integer delta
    ) {
    }

    @Schema(description = "Representación completa de un producto")
    public record Response(
            @Schema(example = "1") Integer idProducto,
            @Schema(example = "7501020512341") String codigoBarras,
            @Schema(example = "Leche Entera Ultra Pasteurizada 1L") String nombre,
            @Schema(example = "26.50") BigDecimal precioUnitario,
            @Schema(example = "150") Integer stockActual,
            @Schema(example = "20") Integer stockMinimo,
            @Schema(example = "false") boolean stockBajo,
            @Schema(example = "1") Integer idCategoria,
            @Schema(example = "Lácteos y Huevos") String categoriaNombre,
            @Schema(example = "1") Integer idProveedor,
            @Schema(example = "Lala Distribuidora S.A. de C.V.") String proveedorRazonSocial
    ) {
    }
}
