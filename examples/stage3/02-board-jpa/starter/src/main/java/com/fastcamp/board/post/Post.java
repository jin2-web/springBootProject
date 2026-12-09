package com.fastcamp.board.post;

import com.fastcamp.board.comment.Comment;
import com.fastcamp.board.common.BaseTimeEntity;
import com.fastcamp.board.member.Member;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * [3단계 8·9차시] 게시글 엔티티.
 * 2단계의 authorId(숫자) → Member 객체 참조(@ManyToOne)로 바뀌었다.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 외래 키 member_id 는 post 테이블(N 쪽)에 생긴다.
    // TODO [8차시]: @ManyToOne 의 기본 fetch 는 EAGER 다. GET /api/posts/1 을 호출해 쿼리를 확인한 뒤
    //              fetch = FetchType.LAZY 로 바꾸고 무엇이 달라졌는지 비교하세요. (이후 모든 @ManyToOne 은 LAZY)
    @ManyToOne(optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // [9차시] 양방향: 연관관계의 주인은 Comment.post. 게시글이 지워지면 댓글도 함께 지워진다.
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Comment> comments = new ArrayList<>();

    public Post(Member member, String title, String content) {
        this.member = member;
        this.title = title;
        this.content = content;
    }

    public void update(String title, String content) {
        this.title = title;
        this.content = content;
    }

    /** 연관관계 편의 메서드: 양쪽(comment.post, post.comments)을 함께 설정 */
    public Comment addComment(Member author, String content) {
        Comment comment = new Comment(this, author, content);
        comments.add(comment);
        return comment;
    }
}
