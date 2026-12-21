package Ruvik.bases_de_datos.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "producto")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Long id;

    //@Column(name = "nombre", nullable = false)
    private String nombre;
    //@Column(name = "precio", nullable = false)
    private BigDecimal precio;
    //@Column(name = "stock", nullable = false)
    private Integer stock;

    // EL ENUM
    @Enumerated(EnumType.STRING)
    private EstadoStock estado;

    //CONEXIÓN CON TABLAS
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    private Categoria categoria;

    protected Producto() {}

    public Producto(String nombre, BigDecimal precio, Integer stock) {
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}
