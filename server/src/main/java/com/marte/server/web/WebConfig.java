package com.marte.server.web;

import com.marte.server.ratelimit.LimiteRankingInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor auth;
    private final LimiteRankingInterceptor limiteRanking;

    public WebConfig(AuthInterceptor auth, LimiteRankingInterceptor limiteRanking) {
        this.auth = auth;
        this.limiteRanking = limiteRanking;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // O ranking global e publico (so leitura); enviar partidas e ver o historico exigem token.
        registry.addInterceptor(auth).addPathPatterns("/api/matches/**");
        // Por ser publico, o ranking tem limite de requisicoes por IP (429 acima dele).
        registry.addInterceptor(limiteRanking).addPathPatterns("/api/ranking", "/api/ranking/**");
    }
}
