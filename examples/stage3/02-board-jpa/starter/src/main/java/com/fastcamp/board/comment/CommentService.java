package com.fastcamp.board.comment;

import com.fastcamp.board.comment.dto.CommentCreateRequest;
import com.fastcamp.board.comment.dto.CommentResponse;
import com.fastcamp.board.common.BusinessException;
import com.fastcamp.board.common.ErrorCode;
import com.fastcamp.board.member.Member;
import com.fastcamp.board.member.MemberRepository;
import com.fastcamp.board.post.Post;
import com.fastcamp.board.post.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** [3단계 9차시] 댓글 비즈니스 로직 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public CommentResponse create(Long postId, CommentCreateRequest request) {
        Post post = getPost(postId);
        Member author = memberRepository.findById(request.authorId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
        Comment comment = post.addComment(author, request.content()); // 양쪽 연관관계 설정
        commentRepository.save(comment);                               // INSERT → id 확보
        return CommentResponse.from(comment);
    }

    // TODO [9차시]: 댓글 목록 조회 findByPost(postId) 를 작성하세요.
    //   - 게시글이 없으면 POST_NOT_FOUND (getPost 사용)
    //   - Comment → CommentResponse 변환은 트랜잭션 안(여기)에서
    //   - [13차시] Pageable 을 받아 SliceResponse<CommentResponse> 를 반환하도록 바꾸기 (common/SliceResponse 참고)

    // TODO [9차시]: 댓글 삭제 delete(commentId) 를 작성하세요. 없으면 COMMENT_NOT_FOUND, @Transactional 잊지 말기

    private Post getPost(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
    }
}
