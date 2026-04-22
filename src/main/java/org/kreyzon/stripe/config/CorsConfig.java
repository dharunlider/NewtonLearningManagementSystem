package org.kreyzon.stripe.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {
    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedOrigin("https://impulz-lms.com");
        config.addAllowedOrigin("http://impulz-lms.com");
        config.addAllowedOrigin("http://localhost:3000");
        config.addAllowedOrigin("http://localhost:3001");
        config.addAllowedOrigin("http://localhost:3002");
        config.addAllowedOrigin("https://vbk0n794-8082.inc1.devtunnels.ms/");
        config.addAllowedOrigin("https://qv5sd4s6-3000.inc1.devtunnels.ms/");
        config.addAllowedOrigin("http://kawinweb.xyz");
        config.addAllowedOrigin("https://vbk0n794-3000.inc1.devtunnels.ms/");
        config.addAllowedOrigin("https://5df0-49-204-113-63.ngrok-free.app");
        config.addAllowedOrigin("https://lms-trent-frontend.vercel.app");
        config.addAllowedOrigin("https://vbk0n794-8080.inc1.devtunnels.ms");
        config.addAllowedOrigin("https://7kprmzp1-3000.inc1.devtunnels.ms/");
        config.addAllowedOrigin("https://newtoninternationalcollege.impulz-lms.com/");
        config.addAllowedOrigin("https://newtoninternationalcollege.impulzlms.com");
//        config.addAllowedOrigin("*");
        config.addAllowedHeader("*");
        config.addAllowedMethod(" GET, POST, PATCH, PUT, DELETE, OPTIONS");
        config.addAllowedMethod("*");
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
