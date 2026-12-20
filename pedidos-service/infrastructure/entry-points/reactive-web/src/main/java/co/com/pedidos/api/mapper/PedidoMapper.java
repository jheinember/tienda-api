package co.com.pedidos.api.mapper;

import co.com.pedidos.api.dto.ItemPedidoRequest;
import co.com.pedidos.api.dto.PedidoItemResponse;
import co.com.pedidos.api.dto.PedidoResponse;
import co.com.pedidos.model.pedido.ItemPedidoSolicitud;
import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.model.pedido.PedidoItem;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PedidoMapper {

    ItemPedidoSolicitud toSolicitud(ItemPedidoRequest request);

    List<ItemPedidoSolicitud> toSolicitudes(List<ItemPedidoRequest> items);

    PedidoItemResponse toItemResponse(PedidoItem item);

    PedidoResponse toResponse(Pedido pedido);
}