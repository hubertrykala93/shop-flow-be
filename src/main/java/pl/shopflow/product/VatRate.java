package pl.shopflow.product;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum VatRate {
    VAT_23("23%", BigDecimal.valueOf(23)),
    VAT_8("8%", BigDecimal.valueOf(8)),
    VAT_5("5%", BigDecimal.valueOf(5)),
    VAT_0("0%", BigDecimal.valueOf(0)),
    ZW("zw", BigDecimal.valueOf(0));

    private final String label;
    private final BigDecimal rate;
}
