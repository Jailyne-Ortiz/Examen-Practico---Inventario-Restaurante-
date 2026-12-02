package ec.restaurante.model;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String nombre;
    @OneToMany(mappedBy = "categoria")
    private List<Producto> productos = new ArrayList<>();

    protected Categoria() {
    }

    public Categoria(String n) {
        nombre = n;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String toString() {
        return nombre;
    }
}
