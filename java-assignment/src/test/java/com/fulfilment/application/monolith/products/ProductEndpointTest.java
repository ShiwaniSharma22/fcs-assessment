
package com.fulfilment.application.monolith.products;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class ProductEndpointTest {

  @Test
  @DisplayName("Given products exist, When performing CRUD operations, Then manage products successfully")
  public void testCrudProduct() {
    final String path = "product";

    given()
            .when()
            .get(path)
            .then()
            .statusCode(200)
            .body(containsString("TONSTAD"),
                    containsString("KALLAX"),
                    containsString("BESTÅ"));

    given()
            .when()
            .delete(path + "/1")
            .then()
            .statusCode(204);

    given()
            .when()
            .get(path)
            .then()
            .statusCode(200)
            .body(not(containsString("TONSTAD")),
                    containsString("KALLAX"),
                    containsString("BESTÅ"));
  }

  @Test
  @DisplayName("Given a product exists, When retrieving it by ID, Then return the product")
  public void shouldGetProductById() {
    given()
            .when()
            .get("product/2")
            .then()
            .statusCode(200)
            .body("name", containsString("KALLAX"));
  }

  @Test
  @DisplayName("Given a product does not exist, When retrieving it by ID, Then return not found")
  public void shouldReturnNotFoundForMissingProduct() {
    given()
            .when()
            .get("product/999999")
            .then()
            .statusCode(404);
  }

  @Test
  @DisplayName("Given a valid product, When creating it, Then return created")
  public void shouldCreateProduct() {
    String productJson = """
                {
                    "name": "TEST-PRODUCT-CREATE",
                    "description": "Test product",
                    "price": 100.00,
                    "stock": 10
                }
                """;

    given()
            .contentType(ContentType.JSON)
            .body(productJson)
            .when()
            .post("product")
            .then()
            .statusCode(201)
            .body("name", equalTo("TEST-PRODUCT-CREATE"));
  }

  @Test
  @DisplayName("Given a product with an ID, When creating it, Then reject the request")
  public void shouldRejectProductWithExistingId() {
    String productJson = """
                {
                    "id": 100,
                    "name": "INVALID-PRODUCT"
                }
                """;

    given()
            .contentType(ContentType.JSON)
            .body(productJson)
            .when()
            .post("product")
            .then()
            .statusCode(422);
  }

  @Test
  @DisplayName("Given a valid product, When updating it, Then return the updated product")
  public void shouldUpdateProduct() {
    String productJson = """
                {
                    "name": "UPDATED-KALLAX",
                    "description": "Updated description",
                    "price": 150.00,
                    "stock": 20
                }
                """;

    given()
            .contentType(ContentType.JSON)
            .body(productJson)
            .when()
            .put("product/2")
            .then()
            .statusCode(200)
            .body("name", equalTo("UPDATED-KALLAX"))
            .body("description", equalTo("Updated description"))
            .body("stock", equalTo(20));
  }

  @Test
  @DisplayName("Given a product without a name, When updating it, Then reject the request")
  public void shouldRejectUpdateWithoutName() {
    String productJson = """
                {
                    "description": "Updated description",
                    "stock": 20
                }
                """;

    given()
            .contentType(ContentType.JSON)
            .body(productJson)
            .when()
            .put("product/2")
            .then()
            .statusCode(422);
  }

  @Test
  @DisplayName("Given a product does not exist, When updating it, Then return not found")
  public void shouldReturnNotFoundWhenUpdatingMissingProduct() {
    String productJson = """
                {
                    "name": "MISSING-PRODUCT",
                    "stock": 10
                }
                """;

    given()
            .contentType(ContentType.JSON)
            .body(productJson)
            .when()
            .put("product/999999")
            .then()
            .statusCode(404);
  }

  @Test
  @DisplayName("Given a product does not exist, When deleting it, Then return not found")
  public void shouldReturnNotFoundWhenDeletingMissingProduct() {
    given()
            .when()
            .delete("product/999999")
            .then()
            .statusCode(404);
  }
}
