import api.get.GetUsersApi;
import api.post.PostUsersApi;
import config.GoRestTokenProvider;
import org.junit.jupiter.api.Test;

import java.io.IOException;

class UsersSchemaTest {
    @Test
    void getUsersResponseMatchesJsonSchema() throws IOException {
        GetUsersApi.verifyUsersResponseMatchesSchema(GoRestTokenProvider.getGoRestToken());
    }

    @Test
    void postUsersResponseMatchesJsonSchema() throws IOException {
        PostUsersApi.verifyPostUsersResponseMatchesSchema(GoRestTokenProvider.getGoRestToken());
    }
}
