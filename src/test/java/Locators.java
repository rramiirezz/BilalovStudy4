public class Locators {
    public static final String BASE_URL = "http://localhost:8080";
    public static final String NAME_GOOD_FIELD_PATH = "//*[@id='n-name']";
    public static final String PRICE_GOOD_FIELD_PATH = "//*[@id='n-price']";
    public static final String CREATE_GOOD_BUTTON_PATH = "//*[@id='add-btn']";
    public static final String RETURN_TO_SITE_BUTTON_PATH = "//*[@href='/']";
    public static final String ADD_GOOD_TO_SHOPPING_CART_BUTTON_PATH = "//*[@data-action='add-to-cart' and @data-name='картошка']";
    public static final String ADD_API_GOOD_TO_SHOPPING_CART_BUTTON_PATH = "//*[@data-action='add-to-cart' and @data-name='свекла']";
    public static final String SHOPPING_CART_BUTTON_PATH = "//*[@id='open-cart-btn']";
    public static final String NAME_GOOD_PRODUCT_CARD_PATH ="//*[@data-name='картошка']/h4[text()='картошка']";
    public static final String PRICE_GOOD_PRODUCT_CARD_PATH ="//*[@data-name='картошка']/*[text()='2.6 ₽']";
    public static final String NAME_GOOD_CART_ITEM_PATH = "//*[@class='cart-item']//b[text()='картошка']";
    public static final String PRICE_GOOD_CART_ITEM_PATH = "//div[@class='cart-item']//*[text()[contains(., '2.6')]]";
    public static final String COUNT_GOOD_CART_ITEM_PATH = "//*[@class='cart-item' and .//b[text()='картошка']]/*[@class='qty-controls']/span";
    public static final String LOGIN_FIELD_PATH = "//*[@id='username']";
    public static final String PASSWORD_FIELD_PATH = "//*[@id='password']";
    public static final String SIGN_IN_BUTTON_PATH = "//*[@type='submit']";
    public static final String ADMIN_PANEL_BUTTON_PATH = "//*[@href='/admin']";
    public static final String ERROR_ALERT_PATH = "//*[@class='alert alert-danger'][text()='Bad credentials']";
    public static final String MAKE_ORDER_BUTTON_PATH = "//*[@id='makeOrder']";
    public static final String EXPENSIVE_GOOD_TO_SHOPPING_CART_BUTTON_PATH = "//*[@data-action='add-to-cart' and @data-name='манго']";
    public static final String INCREASE_QUANTITY_BUTTON_PATH = "//*[@class='product-card' and @data-name='картошка']//*[@data-step='1']";
    public static final String ORDER_TOAST_PATH = "//*[@class='toast' and text()='Заказ принят в обработку!']";
    public static final String ADD_GOOD_TOAST_PATH = "//*[@class='toast' and text()='Товар успешно добавлен!']";
    public static final String TOTAL_PRICE_PATH = "//*[@id='total-price']";
    public static final String SAVE_BUTTON_PATH = "//*[@value='свекла']/../following-sibling::td/*[@data-action='update']";
    public static final String EDIT_PRICE_FIELD_PATH = "//*[@value='свекла']/../following-sibling::td/*[@value='3.4']";
    public static final String EDIT_PRICE_GOOD_CART_ITEM_PATH = "//*[@data-name='свекла']/*[text()='10 ₽']";
}