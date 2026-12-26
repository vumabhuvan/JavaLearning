package com.learnspring.demo.service;

import com.learnspring.demo.model.UserPrincipal;
import com.learnspring.demo.model.Users;
import com.learnspring.demo.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepo repo;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Users user = repo.findByUsername(username);
            if(user==null)
                throw new UsernameNotFoundException("user not found");
        return new UserPrincipal(user);
    }
}
