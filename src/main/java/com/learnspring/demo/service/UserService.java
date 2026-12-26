package com.learnspring.demo.service;

import com.learnspring.demo.model.Users;
import com.learnspring.demo.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepo repo;
    @Autowired
    AuthenticationManager authenticationManager;
    @Autowired
    private JWTService jwtservice;
    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    //System.out.println(encoder.encode("admin123"));

    public Users register(Users user)
    {
        user.setPassword(encoder.encode(user.getPassword()));
        return repo.save(user);
    }

    public String verify(Users user) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(),user.getPassword()));
        if(authentication.isAuthenticated())
            return jwtservice.generateToken(user.getUsername());
        return "fail";
    }

    public Users findOrCreateGoogleUser(String email) {
        Users existing = repo.findByUsername(email);
        if (existing != null) {
            return existing;
        }

        Users googleUser = new Users();
        googleUser.setUsername(email);
        // Google authenticates this account; it has no local password.
        googleUser.setPassword(null);
        return repo.save(googleUser);
    }
}
