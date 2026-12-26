package com.apimockhub.parser;

import com.apimockhub.dto.EndpointInfo;
import com.apimockhub.dto.OpenApiImportResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OpenApiParserTest {

    private OpenApiParser parser;

    @BeforeEach
    void setUp() {
        parser = new OpenApiParser();
    }

    @Test
    void shouldParseValidOpenApi30Spec() {
        String spec = """
                openapi: "3.0.3"
                info:
                  title: Customer API
                  version: "1.0.0"
                paths:
                  /customers:
                    get:
                      summary: List all customers
                      operationId: listCustomers
                      parameters:
                        - name: limit
                          in: query
                          schema:
                            type: integer
                      responses:
                        '200':
                          description: OK
                  /customers/{customerId}:
                    get:
                      summary: Get a customer
                      operationId: getCustomer
                      parameters:
                        - name: customerId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '200':
                          description: OK
                    put:
                      summary: Update a customer
                      operationId: updateCustomer
                      parameters:
                        - name: customerId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '200':
                          description: OK
                    delete:
                      summary: Delete a customer
                      operationId: deleteCustomer
                      parameters:
                        - name: customerId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '204':
                          description: Deleted
                """;

        OpenApiImportResult result = parser.parse(spec);

        assertEquals("Customer API", result.getApiTitle());
        assertEquals("1.0.0", result.getApiVersion());
        assertEquals("3.0.3", result.getOpenApiVersion());
        assertEquals(4, result.getTotalEndpoints());
        assertEquals(2, result.getMethodCounts().get("GET"));
        assertEquals(1, result.getMethodCounts().get("PUT"));
        assertEquals(1, result.getMethodCounts().get("DELETE"));
        assertFalse(result.getEndpoints().isEmpty());
        assertTrue(result.getAvailableLookupFields().contains("customerId"));
        assertEquals("customerId", result.getSuggestedLookupField());
        assertEquals("Excel", result.getSuggestedResponseSource());
    }

    @Test
    void shouldParseOpenApi31Spec() {
        String spec = """
                openapi: "3.1.0"
                info:
                  title: Order API
                  version: "2.0.0"
                paths:
                  /orders/{orderId}:
                    get:
                      summary: Get order by ID
                      operationId: getOrder
                      parameters:
                        - name: orderId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '200':
                          description: OK
                """;

        OpenApiImportResult result = parser.parse(spec);

        assertEquals("Order API", result.getApiTitle());
        assertEquals("3.1.0", result.getOpenApiVersion());
        assertEquals(1, result.getTotalEndpoints());
        assertEquals("orderId", result.getSuggestedLookupField());
    }

    @Test
    void shouldRejectSwagger20YamlSpec() {
        String spec = """
                swagger: "2.0"
                info:
                  title: Legacy API
                  version: "1.0.0"
                host: localhost
                basePath: /api
                paths:
                  /users/{userId}:
                    get:
                      summary: Get user
                      parameters:
                        - name: userId
                          in: path
                          required: true
                          type: string
                      responses:
                        200:
                          description: OK
                """;

        OpenApiParseException exception = assertThrows(
                OpenApiParseException.class,
                () -> parser.parse(spec)
        );
        assertTrue(exception.getMessage().contains("Only OpenAPI 3.x specifications are supported in V1"));
    }

    @Test
    void shouldRejectSwagger20JsonSpec() {
        String spec = """
                {
                  "swagger": "2.0",
                  "info": { "title": "Old API", "version": "1.0" },
                  "paths": {}
                }
                """;

        OpenApiParseException exception = assertThrows(
                OpenApiParseException.class,
                () -> parser.parse(spec)
        );
        assertTrue(exception.getMessage().contains("Only OpenAPI 3.x specifications are supported in V1"));
    }

    @Test
    void shouldThrowExceptionForInvalidSpec() {
        String invalidSpec = "this is not a valid openapi spec";

        assertThrows(OpenApiParseException.class, () -> parser.parse(invalidSpec));
    }

    @Test
    void shouldDetectQueryParameters() {
        String spec = """
                openapi: "3.0.3"
                info:
                  title: Search API
                  version: "1.0.0"
                paths:
                  /search:
                    get:
                      summary: Search items
                      operationId: searchItems
                      parameters:
                        - name: query
                          in: query
                          schema:
                            type: string
                        - name: page
                          in: query
                          schema:
                            type: integer
                      responses:
                        '200':
                          description: OK
                """;

        OpenApiImportResult result = parser.parse(spec);

        assertEquals(1, result.getTotalEndpoints());
        assertEquals(2, result.getEndpoints().get(0).getQueryParameters().size());
        assertTrue(result.getEndpoints().get(0).getQueryParameters().contains("query"));
        assertTrue(result.getEndpoints().get(0).getQueryParameters().contains("page"));
    }

    @Test
    void shouldHandleSpecWithNoPathParameters() {
        String spec = """
                openapi: "3.0.3"
                info:
                  title: Collection API
                  version: "1.0.0"
                paths:
                  /items:
                    get:
                      summary: List items
                      responses:
                        '200':
                          description: OK
                    post:
                      summary: Create item
                      responses:
                        '201':
                          description: Created
                """;

        OpenApiImportResult result = parser.parse(spec);

        assertEquals(2, result.getTotalEndpoints());
        assertTrue(result.getAvailableLookupFields().isEmpty());
        assertNull(result.getSuggestedLookupField());
    }

    @Test
    void shouldParseEnterprisePetstoreSpec() {
        String spec = """
                openapi: "3.0.3"
                info:
                  title: Petstore API
                  version: "1.0.0"
                  description: A sample enterprise API with multiple resources
                paths:
                  /pets:
                    get:
                      summary: List all pets
                      operationId: listPets
                      parameters:
                        - name: limit
                          in: query
                          schema:
                            type: integer
                        - name: status
                          in: query
                          schema:
                            type: string
                      responses:
                        '200':
                          description: A list of pets
                    post:
                      summary: Create a pet
                      operationId: createPet
                      responses:
                        '201':
                          description: Created
                  /pets/{petId}:
                    get:
                      summary: Get a pet by ID
                      operationId: getPetById
                      parameters:
                        - name: petId
                          in: path
                          required: true
                          schema:
                            type: integer
                      responses:
                        '200':
                          description: A pet
                    put:
                      summary: Update a pet
                      operationId: updatePet
                      parameters:
                        - name: petId
                          in: path
                          required: true
                          schema:
                            type: integer
                      responses:
                        '200':
                          description: Updated
                    delete:
                      summary: Delete a pet
                      operationId: deletePet
                      parameters:
                        - name: petId
                          in: path
                          required: true
                          schema:
                            type: integer
                      responses:
                        '204':
                          description: Deleted
                  /pets/{petId}/vaccinations:
                    get:
                      summary: List vaccinations for a pet
                      operationId: listVaccinations
                      parameters:
                        - name: petId
                          in: path
                          required: true
                          schema:
                            type: integer
                      responses:
                        '200':
                          description: List of vaccinations
                """;

        OpenApiImportResult result = parser.parse(spec);

        assertEquals("Petstore API", result.getApiTitle());
        assertEquals("1.0.0", result.getApiVersion());
        assertEquals(6, result.getTotalEndpoints());
        assertEquals(3, result.getMethodCounts().get("GET"));
        assertEquals(1, result.getMethodCounts().get("POST"));
        assertEquals(1, result.getMethodCounts().get("PUT"));
        assertEquals(1, result.getMethodCounts().get("DELETE"));
        assertEquals("petId", result.getSuggestedLookupField());
        assertTrue(result.getAvailableLookupFields().contains("petId"));
    }

    @Test
    void shouldParseEnterpriseOrderManagementSpec() {
        String spec = """
                openapi: "3.0.3"
                info:
                  title: Enterprise Order Management API
                  version: "3.2.1"
                paths:
                  /orders:
                    get:
                      summary: List orders
                      operationId: listOrders
                      parameters:
                        - name: status
                          in: query
                          schema:
                            type: string
                        - name: customerId
                          in: query
                          schema:
                            type: string
                      responses:
                        '200':
                          description: OK
                    post:
                      summary: Create order
                      operationId: createOrder
                      responses:
                        '201':
                          description: Created
                  /orders/{orderId}:
                    get:
                      summary: Get order details
                      operationId: getOrder
                      parameters:
                        - name: orderId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '200':
                          description: OK
                    put:
                      summary: Update order
                      operationId: updateOrder
                      parameters:
                        - name: orderId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '200':
                          description: OK
                  /orders/{orderId}/items:
                    get:
                      summary: List order items
                      operationId: listOrderItems
                      parameters:
                        - name: orderId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '200':
                          description: OK
                  /orders/{orderId}/items/{itemId}:
                    get:
                      summary: Get specific order item
                      operationId: getOrderItem
                      parameters:
                        - name: orderId
                          in: path
                          required: true
                          schema:
                            type: string
                        - name: itemId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '200':
                          description: OK
                    delete:
                      summary: Remove item from order
                      operationId: removeOrderItem
                      parameters:
                        - name: orderId
                          in: path
                          required: true
                          schema:
                            type: string
                        - name: itemId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '204':
                          description: Removed
                  /customers/{customerId}/orders:
                    get:
                      summary: List orders for customer
                      operationId: listCustomerOrders
                      parameters:
                        - name: customerId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '200':
                          description: OK
                """;

        OpenApiImportResult result = parser.parse(spec);

        assertEquals("Enterprise Order Management API", result.getApiTitle());
        assertEquals("3.2.1", result.getApiVersion());
        assertEquals(8, result.getTotalEndpoints());

        // Should detect multiple path parameters
        assertTrue(result.getAvailableLookupFields().contains("orderId"));
        assertTrue(result.getAvailableLookupFields().contains("itemId"));
        assertTrue(result.getAvailableLookupFields().contains("customerId"));

        // First path parameter encountered should be suggested
        assertEquals("orderId", result.getSuggestedLookupField());

        // Verify nested path parameters are correctly detected
        EndpointInfo orderItemEndpoint = result.getEndpoints().stream()
                .filter(e -> e.getPath().equals("/orders/{orderId}/items/{itemId}") && e.getMethod().equals("GET"))
                .findFirst()
                .orElse(null);
        assertNotNull(orderItemEndpoint);
        assertEquals(2, orderItemEndpoint.getPathParameters().size());
        assertTrue(orderItemEndpoint.getPathParameters().contains("orderId"));
        assertTrue(orderItemEndpoint.getPathParameters().contains("itemId"));
    }

    @Test
    void shouldHandlePathLevelParameters() {
        String spec = """
                openapi: "3.0.3"
                info:
                  title: Account API
                  version: "1.0.0"
                paths:
                  /accounts/{accountId}:
                    parameters:
                      - name: accountId
                        in: path
                        required: true
                        schema:
                          type: string
                    get:
                      summary: Get account
                      operationId: getAccount
                      responses:
                        '200':
                          description: OK
                    put:
                      summary: Update account
                      operationId: updateAccount
                      responses:
                        '200':
                          description: OK
                """;

        OpenApiImportResult result = parser.parse(spec);

        assertEquals(2, result.getTotalEndpoints());

        // Path-level parameters should be inherited by operations
        for (EndpointInfo endpoint : result.getEndpoints()) {
            assertTrue(endpoint.getPathParameters().contains("accountId"));
        }
        assertEquals("accountId", result.getSuggestedLookupField());
    }

    @Test
    void shouldHandleAllHttpMethods() {
        String spec = """
                openapi: "3.0.3"
                info:
                  title: Full Methods API
                  version: "1.0.0"
                paths:
                  /resources/{resourceId}:
                    get:
                      summary: Get resource
                      parameters:
                        - name: resourceId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '200':
                          description: OK
                    post:
                      summary: Create sub-resource
                      parameters:
                        - name: resourceId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '201':
                          description: Created
                    put:
                      summary: Update resource
                      parameters:
                        - name: resourceId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '200':
                          description: Updated
                    delete:
                      summary: Delete resource
                      parameters:
                        - name: resourceId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '204':
                          description: Deleted
                    patch:
                      summary: Patch resource
                      parameters:
                        - name: resourceId
                          in: path
                          required: true
                          schema:
                            type: string
                      responses:
                        '200':
                          description: Patched
                """;

        OpenApiImportResult result = parser.parse(spec);

        assertEquals(5, result.getTotalEndpoints());
        assertEquals(1, result.getMethodCounts().get("GET"));
        assertEquals(1, result.getMethodCounts().get("POST"));
        assertEquals(1, result.getMethodCounts().get("PUT"));
        assertEquals(1, result.getMethodCounts().get("DELETE"));
        assertEquals(1, result.getMethodCounts().get("PATCH"));
    }
}
