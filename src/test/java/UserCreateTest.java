import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@Feature("Создание пользователя")
public class UserCreateTest extends BaseTest {

    @Test
    @Story("Создание уникального пользователя")
    @Description("Проверка создания нового уникального пользователя")
    public void createUniqueUserTest() {
        User user = createUniqueUser();

        System.out.println("Attempting to create user with email: " + user.getEmail());

        var response = client.createUser(user);

        System.out.println("Create user response status: " + response.statusCode());
        System.out.println("Create user response body: " + response.getBody().asString());

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(user.getEmail()))
                .body("user.name", equalTo(user.getName()));

        String token = response.jsonPath().getString("accessToken");
        if (token != null) {
            createdUserTokens.add(token);
        }
    }

    @Test
    @Story("Создание пользователя без обязательного поля")
    @Description("Проверка ошибки при создании пользователя без имени")
    public void createUserWithoutNameTest() {
        User user = User.builder()
                .email(generateUniqueEmail())
                .password("Password123!")
                .build();

        var response = client.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @Story("Создание пользователя без обязательного поля")
    @Description("Проверка ошибки при создании пользователя без пароля")
    public void createUserWithoutPasswordTest() {
        User user = User.builder()
                .email(generateUniqueEmail())
                .name("TestUser")
                .build();

        var response = client.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @Story("Создание пользователя без обязательного поля")
    @Description("Проверка ошибки при создании пользователя без email")
    public void createUserWithoutEmailTest() {
        User user = User.builder()
                .password("Password123!")
                .name("TestUser")
                .build();

        var response = client.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}