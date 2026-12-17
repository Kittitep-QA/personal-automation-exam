package util;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.function.Executable;

import java.util.logging.Level;
import java.util.logging.Logger;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public final class Assertions {
    private static final Logger LOGGER = Logger.getLogger(Assertions.class.getName());

    private Assertions() {
    }

    public static void assertEquals(Object expected, Object actual) {
        runAssertion("Values are equal", () -> org.junit.jupiter.api.Assertions.assertEquals(expected, actual));
    }

    public static void assertEquals(Object expected, Object actual, String message) {
        runAssertion(message, () -> org.junit.jupiter.api.Assertions.assertEquals(expected, actual, message));
    }

    public static void assertStatusCode(Response response, int expectedStatusCode, String message) {
        runAssertion(message, () -> response.then().statusCode(expectedStatusCode));
    }

    public static void assertContentType(Response response, ContentType expectedContentType, String message) {
        runAssertion(message, () -> response.then().contentType(expectedContentType));
    }

    public static void assertJsonSchema(Response response, String schemaPath, String message) {
        runAssertion(message, () -> response.then().body(matchesJsonSchemaInClasspath(schemaPath)));
    }

    public static void assertFalse(boolean condition, String message) {
        runAssertion(message, () -> org.junit.jupiter.api.Assertions.assertFalse(condition, message));
    }

    public static void assertNotNull(Object actual, String message) {
        runAssertion(message, () -> org.junit.jupiter.api.Assertions.assertNotNull(actual, message));
    }

    public static void assertPositive(int actual, String message) {
        runAssertion(message, () -> org.junit.jupiter.api.Assertions.assertTrue(actual > 0, message));
    }

    public static void assertNonBlankString(Object actual, String message) {
        runAssertion(message, () -> org.junit.jupiter.api.Assertions.assertTrue(
                actual instanceof String && !((String) actual).isBlank(),
                message));
    }

    public static void assertTrue(boolean condition) {
        runAssertion("Condition is true", () -> org.junit.jupiter.api.Assertions.assertTrue(condition));
    }

    public static void assertTrue(boolean condition, String message) {
        runAssertion(message, () -> org.junit.jupiter.api.Assertions.assertTrue(condition, message));
    }

    public static void assertAll(String heading, Executable... assertions) {
        org.junit.jupiter.api.Assertions.assertAll(heading, assertions);
    }

    private static void runAssertion(String description, Runnable assertion) {
        try {
            assertion.run();
            LOGGER.info("PASS - " + description);
        } catch (AssertionError e) {
            LOGGER.log(Level.SEVERE, "FAIL - " + description + ": " + e.getMessage());
            throw e;
        }
    }
}
