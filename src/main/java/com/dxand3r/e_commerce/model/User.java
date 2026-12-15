package com.dxand3r.e_commerce.model;

import java.time.Instant;

import org.hibernate.generator.EventType;

import org.hibernate.annotations.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity 
@Table(name = "users")
public class User {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    private String name;

    @Column(nullable = false)
    private String username;

    @Column(name = "is_enabled", nullable = false)
    private boolean isEnabled;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", insertable = false, updatable = false, nullable = false)
    private Instant createdAt;

    @Generated(event = {EventType.INSERT,EventType.UPDATE})
    @Column(name = "updated_at", insertable = false, updatable = false, nullable = false)
    private Instant updatedAt;

   

    public User(){

    }

    public User(Long id, String email, String passwordHash, String name, String username, boolean isEnabled, Role role, Instant createdAt, Instant updatedAt){
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.name = name;
        this.username = username;
        this.isEnabled = isEnabled;
        this.role = role;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;

    }


    public void setEmail(String email){
        this.email = email;
    }

    
    public void setPasswordHash(String passwordHash){
        this.passwordHash = passwordHash;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setUsername(String username){
        this.username = username;
    }

    public void setEnabled(boolean isEnabled){
        this.isEnabled = isEnabled;
    }

    public void setRole(Role role){
        this.role = role;
    }

    public Long getId(){
        return id;
    }

    public String getEmail(){
        return email;
    }

    public String getPasswordHash(){
        return passwordHash;
    }

    public String getName(){
        return name;
    }

    public String getUsername(){
        return username;
    }

    public boolean isEnabled(){
        return isEnabled;
    }

    public Role getRole(){
        return role;
    }

    public Instant getCreatedAt(){
        return createdAt;
    }

    public Instant getUpdatedAt(){
        return updatedAt;
    }





    


}
