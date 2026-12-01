/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hn.uth.poo.inventaplus.dao;

/**
 *
 * @author Jessica
 */
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface Repositorio<T, ID> {
    void guardar(T entidad) throws SQLException;
    void actualizar(T entidad) throws SQLException;
    void eliminar(ID id) throws SQLException;
    Optional<T> buscarPorId(ID id) throws SQLException;
    List<T> listarTodos() throws SQLException;
}
