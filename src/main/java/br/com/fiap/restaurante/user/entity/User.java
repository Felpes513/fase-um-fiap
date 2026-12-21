package br.com.fiap.restaurante.user.entity;

import jakarta.persistence.*;
import java.util.UUID;

import java.time.LocalDateTime;

@Entity
@Table(name = "tb_users", uniqueConstraints = {
        @UniqueConstraint(name = "uk_users_email", columnNames = "email"),
        @UniqueConstraint(name = "uk_users_login", columnNames = "login")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "full_name", nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 180)
    private String email;

    @Column(nullable = false, length = 60)
    private String login;

    @Column(name = "hash_password", nullable = false, columnDefinition = "TEXT")
    private String password;

    @ManyToOne(cascade = CascadeType.PERSIST, optional = false)
    @JoinColumn(name = "address_id", nullable = false)
    private Address address;

    @Column(name = "restaurant_owner", nullable = false)
    private boolean restaurantOwner;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime lastUpdatedAt;

    @PrePersist
    void onCreate() {
        lastUpdatedAt = LocalDateTime.now();
    }

    @PreUpdate
    void onUpdate() {
        lastUpdatedAt = LocalDateTime.now();
    }

    protected User() {
    }

    public User(String name, String email, String login,
                String password, Address address, UserType userType) {
        this.name = name;
        this.email = email;
        this.login = login;
        this.password = password;
        this.address = address;
        this.restaurantOwner = userType == UserType.DONO_RESTAURANTE;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public Address getAddress() {
        return address;
    }

    public UserType getUserType() {
        return restaurantOwner ? UserType.DONO_RESTAURANTE : UserType.CLIENTE;
    }

    public LocalDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public void setPassword(String encode) {
        this.password = encode;
    }
}

