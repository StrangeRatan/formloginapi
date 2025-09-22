package com.ratan.formloginapi.Services;

import com.ratan.formloginapi.Dto.OtpVerificationRequest;

import com.ratan.formloginapi.Dto.SignupRequestDto;
import com.ratan.formloginapi.Entity.OtpEntity;
import com.ratan.formloginapi.Entity.SignupEntity;
import com.ratan.formloginapi.Repository.OtpRepository;
import com.ratan.formloginapi.Repository.SignupRepository;
import com.ratan.formloginapi.Utility.GenerateOtp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class SignupService {

    @Autowired
    private SignupRepository signupRepository;

    @Autowired
    private OtpRepository otpRepo;

    @Autowired
    private EmailService emailService;

    @Autowired
    private GenerateOtp generateOtp;

    @Autowired
    private PasswordEncoder passwordEncoder;


    public ResponseEntity<?> signupRequest(SignupRequestDto request) {
        try {
            Optional<SignupEntity> byEmail = signupRepository.findByEmail(request.getEmail());
            // Check if user already exists
            if (byEmail.isPresent()) {
                SignupEntity signupEntity = byEmail.get();
                if (signupEntity.isEnabled()) {
                    return new ResponseEntity<>("User All-ready Exit!", HttpStatus.CONFLICT);
                } else {
                    generateOtp.generateOtp(request);
                    return new ResponseEntity<>("User exists but not verified,OTP send to your mail, please verify OTP ", HttpStatus.CONFLICT);
                }
            } else {  // create  user not exists
                // Save user (not verified yet)
                SignupEntity user = new SignupEntity();
                user.setName(request.getName());
                user.setEmail(request.getEmail());
                user.setPhone(request.getPhone());
                user.setPassword(passwordEncoder.encode(request.getPassword()));
                user.setEnabled(false);
                signupRepository.save(user);
                generateOtp.generateOtp(request);
                return new ResponseEntity<>("OTP sent to email & phone!", HttpStatus.OK);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("Something went wrong: " + e, HttpStatus.BAD_REQUEST);
        }

    }

    public ResponseEntity<?> verifyOtp(OtpVerificationRequest request) {
        try {
            String email = request.getEmail().trim().toLowerCase();
            Optional<OtpEntity> optionalOtp = otpRepo.findByEmail(email);
            if (optionalOtp.isEmpty()) {
                return new ResponseEntity<>("No OTP found for email: " + email, HttpStatus.NOT_FOUND);
            }

            OtpEntity otpEntity = optionalOtp.get();

            if (otpEntity.getExpiryTime().isBefore(LocalDateTime.now())) {
                return new ResponseEntity<>("OTP expired!", HttpStatus.BAD_REQUEST);

            }

            if (!otpEntity.getOtp().equals(request.getOtp())) {
                return new ResponseEntity<>("Invalid OTP!", HttpStatus.BAD_REQUEST);

            }

            // Mark user as verified
            Optional<SignupEntity> signupEntity = signupRepository.findByEmail(request.getEmail());
            if (signupEntity.isPresent()) {
                SignupEntity user = signupEntity.get();
                user.setEnabled(true);
                signupRepository.save(user);
                // Delete OTP after successful verification
                otpRepo.delete(otpEntity);
            } else {

                return new ResponseEntity<>("User not found with email: " + request.getEmail(), HttpStatus.NOT_FOUND);
            }

            return new ResponseEntity<>("Verification Completed,You are verify!", HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>("Something  Went Wrong: " + e, HttpStatus.BAD_REQUEST);
        }
    }



}
