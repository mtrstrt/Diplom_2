import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class StellarBurgersClient {
    private static final String BASE_URL = "https://stellarburgers.education-services.ru";
    private static final String REGISTER_ENDPOINT = "/api/auth/register";
    private static final String LOGIN_ENDPOINT = "/api/auth/login";
    private static final String ORDERS_ENDPOINT = "/api/orders";
    private static final String INGREDIENTS_ENDPOINT = "/api/ingredients";
    private static final String USER_ENDPOINT = "/api/auth/user";

    public Response createUser(User user) {
        return given()
                .header("Content-Type", "application/json")
                .body(user)
                .when()
                .post(BASE_URL + REGISTER_ENDPOINT);
    }

    public Response loginUser(User user) {
        return given()
                .header("Content-Type", "application/json")
                .body(user)
                .when()
                .post(BASE_URL + LOGIN_ENDPOINT);
    }

    public Response createOrder(Order order, String token) {
        var request = given()
                .header("Content-Type", "application/json");

        if (token != null && !token.isEmpty()) {
            request.header("Authorization", token);
        }

        return request
                .body(order)
                .when()
                .post(BASE_URL + ORDERS_ENDPOINT);
    }

    public Response getIngredients() {
        return given()
                .header("Content-Type", "application/json")
                .when()
                .get(BASE_URL + INGREDIENTS_ENDPOINT);
    }

    public Response deleteUser(String token) {
        return given()
                .header("Content-Type", "application/json")
                .header("Authorization", token)
                .when()
                .delete(BASE_URL + USER_ENDPOINT);
    }
}