import api.delete.DeleteUsersApi;
import api.get.GetUsersApi;
import api.post.PostUsersApi;
import api.put.PutUsersApi;
import config.GoRestTokenProvider;
import org.junit.jupiter.api.Test;

import java.io.IOException;

class NegativeUsersApiTest {
    private static final int NONEXISTENT_USER_ID = Integer.MAX_VALUE;

    @Test
    void getUserWithNonexistentIdReturnsNotFound() throws IOException {
        GetUsersApi.verifyUserNotFoundById(
            GoRestTokenProvider.getGoRestToken(),
            NONEXISTENT_USER_ID);
    }

    @Test
    void postUserWithMissingFieldsReturnsValidationError() throws IOException {
        PostUsersApi.verifyInvalidUserRejected(GoRestTokenProvider.getGoRestToken());
    }

    @Test
    void putNonexistentUserReturnsNotFound() throws IOException {
        PutUsersApi.verifyNonexistentUserRejected(GoRestTokenProvider.getGoRestToken(), NONEXISTENT_USER_ID);
    }

    @Test
    void deleteNonexistentUserReturnsNotFound() throws IOException {
        DeleteUsersApi.verifyNonexistentUserRejected(
            GoRestTokenProvider.getGoRestToken(),
            NONEXISTENT_USER_ID);
    }
}
