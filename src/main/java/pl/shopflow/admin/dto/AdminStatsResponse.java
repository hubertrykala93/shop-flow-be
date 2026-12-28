package pl.shopflow.admin.dto;

public record AdminStatsResponse(long products, long categories, long lowStockProducts) {
}
