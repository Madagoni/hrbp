package com.example.Hr.Hrbp.Authentication.token;





import com.example.Hr.Hrbp.EmployeeRegistration.EmployeeRegEntity;
import com.example.Hr.Hrbp.Managers.Managers;
import com.example.Hr.Hrbp.Organisation.OrganisationEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;

@Entity
public class Token {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "token_seq_gen")
    @SequenceGenerator(name = "token_seq_gen", sequenceName = "token_seq", allocationSize = 1)
    private Integer id;

    @Column(columnDefinition = "LONGBLOB",unique = true)
    private String token;

    @Enumerated(EnumType.STRING)
    private TokenType tokenType = TokenType.BEARER;

    private boolean revoked;

    private boolean expired;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "org_id", nullable = true) // Made nullable for flexibility
    private OrganisationEntity organisationEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emp_id", nullable = true) // Made nullable for flexibility
    private EmployeeRegEntity employeeRegEntity;
    
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mId_id", nullable = true) // Made nullable for flexibility
    private Managers managers;






    // Default constructor
    public Token() {}

    // All-args constructor


    public Token(Integer id, String token, TokenType tokenType, boolean revoked, boolean expired, OrganisationEntity organisationEntity, EmployeeRegEntity employeeRegEntity) {
        this.id = id;
        this.token = token;
        this.tokenType = tokenType;
        this.revoked = revoked;
        this.expired = expired;
        this.organisationEntity = organisationEntity;
        this.employeeRegEntity = employeeRegEntity;
    }

    // Getters and setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public TokenType getTokenType() {
        return tokenType;
    }

    public void setTokenType(TokenType tokenType) {
        this.tokenType = tokenType;
    }

    public boolean isRevoked() {
        return revoked;
    }

    public void setRevoked(boolean revoked) {
        this.revoked = revoked;
    }

    public boolean isExpired() {
        return expired;
    }

    public void setExpired(boolean expired) {
        this.expired = expired;
    }

    public EmployeeRegEntity getEmployeeRegEntity() {
        return employeeRegEntity;
    }

    public void setEmployeeRegEntity(EmployeeRegEntity employeeRegEntity) {
        this.employeeRegEntity = employeeRegEntity;
    }

    public OrganisationEntity getOrganisationEntity() {
        return organisationEntity;
    }

    public void setOrganisationEntity(OrganisationEntity organisationEntity) {
        this.organisationEntity = organisationEntity;
    }
    
    

    public Managers getManagers() {
		return managers;
	}

	public void setManagers(Managers managers) {
		this.managers = managers;
	}

	// Updated setUser method
    public void setUser(Object user) {
        if (user instanceof OrganisationEntity) {
            this.organisationEntity = (OrganisationEntity) user;
        }
        else if (user instanceof EmployeeRegEntity) {
            this.employeeRegEntity = (EmployeeRegEntity) user;
        }
        else if (user instanceof Managers) {
            this.managers = (Managers) user;
        }
        else {
            throw new IllegalArgumentException("Unsupported user type");
        }
    }
}
