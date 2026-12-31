package ru.idp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(3));

        return RestClient.builder().requestFactory(factory);
    }

    @Bean
    public RestClient productRestClient(@LoadBalanced RestClient.Builder builder,
                                        @Value("${clients.product.url}") String baseUrl) {
        return builder.clone().baseUrl(baseUrl).build();
    }

    @Bean
    public RestClient notifyRestClient(@LoadBalanced RestClient.Builder builder,
                                       @Value("${clients.notify.url}") String baseUrl) {
        return builder.clone().baseUrl(baseUrl).build();
    }
}
