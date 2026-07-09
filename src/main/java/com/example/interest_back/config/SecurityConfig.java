package com.example.interest_back.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. CORS-ஐ Customizer.withDefaults() மூலமா கால் பண்றோம் (இது கீழ இருக்குற Bean-ஐ எடுத்துக்கும்)
                .cors(Customizer.withDefaults())

                // 2. CSRF பிளாக்கை ஆஃப் பண்ணு
                .csrf(AbstractHttpConfigurer::disable)

                // 3. செஷன் வேணாம், நாம டோக்கன் யூஸ் பண்ணிக்கலாம்
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 4. எல்லா API-க்கும் பெர்மிஷன் கொடு
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                );

        return http.build();
    }

    // இதுதான் பிரவுசர் எரரை அடிச்சி காலி பண்ணப்போற "பிரம்மாஸ்திரம்"!
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // எல்லா ஆரிஜினையும் (React Native, React Web, எல்லாமே) அலோ பண்ணு
        configuration.setAllowedOriginPatterns(List.of("*"));

        // எல்லா மெத்தட்ஸையும் அலோ பண்ணு
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // எல்லா ஹெட்டர்ஸையும் அலோ பண்ணு
        configuration.setAllowedHeaders(List.of("*"));

        // டோக்கன் அனுப்ப இது ரொம்ப முக்கியம்
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // இந்த ரூல்ஸை எல்லா API-க்கும் அப்ளை பண்ணு
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}