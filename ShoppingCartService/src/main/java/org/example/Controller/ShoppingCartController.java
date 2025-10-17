package org.example.Controller;

import lombok.RequiredArgsConstructor;
import org.example.grpc.HelloClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cart")

public class ShoppingCartController {

    @Autowired
    private HelloClientService helloClientService;

    @GetMapping("/hello/{name}")
    public String sayHello(@PathVariable String name) {
        return helloClientService.sayHello(name);
    }
}
