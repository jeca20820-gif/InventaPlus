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
import hn.uth.poo.inventaplus.modelo.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ProductoDAO productoDAO = new ProductoDAO();

    public void registrarVentaTransaccional(Venta venta) throws SQLException {
        String sqlVenta = "INSERT INTO venta (fecha, subtotal, impuesto, total) VALUES (?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO detalle_venta (numero_venta, codigo_barra_producto, cantidad, precio_unitario, impuesto) VALUES (?, ?, ?, ?, ?)";
        String sqlDescontar = "UPDATE producto SET existencia = existencia - ? WHERE codigo_barra = ? AND existencia >= ?";

        Connection conn = null;
        try {
            conn = ConexionSQLite.obtenerConexion();
            conn.setAutoCommit(false); 


            try (PreparedStatement psVenta = conn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                psVenta.setString(1, venta.getFecha().format(FORMATO_FECHA));
                psVenta.setDouble(2, venta.getSubtotal());
                psVenta.setDouble(3, venta.getImpuesto());
                psVenta.setDouble(4, venta.getTotal());
                psVenta.executeUpdate();

                try (ResultSet rs = psVenta.getGeneratedKeys()) {
                    if (rs.next()) {
                        venta.setNumero(rs.getInt(1));
                    }
                }
            }


            try (PreparedStatement psDet = conn.prepareStatement(sqlDetalle);
                 PreparedStatement psStock = conn.prepareStatement(sqlDescontar)) {

                for (DetalleVenta det : venta.getDetalles()) {
                    psDet.setInt(1, venta.getNumero());
                    psDet.setString(2, det.getProducto().getCodigoBarra());
                    psDet.setInt(3, det.getCantidad());
                    psDet.setDouble(4, det.getPrecioUnitario());
                    psDet.setDouble(5, det.getImpuesto());
                    psDet.executeUpdate();

                    psStock.setInt(1, det.getCantidad());
                    psStock.setString(2, det.getProducto().getCodigoBarra());
                    psStock.setInt(3, det.getCantidad());
                    int actualizado = psStock.executeUpdate();
                    if (actualizado == 0) {
                        throw new SQLException("Stock insuficiente en base de datos para: " + det.getProducto().getNombre());
                    }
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

    public List<Venta> listarVentasPorFecha(LocalDate fechaBuscada) throws SQLException {
        List<Venta> ventas = new ArrayList<>();
        String sql = "SELECT numero, fecha, subtotal, impuesto, total FROM venta WHERE date(fecha) = ? ORDER BY numero DESC";
        String sqlDetalles = "SELECT id, codigo_barra_producto, cantidad, precio_unitario, impuesto FROM detalle_venta WHERE numero_venta = ?";

        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fechaBuscada.toString());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int num = rs.getInt("numero");
                    LocalDateTime fechaHora = LocalDateTime.parse(rs.getString("fecha"), FORMATO_FECHA);
                    Venta venta = new Venta(num, fechaHora);

                    try (PreparedStatement psDet = conn.prepareStatement(sqlDetalles)) {
                        psDet.setInt(1, num);
                        try (ResultSet rsDet = psDet.executeQuery()) {
                            while (rsDet.next()) {
                                Producto prod = productoDAO.buscarPorId(rsDet.getString("codigo_barra_producto")).orElse(null);
                                if (prod != null) {
                                    DetalleVenta dv = new DetalleVenta(
                                            rsDet.getInt("id"),
                                            prod,
                                            rsDet.getInt("cantidad"),
                                            rsDet.getDouble("precio_unitario"),
                                            rsDet.getDouble("impuesto")
                                    );
                                    venta.agregarDetalleExistente(dv);
                                }
                            }
                        }
                    }
                    ventas.add(venta);
                }
            }
        }
        return ventas;
    }
}