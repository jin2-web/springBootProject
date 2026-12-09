package com.fastcamp.shop;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** application.yml 의 app.shop-name 을 읽는다. */
@ConfigurationProperties(prefix = "app")
public record AppProperties(String shopName) {
}
