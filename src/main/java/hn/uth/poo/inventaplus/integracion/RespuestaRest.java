/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hn.uth.poo.inventaplus.integracion;

/**
 *
 * @author Jessica
 */
public class RespuestaRest<T> {
    private final int codigoHttp;
    private final String jsonCrudo;
    private final T datos;

    public RespuestaRest(int codigoHttp, String jsonCrudo, T datos) {
        this.codigoHttp = codigoHttp;
        this.jsonCrudo = jsonCrudo;
        this.datos = datos;
    }

    public int getCodigoHttp() { return codigoHttp; }
    public String getJsonCrudo() { return jsonCrudo; }
    public T getDatos() { return datos; }
} 