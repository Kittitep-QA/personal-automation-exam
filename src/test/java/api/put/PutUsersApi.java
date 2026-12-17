package api.put;

import util.StringGenerator;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static util.Assertions.assertContentType;
import static util.Assertions.assertEquals;
import static util.Assertions.assertNonBlankString;
import static util.Assertions.assertPositive;
import static util.Assertions.assertStatusCode;

public final class PutUsersApi {
    private static final String USERS_ENDPOINT = "https://gorest.co.in/public/v2/users";
    private static final File UPDATE_USER_BODY =
        new File("src/test/resources/request-bodies/create-user.json");

    private PutUsersApi() {
    }

    public static Map<String, Object> updateUser(String token, Map<String, Object> createdUser) throws IOException {
        int userId = ((Number) createdUser.get("id")).intValue();
        String emailPrefix = StringGenerator.generateEmailPrefix();
        String email = emailPrefix + "@example.com";
        String updateUserBody = Files.readString(UPDATE_USER_BODY.toPath(), StandardCharsets.UTF_8)
            .replace("{{EMAIL_PREFIX}}", emailPrefix);

        Response updatedUserResponse = given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .pathParam("userId", userId)
            .body(updateUserBody)
        .when()
            .put(USERS_ENDPOINT + "/{userId}")
        .then()
        .extract()
            .response();

        assertStatusCode(updatedUserResponse, 200, "PUT user responds with HTTP 200");
        assertContentType(updatedUserResponse, ContentType.JSON, "PUT user response is JSON");

        int updatedId = updatedUserResponse.jsonPath().getInt("id");
        String updatedName = updatedUserResponse.jsonPath().getString("name");
        String updatedEmail = updatedUserResponse.jsonPath().getString("email");
        String updatedGender = updatedUserResponse.jsonPath().getString("gender");
        String updatedStatus = updatedUserResponse.jsonPath().getString("status");

        assertPositive(updatedId, "The updated user should have a valid id");
        assertEquals(userId, updatedId, "The updated user id matches the created user");
        assertEquals("new data", updatedName, "The updated user's name matches");
        assertEquals(email, updatedEmail, "The updated user's email matches");
        assertEquals("female", updatedGender, "The updated user's gender matches");
        assertEquals("active", updatedStatus, "The updated user's status matches");
        assertNonBlankString(updatedName, "The updated user's name should be a non-empty string");
        assertNonBlankString(updatedEmail, "The updated user's email should be a non-empty string");
        assertNonBlankString(updatedGender, "The updated user's gender should be a non-empty string");
        assertNonBlankString(updatedStatus, "The updated user's status should be a non-empty string");

        Map<String, Object> updatedUser = new LinkedHashMap<>();
        updatedUser.put("id", updatedId);
        updatedUser.put("name", updatedName);
        updatedUser.put("email", updatedEmail);
        updatedUser.put("gender", updatedGender);
        updatedUser.put("status", updatedStatus);
        return updatedUser;
    }

    public static void verifyNonexistentUserRejected(String token, int userId) throws IOException {
        String emailPrefix = StringGenerator.generateEmailPrefix();
        String updateUserBody = Files.readString(UPDATE_USER_BODY.toPath(), StandardCharsets.UTF_8)
            .replace("{{EMAIL_PREFIX}}", emailPrefix);

        Response response = given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .pathParam("userId", userId)
            .body(updateUserBody)
        .when()
            .put(USERS_ENDPOINT + "/{userId}")
        .then()
        .extract()
            .response();

        assertStatusCode(response, 404, "PUT nonexistent user responds with HTTP 404");
        assertContentType(response, ContentType.JSON, "PUT not-found response is JSON");
        assertNonBlankString(
            response.jsonPath().getString("message"),
            "The PUT not-found response should contain a message");
    }
}
