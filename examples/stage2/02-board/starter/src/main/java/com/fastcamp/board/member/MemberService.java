package com.fastcamp.board.member;

import com.fastcamp.board.common.BusinessException;
import com.fastcamp.board.common.ErrorCode;
import com.fastcamp.board.member.dto.MemberJoinRequest;
import com.fastcamp.board.member.dto.MemberResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * [2단계 4~7차시] 회원 비즈니스 로직.
 * DTO 를 받고 DTO 를 반환해 도메인(Member)을 바깥에 노출하지 않는 것이 목표다.
 */
@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberResponse join(MemberJoinRequest request) {
        // TODO [7차시]: 이미 가입된 이메일이면 BusinessException(ErrorCode.DUPLICATE_EMAIL) 을 던지세요.
        //   힌트: memberRepository.existsByEmail(...)
        Member saved = memberRepository.save(request.toEntity());
        return MemberResponse.from(saved);
    }

    // TODO [5차시]: 도메인(Member)을 그대로 반환하고 있어 응답에 password 가 노출됩니다.
    //   List<MemberResponse> 를 반환하도록 바꾸세요.
    //   힌트: stream().map(MemberResponse::from).toList()
    public List<Member> findAll() {
        return memberRepository.findAll();
    }

    public MemberResponse findById(Long id) {
        return MemberResponse.from(getMember(id));
    }

    // TODO [4·5차시]: 닉네임 수정 update(Long id, MemberUpdateRequest request) 를 만드세요.
    //   1) member/dto 에 record MemberUpdateRequest(String nickname) 생성
    //   2) getMember(id) 로 찾고 member.changeNickname(...) 호출 → MemberResponse 반환
    //   (6차시) MemberUpdateRequest 의 nickname 에 @NotBlank, @Size(max = 10) 추가

    // TODO [4차시]: 회원 탈퇴 delete(Long id) 를 만드세요. 없는 회원이면 MEMBER_NOT_FOUND.

    private Member getMember(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
    }
}
