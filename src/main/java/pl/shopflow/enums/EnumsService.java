package pl.shopflow.enums;

import org.springframework.stereotype.Service;
import pl.shopflow.product.ProductStatus;
import pl.shopflow.product.StockLevel;
import pl.shopflow.product.VatRate;

import java.util.List;
import java.util.stream.Stream;

@Service
public class EnumsService {

    public EnumsResponse getEnums() {
        List<EnumOption> vatRates = Stream.of(VatRate.values()).map(v -> new EnumOption(v.name(), v.getLabel()))
                .toList();
        List<EnumOption> productStatuses = Stream.of(ProductStatus.values())
                .map(p -> new EnumOption(p.name(), p.getLabel())).toList();
        List<EnumOption> stockLevels = Stream.of(StockLevel.values())
                .map(p -> new EnumOption(p.name(), p.getLabel())).toList();

        return new EnumsResponse(vatRates, productStatuses, stockLevels);

    }
}
