package cl.galponseguro.galpones.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "galpones")
public class Galpon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private double temperatura;

    private int humedad;

    public Galpon() {
    }

    public Galpon(String nombre, double temperatura, int humedad) {
        this.nombre = nombre;
        this.temperatura = temperatura;
        this.humedad = humedad;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getTemperatura() { return temperatura; }
    public void setTemperatura(double temperatura) { this.temperatura = temperatura; }

    public int getHumedad() { return humedad; }
    public void setHumedad(int humedad) { this.humedad = humedad; }
}
