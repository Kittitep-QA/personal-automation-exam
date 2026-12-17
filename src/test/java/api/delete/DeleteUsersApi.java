package api.delete;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
// import static util.Assertions.assertAll;
import static util.Assertions.assertEquals;
import static util.Assertions.assertContentType;
import static util.Assertions.assertNonBlankString;
import static util.Assertions.assertStatusCode;

public final class DeleteUsersApi {
    private static final String USERS_ENDPOINT = "https://gorest.co.in/public/v2/users";

    private DeleteUsersApi() {
    }

    public static void deleteUser(String token, int userId) {
        Response response = given()
            .header("Authorization", "Bearer " + token)
            .pathParam("userId", userId)
        .when()
            .delete(USERS_ENDPOINT + "/{userId}")
        .then()
        .extract()
            .response();

        assertStatusCode(response, 204, "DELETE user responds with HTTP 204");
        assertEquals("", response.getBody().asString(), "DELETE user response has an empty body");
    }

    public static void verifyNonexistentUserRejected(String token, int userId) {
        Response response = given()
            .header("Authorization", "Bearer " + token)
            .pathParam("userId", userId)
        .when()
            .delete(USERS_ENDPOINT + "/{userId}")
        .then()
        .extract()
            .response();

        assertStatusCode(response, 404, "DELETE nonexistent user responds with HTTP 404");
        assertContentType(response, ContentType.JSON, "DELETE not-found response is JSON");
        assertNonBlankString(response.jsonPath().getString("message"),
                "The DELETE not-found response should contain a message");
    }
}
