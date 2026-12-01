/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package hn.uth.poo.inventaplus.app;

/**
 *
 * @author Jessica
 */
import hn.uth.poo.inventaplus.conexion.ConexionSQLite;
import hn.uth.poo.inventaplus.vista.FrmPrincipalMDI;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            ConexionSQLite.inicializarBaseDatos();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error crítico al iniciar la base de datos SQLite:\n" + e.getMessage(),
                    "Error de Inicialización", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            FrmPrincipalMDI principal = new FrmPrincipalMDI();
            principal.setVisible(true);
        });
    }
}