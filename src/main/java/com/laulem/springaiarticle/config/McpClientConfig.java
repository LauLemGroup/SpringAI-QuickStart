package com.laulem.springaiarticle.config;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.net.http.HttpRequest;
import java.time.Duration;
import java.util.function.Supplier;

//@Configuration
public class McpClientConfig {

    @Bean
    public McpSyncClient dateMcpSyncClient() {
        Supplier<String> todaySupplier = () -> System.currentTimeMillis() + "";

        HttpClientStreamableHttpTransport transport =
                HttpClientStreamableHttpTransport.builder("http://localhost:8081/mcp")
                        .requestBuilder(withDynamicHeader("XXX", todaySupplier))
                        .build();

        McpSyncClient client = McpClient.sync(transport)
                .requestTimeout(Duration.ofSeconds(20))
                .build();

        client.initialize();
        return client;
    }

    private static HttpRequest.Builder withDynamicHeader(String name, Supplier<String> valueSupplier) {
        return proxy(HttpRequest.newBuilder(), name, valueSupplier);
    }

    private static HttpRequest.Builder proxy(HttpRequest.Builder delegate, String name, Supplier<String> vs) {
        return newProxy(HttpRequest.Builder.class, (p, m, args) -> switch (m.getName()) {
            case "build" -> delegate.copy().header(name, vs.get()).build();
            case "copy" -> proxy(delegate.copy(), name, vs);
            default -> {
                m.invoke(delegate, args);
                yield p;
            }
        });
    }

    private static <T> T newProxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }
}
