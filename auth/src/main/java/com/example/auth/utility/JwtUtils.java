package com.example.auth.utility;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtils {

    private static final String SECRET_KEY="MY_SECRET_KEY";
    private static final String ISSUER="com.example.com";
    private static final long EXPIRATION_TIME= 15*60*1000;
    private static Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);


    public String generateToken(String username){
        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(username)
                .withIssuedAt(new Date(System.currentTimeMillis()))
                .sign(algorithm);
    }
    public boolean validate(String token){
        try{
            JWTVerifier verifier= JWT.require(algorithm)
                    .withIssuer(ISSUER)
                    .build();
            verifier.verify(token);
            return true;
        } catch (JWTVerificationException exception){
            return false;
        }
    }
    public String getUsernameFromToken(String token) {
        DecodedJWT decodedJWT = JWT.decode(token);
        return decodedJWT.getSubject();
    }
}
