package com.supermarket.service;

import com.supermarket.dto.ProductoDtos;
import com.supermarket.exception.BusinessException;
import com.supermarket.exception.ConflictException;
import com.supermarket.exception.ResourceNotFoundException;
import com.supermarket.model.Categoria;
import com.supermarket.model.Producto;
import com.supermarket.model.Proveedor;
import com.supermarket.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;
    private final ProveedorService proveedorService;

    public ProductoService(
            ProductoRepository productoRepository,
            CategoriaService categoriaService,
            ProveedorService proveedorService
    ) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
        this.proveedorService = proveedorService;
    }

    @Transactional(readOnly = true)
    public List<ProductoDtos.Response> findAll(Integer idCategoria, Integer idProveedor, boolean soloStockBajo) {
        List<Producto> list;
        if (soloStockBajo) {
            list = productoRepository.findProductosConStockBajo();
        } else if (idCategoria != null) {
            list = productoRepository.findByCategoriaIdCategoria(idCategoria);
        } else if (idProveedor != null) {
            list = productoRepository.findByProveedorIdProveedor(idProveedor);
        } else {
            list = productoRepository.findAll();
        }
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductoDtos.Response findById(Integer id) {
        return toResponse(getEntity(id));
    }

    @Transactional(readOnly = true)
    public ProductoDtos.Response findByCodigoBarras(String codigoBarras) {
        Producto p = productoRepository.findByCodigoBarras(codigoBarras.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con código de barras: " + codigoBarras));
        return toResponse(p);
    }

    @Transactional
    public ProductoDtos.Response create(ProductoDtos.Request req) {
        String codigo = req.codigoBarras().trim();
        if (productoRepository.existsByCodigoBarras(codigo)) {
            throw new ConflictException("Ya existe un producto con el código de barras: " + codigo);
        }
        Categoria categoria = categoriaService.getEntity(req.idCategoria());
        Proveedor proveedor = proveedorService.getEntity(req.idProveedor());

        Producto entity = new Producto();
        apply(entity, req, codigo, categoria, proveedor);
        return toResponse(productoRepository.save(entity));
    }

    @Transactional
    public ProductoDtos.Response update(Integer id, ProductoDtos.Request req) {
        Producto entity = getEntity(id);
        String codigo = req.codigoBarras().trim();
        productoRepository.findByCodigoBarras(codigo)
                .filter(existing -> !existing.getIdProducto().equals(id))
                .ifPresent(existing -> {
                    throw new ConflictException("Ya existe otro producto con el código de barras: " + codigo);
                });
        Categoria categoria = categoriaService.getEntity(req.idCategoria());
        Proveedor proveedor = proveedorService.getEntity(req.idProveedor());

        apply(entity, req, codigo, categoria, proveedor);
        return toResponse(productoRepository.save(entity));
    }

    @Transactional
    public ProductoDtos.Response adjustStock(Integer id, Integer delta) {
        Producto entity = getEntity(id);
        int nuevoStock = entity.getStockActual() + delta;
        if (nuevoStock < 0) {
            throw new BusinessException(
                    "Stock insuficiente para '" + entity.getNombre() + "'. Disponible: "
                            + entity.getStockActual() + ", ajuste solicitado: " + delta
            );
        }
        entity.setStockActual(nuevoStock);
        return toResponse(productoRepository.save(entity));
    }

    @Transactional
    public void delete(Integer id) {
        Producto entity = getEntity(id);
        productoRepository.delete(entity);
        productoRepository.flush();
    }

    public Producto getEntity(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));
    }

    private void apply(Producto p, ProductoDtos.Request req, String codigo, Categoria categoria, Proveedor proveedor) {
        p.setCodigoBarras(codigo);
        p.setNombre(req.nombre().trim());
        p.setPrecioUnitario(req.precioUnitario());
        p.setStockActual(req.stockActual());
        p.setStockMinimo(req.stockMinimo() != null ? req.stockMinimo() : 5);
        p.setCategoria(categoria);
        p.setProveedor(proveedor);
    }

    private ProductoDtos.Response toResponse(Producto p) {
        return new ProductoDtos.Response(
                p.getIdProducto(),
                p.getCodigoBarras(),
                p.getNombre(),
                p.getPrecioUnitario(),
                p.getStockActual(),
                p.getStockMinimo(),
                p.getStockActual() <= p.getStockMinimo(),
                p.getCategoria().getIdCategoria(),
                p.getCategoria().getNombre(),
                p.getProveedor().getIdProveedor(),
                p.getProveedor().getRazonSocial()
        );
    }
}
