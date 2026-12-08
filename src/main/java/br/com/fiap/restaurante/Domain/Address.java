package com.seuprojeto.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

@Entity
@Table(
    name = "tb_address",
    indexes = {
        @Index(
            name = "idx_address_zip_code",
            columnList = "zip_code"
        )
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Address extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String street;

    @NotBlank
    @Size(max = 10)
    @Column(nullable = false, length = 10)
    private String number;

    @Size(max = 100)
    @Column(length = 100)
    private String complement;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String neighborhood;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String city;

    @NotBlank
    @Size(max = 2)
    @Column(nullable = false, length = 2)
    private String state;

    @NotBlank
    @Size(max = 10)
    @Column(name = "zip_code", nullable = false, length = 10)
    private String zipCode;
}