package com.fastcamp.board.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** [2단계 8차시] Swagger UI 상단에 보이는 API 문서 정보 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("패스트 게시판 API")
                .description("3단계: MySQL + Spring Data JPA 회원·게시글·댓글·좋아요")
                .version("v1"));
    }
}
