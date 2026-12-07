package com.example.sproject1;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * [7단계] 테스트
 * MockMvc : 실제 서버를 띄우지 않고 HTTP 요청을 흉내 내어 컨트롤러를 테스트
 */
@SpringBootTest
@AutoConfigureMockMvc
class Sproject1ApplicationTests {

    @Autowired
    MockMvc mockMvc;

    @Test
    void hello() throws Exception {
        mockMvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("안녕하세요, 스프링부트!"));
    }

    @Test
    void greetWithName() throws Exception {
        mockMvc.perform(get("/greet").param("name", "철수"))
                .andExpect(status().isOk())
                .andExpect(content().string("철수님, 반갑습니다!"));
    }

    @Test
    void createMember() throws Exception {
        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"영희\",\"age\":25}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("영희"))
                .andExpect(jsonPath("$.age").value(25));
    }

    @Test
    void createMemberValidationFail() throws Exception {
        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"age\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.age").exists());
    }

    @Test
    void memberNotFound() throws Exception {
        mockMvc.perform(get("/members/9999"))
                .andExpect(status().isNotFound());
    }
}
