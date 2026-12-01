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

public abstract class Producto implements Facturable {
    private String codigoBarra;
    private String nombre;
    private String marca;
    private double precio;
    private int existencia;
    private Categoria categoria;  
    private Proveedor proveedor;   

    public Producto() {
    }

    public Producto(String codigoBarra, String nombre, String marca, double precio, int existencia,
                    Categoria categoria, Proveedor proveedor) throws ReglaNegocioException {
        setCodigoBarra(codigoBarra);
        setNombre(nombre);
        setMarca(marca);
        setPrecio(precio);
        setExistencia(existencia);
        setCategoria(categoria);
        setProveedor(proveedor);
    }

    public abstract String getTipoProducto();

    public String getCodigoBarra() {
        return codigoBarra;
    }

    public void setCodigoBarra(String codigoBarra) throws ReglaNegocioException {
        if (codigoBarra == null || codigoBarra.trim().isEmpty()) {
            throw new ReglaNegocioException("El código de barras es obligatorio.");
        }
        this.codigoBarra = codigoBarra.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ReglaNegocioException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ReglaNegocioException("El nombre del producto es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = (marca == null || marca.trim().isEmpty()) ? "Genérica" : marca.trim();
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) throws ReglaNegocioException {
        if (precio <= 0) {
            throw new ReglaNegocioException("El precio del producto debe ser mayor a 0.");
        }
        this.precio = precio;
    }

    public int getExistencia() {
        return existencia;
    }

    public void setExistencia(int existencia) throws ReglaNegocioException {
        if (existencia < 0) {
            throw new ReglaNegocioException("La existencia no puede ser negativa.");
        }
        this.existencia = existencia;
    }

    public void aumentarExistencia(int cantidad) throws ReglaNegocioException {
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad de entrada debe ser mayor a 0.");
        }
        this.existencia += cantidad;
    }

    public void descontarExistencia(int cantidad) throws ReglaNegocioException {
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad a vender debe ser mayor a 0.");
        }
        if (cantidad > this.existencia) {
            throw new ReglaNegocioException("Stock insuficiente para '" + nombre + "'. Disponible: " + existencia);
        }
        this.existencia -= cantidad;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) throws ReglaNegocioException {
        if (categoria == null) {
            throw new ReglaNegocioException("Debe seleccionar una categoría válida.");
        }
        this.categoria = categoria;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) throws ReglaNegocioException {
        if (proveedor == null) {
            throw new ReglaNegocioException("Debe seleccionar un proveedor válido.");
        }
        this.proveedor = proveedor;
    }

    @Override
    public double calcularDescuento() {
        return 0.0; 
    }

    @Override
    public double calcularPrecioFinal() {
        return (getPrecio() - calcularDescuento()) + calcularImpuesto();
    }

    @Override
    public String toString() {
        return codigoBarra + " - " + nombre + " (L. " + String.format("%.2f", calcularPrecioFinal()) + ")";
    }
}