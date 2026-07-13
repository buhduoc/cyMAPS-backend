package com.cymaps.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String metodo = exchange.getRequest().getMethod().name();
        String ruta = exchange.getRequest().getURI().getPath();
        boolean tieneToken = exchange.getRequest()
                .getHeaders()
                .containsKey("Authorization");

        log.info(
                "Gateway recibió {} {} | Authorization presente: {}",
                metodo,
                ruta,
                tieneToken
        );

        return chain.filter(exchange)
                .doOnSuccess(resultado -> log.info(
                        "Gateway respondió {} {} con estado {}",
                        metodo,
                        ruta,
                        exchange.getResponse().getStatusCode()
                ))
                .doOnError(error -> log.error(
                        "Error en Gateway para {} {}: {}",
                        metodo,
                        ruta,
                        error.getMessage()
                ));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
