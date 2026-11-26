package com.veterinarias.veterinaria.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "mascota")
@Table(name = "consulta")
public class Consulta implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idConsulta")
    private Integer idConsulta;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipoConsulta", nullable = false)
    @NotNull(message = "El tipo de consulta es obligatorio")
    private TipoConsulta tipoConsulta;

    @Column(name = "fechaConsulta", nullable = false)
    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fechaConsulta;

    @Column(name = "costoTotal", nullable = false)
    @NotNull(message = "El costo es obligatorio")
    @DecimalMin(value = "0.0", message = "El costo no puede ser negativo")
    private Double costoTotal;

    @Column(name = "diagnostico", nullable = false)
    @NotBlank(message = "El diagnóstico es obligatorio")
    @Size(min = 10, max = 255, message = "Diagnóstico de 10 a 255 caracteres")
    private String diagnostico;

    @Enumerated(EnumType.STRING)
    @Column(name = "estadoConsulta", nullable = false)
    @NotNull(message = "El estado es obligatorio")
    private EstadoConsulta estadoConsulta;

    @ManyToOne
    @JoinColumn(
            name = "mascotaIdMascota",
            referencedColumnName = "idMascota",
            nullable = false
    )
    private Mascota mascota;
}