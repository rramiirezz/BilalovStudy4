import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Tag("apiFirst")
public class RestApiFirstExampleTests {

    public record Request (String name, double price) {}

    private final String nameFirstGood = "cake";
    private final String nameSecondGood = "pie";
    private final double priceFirstGood = 12.5;
    private final double priceSecondGood = 2.3;
    private final String endPointPath = "/goods/list";

    static RestApiBuilder api = new RestApiBuilder();
    static RequestSpecification spec = api.requestSpecification;

    // task_1.1. Метод с использованием инструкций given(), when(), then() — проверить: код ответа и что тело ответа пустое
    @Test
    @Order(1)
    void emptyGoodsListTest(){
        given()
                .baseUri("http://localhost:8080")
                .queryParam("page",0)
                .queryParam("size", 500)
                .when()
                .get(endPointPath)
                .then()
                .statusCode(200)
                .body("goods", empty());
    }

    // task_1.2. Метод с использованием RequestSpecification и проверить: код ответа и что тело ответа пустое;
    @Test
    @Order(2)
    void emptyGoodsListWithRequestSpecificationTest(){
        given()
                .spec(spec)
                .queryParam("page",0)
                .queryParam("size", 500)
                .when()
                .get(endPointPath)
                .then()
                .statusCode(200)
                .body("goods", empty());
    }

    // task_1.3. Метод, который будет создавать один товар через эндпоинт POST /goods/add и проверять, что
    // GET /goods/list вернул его в списке через встроенные проверки REST Assured.
    @Test
    @Order(3)
    void addedGoodsShouldAppearInGoodsListWithRestAssuredTest(){
        given()
                .spec(spec)
                .contentType("application/json")
                .body(new RestApiFirstExampleTests.Request(nameFirstGood, priceFirstGood))
                .when()
                .post("/goods/add")
                .then()
                .statusCode(200);

        given()
                .spec(spec)
                .queryParam("size", 500)
                .when()
                .get("/goods/list")
                .then()
                .statusCode(200)
                .body("goods.name", hasItem(nameFirstGood))
                .body("goods.price", hasItem((float) priceFirstGood));
    }

    // task_1.4. Метод, который будет создавать один товар через эндпоинт POST /goods/add и проверять, что
    // GET /goods/list вернул его в списке через AssertJ.
    @Test
    @Order(4)
    void addedGoodsShouldAppearInGoodsListWithAssertJTest(){
        Response postResponse = given()
                .spec(spec)
                .contentType("application/json")
                .body(new RestApiFirstExampleTests.Request(nameSecondGood, priceSecondGood))
                .when()
                .post("/goods/add");
        Assertions.assertThat(postResponse.statusCode())
                .as("Код ответа должен быть 200")
                .isEqualTo(200);

        Response getResponse = given()
                .spec(spec)
                .queryParam("size", 500)
                .when()
                .get("/goods/list");
        getResponse.then().log().all();
        Assertions.assertThat(getResponse.statusCode())
                .as("Код ответа должен быть 200")
                .isEqualTo(200);
        Assertions.assertThat(getResponse.jsonPath().getList("goods.name"))
                .as("Есть товар с названием " + nameSecondGood)
                .contains(nameSecondGood);
        Assertions.assertThat(getResponse.jsonPath().getList("goods.price"))
                .as("Цена товара должна быть " + priceSecondGood)
                .contains((float) priceSecondGood);
    }
}