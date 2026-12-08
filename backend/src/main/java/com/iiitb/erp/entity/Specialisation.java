package com.iiitb.erp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "specialisation")
@Getter
@Setter
@NoArgsConstructor
public class Specialisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "specialisation_id")
    private Long specialisationId;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "year")
    private Integer year;

    /** A student must have STRICTLY MORE credits than this to earn the specialisation. */
    @Column(name = "credits_required", nullable = false)
    private Integer creditsRequired;
}
