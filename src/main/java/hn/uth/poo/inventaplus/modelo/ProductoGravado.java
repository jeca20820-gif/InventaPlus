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

public class ProductoGravado extends Producto {
    private static final double TASA_ISV = 0.15;

    public ProductoGravado() {
        super();
    }

    public ProductoGravado(String codigoBarra, String nombre, String marca, double precio, int existencia,
                           Categoria categoria, Proveedor proveedor) throws ReglaNegocioException {
        super(codigoBarra, nombre, marca, precio, existencia, categoria, proveedor);
    }

    @Override
    public String getTipoProducto() {
        return "GRAVADO";
    }

    @Override
    public double calcularImpuesto() {
        return getPrecio() * TASA_ISV;
    }
}
