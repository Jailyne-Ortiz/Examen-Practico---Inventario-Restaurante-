package ec.restaurante.model;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nombre;
    @Column(nullable = false, unique = true)
    private String correo;
    @Column(nullable = false)
    private String rol;
    @OneToMany(mappedBy = "usuario")
    private List<MovimientoInventario> movimientos = new ArrayList<>();

    protected Usuario() {
    }

    public Usuario(String n, String c, String r) {
        nombre = n;
        correo = c;
        rol = r;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getRol() {
        return rol;
    }

    public void actualizar(String n, String c, String r) {
        nombre = n;
        correo = c;
        rol = r;
    }

    public String toString() {
        return nombre + " (" + rol + ")";
    }
}
