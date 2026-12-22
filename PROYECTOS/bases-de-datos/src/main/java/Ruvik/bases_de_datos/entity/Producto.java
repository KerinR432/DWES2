package Ruvik.bases_de_datos.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import tools.jackson.databind.annotation.JsonSerialize;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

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
    private Instant fechaActualizacion;

    // EL ENUM
    @Enumerated(EnumType.STRING)
    private EstadoStock estado;

    //CONEXIÓN CON TABLAS
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JsonIgnore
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

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public EstadoStock getEstado() {
        return estado;
    }

    public void setEstado(EstadoStock estado) {
        this.estado = estado;
    }

    public Instant getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(Instant fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
