package com.example.interest_back.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // எல்லா API எண்ட்பாயிண்ட்களுக்கும்
                .allowedOriginPatterns("*") // பிரவுசர் CORS எரர் அடிக்காம இருக்க இதுதான் பெஸ்ட்
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true); // டோக்கன் மற்றும் செக்யூரிட்டி டேட்டா பாஸ் ஆக இது கண்டிப்பா வேணும்!
    }

    // அப்பா போட்டோ மற்றும் சைன் மொபைல் ஆப்ல பார்க்க இது முக்கியம்!
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}