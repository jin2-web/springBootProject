package com.example.sproject1.member;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * [5단계] REST API 컨트롤러 (CRUD)
 *
 *  POST   /members        회원 등록   (Create)
 *  GET    /members        전체 조회   (Read)
 *  GET    /members/{id}   단건 조회   (Read)
 *  PUT    /members/{id}   수정        (Update)
 *  DELETE /members/{id}   삭제        (Delete)
 */
@RestController
@RequestMapping("/members")   // 이 클래스의 모든 주소 앞에 /members 가 붙음
public class MemberController {

    private final MemberService memberService;

    // 생성자 주입(DI): 스프링이 MemberService 빈을 자동으로 넣어줌
    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    public ResponseEntity<Member> create(@Valid @RequestBody MemberRequest request) {
        Member member = memberService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(member); // 201 Created
    }

    @GetMapping
    public List<Member> findAll() {
        return memberService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Member> findById(@PathVariable Long id) {
        return memberService.findById(id)
                .map(ResponseEntity::ok)                       // 있으면 200 OK
                .orElse(ResponseEntity.notFound().build());    // 없으면 404 Not Found
    }

    @PutMapping("/{id}")
    public ResponseEntity<Member> update(@PathVariable Long id,
                                         @Valid @RequestBody MemberRequest request) {
        return memberService.update(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (memberService.delete(id)) {
            return ResponseEntity.noContent().build();         // 204 No Content
        }
        return ResponseEntity.notFound().build();
    }
}
