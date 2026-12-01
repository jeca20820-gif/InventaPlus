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
import hn.uth.poo.inventaplus.integracion.ProductoExternoDTO;
import hn.uth.poo.inventaplus.modelo.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmProductos extends JInternalFrame {
    private final InventaPlusController controller;

    private JTextField txtCodigo, txtNombre, txtMarca, txtPrecio, txtExistencia, txtFechaVenc;
    private JComboBox<String> cmbTipo;
    private JComboBox<Categoria> cmbCategoria;
    private JComboBox<Proveedor> cmbProveedor;
    private JTable tblProductos;
    private DefaultTableModel modeloTabla;

    public FrmProductos(InventaPlusController controller) {
        super("Catálogo de Productos (CRUD y Open Food Facts)", true, true, true, true);
        this.controller = controller;
        setSize(960, 540);
        inicializarUI();
        cargarCombosYTabla();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createTitledBorder("Datos del Producto"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCodigo = new JTextField(15);
        JButton btnBuscarApi = new JButton("Buscar en Open Food Facts");
        txtNombre = new JTextField(22);
        txtMarca = new JTextField(15);
        txtPrecio = new JTextField(10);
        txtExistencia = new JTextField(10);
        cmbTipo = new JComboBox<>(new String[]{"GRAVADO", "EXENTO", "PERECEDERO"});
        txtFechaVenc = new JTextField(12);
        txtFechaVenc.setToolTipText("Formato YYYY-MM-DD (Solo si es PERECEDERO)");
        txtFechaVenc.setEnabled(false);

        cmbCategoria = new JComboBox<>();
        cmbProveedor = new JComboBox<>();

        cmbTipo.addActionListener(e -> {
            boolean esPerecedero = "PERECEDERO".equals(cmbTipo.getSelectedItem());
            txtFechaVenc.setEnabled(esPerecedero);
            if (!esPerecedero) txtFechaVenc.setText("");
        });

        
        gbc.gridx = 0; gbc.gridy = 0; panelForm.add(new JLabel("Código Barras:*"), gbc);
        gbc.gridx = 1; panelForm.add(txtCodigo, gbc);
        gbc.gridx = 2; panelForm.add(btnBuscarApi, gbc);
        gbc.gridx = 3; panelForm.add(new JLabel("Tipo Producto:*"), gbc);
        gbc.gridx = 4; panelForm.add(cmbTipo, gbc);

        
        gbc.gridx = 0; gbc.gridy = 1; panelForm.add(new JLabel("Nombre:*"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; panelForm.add(txtNombre, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 3; panelForm.add(new JLabel("Marca:"), gbc);
        gbc.gridx = 4; panelForm.add(txtMarca, gbc);

        
        gbc.gridx = 0; gbc.gridy = 2; panelForm.add(new JLabel("Precio Base (L.):*"), gbc);
        gbc.gridx = 1; panelForm.add(txtPrecio, gbc);
        gbc.gridx = 2; panelForm.add(new JLabel("Existencia Inicial:*"), gbc);
        gbc.gridx = 3; panelForm.add(txtExistencia, gbc);
        gbc.gridx = 4;
        JPanel pFecha = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        pFecha.add(new JLabel("Vence (YYYY-MM-DD):"));
        pFecha.add(txtFechaVenc);
        panelForm.add(pFecha, gbc);

        
        gbc.gridx = 0; gbc.gridy = 3; panelForm.add(new JLabel("Categoría:*"), gbc);
        gbc.gridx = 1; panelForm.add(cmbCategoria, gbc);
        gbc.gridx = 2; panelForm.add(new JLabel("Proveedor:*"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 2; panelForm.add(cmbProveedor, gbc);
        gbc.gridwidth = 1;

        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        JButton btnLimpiar = new JButton("Limpiar");
        JButton btnGuardar = new JButton("Registrar Producto");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);

        JPanel panelNorte = new JPanel(new BorderLayout());
        panelNorte.add(panelForm, BorderLayout.CENTER);
        panelNorte.add(panelBotones, BorderLayout.SOUTH);

        modeloTabla = new DefaultTableModel(new String[]{
                "Código", "Nombre", "Marca", "Tipo", "Precio Base", "Desc.", "ISV", "Precio Final", "Stock", "Vencimiento", "Categoría", "Proveedor"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblProductos = new JTable(modeloTabla);

        tblProductos.getSelectionModel().addListSelectionListener(e -> {
            int fila = tblProductos.getSelectedRow();
            if (fila >= 0) {
                txtCodigo.setText(modeloTabla.getValueAt(fila, 0).toString());
                txtCodigo.setEditable(false);
                txtNombre.setText(modeloTabla.getValueAt(fila, 1).toString());
                txtMarca.setText(modeloTabla.getValueAt(fila, 2).toString());
                cmbTipo.setSelectedItem(modeloTabla.getValueAt(fila, 3).toString());
                txtPrecio.setText(modeloTabla.getValueAt(fila, 4).toString());
                txtExistencia.setText(modeloTabla.getValueAt(fila, 8).toString());
                Object venc = modeloTabla.getValueAt(fila, 9);
                txtFechaVenc.setText(venc != null && !"-".equals(venc.toString()) ? venc.toString() : "");
            }
        });

        
        btnBuscarApi.addActionListener(e -> consultarOpenFoodFacts());

        btnLimpiar.addActionListener(e -> limpiarFormulario());

        btnGuardar.addActionListener(e -> guardarOActualizar(true));
        btnActualizar.addActionListener(e -> guardarOActualizar(false));

        btnEliminar.addActionListener(e -> {
            try {
                if (txtCodigo.getText().isBlank()) throw new IllegalArgumentException("Seleccione un producto de la tabla.");
                controller.borrarProducto(txtCodigo.getText().trim());
                JOptionPane.showMessageDialog(this, "Producto eliminado correctamente.");
                limpiarFormulario();
                cargarCombosYTabla();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al eliminar", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(panelNorte, BorderLayout.NORTH);
        add(new JScrollPane(tblProductos), BorderLayout.CENTER);
    }

    private void consultarOpenFoodFacts() {
        String codigo = txtCodigo.getText().trim();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escriba un código de barras primero (ej. 737628064502).", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            ProductoExternoDTO dto = controller.autocompletarDesdeOpenFoodFacts(codigo);
            txtNombre.setText(dto.getProduct().getProductName());
            txtMarca.setText(dto.getProduct().getBrands());
            JOptionPane.showMessageDialog(this, "Datos obtenidos desde Open Food Facts correctamente.", "API REST", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage() + "\nPuede ingresar los datos manualmente.", "Consulta API REST", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void guardarOActualizar(boolean esNuevo) {
        try {
            String tipo = (String) cmbTipo.getSelectedItem();
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombre.getText().trim();
            String marca = txtMarca.getText().trim();
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int existencia = Integer.parseInt(txtExistencia.getText().trim());
            Categoria cat = (Categoria) cmbCategoria.getSelectedItem();
            Proveedor prov = (Proveedor) cmbProveedor.getSelectedItem();

            LocalDate fechaVenc = null;
            if ("PERECEDERO".equals(tipo)) {
                if (txtFechaVenc.getText().isBlank()) {
                    throw new IllegalArgumentException("Debe ingresar la fecha de vencimiento (YYYY-MM-DD).");
                }
                fechaVenc = LocalDate.parse(txtFechaVenc.getText().trim());
            }

            if (esNuevo) {
                controller.registrarProducto(tipo, codigo, nombre, marca, precio, existencia, cat, prov, fechaVenc);
                JOptionPane.showMessageDialog(this, "Producto registrado con éxito.");
            } else {
                controller.actualizarProducto(tipo, codigo, nombre, marca, precio, existencia, cat, prov, fechaVenc);
                JOptionPane.showMessageDialog(this, "Producto actualizado con éxito.");
            }
            limpiarFormulario();
            cargarCombosYTabla();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Precio y Existencia deben ser valores numéricos válidos.", "Formato inválido", JOptionPane.WARNING_MESSAGE);
        } catch (DateTimeParseException dtpe) {
            JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Use YYYY-MM-DD (ejemplo: 2026-12-31).", "Fecha inválida", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpiarFormulario() {
        txtCodigo.setText("");
        txtCodigo.setEditable(true);
        txtNombre.setText("");
        txtMarca.setText("");
        txtPrecio.setText("");
        txtExistencia.setText("");
        txtFechaVenc.setText("");
        cmbTipo.setSelectedIndex(0);
        tblProductos.clearSelection();
    }

    public final void cargarCombosYTabla() {
        try {
            cmbCategoria.removeAllItems();
            for (Categoria c : controller.obtenerCategorias()) cmbCategoria.addItem(c);

            cmbProveedor.removeAllItems();
            for (Proveedor p : controller.obtenerProveedores()) cmbProveedor.addItem(p);

            modeloTabla.setRowCount(0);
            for (Producto p : controller.obtenerProductos()) {
                String venc = (p instanceof ProductoPerecedero pp) ? pp.getFechaVencimiento().toString() : "-";
                modeloTabla.addRow(new Object[]{
                        p.getCodigoBarra(),
                        p.getNombre(),
                        p.getMarca(),
                        p.getTipoProducto(),
                        String.format("%.2f", p.getPrecio()),
                        String.format("%.2f", p.calcularDescuento()),
                        String.format("%.2f", p.calcularImpuesto()),
                        String.format("%.2f", p.calcularPrecioFinal()),
                        p.getExistencia(),
                        venc,
                        p.getCategoria().getNombre(),
                        p.getProveedor().getNombre()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error cargando catálogo: " + ex.getMessage());
        }
    }
}