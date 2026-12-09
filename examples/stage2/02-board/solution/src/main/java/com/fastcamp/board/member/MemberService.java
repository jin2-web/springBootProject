package com.fastcamp.board.member;

import com.fastcamp.board.common.BusinessException;
import com.fastcamp.board.common.ErrorCode;
import com.fastcamp.board.member.dto.MemberJoinRequest;
import com.fastcamp.board.member.dto.MemberResponse;
import com.fastcamp.board.member.dto.MemberUpdateRequest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * [2단계 4~7차시] 회원 비즈니스 로직.
 * DTO 를 받고 DTO 를 반환해 도메인(Member)을 바깥에 노출하지 않는다.
 */
@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberResponse join(MemberJoinRequest request) {
        if (memberRepository.existsByEmail(request.email())) { // 비즈니스 검증은 Service 에서
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }
        Member saved = memberRepository.save(request.toEntity());
        return MemberResponse.from(saved);
    }

    public List<MemberResponse> findAll() {
        return memberRepository.findAll().stream()
                .map(MemberResponse::from)
                .toList();
    }

    public MemberResponse findById(Long id) {
        return MemberResponse.from(getMember(id));
    }

    public MemberResponse update(Long id, MemberUpdateRequest request) {
        Member member = getMember(id);
        member.changeNickname(request.nickname());
        return MemberResponse.from(member);
    }

    public void delete(Long id) {
        getMember(id); // 없으면 MEMBER_NOT_FOUND
        memberRepository.deleteById(id);
    }

    private Member getMember(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
    }
}
