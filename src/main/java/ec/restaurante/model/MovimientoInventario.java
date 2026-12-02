package ec.restaurante.model;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name = "movimientos_inventario")
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String tipo;
    @Column(nullable = false)
    private int cantidad;
    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();
    private String nombreProducto;
    @ManyToOne
    @JoinColumn(name = "producto_id")
    private Producto producto;
    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    protected MovimientoInventario() {
    }

    public MovimientoInventario(String t, int q, Producto p, Usuario u) {
        tipo = t;
        cantidad = q;
        producto = p;
        nombreProducto = p.getNombre();
        usuario = u;
    }

    public Long getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getNombreProducto() {
        return nombreProducto != null ? nombreProducto : producto != null ? producto.getNombre() : "Producto eliminado";
    }

    public Usuario getUsuario() {
        return usuario;
    }
}
