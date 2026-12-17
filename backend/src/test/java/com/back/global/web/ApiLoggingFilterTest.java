package com.back.global.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ApiLoggingFilterTest {

	@Test
	@DisplayName("요청 로그에서 비밀번호·토큰 값은 가리고 나머지는 그대로 남긴다")
	void maskSensitive() {
		String body = "{\"email\":\"a@b.com\",\"password\":\"p@ss\\\"word!\",\"newPassword\": \"x\",\"refreshToken\":\"t\",\"nickname\":\"닉\"}";

		String masked = ApiLoggingFilter.maskSensitive(body);

		assertThat(masked)
			.contains("\"email\":\"a@b.com\"", "\"nickname\":\"닉\"")
			.contains("\"password\":\"****\"", "\"newPassword\": \"****\"", "\"refreshToken\":\"****\"")
			.doesNotContain("p@ss", "word!");
	}

	@Test
	@DisplayName("빈 값·null은 그대로 반환한다")
	void maskSensitiveEmpty() {
		assertThat(ApiLoggingFilter.maskSensitive(null)).isNull();
		assertThat(ApiLoggingFilter.maskSensitive("")).isEmpty();
	}
}
