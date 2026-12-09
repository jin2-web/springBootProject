package com.fastcamp.di.coffee;

// @Component  ← 원두를 로부스타로 교체하기 위해 주석 처리했다.
//               다시 켜면 CoffeeBean 타입 빈이 2개가 되어 NoUniqueBeanDefinitionException 발생 (5차시)
public class ArabicaBean implements CoffeeBean {
    @Override
    public String name() {
        return "아라비카";
    }
}
