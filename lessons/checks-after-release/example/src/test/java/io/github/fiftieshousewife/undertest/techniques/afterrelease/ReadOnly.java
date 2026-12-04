package io.github.fiftieshousewife.undertest.techniques.afterrelease;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import java.util.Set;

/* Lets only requests that read through, so the checks can run against production: they never write. */
final class ReadOnly implements Filter {

    private static final Set<String> READING = Set.of("GET", "HEAD", "OPTIONS");

    @Override
    public Response filter(final FilterableRequestSpecification request,
            final FilterableResponseSpecification response, final FilterContext next) {
        if (!READING.contains(request.getMethod())) {
            throw new IllegalStateException("Checks after release only read: " + request.getMethod() + " "
                    + request.getUserDefinedPath() + " was not sent");
        }
        return next.next(request, response);
    }
}
