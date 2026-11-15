import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static com.codeborne.selenide.Selenide.$x;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ThirdExampleUiTests {

    public final String login = "admin";
    public final String password = "secret123";
    public final String nameGood = "картошка";
    public final String priceGood = "2.6";
    private static Long goodId;

    @BeforeEach
    void setup(){
        //Добавление товара через Api
        Object body = """
                        {
                          "name": "свекла",
                          "price": 3.4
                        }
                        """;
        String postEndPointPath = "/goods/add";
        Response postResponse = RestApiSecondExampleTests.api.post(postEndPointPath, body);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode responseJson = mapper.readTree(postResponse.body().asString());
        goodId = responseJson.get("data").get("id").asLong();

        Selenide.open(Locators.BASE_URL);
    }

    /*3.1. Добавить три единицы товара в корзину и оплатить их (общая стоимость не должна превышать 300 рублей).
    Проверить уведомление об обработке заказа.*/
    @Order(2)
    @Test
    void confirmOrderProcessedNotificationTest() {
        $x(Locators.INCREASE_QUANTITY_BUTTON_PATH).click();
        $x(Locators.INCREASE_QUANTITY_BUTTON_PATH).click();
        $x(Locators.ADD_GOOD_TO_SHOPPING_CART_BUTTON_PATH).click();

        $x(Locators.SHOPPING_CART_BUTTON_PATH).click();
        $x(Locators.MAKE_ORDER_BUTTON_PATH).click();

        $x(Locators.ORDER_TOAST_PATH).shouldBe(Condition.text("Заказ принят в обработку!"));
    }

    //3.2. Добавить в корзину несколько разных товаров и проверить, что общая цена в корзине считается корректно.
    @Order(3)
    @Test
    void confirmTotalPriceTest() {
        $x(Locators.ADD_GOOD_TO_SHOPPING_CART_BUTTON_PATH).click();
        $x(Locators.ADD_API_GOOD_TO_SHOPPING_CART_BUTTON_PATH).click();

        $x(Locators.SHOPPING_CART_BUTTON_PATH).click();

        $x(Locators.TOTAL_PRICE_PATH).shouldBe(Condition.text("6"));
    }

    //3.3. Войти в админку и добавить товар. Проверить уведомление после добавления товара.
    @Order(1)
    @Test
    void confirmItemAddedNotificationTest() {
        $x(Locators.ADMIN_PANEL_BUTTON_PATH).click();

        $x(Locators.LOGIN_FIELD_PATH).sendKeys(login);
        $x(Locators.PASSWORD_FIELD_PATH).sendKeys(password);
        $x(Locators.SIGN_IN_BUTTON_PATH).click();

        $x(Locators.NAME_GOOD_FIELD_PATH).sendKeys(nameGood);
        $x(Locators.PRICE_GOOD_FIELD_PATH).sendKeys(priceGood);
        $x(Locators.CREATE_GOOD_BUTTON_PATH).click();

        $x(Locators.ADD_GOOD_TOAST_PATH).shouldBe(Condition.text("Товар успешно добавлен!"));
    }

    //3.4. Войти в админку и отредактировать товар. Выйти на список товаров и проверить, что изменения применились.
    @Order(4)
    @Test
    void confirmUpdatedProductAppearsInListAfterAdminEditTest() {
        $x(Locators.ADMIN_PANEL_BUTTON_PATH).click();

        $x(Locators.LOGIN_FIELD_PATH).sendKeys(login);
        $x(Locators.PASSWORD_FIELD_PATH).sendKeys(password);
        $x(Locators.SIGN_IN_BUTTON_PATH).click();

        $x(Locators.EDIT_PRICE_FIELD_PATH).clear();
        $x(Locators.EDIT_PRICE_FIELD_PATH).sendKeys("10");
        $x(Locators.SAVE_BUTTON_PATH).click();

        $x(Locators.RETURN_TO_SITE_BUTTON_PATH).click();

        $x(Locators.EDIT_PRICE_GOOD_CART_ITEM_PATH).shouldBe(Condition.text("10"));
    }

    @AfterEach
    void tearDown(){
        // Удаление товара через Api
        String idEndPointPath = "/goods/{id}";
        RestApiSecondExampleTests.api.delete(idEndPointPath, goodId);

        Selenide.closeWebDriver();
    }
}