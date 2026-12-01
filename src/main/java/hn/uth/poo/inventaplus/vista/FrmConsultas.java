/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hn.uth.poo.inventaplus.vista;

/**
 *
 * @author Jessica
 */
import hn.uth.poo.inventaplus.controlador.InventaPlusController;
import hn.uth.poo.inventaplus.modelo.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmConsultas extends JInternalFrame {
    private final InventaPlusController controller;
    private DefaultTableModel modVentas, modBajoStock, modVencer;
    private JLabel lblResumenDia;

    public FrmConsultas(InventaPlusController controller) {
        super("Consultas y Reportes Operativos", true, true, true, true);
        this.controller = controller;
        setSize(860, 480);
        inicializarUI();
        cargarTodasLasConsultas();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout(8, 8));

        JButton btnActualizar = new JButton("Actualizar Todos los Listados");
        btnActualizar.addActionListener(e -> cargarTodasLasConsultas());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.add(btnActualizar);

        JTabbedPane tabs = new JTabbedPane();

        
        JPanel pVentas = new JPanel(new BorderLayout());
        modVentas = new DefaultTableModel(new String[]{"N.° Venta", "Fecha y Hora", "Artículos", "Subtotal", "ISV", "Total"}, 0);
        lblResumenDia = new JLabel("Resumen del día: L. 0.00");
        lblResumenDia.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblResumenDia.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        pVentas.add(new JScrollPane(new JTable(modVentas)), BorderLayout.CENTER);
        pVentas.add(lblResumenDia, BorderLayout.SOUTH);

        
        modBajoStock = new DefaultTableModel(new String[]{"Código", "Producto", "Categoría", "Proveedor", "Existencia Actual"}, 0);
        JScrollPane spStock = new JScrollPane(new JTable(modBajoStock));

        
        modVencer = new DefaultTableModel(new String[]{"Código", "Producto", "Existencia", "Fecha Vencimiento", "Días Restantes", "Estado"}, 0);
        JScrollPane spVencer = new JScrollPane(new JTable(modVencer));

        tabs.addTab("1. Ventas del Día (Hoy)", pVentas);
        tabs.addTab("2. Productos con Baja Existencia (≤ 5)", spStock);
        tabs.addTab("3. Perecederos Próximos a Vencer / Vencidos", spVencer);

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    public final void cargarTodasLasConsultas() {
        try {
            
            modVentas.setRowCount(0);
            List<Venta> ventas = controller.obtenerVentasDelDia(LocalDate.now());
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            double totalDia = 0;
            for (Venta v : ventas) {
                totalDia += v.getTotal();
                modVentas.addRow(new Object[]{
                        v.getNumero(),
                        v.getFecha().format(fmt),
                        v.getDetalles().size(),
                        String.format("L. %.2f", v.getSubtotal()),
                        String.format("L. %.2f", v.getImpuesto()),
                        String.format("L. %.2f", v.getTotal())
                });
            }
            lblResumenDia.setText(String.format("Ventas registradas hoy: %d   |   Total recaudado del día: L. %.2f", ventas.size(), totalDia));

            
            modBajoStock.setRowCount(0);
            for (Producto p : controller.obtenerBajaExistencia(5)) {
                modBajoStock.addRow(new Object[]{
                        p.getCodigoBarra(),
                        p.getNombre(),
                        p.getCategoria().getNombre(),
                        p.getProveedor().getNombre(),
                        p.getExistencia()
                });
            }

            
            modVencer.setRowCount(0);
            for (ProductoPerecedero pp : controller.obtenerProximosAVencer()) {
                long dias = ChronoUnit.DAYS.between(LocalDate.now(), pp.getFechaVencimiento());
                String estado = pp.estaVencido() ? "VENCIDO (Bloqueado)" : "PRÓXIMO A VENCER (20% Desc.)";
                modVencer.addRow(new Object[]{
                        pp.getCodigoBarra(),
                        pp.getNombre(),
                        pp.getExistencia(),
                        pp.getFechaVencimiento(),
                        dias,
                        estado
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error ejecutando consultas: " + ex.getMessage());
        }
    }
}