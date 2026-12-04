package com.supermarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class ProveedorDtos {

    private ProveedorDtos() {
    }

    @Schema(description = "Datos para crear o actualizar un proveedor")
    public record Request(
            @Schema(description = "RFC único del proveedor (12-13 caracteres)", example = "SAB900101ABC")
            @NotBlank(message = "El RFC es obligatorio")
            @Size(min = 12, max = 13, message = "El RFC debe tener entre 12 y 13 caracteres")
            String rfc,

            @Schema(description = "Razón social del proveedor", example = "Sabritas S. de R.L. de C.V.")
            @NotBlank(message = "La razón social es obligatoria")
            @Size(max = 100, message = "La razón social no debe exceder 100 caracteres")
            String razonSocial,

            @Schema(description = "Teléfono de contacto", example = "5552223344")
            @NotBlank(message = "El teléfono es obligatorio")
            @Size(max = 15, message = "El teléfono no debe exceder 15 caracteres")
            String telefono,

            @Schema(description = "Correo corporativo", example = "pedidos@sabritas.com.mx")
            @NotBlank(message = "El correo electrónico es obligatorio")
            @Email(message = "Formato de correo electrónico inválido")
            @Size(max = 100)
            String email,

            @Schema(description = "Dirección fiscal o de distribución", example = "Av. Industria 450, CDMX")
            @Size(max = 200)
            String direccion
    ) {
    }

    @Schema(description = "Representación de un proveedor")
    public record Response(
            @Schema(example = "1") Integer idProveedor,
            @Schema(example = "LAL850212AB1") String rfc,
            @Schema(example = "Lala Distribuidora S.A. de C.V.") String razonSocial,
            @Schema(example = "5551234567") String telefono,
            @Schema(example = "contacto@lala.com.mx") String email,
            @Schema(example = "Calz. Vallejo 120, CDMX") String direccion
    ) {
    }
}
