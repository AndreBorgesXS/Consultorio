package br.edu.ifto.consultorio.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuração do Thymeleaf para adicionar o URI atual como variável em todos os templates
 */
@Configuration
public class ThymeleafConfig implements WebMvcConfigurer {

    @Bean
    public HandlerInterceptor currentUriInterceptor() {
        return new HandlerInterceptor() {
            @Override
            public void postHandle(HttpServletRequest request, 
                                  jakarta.servlet.http.HttpServletResponse response, 
                                  Object handler, 
                                  ModelAndView modelAndView) {
                if (modelAndView != null) {
                    // Adiciona o URI atual como variável para todos os templates
                    modelAndView.addObject("currentUri", request.getRequestURI());
                }
            }
        };
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(currentUriInterceptor());
    }
}