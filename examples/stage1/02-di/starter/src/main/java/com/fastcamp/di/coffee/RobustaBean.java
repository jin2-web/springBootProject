package com.fastcamp.di.coffee;

// TODO 2: 로부스타 원두를 완성하고, CoffeeMachine 코드를 '한 줄도 바꾸지 않고' 원두를 교체하세요.
//   1) name() 이 "로부스타" 를 반환하도록 수정
//   2) 이 클래스에 @Component 를 붙이고, ArabicaBean 의 @Component 는 주석 처리
//   3) 실행해서 "로부스타 커피 완성!" 이 출력되는지 확인
//   (도전) 두 원두 모두 @Component 를 붙이면 어떤 에러가 나는지 읽어 보세요.
public class RobustaBean implements CoffeeBean {
    @Override
    public String name() {
        return "TODO";
    }
}
