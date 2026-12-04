package com.supermarket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public final class InfraDtos {

    private InfraDtos() {
    }

    @Schema(description = "Metadatos de un archivo almacenado en la base de datos")
    public record ArchivoResponse(
            @Schema(example = "1") Integer idArchivo,
            @Schema(example = "leche-entera.png") String nombreOriginal,
            @Schema(example = "image/png") String tipoContenido,
            @Schema(example = "142850") Long tamanoBytes,
            @Schema(example = "2026-12-03T21:15:00") LocalDateTime fechaSubida,
            @Schema(example = "1") Integer idProducto,
            @Schema(example = "/api/archivos/1/descargar") String urlDescarga
    ) {
    }

    @Schema(description = "Petición para enviar un correo electrónico mediante Gmail SMTP")
    public record EmailRequest(
            @Schema(description = "Correo destinatario", example = "cliente@gmail.com")
            @NotBlank(message = "El destinatario es obligatorio")
            @Email(message = "El correo destinatario no tiene un formato válido")
            String para,

            @Schema(description = "Asunto del correo", example = "Comprobante SuperMarket Express")
            @NotBlank(message = "El asunto es obligatorio")
            String asunto,

            @Schema(description = "Cuerpo del mensaje (soporta texto o HTML simple)", example = "Gracias por su compra en SuperMarket Express.")
            @NotBlank(message = "El mensaje es obligatorio")
            String mensaje
    ) {
    }

    @Schema(description = "Resultado de envío de notificación por correo")
    public record EmailResponse(
            @Schema(example = "true") boolean enviado,
            @Schema(example = "cliente@gmail.com") String destinatario,
            @Schema(example = "Correo enviado exitosamente vía Gmail SMTP") String detalle
    ) {
    }
}
