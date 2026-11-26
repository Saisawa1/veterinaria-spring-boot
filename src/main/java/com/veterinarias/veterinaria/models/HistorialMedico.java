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
@Table(name = "historial_medico")
public class HistorialMedico implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idHistorial;

    @Column(name = "fechaApertura", nullable = false)
    @NotNull(message = "La fecha de apertura es obligatoria")
    private LocalDate fechaApertura;

    @Column(name = "alergias", nullable = false)
    @NotBlank(message = "Las alergias son obligatorias (escriba 'Ninguna' si no aplica)")
    @Size(min = 4, max = 255, message = "Alergias de 4-255 letras")
    private String alergias;

    @Column(name = "pesoKg", nullable = false)
    @NotNull(message = "El peso es obligatorio")
    @DecimalMin(value = "0.1", message = "El peso debe ser mayor a 0")
    @DecimalMax(value = "500.0", message = "El peso no puede superar 500 kg")
    private Double pesoKg;

    @Column(name = "observaciones", nullable = false)
    @NotBlank(message = "Las observaciones son obligatorias")
    @Size(min = 10, max = 255, message = "Observaciones de 10-255 letras")
    private String observaciones;

    @OneToOne
    @JoinColumn(
            name = "mascotaIdMascota",
            referencedColumnName = "idMascota"
    )
    private Mascota mascota;
}
