package com.shophub.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.math.BigDecimal;

public record ProductWriteRequest(
        @Positive Long id,
        @NotBlank @Size(min = 6, max = 100) String title,
        @NotBlank @Size(min = 10, max = 2000) String description,
        @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal price,
        @NotNull @DecimalMin("0") @DecimalMax("90") @Digits(integer = 3, fraction = 2)
        BigDecimal discountPercentage,
        @NotNull @PositiveOrZero @DecimalMax("2147483647") BigDecimal stock,
        @NotBlank @Size(max = 100) String brand,
        @NotBlank @Size(max = 120) String category,
        @NotBlank @Size(max = 500) @URL(regexp = "(?i)https?://[^/\\s?#]+[^\\s]*") String thumbnail) {

    @AssertTrue(message = "phải là số nguyên")
    public boolean isStockWhole() {
        return stock == null || stock.stripTrailingZeros().scale() <= 0;
    }
}
