package com.fastcamp.board.post;

import com.fastcamp.board.comment.CommentRepository;
import com.fastcamp.board.common.BusinessException;
import com.fastcamp.board.common.ErrorCode;
import com.fastcamp.board.common.PageResponse;
import com.fastcamp.board.like.PostLikeRepository;
import com.fastcamp.board.member.Member;
import com.fastcamp.board.member.MemberRepository;
import com.fastcamp.board.post.dto.PostCount;
import com.fastcamp.board.post.dto.PostCreateRequest;
import com.fastcamp.board.post.dto.PostResponse;
import com.fastcamp.board.post.dto.PostSummaryResponse;
import com.fastcamp.board.post.dto.PostUpdateRequest;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * [3단계] 게시글 비즈니스 로직.
 * OSIV 가 꺼져 있으므로 엔티티 → DTO 변환은 반드시 이 클래스(트랜잭션 안)에서 끝낸다.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final MemberRepository memberRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;

    @Transactional
    public PostResponse create(PostCreateRequest request) {
        Member author = memberRepository.findById(request.authorId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
        Post saved = postRepository.save(new Post(author, request.title(), request.content()));
        return PostResponse.of(saved, 0, 0);
    }

    /**
     * [13차시] 목록 + 페이징 + 검색. 쿼리 수가 게시글 개수와 상관없이 일정하다.
     *   ① 게시글 + 작성자 (EntityGraph)  ② count  ③ 댓글 수 집계  ④ 좋아요 수 집계
     */
    public PageResponse<PostSummaryResponse> search(Long authorId, String keyword, Pageable pageable) {
        Page<Post> posts;
        if (authorId != null) {
            posts = postRepository.findByMemberId(authorId, pageable);
        } else if (StringUtils.hasText(keyword)) {
            // TODO [6차시]: PostRepository.search() 를 만든 뒤 아래 줄로 바꾸세요. (지금은 keyword 가 무시된다)
            // posts = postRepository.search(keyword, pageable);
            posts = postRepository.findAll(pageable);
        } else {
            posts = postRepository.findAll(pageable);
        }

        List<Long> postIds = posts.getContent().stream().map(Post::getId).toList();
        Map<Long, Long> commentCounts = toMap(postIds.isEmpty() ? List.of() : commentRepository.countByPostIds(postIds));
        Map<Long, Long> likeCounts = toMap(postIds.isEmpty() ? List.of() : postLikeRepository.countByPostIds(postIds));

        return PageResponse.from(posts.map(post -> PostSummaryResponse.of(post,
                commentCounts.getOrDefault(post.getId(), 0L),
                likeCounts.getOrDefault(post.getId(), 0L))));
    }

    public PostResponse findById(Long id) {
        Post post = postRepository.findWithMemberById(id) // fetch join: 게시글 + 작성자 한 번에
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
        return toResponse(post);
    }

    /**
     * ⚠️ [11차시] 일부러 잘못 만든 메서드: 엔티티를 트랜잭션 밖(Controller)으로 내보낸다.
     * TODO [11차시]: PostController.get() 이 이 메서드 대신 findById() 를 쓰도록 고친 뒤 이 메서드를 지우세요.
     */
    public Post findEntityById(Long id) {
        return getPost(id); // member 는 아직 프록시(가짜 객체) 상태
    }

    @Transactional
    public PostResponse update(Long id, PostUpdateRequest request) {
        Post post = getPost(id);
        post.update(request.title(), request.content()); // 변경 감지
        return toResponse(post);
    }

    @Transactional
    public void delete(Long id) {
        Post post = getPost(id);
        postLikeRepository.deleteByPostId(id); // 좋아요 먼저 정리 (외래 키)
        postRepository.delete(post);           // 댓글은 cascade 로 함께 삭제
    }

    private Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
    }

    private PostResponse toResponse(Post post) {
        return PostResponse.of(post,
                commentRepository.countByPostId(post.getId()),
                postLikeRepository.countByPostId(post.getId()));
    }

    private static Map<Long, Long> toMap(List<PostCount> counts) {
        return counts.stream().collect(Collectors.toMap(PostCount::postId, PostCount::count));
    }
}
