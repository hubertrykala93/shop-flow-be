package pl.shopflow.admin;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.shopflow.admin.dto.AdminStatsResponse;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
@Tag(name = "Admin - Statistics", description = "Admin statistics")
public class AdminStatsController {

    private final AdminStatsService statsService;

    @GetMapping
    @Operation(summary = "Get admin statistics", description = "Returns an admin sidebar statistics")
    public AdminStatsResponse getStats() {
        return statsService.getStats();
    }
}
