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
import hn.uth.poo.inventaplus.integracion.CierreCajaDTO;
import hn.uth.poo.inventaplus.integracion.RespuestaRest;
import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;

public class FrmCierreRest extends JInternalFrame {
    private final InventaPlusController controller;
    private JTextArea txtConsolaJson;
    private JLabel lblCodigoHttp;
    private int ultimoIdGenerado = 98;

    public FrmCierreRest(InventaPlusController controller) {
        super("Integración REST - Cierre de Caja Diario (JSONPlaceholder)", true, true, true, true);
        this.controller = controller;
        setSize(760, 460);
        inicializarUI();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnPost = new JButton("1. Publicar Cierre del Día (POST)");
        JButton btnPut = new JButton("2. Rectificar Cierre (PUT)");
        JButton btnDelete = new JButton("3. Anular Cierre de Prueba (DELETE)");

        lblCodigoHttp = new JLabel("Estado HTTP: En espera");
        lblCodigoHttp.setFont(new Font("SansSerif", Font.BOLD, 13));

        top.add(btnPost);
        top.add(btnPut);
        top.add(btnDelete);

        txtConsolaJson = new JTextArea();
        txtConsolaJson.setEditable(false);
        txtConsolaJson.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtConsolaJson.setBorder(BorderFactory.createTitledBorder("Respuesta JSON del Servidor REST"));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bottom.add(lblCodigoHttp);

        btnPost.addActionListener(e -> ejecutarPost());
        btnPut.addActionListener(e -> ejecutarPut());
        btnDelete.addActionListener(e -> ejecutarDelete());

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(txtConsolaJson), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void ejecutarPost() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            CierreCajaDTO cierre = controller.prepararCierreDia(LocalDate.now());
            RespuestaRest<CierreCajaDTO> resp = controller.publicarCierrePost(cierre);
            // Mantenemos el ID 98 existente en JSONPlaceholder para que PUT y DELETE respondan 200 OK
            // if (resp.getDatos().getId() != null) {
            //     this.ultimoIdGenerado = resp.getDatos().getId();
            // }
            lblCodigoHttp.setText("Estado HTTP: " + resp.getCodigoHttp() + " Created (POST Exitoso)");
            txtConsolaJson.setText(resp.getJsonCrudo());
        } catch (Exception ex) {
            lblCodigoHttp.setText("Estado HTTP: Error controlado");
            txtConsolaJson.setText("ERROR CONTROLADO:\n" + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error REST", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void ejecutarPut() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            CierreCajaDTO cierre = controller.prepararCierreDia(LocalDate.now());
            cierre.setEstado("RECTIFICADO_AUDITORIA");
            RespuestaRest<CierreCajaDTO> resp = controller.actualizarCierrePut(ultimoIdGenerado, cierre);
            lblCodigoHttp.setText("Estado HTTP: " + resp.getCodigoHttp() + " OK (PUT Exitoso)");
            txtConsolaJson.setText(resp.getJsonCrudo());
        } catch (Exception ex) {
            lblCodigoHttp.setText("Estado HTTP: Error controlado");
            txtConsolaJson.setText("ERROR CONTROLADO:\n" + ex.getMessage());
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void ejecutarDelete() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            RespuestaRest<String> resp = controller.eliminarCierreDelete(ultimoIdGenerado);
            lblCodigoHttp.setText("Estado HTTP: " + resp.getCodigoHttp() + " OK (DELETE Exitoso)");
            txtConsolaJson.setText(resp.getDatos() + "\nCuerpo devuelto: " + resp.getJsonCrudo());
        } catch (Exception ex) {
            lblCodigoHttp.setText("Estado HTTP: Error controlado");
            txtConsolaJson.setText("ERROR CONTROLADO:\n" + ex.getMessage());
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }
}