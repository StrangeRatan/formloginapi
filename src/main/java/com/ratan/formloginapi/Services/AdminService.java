package com.ratan.formloginapi.Services;

import com.ratan.formloginapi.Dto.ProfileDto;
import com.ratan.formloginapi.Dto.SignupRequestDto;
import com.ratan.formloginapi.Entity.SignupEntity;
import com.ratan.formloginapi.Repository.SignupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private SignupRepository signupRepository;

    public ResponseEntity<?> getAllUserDetail(){
        List<ProfileDto> list=new ArrayList<>();

        List<SignupEntity> entites=signupRepository.findAll();
        for(SignupEntity entity:entites){
            ProfileDto signupRequestDto=new ProfileDto();
            signupRequestDto.setName(entity.getName());
            signupRequestDto.setPhone(entity.getPhone());
            signupRequestDto.setEmail(entity.getEmail());
            signupRequestDto.setRole(entity.getRole());
            list.add(signupRequestDto);
        }
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    public ResponseEntity<?> getUserDetail(String email){
        try {
            Optional<SignupEntity> byEmail = signupRepository.findByEmail(email);
            if(byEmail.isPresent()){
                SignupEntity signupEntity = byEmail.get();
                ProfileDto profileDto=new ProfileDto();
                profileDto.setName(signupEntity.getName());
                profileDto.setEmail(signupEntity.getEmail());
                profileDto.setPhone(signupEntity.getPhone());
                profileDto.setRole(signupEntity.getRole());

                return new ResponseEntity<>(profileDto,HttpStatus.OK);
            }else {
                return new ResponseEntity<>("User not found!",HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("Something went wrong! :"+e,HttpStatus.CONFLICT);
        }


    }
    public  ResponseEntity<?> DeleteUser(String email){
        try {
            Optional<SignupEntity> byEmail = signupRepository.findByEmail(email);
            if(byEmail.isPresent()){
                SignupEntity signupEntity = byEmail.get();
                Long id = signupEntity.getId();
                signupRepository.deleteById(id);
                return new ResponseEntity<>("Profile delete of user :"+email,HttpStatus.OK);
            }else {
                return new ResponseEntity<>("User not exit",HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
