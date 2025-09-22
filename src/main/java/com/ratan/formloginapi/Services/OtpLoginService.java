package com.ratan.formloginapi.Services;

import com.ratan.formloginapi.Configuration.JwtUtil;
import com.ratan.formloginapi.Configuration.UserDetailServiceImp;
import com.ratan.formloginapi.Dto.OtpVerificationRequest;
import com.ratan.formloginapi.Entity.OtpEntity;
import com.ratan.formloginapi.Entity.SignupEntity;
import com.ratan.formloginapi.Repository.OtpRepository;
import com.ratan.formloginapi.Repository.SignupRepository;
import com.ratan.formloginapi.Utility.GenerateOtp;
import com.ratan.formloginapi.Utility.OtpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OtpLoginService {

    @Autowired
    private SignupRepository signupRepository;

    @Autowired
    private OtpRepository otpRepo;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserDetailServiceImp userDetailServiceImp;

    @Autowired
    private JwtUtil jwtUtil;



    public ResponseEntity<?> loginOtpRequest(String request) {
        try {
            Optional<SignupEntity> byEmail = signupRepository.findByEmail(request.trim().toLowerCase());
            if (byEmail.isPresent()) {
                String otp = OtpUtil.generateOtp();
                OtpEntity otpEntity = new OtpEntity();
                otpEntity.setEmail(request.trim().toLowerCase());
                otpEntity.setOtp(otp);
                otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(5));
                otpRepo.save(otpEntity);
                // Send email
                emailService.sendOtp(request, otp);
                System.out.println("OTP sent to phone: " + otp);

                return new ResponseEntity<>("OTP sent to your email and Phone", HttpStatus.OK);
            } else {
                return new ResponseEntity<>("User not found! ", HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("Something went wrong! :" + e, HttpStatus.CONFLICT);
        }

    }

    public ResponseEntity<?> requestOtpVerify(OtpVerificationRequest request) {
        try {
            Optional<OtpEntity> byEmail = otpRepo.findByEmail(request.getEmail().trim().toLowerCase());
            if (byEmail.isPresent()) {
                OtpEntity otpEntity = byEmail.get();
                if (otpEntity.getExpiryTime().isBefore(LocalDateTime.now())) {
                    return new ResponseEntity<>("OTP expired!", HttpStatus.UNAUTHORIZED);

                }else if (!otpEntity.getOtp().equals(request.getOtp())) {
                    return new ResponseEntity<>("Invalid OTP!", HttpStatus.UNAUTHORIZED);
                }else {
                    UserDetails userDetails = userDetailServiceImp.loadUserByUsername(request.getEmail());
                    String jwt = jwtUtil.generateToken(userDetails.getUsername());
                     otpRepo.delete(otpEntity);
                     return new ResponseEntity<>(jwt,HttpStatus.CREATED);
                }


            }else{
                return new ResponseEntity<>("Otp not found !",HttpStatus.NOT_FOUND);
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


}

