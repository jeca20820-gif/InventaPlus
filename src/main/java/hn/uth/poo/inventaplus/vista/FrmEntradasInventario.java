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
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmEntradasInventario extends JInternalFrame {
    private final InventaPlusController controller;
    private JComboBox<Proveedor> cmbProveedor;
    private JComboBox<Producto> cmbProducto;
    private JTextField txtCantidad;
    private JTable tblEntradas;
    private DefaultTableModel modeloTabla;

    public FrmEntradasInventario(InventaPlusController controller) {
        super("Entradas de Mercadería (Compras a Proveedores)", true, true, true, true);
        this.controller = controller;
        setSize(820, 460);
        inicializarUI();
        cargarDatos();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Registrar Ingreso de Mercadería"));

        cmbProveedor = new JComboBox<>();
        cmbProducto = new JComboBox<>();
        txtCantidad = new JTextField(8);
        JButton btnRegistrar = new JButton("Registrar Entrada");
        JButton btnRefrescar = new JButton("Actualizar Listas");

        form.add(new JLabel("Proveedor:"));
        form.add(cmbProveedor);
        form.add(new JLabel("Producto:"));
        form.add(cmbProducto);
        form.add(new JLabel("Cantidad:"));
        form.add(txtCantidad);
        form.add(btnRegistrar);
        form.add(btnRefrescar);

        modeloTabla = new DefaultTableModel(new String[]{"ID", "Fecha", "Proveedor", "Código Producto", "Producto", "Cantidad Ingresada"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblEntradas = new JTable(modeloTabla);

        btnRefrescar.addActionListener(e -> cargarDatos());

        btnRegistrar.addActionListener(e -> {
            try {
                Proveedor prov = (Proveedor) cmbProveedor.getSelectedItem();
                Producto prod = (Producto) cmbProducto.getSelectedItem();
                int cantidad = Integer.parseInt(txtCantidad.getText().trim());

                controller.registrarEntrada(prov, prod, cantidad);
                JOptionPane.showMessageDialog(this, "Entrada registrada. Nuevo stock de '" + prod.getNombre() + "': " + prod.getExistencia());
                txtCantidad.setText("");
                cargarDatos();
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Ingrese una cantidad entera válida.", "Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
            }
        });

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tblEntradas), BorderLayout.CENTER);
    }

    public final void cargarDatos() {
        try {
            cmbProveedor.removeAllItems();
            for (Proveedor p : controller.obtenerProveedores()) cmbProveedor.addItem(p);

            cmbProducto.removeAllItems();
            for (Producto prod : controller.obtenerProductos()) cmbProducto.addItem(prod);

            modeloTabla.setRowCount(0);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            for (EntradaInventario ei : controller.obtenerEntradas()) {
                modeloTabla.addRow(new Object[]{
                        ei.getId(),
                        ei.getFecha().format(fmt),
                        ei.getProveedor().getNombre(),
                        ei.getProducto().getCodigoBarra(),
                        ei.getProducto().getNombre(),
                        ei.getCantidad()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error cargando entradas: " + ex.getMessage());
        }
    }
}
