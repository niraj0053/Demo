package com.integra.common;

import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Hello world!
 *
 */
//@PropertySource("classpath:lexical.properties")
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class App {

    public static void main(String[] args) {
        System.out.println("Hello World!");
    }
}
