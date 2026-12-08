package com.iiitb.erp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Join entity: a course counts towards a specialisation. */
@Entity
@Table(name = "specialisation_course",
        uniqueConstraints = @UniqueConstraint(name = "uk_spec_course", columnNames = {"specialisation_id", "course_id"}))
@Getter
@Setter
@NoArgsConstructor
public class SpecialisationCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "specialisation_id", nullable = false)
    private Specialisation specialisation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
}
