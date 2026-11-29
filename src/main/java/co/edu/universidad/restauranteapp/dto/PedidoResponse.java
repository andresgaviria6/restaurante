package co.edu.universidad.restauranteapp.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long number,
        String referenciaLocal,
        String customer,
        Long customerId,
        boolean registeredCustomer,
        String service,
        String accountState,
        String orderStatus,
        BigDecimal total,
        BigDecimal paid,
        BigDecimal balance,
        LocalDateTime createdAt,
        LocalDateTime lastProductAt,
        LocalDateTime closedAt,
        boolean stockConsumed,
        LocalDateTime stockConsumedAt,
        List<Linea> lines,
        List<Pago> payments,
        String status
) {
    public record Linea(Long productId, String name, String category, Integer quantity,
                        Integer paidQty, BigDecimal price, String note) { }
    public record Pago(BigDecimal amount, String method, LocalDateTime date) { }
}
