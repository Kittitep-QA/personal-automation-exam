import config.GoRestTokenProvider;
import api.delete.DeleteUsersApi;
import api.get.GetUsersApi;
import api.post.PostUsersApi;
import api.put.PutUsersApi;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;

class UsersApiTest {
    @Test
    void createdUserCanBeRetrievedUpdatedAndDeleted() throws IOException {
        String token = GoRestTokenProvider.getGoRestToken();
        Map<String, Object> createdUser = PostUsersApi.createUser(token);
        GetUsersApi.verifyCreatedUserById(token, createdUser);
        GetUsersApi.verifyCreatedUserIsReturned(token, createdUser);
        Map<String, Object> updatedUser = PutUsersApi.updateUser(token, createdUser);
        GetUsersApi.verifyCreatedUserById(token, updatedUser);
        GetUsersApi.verifyCreatedUserIsReturned(token, updatedUser);
        int updatedUserId = ((Number) updatedUser.get("id")).intValue();
        DeleteUsersApi.deleteUser(token, updatedUserId);
        GetUsersApi.verifyUserNotFoundById(token, updatedUserId);
        GetUsersApi.verifyUserIsNotReturned(token, updatedUser);
    }
}
