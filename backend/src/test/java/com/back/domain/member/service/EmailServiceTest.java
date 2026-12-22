package com.back.domain.member.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.back.domain.member.repository.EmailRedisRepository;
import com.back.global.exception.ServiceException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

	@Mock
	private EmailRedisRepository emailRedisRepository;

	@Mock
	private EmailSender emailSender;

	@InjectMocks
	private EmailService emailService;

	@Test
	@DisplayName("인증 코드가 맞으면 코드를 지우고 인증 완료로 표시한다")
	void verifyCode_marksVerified() {
		given(emailRedisRepository.getCode("a@b.com")).willReturn("123456");

		emailService.verifyCode("a@b.com", "123456");

		verify(emailRedisRepository).deleteCode("a@b.com");
		verify(emailRedisRepository).saveVerified("a@b.com");
	}

	@Test
	@DisplayName("인증 코드가 틀리면 인증 완료로 표시하지 않는다")
	void verifyCode_wrongCode() {
		given(emailRedisRepository.getCode("a@b.com")).willReturn("123456");

		assertThatThrownBy(() -> emailService.verifyCode("a@b.com", "000000"))
			.isInstanceOf(ServiceException.class);
		verify(emailRedisRepository, never()).saveVerified("a@b.com");
	}

	@Test
	@DisplayName("이메일 인증을 하지 않았으면 가입 전 검사에서 막는다")
	void assertVerified_notVerified() {
		given(emailRedisRepository.isVerified("a@b.com")).willReturn(false);

		assertThatThrownBy(() -> emailService.assertVerified("a@b.com"))
			.isInstanceOf(ServiceException.class)
			.hasMessageContaining("이메일 인증을 먼저 완료해 주세요.");
	}

	@Test
	@DisplayName("이메일 인증을 했으면 가입 전 검사를 통과한다")
	void assertVerified_verified() {
		given(emailRedisRepository.isVerified("a@b.com")).willReturn(true);

		assertThatCode(() -> emailService.assertVerified("a@b.com")).doesNotThrowAnyException();
	}
}
