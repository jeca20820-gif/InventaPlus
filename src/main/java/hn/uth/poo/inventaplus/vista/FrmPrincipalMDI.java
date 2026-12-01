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
import java.awt.*;
import javax.swing.*;

public class FrmPrincipalMDI extends JFrame {
    private final JDesktopPane desktopPane;
    private final InventaPlusController controller;

    public FrmPrincipalMDI() {
        super("InventaPlus - Sistema de Inventario y Ventas | Minisúper La Económica (UTH)");
        this.controller = new InventaPlusController();
        this.desktopPane = new JDesktopPane();
        this.desktopPane.setBackground(new Color(45, 62, 80));

        setSize(1200, 740);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setContentPane(desktopPane);
        setJMenuBar(crearMenuBar());
    }

    private JMenuBar crearMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        
        JMenu menuInventario = new JMenu("Inventario");
        JMenuItem itemCatProv = new JMenuItem("Categorías y Proveedores");
        JMenuItem itemProductos = new JMenuItem("Catálogo de Productos");
        JMenuItem itemEntradas = new JMenuItem("Entradas de Mercadería");

        itemCatProv.addActionListener(e -> abrirVentanaInterna(new FrmCategoriasProveedores(controller)));
        itemProductos.addActionListener(e -> abrirVentanaInterna(new FrmProductos(controller)));
        itemEntradas.addActionListener(e -> abrirVentanaInterna(new FrmEntradasInventario(controller)));

        menuInventario.add(itemCatProv);
        menuInventario.add(itemProductos);
        menuInventario.addSeparator();
        menuInventario.add(itemEntradas);

        
        JMenu menuVentas = new JMenu("Ventas");
        JMenuItem itemRegistrarVenta = new JMenuItem("Registrar Venta (Caja)");
        JMenuItem itemConsultas = new JMenuItem("Consultas (Día / Stock / Vencimientos)");

        itemRegistrarVenta.addActionListener(e -> abrirVentanaInterna(new FrmRegistrarVenta(controller)));
        itemConsultas.addActionListener(e -> abrirVentanaInterna(new FrmConsultas(controller)));

        menuVentas.add(itemRegistrarVenta);
        menuVentas.add(itemConsultas);

        
        JMenu menuRest = new JMenu("Integración REST");
        JMenuItem itemCierre = new JMenuItem("Publicar Cierre del Día (JSON)");
        itemCierre.addActionListener(e -> abrirVentanaInterna(new FrmCierreRest(controller)));
        menuRest.add(itemCierre);

       
        JMenu menuSistema = new JMenu("Sistema");
        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(e -> System.exit(0));
        menuSistema.add(itemSalir);

        menuBar.add(menuInventario);
        menuBar.add(menuVentas);
        menuBar.add(menuRest);
        menuBar.add(menuSistema);

        return menuBar;
    }

    private void abrirVentanaInterna(JInternalFrame frame) {
        int offset = desktopPane.getAllFrames().length * 25;
        frame.setLocation(20 + offset, 20 + offset);
        desktopPane.add(frame);
        frame.setVisible(true);
        try {
            frame.setSelected(true);
        } catch (java.beans.PropertyVetoException ignored) {
        }
    }
}
