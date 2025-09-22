package com.ratan.formloginapi.Configuration;


import com.ratan.formloginapi.Entity.SignupEntity;
import com.ratan.formloginapi.Repository.SignupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserDetailServiceImp implements UserDetailsService {

    @Autowired
    SignupRepository userEntityRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<SignupEntity> byEmail = userEntityRepository.findByEmail(username);
        SignupEntity signupEntity = byEmail.get();
        if(signupEntity.getEmail() !=null){
            return   User.builder()
                    .username(signupEntity.getEmail())
                    .password(signupEntity.getPassword())
                    .roles(signupEntity.getRole())
                    .build();

        }
        else {
            throw new RuntimeException("username not found :"+ username);
        }

    }
}
