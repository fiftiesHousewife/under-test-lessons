package io.github.fiftieshousewife.undertest.techniques.afterrelease;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

/* BEFORE: today's only check after a release: the health page says the service is up. */
@AfterRelease
class HealthCheckTest {

    @RegisterExtension
    static final Release RELEASE = new Release();

    @Test
    void theServiceIsUp() {
        given(RELEASE.requests())
                .when().get("/health")
                .then().statusCode(200)
                .body("status", equalTo("UP"));
    }
}
