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

public class ProductoExento extends Producto {

    public ProductoExento() {
        super();
    }

    public ProductoExento(String codigoBarra, String nombre, String marca, double precio, int existencia,
                          Categoria categoria, Proveedor proveedor) throws ReglaNegocioException {
        super(codigoBarra, nombre, marca, precio, existencia, categoria, proveedor);
    }

    @Override
    public String getTipoProducto() {
        return "EXENTO";
    }

    @Override
    public double calcularImpuesto() {
        return 0.0;
    }
}
