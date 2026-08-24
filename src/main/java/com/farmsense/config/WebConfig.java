package com.farmsense.config;

// ─────────────────────────────────────────────────────────────
//  WebConfig.java — CORS Configuration
//
//  WHAT IS CORS?
//  CORS = Cross-Origin Resource Sharing.
//  When your frontend (e.g., on localhost:5500) calls your
//  backend (on localhost:3000), the browser blocks it by default.
//  CORS tells the browser: "It's okay, allow these requests."
//
//  In Express.js we did: app.use(cors({ origin: '*' }))
//  Here we do the same thing with Spring Boot.
//
//  KEY ANNOTATION:
//  @Configuration — tells Spring: "this class has settings/config"
// ─────────────────────────────────────────────────────────────

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration  // Marks this class as a configuration class
public class WebConfig {

    /**
     * This method creates a CORS configuration bean.
     *
     * A "Bean" in Spring = an object that Spring manages for you.
     * When you mark a method with @Bean, Spring calls it once at
     * startup and keeps the returned object ready to use.
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {

        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry
                    .addMapping("/**")          // Apply to ALL endpoints
                    .allowedOrigins("*")         // Allow requests from any origin
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Allow these HTTP methods
                    .allowedHeaders("*");        // Allow all headers (including Authorization)
            }
        };
    }
}
