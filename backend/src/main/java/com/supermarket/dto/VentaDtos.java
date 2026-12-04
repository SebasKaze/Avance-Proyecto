package com.supermarket.dto;

import com.supermarket.model.MetodoPago;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class VentaDtos {

    private VentaDtos() {
    }

    @Schema(description = "Partida de producto dentro de una venta")
    public record ItemRequest(
            @Schema(description = "ID del producto vendido", example = "1")
            @NotNull(message = "El idProducto es obligatorio")
            Integer idProducto,

            @Schema(description = "Cantidad de unidades (> 0)", example = "2")
            @NotNull(message = "La cantidad es obligatoria")
            @Min(value = 1, message = "La cantidad debe ser al menos 1")
            Integer cantidad
    ) {
    }

    @Schema(description = "Petición para registrar una venta completa (calcula totales, IVA 16%, descuenta stock y envía ticket por correo)")
    public record CreateRequest(
            @Schema(description = "ID del cliente que realiza la compra", example = "2")
            @NotNull(message = "El idCliente es obligatorio")
            Integer idCliente,

            @Schema(description = "Método de pago autorizado", example = "TARJETA")
            @NotNull(message = "El método de pago es obligatorio")
            MetodoPago metodoPago,

            @Schema(description = "Lista de productos y cantidades a vender")
            @NotEmpty(message = "La venta debe incluir al menos un producto")
            @Valid
            List<ItemRequest> detalles
    ) {
    }

    @Schema(description = "Detalle individual de una partida vendida")
    public record DetalleResponse(
            @Schema(example = "1") Integer idDetalle,
            @Schema(example = "1") Integer idProducto,
            @Schema(example = "Leche Entera Ultra Pasteurizada 1L") String productoNombre,
            @Schema(example = "2") Integer cantidad,
            @Schema(example = "26.50") BigDecimal precioUnitario,
            @Schema(example = "53.00") BigDecimal importe
    ) {
    }

    @Schema(description = "Representación completa de una venta y sus partidas")
    public record Response(
            @Schema(example = "1") Integer idVenta,
            @Schema(example = "V-2026-0001") String folio,
            @Schema(example = "2026-09-08T10:30:00") LocalDateTime fechaRegistro,
            @Schema(example = "95.00") BigDecimal subtotal,
            @Schema(example = "15.20") BigDecimal iva,
            @Schema(example = "110.20") BigDecimal total,
            @Schema(example = "EFECTIVO") MetodoPago metodoPago,
            @Schema(example = "1") Integer idCliente,
            @Schema(example = "Público General Ventas") String clienteNombre,
            @Schema(example = "ventas@supermarket.com") String clienteEmail,
            @Schema(description = "Indica si el ticket fue enviado automáticamente por correo") boolean correoEnviado,
            List<DetalleResponse> detalles
    ) {
    }
}
