package com.example.demo.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimitFilterTests {

	private final RateLimitFilter filter = new RateLimitFilter(2, 2, 2, 2);

	private int send(String method, String path, String address) throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest(method, path);
		request.setServletPath(path);
		request.setRemoteAddr(address);
		MockHttpServletResponse response = new MockHttpServletResponse();
		filter.doFilter(request, response, new MockFilterChain());
		return response.getStatus();
	}

	@Test
	void blocksOnlyTheFormAndAddressOverTheLimit() throws Exception {
		assertThat(send("POST", "/login", "1.1.1.1")).isEqualTo(200);
		assertThat(send("POST", "/login", "1.1.1.1")).isEqualTo(200);
		assertThat(send("POST", "/login", "1.1.1.1")).isEqualTo(429);
		assertThat(send("GET", "/login", "1.1.1.1")).isEqualTo(200);
		assertThat(send("POST", "/register", "1.1.1.1")).isEqualTo(200);
		assertThat(send("POST", "/login", "2.2.2.2")).isEqualTo(200);
	}
}
