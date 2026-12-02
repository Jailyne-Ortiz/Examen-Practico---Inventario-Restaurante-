package ec.restaurante.model;

import jakarta.persistence.*;

@Entity
@Table(name = "detalles_producto")
public class DetalleProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 500)
    private String descripcion;
    @OneToOne(optional = false)
    @JoinColumn(name = "producto_id", unique = true, nullable = false)
    private Producto producto;

    protected DetalleProducto() {
    }

    public DetalleProducto(Producto p) {
        producto = p;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String d) {
        descripcion = d;
    }
}
