package com.back.domain.member.service;

import com.back.domain.member.repository.EmailRedisRepository;
import com.back.global.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final EmailRedisRepository emailRedisRepository;
    private final EmailSender emailSender;

    public LocalDateTime sendVerificationCode(String email) {
        String code = generateCode();
        emailRedisRepository.saveCode(email, code);

        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(5);

        emailSender.sendMailAsync(email, code);

        return expiresAt;
    }

    public void verifyCode(String email, String code) {
        String savedCode = emailRedisRepository.getCode(email);

        if (savedCode == null) {
            throw new ServiceException(HttpStatus.GONE, "인증코드가 만료되었거나 존재하지 않습니다.");
        }

        if (!savedCode.equals(code)) {
            throw new ServiceException(HttpStatus.BAD_REQUEST, "인증코드가 일치하지 않습니다.");
        }

        emailRedisRepository.deleteCode(email);
        emailRedisRepository.saveVerified(email);
    }

    // 회원가입 API를 직접 호출해 인증을 건너뛰는 것을 막음 (프론트 검사만으로는 우회 가능)
    public void assertVerified(String email) {
        if (!emailRedisRepository.isVerified(email)) {
            throw new ServiceException(HttpStatus.BAD_REQUEST, "이메일 인증을 먼저 완료해 주세요.");
        }
    }

    // 가입이 끝나면 인증 표시를 지워서 같은 인증으로 다시 쓰지 못하게 함
    public void clearVerified(String email) {
        emailRedisRepository.deleteVerified(email);
    }

    private String generateCode() {
        int code = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return String.valueOf(code);
    }
}
