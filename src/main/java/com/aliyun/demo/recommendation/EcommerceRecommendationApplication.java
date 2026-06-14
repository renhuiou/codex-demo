package com.aliyun.demo.recommendation;

import com.aliyun.demo.recommendation.config.RecommendationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(RecommendationProperties.class)
public class EcommerceRecommendationApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceRecommendationApplication.class, args);
    }
}
