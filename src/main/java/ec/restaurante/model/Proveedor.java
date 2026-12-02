package ec.restaurante.model;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "proveedores")
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nombre;
    private String telefono;
    @ManyToMany(mappedBy = "proveedores")
    private Set<Producto> productos = new HashSet<>();

    protected Proveedor() {
    }

    public Proveedor(String n, String t) {
        nombre = n;
        telefono = t;
    }
}
