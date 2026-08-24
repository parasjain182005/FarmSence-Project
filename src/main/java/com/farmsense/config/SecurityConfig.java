package com.farmsense.config;

// ─────────────────────────────────────────────────────────────
//  SecurityConfig.java — Spring Security Configuration
//
//  WHAT IS THIS?
//  Spring Security by default blocks ALL requests and shows a
//  login page. We DON'T want that — we have our own JWT auth.
//  This config disables the default security and lets our
//  custom JwtFilter handle authentication instead.
//
//  Think of it as: "Turn off Spring's built-in login page,
//  we'll handle security ourselves with JWT tokens."
// ─────────────────────────────────────────────────────────────

import com.farmsense.security.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity  // Tells Spring: "I want to customize security settings"
public class SecurityConfig {

    // Our custom JWT filter (Spring will inject it automatically)
    private final JwtFilter jwtFilter;

    // Constructor injection — Spring gives us the JwtFilter object
    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    /**
     * This method configures which URLs are public and which need JWT auth.
     *
     * In Express.js, we used middleware: router.get('/me', requireAuth, ...)
     * In Spring, we configure it all in one place here.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            // Disable CSRF (not needed for REST APIs with JWT)
            .csrf(csrf -> csrf.disable())

            // Disable CORS here (we handle it in WebConfig.java)
            .cors(cors -> {})

            // Allow H2 console to display in iframe
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))

            // Don't create HTTP sessions (we use JWT tokens instead)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Define which URLs are public and which need authentication
            .authorizeHttpRequests(auth -> auth
                // These URLs are PUBLIC (no JWT needed)
                .requestMatchers(
                    "/auth/signup",
                    "/auth/login",
                    "/auth/status",
                    "/health",
                    "/weather",
                    "/soil/**",
                    "/yield/**",
                    "/advisory",
                    "/market",
                    "/tasks",
                    "/image/**",
                    "/gemini",
                    // H2 Database Console (dev only)
                    "/h2-console/**",
                    // Allow static files (HTML, CSS, JS)
                    "/", "/index.html", "/login.html",
                    "/login", "/offline.html",
                    "/manifest.json", "/sw.js",
                    "/*.html", "/*.js", "/*.css", "/*.json", "/*.png", "/*.ico"
                ).permitAll()

                // Everything else needs a valid JWT token
                .anyRequest().authenticated()
            )

            // Add our JWT filter BEFORE Spring's default auth filter
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * BCryptPasswordEncoder Bean
     *
     * BCrypt is a password hashing algorithm (same as bcrypt in Node.js).
     * We create it as a Bean so we can use it anywhere with @Autowired.
     *
     * The number 12 = "strength" (number of hashing rounds).
     * Higher = more secure but slower. 12 is a good default.
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
