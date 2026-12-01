/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hn.uth.poo.inventaplus;

/**
 *
 * @author Jessica
 */
import hn.uth.poo.inventaplus.conexion.ConexionSQLite;
import hn.uth.poo.inventaplus.dao.CategoriaDAO;
import hn.uth.poo.inventaplus.dao.ProductoDAO;
import hn.uth.poo.inventaplus.dao.ProveedorDAO;
import hn.uth.poo.inventaplus.excepciones.ReglaNegocioException;
import hn.uth.poo.inventaplus.integracion.ClienteRestService;
import hn.uth.poo.inventaplus.integracion.ProductoExternoDTO;
import hn.uth.poo.inventaplus.modelo.*;
import hn.uth.poo.inventaplus.servicio.InventarioService;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class InventaPlusTest {

    private static Categoria catPrueba;
    private static Proveedor provPrueba;

    @BeforeAll
    static void configurarEntidadesBase() throws ReglaNegocioException {
        catPrueba = new Categoria(1, "General");
        provPrueba = new Proveedor(1, "Proveedor Test", "2550-0000");
    }

    
    @Test
    @Order(1)
    void testCalculoPolimorficoProductoGravado() throws ReglaNegocioException {
        Facturable prod = new ProductoGravado("1001", "Refresco", "Pepsi", 100.00, 10, catPrueba, provPrueba);
        assertEquals(0.00, prod.calcularDescuento(), 0.01);
        assertEquals(15.00, prod.calcularImpuesto(), 0.01);
        assertEquals(115.00, prod.calcularPrecioFinal(), 0.01);
    }

    
    @Test
    @Order(2)
    void testCalculoPolimorficoProductoExento() throws ReglaNegocioException {
        Facturable prod = new ProductoExento("1002", "Arroz", "Progreso", 50.00, 20, catPrueba, provPrueba);
        assertEquals(0.00, prod.calcularDescuento(), 0.01);
        assertEquals(0.00, prod.calcularImpuesto(), 0.01);
        assertEquals(50.00, prod.calcularPrecioFinal(), 0.01);
    }

   
    @Test
    @Order(3)
    void testCalculoPolimorficoPerecederoVigente() throws ReglaNegocioException {
        Facturable prod = new ProductoPerecedero("1003", "Leche", "Sula", 100.00, 15,
                catPrueba, provPrueba, LocalDate.now().plusDays(10));
        assertEquals(0.00, prod.calcularDescuento(), 0.01);
        assertEquals(15.00, prod.calcularImpuesto(), 0.01);
        assertEquals(115.00, prod.calcularPrecioFinal(), 0.01);
    }

    
    @Test
    @Order(4)
    void testCalculoPolimorficoPerecederoProximoAVencer() throws ReglaNegocioException {
       
        Facturable prod = new ProductoPerecedero("1004", "Yogurt", "Sula", 100.00, 10,
                catPrueba, provPrueba, LocalDate.now().plusDays(2));
        assertEquals(20.00, prod.calcularDescuento(), 0.01);
        assertEquals(12.00, prod.calcularImpuesto(), 0.01);
        assertEquals(92.00, prod.calcularPrecioFinal(), 0.01);
    }

    
    @Test
    @Order(5)
    void testExcepcionPrecioYExistenciaNegativos() {
        assertThrows(ReglaNegocioException.class, () ->
                new ProductoGravado("1005", "ErrorPrecio", "Marca", -10.0, 5, catPrueba, provPrueba));

        assertThrows(ReglaNegocioException.class, () ->
                new ProductoExento("1006", "ErrorStock", "Marca", 25.0, -3, catPrueba, provPrueba));
    }

    
    @Test
    @Order(6)
    void testReglaNegocioStockInsuficiente() throws ReglaNegocioException {
        InventarioService service = new InventarioService();
        Producto prod = new ProductoGravado("1007", "Galletas", "Pozuelo", 20.0, 4, catPrueba, provPrueba);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () ->
                service.validarProductoParaVenta(prod, 5));
        assertTrue(ex.getMessage().contains("Stock insuficiente"));
    }

    
    @Test
    @Order(7)
    void testReglaNegocioProductoVencido() throws ReglaNegocioException {
        InventarioService service = new InventarioService();
        ProductoPerecedero vencido = new ProductoPerecedero("1008", "Queso", "Ceteco", 40.0, 10,
                catPrueba, provPrueba, LocalDate.now().minusDays(1));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () ->
                service.validarProductoParaVenta(vencido, 1));
        assertTrue(ex.getMessage().contains("PROHIBIDO VENDER"));
    }

   
    @Test
    @Order(8)
    void testComposicionVentaYCalculoTotales() throws ReglaNegocioException {
        Producto exento = new ProductoExento("2001", "Frijoles", "Del Campo", 20.0, 10, catPrueba, provPrueba);
        Producto gravado = new ProductoGravado("2002", "Jugo", "Sula", 10.0, 10, catPrueba, provPrueba);

        Venta venta = new Venta();
        venta.agregarDetalle(exento, 2);  
        venta.agregarDetalle(gravado, 1); 

        assertEquals(2, venta.getDetalles().size());
        assertEquals(50.00, venta.getSubtotal(), 0.01);
        assertEquals(1.50, venta.getImpuesto(), 0.01);
        assertEquals(51.50, venta.getTotal(), 0.01);
    }

    
    @Test
    @Order(9)
    void testParseoJsonOpenFoodFactsSinInternet() throws ReglaNegocioException {
        String jsonSimulado = """
                {
                  "code": "737628064502",
                  "status": 1,
                  "product": {
                    "product_name": "Thai Rice Noodles",
                    "brands": "Thai Kitchen"
                  }
                }
                """;
        ClienteRestService rest = new ClienteRestService();
        ProductoExternoDTO dto = rest.parsearProductoOpenFoodFacts(jsonSimulado);

        assertEquals(1, dto.getStatus());
        assertEquals("Thai Rice Noodles", dto.getProduct().getProductName());
        assertEquals("Thai Kitchen", dto.getProduct().getBrands());
    }

   
    @Test
    @Order(10)
    void testParseoJsonProductoNoEncontrado() {
        String jsonNoEncontrado = """
                {
                  "code": "000000000000",
                  "status": 0,
                  "status_verbose": "product not found"
                }
                """;
        ClienteRestService rest = new ClienteRestService();
        assertThrows(ReglaNegocioException.class, () ->
                rest.parsearProductoOpenFoodFacts(jsonNoEncontrado));
    }

    
    @Test
    @Order(11)
    void testDaoConBaseDatosSqliteTemporal(@TempDir Path tempDir) throws SQLException, ReglaNegocioException {
        Path dbTemporal = tempDir.resolve("test_inventaplus.db");
        ConexionSQLite.configurarUrl("jdbc:sqlite:" + dbTemporal.toAbsolutePath());
        try {
            ConexionSQLite.inicializarBaseDatos();

            CategoriaDAO catDao = new CategoriaDAO();
            ProveedorDAO provDao = new ProveedorDAO();
            ProductoDAO prodDao = new ProductoDAO();

            Categoria nuevaCat = new Categoria(0, "Panadería");
            catDao.guardar(nuevaCat);
            assertTrue(nuevaCat.getId() > 0);

            Proveedor nuevoProv = new Proveedor(0, "Panificadora Local", "2551-9999");
            provDao.guardar(nuevoProv);
            assertTrue(nuevoProv.getId() > 0);

            Producto nuevoProd = new ProductoExento("999888777", "Pan Molde", "Bimbo", 35.0, 12, nuevaCat, nuevoProv);
            prodDao.guardar(nuevoProd);

            Producto recuperado = prodDao.buscarPorId("999888777").orElseThrow();
            assertEquals("Pan Molde", recuperado.getNombre());
            assertEquals(12, recuperado.getExistencia());
        } finally {
            ConexionSQLite.restaurarUrlPorDefecto();
        }
    }

    
    @Test
    @Order(12)
    void testTransaccionVentaYBloqueoEliminacionProducto(@TempDir Path tempDir) throws SQLException, ReglaNegocioException {
        Path dbTemporal = tempDir.resolve("test_transaccion.db");
        ConexionSQLite.configurarUrl("jdbc:sqlite:" + dbTemporal.toAbsolutePath());
        try {
            ConexionSQLite.inicializarBaseDatos();
            InventarioService service = new InventarioService();

            
            Producto arroz = service.buscarProductoPorCodigo("7402002200201").orElseThrow();
            int stockInicial = arroz.getExistencia();

            Venta venta = new Venta();
            venta.agregarDetalle(arroz, 3);
            service.procesarVenta(venta);

            
            Producto arrozActualizado = service.buscarProductoPorCodigo("7402002200201").orElseThrow();
            assertEquals(stockInicial - 3, arrozActualizado.getExistencia());

            
            assertThrows(ReglaNegocioException.class, () ->
                    service.eliminarProducto("7402002200201"));

            
            List<ProductoPerecedero> porVencer = service.consultarProductosProximosAVencer();
            assertFalse(porVencer.isEmpty());
        } finally {
            ConexionSQLite.restaurarUrlPorDefecto();
        }
    }
}
