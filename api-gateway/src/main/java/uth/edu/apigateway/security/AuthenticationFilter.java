package uth.edu.apigateway.security;

import io.jsonwebtoken.Claims; // <-- 1. Thêm import này
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    @Autowired
    private JwtUtil jwtUtil;

    // Danh sách các endpoint KHÔNG cần xác thực
    private final List<String> publicEndpoints = List.of(
            "/api/auth/login",
            "/api/auth/register"
    );

    public AuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();

            // 1. Bỏ qua, nếu request nằm trong danh sách public
            if (publicEndpoints.stream().anyMatch(path::startsWith)) {
                return chain.filter(exchange);
            }

            // 2. Kiểm tra header Authorization
            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                return this.onError(exchange, "Missing Authorization Header", HttpStatus.UNAUTHORIZED);
            }

            String authHeader = request.getHeaders().get(HttpHeaders.AUTHORIZATION).get(0);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return this.onError(exchange, "Invalid Authorization Header", HttpStatus.UNAUTHORIZED);
            }

            // 3. Lấy token và xác thực
            String token = authHeader.substring(7); // Bỏ "Bearer "
            try {
                if (!jwtUtil.validateToken(token)) {
                    return this.onError(exchange, "Invalid Token", HttpStatus.UNAUTHORIZED);
                }

                // 4. (Quan trọng) Thêm thông tin user vào header cho các service nội bộ
                Claims claims = jwtUtil.getAllClaimsFromToken(token);
                String username = claims.getSubject();

                ServerHttpRequest newRequest = request.mutate()
                        .header("X-Authenticated-User", username)
                        // Bạn cũng có thể thêm roles, v.v.
                        .build();

                return chain.filter(exchange.mutate().request(newRequest).build());

            } catch (Exception e) {
                return this.onError(exchange, "Token Validation Error", HttpStatus.UNAUTHORIZED);
            }
        };
    }

    // 2. Thêm phương thức helper `onError` (đang bị thiếu)
    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        // Bạn có thể set body lỗi chi tiết hơn nếu muốn
        return response.setComplete();
    }

    // 3. Thêm lớp `Config` (đang bị thiếu)
    public static class Config {
        // Để trống, dùng để cấu hình filter nếu cần
    }
}