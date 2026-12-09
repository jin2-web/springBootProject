package com.fastcamp.board.post;

import java.time.LocalDateTime;
import lombok.Getter;

/**
 * [2단계 8차시] 게시글 도메인.
 * 지금은 작성자를 authorId(숫자)로 연결한다. 3단계에서 Member 객체 참조(@ManyToOne)로 바뀐다.
 */
@Getter
public class Post {

    private Long id;
    private final Long authorId;
    private String title;
    private String content;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Post(Long authorId, String title, String content) {
        this.authorId = authorId;
        this.title = title;
        this.content = content;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    void assignId(Long id) {
        this.id = id;
    }

    public void update(String title, String content) {
        this.title = title;
        this.content = content;
        this.updatedAt = LocalDateTime.now();
    }
}
