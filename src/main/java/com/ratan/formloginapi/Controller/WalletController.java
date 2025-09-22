package com.ratan.formloginapi.Controller;

import com.ratan.formloginapi.Entity.SignupEntity;
import com.ratan.formloginapi.Repository.SignupRepository;
import com.ratan.formloginapi.wallerConfiguration.RechargeRequestDTO;
import com.ratan.formloginapi.wallerConfiguration.WalletClientService;
import com.ratan.formloginapi.wallerConfiguration.WalletDto;
import com.walletmicroservice.DTO.VerifyPaymentRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    @Autowired
    private SignupRepository signupRepository;

    @Autowired
    private WalletClientService walletClientService;

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<?> rechargeWallet() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        Optional<SignupEntity> byEmail = signupRepository.findByEmail(username);
        SignupEntity signupEntity = byEmail.get();
        Long id = signupEntity.getId();
        WalletDto wallet = walletClientService.createWallet(id);
        wallet.setEmail(byEmail.get().getEmail());
        return new ResponseEntity<>(wallet, HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/recharge")
    public ResponseEntity<?> rechargeWallet(@RequestBody RechargeRequestDTO request) throws Exception {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        Optional<SignupEntity> byEmail = signupRepository.findByEmail(username);
        if (byEmail.isPresent()) {
            SignupEntity signupEntity = byEmail.get();
            Long id = signupEntity.getId();

            // Step 1: Create Razorpay order
            String orderJson = walletClientService.rechargeWallet(id, request.getAmount());

            return ResponseEntity.ok(orderJson);
        } else {
            return new ResponseEntity<>("User not found", HttpStatus.BAD_REQUEST);
        }
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(@RequestBody VerifyPaymentRequest request) throws Exception {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        Optional<SignupEntity> byEmail = signupRepository.findByEmail(username);
        if (byEmail.isPresent()) {
            SignupEntity signupEntity = byEmail.get();
            Long id = signupEntity.getId();
            String result = walletClientService.verifyPayment(id, request);

            return ResponseEntity.ok(result);
        } else {
            return new ResponseEntity<>("User not found", HttpStatus.BAD_REQUEST);
        }
    }

    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/getwallet")
    public ResponseEntity<?> getWallet() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        Optional<SignupEntity> byEmail = signupRepository.findByEmail(username);
        if (byEmail.isPresent()) {
            SignupEntity signupEntity = byEmail.get();
            Long id = signupEntity.getId();
            WalletDto wallet = walletClientService.getWallet(id);
            wallet.setEmail(byEmail.get().getEmail());
            return ResponseEntity.ok(wallet);
        } else {
            return new ResponseEntity<>("User not found", HttpStatus.BAD_REQUEST);
        }
    }
}
