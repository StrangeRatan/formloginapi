package com.ratan.formloginapi.Utility;

import com.ratan.formloginapi.Dto.SignupRequestDto;
import com.ratan.formloginapi.Entity.OtpEntity;
import com.ratan.formloginapi.Repository.OtpRepository;
import com.ratan.formloginapi.Repository.SignupRepository;
import com.ratan.formloginapi.Services.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;


import java.time.LocalDateTime;
import java.util.Optional;


@Configuration
public class GenerateOtp {
    @Autowired
    private SignupRepository signupRepository;

    @Autowired
    private OtpRepository otpRepo;

    @Autowired
    private EmailService emailService;

    // Generate OTP
    public void generateOtp(SignupRequestDto request) {
        Optional<OtpEntity> byEmail = otpRepo.findByEmail(request.getEmail());
        if(byEmail.isPresent()){
            OtpEntity otpEntity = byEmail.get();
            String otp = OtpUtil.generateOtp();
            otpEntity.setOtp(otp);
            otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(5));
            otpRepo.save(otpEntity);
            emailService.sendOtp(request.getEmail(), otp);
            System.out.println("OTP sent to phone: " + otp);

        }else {
            String otp = OtpUtil.generateOtp();
            OtpEntity otpEntity = new OtpEntity();
            otpEntity.setEmail(request.getEmail().trim().toLowerCase());
            otpEntity.setOtp(otp);
            otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(5));
            otpRepo.save(otpEntity);
            emailService.sendOtp(request.getEmail(), otp);
            System.out.println("OTP sent to phone: " + otp);
        }

    }



}
