package org.example.Controller;

import lombok.RequiredArgsConstructor;
import org.example.Service.UserService;
import org.example.Users;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;


    @GetMapping("/welcome")
    public String welcome(){
        return "Hello";
    }

    @GetMapping("/notwelcome")
    public String notWelcome(){
        return "Not Welcome";
    }

    @GetMapping("/{id}")
    public ResponseEntity<Users> getUserById(@PathVariable Integer id) {
        Users users = userService.getUserById(id);
        return users == null ? ResponseEntity.status(404).build() : ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping("/signup")
    public ResponseEntity<Users> signup (@RequestBody Users user){
        //user.setPassword(passwordEncoder.encode(user.getPassword()));
        return ResponseEntity.ok(userService.createUser(user));
    }



}
