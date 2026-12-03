import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import org.junit.jupiter.api.*;

import static com.codeborne.selenide.Selenide.$x;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SelenideTests {

    Config config = ConfigFactory.load("config");

    String login = config.getString("admin.login");
    String password = config.getString("admin.password");
    String nameGood = config.getString("name.good");
    String priceGood = config.getString("price.good");
    String baseUrl = config.getString("base.url");
    public final String expensiveNameGood = "манго";
    public final String expensivePriceGood = "305";

    @BeforeEach
    void setup(){
        System.out.println("name.good: " + nameGood);
        System.out.println("price.good: " + priceGood);
        System.out.println("base.url: " + baseUrl);

        Selenide.open(baseUrl);
    }

    //Добавить товар через админку, выйти на витрину и проверить, что товар отображается.
    @Order(1)
    @Test
    void addGoodAndVerifyVisibilityTest() {
        $x(Locators.ADMIN_PANEL_BUTTON_PATH).click();

        $x(Locators.LOGIN_FIELD_PATH).sendKeys(login);
        $x(Locators.PASSWORD_FIELD_PATH).sendKeys(password);
        $x(Locators.SIGN_IN_BUTTON_PATH).click();

        $x(Locators.NAME_GOOD_FIELD_PATH).sendKeys(nameGood);
        $x(Locators.PRICE_GOOD_FIELD_PATH).sendKeys(priceGood);
        $x(Locators.CREATE_GOOD_BUTTON_PATH).click();

        $x(Locators.RETURN_TO_SITE_BUTTON_PATH).click();

        $x(Locators.NAME_GOOD_PRODUCT_CARD_PATH).shouldBe(Condition.text(nameGood));
        $x(Locators.PRICE_GOOD_PRODUCT_CARD_PATH).shouldBe(Condition.text(priceGood));
    }

    //Добавить товар в корзину и проверить, что он отображается.
    @Order(2)
    @Test
    void addItemToCartAndConfirmVisibilityTest() {
        $x(Locators.ADD_GOOD_TO_SHOPPING_CART_BUTTON_PATH).click();
        $x(Locators.SHOPPING_CART_BUTTON_PATH).click();

        $x(Locators.NAME_GOOD_CART_ITEM_PATH).shouldBe(Condition.text(nameGood));
        $x(Locators.PRICE_GOOD_CART_ITEM_PATH).shouldBe(Condition.text(priceGood));
        $x(Locators.COUNT_GOOD_CART_ITEM_PATH).shouldBe(Condition.text("1"));
    }

    //Проверить сохранение товаров в корзине после обновления страницы.
    @Order(3)
    @Test
    void verifyCartAfterRefreshPageTest() {
        $x(Locators.ADD_GOOD_TO_SHOPPING_CART_BUTTON_PATH).click();
        $x(Locators.SHOPPING_CART_BUTTON_PATH).click();

        Selenide.refresh();
        $x(Locators.SHOPPING_CART_BUTTON_PATH).click();

        $x(Locators.NAME_GOOD_CART_ITEM_PATH).shouldBe(Condition.text(nameGood));
        $x(Locators.PRICE_GOOD_CART_ITEM_PATH).shouldBe(Condition.text(priceGood));
        $x(Locators.COUNT_GOOD_CART_ITEM_PATH).shouldBe(Condition.text("1"));
    }

    //Попытаться войти в админку с неверным логином и паролем.
    @Order(4)
    @Test
    void verifyAdminLoginFailureTest() {
        $x(Locators.ADMIN_PANEL_BUTTON_PATH).click();

        $x(Locators.LOGIN_FIELD_PATH).sendKeys("aadmin");
        $x(Locators.PASSWORD_FIELD_PATH).sendKeys("ssecret123");
        $x(Locators.SIGN_IN_BUTTON_PATH).click();

        $x(Locators.ERROR_ALERT_PATH).shouldBe(Condition.text("Bad credentials"));
    }

    /* 2.5. Добавить в корзину товаров более чем на 300 рублей и нажать на кнопку «Оформить заказ».
    Проверить, что отображается JS Alert.*/
    @Order(5)
    @Test
    void verifyJsAlertAppearsWhenCartTotalIsMoreThan300RublesTest() {
        $x(Locators.ADMIN_PANEL_BUTTON_PATH).click();

        $x(Locators.LOGIN_FIELD_PATH).sendKeys(login);
        $x(Locators.PASSWORD_FIELD_PATH).sendKeys(password);
        $x(Locators.SIGN_IN_BUTTON_PATH).click();

        $x(Locators.NAME_GOOD_FIELD_PATH).sendKeys(expensiveNameGood);
        $x(Locators.PRICE_GOOD_FIELD_PATH).sendKeys(expensivePriceGood);
        $x(Locators.CREATE_GOOD_BUTTON_PATH).click();

        $x(Locators.RETURN_TO_SITE_BUTTON_PATH).click();

        $x(Locators.EXPENSIVE_GOOD_TO_SHOPPING_CART_BUTTON_PATH).click();
        $x(Locators.SHOPPING_CART_BUTTON_PATH).click();

        $x(Locators.MAKE_ORDER_BUTTON_PATH).click();

        assertThat(Selenide.switchTo().alert().getText())
                .isEqualTo("[SmartShop]: Денег не хватает! Сумма 305 ₽ превышает лимит 300 ₽.");
    }

    @AfterEach
    void tearDown(){
        Selenide.closeWebDriver();
    }
}