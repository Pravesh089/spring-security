package com.example.springsecuritysec2.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AccountControllerTest {

	private static final String ACCOUNT_MSG = "Here are your account details!";
	private static final String UPDATE_MSG = "Account details updarted";

	@Autowired
	private MockMvc mockMvc;

	@Test
	@DisplayName("Controller methods return the expected messages")
	void controllerMethodsReturnMessages() {
		AccountController controller = new AccountController();
		assertThat(controller.getAccountDetails()).isEqualTo(ACCOUNT_MSG);
		assertThat(controller.changeAccountDetaild()).isEqualTo(UPDATE_MSG);
	}

	@Nested
	@DisplayName("GET /myAccount")
	class GetMyAccount {

		@Test
		void validBasicCredentialsReturnOk() throws Exception {
			mockMvc.perform(get("/myAccount").with(httpBasic("pravesh", "pwd123")))
					.andExpect(status().isOk())
					.andExpect(content().string(ACCOUNT_MSG));
		}

		@Test
		@WithMockUser
		void mockUserReturnsOk() throws Exception {
			mockMvc.perform(get("/myAccount"))
					.andExpect(status().isOk())
					.andExpect(content().string(ACCOUNT_MSG));
		}

		@Test
		void wrongPasswordReturnsUnauthorized() throws Exception {
			mockMvc.perform(get("/myAccount").with(httpBasic("pravesh", "wrong")))
					.andExpect(status().isUnauthorized());
		}

		@Test
		void anonymousApiCallReturnsUnauthorized() throws Exception {
			mockMvc.perform(get("/myAccount").header("X-Requested-With", "XMLHttpRequest"))
					.andExpect(status().isUnauthorized());
		}

		@Test
		void anonymousBrowserCallRedirectsToLogin() throws Exception {
			mockMvc.perform(get("/myAccount").accept(MediaType.TEXT_HTML))
					.andExpect(status().is3xxRedirection())
					.andExpect(redirectedUrl("/login"));
		}
	}

	@Nested
	@DisplayName("PATCH /updateAccount")
	class PatchUpdateAccount {

		@Test
		@WithMockUser
		void authenticatedWithCsrfReturnsOk() throws Exception {
			mockMvc.perform(patch("/updateAccount").with(csrf()))
					.andExpect(status().isOk())
					.andExpect(content().string(UPDATE_MSG));
		}

		@Test
		void basicCredentialsWithCsrfReturnOk() throws Exception {
			mockMvc.perform(patch("/updateAccount").with(httpBasic("pravesh", "pwd123")).with(csrf()))
					.andExpect(status().isOk())
					.andExpect(content().string(UPDATE_MSG));
		}

		@Test
		@WithMockUser
		void authenticatedWithoutCsrfIsForbidden() throws Exception {
			mockMvc.perform(patch("/updateAccount"))
					.andExpect(status().isForbidden());
		}

		@Test
		@WithMockUser
		void invalidCsrfTokenIsForbidden() throws Exception {
			mockMvc.perform(patch("/updateAccount").with(csrf().useInvalidToken()))
					.andExpect(status().isForbidden());
		}

		@Test
		void anonymousWithCsrfReturnsUnauthorized() throws Exception {
			mockMvc.perform(patch("/updateAccount").with(csrf()).header("X-Requested-With", "XMLHttpRequest"))
					.andExpect(status().isUnauthorized());
		}

		@Test
		@WithMockUser
		void getOnPatchEndpointIsNotAllowed() throws Exception {
			mockMvc.perform(get("/updateAccount"))
					.andExpect(status().isMethodNotAllowed());
		}
	}
}
