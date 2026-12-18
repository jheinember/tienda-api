package co.com.tienda.r2dbc.producto.mapper;

import co.com.tienda.model.producto.Categoria;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.r2dbc.producto.ProductoData;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductoDataMapper {

    ProductoData aData(Producto producto);

    default Producto aDominio(ProductoData data) {
        if (data == null) {
            return null;
        }
        return Producto.buscarPorId(
                data.getId(),
                data.getNombre(),
                data.getCategoria() != null ? Categoria.valueOf(data.getCategoria()) : null,
                data.getPrecio(),
                data.getStock(),
                data.isActivo()
        );
    }
}