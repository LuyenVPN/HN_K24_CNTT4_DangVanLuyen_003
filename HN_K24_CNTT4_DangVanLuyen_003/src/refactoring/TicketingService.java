import java.util.List;

public class TicketingService {

    private final SeatPricingStrategyFactory seatPricingFactory;
    private final DiscountStrategyFactory discountStrategyFactory;
    private final TicketBookedEventPublisher eventPublisher;

    public TicketingService(
            SeatPricingStrategyFactory seatPricingFactory,
            DiscountStrategyFactory discountStrategyFactory,
            TicketBookedEventPublisher eventPublisher) {

        this.seatPricingFactory = seatPricingFactory;
        this.discountStrategyFactory = discountStrategyFactory;
        this.eventPublisher = eventPublisher;
    }

    public Ticket bookTicket(User user,
                             ShowTime show,
                             List<Seat> seats,
                             String discountCode) {

        double total = 0;

        for (Seat seat : seats) {

            SeatPricingStrategy strategy =
                    seatPricingFactory.getStrategy(seat.getType());

            total += strategy.calculatePrice(show);
        }

        DiscountStrategy discountStrategy =
                discountStrategyFactory.getStrategy(discountCode);

        total = discountStrategy.applyDiscount(total);

        Ticket ticket = new Ticket(user, show, seats, total);

        eventPublisher.publish(ticket);

        return ticket;
    }

}