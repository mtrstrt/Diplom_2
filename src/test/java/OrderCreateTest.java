import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertTrue;

@Feature("Создание заказа")
public class OrderCreateTest extends BaseTest {
    private List<String> availableIngredients;
    private String validIngredientHash;
    private String secondValidIngredientHash;
    private String authToken;

    @Before
    public void setUp() {
        super.setUp();
        getIngredients();
        ensureUserExists();
    }

    private void getIngredients() {
        var response = client.getIngredients();
        response.then().statusCode(200);

        availableIngredients = response.jsonPath().getList("data._id");
        if (availableIngredients != null && availableIngredients.size() >= 2) {
            validIngredientHash = availableIngredients.get(0);
            secondValidIngredientHash = availableIngredients.get(1);
        }
    }

    private void ensureUserExists() {
        User user = createUniqueUser();
        var registerResponse = client.createUser(user);
        if (registerResponse.statusCode() == 200) {
            authToken = registerResponse.jsonPath().getString("accessToken");
            if (authToken != null) {
                createdUserTokens.add(authToken);
            }
        }
    }

    @Test
    @Story("Создание заказа с авторизацией")
    @Description("Проверка создания заказа с авторизацией и валидными ингредиентами")
    public void createOrderWithAuthTest() {
        Order order = Order.builder()
                .ingredients(Arrays.asList(validIngredientHash, secondValidIngredientHash))
                .build();

        var response = client.createOrder(order, authToken);

        System.out.println("Order with auth response: " + response.getBody().asString());

        assertTrue("Статус-код должен быть 200", response.statusCode() == 200);
        assertTrue("success должен быть true", response.jsonPath().getBoolean("success"));
        assertTrue("name не должен быть пустым", response.jsonPath().getString("name") != null);
        assertTrue("order.number не должен быть пустым", response.jsonPath().getString("order.number") != null);
    }

    @Test
    @Story("Создание заказа без авторизации")
    @Description("Проверка создания заказа без авторизации")
    public void createOrderWithoutAuthTest() {
        Order order = Order.builder()
                .ingredients(Arrays.asList(validIngredientHash, secondValidIngredientHash))
                .build();

        var response = client.createOrder(order, null);

        System.out.println("Order without auth response: " + response.getBody().asString());

        assertTrue("Статус-код должен быть 200 или 401",
                response.statusCode() == 200 || response.statusCode() == 401);
    }

    @Test
    @Story("Создание заказа без ингредиентов")
    @Description("Проверка ошибки при создании заказа без ингредиентов")
    public void createOrderWithoutIngredientsTest() {
        Order order = Order.builder()
                .ingredients(Arrays.asList())
                .build();

        var response = client.createOrder(order, authToken);

        System.out.println("Order without ingredients response: " + response.getBody().asString());

        assertTrue("Статус-код должен быть 400", response.statusCode() == 400);
    }

    @Test
    @Story("Создание заказа с неверным хешем ингредиентов")
    @Description("Проверка ошибки при создании заказа с неверным хешем ингредиентов")
    public void createOrderWithInvalidIngredientHashTest() {
        Order order = Order.builder()
                .ingredients(Arrays.asList("invalid_hash_12345"))
                .build();

        var response = client.createOrder(order, authToken);

        System.out.println("Order with invalid hash response: " + response.getBody().asString());

        assertTrue("Статус-код должен быть 500", response.statusCode() == 500);
    }
}