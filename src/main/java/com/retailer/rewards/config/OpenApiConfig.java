package com.retailer.rewards.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger configuration providing API metadata.
 *
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customerRewardsCalculatorOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Customer Rewards Program API")
                        .description("Calculates monthly and total reward points earned by retail customers " +
                                "based on their purchase transactions. Earns 2 points per dollar spent over " +
                                "$100, plus 1 point per dollar spent between $50 and $100, per transaction.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Rewards Program Team")
                                .email("support@example.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
