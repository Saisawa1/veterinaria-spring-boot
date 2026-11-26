package com.veterinarias.veterinaria.models;
 
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

 
import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString

        (exclude = {
        "historialMedico",
        "consultas",
        "veterinarios"
})
@Table(name = "Mascota")
public class Mascota implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idMascota;

    @Column(nullable = false)
    @NotBlank
    @Size(min = 2, max = 80)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull
    private Especie especie;

    @Column(nullable = false)
    @NotBlank
    @Size(min = 2, max = 80)
    private String raza;

    @Column(nullable = false)
    @NotNull
    @Min(0)
    @Max(50)
    private Integer edadAnios;

    @Column(nullable = false)
    private Boolean activo = true;

    @OneToOne(mappedBy = "mascota", cascade = CascadeType.ALL, orphanRemoval = true)
    private HistorialMedico historialmedico;

    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Consulta> consultas = new ArrayList<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "mascota_has_veterinario",
            joinColumns = @JoinColumn(name = "mascotaIdMascota"),
            inverseJoinColumns = @JoinColumn(name = "veterinarioIdVeterinario")
    )
    private Set<Veterinario> veterinarios = new HashSet<>();
}