import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class RestApiBuilder {

    private final String baseUrl = "http://localhost:8080";
    private final String login = "admin";
    private final String password = "secret123";

    RequestSpecification requestSpecification = new RequestSpecBuilder()
            .setBaseUri(baseUrl)
            .setAuth(RestAssured.basic(login, password))
            .log(LogDetail.ALL)
            .build();

    public Response get (String endPointPath, Long id){
        return given()
                .spec(requestSpecification)
                .pathParam("id", id)
                .when()
                .get(endPointPath);
    }

    public Response post (String endPointPath, Object body){
        return given()
                .spec(requestSpecification)
                .contentType("application/json")
                .body(body)
                .when()
                .post(endPointPath);
    }

    public Response patch (String endPointPath, Object body, Long id){
        return given()
                .spec(requestSpecification)
                .pathParam("id", id)
                .contentType("application/json")
                .body(body)
                .when()
                .patch(endPointPath);
    }

    public Response delete (String endPointPath, Long id){
        return given()
                .spec(requestSpecification)
                .pathParam("id", id)
                .when()
                .delete(endPointPath);
    }
}