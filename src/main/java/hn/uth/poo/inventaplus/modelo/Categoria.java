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

public class Categoria {
    private int id;
    private String nombre;

    public Categoria() {
    }

    public Categoria(int id, String nombre) throws ReglaNegocioException {
        this.id = id;
        setNombre(nombre);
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
            throw new ReglaNegocioException("El nombre de la categoría es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return nombre;
    }
}