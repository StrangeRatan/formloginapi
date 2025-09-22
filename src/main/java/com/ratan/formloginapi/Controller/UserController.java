package com.ratan.formloginapi.Controller;

import com.ratan.formloginapi.Configuration.JwtUtil;
import com.ratan.formloginapi.Configuration.UserDetailServiceImp;
import com.ratan.formloginapi.Dto.LoginRequest;
import com.ratan.formloginapi.Dto.OtpVerificationRequest;

import com.ratan.formloginapi.Dto.SignupRequestDto;
import com.ratan.formloginapi.Dto.UpdateProfileDto;
import com.ratan.formloginapi.Services.AdminService;
import com.ratan.formloginapi.Services.OtpLoginService;
import com.ratan.formloginapi.Services.ProfileService;
import com.ratan.formloginapi.Services.SignupService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import javax.naming.AuthenticationException;

@RestController
@RequestMapping("/formloginapi")
public class UserController {

    @Autowired
    private SignupService signupService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailServiceImp userDetailServiceImp;

    @Autowired
    private ProfileService profileService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AdminService adminService;

    @Autowired
    private OtpLoginService otpLoginService;

    @PostMapping("/public/signup")
    public ResponseEntity<?> signupform(@RequestBody SignupRequestDto request) {

        return signupService.signupRequest(request);
    }

    @PostMapping("/public/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody OtpVerificationRequest request) {
        return signupService.verifyOtp(request);
    }

    @PostMapping("/public/login/otp/request/{email}")
    public ResponseEntity<?> requestOtpLogin(@PathVariable String email) {
        return otpLoginService.loginOtpRequest(email);
    }

    @PostMapping("/public/login/otp/verify")
    public ResponseEntity<?> requestOtpVerify(@RequestBody OtpVerificationRequest request) {
        return otpLoginService.requestOtpVerify(request);
    }

    @PostMapping("/public/login")
    public ResponseEntity<?> generateToken(@RequestBody LoginRequest user) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
        UserDetails userDetails = userDetailServiceImp.loadUserByUsername(user.getEmail());
        String jwt = jwtUtil.generateToken(userDetails.getUsername());
        return new ResponseEntity<>(jwt, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/User/login")
    public ResponseEntity<?> login() {
        return new ResponseEntity<>("Your are Login! ", HttpStatus.OK);
    }

    @PreAuthorize("#email == authentication.name")
    @GetMapping("/profile/getProfile/{email}")
    public ResponseEntity<?> getUserProfile(@PathVariable String email) {
        return profileService.getProfile(email);
    }

    @PreAuthorize("#email == authentication.name")
    @GetMapping("/profile/updateProfile/{email}")
    public ResponseEntity<?> UpdateProfile(@RequestBody UpdateProfileDto updateProfileDto, @PathVariable String email) {
        return profileService.updateProfile(updateProfileDto, email);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/Admin/get-all-user")
    public ResponseEntity<?> getAllUserProfile() {
        return adminService.getAllUserDetail();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/Admin/getProfile/{email}")
    public ResponseEntity<?> getProfile(@PathVariable String email) {
        return adminService.getUserDetail(email);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/Admin/deleteUser/{email}")
    public ResponseEntity<?> deleteUser(@PathVariable String email) {
        return adminService.DeleteUser(email);
    }
}
