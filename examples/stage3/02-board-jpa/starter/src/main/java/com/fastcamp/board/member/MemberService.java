package com.fastcamp.board.member;

import com.fastcamp.board.comment.CommentRepository;
import com.fastcamp.board.common.BusinessException;
import com.fastcamp.board.common.ErrorCode;
import com.fastcamp.board.like.PostLikeRepository;
import com.fastcamp.board.member.dto.MemberJoinRequest;
import com.fastcamp.board.member.dto.MemberResponse;
import com.fastcamp.board.member.dto.MemberUpdateRequest;
import com.fastcamp.board.post.PostRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * [3단계 5차시] 회원 비즈니스 로직.
 *
 * TODO [5차시]: 트랜잭션을 설정하세요.
 *   1) 지금 상태로 PUT /api/members/1 {"nickname":"새닉네임"} → 응답은 바뀌었는데 다시 GET 하면 그대로! (왜?)
 *   2) 클래스에 @Transactional(readOnly = true), join·update·delete 에 @Transactional 을 붙인다.
 *   3) 다시 PUT → 콘솔에 update member ... 가 찍히고 GET 해도 바뀐 값이 나오는지 확인
 */
@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;

    public MemberResponse join(MemberJoinRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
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
        member.changeNickname(request.nickname()); // save() 없이 변경 감지로 UPDATE
        return MemberResponse.from(member);
    }

    /** [3단계 8차시] 외래 키로 참조되는 회원은 삭제할 수 없으므로 먼저 확인한다 */
    public void delete(Long id) {
        Member member = getMember(id);
        if (postRepository.existsByMemberId(id)
                || commentRepository.existsByMemberId(id)
                || postLikeRepository.existsByMemberId(id)) {
            throw new BusinessException(ErrorCode.MEMBER_HAS_CONTENT);
        }
        memberRepository.delete(member);
    }

    private Member getMember(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
    }
}
