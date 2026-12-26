package pl.shopflow.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties(prefix = "shopflow")
public record ShopflowProperties(@NotNull @Valid Cors cors, @Positive int lowStockThreshold) {

    public record Cors(@NotEmpty @Valid List<String> allowedOrigins) {
    }
}
