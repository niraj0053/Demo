package com.integra.programMngrMgmt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy(proxyTargetClass = true)
@ComponentScan({ "com.integra.common", "com.integra.programMngrMgmt" })
public class App {
	public static void main(String[] args) {
		SpringApplication.run(App.class, args);
	}
}
