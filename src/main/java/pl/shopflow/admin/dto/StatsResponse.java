package pl.shopflow.admin.dto;

public record StatsResponse(long products, long categories, long lowStockProducts) {
}
