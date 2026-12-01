/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hn.uth.poo.inventaplus.integracion;

/**
 *
 * @author Jessica
 */
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import hn.uth.poo.inventaplus.excepciones.ReglaNegocioException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

public class ClienteRestService {
    private static final String URL_OPEN_FOOD_FACTS = "https://world.openfoodfacts.org/api/v2/product/%s.json?fields=product_name,brands";
    private static final String URL_JSON_PLACEHOLDER = "https://jsonplaceholder.typicode.com/posts";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ClienteRestService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(8))
                .build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public ProductoExternoDTO parsearProductoOpenFoodFacts(String json) throws ReglaNegocioException {
        try {
            ProductoExternoDTO dto = objectMapper.readValue(json, ProductoExternoDTO.class);
            if (dto == null || dto.getStatus() != 1 || dto.getProduct() == null) {
                throw new ReglaNegocioException("Producto no encontrado en Open Food Facts. Puede ingresarlo manualmente.");
            }
            String nombre = dto.getProduct().getProductName();
            if (nombre == null || nombre.isBlank()) {
                throw new ReglaNegocioException("El producto existe en la API pero no tiene nombre registrado. Captúrelo manualmente.");
            }
            if (dto.getProduct().getBrands() == null || dto.getProduct().getBrands().isBlank()) {
                dto.getProduct().setBrands("Genérica");
            }
            return dto;
        } catch (JsonProcessingException e) {
            throw new ReglaNegocioException("Error al interpretar la respuesta JSON de Open Food Facts: " + e.getOriginalMessage());
        }
    }

    public ProductoExternoDTO consultarProductoPorCodigo(String codigoBarra) throws ReglaNegocioException {
        if (codigoBarra == null || codigoBarra.trim().isEmpty()) {
            throw new ReglaNegocioException("Ingrese un código de barras antes de consultar la API.");
        }
        String url = String.format(URL_OPEN_FOOD_FACTS, codigoBarra.trim());

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("User-Agent", "InventaPlus-UTH/1.0")
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();

            if (status == 404) {
                throw new ReglaNegocioException("Código no encontrado en Open Food Facts (HTTP 404). Complete los datos manualmente.");
            }
            if (status != 200) {
                throw new ReglaNegocioException("El servicio Open Food Facts respondió con código inesperado: HTTP " + status);
            }

            return parsearProductoOpenFoodFacts(response.body());

        } catch (HttpTimeoutException e) {
            throw new ReglaNegocioException("Tiempo de espera agotado al conectar con Open Food Facts. Verifique su conexión.");
        } catch (IOException e) {
            throw new ReglaNegocioException("Sin conexión a Internet o servidor inalcanzable: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ReglaNegocioException("La consulta HTTP fue interrumpida.");
        }
    }

    public RespuestaRest<CierreCajaDTO> publicarCierrePost(CierreCajaDTO cierre) throws ReglaNegocioException {
        try {
            String jsonBody = objectMapper.writeValueAsString(cierre);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(URL_JSON_PLACEHOLDER))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int code = response.statusCode();
            if (code != 200 && code != 201) {
                throw new ReglaNegocioException("Error al publicar cierre (POST). Código HTTP: " + code);
            }
            CierreCajaDTO respuestaDto = objectMapper.readValue(response.body(), CierreCajaDTO.class);
            return new RespuestaRest<>(code, response.body(), respuestaDto);

        } catch (HttpTimeoutException e) {
            throw new ReglaNegocioException("Tiempo de espera agotado al enviar el cierre (POST).");
        } catch (IOException e) {
            throw new ReglaNegocioException("Error de red al enviar el cierre (POST): " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ReglaNegocioException("Envío POST interrumpido.");
        }
    }

    public RespuestaRest<CierreCajaDTO> actualizarCierrePut(int idPost, CierreCajaDTO cierre) throws ReglaNegocioException {
        try {
            cierre.setId(idPost);
            String jsonBody = objectMapper.writeValueAsString(cierre);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(URL_JSON_PLACEHOLDER + "/" + idPost))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int code = response.statusCode();
            if (code != 200 && code != 201) {
                throw new ReglaNegocioException("Error al actualizar cierre (PUT). Código HTTP: " + code);
            }
            CierreCajaDTO respuestaDto = objectMapper.readValue(response.body(), CierreCajaDTO.class);
            return new RespuestaRest<>(code, response.body(), respuestaDto);

        } catch (HttpTimeoutException e) {
            throw new ReglaNegocioException("Tiempo de espera agotado en petición PUT.");
        } catch (IOException e) {
            throw new ReglaNegocioException("Error de red en petición PUT: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ReglaNegocioException("Petición PUT interrumpida.");
        }
    }

    public RespuestaRest<String> eliminarCierreDelete(int idPost) throws ReglaNegocioException {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(URL_JSON_PLACEHOLDER + "/" + idPost))
                    .timeout(Duration.ofSeconds(10))
                    .DELETE()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int code = response.statusCode();
            if (code != 200 && code != 204) {
                throw new ReglaNegocioException("Error al eliminar cierre (DELETE). Código HTTP: " + code);
            }
            return new RespuestaRest<>(code, response.body(), "Registro #" + idPost + " eliminado en API.");

        } catch (HttpTimeoutException e) {
            throw new ReglaNegocioException("Tiempo de espera agotado en petición DELETE.");
        } catch (IOException e) {
            throw new ReglaNegocioException("Error de red en petición DELETE: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ReglaNegocioException("Petición DELETE interrumpida.");
        }
    }
}
