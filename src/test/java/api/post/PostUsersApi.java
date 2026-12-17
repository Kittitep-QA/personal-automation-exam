package api.post;

import util.StringGenerator;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static util.Assertions.assertContentType;
import static util.Assertions.assertFalse;
import static util.Assertions.assertJsonSchema;
import static util.Assertions.assertNonBlankString;
import static util.Assertions.assertNotNull;
import static util.Assertions.assertPositive;
import static util.Assertions.assertStatusCode;

public final class PostUsersApi {
    private static final String USERS_ENDPOINT = "https://gorest.co.in/public/v2/users";
    private static final File CREATE_USER_BODY =
        new File("src/test/resources/request-bodies/post-user.json");
    private static final File INVALID_USER_BODY =
        new File("src/test/resources/request-bodies/invalid-user.json");

    private PostUsersApi() {
    }

    public static Map<String, Object> createUser(String token) throws IOException {
        String emailPrefix = StringGenerator.generateEmailPrefix();
        String createUserBody = Files.readString(CREATE_USER_BODY.toPath(), StandardCharsets.UTF_8)
            .replace("{{EMAIL_PREFIX}}", emailPrefix);

        Response createdUserResponse = given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(createUserBody)
        .when()
            .post(USERS_ENDPOINT)
        .then()
        .extract()
            .response();

        assertStatusCode(createdUserResponse, 201, "POST users responds with HTTP 201");
        assertContentType(createdUserResponse, ContentType.JSON, "POST users response is JSON");

        int createdId = createdUserResponse.jsonPath().getInt("id");
        String createdName = createdUserResponse.jsonPath().getString("name");
        String createdEmail = createdUserResponse.jsonPath().getString("email");
        String createdGender = createdUserResponse.jsonPath().getString("gender");
        String createdStatus = createdUserResponse.jsonPath().getString("status");

        assertPositive(createdId, "The created user should have a valid id");
        assertNonBlankString(createdName, "The created user's name should be a non-empty string");
        assertNonBlankString(createdEmail, "The created user's email should be a non-empty string");
        assertNonBlankString(createdGender, "The created user's gender should be a non-empty string");
        assertNonBlankString(createdStatus, "The created user's status should be a non-empty string");

        Map<String, Object> createdUser = new LinkedHashMap<>();
        createdUser.put("id", createdId);
        createdUser.put("name", createdName);
        createdUser.put("email", createdEmail);
        createdUser.put("gender", createdGender);
        createdUser.put("status", createdStatus);
        return createdUser;
    }

    public static void verifyInvalidUserRejected(String token) throws IOException {
        String invalidUserBody = Files.readString(INVALID_USER_BODY.toPath(), StandardCharsets.UTF_8);

        Response response = given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(invalidUserBody)
        .when()
            .post(USERS_ENDPOINT)
        .then()
        .extract()
            .response();

        assertStatusCode(response, 422, "POST users with missing fields responds with HTTP 422");
        assertContentType(response, ContentType.JSON, "POST validation error response is JSON");

        List<Map<String, Object>> errors = response.jsonPath().getList("$");
        assertNotNull(errors, "The validation error response should contain an error list");
        assertFalse(errors.isEmpty(), "The validation error list should not be empty");
        assertNonBlankString(errors.get(0).get("field"), "A validation error should identify its field");
        assertNonBlankString(errors.get(0).get("message"), "A validation error should contain a message");
    }

    public static void verifyPostUsersResponseMatchesSchema(String token) throws IOException {
        String emailPrefix = StringGenerator.generateEmailPrefix();
        String createUserBody = Files.readString(CREATE_USER_BODY.toPath(), StandardCharsets.UTF_8)
            .replace("{{EMAIL_PREFIX}}", emailPrefix);
        Response response = given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(createUserBody)
        .when()
            .post(USERS_ENDPOINT)
        .then()
        .extract()
            .response();

        assertJsonSchema(
            response,
            "schemas/post-users-response-schema.json",
            "POST users response matches the JSON schema");
    }
}
