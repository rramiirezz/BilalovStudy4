import com.codeborne.selenide.DragAndDropOptions;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ThirdExampleUiTests {

    Config config = ConfigFactory.load("config");

    String login = config.getString("admin.login");
    String password = config.getString("admin.password");
    String nameGood = config.getString("name.good");
    String priceGood = config.getString("price.good");
    String baseUrl = config.getString("base.url");
    String idEndPointPath = config.getString("endpoint.get.by.id");
    String postEndPointPath = config.getString("endpoint.add.good");
    private static Long goodId;
    SelenideElement potatoesCart = $x(Locators.POTATOES_CART_PATH);
    SelenideElement cartButton = $x(Locators.SHOPPING_CART_BUTTON_PATH);

    @BeforeEach
    void setup(){
        System.out.println("name.good: " + nameGood);
        System.out.println("price.good: " + priceGood);
        System.out.println("base.url: " + baseUrl);
        System.out.println("endpoint.get.by.id: " + idEndPointPath);
        System.out.println("endpoint.add.good: " + postEndPointPath);

        //Добавление товара через Api
        Object body = """
                        {
                          "name": "свекла",
                          "price": 3.4
                        }
                        """;
        Response postResponse = RestApiSecondExampleTests.api.post(postEndPointPath, body);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode responseJson = mapper.readTree(postResponse.body().asString());
        goodId = responseJson.get("data").get("id").asLong();

        Selenide.open(baseUrl);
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

        $x(Locators.ORDER_TOAST_PATH).shouldBe(text("Заказ принят в обработку!"));
    }

    //3.2. Добавить в корзину несколько разных товаров и проверить, что общая цена в корзине считается корректно.
    @Order(3)
    @Test
    void confirmTotalPriceTest() {
        $x(Locators.ADD_GOOD_TO_SHOPPING_CART_BUTTON_PATH).click();
        $x(Locators.ADD_API_GOOD_TO_SHOPPING_CART_BUTTON_PATH).click();

        $x(Locators.SHOPPING_CART_BUTTON_PATH).click();

        $x(Locators.TOTAL_PRICE_PATH).shouldBe(text("6"));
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

        $x(Locators.ADD_GOOD_TOAST_PATH).shouldBe(text("Товар успешно добавлен!"));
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

        $x(Locators.EDIT_PRICE_GOOD_CART_ITEM_PATH).shouldBe(text("10"));
    }

    @Order(5)
    @Test
    void dragAndDropItemToCartAndConfirmVisibilityTest() {
        potatoesCart.dragAndDrop(DragAndDropOptions.to(cartButton));

        $x(Locators.SHOPPING_CART_BUTTON_PATH).click();

        $x(Locators.NAME_GOOD_CART_ITEM_PATH).shouldBe(text(nameGood));
        $x(Locators.PRICE_GOOD_CART_ITEM_PATH).shouldBe(text(priceGood));
        $x(Locators.COUNT_GOOD_CART_ITEM_PATH).shouldBe(text("1"));
    }

    @Order(6)
    @Test
    void deleteAddedItemFromCartAndVerifyNotDisplayedTest() {
        $x(Locators.ADD_GOOD_TO_SHOPPING_CART_BUTTON_PATH).click();
        $x(Locators.SHOPPING_CART_BUTTON_PATH).click();

        $x(Locators.DELETE_CART_ITEM_PATH).click();

        $("#cart-items").shouldNotHave(text("картошка"));
        $("#total-price").shouldHave(exactText("0"));
    }

    @AfterEach
    void tearDown(){
        // Удаление товара через Api
        RestApiSecondExampleTests.api.delete(idEndPointPath, goodId);

        Selenide.closeWebDriver();
    }
}