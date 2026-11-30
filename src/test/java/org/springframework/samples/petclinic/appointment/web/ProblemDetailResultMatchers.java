package org.springframework.samples.petclinic.appointment.web;

import org.springframework.test.web.servlet.ResultMatcher;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

public class ProblemDetailResultMatchers {

	public static ResultMatcher hasStatus(int status) {
		return jsonPath("$.status").value(status);
	}

	public static ResultMatcher hasTitle(String title) {
		return jsonPath("$.title").value(title);
	}
}
