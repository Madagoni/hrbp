package com.example.Hr.Hrbp.emailOTPverification;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;


@Repository
public interface UserRepo extends JpaRepository<User, Long>{
//     User findByEmail(String email);
	 
	@Transactional
	    void deleteByEmployeeId(String employeeId);


}
