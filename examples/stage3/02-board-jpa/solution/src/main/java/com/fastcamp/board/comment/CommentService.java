package com.fastcamp.board.comment;

import com.fastcamp.board.comment.dto.CommentCreateRequest;
import com.fastcamp.board.comment.dto.CommentResponse;
import com.fastcamp.board.common.BusinessException;
import com.fastcamp.board.common.ErrorCode;
import com.fastcamp.board.common.SliceResponse;
import com.fastcamp.board.member.Member;
import com.fastcamp.board.member.MemberRepository;
import com.fastcamp.board.post.Post;
import com.fastcamp.board.post.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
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

    /** [13차시] Slice: count 쿼리 없이 '다음 페이지 있음' 여부만 */
    public SliceResponse<CommentResponse> findByPost(Long postId, Pageable pageable) {
        getPost(postId);
        return SliceResponse.from(commentRepository.findByPostId(postId, pageable).map(CommentResponse::from));
    }

    @Transactional
    public void delete(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COMMENT_NOT_FOUND));
        commentRepository.delete(comment);
    }

    private Post getPost(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
    }
}
