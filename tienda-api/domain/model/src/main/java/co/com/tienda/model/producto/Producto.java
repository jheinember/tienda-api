package co.com.tienda.model.producto;

import co.com.tienda.model.constants.BusinessErrorMessage;
import co.com.tienda.model.exceptions.producto.InvalidProductoException;
import co.com.tienda.model.exceptions.producto.StockInsuficienteException;
import co.com.tienda.model.producto.descuento.TipoDescuento;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Producto {

    private Long id;
    private String nombre;
    private Categoria categoria;
    private BigDecimal precio;
    private int stock;
    private boolean activo;

    public Producto() {
    }

    public Producto(Long id, String nombre, Categoria categoria, BigDecimal precio, int stock, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
        this.activo = activo;
    }

    public static Producto crear(String nombre, Categoria categoria, BigDecimal precio, int stock) {
        validarProducto(nombre, categoria, precio, stock);
        return new Producto(null, nombre.trim(), categoria, precio, stock, true);
    }

    public static Producto buscarPorId(Long id, String nombre, Categoria categoria, BigDecimal precio, int stock, boolean activo) {
        return new Producto(id, nombre, categoria, precio, stock, activo);
    }

    protected static void validarProducto(String nombre, Categoria categoria, BigDecimal precio, int stock) {
        validarDatos(nombre, categoria, precio);
        if (stock < 0) {
            throw new InvalidProductoException(BusinessErrorMessage.STOCK_INVALIDO);
        }
    }

    private static void validarDatos(String nombre, Categoria categoria, BigDecimal precio) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new InvalidProductoException(BusinessErrorMessage.NOMBRE_PRODUCTO_INVALIDO);
        }
        if (categoria == null) {
            throw new InvalidProductoException(BusinessErrorMessage.CATEGORIA_INVALIDA);
        }
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductoException(BusinessErrorMessage.PRECIO_INVALIDO);
        }
    }

    public Producto actualizarDatos(String nombre, Categoria categoria, BigDecimal precio) {
        validarDatos(nombre, categoria, precio);
        this.nombre = nombre.trim();
        this.categoria = categoria;
        this.precio = precio;
        return this;
    }

    public void descontarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new InvalidProductoException(BusinessErrorMessage.CANTIDAD_INVALIDA);
        }
        if (this.stock < cantidad) {
            throw new StockInsuficienteException(BusinessErrorMessage.STOCK_INSUFICIENTE);
        }
        this.stock -= cantidad;
    }

    public void reponerStock(int cantidad) {
        if (cantidad <= 0) {
            throw new InvalidProductoException(BusinessErrorMessage.CANTIDAD_INVALIDA);
        }
        this.stock += cantidad;
    }

    public void desactivar() {
        this.activo = false;
    }

    public BigDecimal calcularPrecioFinal(TipoDescuento tipoDescuento) {
        TipoDescuento estrategia = (tipoDescuento != null) ? tipoDescuento : TipoDescuento.NINGUNO;
        return estrategia.aplicar(this.precio).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularCostoEnvio() {
        return BigDecimal.ZERO;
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

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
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