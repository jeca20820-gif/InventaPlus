/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hn.uth.poo.inventaplus.servicio;

/**
 *
 * @author Jessica
 */
import hn.uth.poo.inventaplus.dao.*;
import hn.uth.poo.inventaplus.excepciones.ReglaNegocioException;
import hn.uth.poo.inventaplus.integracion.*;
import hn.uth.poo.inventaplus.modelo.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class InventarioService {
    private final CategoriaDAO categoriaDAO;
    private final ProveedorDAO proveedorDAO;
    private final ProductoDAO productoDAO;
    private final EntradaInventarioDAO entradaDAO;
    private final VentaDAO ventaDAO;
    private final ClienteRestService restService;

    public InventarioService() {
        this.categoriaDAO = new CategoriaDAO();
        this.proveedorDAO = new ProveedorDAO();
        this.productoDAO = new ProductoDAO();
        this.entradaDAO = new EntradaInventarioDAO();
        this.ventaDAO = new VentaDAO();
        this.restService = new ClienteRestService();
    }

    public List<Categoria> listarCategorias() throws SQLException {
        return categoriaDAO.listarTodos();
    }

    public void guardarCategoria(String nombre) throws ReglaNegocioException, SQLException {
        Categoria cat = new Categoria(0, nombre);
        categoriaDAO.guardar(cat);
    }

    public void actualizarCategoria(int id, String nombre) throws ReglaNegocioException, SQLException {
        if (id <= 0) throw new ReglaNegocioException("Seleccione una categoría válida para editar.");
        Categoria cat = new Categoria(id, nombre);
        categoriaDAO.actualizar(cat);
    }

    public void eliminarCategoria(int id) throws ReglaNegocioException, SQLException {
        if (categoriaDAO.tieneProductosAsociados(id)) {
            throw new ReglaNegocioException("No se puede eliminar la categoría porque tiene productos asociados.");
        }
        categoriaDAO.eliminar(id);
    }

    public List<Proveedor> listarProveedores() throws SQLException {
        return proveedorDAO.listarTodos();
    }

    public void guardarProveedor(String nombre, String telefono) throws ReglaNegocioException, SQLException {
        Proveedor prov = new Proveedor(0, nombre, telefono);
        proveedorDAO.guardar(prov);
    }

    public void actualizarProveedor(int id, String nombre, String telefono) throws ReglaNegocioException, SQLException {
        if (id <= 0) throw new ReglaNegocioException("Seleccione un proveedor válido para editar.");
        Proveedor prov = new Proveedor(id, nombre, telefono);
        proveedorDAO.actualizar(prov);
    }

    public void eliminarProveedor(int id) throws ReglaNegocioException, SQLException {
        if (proveedorDAO.tieneProductosAsociados(id)) {
            throw new ReglaNegocioException("No se puede eliminar el proveedor porque tiene productos asociados.");
        }
        proveedorDAO.eliminar(id);
    }

    public List<Producto> listarProductos() throws SQLException {
        return productoDAO.listarTodos();
    }

    public Map<String, Producto> obtenerMapaProductosPorCodigo() throws SQLException {
        return productoDAO.listarTodos().stream()
                .collect(Collectors.toMap(Producto::getCodigoBarra, Function.identity(), (a, b) -> a));
    }

    public Optional<Producto> buscarProductoPorCodigo(String codigoBarra) throws SQLException {
        Map<String, Producto> mapa = obtenerMapaProductosPorCodigo();
        return Optional.ofNullable(mapa.get(codigoBarra.trim()));
    }

    public void registrarProducto(Producto producto) throws ReglaNegocioException, SQLException {
        if (productoDAO.buscarPorId(producto.getCodigoBarra()).isPresent()) {
            throw new ReglaNegocioException("Ya existe un producto registrado con el código: " + producto.getCodigoBarra());
        }
        productoDAO.guardar(producto);
    }

    public void actualizarProducto(Producto producto) throws ReglaNegocioException, SQLException {
        if (productoDAO.buscarPorId(producto.getCodigoBarra()).isEmpty()) {
            throw new ReglaNegocioException("No existe un producto con código: " + producto.getCodigoBarra());
        }
        productoDAO.actualizar(producto);
    }

    public void eliminarProducto(String codigoBarra) throws ReglaNegocioException, SQLException {
        if (productoDAO.apareceEnVentas(codigoBarra)) {
            throw new ReglaNegocioException("No se puede eliminar el producto porque ya aparece registrado en una o más ventas.");
        }
        productoDAO.eliminar(codigoBarra);
    }

    public void registrarEntradaMercaderia(Proveedor proveedor, Producto producto, int cantidad)
            throws ReglaNegocioException, SQLException {
        EntradaInventario entrada = new EntradaInventario(0, proveedor, producto, cantidad, LocalDateTime.now());
        entradaDAO.registrarEntradaTransaccional(entrada);
        producto.aumentarExistencia(cantidad);
    }

    public List<EntradaInventario> listarEntradas() throws SQLException {
        return entradaDAO.listarTodas();
    }

    public void validarProductoParaVenta(Producto producto, int cantidadSolicitada) throws ReglaNegocioException {
        if (producto == null) {
            throw new ReglaNegocioException("Debe seleccionar un producto válido.");
        }
        if (cantidadSolicitada <= 0) {
            throw new ReglaNegocioException("La cantidad a vender debe ser mayor a cero.");
        }
        if (producto instanceof ProductoPerecedero perecedero && perecedero.estaVencido()) {
            throw new ReglaNegocioException("PROHIBIDO VENDER: El producto '" + producto.getNombre()
                    + "' venció el " + perecedero.getFechaVencimiento() + ".");
        }
        if (cantidadSolicitada > producto.getExistencia()) {
            throw new ReglaNegocioException("Stock insuficiente para '" + producto.getNombre()
                    + "'. Disponible: " + producto.getExistencia() + ", solicitado: " + cantidadSolicitada + ".");
        }
    }

    public void procesarVenta(Venta venta) throws ReglaNegocioException, SQLException {
        if (venta == null || venta.getDetalles().isEmpty()) {
            throw new ReglaNegocioException("Debe agregar al menos un producto a la venta.");
        }

        Map<String, Producto> inventarioActual = obtenerMapaProductosPorCodigo();
        for (DetalleVenta det : venta.getDetalles()) {
            Producto prodBd = inventarioActual.get(det.getProducto().getCodigoBarra());
            if (prodBd == null) {
                throw new ReglaNegocioException("El producto " + det.getProducto().getCodigoBarra() + " ya no existe.");
            }
            validarProductoParaVenta(prodBd, det.getCantidad());
        }

        ventaDAO.registrarVentaTransaccional(venta);
    }

    public List<Venta> consultarVentasDelDia(LocalDate fecha) throws SQLException {
        return ventaDAO.listarVentasPorFecha(fecha);
    }

    public List<Producto> consultarProductosBajaExistencia(int umbralMinimo) throws SQLException {
        return productoDAO.listarTodos().stream()
                .filter(p -> p.getExistencia() <= umbralMinimo)
                .sorted(Comparator.comparingInt(Producto::getExistencia))
                .collect(Collectors.toList());
    }

    public List<ProductoPerecedero> consultarProductosProximosAVencer() throws SQLException {
        return productoDAO.listarTodos().stream()
                .filter(p -> p instanceof ProductoPerecedero)
                .map(p -> (ProductoPerecedero) p)
                .filter(p -> p.esProximoAVencer() || p.estaVencido())
                .sorted(Comparator.comparing(ProductoPerecedero::getFechaVencimiento))
                .collect(Collectors.toList());
    }


    public ProductoExternoDTO buscarEnOpenFoodFacts(String codigoBarra) throws ReglaNegocioException {
        return restService.consultarProductoPorCodigo(codigoBarra);
    }

    public CierreCajaDTO generarResumenCierreDelDia(LocalDate fecha) throws SQLException {
        List<Venta> ventas = consultarVentasDelDia(fecha);
        double subtotal = ventas.stream().mapToDouble(Venta::getSubtotal).sum();
        double impuesto = ventas.stream().mapToDouble(Venta::getImpuesto).sum();
        double total = ventas.stream().mapToDouble(Venta::getTotal).sum();
        return new CierreCajaDTO(fecha.toString(), ventas.size(), subtotal, impuesto, total, "CERRADO");
    }

    public RespuestaRest<CierreCajaDTO> enviarCierrePost(CierreCajaDTO cierre) throws ReglaNegocioException {
        return restService.publicarCierrePost(cierre);
    }

    public RespuestaRest<CierreCajaDTO> actualizarCierrePut(int idPost, CierreCajaDTO cierre) throws ReglaNegocioException {
        return restService.actualizarCierrePut(idPost, cierre);
    }

    public RespuestaRest<String> eliminarCierreDelete(int idPost) throws ReglaNegocioException {
        return restService.eliminarCierreDelete(idPost);
    }
}
