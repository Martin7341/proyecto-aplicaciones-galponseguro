package cl.galponseguro.alertas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "alertas")
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String galponNombre;

    private double temperatura;

    private int humedad;

    @Column(nullable = false)
    private String nivel;

    @Column(nullable = false)
    private String fecha;

    private boolean atendida;

    private String responsable = "";

    @Column(length = 1000)
    private String accion = "";

    public Alerta() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getGalponNombre() { return galponNombre; }
    public void setGalponNombre(String galponNombre) { this.galponNombre = galponNombre; }

    public double getTemperatura() { return temperatura; }
    public void setTemperatura(double temperatura) { this.temperatura = temperatura; }

    public int getHumedad() { return humedad; }
    public void setHumedad(int humedad) { this.humedad = humedad; }

    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public boolean isAtendida() { return atendida; }
    public void setAtendida(boolean atendida) { this.atendida = atendida; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
}
