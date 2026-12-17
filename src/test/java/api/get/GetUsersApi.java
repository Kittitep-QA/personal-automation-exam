package api.get;

import java.util.List;
import java.util.Map;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static util.Assertions.assertEquals;
import static util.Assertions.assertContentType;
import static util.Assertions.assertFalse;
import static util.Assertions.assertJsonSchema;
import static util.Assertions.assertNonBlankString;
import static util.Assertions.assertNotNull;
import static util.Assertions.assertStatusCode;
import static util.Assertions.assertTrue;

public final class GetUsersApi {
    private static final String USERS_ENDPOINT = "https://gorest.co.in/public/v2/users";

    private GetUsersApi() {
    }

    public static void verifyCreatedUserIsReturned(String token, Map<String, Object> createdUser) {
        Response response = given()
            .header("Authorization", "Bearer " + token)
        .when()
            .get(USERS_ENDPOINT)
        .then()
        .extract()
            .response();

        assertStatusCode(response, 200, "GET users responds with HTTP 200");
        assertContentType(response, ContentType.JSON, "GET users response is JSON");
        List<Map<String, Object>> users = response.jsonPath().getList("$");

        assertFalse(users.isEmpty(), "Expected the users response array to contain users");
        boolean foundCreatedUser = false;
        int createdId = ((Number) createdUser.get("id")).intValue();

        for (Map<String, Object> user : users) {
            assertNotNull(user.get("id"), "Each user should have an id");
            assertNonBlankString(user.get("name"), "Each user should have a non-empty name");
            assertNonBlankString(user.get("email"), "Each user should have a non-empty email");

            if (user.get("id") instanceof Number && ((Number) user.get("id")).intValue() == createdId) {
                assertEquals(createdUser.get("name"), user.get("name"), "The created user's name matches");
                assertEquals(createdUser.get("email"), user.get("email"), "The created user's email matches");
                assertEquals(createdUser.get("gender"), user.get("gender"), "The created user's gender matches");
                assertEquals(createdUser.get("status"), user.get("status"), "The created user's status matches");
                foundCreatedUser = true;
            }
        }

        assertTrue(foundCreatedUser, "Expected GET users response to include the created user");
    }

    public static void verifyCreatedUserById(String token, Map<String, Object> createdUser) {
        int createdId = ((Number) createdUser.get("id")).intValue();
        Response response = given()
            .header("Authorization", "Bearer " + token)
            .pathParam("userId", createdId)
        .when()
            .get(USERS_ENDPOINT + "/{userId}")
        .then()
        .extract()
            .response();

        assertStatusCode(response, 200, "GET user by ID responds with HTTP 200");
        assertContentType(response, ContentType.JSON, "GET user by ID response is JSON");
        Map<String, Object> user = response.jsonPath().getMap("$");

        assertEquals(createdId, user.get("id"), "The returned user id matches the created user");
        assertEquals(createdUser.get("name"), user.get("name"), "The returned user's name matches");
        assertEquals(createdUser.get("email"), user.get("email"), "The returned user's email matches");
        assertEquals(createdUser.get("gender"), user.get("gender"), "The returned user's gender matches");
        assertEquals(createdUser.get("status"), user.get("status"), "The returned user's status matches");
    }

    public static void verifyUsersResponseMatchesSchema(String token) {
        Response response = given()
            .header("Authorization", "Bearer " + token)
        .when()
            .get(USERS_ENDPOINT)
        .then()
        .extract()
            .response();

        assertJsonSchema(
            response,
            "schemas/get-users-response-schema.json",
            "GET users response matches the JSON schema");
    }

    public static void verifyUserNotFoundById(String token, int userId) {
        Response response = given()
            .header("Authorization", "Bearer " + token)
            .pathParam("userId", userId)
        .when()
            .get(USERS_ENDPOINT + "/{userId}")
        .then()
        .extract()
            .response();

        assertStatusCode(response, 404, "GET missing user responds with HTTP 404");
        assertContentType(response, ContentType.JSON, "GET missing user response is JSON");
        assertNonBlankString(
            response.jsonPath().getString("message"),
            "The not-found response should contain a non-empty message");
    }

    public static void verifyUserIsNotReturned(String token, Map<String, Object> deletedUser) {
        int deletedId = ((Number) deletedUser.get("id")).intValue();
        Response response = given()
            .header("Authorization", "Bearer " + token)
        .when()
            .get(USERS_ENDPOINT)
        .then()
        .extract()
            .response();

        assertStatusCode(response, 200, "GET users responds with HTTP 200");
        assertContentType(response, ContentType.JSON, "GET users response is JSON");
        List<Map<String, Object>> users = response.jsonPath().getList("$");
        boolean foundDeletedUser = false;

        for (Map<String, Object> user : users) {
            if (user.get("id") instanceof Number && ((Number) user.get("id")).intValue() == deletedId) {
                foundDeletedUser = true;
                break;
            }
        }

        assertFalse(foundDeletedUser, "Expected GET users response not to include the deleted user");
    }
}
