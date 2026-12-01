package org.springframework.samples.petclinic.consultation.controller;

import org.hamcrest.Matcher;
import org.springframework.test.web.servlet.ResultMatcher;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**
 * Minimal assertions for RFC7807 ProblemDetail produced by ConsultationExceptionHandler.
 *
 * Uses JSON paths aligned with Spring's ProblemDetail serialization:
 *  - type
 *  - title
 *  - status
 *  - detail
 */
public final class ProblemDetailJsonAssert {

    private ProblemDetailJsonAssert() {
    }

    public static ProblemDetailResultMatchers problemDetail() {
        return new ProblemDetailResultMatchers();
    }

    public static final class ProblemDetailResultMatchers {

        public ResultMatcher title(String expectedTitle) {
            return jsonPath("$.title", is(expectedTitle));
        }

        public ResultMatcher type(String expectedType) {
            return jsonPath("$.type", is(expectedType));
        }

        public ResultMatcher status(int expectedStatus) {
            return jsonPath("$.status", is(expectedStatus));
        }

        public ResultMatcher detailContains(String fragment) {
            return jsonPath("$.detail", containsString(fragment));
        }

        public ResultMatcher detail(Matcher<String> matcher) {
            return jsonPath("$.detail", matcher);
        }
    }
}
