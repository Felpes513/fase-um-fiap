package com.seuprojeto.domain;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

@Entity
@Table(
    name = "tb_users",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_users_email",
            columnNames = "email"
        ),
        @UniqueConstraint(
            name = "uk_users_login",
            columnNames = "login"
        )
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class User extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Size(max = 50)
    @Column(name = "full_name", nullable = false, length = 50 )
    private String fullName;

    @Email
    @NotBlank
    @Size(max = 45)
    @Column(nullable = false, unique = true, length = 45 )
    private String email;

    @NotBlank
    @Size(max = 12)
    @Column(nullable = false, unique = true, length = 12 )
    private String login;

    @JsonIgnore
    @NotBlank
    @Column(name = "hash_password", nullable = false )
    private String hashPassword;

    @Column(name = "restaurant_owner", nullable = false )
    private Boolean restaurantOwner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "address_id", nullable = false, foreignKey = @ForeignKey( name = "fk_users_address"))
    private Address address;
}