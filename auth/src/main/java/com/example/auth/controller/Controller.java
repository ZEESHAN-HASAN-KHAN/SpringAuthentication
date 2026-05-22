package com.example.auth.controller;

import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.SignUpRequest;
import com.example.auth.entity.User;
import com.example.auth.service.UserService;
import com.example.auth.utility.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rest/api/v1")
public class Controller {
    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder bCryptPasswordEncoder;
    @GetMapping("/random")
    public int randomInt(){
        return 5;
    }
    @PostMapping("/signup")
    public ResponseEntity<String> signUp(@RequestBody SignUpRequest signUpRequest){
        if(userService.findUser(signUpRequest.getUsername())!=null) return new ResponseEntity<String>("User already exists",HttpStatusCode.valueOf(500));
        User user= new User();
        user.setUserName(signUpRequest.getUsername());
        user.setPassword(bCryptPasswordEncoder.encode(signUpRequest.getPassword()));
        user.setEmail(signUpRequest.getEmail());
        userService.saveUser(user);
        String token=null;
        try{

           token= jwtUtils.generateToken(signUpRequest.getUsername());
        } catch(Exception e){
            System.out.println(e.getMessage());
        }
        return new ResponseEntity<String>(token, HttpStatusCode.valueOf(200));

    }
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest loginRequest){
        String username= loginRequest.getUsername();
        String password= loginRequest.getPassword();

        String bcryptPassword= userService.findUser(username).getPassword();

       boolean isPasswordMatch= bCryptPasswordEncoder.matches(password,bcryptPassword);
       if(isPasswordMatch){
           String token=null;
           try{
                token=jwtUtils.generateToken(username);
           } catch (Exception e){
               System.out.print(e.getMessage());
           }
           return new ResponseEntity<String>(token, HttpStatusCode.valueOf(200));
       }
       return new ResponseEntity<String>("Invalid Credential",HttpStatusCode.valueOf(500));
    }
}
