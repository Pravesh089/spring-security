package com.example.springsecuritysec2.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ContactControllerTest {

	private static final String URL = "/contact";
	private static final String EXPECTED = "Your inquiry have been saved successfully!";

	@Autowired
	private MockMvc mockMvc;

	@Test
	@DisplayName("Controller method returns the expected message")
	void controllerMethodReturnsMessage() {
		assertThat(new ContactController().saveContactInquiryDetails()).isEqualTo(EXPECTED);
	}

	@Test
	@DisplayName("Valid HTTP Basic credentials -> 200 with message")
	void validBasicCredentialsReturnOk() throws Exception {
		mockMvc.perform(get(URL).with(httpBasic("pravesh", "pwd123")))
				.andExpect(status().isOk())
				.andExpect(content().string(EXPECTED));
	}

	@Test
	@WithMockUser
	@DisplayName("Authenticated mock user -> 200 with message")
	void mockUserReturnsOk() throws Exception {
		mockMvc.perform(get(URL))
				.andExpect(status().isOk())
				.andExpect(content().string(EXPECTED));
	}

	@Test
	@DisplayName("Wrong password -> 401")
	void wrongPasswordReturnsUnauthorized() throws Exception {
		mockMvc.perform(get(URL).with(httpBasic("pravesh", "wrong")))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("Unknown user -> 401")
	void unknownUserReturnsUnauthorized() throws Exception {
		mockMvc.perform(get(URL).with(httpBasic("nobody", "pwd123")))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("Anonymous API call (XHR) -> 401")
	void anonymousApiCallReturnsUnauthorized() throws Exception {
		mockMvc.perform(get(URL).header("X-Requested-With", "XMLHttpRequest"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("Anonymous browser call -> redirect to /login")
	void anonymousBrowserCallRedirectsToLogin() throws Exception {
		mockMvc.perform(get(URL).accept(MediaType.TEXT_HTML))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"));
	}

	@Test
	@WithMockUser
	@DisplayName("Unsupported HTTP method (POST) -> 403 without CSRF token")
	void postWithoutCsrfIsForbidden() throws Exception {
		mockMvc.perform(post(URL))
				.andExpect(status().isForbidden());
	}
}
