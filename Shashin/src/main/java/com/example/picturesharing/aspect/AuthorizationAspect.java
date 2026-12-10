
package com.example.picturesharing.aspect;

import java.util.Arrays;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpSession;

@Aspect
@Component
public class AuthorizationAspect {
    @Before("@annotation(requiredRole)")
    public void checkAuthorization(RequiredRole requiredRole) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes(); // mengambil request

        if(attributes == null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Request not available");
        }

        HttpSession session = attributes.getRequest().getSession(false); 

        Object username = null;

        if(session == null){
            username = null;
        } else{
            username = session.getAttribute("username");
        }

        if(username == null){ // menolak pengguna yg belum login 
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "You are not logged in");
        }

        String[] allowedRoles= requiredRole.value(); // mengambil role yang di izinkan dari annotation

        if(Arrays.asList(allowedRoles).contains("*")){
            return;
        }

        Object role = session.getAttribute("role");

        if(role == null || !Arrays.asList(allowedRoles).contains(role.toString())){ //memeriksa apakah role pengguna sesuai
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Your role is not allowed to access this page");
        }
    }
}
