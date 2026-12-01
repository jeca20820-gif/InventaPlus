# InventaPlus - Sistema de Control de Inventario y Ventas

Aplicación de escritorio desarrollada en *Java SE* bajo el paradigma de *Programación Orientada a Objetos (POO)* para la gestión operativa de *Minisúper La Económica* (Choloma, Cortés).

## Requisitos Técnicos e Instalación
* *JDK:* Java 17 o superior (compatible con JDK 11+).
* *Gestor de dependencias:* Apache Maven 3.8+.
* *IDE recomendado:* Apache NetBeans 18 o superior.
* *Base de datos:* SQLite 3 (embebida, se crea e inicializa automáticamente al iniciar el programa).

## Dependencias Principales (pom.xml)
* org.xerial:sqlite-jdbc:3.46.1.3 (Persistencia relacional con JDBC y PreparedStatement).
* com.fasterxml.jackson.core:jackson-databind:2.17.2 (Serialización y deserialización JSON).
* com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.17.2 (Soporte de LocalDate y LocalDateTime).
* org.junit.jupiter:junit-jupiter:5.10.3 (Pruebas unitarias automatizadas).

## Arquitectura del Proyecto
* hn.uth.poo.inventaplus.modelo: Clases de dominio, herencia (Producto $\rightarrow$ ProductoGravado, ProductoExento, ProductoPerecedero), interfaz Facturable, agregación y composición.
* hn.uth.poo.inventaplus.excepciones: Excepción personalizada ReglaNegocioException.
* hn.uth.poo.inventaplus.conexion: Gestión de conexión SQLite (PRAGMA foreign_keys = ON) e inicialización desde /sql/inventaplus.sql.
* hn.uth.poo.inventaplus.dao: Interfaz genérica Repositorio<T, ID> y DAOs con PreparedStatement y transacciones (commit / rollback).
* hn.uth.poo.inventaplus.integracion: Cliente HTTP (java.net.http.HttpClient) para consulta GET a *Open Food Facts* y envío POST/PUT/DELETE a *JSONPlaceholder*.
* hn.uth.poo.inventaplus.servicio: Reglas de negocio, colecciones (List, Map) y consultas con Streams.
* hn.uth.poo.inventaplus.controlador: Intermediario entre la interfaz gráfica y la capa de servicio.
* hn.uth.poo.inventaplus.vista: Interfaz gráfica MDI (JFrame, JDesktopPane, JMenuBar y JInternalFrame).
* hn.uth.poo.inventaplus.app: Clase principal Main.

## Instrucciones de Ejecución
1. Clonar el repositorio:
   ```bash
   git clone <https://github.com/jeca20820-gif/InventaPlus.git>
