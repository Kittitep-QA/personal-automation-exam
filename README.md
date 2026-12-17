# personal-automation-exam
building automated API coverage

## To run the API test
Most necessary library and dependency are in pom.xml.
It automatically downloads or updates by itself.

```powershell
git clone https://github.com/Kittitep-QA/personal-automation-exam.git
cd personal-automation-exam
mvn clean test
or
mvn test
```

## The architectural decisions and why I made them
I made this project by spliting every part of code such as each API endpoint, configuration, utility function even also resource data to become an object. It organizes responsibilities into classes that I made it structured, reusable and maintainable.

I also made decision to build 3 main scenarios that include Happy scenario, Negative scenario(error case handling) and schema testing scenario, which I can see the possibility of API testing coverage.


## What scenarios I chose to test
For happy scenario, these APIs look like that it can build and execute sequentially. It can also definitely assert or validate once. And this literally meets business end-to-end.

For Negative scenario, I need to close the gap once the API gets error or failure and see the possibility how it could handle multiple errors properly. And to also prevent the customer not to notice any failure where we wouldn't like them to be. Utimately, these are the preventions that make customer feel comfortable to use the product at Frontend level.

For schema testing scenario, It is similar to Negative scenario. If the development team accidentally developed something out of specification which possibly happens, It may impact json structure that causes to Frontend system directly. Therefore, This schema scenario is crucial as well.


## Anything I would do differently with more time
If I had more time I would create more schema testing case that it hasn't been completed yet, organize log in terminal while execution to be better, create edge cases to close a small vulnerability points and generate a beautified report file by using posible dependencies to easily investigate log whether PASSED or FAILED.


## Question
Should I need to seperate each API endpoint to test independently?.

What I did, I created end-to-end test without any independent testing on each API endpoint.

By the way, I think what I did that should cover main business impact, some vulnerability.