package com.fastcamp.board.post;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

/** [2단계 8차시] 게시글 메모리 저장소 */
@Repository
public class PostRepository {

    private final Map<Long, Post> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public Post save(Post post) {
        if (post.getId() == null) {
            post.assignId(sequence.incrementAndGet());
        }
        store.put(post.getId(), post);
        return post;
    }

    public Optional<Post> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    /** 최신 글이 먼저 오도록 id 내림차순 */
    public List<Post> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Post::getId).reversed())
                .toList();
    }

    public void deleteById(Long id) {
        store.remove(id);
    }
}
