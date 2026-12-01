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

public class DetalleVenta {
    private int id;
    private Producto producto;
    private int cantidad;
    private double precioUnitario; 
    private double impuesto;       


    DetalleVenta(Producto producto, int cantidad) throws ReglaNegocioException {
        if (producto == null) {
            throw new ReglaNegocioException("El producto del detalle no puede ser nulo.");
        }
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad vendida debe ser mayor a 0.");
        }
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = producto.getPrecio() - producto.calcularDescuento();
        this.impuesto = producto.calcularImpuesto() * cantidad;
    }

    public DetalleVenta(int id, Producto producto, int cantidad, double precioUnitario, double impuesto) {
        this.id = id;
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.impuesto = impuesto;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public double getImpuesto() { return impuesto; }

    public double getSubtotalLinea() {
        return precioUnitario * cantidad;
    }

    public double getTotalLinea() {
        return getSubtotalLinea() + impuesto;
    }
}
