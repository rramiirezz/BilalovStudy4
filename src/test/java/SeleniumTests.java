import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SeleniumTests {

    WebDriver driver;
    Config config = ConfigFactory.load("config");

    String login = config.getString("admin.login");
    String password = config.getString("admin.password");
    String nameGood = config.getString("name.good");
    String priceGood = config.getString("price.good");
    String baseUrl = config.getString("base.url");

    @BeforeEach
    void setup(){
        System.out.println("name.good: " + nameGood);
        System.out.println("price.good: " + priceGood);
        System.out.println("base.url: " + baseUrl);

        driver = new ChromeDriver();
        driver.get(baseUrl);
    }

    //Добавить товар через админку, выйти на витрину и проверить, что товар отображается.
    @Order(1)
    @Test
    void addGoodAndVerifyVisibilityTest() {
        driver.findElement(By.xpath(Locators.ADMIN_PANEL_BUTTON_PATH)).click();

        driver.findElement(By.xpath(Locators.LOGIN_FIELD_PATH)).sendKeys(login);
        driver.findElement(By.xpath(Locators.PASSWORD_FIELD_PATH)).sendKeys(password);
        driver.findElement(By.xpath(Locators.SIGN_IN_BUTTON_PATH)).click();

        driver.findElement(By.xpath(Locators.NAME_GOOD_FIELD_PATH)).sendKeys(nameGood);
        driver.findElement(By.xpath(Locators.PRICE_GOOD_FIELD_PATH)).sendKeys(priceGood);
        driver.findElement(By.xpath(Locators.CREATE_GOOD_BUTTON_PATH)).click();

        driver.findElement(By.xpath(Locators.RETURN_TO_SITE_BUTTON_PATH)).click();

        Assertions.assertThat(driver.findElement(By.xpath(Locators.NAME_GOOD_PRODUCT_CARD_PATH)).getText())
                .as("Наименование товара соответствует - " + nameGood)
                .isEqualTo(nameGood);
        Assertions.assertThat(driver.findElement(By.xpath(Locators.PRICE_GOOD_PRODUCT_CARD_PATH)).getText())
                .as("Цена товара соответствует - " + priceGood)
                .contains(priceGood);
    }

    //Добавить товар в корзину и проверить, что он отображается.
    @Order(2)
    @Test
    void addItemToCartAndConfirmVisibilityTest() {
        driver.findElement(By.xpath(Locators.ADD_GOOD_TO_SHOPPING_CART_BUTTON_PATH)).click();
        driver.findElement(By.xpath(Locators.SHOPPING_CART_BUTTON_PATH)).click();

        Assertions.assertThat(driver.findElement(By.xpath(Locators.NAME_GOOD_CART_ITEM_PATH)).getText())
                .as("Наименование товара соответствует - " + nameGood)
                .isEqualTo(nameGood);
        Assertions.assertThat(driver.findElement(By.xpath(Locators.PRICE_GOOD_CART_ITEM_PATH)).getText())
                .as("Цена товара соответствует - " + priceGood)
                .contains(priceGood);
        Assertions.assertThat(driver.findElement(By.xpath(Locators.COUNT_GOOD_CART_ITEM_PATH)).getText())
                .as("Количество товара соответствует - 1")
                .isEqualTo("1");
    }

    //Проверить сохранение товаров в корзине после обновления страницы.
    @Order(3)
    @Test
    void verifyCartAfterRefreshPageTest() {
        driver.findElement(By.xpath(Locators.ADD_GOOD_TO_SHOPPING_CART_BUTTON_PATH)).click();
        driver.findElement(By.xpath(Locators.SHOPPING_CART_BUTTON_PATH)).click();

        driver.navigate().refresh();
        driver.findElement(By.xpath(Locators.SHOPPING_CART_BUTTON_PATH)).click();

        Assertions.assertThat(driver.findElement(By.xpath(Locators.NAME_GOOD_CART_ITEM_PATH)).getText())
                .as("Наименование товара соответствует - " + nameGood)
                .isEqualTo(nameGood);
        Assertions.assertThat(driver.findElement(By.xpath(Locators.PRICE_GOOD_CART_ITEM_PATH)).getText())
                .as("Цена товара соответствует - " + priceGood)
                .contains(priceGood);
        Assertions.assertThat(driver.findElement(By.xpath(Locators.COUNT_GOOD_CART_ITEM_PATH)).getText())
                .as("Количество товара соответствует - 1")
                .isEqualTo("1");
    }

    //Попытаться войти в админку с неверным логином и паролем.
    @Order(4)
    @Test
    void verifyAdminLoginFailureTest() {
        driver.findElement(By.xpath(Locators.ADMIN_PANEL_BUTTON_PATH)).click();

        driver.findElement(By.xpath(Locators.LOGIN_FIELD_PATH)).sendKeys("aadmin");
        driver.findElement(By.xpath(Locators.PASSWORD_FIELD_PATH)).sendKeys("ssecret123");
        driver.findElement(By.xpath(Locators.SIGN_IN_BUTTON_PATH)).click();

        Assertions.assertThat(driver.findElement(By.xpath(Locators.ERROR_ALERT_PATH)).getText())
                .as("Отображается ошибка с текстом: Bad credentials")
                .isEqualTo("Bad credentials");
    }

    @AfterEach
    void tearDown(){
        driver.quit();
    }
}