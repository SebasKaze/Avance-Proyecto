package com.supermarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class ClienteDtos {

    private ClienteDtos() {
    }

    @Schema(description = "Datos para registrar o actualizar un cliente")
    public record Request(
            @Schema(description = "RFC o CURP único del cliente", example = "LOPE950312HDF")
            @NotBlank(message = "El RFC o CURP es obligatorio")
            @Size(max = 18, message = "El RFC o CURP no debe exceder 18 caracteres")
            String rfcOCurp,

            @Schema(description = "Nombre(s) del cliente", example = "María")
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 60)
            String nombre,

            @Schema(description = "Apellido paterno", example = "López")
            @NotBlank(message = "El apellido paterno es obligatorio")
            @Size(max = 60)
            String apellidoPaterno,

            @Schema(description = "Apellido materno (opcional)", example = "Hernández")
            @Size(max = 60)
            String apellidoMaterno,

            @Schema(description = "Teléfono de contacto", example = "5544332211")
            @Size(max = 15)
            String telefono,

            @Schema(description = "Correo electrónico para envío de tickets digitales", example = "maria.lopez@gmail.com")
            @Email(message = "Formato de correo electrónico inválido")
            @Size(max = 100)
            String email
    ) {
    }

    @Schema(description = "Representación de un cliente")
    public record Response(
            @Schema(example = "2") Integer idCliente,
            @Schema(example = "GARC991006HDF") String rfcOCurp,
            @Schema(example = "Carlos") String nombre,
            @Schema(example = "García") String apellidoPaterno,
            @Schema(example = "López") String apellidoMaterno,
            @Schema(example = "5511223344") String telefono,
            @Schema(example = "carlos.garcia@email.com") String email
    ) {
    }
}
