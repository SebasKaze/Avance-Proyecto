package com.supermarket.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "SuperMarket Express API",
                version = "1.0.0",
                description = "API REST del Sistema de Gestión de Inventario y Ventas para Supermercado (IPN - ESCOM, Grupo 7CM2). "
                        + "Incluye gestión transaccional de ventas, inventario, catálogos, almacenamiento persistente de archivos en PostgreSQL (Supabase) y envío de correos mediante Gmail SMTP.",
                contact = @Contact(
                        name = "Equipo SuperMarket Express - ESCOM IPN"
                )
        )
)
public class OpenApiConfig {
}
