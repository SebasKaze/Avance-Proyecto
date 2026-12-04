package com.supermarket.controller;

import com.supermarket.dto.InfraDtos;
import com.supermarket.model.Archivo;
import com.supermarket.service.ArchivoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/archivos")
@Tag(name = "6. Gestión de Archivos", description = "Subida, consulta de metadatos y descarga persistente de archivos (imágenes de productos, PDFs, comprobantes)")
public class ArchivoController {

    private final ArchivoService archivoService;

    public ArchivoController(ArchivoService archivoService) {
        this.archivoService = archivoService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir un archivo", description = "Almacena el archivo en PostgreSQL (BYTEA) hasta 5 MB. Opcionalmente se puede asociar a un producto.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Archivo almacenado"),
            @ApiResponse(responseCode = "400", description = "Archivo vacío o inválido"),
            @ApiResponse(responseCode = "404", description = "Producto asociado no encontrado"),
            @ApiResponse(responseCode = "413", description = "El archivo supera los 5 MB")
    })
    public ResponseEntity<InfraDtos.ArchivoResponse> subir(
            @Parameter(description = "Archivo a subir (imagen, PDF, etc.)")
            @RequestPart("file") MultipartFile file,
            @Parameter(description = "ID de producto al cual asociar el archivo (opcional)")
            @RequestParam(required = false) Integer idProducto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(archivoService.upload(file, idProducto));
    }

    @GetMapping
    @Operation(summary = "Listar metadatos de archivos", description = "Devuelve los metadatos y la URL de descarga sin cargar el contenido binario.")
    public List<InfraDtos.ArchivoResponse> listar(
            @Parameter(description = "Filtrar archivos asociados a un ID de producto")
            @RequestParam(required = false) Integer idProducto
    ) {
        return archivoService.listMetadata(idProducto);
    }

    @GetMapping("/{id}/descargar")
    @Operation(summary = "Descargar o visualizar archivo por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contenido binario del archivo"),
            @ApiResponse(responseCode = "404", description = "Archivo no encontrado")
    })
    public ResponseEntity<byte[]> descargar(
            @PathVariable Integer id,
            @Parameter(description = "Si es true, fuerza descarga como adjunto; si es false, permite vista previa inline")
            @RequestParam(defaultValue = "false") boolean attachment
    ) {
        Archivo archivo = archivoService.getFileForDownload(id);
        ContentDisposition disposition = (attachment
                ? ContentDisposition.attachment()
                : ContentDisposition.inline())
                .filename(archivo.getNombreOriginal(), StandardCharsets.UTF_8)
                .build();

        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(archivo.getTipoContenido());
        } catch (Exception ex) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .contentLength(archivo.getTamanoBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(archivo.getDatos());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar archivo por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Archivo eliminado"),
            @ApiResponse(responseCode = "404", description = "Archivo no encontrado")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        archivoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
