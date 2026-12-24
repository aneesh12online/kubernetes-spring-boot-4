package dev.shopkube.orders;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
public class UnknownProductException extends RuntimeException {

    public UnknownProductException(String sku) {
        super("Unknown product: " + sku);
    }
}
