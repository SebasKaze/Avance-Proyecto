package com.supermarket.repository;

import com.supermarket.model.Archivo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ArchivoRepository extends JpaRepository<Archivo, Integer> {

    interface ArchivoMetadata {
        Integer getIdArchivo();
        String getNombreOriginal();
        String getTipoContenido();
        Long getTamanoBytes();
        LocalDateTime getFechaSubida();
        Integer getIdProducto();
    }

    @Query("""
            SELECT a.idArchivo AS idArchivo,
                   a.nombreOriginal AS nombreOriginal,
                   a.tipoContenido AS tipoContenido,
                   a.tamanoBytes AS tamanoBytes,
                   a.fechaSubida AS fechaSubida,
                   p.idProducto AS idProducto
            FROM Archivo a
            LEFT JOIN a.producto p
            ORDER BY a.fechaSubida DESC
            """)
    List<ArchivoMetadata> findAllMetadata();

    @Query("""
            SELECT a.idArchivo AS idArchivo,
                   a.nombreOriginal AS nombreOriginal,
                   a.tipoContenido AS tipoContenido,
                   a.tamanoBytes AS tamanoBytes,
                   a.fechaSubida AS fechaSubida,
                   p.idProducto AS idProducto
            FROM Archivo a
            LEFT JOIN a.producto p
            WHERE p.idProducto = :idProducto
            ORDER BY a.fechaSubida DESC
            """)
    List<ArchivoMetadata> findMetadataByProductoId(@Param("idProducto") Integer idProducto);
}
