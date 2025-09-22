package com.ratan.formloginapi.Services;

import com.ratan.formloginapi.Dto.ProfileDto;
import com.ratan.formloginapi.Dto.SignupRequestDto;
import com.ratan.formloginapi.Dto.UpdateProfileDto;
import com.ratan.formloginapi.Entity.SignupEntity;
import com.ratan.formloginapi.Repository.SignupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ProfileService {

    @Autowired
    SignupRepository signupRepository;

    public ResponseEntity<?> getProfile(String email){
        try{
            Optional<SignupEntity> byEmail = signupRepository.findByEmail(email);
            if(byEmail.isPresent()){
                SignupEntity signupEntity = byEmail.get();
                ProfileDto signupRequestDto=new ProfileDto();
                signupRequestDto.setName(signupEntity.getName());
                signupRequestDto.setEmail(signupEntity.getEmail());
                signupRequestDto.setPhone(signupEntity.getPhone());
                signupRequestDto.setRole(signupEntity.getRole());
                return new ResponseEntity<>(signupRequestDto, HttpStatus.OK);
            }else{
                return new ResponseEntity<>("User not found!",HttpStatus.NOT_FOUND);
            }
        }catch (Exception e){
            return new ResponseEntity<>("Something went wrong! "+e,HttpStatus.CONFLICT);
        }
    }


    public ResponseEntity<?> updateProfile(UpdateProfileDto updateProfileDto,String email){
        try{
            Optional<SignupEntity> byEmail = signupRepository.findByEmail(email);
            if(byEmail.isPresent()){
                SignupEntity signupEntity = byEmail.get();
                signupEntity.setName(updateProfileDto.getName());
                signupEntity.setPassword(updateProfileDto.getPassword());
                return new ResponseEntity<>("Your Profile is updated!", HttpStatus.OK);
            }else{
                return new ResponseEntity<>("User not found!",HttpStatus.NOT_FOUND);
            }
        }catch (Exception e){
            return new ResponseEntity<>("Something went wrong! "+e,HttpStatus.CONFLICT);
        }
    }
}
