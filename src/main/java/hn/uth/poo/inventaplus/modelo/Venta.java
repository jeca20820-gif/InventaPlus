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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Venta {
    private int numero;
    private LocalDateTime fecha;
    private final List<DetalleVenta> detalles; 

    public Venta() {
        this.fecha = LocalDateTime.now();
        this.detalles = new ArrayList<>();
    }

    public Venta(int numero, LocalDateTime fecha) {
        this.numero = numero;
        this.fecha = fecha;
        this.detalles = new ArrayList<>();
    }


    public void agregarDetalle(Producto producto, int cantidad) throws ReglaNegocioException {
        DetalleVenta detalle = new DetalleVenta(producto, cantidad);
        this.detalles.add(detalle);
    }

    public void agregarDetalleExistente(DetalleVenta detalle) {
        if (detalle != null) {
            this.detalles.add(detalle);
        }
    }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public List<DetalleVenta> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    public double getSubtotal() {
        return detalles.stream().mapToDouble(DetalleVenta::getSubtotalLinea).sum();
    }

    public double getImpuesto() {
        return detalles.stream().mapToDouble(DetalleVenta::getImpuesto).sum();
    }

    public double getTotal() {
        return getSubtotal() + getImpuesto();
    }
}
