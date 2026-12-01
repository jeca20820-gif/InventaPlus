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
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ProductoPerecedero extends Producto {
    private static final double TASA_ISV = 0.15;
    private static final double TASA_DESCUENTO_PROXIMO = 0.20;
    private LocalDate fechaVencimiento;

    public ProductoPerecedero() {
        super();
    }

    public ProductoPerecedero(String codigoBarra, String nombre, String marca, double precio, int existencia,
                              Categoria categoria, Proveedor proveedor, LocalDate fechaVencimiento) throws ReglaNegocioException {
        super(codigoBarra, nombre, marca, precio, existencia, categoria, proveedor);
        setFechaVencimiento(fechaVencimiento);
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) throws ReglaNegocioException {
        if (fechaVencimiento == null) {
            throw new ReglaNegocioException("Un producto perecedero requiere fecha de vencimiento.");
        }
        this.fechaVencimiento = fechaVencimiento;
    }

    public boolean estaVencido() {
        return fechaVencimiento != null && fechaVencimiento.isBefore(LocalDate.now());
    }

    public boolean esProximoAVencer() {
        if (fechaVencimiento == null || estaVencido()) {
            return false;
        }
        long diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
        return diasRestantes >= 0 && diasRestantes <= 3;
    }

    @Override
    public String getTipoProducto() {
        return "PERECEDERO";
    }

    @Override
    public double calcularDescuento() {
        if (esProximoAVencer()) {
            return getPrecio() * TASA_DESCUENTO_PROXIMO;
        }
        return 0.0;
    }

    @Override
    public double calcularImpuesto() {
        double baseImponible = getPrecio() - calcularDescuento();
        return baseImponible * TASA_ISV;
    }
}
