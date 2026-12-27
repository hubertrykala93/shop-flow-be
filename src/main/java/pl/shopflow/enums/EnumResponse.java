package pl.shopflow.enums;

import java.util.List;

public record EnumResponse(List<EnumOption> vatRates, List<EnumOption> productStatuses,
                           List<EnumOption> productStockVariants) {
}
