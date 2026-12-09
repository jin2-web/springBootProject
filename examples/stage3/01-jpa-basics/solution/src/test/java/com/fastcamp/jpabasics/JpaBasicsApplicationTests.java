package com.fastcamp.jpabasics;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** 테스트에서는 Docker Compose 가 동작하지 않고, 클래스패스의 H2 메모리 DB 가 자동으로 쓰인다. */
@SpringBootTest
class JpaBasicsApplicationTests {

    @Test
    void contextLoads() {
    }
}
