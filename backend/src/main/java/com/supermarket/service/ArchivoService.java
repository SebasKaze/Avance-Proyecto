package com.supermarket.service;

import com.supermarket.dto.InfraDtos;
import com.supermarket.exception.BusinessException;
import com.supermarket.exception.ResourceNotFoundException;
import com.supermarket.model.Archivo;
import com.supermarket.model.Producto;
import com.supermarket.repository.ArchivoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ArchivoService {

    private final ArchivoRepository archivoRepository;
    private final ProductoService productoService;

    public ArchivoService(ArchivoRepository archivoRepository, ProductoService productoService) {
        this.archivoRepository = archivoRepository;
        this.productoService = productoService;
    }

    @Transactional
    public InfraDtos.ArchivoResponse upload(MultipartFile file, Integer idProducto) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Debes adjuntar un archivo no vacío.");
        }

        Producto producto = (idProducto != null) ? productoService.getEntity(idProducto) : null;

        try {
            Archivo archivo = new Archivo();
            String nombre = file.getOriginalFilename();
            archivo.setNombreOriginal((nombre != null && !nombre.isBlank()) ? nombre : "archivo_sin_nombre");
            archivo.setTipoContenido(
                    file.getContentType() != null ? file.getContentType() : "application/octet-stream");
            archivo.setTamanoBytes(file.getSize());
            archivo.setDatos(file.getBytes());
            archivo.setFechaSubida(LocalDateTime.now());
            archivo.setProducto(producto);

            Archivo guardado = archivoRepository.save(archivo);
            return new InfraDtos.ArchivoResponse(
                    guardado.getIdArchivo(),
                    guardado.getNombreOriginal(),
                    guardado.getTipoContenido(),
                    guardado.getTamanoBytes(),
                    guardado.getFechaSubida(),
                    producto != null ? producto.getIdProducto() : null,
                    "/api/archivos/" + guardado.getIdArchivo() + "/descargar"
            );
        } catch (IOException ex) {
            throw new BusinessException("Error al leer el archivo enviado: " + ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<InfraDtos.ArchivoResponse> listMetadata(Integer idProducto) {
        List<ArchivoRepository.ArchivoMetadata> rows = (idProducto != null)
                ? archivoRepository.findMetadataByProductoId(idProducto)
                : archivoRepository.findAllMetadata();

        return rows.stream()
                .map(m -> new InfraDtos.ArchivoResponse(
                        m.getIdArchivo(),
                        m.getNombreOriginal(),
                        m.getTipoContenido(),
                        m.getTamanoBytes(),
                        m.getFechaSubida(),
                        m.getIdProducto(),
                        "/api/archivos/" + m.getIdArchivo() + "/descargar"
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public Archivo getFileForDownload(Integer idArchivo) {
        return archivoRepository.findById(idArchivo)
                .orElseThrow(() -> new ResourceNotFoundException("Archivo no encontrado con ID: " + idArchivo));
    }

    @Transactional
    public void delete(Integer idArchivo) {
        Archivo archivo = getFileForDownload(idArchivo);
        archivoRepository.delete(archivo);
    }
}
