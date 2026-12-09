package com.fastcamp.board.post;

import com.fastcamp.board.common.BusinessException;
import com.fastcamp.board.common.ErrorCode;
import com.fastcamp.board.member.Member;
import com.fastcamp.board.member.MemberRepository;
import com.fastcamp.board.post.dto.PostCreateRequest;
import com.fastcamp.board.post.dto.PostResponse;
import com.fastcamp.board.post.dto.PostUpdateRequest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** [2단계 8차시] 게시글 비즈니스 로직 */
@Service
@RequiredArgsConstructor
public class PostService {

    private static final String UNKNOWN_AUTHOR = "(탈퇴한 회원)";

    private final PostRepository postRepository;
    private final MemberRepository memberRepository; // 작성자 확인·닉네임 조회용

    public PostResponse create(PostCreateRequest request) {
        Member author = memberRepository.findById(request.authorId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
        Post saved = postRepository.save(request.toEntity());
        return PostResponse.of(saved, author.getNickname());
    }

    /** authorId, keyword 모두 선택. null 이면 그 조건은 적용하지 않는다. */
    public List<PostResponse> search(Long authorId, String keyword) {
        return postRepository.findAll().stream()
                .filter(p -> authorId == null || p.getAuthorId().equals(authorId))
                .filter(p -> keyword == null || keyword.isBlank()
                        || p.getTitle().contains(keyword) || p.getContent().contains(keyword))
                .map(this::toResponse)
                .toList();
    }

    public PostResponse findById(Long id) {
        return toResponse(getPost(id));
    }

    public PostResponse update(Long id, PostUpdateRequest request) {
        Post post = getPost(id);
        post.update(request.title(), request.content());
        return toResponse(post);
    }

    public void delete(Long id) {
        getPost(id);
        postRepository.deleteById(id);
    }

    private Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
    }

    private PostResponse toResponse(Post post) {
        String nickname = memberRepository.findById(post.getAuthorId())
                .map(Member::getNickname)
                .orElse(UNKNOWN_AUTHOR);
        return PostResponse.of(post, nickname);
    }
}
