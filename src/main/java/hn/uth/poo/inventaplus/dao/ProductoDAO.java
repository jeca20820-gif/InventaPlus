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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductoDAO implements Repositorio<Producto, String> {

    private static final String SELECT_BASE = """
            SELECT p.codigo_barra, p.nombre, p.marca, p.precio, p.existencia,
                   p.tipo_producto, p.fecha_vencimiento,
                   c.id AS cat_id, c.nombre AS cat_nombre,
                   pr.id AS prov_id, pr.nombre AS prov_nombre, pr.telefono AS prov_tel
            FROM producto p
            INNER JOIN categoria c ON p.id_categoria = c.id
            INNER JOIN proveedor pr ON p.id_proveedor = pr.id
            """;

    @Override
    public void guardar(Producto p) throws SQLException {
        String sql = """
                INSERT INTO producto (codigo_barra, nombre, marca, precio, existencia,
                                      tipo_producto, fecha_vencimiento, id_categoria, id_proveedor)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getCodigoBarra());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getMarca());
            ps.setDouble(4, p.getPrecio());
            ps.setInt(5, p.getExistencia());
            ps.setString(6, p.getTipoProducto());
            if (p instanceof ProductoPerecedero perecedero) {
                ps.setString(7, perecedero.getFechaVencimiento().toString());
            } else {
                ps.setNull(7, Types.VARCHAR);
            }
            ps.setInt(8, p.getCategoria().getId());
            ps.setInt(9, p.getProveedor().getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(Producto p) throws SQLException {
        String sql = """
                UPDATE producto
                SET nombre = ?, marca = ?, precio = ?, existencia = ?,
                    tipo_producto = ?, fecha_vencimiento = ?, id_categoria = ?, id_proveedor = ?
                WHERE codigo_barra = ?
                """;
        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getMarca());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getExistencia());
            ps.setString(5, p.getTipoProducto());
            if (p instanceof ProductoPerecedero perecedero) {
                ps.setString(6, perecedero.getFechaVencimiento().toString());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            ps.setInt(7, p.getCategoria().getId());
            ps.setInt(8, p.getProveedor().getId());
            ps.setString(9, p.getCodigoBarra());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(String codigoBarra) throws SQLException {
        String sql = "DELETE FROM producto WHERE codigo_barra = ?";
        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoBarra);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Producto> buscarPorId(String codigoBarra) throws SQLException {
        String sql = SELECT_BASE + " WHERE p.codigo_barra = ?";
        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoBarra);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Producto> listarTodos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY p.nombre ASC";
        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public boolean apareceEnVentas(String codigoBarra) throws SQLException {
        String sql = "SELECT COUNT(*) FROM detalle_venta WHERE codigo_barra_producto = ?";
        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoBarra);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        try {
            Categoria cat = new Categoria(rs.getInt("cat_id"), rs.getString("cat_nombre"));
            Proveedor prov = new Proveedor(rs.getInt("prov_id"), rs.getString("prov_nombre"), rs.getString("prov_tel"));

            String codigo = rs.getString("codigo_barra");
            String nombre = rs.getString("nombre");
            String marca = rs.getString("marca");
            double precio = rs.getDouble("precio");
            int existencia = rs.getInt("existencia");
            String tipo = rs.getString("tipo_producto");

            Producto producto = switch (tipo) {
                case "GRAVADO" -> new ProductoGravado(codigo, nombre, marca, precio, existencia, cat, prov);
                case "EXENTO" -> new ProductoExento(codigo, nombre, marca, precio, existencia, cat, prov);
                case "PERECEDERO" -> {
                    String fechaStr = rs.getString("fecha_vencimiento");
                    LocalDate fechaVenc = (fechaStr != null) ? LocalDate.parse(fechaStr) : LocalDate.now();
                    yield new ProductoPerecedero(codigo, nombre, marca, precio, existencia, cat, prov, fechaVenc);
                }
                default -> throw new SQLException("Tipo de producto desconocido: " + tipo);
            };
            prov.agregarProducto(producto);
            return producto;
        } catch (ReglaNegocioException e) {
            throw new SQLException("Error al mapear producto desde BD: " + e.getMessage(), e);
        }
    }
}
