package co.com.pedidos.consumer.mapper;

import co.com.pedidos.consumer.dto.ProductoResponseDto;
import co.com.pedidos.model.producto.ProductoInfo;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductoClientMapper {

    ProductoInfo toDomain(ProductoResponseDto dto);
}