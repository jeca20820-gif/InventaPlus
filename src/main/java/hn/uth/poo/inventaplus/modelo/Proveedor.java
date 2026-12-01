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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Proveedor {
    private int id;
    private String nombre;
    private String telefono;
    private final List<Producto> productos; 

    public Proveedor() {
        this.productos = new ArrayList<>();
    }

    public Proveedor(int id, String nombre, String telefono) throws ReglaNegocioException {
        this();
        this.id = id;
        setNombre(nombre);
        setTelefono(telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ReglaNegocioException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ReglaNegocioException("El nombre del proveedor es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ReglaNegocioException {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new ReglaNegocioException("El teléfono del proveedor es obligatorio.");
        }
        this.telefono = telefono.trim();
    }

    public void agregarProducto(Producto producto) {
        if (producto != null && !productos.contains(producto)) {
            productos.add(producto);
        }
    }

    public List<Producto> getProductos() {
        return Collections.unmodifiableList(productos);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
