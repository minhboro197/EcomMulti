package org.example.Controller;

import lombok.RequiredArgsConstructor;
import org.example.grpc.ProductClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cart")

public class ShoppingCartController {

    @Autowired
    private ProductClientService productClientService;

    @GetMapping("/hello/{productId}")
    public String sayHello(@PathVariable String productId) {
        System.out.println("getit");
        return productClientService.  getProduct(productId);
    }
}
