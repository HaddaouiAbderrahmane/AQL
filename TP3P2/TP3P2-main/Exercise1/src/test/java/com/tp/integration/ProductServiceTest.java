package com.tp.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MockServerContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.mockserver.client.MockServerClient;
import org.mockserver.model.HttpRequest;
import org.mockserver.model.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
public class ProductServiceTest {

    @Container
    private static final MockServerContainer mockServer =
            new MockServerContainer(DockerImageName.parse("mockserver/mockserver:5.15.0"));

    private ProductService productService;
    private MockServerClient mockServerClient;

    @BeforeEach
    public void setUp() {
        mockServerClient = new MockServerClient(mockServer.getHost(), mockServer.getServerPort());
        mockServerClient.reset();

        String baseUrl = "http://" + mockServer.getHost() + ":" + mockServer.getServerPort();
        HttpProductApiClient apiClient = new HttpProductApiClient(baseUrl);
        productService = new ProductService(apiClient);
    }

    @Test
    public void testGetProductSuccess() {
        // Arrange
        String productId = "P123";
        mockServerClient
                .when(HttpRequest.request()
                        .withMethod("GET")
                        .withPath("/api/products/P123"))
                .respond(HttpResponse.response()
                        .withStatusCode(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":\"P123\",\"name\":\"Smartphone\",\"price\":699.99}"));

        // Act
        Product result = productService.getProduct(productId);

        // Assert
        assertNotNull(result);
        assertEquals("P123", result.getId());
        assertEquals("Smartphone", result.getName());
        assertEquals(699.99, result.getPrice(), 0.01);
    }

    @Test
    public void testGetProductIncompatibleFormat() {
        // Arrange
        String productId = "P123";
        mockServerClient
                .when(HttpRequest.request()
                        .withMethod("GET")
                        .withPath("/api/products/P123"))
                .respond(HttpResponse.response()
                        .withStatusCode(400)
                        .withBody("Bad Request"));

        // Act & Assert
        assertThrows(IncompatibleDataException.class, () -> productService.getProduct(productId));
    }

    @Test
    public void testGetProductApiFailure() {
        // Arrange
        String productId = "P123";
        mockServerClient
                .when(HttpRequest.request()
                        .withMethod("GET")
                        .withPath("/api/products/P123"))
                .respond(HttpResponse.response()
                        .withStatusCode(500)
                        .withBody("Internal Server Error"));

        // Act & Assert
        assertThrows(ApiException.class, () -> productService.getProduct(productId));
    }
}
