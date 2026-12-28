package pl.shopflow.common;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    PRODUCT_DOES_NOT_EXIST(HttpStatus.NOT_FOUND),
    CATEGORY_EXISTS(HttpStatus.CONFLICT),
    CATEGORY_DOES_NOT_EXIST(HttpStatus.NOT_FOUND),
    CATEGORY_CYCLE(HttpStatus.CONFLICT),
    CATEGORY_HAS_PRODUCTS(HttpStatus.CONFLICT),
    CATEGORY_HAS_CHILDREN(HttpStatus.CONFLICT),
    PRODUCT_EXISTS(HttpStatus.CONFLICT),
    PRODUCT_STATUS_NOT_CHANGEABLE(HttpStatus.CONFLICT),
    PRODUCT_VARIANT_EXISTS(HttpStatus.CONFLICT),
    INVALID_COMPARE_AT_PRICE(HttpStatus.BAD_REQUEST),
    PRODUCT_VARIANT_DOES_NOT_EXIST(HttpStatus.NOT_FOUND),
    STOCK_BELOW_RESERVED(HttpStatus.CONFLICT),
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST),
    MALFORMED_REQUEST(HttpStatus.BAD_REQUEST),
    INVALID_ENUM_VALUE(HttpStatus.BAD_REQUEST),
    PRODUCT_NOT_DELETABLE(HttpStatus.CONFLICT);

    private final HttpStatus status;
}
