package com.marte.server.ratelimit;

import com.marte.server.exception.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Aplica o {@link LimitadorDeRequisicoes} ao ranking publico, por IP do cliente. Acima do limite
 * responde 429 (no formato de erro padrao da API) com o cabecalho Retry-After.
 */
@Component
public class LimiteRankingInterceptor implements HandlerInterceptor {

    private final LimitadorDeRequisicoes limitador;

    public LimiteRankingInterceptor(@Value("${marte.ranking.limite-por-minuto:60}") int limitePorMinuto, Clock clock) {
        this.limitador = new LimitadorDeRequisicoes(limitePorMinuto, Duration.ofMinutes(1), clock);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        LimitadorDeRequisicoes.Decisao d = limitador.tentar(request.getRemoteAddr());
        if (!d.permitida()) {
            response.setHeader("Retry-After", Long.toString(d.tentarEmSegundos()));
            throw new ApiException(429, "muitas requisicoes ao ranking; tente de novo em " + d.tentarEmSegundos() + " s");
        }
        return true;
    }
}
