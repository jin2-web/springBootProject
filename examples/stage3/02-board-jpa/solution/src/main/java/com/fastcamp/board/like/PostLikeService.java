package com.fastcamp.board.like;

import com.fastcamp.board.common.BusinessException;
import com.fastcamp.board.common.ErrorCode;
import com.fastcamp.board.like.dto.LikeResponse;
import com.fastcamp.board.member.Member;
import com.fastcamp.board.member.MemberRepository;
import com.fastcamp.board.post.Post;
import com.fastcamp.board.post.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** [3단계 10차시] 좋아요 비즈니스 로직 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PostLikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public LikeResponse like(Long postId, Long memberId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        // ① 애플리케이션 검사: 대부분의 중복을 친절한 메시지로 막는다
        // ② 동시에 들어온 요청은 DB 유니크 제약이 막는다 → DataIntegrityViolationException → 409
        if (postLikeRepository.existsByPostIdAndMemberId(postId, memberId)) {
            throw new BusinessException(ErrorCode.ALREADY_LIKED);
        }
        postLikeRepository.save(new PostLike(post, member));
        return new LikeResponse(postId, postLikeRepository.countByPostId(postId));
    }

    @Transactional
    public void unlike(Long postId, Long memberId) {
        PostLike like = postLikeRepository.findByPostIdAndMemberId(postId, memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.LIKE_NOT_FOUND));
        postLikeRepository.delete(like);
    }
}
