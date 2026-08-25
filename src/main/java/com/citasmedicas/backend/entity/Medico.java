package com.citasmedicas.backend.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "medicos")
public class Medico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_medico")
    private Long idMedico;

    @OneToOne
    @JoinColumn(
            name = "id_usuario",
            nullable = false,
            unique = true
    )
    private Usuario usuario;

    @Column(nullable = false, length = 100)
    private String especialidad;

    @Column(
            name = "numero_colegiado",
            length = 50
    )
    private String numeroColegiado;

    @ManyToMany
    @JoinTable(
            name = "medicos_clinicas",
            joinColumns = @JoinColumn(
                    name = "id_medico"
            ),
            inverseJoinColumns = @JoinColumn(
                    name = "id_clinica"
            )
    )
    private Set<Clinica> clinicas = new HashSet<>();

    public Medico() {
    }

    public Long getIdMedico() {
        return idMedico;
    }

    public void setIdMedico(Long idMedico) {
        this.idMedico = idMedico;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getNumeroColegiado() {
        return numeroColegiado;
    }

    public void setNumeroColegiado(
            String numeroColegiado) {

        this.numeroColegiado = numeroColegiado;
    }

    public Set<Clinica> getClinicas() {
        return clinicas;
    }

    public void setClinicas(
            Set<Clinica> clinicas) {

        this.clinicas = clinicas;
    }
}