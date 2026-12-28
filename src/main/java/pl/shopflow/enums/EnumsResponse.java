package pl.shopflow.enums;

import java.util.List;

public record EnumsResponse(List<EnumOption> vatRates, List<EnumOption> productStatuses,
                           List<EnumOption> stockLevels) {
}
