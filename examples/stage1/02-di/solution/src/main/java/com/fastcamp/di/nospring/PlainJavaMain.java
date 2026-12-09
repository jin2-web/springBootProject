package com.fastcamp.di.nospring;

/**
 * 스프링 없이 순수 자바로 실행해 보는 시연용 main.
 * IntelliJ에서 이 파일의 ▶ 버튼으로 실행한다.
 */
public class PlainJavaMain {

    public static void main(String[] args) {
        // ① 원두가 고정된 머신
        System.out.println("[직접 new] " + new HardCodedCoffeeMachine().brew());

        // ② 원두를 밖에서 넣는 머신: 머신 코드는 그대로, 넣는 원두만 바꾼다
        System.out.println("[주입] " + new InjectedCoffeeMachine(new ArabicaBeanPlain()).brew());
        System.out.println("[주입] " + new InjectedCoffeeMachine(new RobustaBeanPlain()).brew());

        // 여기서 '누구를 넣을지 정하고 조립하는 일'을 스프링 컨테이너가 대신해 준다 → coffee 패키지
    }
}
