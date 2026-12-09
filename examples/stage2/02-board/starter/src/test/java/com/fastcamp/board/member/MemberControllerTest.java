package com.fastcamp.board.member;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fastcamp.board.member.dto.MemberResponse;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * [2단계 9차시] 웹 계층만 띄우는 슬라이스 테스트.
 * - MemberController, GlobalExceptionHandler, 검증, JSON 변환만 로드된다.
 * - MemberService 는 로드되지 않으므로 @MockitoBean 으로 가짜를 넣는다. (Boot 4: @MockBean 제거됨)
 */
@WebMvcTest(MemberController.class)
class MemberControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    MemberService memberService;

    // 7차시 TODO(ApiResponse 로 감싸기)를 끝내면 @Disabled 를 지우고 실행해 보세요. → 통과하면 성공!
    @Disabled("TODO [7차시] 완료 후 활성화")
    @Test
    void 회원가입_성공시_201과_회원정보를_반환한다() throws Exception {
        given(memberService.join(any()))
                .willReturn(new MemberResponse(1L, "kim@fastcamp.com", "김스프링"));

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"kim@fastcamp.com","password":"password123","nickname":"김스프링"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/members/1"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("kim@fastcamp.com"))
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    @Test
    void 이메일_형식이_틀리면_400과_필드_오류를_반환한다() throws Exception {
        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"wrong","password":"password123","nickname":"김스프링"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.error.fieldErrors[0].field").value("email"));
    }

    // TODO [9차시]: 없는 회원(99번)을 조회하면 404 와 error.code = "MEMBER_NOT_FOUND" 를 반환하는지 테스트하세요.
    //   1) given(memberService.findById(99L)).willThrow(new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
    //   2) mockMvc.perform(get("/api/members/99")) 후 status().isNotFound(), jsonPath("$.error.code") 검증
}
