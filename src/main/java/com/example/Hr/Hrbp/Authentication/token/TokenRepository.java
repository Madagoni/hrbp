package com.example.Hr.Hrbp.Authentication.token;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;



@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {

    @Query("SELECT t FROM Token t WHERE (t.organisationEntity.id = :userId OR t.employeeRegEntity.id = :userId OR t.managers.id = :userId)" +
            "AND (t.expired = false AND t.revoked = false)")
    List<Token> findAllValidTokensByUser(Integer userId);


    Optional<Token> findByToken(String token);



    @Modifying
    @Transactional
    @Query("DELETE FROM Token t WHERE t.expired = true")
    void deleteExpiredTokens();
}

