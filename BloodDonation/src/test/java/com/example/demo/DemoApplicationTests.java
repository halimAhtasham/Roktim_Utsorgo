package com.example.demo;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource("classpath:test.properties")
class DemoApplicationTests {

	@Autowired MockMvc mvc;
	@Autowired UserRepository users;
	@Autowired PasswordEncoder encoder;
	@MockitoBean JavaMailSender mailSender;

	User alice;

	@BeforeEach
	void setUp() {
		users.deleteAll();
		alice = donor("alice", "A+", "Dhaka");
	}

	User donor(String name, String group, String city) {
		User u = new User();
		u.setUserName(name);
		u.setPassword(encoder.encode("password1"));
		u.setCity(city);
		u.setAge(25);
		u.setPhone("01700000000");
		u.setBloodGroup(group);
		return users.save(u);
	}

	MockHttpServletRequestBuilder form(String url, String name) {
		return post(url).with(csrf()).param("userName", name).param("city", "Dhaka")
				.param("age", "30").param("phone", "+880 1700-000000").param("bloodGroup", "O-");
	}

	void login(String name, String password, String source, String expected) throws Exception {
		mvc.perform(post("/login").with(csrf()).param("username", name).param("password", password).param("source", source))
				.andExpect(redirectedUrl(expected));
	}

	@Test
	void registeredDonorCanLogIn() throws Exception {
		mvc.perform(form("/register", " bob ").param("consent", "true").param("password", "password2"))
				.andExpect(redirectedUrl("/login?registered"));
		login("bob", "password2", "user", "/");
	}

	@Test
	void registrationCannotOverwriteAnExistingDonor() throws Exception {
		mvc.perform(form("/register", "mallory").param("consent", "true").param("password", "password2").param("id", "" + alice.getId()))
				.andExpect(status().is3xxRedirection());
		assertThat(users.count()).isEqualTo(2);
		login("alice", "password1", "user", "/");
	}

	@ParameterizedTest
	@CsvSource({"alice", "ALICE", "admin", "Admin", "ádmin", "a.d.m.i.n"})
	void takenAndReservedNamesAreRejected(String name) throws Exception {
		mvc.perform(form("/register", name).param("consent", "true").param("password", "password2"))
				.andExpect(status().isOk()).andExpect(content().string(containsString("already taken")));
		assertThat(users.count()).isEqualTo(1);
	}

	@ParameterizedTest
	@CsvSource({"age,-5", "age,abc", "bloodGroup,banana", "password,short", "phone,hello", "city,''", "consent,false"})
	void invalidRegistrationIsRejected(String field, String value) throws Exception {
		MockHttpServletRequestBuilder request = post("/register").with(csrf());
		String[][] valid = {{"userName", "bob"}, {"password", "password2"}, {"city", "Dhaka"}, {"age", "30"},
				{"phone", "01700000000"}, {"bloodGroup", "O-"}, {"consent", "true"}};
		for (String[] f : valid) {
			request.param(f[0], f[0].equals(field) ? value : f[1]);
		}
		mvc.perform(request).andExpect(status().isOk()).andExpect(content().string(containsString("class=\"field-error\"")));
		assertThat(users.count()).isEqualTo(1);
	}

	@Test
	void adminEditKeepsPasswordUnlessANewOneIsGiven() throws Exception {
		String url = "/admin/edit/" + alice.getId();
		mvc.perform(form(url, "alice").with(user("admin").roles("ADMIN"))).andExpect(redirectedUrl("/admin"));
		assertThat(users.findByUserName("alice").getBloodGroup()).isEqualTo("O-");
		login("alice", "password1", "user", "/");

		mvc.perform(form(url, "alice").param("newPassword", "password3").with(user("admin").roles("ADMIN")))
				.andExpect(redirectedUrl("/admin"));
		login("alice", "password3", "user", "/");
	}

	@Test
	void adminCannotRenameDonorToATakenName() throws Exception {
		User bob = donor("bob", "B+", "Sylhet");
		mvc.perform(form("/admin/edit/" + bob.getId(), "alice").with(user("admin").roles("ADMIN")))
				.andExpect(status().isOk()).andExpect(content().string(containsString("already taken")));
	}

	@Test
	void deleteNeedsPostCsrfAndAdmin() throws Exception {
		String url = "/admin/delete/" + alice.getId();
		mvc.perform(get(url).with(user("admin").roles("ADMIN"))).andExpect(status().isMethodNotAllowed());
		mvc.perform(post(url).with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());
		mvc.perform(post(url).with(csrf()).with(user("alice"))).andExpect(status().isForbidden());
		assertThat(users.count()).isEqualTo(1);
		mvc.perform(post(url).with(csrf()).with(user("admin").roles("ADMIN"))).andExpect(redirectedUrl("/admin"));
		assertThat(users.count()).isZero();
	}

	@Test
	void searchMatchesBloodGroupExactlyAndHidesPasswords() throws Exception {
		donor("bob", "AB+", "Dhaka");
		donor("carol", "B+", "Dhaka");
		donor("dave", "B+", "Sylhet");
		mvc.perform(get("/api/users/search").param("bloodGroup", "B+").param("city", "dha").with(user("alice")))
				.andExpect(jsonPath("$.donors.length()").value(1))
				.andExpect(jsonPath("$.donors[0].userName").value("carol"))
				.andExpect(content().string(not(containsString("password"))))
				.andExpect(content().string(not(containsString("$2a$"))));
	}

	@Test
	void searchIsPaged() throws Exception {
		for (int i = 0; i < 12; i++) {
			donor("donor" + i, "O+", "Khulna");
		}
		mvc.perform(get("/api/users/search").param("page", "1").with(user("alice")))
				.andExpect(jsonPath("$.donors.length()").value(1))
				.andExpect(jsonPath("$.totalPages").value(2));
		mvc.perform(get("/api/users/search").param("page", "" + Integer.MAX_VALUE).with(user("alice")))
				.andExpect(status().isOk()).andExpect(jsonPath("$.donors.length()").value(0));
	}

	@Test
	void loginRedirectsByRole() throws Exception {
		login("admin", "test-admin-password", "user", "/admin");
		login("alice", "password1", "admin", "/");
		login("admin", "wrong", "admin", "/admin-login?error");
		login("alice", "wrong", "user", "/login?error");
		mvc.perform(get("/login").param("error", "")).andExpect(content().string(containsString("Invalid username or password")));
	}

	@Test
	void donorWithoutPasswordCannotLogIn() throws Exception {
		alice.setPassword(null);
		users.save(alice);
		login("alice", "password1", "user", "/login?error");
	}

	@Test
	void publicPagesAreReachable() throws Exception {
		for (String url : new String[]{"/", "/register", "/login", "/admin-login", "/contact", "/about-us.html", "/faq.html", "/gallery-2.html", "/fonts/fontawesome-webfont5b62.woff2"}) {
			mvc.perform(get(url)).andExpect(status().isOk());
		}
		mvc.perform(get("/users")).andExpect(status().is3xxRedirection());
		mvc.perform(get("/contact.html")).andExpect(redirectedUrl("/contact"));
	}

	@Test
	void pagesSendAContentSecurityPolicyAndHaveNoInlineScripts() throws Exception {
		for (String url : new String[]{"/", "/contact", "/users", "/admin"}) {
			mvc.perform(get(url).with(user("admin").roles("ADMIN")))
					.andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")))
					.andExpect(content().string(not(matchesPattern("(?s).*(<script>|\\son(click|submit|load|mouse\\w+)=).*"))));
		}
	}

	@Test
	void signedInPagesRender() throws Exception {
		mvc.perform(get("/users").with(user("alice"))).andExpect(status().isOk());
		mvc.perform(get("/admin").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
		mvc.perform(get("/admin/edit/" + alice.getId()).with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
		mvc.perform(get("/admin/edit/999999").with(user("admin").roles("ADMIN"))).andExpect(status().isNotFound());
	}

	@Test
	void contactReportsMailFailure() throws Exception {
		doThrow(new MailSendException("down")).when(mailSender).send(any(SimpleMailMessage.class));
		mvc.perform(post("/contact/send").with(csrf()).param("user_name", "x").param("user_email", "x@example.com")
						.param("email_subject", "s").param("email_message", "m"))
				.andExpect(redirectedUrl("/contact")).andExpect(flash().attributeExists("errorMessage"));
	}
}
