package com.edupack.security.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.supplier.Repositories.SupplierRepository;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.model.enums.UserSourceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class JwtTokenUtil implements Serializable {

    @Autowired
    private HumanResourceEmployeeRepository employeeRepository;
    @Autowired
    private AdmissionStudentRepository studentRepository;
    @Autowired
    private SupplierRepository supplierRepository;

    private static final long serialVersionUID = -2550185165626007488L;

    private static final long JWT_TOKEN_VALIDITY = 24 * 60 * 60L;

    private static final long REFRESH_TOKEN_VALIDITY =  7 * 24 * 60 * 60L;

    @Value("${jwt.secret}")
    private String jwtSecret;

    public String generateToken(UserDetails userDetails){
        return generateToken(new HashMap<>(), userDetails);
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {

        User user = (User) userDetails;
        extraClaims.put("userId", user.getId());
//        extraClaims.put("firstname",user.getEmployee().getFirstname());
//        extraClaims.put("lastname", user.getEmployee().getLastname());
        extraClaims.put("userDetails", getAssociatedUserSource(user));
        return JWT.create()
                .withJWTId(UUID.randomUUID().toString())
                .withPayload(extraClaims)
                .withSubject(userDetails.getUsername())
                .withIssuedAt(new Date(System.currentTimeMillis()))
                .withExpiresAt(new Date(System.currentTimeMillis() + JWT_TOKEN_VALIDITY * 1000))
                .sign(getAlgorithm());
    }

    public String generateRefreshToken(UserDetails userDetails){
        return JWT.create()
                .withJWTId(UUID.randomUUID().toString())
                .withSubject(userDetails.getUsername())
                .withIssuedAt(new Date(System.currentTimeMillis()))
                .withExpiresAt(new Date(System.currentTimeMillis() + REFRESH_TOKEN_VALIDITY * 1000))
                .sign(getAlgorithm());
    }

    public String extractUsername(String token) {
        DecodedJWT decodedJWT = decodeToken(token);
        return decodedJWT.getSubject();
    }

    public String extractJti(String token) {
        DecodedJWT decodedJWT = decodeToken(token);
        return decodedJWT.getId();
    }

    public Date extractExpirationDate(String token) {
        return extractExpiration(token);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }


    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token){
        DecodedJWT decodedJWT = decodeToken(token);
        return decodedJWT.getExpiresAt();
    }

    private DecodedJWT decodeToken(String token) {
        JWTVerifier verifier = JWT.require(getAlgorithm()).build();
        try{
            return verifier.verify(token);
        }catch(JWTVerificationException ex){
            throw new JWTVerificationException("JWT is invalid!");
        }
    }


    private Algorithm getAlgorithm(){
        return Algorithm.HMAC256(jwtSecret);
    }

    /**
     * JWT claims only accept primitive/JSON-simple values, so the linked
     * employee/student/supplier record is flattened into a small claim map
     * (the Angular client reads firstname/lastname from "userDetails").
     */
    private Object getAssociatedUserSource(User user) {
        if (user.getSourceType() == null || user.getSourceId() == null) {
            return null;
        }
        return switch (user.getSourceType()) {
            case EMPLOYEE -> employeeRepository.findById(user.getSourceId()).map(employee -> {
                Map<String, Object> details = new LinkedHashMap<>();
                details.put("id", employee.getId());
                details.put("username", user.getUsername());
                details.put("firstname", employee.getFirstname());
                details.put("lastname", employee.getLastname());
                details.put("email", employee.getEmail());
                details.put("ecnumber", employee.getEcnumber());
                return (Object) details;
            }).orElse(null);
            case STUDENT -> studentRepository.findById(user.getSourceId()).map(student -> {
                Map<String, Object> details = new LinkedHashMap<>();
                details.put("id", student.getId());
                details.put("username", user.getUsername());
                details.put("firstname", student.getFirstname());
                details.put("lastname", student.getLastname());
                details.put("email", student.getEmail());
                details.put("studentNumber", student.getStudentNumber());
                return (Object) details;
            }).orElse(null);
            case SUPPLIER, EXTERNAL_EXAMINER -> supplierRepository.findById(user.getSourceId()).map(supplier -> {
                Map<String, Object> details = new LinkedHashMap<>();
                details.put("id", supplier.getId());
                details.put("username", user.getUsername());
                return (Object) details;
            }).orElse(null);
        };
    }

}
