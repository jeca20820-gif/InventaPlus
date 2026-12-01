/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hn.uth.poo.inventaplus.dao;

/**
 *
 * @author Jessica
 */
import hn.uth.poo.inventaplus.conexion.ConexionSQLite;
import hn.uth.poo.inventaplus.excepciones.ReglaNegocioException;
import hn.uth.poo.inventaplus.modelo.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class EntradaInventarioDAO {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final ProveedorDAO proveedorDAO = new ProveedorDAO();

    public void registrarEntradaTransaccional(EntradaInventario entrada) throws SQLException {
        String sqlInsert = "INSERT INTO entrada_inventario (id_proveedor, codigo_barra_producto, cantidad, fecha) VALUES (?, ?, ?, ?)";
        String sqlUpdateStock = "UPDATE producto SET existencia = existencia + ? WHERE codigo_barra = ?";

        Connection conn = null;
        try {
            conn = ConexionSQLite.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psStock = conn.prepareStatement(sqlUpdateStock)) {

                psInsert.setInt(1, entrada.getProveedor().getId());
                psInsert.setString(2, entrada.getProducto().getCodigoBarra());
                psInsert.setInt(3, entrada.getCantidad());
                psInsert.setString(4, entrada.getFecha().format(FORMATO_FECHA));
                psInsert.executeUpdate();

                try (ResultSet rs = psInsert.getGeneratedKeys()) {
                    if (rs.next()) {
                        entrada.setId(rs.getInt(1));
                    }
                }

                psStock.setInt(1, entrada.getCantidad());
                psStock.setString(2, entrada.getProducto().getCodigoBarra());
                int filas = psStock.executeUpdate();
                if (filas == 0) {
                    throw new SQLException("No se pudo actualizar la existencia del producto.");
                }
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rbEx) {
                    ex.addSuppressed(rbEx);
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<EntradaInventario> listarTodas() throws SQLException {
        List<EntradaInventario> lista = new ArrayList<>();
        String sql = "SELECT id, id_proveedor, codigo_barra_producto, cantidad, fecha FROM entrada_inventario ORDER BY id DESC";
        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Proveedor prov = proveedorDAO.buscarPorId(rs.getInt("id_proveedor")).orElse(null);
                Producto prod = productoDAO.buscarPorId(rs.getString("codigo_barra_producto")).orElse(null);
                if (prov != null && prod != null) {
                    LocalDateTime fecha = LocalDateTime.parse(rs.getString("fecha"), FORMATO_FECHA);
                    try {
                        lista.add(new EntradaInventario(rs.getInt("id"), prov, prod, rs.getInt("cantidad"), fecha));
                    } catch (ReglaNegocioException e) {
                        throw new SQLException(e.getMessage(), e);
                    }
                }
            }
        }
        return lista;
    }
}