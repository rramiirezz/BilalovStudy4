import io.restassured.response.Response;
import org.assertj.core.api.Assertions;

public class RestApiAssert {
    private Response response;

    public RestApiAssert (Response response){
        this.response = response;
    }

    public static RestApiAssert assertThat(Response response){
        return new RestApiAssert(response);
    }

    public RestApiAssert statusCode (int statusCode){
        Assertions.assertThat(statusCode)
                .withFailMessage(String.format("Код ответа [%s] не соответсвует ожидаемому", response.statusCode(), statusCode))
                .isEqualTo(response.statusCode());
        return this;
    }

    public RestApiAssert notNull (){
        Assertions.assertThat(response)
                .withFailMessage("Ответ пустой, а ожидем JSON")
                .isNotNull();
        return this;
    }

    public RestApiAssert contains (String message){
        boolean text = response.asString().contains(message);
        Assertions.assertThat(text)
                .withFailMessage("Ответ не содержит необходимого значения [%s]", message)
                .isTrue();
        return this;
    }
}