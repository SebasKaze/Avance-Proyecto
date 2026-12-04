package com.supermarket.controller;

import com.supermarket.dto.InfraDtos;
import com.supermarket.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notificaciones")
@Tag(name = "7. Notificaciones (Gmail SMTP)", description = "Envío de correos electrónicos mediante SMTP de Gmail")
public class NotificacionController {

    private final EmailService emailService;

    public NotificacionController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/correo")
    @Operation(
            summary = "Enviar correo de prueba o notificación manual",
            description = "Envía un correo electrónico en formato HTML utilizando las credenciales SMTP de Gmail configuradas en el servidor."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Correo enviado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o credenciales SMTP no configuradas")
    })
    public InfraDtos.EmailResponse enviarCorreo(@Valid @RequestBody InfraDtos.EmailRequest request) {
        return emailService.sendCustomEmail(request);
    }
}
