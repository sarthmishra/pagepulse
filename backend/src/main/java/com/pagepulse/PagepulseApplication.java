package com.pagepulse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// CLASS: PagepulseApplication - the entry point of the whole Spring Boot app.
// @SpringBootApplication is 3 annotations combined: @Configuration + @EnableAutoConfiguration + @ComponentScan.
// It tells Spring "scan this package and everything under it for @Component, @Service, @RestController etc."
@SpringBootApplication
public class PagepulseApplication {

    // METHOD: main - the JVM entry point. SpringApplication.run() boots the embedded Tomcat server,
    // creates the Spring container (ApplicationContext), and wires all your beans together.
    public static void main(String[] args) {
        SpringApplication.run(PagepulseApplication.class, args);
    }
}
