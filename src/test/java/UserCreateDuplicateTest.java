import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.Test;

import static org.hamcrest.Matchers.equalTo;

@Feature("Создание пользователя")
public class UserCreateDuplicateTest extends BaseTest {

    @Test
    @Story("Создание дубликата пользователя")
    @Description("Проверка ошибки при создании уже существующего пользователя")
    public void createDuplicateUserTest() {
        User user = createUniqueUser();
        var firstResponse = client.createUser(user);

        System.out.println("First create status: " + firstResponse.statusCode());
        System.out.println("First create body: " + firstResponse.getBody().asString());

        firstResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));

        String token = firstResponse.jsonPath().getString("accessToken");
        if (token != null) {
            createdUserTokens.add(token);
        }

        var secondResponse = client.createUser(user);

        System.out.println("Second create status: " + secondResponse.statusCode());
        System.out.println("Second create body: " + secondResponse.getBody().asString());

        secondResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }
}