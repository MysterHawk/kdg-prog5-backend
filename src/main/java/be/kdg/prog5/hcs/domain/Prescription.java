package be.kdg.prog5.hcs.domain;

import be.kdg.prog5.hcs.domain.enums.PrescriptionType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "prescription")
@EqualsAndHashCode(of = {"id", "name", "quantity", "description", "prescriptionType"})
public class Prescription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "name")
    private String name;
    @Column(name = "quantity")
    private int quantity;
    @Column(name = "description")
    private String description;
    @Enumerated(EnumType.STRING)
    private PrescriptionType prescriptionType;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.REFRESH})
    @JoinColumn(name = "appointment_id")
    @JsonIgnore
    private Appointment appointment;
}
