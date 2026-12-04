package com.supermarket.service;

import com.supermarket.dto.VentaDtos;
import com.supermarket.exception.BusinessException;
import com.supermarket.exception.ResourceNotFoundException;
import com.supermarket.model.Cliente;
import com.supermarket.model.DetalleVenta;
import com.supermarket.model.Producto;
import com.supermarket.model.Venta;
import com.supermarket.repository.ProductoRepository;
import com.supermarket.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

@Service
public class VentaService {

    private static final BigDecimal TASA_IVA = new BigDecimal("0.16");

    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final ClienteService clienteService;
    private final EmailService emailService;

    public VentaService(
            VentaRepository ventaRepository,
            ProductoRepository productoRepository,
            ClienteService clienteService,
            EmailService emailService
    ) {
        this.ventaRepository = ventaRepository;
        this.productoRepository = productoRepository;
        this.clienteService = clienteService;
        this.emailService = emailService;
    }

    @Transactional(readOnly = true)
    public List<VentaDtos.Response> findAll(Integer idCliente) {
        List<Venta> ventas = (idCliente != null)
                ? ventaRepository.findByClienteIdClienteOrderByFechaRegistroDesc(idCliente)
                : ventaRepository.findAllByOrderByFechaRegistroDesc();
        return ventas.stream().map(v -> toResponse(v, false)).toList();
    }

    @Transactional(readOnly = true)
    public VentaDtos.Response findById(Integer id) {
        Venta v = ventaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con ID: " + id));
        return toResponse(v, false);
    }

    @Transactional(readOnly = true)
    public VentaDtos.Response findByFolio(String folio) {
        Venta v = ventaRepository.findByFolio(folio.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con folio: " + folio));
        return toResponse(v, false);
    }

    @Transactional
    public VentaDtos.Response create(VentaDtos.CreateRequest req) {
        Cliente cliente = clienteService.getEntity(req.idCliente());

        Venta venta = new Venta();
        venta.setCliente(cliente);
        venta.setMetodoPago(req.metodoPago());
        venta.setFechaRegistro(LocalDateTime.now());
        venta.setFolio(generarSiguienteFolio());

        BigDecimal subtotal = BigDecimal.ZERO;
        List<Producto> productosStockBajo = new ArrayList<>();

        for (VentaDtos.ItemRequest item : req.detalles()) {
            Producto producto = productoRepository.findById(item.idProducto())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Producto no encontrado con ID: " + item.idProducto()));

            if (producto.getStockActual() < item.cantidad()) {
                throw new BusinessException(
                        "Stock insuficiente para '" + producto.getNombre() + "'. Disponible: "
                                + producto.getStockActual() + ", solicitado: " + item.cantidad());
            }

            // Descuento de inventario
            producto.setStockActual(producto.getStockActual() - item.cantidad());
            productoRepository.save(producto);

            if (producto.getStockActual() <= producto.getStockMinimo()) {
                productosStockBajo.add(producto);
            }

            // Precio histórico congelado al momento de la venta
            BigDecimal precioCongelado = producto.getPrecioUnitario();
            BigDecimal importe = precioCongelado
                    .multiply(BigDecimal.valueOf(item.cantidad()))
                    .setScale(2, RoundingMode.HALF_UP);

            DetalleVenta detalle = new DetalleVenta();
            detalle.setProducto(producto);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(precioCongelado);
            detalle.setImporte(importe);
            venta.addDetalle(detalle);

            subtotal = subtotal.add(importe);
        }

        BigDecimal iva = subtotal.multiply(TASA_IVA).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(iva).setScale(2, RoundingMode.HALF_UP);

        venta.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        venta.setIva(iva);
        venta.setTotal(total);

        Venta guardada = ventaRepository.save(venta);

        // Notificaciones SMTP (no revierten la transacción si fallan)
        boolean correoEnviado = emailService.sendVentaReceiptSafely(guardada);
        emailService.sendLowStockAlertSafely(productosStockBajo);

        return toResponse(guardada, correoEnviado);
    }

    @Transactional
    public void delete(Integer id) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con ID: " + id));
        // Al eliminar la venta, las partidas se eliminan en cascada (ON DELETE CASCADE)
        ventaRepository.delete(venta);
    }

    private String generarSiguienteFolio() {
        int nextSeq = ventaRepository.findMaxIdVenta() + 1;
        String candidato;
        do {
            candidato = String.format("V-%d-%04d", Year.now().getValue(), nextSeq);
            nextSeq++;
        } while (ventaRepository.findByFolio(candidato).isPresent());
        return candidato;
    }

    private VentaDtos.Response toResponse(Venta v, boolean correoEnviado) {
        List<VentaDtos.DetalleResponse> detalles = v.getDetalles().stream()
                .map(d -> new VentaDtos.DetalleResponse(
                        d.getIdDetalle(),
                        d.getProducto().getIdProducto(),
                        d.getProducto().getNombre(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getImporte()
                ))
                .toList();

        return new VentaDtos.Response(
                v.getIdVenta(),
                v.getFolio(),
                v.getFechaRegistro(),
                v.getSubtotal(),
                v.getIva(),
                v.getTotal(),
                v.getMetodoPago(),
                v.getCliente().getIdCliente(),
                v.getCliente().getNombreCompleto(),
                v.getCliente().getEmail(),
                correoEnviado,
                detalles
        );
    }
}
