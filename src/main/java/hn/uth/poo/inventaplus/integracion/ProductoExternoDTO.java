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
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductoExternoDTO {
    private int status;
    private DetalleProductoOFF product;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public DetalleProductoOFF getProduct() {
        return product;
    }

    public void setProduct(DetalleProductoOFF product) {
        this.product = product;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DetalleProductoOFF {
        @JsonProperty("product_name")
        private String productName;

        @JsonProperty("brands")
        private String brands;

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public String getBrands() {
            return brands;
        }

        public void setBrands(String brands) {
            this.brands = brands;
        }
    }
}