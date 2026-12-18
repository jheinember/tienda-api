package co.com.tienda.r2dbc.producto;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

/**
 * Fila de la tabla "productos" para Spring Data R2DBC. NO es la entidad de dominio.
 *
 * 📌 ENTREVISTA - ¿Por qué hay dos clases Producto?
 *    co.com.tienda.model.producto.Producto -> reglas de negocio, Java puro.
 *    ProductoData                           -> cómo se guarda en la BD.
 *
 * 📌 ENTREVISTA - JPA/Hibernate vs R2DBC:
 *    JPA (ORM completo) es BLOQUEANTE: usa JDBC y el hilo espera a la BD.
 *    R2DBC es REACTIVO y más simple: no hay @Entity, ni @OneToMany, ni lazy loading,
 *    ni creación automática de tablas. Las tablas se crean con schema.sql (o Flyway).
 */
@Table("productos")
public class ProductoData {

    @Id
    private Long id;
    private String nombre;
    private String categoria;
    private BigDecimal precio;
    private int stock;
    private boolean activo;

    public ProductoData() {
        // requerido por Spring Data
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

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
