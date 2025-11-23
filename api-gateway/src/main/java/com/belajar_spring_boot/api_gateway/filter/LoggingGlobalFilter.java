package com.belajar_spring_boot.api_gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain; 
import org.springframework.cloud.gateway.filter.GlobalFilter; 
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono; 

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class LoggingGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(LoggingGlobalFilter.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startTime = System.currentTimeMillis();
        String requestId = java.util.UUID.randomUUID().toString().substring(0, 8);
        
        logRequest(exchange, requestId);

        return chain.filter(exchange).doFinally(signalType -> {
            long duration = System.currentTimeMillis() - startTime;
            logResponse(exchange, requestId, duration);
        });
    }

    private void logRequest(ServerWebExchange exchange, String requestId) {
        var request = exchange.getRequest();
        
        logger.info("╔═══════════════════════════════════════════════════════════════");
        logger.info("║ [REQUEST] ID: {}", requestId);
        logger.info("║ Time: {}", LocalDateTime.now().format(formatter));
        logger.info("║ Method: {}", request.getMethod());
        logger.info("║ URI: {}", request.getURI());
        logger.info("║ Path: {}", request.getPath());
        logger.info("║ Remote Address: {}", 
            request.getRemoteAddress() != null ? request.getRemoteAddress().getAddress().getHostAddress() : "N/A");
        
        // Log Headers
        HttpHeaders headers = request.getHeaders();
        logger.info("║ Headers:");
        headers.forEach((key, value) -> {
            if (!key.equalsIgnoreCase("authorization")) { // Hide sensitive headers
                logger.info("║   {}: {}", key, String.join(", ", value));
            }
        });
        logger.info("╚═══════════════════════════════════════════════════════════════");
    }

    private void logResponse(ServerWebExchange exchange, String requestId, long duration) {
        var response = exchange.getResponse();
        
        logger.info("╔═══════════════════════════════════════════════════════════════");
        logger.info("║ [RESPONSE] ID: {}", requestId);
        logger.info("║ Time: {}", LocalDateTime.now().format(formatter));
        logger.info("║ Status Code: {}", response.getStatusCode());
        logger.info("║ Duration: {} ms", duration);
        logger.info("║ URI: {}", exchange.getRequest().getURI());
        
        // Log Response Headers
        HttpHeaders headers = response.getHeaders();
        if (!headers.isEmpty()) {
            logger.info("║ Response Headers:");
            headers.forEach((key, value) -> {
                logger.info("║   {}: {}", key, String.join(", ", value));
            });
        }
        logger.info("╚═══════════════════════════════════════════════════════════════");
    }

    @Override
    public int getOrder() {
        return -1; // Execute before other filters
    }
}
