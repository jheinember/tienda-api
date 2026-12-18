package co.com.tienda.api.producto.mapper;

import co.com.tienda.api.producto.dto.ProductoResponse;
import co.com.tienda.model.producto.Producto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductoMapper {

    ProductoResponse toResponse(Producto producto);
}