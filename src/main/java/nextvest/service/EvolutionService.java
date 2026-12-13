package nextvest.service;

import nextvest.dto.EvolutionPointResponse;
import nextvest.exception.NotFoundException;
import nextvest.model.Order;
import nextvest.model.Position;
import nextvest.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Arma la evolución del portafolio a partir de las órdenes del usuario.
 *
 * El sistema no guarda precios de días anteriores, así que cada día se valúa lo que el usuario
 * tenía en ese momento al precio de su última operación en cada instrumento.
 * El último punto (hoy) usa el precio actual de mercado, igual que el resto de la app.
 */
@Service
public class EvolutionService {

    private static final int MAX_DAYS = 365;

    private final OrderRepository orderRepository;
    private final PortfolioService portfolioService;

    public EvolutionService(OrderRepository orderRepository, PortfolioService portfolioService) {
        this.orderRepository = orderRepository;
        this.portfolioService = portfolioService;
    }

    public List<EvolutionPointResponse> getEvolution(Integer userId) {
        // El repositorio las devuelve de la más nueva a la más vieja; las damos vuelta.
        List<Order> orders = new ArrayList<>(orderRepository.findByUserIdOrderByDateTimeDesc(userId));
        if (orders.isEmpty()) {
            return List.of();
        }
        Collections.reverse(orders);

        Map<Integer, Integer> units = new HashMap<>();      // instrumento -> unidades que tiene
        Map<Integer, Double> lastPrice = new HashMap<>();   // instrumento -> precio de su última operación

        LocalDate today = LocalDate.now();
        LocalDate day = orders.get(0).getDateTime().toLocalDate();
        int next = 0;
        List<EvolutionPointResponse> points = new ArrayList<>();

        while (!day.isAfter(today)) {
            // Aplica todas las órdenes hasta el final de ese día.
            while (next < orders.size() && !orders.get(next).getDateTime().toLocalDate().isAfter(day)) {
                Order o = orders.get(next);
                Integer instrumentId = o.getInstrument().getId();
                int delta = "SELL".equals(o.getType()) ? -o.getUnits() : o.getUnits();
                units.merge(instrumentId, delta, Integer::sum);
                lastPrice.put(instrumentId, o.getUnitPrice());
                next++;
            }
            double value = 0;
            for (Map.Entry<Integer, Integer> e : units.entrySet()) {
                value += e.getValue() * lastPrice.getOrDefault(e.getKey(), 0.0);
            }
            points.add(new EvolutionPointResponse(day.toString(), round(value)));
            day = day.plusDays(1);
        }

        // Hoy se muestra el valor real de la cartera con los precios actuales.
        Double current = currentValue(userId);
        if (current != null && !points.isEmpty()) {
            int last = points.size() - 1;
            points.set(last, new EvolutionPointResponse(points.get(last).date(), round(current)));
        }

        if (points.size() > MAX_DAYS) {
            points = new ArrayList<>(points.subList(points.size() - MAX_DAYS, points.size()));
        }
        return points;
    }

    private Double currentValue(Integer userId) {
        try {
            double total = 0;
            for (Position p : portfolioService.getPositions(userId)) {
                Double price = p.getInstrument().getCurrentPrice();
                if (price != null) {
                    total += p.getUnits() * price;
                }
            }
            return total;
        } catch (NotFoundException e) {
            return null; // todavía no tiene portafolio
        }
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
