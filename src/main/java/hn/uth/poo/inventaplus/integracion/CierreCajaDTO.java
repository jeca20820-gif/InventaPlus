/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hn.uth.poo.inventaplus.integracion;

/**
 *
 * @author Jessica
 */
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CierreCajaDTO {
    private Integer id;
    private String fecha;
    private String tienda;
    private int cantidadVentas;
    private double subtotalDia;
    private double impuestoDia;
    private double totalDia;
    private String estado;

    public CierreCajaDTO() {
    }

    public CierreCajaDTO(String fecha, int cantidadVentas, double subtotalDia, double impuestoDia, double totalDia, String estado) {
        this.tienda = "Minisúper La Económica - Choloma";
        this.fecha = fecha;
        this.cantidadVentas = cantidadVentas;
        this.subtotalDia = subtotalDia;
        this.impuestoDia = impuestoDia;
        this.totalDia = totalDia;
        this.estado = estado;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public String getTienda() { return tienda; }
    public void setTienda(String tienda) { this.tienda = tienda; }
    public int getCantidadVentas() { return cantidadVentas; }
    public void setCantidadVentas(int cantidadVentas) { this.cantidadVentas = cantidadVentas; }
    public double getSubtotalDia() { return subtotalDia; }
    public void setSubtotalDia(double subtotalDia) { this.subtotalDia = subtotalDia; }
    public double getImpuestoDia() { return impuestoDia; }
    public void setImpuestoDia(double impuestoDia) { this.impuestoDia = impuestoDia; }
    public double getTotalDia() { return totalDia; }
    public void setTotalDia(double totalDia) { this.totalDia = totalDia; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
