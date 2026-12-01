/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hn.uth.poo.inventaplus.controlador;

/**
 *
 * @author Jessica
 */
import hn.uth.poo.inventaplus.excepciones.ReglaNegocioException;
import hn.uth.poo.inventaplus.integracion.*;
import hn.uth.poo.inventaplus.modelo.*;
import hn.uth.poo.inventaplus.servicio.InventarioService;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class InventaPlusController {
    private final InventarioService servicio;

    public InventaPlusController() {
        this.servicio = new InventarioService();
    }


    public List<Categoria> obtenerCategorias() throws SQLException {
        return servicio.listarCategorias();
    }

    public void crearCategoria(String nombre) throws ReglaNegocioException, SQLException {
        servicio.guardarCategoria(nombre);
    }

    public void editarCategoria(int id, String nombre) throws ReglaNegocioException, SQLException {
        servicio.actualizarCategoria(id, nombre);
    }

    public void borrarCategoria(int id) throws ReglaNegocioException, SQLException {
        servicio.eliminarCategoria(id);
    }


    public List<Proveedor> obtenerProveedores() throws SQLException {
        return servicio.listarProveedores();
    }

    public void crearProveedor(String nombre, String telefono) throws ReglaNegocioException, SQLException {
        servicio.guardarProveedor(nombre, telefono);
    }

    public void editarProveedor(int id, String nombre, String telefono) throws ReglaNegocioException, SQLException {
        servicio.actualizarProveedor(id, nombre, telefono);
    }

    public void borrarProveedor(int id) throws ReglaNegocioException, SQLException {
        servicio.eliminarProveedor(id);
    }


    public List<Producto> obtenerProductos() throws SQLException {
        return servicio.listarProductos();
    }

    public Optional<Producto> buscarProducto(String codigoBarra) throws SQLException {
        return servicio.buscarProductoPorCodigo(codigoBarra);
    }

    public void registrarProducto(String tipo, String codigo, String nombre, String marca,
                                  double precio, int existencia, Categoria cat, Proveedor prov,
                                  LocalDate fechaVencimiento) throws ReglaNegocioException, SQLException {
        Producto producto = construirProductoPolimorfico(tipo, codigo, nombre, marca, precio, existencia, cat, prov, fechaVencimiento);
        servicio.registrarProducto(producto);
    }

    public void actualizarProducto(String tipo, String codigo, String nombre, String marca,
                                   double precio, int existencia, Categoria cat, Proveedor prov,
                                   LocalDate fechaVencimiento) throws ReglaNegocioException, SQLException {
        Producto producto = construirProductoPolimorfico(tipo, codigo, nombre, marca, precio, existencia, cat, prov, fechaVencimiento);
        servicio.actualizarProducto(producto);
    }

    private Producto construirProductoPolimorfico(String tipo, String codigo, String nombre, String marca,
                                                  double precio, int existencia, Categoria cat, Proveedor prov,
                                                  LocalDate fechaVencimiento) throws ReglaNegocioException {
        return switch (tipo) {
            case "GRAVADO" -> new ProductoGravado(codigo, nombre, marca, precio, existencia, cat, prov);
            case "EXENTO" -> new ProductoExento(codigo, nombre, marca, precio, existencia, cat, prov);
            case "PERECEDERO" -> new ProductoPerecedero(codigo, nombre, marca, precio, existencia, cat, prov, fechaVencimiento);
            default -> throw new ReglaNegocioException("Tipo de producto no válido: " + tipo);
        };
    }

    public void borrarProducto(String codigoBarra) throws ReglaNegocioException, SQLException {
        servicio.eliminarProducto(codigoBarra);
    }


    public void registrarEntrada(Proveedor proveedor, Producto producto, int cantidad) throws ReglaNegocioException, SQLException {
        servicio.registrarEntradaMercaderia(proveedor, producto, cantidad);
    }

    public List<EntradaInventario> obtenerEntradas() throws SQLException {
        return servicio.listarEntradas();
    }


    public void validarItemVenta(Producto producto, int cantidad) throws ReglaNegocioException {
        servicio.validarProductoParaVenta(producto, cantidad);
    }

    public void guardarVenta(Venta venta) throws ReglaNegocioException, SQLException {
        servicio.procesarVenta(venta);
    }


    public List<Venta> obtenerVentasDelDia(LocalDate fecha) throws SQLException {
        return servicio.consultarVentasDelDia(fecha);
    }

    public List<Producto> obtenerBajaExistencia(int umbral) throws SQLException {
        return servicio.consultarProductosBajaExistencia(umbral);
    }

    public List<ProductoPerecedero> obtenerProximosAVencer() throws SQLException {
        return servicio.consultarProductosProximosAVencer();
    }


    public ProductoExternoDTO autocompletarDesdeOpenFoodFacts(String codigoBarra) throws ReglaNegocioException {
        return servicio.buscarEnOpenFoodFacts(codigoBarra);
    }

    public CierreCajaDTO prepararCierreDia(LocalDate fecha) throws SQLException {
        return servicio.generarResumenCierreDelDia(fecha);
    }

    public RespuestaRest<CierreCajaDTO> publicarCierrePost(CierreCajaDTO cierre) throws ReglaNegocioException {
        return servicio.enviarCierrePost(cierre);
    }

    public RespuestaRest<CierreCajaDTO> actualizarCierrePut(int id, CierreCajaDTO cierre) throws ReglaNegocioException {
        return servicio.actualizarCierrePut(id, cierre);
    }

    public RespuestaRest<String> eliminarCierreDelete(int id) throws ReglaNegocioException {
        return servicio.eliminarCierreDelete(id);
    }
}