package com.ratan.formloginapi.Repository;


import com.ratan.formloginapi.Entity.SignupEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface SignupRepository extends JpaRepository<SignupEntity,Long> {
    Optional<SignupEntity> findByEmail(String email);

}
