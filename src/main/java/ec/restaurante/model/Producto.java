package ec.restaurante.model;

import jakarta.persistence.*;
import java.math.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nombre;
    @Column(nullable = false)
    private int stock;
    @Column(nullable = false)
    private int stockMinimo;
    @Column(precision = 8, scale = 2)
    private BigDecimal precio = BigDecimal.ZERO;

    private String unidad = "unidad";
    @Column(nullable = false)
    private LocalDateTime actualizado = LocalDateTime.now();

    private String actualizadoPor = "";
    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;
    @OneToOne(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    private DetalleProducto detalle;
    @ManyToMany
    @JoinTable(name = "producto_proveedor", joinColumns = @JoinColumn(name = "producto_id"), inverseJoinColumns = @JoinColumn(name = "proveedor_id"))

    private Set<Proveedor> proveedores = new HashSet<>();
    @OneToMany(mappedBy = "producto")
    private List<MovimientoInventario> movimientos = new ArrayList<>();

    protected Producto() {
    }

    public Producto(String n, int s, int m, BigDecimal p, Categoria c, String by) {
        nombre = n;
        stock = s;
        stockMinimo = m;
        precio = p;
        categoria = c;
        actualizadoPor = by;
    }

    public void actualizar(String n, int s, int m, BigDecimal p, Categoria c, String by) {
        nombre = n;
        stock = s;
        stockMinimo = m;
        precio = p;
        categoria = c;
        actualizado = LocalDateTime.now();
        actualizadoPor = by;
    }

    public void guardarDetalle(String descripcion) {
        if (detalle == null) {
            detalle = new DetalleProducto(this);
        }
        detalle.setDescripcion(descripcion);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getStock() {
        return stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public String getUnidad() {
        return unidad;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public LocalDateTime getActualizado() {
        return actualizado;
    }

    public String getActualizadoPor() {
        return actualizadoPor;
    }

    public DetalleProducto getDetalle() {
        return detalle;
    }
}
