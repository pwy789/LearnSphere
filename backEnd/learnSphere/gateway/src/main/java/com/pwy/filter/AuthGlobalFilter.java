package com.pwy.filter;

import com.pwy.config.AuthProperties;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import java.util.List;

//身份验证,路由全局网关过滤器
@Component
@Slf4j
@ConditionalOnClass(GlobalFilter.class)
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final AuthProperties authProperties;

    private static final AntPathMatcher antPathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();
        String path = request.getPath().toString();
        List<String> excludePaths = authProperties.getExcludePaths();
        //校验当前请求是否不需要登录
        for (String excludePath : excludePaths) {
            if (antPathMatcher.match(excludePath, path)) {
                return chain.filter(exchange);
            }
        }
        //说明请求需要拦截
       List<String> authList = request.getHeaders().get("authorization");
        String token;
         if(authList==null || StringUtils.isBlank(token=authList.get(0))){
             response.setStatusCode(HttpStatus.UNAUTHORIZED);
             return response.setComplete();
         }
        ServerWebExchange swe = exchange.mutate().request(build -> build.header("token",token)).build();
       return chain.filter(swe);
    }

    @Override
    public int getOrder() {
        return 0;
    }

}
