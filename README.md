# personal-automation-exam
building automated API coverage

## Run the GoRest API test

Requires JDK 11 or later and Maven. The test sends an authenticated `GET` request
to `https://gorest.co.in/public/v2/users`. Set the token in an environment variable
so it is not stored in the repository:

```powershell
$env:GOREST_TOKEN = "your-gorest-token"
mvn test
```
