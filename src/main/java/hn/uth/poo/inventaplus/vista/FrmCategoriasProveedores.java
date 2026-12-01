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
import hn.uth.poo.inventaplus.modelo.Categoria;
import hn.uth.poo.inventaplus.modelo.Proveedor;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmCategoriasProveedores extends JInternalFrame {
    private final InventaPlusController controller;

   
    private JTextField txtCatId, txtCatNombre;
    private JTable tblCategorias;
    private DefaultTableModel modeloCat;

    
    private JTextField txtProvId, txtProvNombre, txtProvTelefono;
    private JTable tblProveedores;
    private DefaultTableModel modeloProv;

    public FrmCategoriasProveedores(InventaPlusController controller) {
        super("Gestión de Categorías y Proveedores", true, true, true, true);
        this.controller = controller;
        setSize(820, 480);
        inicializarUI();
        cargarTablas();
    }

    private void inicializarUI() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Categorías", crearPanelCategorias());
        tabs.addTab("Proveedores", crearPanelProveedores());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel crearPanelCategorias() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        txtCatId = new JTextField(5);
        txtCatId.setEditable(false);
        txtCatNombre = new JTextField(25);

        JButton btnNuevo = new JButton("Limpiar");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnEditar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");

        form.add(new JLabel("ID:"));
        form.add(txtCatId);
        form.add(new JLabel("Nombre Categoría:"));
        form.add(txtCatNombre);
        form.add(btnNuevo);
        form.add(btnGuardar);
        form.add(btnEditar);
        form.add(btnEliminar);

        modeloCat = new DefaultTableModel(new String[]{"ID", "Nombre de Categoría"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblCategorias = new JTable(modeloCat);
        tblCategorias.getSelectionModel().addListSelectionListener(e -> {
            int fila = tblCategorias.getSelectedRow();
            if (fila >= 0) {
                txtCatId.setText(modeloCat.getValueAt(fila, 0).toString());
                txtCatNombre.setText(modeloCat.getValueAt(fila, 1).toString());
            }
        });

        btnNuevo.addActionListener(e -> { txtCatId.setText(""); txtCatNombre.setText(""); tblCategorias.clearSelection(); });

        btnGuardar.addActionListener(e -> {
            try {
                controller.crearCategoria(txtCatNombre.getText());
                JOptionPane.showMessageDialog(this, "Categoría registrada correctamente.");
                txtCatId.setText(""); txtCatNombre.setText("");
                cargarTablas();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnEditar.addActionListener(e -> {
            try {
                if (txtCatId.getText().isEmpty()) throw new IllegalArgumentException("Seleccione una categoría de la tabla.");
                controller.editarCategoria(Integer.parseInt(txtCatId.getText()), txtCatNombre.getText());
                JOptionPane.showMessageDialog(this, "Categoría actualizada.");
                cargarTablas();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnEliminar.addActionListener(e -> {
            try {
                if (txtCatId.getText().isEmpty()) throw new IllegalArgumentException("Seleccione una categoría de la tabla.");
                controller.borrarCategoria(Integer.parseInt(txtCatId.getText()));
                JOptionPane.showMessageDialog(this, "Categoría eliminada.");
                txtCatId.setText(""); txtCatNombre.setText("");
                cargarTablas();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "No permitido", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblCategorias), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelProveedores() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        txtProvId = new JTextField(4);
        txtProvId.setEditable(false);
        txtProvNombre = new JTextField(20);
        txtProvTelefono = new JTextField(12);

        JButton btnNuevo = new JButton("Limpiar");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnEditar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");

        form.add(new JLabel("ID:"));
        form.add(txtProvId);
        form.add(new JLabel("Proveedor:"));
        form.add(txtProvNombre);
        form.add(new JLabel("Teléfono:"));
        form.add(txtProvTelefono);
        form.add(btnNuevo);
        form.add(btnGuardar);
        form.add(btnEditar);
        form.add(btnEliminar);

        modeloProv = new DefaultTableModel(new String[]{"ID", "Nombre del Proveedor", "Teléfono"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblProveedores = new JTable(modeloProv);
        tblProveedores.getSelectionModel().addListSelectionListener(e -> {
            int fila = tblProveedores.getSelectedRow();
            if (fila >= 0) {
                txtProvId.setText(modeloProv.getValueAt(fila, 0).toString());
                txtProvNombre.setText(modeloProv.getValueAt(fila, 1).toString());
                txtProvTelefono.setText(modeloProv.getValueAt(fila, 2).toString());
            }
        });

        btnNuevo.addActionListener(e -> {
            txtProvId.setText(""); txtProvNombre.setText(""); txtProvTelefono.setText("");
            tblProveedores.clearSelection();
        });

        btnGuardar.addActionListener(e -> {
            try {
                controller.crearProveedor(txtProvNombre.getText(), txtProvTelefono.getText());
                JOptionPane.showMessageDialog(this, "Proveedor registrado correctamente.");
                txtProvId.setText(""); txtProvNombre.setText(""); txtProvTelefono.setText("");
                cargarTablas();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnEditar.addActionListener(e -> {
            try {
                if (txtProvId.getText().isEmpty()) throw new IllegalArgumentException("Seleccione un proveedor de la tabla.");
                controller.editarProveedor(Integer.parseInt(txtProvId.getText()), txtProvNombre.getText(), txtProvTelefono.getText());
                JOptionPane.showMessageDialog(this, "Proveedor actualizado.");
                cargarTablas();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnEliminar.addActionListener(e -> {
            try {
                if (txtProvId.getText().isEmpty()) throw new IllegalArgumentException("Seleccione un proveedor de la tabla.");
                controller.borrarProveedor(Integer.parseInt(txtProvId.getText()));
                JOptionPane.showMessageDialog(this, "Proveedor eliminado.");
                txtProvId.setText(""); txtProvNombre.setText(""); txtProvTelefono.setText("");
                cargarTablas();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "No permitido", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblProveedores), BorderLayout.CENTER);
        return panel;
    }

    public final void cargarTablas() {
        try {
            modeloCat.setRowCount(0);
            for (Categoria c : controller.obtenerCategorias()) {
                modeloCat.addRow(new Object[]{c.getId(), c.getNombre()});
            }
            modeloProv.setRowCount(0);
            for (Proveedor p : controller.obtenerProveedores()) {
                modeloProv.addRow(new Object[]{p.getId(), p.getNombre(), p.getTelefono()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error cargando datos: " + ex.getMessage());
        }
    }
}