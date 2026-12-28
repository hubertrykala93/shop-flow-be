package pl.shopflow.enums;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Enums", description = "Enum values for frontend dropdowns")
@RestController
@RequestMapping("/api/enums")
@RequiredArgsConstructor
public class EnumsController {

    private final EnumsService enumsService;

    @Operation(summary = "Get enum values", description = "Returns all enums used by the API with their labels")
    @GetMapping
    public EnumsResponse getEnums() {
        return this.enumsService.getEnums();
    }
}
