package sau.soporte.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "incidentes")
@Getter
@Setter
@NoArgsConstructor
public class Incidente{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String parkingId;
    private String parkingNombre;
    private String equipo;
    private String falla;
    private String prioridad;
    private String estado;
    private String autorNombre;
    private String autorCorreo;

    @Column(length = 4000)
    private String observaciones;

    @Column(length = 4000)
    private String resultado;

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private LocalDateTime fechaResolucion;

    @ElementCollection
    private List<String> evidencias = new ArrayList<>();

    @OneToMany(mappedBy = "incidente", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fecha ASC, id ASC")
    private List<SeguimientoIncidente> seguimientos = new ArrayList<>();

    public void agregar(String tipo, String autor, String mensaje, LocalDateTime fecha){
        SeguimientoIncidente seguimiento = new SeguimientoIncidente();
        seguimiento.setIncidente(this);
        seguimiento.setTipo(tipo);
        seguimiento.setAutor(autor);
        seguimiento.setMensaje(mensaje);
        seguimiento.setFecha(fecha);
        seguimientos.add(seguimiento);
        fechaActualizacion = fecha;
    }
}
