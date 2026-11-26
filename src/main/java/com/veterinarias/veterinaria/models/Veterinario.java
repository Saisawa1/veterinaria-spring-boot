package com.veterinarias.veterinaria.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "mascotas")
@Table(
        name = "Veterinario",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "licencia_unica",
                        columnNames = "numeroLicencia"
                )
        }
)
public class Veterinario implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idVeterinario;

    @Column(name = "nombreCompleto", nullable = false)
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 4, max = 100, message = "Nombre de 4-100 letras")
    private String nombreCompleto;

    @Enumerated(EnumType.STRING)
    @Column(name = "especialidad", nullable = false)
    @NotNull(message = "La especialidad es obligatoria")
    private Especialidad especialidad;

    @Column(name = "numeroLicencia", nullable = false, unique = true)
    @NotBlank(message = "El número de licencia es obligatorio")
    @Size(min = 4, max = 30, message = "Licencia de 4-30 caracteres")
    private String numeroLicencia;

    @Column(name = "disponible", nullable = false)
    @NotNull(message = "Debe indicar disponibilidad")
    private Boolean disponible = true;

    @Column(name = "telefono", nullable = false)
    @NotBlank(message = "El teléfono es obligatorio")
    @Size(min = 7, max = 20, message = "Teléfono de 7-20 caracteres")
    private String telefono;

    @ManyToMany(mappedBy = "veterinarios")
    private Set<Mascota> mascotas = new HashSet<>();
}