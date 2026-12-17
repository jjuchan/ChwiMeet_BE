package com.back.global.initData;

import com.back.domain.member.dto.MemberJoinReqBody;
import com.back.domain.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 운영 초기 데이터: 관리자 계정 1개만 생성.
 * 계정 정보는 코드에 두지 않고 환경 변수(CUSTOM__ADMIN__EMAIL / CUSTOM__ADMIN__PASSWORD)로 받음
 * → 공개 레포에 비밀번호가 노출되지 않음. 값이 없으면 아무것도 만들지 않음.
 */
@Slf4j
@Profile("prod")
@RequiredArgsConstructor
@Configuration
public class ProdInitData {
    private final MemberService memberService;
    @Autowired
    @Lazy
    private ProdInitData self;

    @Value("${custom.admin.email:}")
    private String adminEmail;

    @Value("${custom.admin.password:}")
    private String adminPassword;

    @Value("${custom.admin.nickname:관리자}")
    private String adminNickname;

    @Bean
    ApplicationRunner prodInitDataApplicationRunner() {
        return args -> self.initAdmin();
    }

    @Transactional
    public void initAdmin() {
        if (!StringUtils.hasText(adminEmail) || !StringUtils.hasText(adminPassword)) {
            log.warn("관리자 계정 환경 변수(CUSTOM__ADMIN__EMAIL/PASSWORD)가 없어 관리자 계정을 만들지 않습니다.");
            return;
        }
        if (memberService.findByEmail(adminEmail).isPresent()) {
            return;
        }
        memberService.joinForAdmin(new MemberJoinReqBody(adminEmail, adminPassword, adminNickname));
        log.info("관리자 계정을 생성했습니다.");
    }
}
