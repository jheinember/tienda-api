package co.com.pedidos.r2dbc.mapper;

import co.com.pedidos.model.pedido.EstadoPedido;
import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.model.pedido.PedidoItem;
import co.com.pedidos.r2dbc.entity.PedidoData;
import co.com.pedidos.r2dbc.entity.PedidoItemData;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PedidoEntityMapper {

    PedidoData toData(Pedido pedido);

    @Mapping(target = "id", source = "item.id")
    @Mapping(target = "pedidoId", source = "pedidoId")
    @Mapping(target = "productoId", source = "item.productoId")
    @Mapping(target = "nombreProducto", source = "item.nombreProducto")
    @Mapping(target = "precioUnitario", source = "item.precioUnitario")
    @Mapping(target = "cantidad", source = "item.cantidad")
    @Mapping(target = "subtotal", source = "item.subtotal")
    PedidoItemData toItemData(PedidoItem item, Long pedidoId);

    List<PedidoItem> toItemDomainList(List<PedidoItemData> itemsData);

    default PedidoItem toItemDomain(PedidoItemData data) {
        if (data == null) {
            return null;
        }
        return PedidoItem.reconstruir(
                data.getId(),
                data.getPedidoId(),
                data.getProductoId(),
                data.getNombreProducto(),
                data.getPrecioUnitario(),
                data.getCantidad(),
                data.getSubtotal()
        );
    }

    default Pedido toDomain(PedidoData data, List<PedidoItemData> itemsData) {
        if (data == null) {
            return null;
        }
        List<PedidoItem> items = itemsData == null ? List.of() : toItemDomainList(itemsData);
        return Pedido.reconstruir(
                data.getId(),
                data.getClienteEmail(),
                EstadoPedido.valueOf(data.getEstado()),
                data.getTotal(),
                items,
                data.getFechaCreacion(),
                data.getFechaActualizacion()
        );
    }
}