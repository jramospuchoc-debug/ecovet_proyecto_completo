package pe.edu.utp.ecovet.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "citas")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCita; 
    
    @NotBlank(message = "El DNI o nombre del cliente es obligatorio")
    private String dniCliente; 
    
    @NotBlank(message = "El nombre de la mascota es obligatorio")
    private String nombreMascota;
    
    @NotBlank(message = "Debe especificar un servicio")
    private String servicioSolicitado;
    
    private String estadoSpa;
    
    @NotNull(message = "El progreso es obligatorio")
    @Min(value = 0, message = "El progreso mínimo es 0%")
    @Max(value = 100, message = "El progreso máximo es 100%")
    private Integer progresoPorcentaje;

    public Cita() {}

    public Cita(String dniCliente, String nombreMascota, String servicioSolicitado, String estadoSpa, Integer progresoPorcentaje) {
        this.dniCliente = dniCliente;
        this.nombreMascota = nombreMascota;
        this.servicioSolicitado = servicioSolicitado;
        this.estadoSpa = estadoSpa;
        this.progresoPorcentaje = progresoPorcentaje;
    }

    public Long getIdCita() { return idCita; }
    public void setIdCita(Long idCita) { this.idCita = idCita; }

    public String getDniCliente() { return dniCliente; }
    public void setDniCliente(String dniCliente) { this.dniCliente = dniCliente; }

    public String getNombreMascota() { return nombreMascota; }
    public void setNombreMascota(String nombreMascota) { this.nombreMascota = nombreMascota; }

    public String getServicioSolicitado() { return servicioSolicitado; }
    public void setServicioSolicitado(String servicioSolicitado) { this.servicioSolicitado = servicioSolicitado; }

    public String getEstadoSpa() { return estadoSpa; }
    public void setEstadoSpa(String estadoSpa) { this.estadoSpa = estadoSpa; }

    public Integer getProgresoPorcentaje() { return progresoPorcentaje; }
    public void setProgresoPorcentaje(Integer progresoPorcentaje) { this.progresoPorcentaje = progresoPorcentaje; }
}