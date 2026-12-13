package br.com.fiap.restaurante.Domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

import org.springframework.data.annotation.Id;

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
@EqualsAndHashCode(of = "id", callSuper = false)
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