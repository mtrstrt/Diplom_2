import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class StellarBurgersClient {
    private static final String BASE_URL = "https://stellarburgers.education-services.ru";
    private static final String REGISTER_ENDPOINT = "/api/auth/register";
    private static final String LOGIN_ENDPOINT = "/api/auth/login";
    private static final String ORDERS_ENDPOINT = "/api/orders";
    private static final String INGREDIENTS_ENDPOINT = "/api/ingredients";
    private static final String USER_ENDPOINT = "/api/auth/user";

    private RequestSpecification baseSpec() {
        return given()
                .filter(new AllureRestAssured())
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON);
    }

    @Step("Создание пользователя: {user.email}")
    public Response createUser(User user) {
        return baseSpec()
                .body(user)
                .when()
                .post(REGISTER_ENDPOINT);
    }

    @Step("Логин пользователя: {user.email}")
    public Response loginUser(User user) {
        return baseSpec()
                .body(user)
                .when()
                .post(LOGIN_ENDPOINT);
    }

    @Step("Создание заказа")
    public Response createOrder(Order order, String token) {
        RequestSpecification request = baseSpec();

        if (token != null && !token.isEmpty()) {
            request.header("Authorization", token);
        }

        return request
                .body(order)
                .when()
                .post(ORDERS_ENDPOINT);
    }

    @Step("Получение списка ингредиентов")
    public Response getIngredients() {
        return baseSpec()
                .when()
                .get(INGREDIENTS_ENDPOINT);
    }

    @Step("Удаление пользователя")
    public Response deleteUser(String token) {
        return baseSpec()
                .header("Authorization", token)
                .when()
                .delete(USER_ENDPOINT);
    }
}
