package com.supermarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class CategoriaDtos {

    private CategoriaDtos() {
    }

    @Schema(description = "Datos para crear o actualizar una categoría")
    public record Request(
            @Schema(description = "Nombre único de la categoría", example = "Bebidas y Jugos")
            @NotBlank(message = "El nombre de la categoría es obligatorio")
            @Size(max = 50, message = "El nombre no debe exceder 50 caracteres")
            String nombre,

            @Schema(description = "Descripción breve de la categoría", example = "Refrescos, aguas minerales y jugos naturales")
            @Size(max = 255, message = "La descripción no debe exceder 255 caracteres")
            String descripcion,

            @Schema(description = "Indica si la categoría está activa", example = "true")
            Boolean estado
    ) {
    }

    @Schema(description = "Representación de una categoría")
    public record Response(
            @Schema(example = "1") Integer idCategoria,
            @Schema(example = "Lácteos y Huevos") String nombre,
            @Schema(example = "Productos refrigerados derivados de leche y huevos frescos") String descripcion,
            @Schema(example = "true") Boolean estado
    ) {
    }
}
