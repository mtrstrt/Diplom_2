import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@Feature("Создание заказа")
public class OrderCreateTest extends BaseTest {
    private String validIngredientHash;
    private String secondValidIngredientHash;
    private String authToken;

    @Before
    public void setUp() {
        super.setUp();
        loadIngredients();
        registerUserAndSaveToken();
    }

    @Test
    @Story("Создание заказа с авторизацией")
    @Description("Проверка создания заказа с авторизацией и валидными ингредиентами")
    public void createOrderWithAuthTest() {
        Order order = Order.builder()
                .ingredients(Arrays.asList(validIngredientHash, secondValidIngredientHash))
                .build();

        client.createOrder(order, authToken)
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @Test
    @Story("Создание заказа без авторизации")
    @Description("Проверка создания заказа без авторизации. По документации ручка требует "
            + "авторизации, однако стенд возвращает 200 и создаёт заказ. Тест фиксирует "
            + "фактическое поведение, расхождение с документацией вынесено в баг-репорт")
    public void createOrderWithoutAuthTest() {
        Order order = Order.builder()
                .ingredients(Arrays.asList(validIngredientHash, secondValidIngredientHash))
                .build();

        client.createOrder(order, null)
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @Story("Создание заказа без ингредиентов")
    @Description("Проверка ошибки при создании заказа без ингредиентов")
    public void createOrderWithoutIngredientsTest() {
        Order order = Order.builder()
                .ingredients(Collections.emptyList())
                .build();

        client.createOrder(order, authToken)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @Story("Создание заказа с неверным хешем ингредиентов")
    @Description("Проверка ошибки при создании заказа с неверным хешем ингредиентов")
    public void createOrderWithInvalidIngredientHashTest() {
        Order order = Order.builder()
                .ingredients(Collections.singletonList("invalid_hash_12345"))
                .build();

        client.createOrder(order, authToken)
                .then()
                .statusCode(SC_INTERNAL_SERVER_ERROR);
    }

    @Step("Получение хешей ингредиентов из справочника")
    private void loadIngredients() {
        Response response = client.getIngredients();
        response.then().statusCode(SC_OK);

        List<String> availableIngredients = response.jsonPath().getList("data._id");
        validIngredientHash = availableIngredients.get(0);
        secondValidIngredientHash = availableIngredients.get(1);
    }

    @Step("Регистрация пользователя и получение токена")
    private void registerUserAndSaveToken() {
        User user = createUniqueUser();
        Response response = client.createUser(user);
        response.then().statusCode(SC_OK);

        authToken = response.jsonPath().getString("accessToken");
        saveTokenForCleanup(authToken);
    }
}
