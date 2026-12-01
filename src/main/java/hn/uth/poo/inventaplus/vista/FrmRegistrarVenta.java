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
import hn.uth.poo.inventaplus.excepciones.ReglaNegocioException;
import hn.uth.poo.inventaplus.modelo.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmRegistrarVenta extends JInternalFrame {
    private final InventaPlusController controller;
    private Venta ventaActual;

    private JComboBox<Producto> cmbProducto;
    private JTextField txtCantidad;
    private JTable tblDetalle;
    private DefaultTableModel modeloDetalle;
    private JLabel lblSubtotal, lblImpuesto, lblTotal;

    public FrmRegistrarVenta(InventaPlusController controller) {
        super("Punto de Venta - Minisúper La Económica", true, true, true, true);
        this.controller = controller;
        this.ventaActual = new Venta();
        setSize(900, 520);
        inicializarUI();
        cargarProductosDisponibles();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.setBorder(BorderFactory.createTitledBorder("Agregar Producto al Carrito"));

        cmbProducto = new JComboBox<>();
        txtCantidad = new JTextField("1", 5);
        JButton btnAgregar = new JButton("Agregar a Venta");
        JButton btnRecargar = new JButton("Refrescar Stock");

        top.add(new JLabel("Producto:"));
        top.add(cmbProducto);
        top.add(new JLabel("Cantidad:"));
        top.add(txtCantidad);
        top.add(btnAgregar);
        top.add(btnRecargar);

        modeloDetalle = new DefaultTableModel(new String[]{
                "Código", "Producto", "Tipo", "Cant.", "Precio Unit. (c/Desc)", "ISV Línea", "Subtotal Línea", "Total Línea"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblDetalle = new JTable(modeloDetalle);

        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));

        JPanel panelTotales = new JPanel(new GridLayout(3, 2, 10, 4));
        lblSubtotal = new JLabel("L. 0.00");
        lblImpuesto = new JLabel("L. 0.00");
        lblTotal = new JLabel("L. 0.00");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 16));

        panelTotales.add(new JLabel("Subtotal:")); panelTotales.add(lblSubtotal);
        panelTotales.add(new JLabel("ISV Total:")); panelTotales.add(lblImpuesto);
        panelTotales.add(new JLabel("TOTAL A PAGAR:")); panelTotales.add(lblTotal);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnQuitar = new JButton("Quitar Ítem");
        JButton btnCancelar = new JButton("Nueva / Limpiar Venta");
        JButton btnConfirmar = new JButton("Confirmar Venta");
        btnConfirmar.setFont(new Font("SansSerif", Font.BOLD, 13));
        panelAcciones.add(btnQuitar);
        panelAcciones.add(btnCancelar);
        panelAcciones.add(btnConfirmar);

        bottom.add(panelTotales, BorderLayout.WEST);
        bottom.add(panelAcciones, BorderLayout.EAST);

        btnRecargar.addActionListener(e -> cargarProductosDisponibles());

        btnAgregar.addActionListener(e -> agregarItem());

        btnQuitar.addActionListener(e -> quitarItem());

        btnCancelar.addActionListener(e -> reiniciarVenta());

        btnConfirmar.addActionListener(e -> finalizarVenta());

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(tblDetalle), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void agregarItem() {
        try {
            Producto seleccionado = (Producto) cmbProducto.getSelectedItem();
            if (seleccionado == null) throw new IllegalArgumentException("Seleccione un producto.");
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());

            int yaEnCarrito = ventaActual.getDetalles().stream()
                    .filter(d -> d.getProducto().getCodigoBarra().equals(seleccionado.getCodigoBarra()))
                    .mapToInt(DetalleVenta::getCantidad)
                    .sum();

            controller.validarItemVenta(seleccionado, cantidad + yaEnCarrito);
            ventaActual.agregarDetalle(seleccionado, cantidad);
            actualizarTablaYTotales();
            txtCantidad.setText("1");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero.", "Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Regla de Negocio", JOptionPane.ERROR_MESSAGE);
        }
    }

private void quitarItem() {
        int fila = tblDetalle.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una fila de la tabla para quitarla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            java.util.List<DetalleVenta> restantes = new java.util.ArrayList<>(ventaActual.getDetalles());
            restantes.remove(fila);
            this.ventaActual = new Venta();
            for (DetalleVenta d : restantes) {
                this.ventaActual.agregarDetalle(d.getProducto(), d.getCantidad());
            }
            actualizarTablaYTotales();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarTablaYTotales() {
        modeloDetalle.setRowCount(0);
        for (DetalleVenta d : ventaActual.getDetalles()) {
            Producto p = d.getProducto();
            modeloDetalle.addRow(new Object[]{
                    p.getCodigoBarra(),
                    p.getNombre(),
                    p.getTipoProducto(),
                    d.getCantidad(),
                    String.format("L. %.2f", d.getPrecioUnitario()),
                    String.format("L. %.2f", d.getImpuesto()),
                    String.format("L. %.2f", d.getSubtotalLinea()),
                    String.format("L. %.2f", d.getTotalLinea())
            });
        }
        lblSubtotal.setText(String.format("L. %.2f", ventaActual.getSubtotal()));
        lblImpuesto.setText(String.format("L. %.2f", ventaActual.getImpuesto()));
        lblTotal.setText(String.format("L. %.2f", ventaActual.getTotal()));
    }

    private void finalizarVenta() {
        try {
            controller.guardarVenta(ventaActual);
            mostrarComprobanteEnPantalla(ventaActual);
            reiniciarVenta();
            cargarProductosDisponibles();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al procesar venta", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarComprobanteEnPantalla(Venta v) {
        StringBuilder sb = new StringBuilder();
        sb.append("=========================================\n");
        sb.append("        MINISÚPER LA ECONÓMICA\n");
        sb.append("        Choloma, Cortés - InventaPlus\n");
        sb.append("=========================================\n");
        sb.append("Comprobante Interno N.°: ").append(v.getNumero()).append("\n");
        sb.append("Fecha: ").append(v.getFecha().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        sb.append("-----------------------------------------\n");
        for (DetalleVenta d : v.getDetalles()) {
            sb.append(String.format("%d x %-22s L. %.2f\n",
                    d.getCantidad(), d.getProducto().getNombre(), d.getTotalLinea()));
        }
        sb.append("-----------------------------------------\n");
        sb.append(String.format("Subtotal:      L. %.2f\n", v.getSubtotal()));
        sb.append(String.format("ISV (15%%):     L. %.2f\n", v.getImpuesto()));
        sb.append(String.format("TOTAL PAGADO:  L. %.2f\n", v.getTotal()));
        sb.append("=========================================\n");
        sb.append("   ¡Gracias por su compra! (Sin valor fiscal)\n");

        JTextArea area = new JTextArea(sb.toString(), 16, 42);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Comprobante de Venta", JOptionPane.INFORMATION_MESSAGE);
    }

    private void reiniciarVenta() {
        this.ventaActual = new Venta();
        actualizarTablaYTotales();
    }

    public final void cargarProductosDisponibles() {
        try {
            cmbProducto.removeAllItems();
            for (Producto p : controller.obtenerProductos()) {
                cmbProducto.addItem(p);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error cargando productos: " + ex.getMessage());
        }
    }
}
