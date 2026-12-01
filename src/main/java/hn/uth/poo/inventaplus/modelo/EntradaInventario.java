/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hn.uth.poo.inventaplus.modelo;

/**
 *
 * @author Jessica
 */
import hn.uth.poo.inventaplus.excepciones.ReglaNegocioException;
import java.time.LocalDateTime;

public class EntradaInventario {
    private int id;
    private Proveedor proveedor;
    private Producto producto;
    private int cantidad;
    private LocalDateTime fecha;

    public EntradaInventario() {
        this.fecha = LocalDateTime.now();
    }

    public EntradaInventario(int id, Proveedor proveedor, Producto producto, int cantidad, LocalDateTime fecha)
            throws ReglaNegocioException {
        this.id = id;
        setProveedor(proveedor);
        setProducto(producto);
        setCantidad(cantidad);
        this.fecha = (fecha != null) ? fecha : LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Proveedor getProveedor() { return proveedor; }
    public void setProveedor(Proveedor proveedor) throws ReglaNegocioException {
        if (proveedor == null) {
            throw new ReglaNegocioException("Debe especificar un proveedor para la entrada.");
        }
        this.proveedor = proveedor;
    }

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) throws ReglaNegocioException {
        if (producto == null) {
            throw new ReglaNegocioException("Debe especificar un producto para la entrada.");
        }
        this.producto = producto;
    }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) throws ReglaNegocioException {
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad de entrada debe ser mayor a 0.");
        }
        this.cantidad = cantidad;
    }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
}
