import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static io.restassured.RestAssured.given;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Tag("apiSecond")
public class RestApiSecondExampleTests {

    public record Request (String name, double price) {}

    Config config = ConfigFactory.load("config");

    private final String nameGood = "fish";
    private final double priceGood = 5.7;
    String idEndPointPath = config.getString("endpoint.get.by.id");
    String postEndPointPath = config.getString("endpoint.add.good");
    private static Long goodId;

    static RestApiBuilder api = new RestApiBuilder();
    static RequestSpecification spec = api.requestSpecification;

    @BeforeAll
    static void setup() {
        RestApiBuilder api = new RestApiBuilder();
        spec = api.requestSpecification;

        Response postResponse = given()
                .spec(spec)
                .contentType("application/json")
                .body(new Request("fish", 5.7))
                .when()
                .post("/goods/add");

        ObjectMapper mapper = new ObjectMapper();
        JsonNode responseJson = mapper.readTree(postResponse.body().asString());
        goodId = responseJson.get("data").get("id").asLong();

        Assertions.assertThat(postResponse.statusCode())
                .as("Товар fish должен быть создан")
                .isEqualTo(200);
    }

    //task_2 после вебинара
    @Test
    @Order(1)
    void addExistingGoodTest() {
        Object existingGoodBody = """
                        {
                          "name": "%s",
                          "price": %f
                        }
                        """.formatted(nameGood, priceGood);
        Response response = api.post(postEndPointPath, existingGoodBody);
        RestApiAssert.assertThat(response).statusCode(400);
    }

    @Test
    @Order(2)
    void getGoodByIdTest() {
        Response response = api.get(idEndPointPath, goodId);
        RestApiAssert.assertThat(response).statusCode(200).notNull().contains(nameGood);
    }

    @Test
    @Order(3)
    void updateGoodTest() {
        Object updateBody = """
                        {
                          "name": "%s",
                          "price": 2.2
                        }
                        """.formatted(nameGood);
        Response response = api.patch(idEndPointPath, updateBody, goodId);
        RestApiAssert.assertThat(response).statusCode(200).notNull().contains(nameGood);
    }

    @Test
    @Order(4)
    void deleteGoodTest() {
        Response response = api.delete(idEndPointPath, goodId);
        RestApiAssert.assertThat(response).statusCode(200);
    }

    @Test
    @Order(5)
    void updateGoodWithInvalidBodyTest() {
        Object invalidBody = """
                        {
                          "name": "paper"
                          "price": 1.1
                        }
                        """;
        Response response = api.patch(idEndPointPath, invalidBody, goodId);
        RestApiAssert.assertThat(response).statusCode(400);
    }

    @Test
    @Order(6)
    void deleteMissingGoodTest() {
        Response response = api.delete(idEndPointPath, goodId);
        RestApiAssert.assertThat(response).statusCode(404);
    }

    @Test
    @Order(7)
    void getMissingGoodTest() {
        Response response = api.get(idEndPointPath, goodId);
        RestApiAssert.assertThat(response).statusCode(404);
    }

    @Test
    @Order(8)
    void updateMissingGoodTest() {
        Object missingBody = """
                        {
                          "name": "pencil",
                          "price": 6.2
                        }
                        """;
        Response response = api.patch(idEndPointPath, missingBody, goodId);
        RestApiAssert.assertThat(response).statusCode(404);
    }
}