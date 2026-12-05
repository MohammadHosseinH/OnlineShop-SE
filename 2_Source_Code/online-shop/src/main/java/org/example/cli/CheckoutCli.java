package org.example.cli;

import java.util.Optional;

import org.example.model.Address;
import org.example.model.Order;
import org.example.service.AddressService;
import org.example.service.CheckoutService;
import org.example.service.dto.CheckoutSummary;

/**
 * Terminal screens for checkout. Paying is delegated to {@link PaymentCli}.
 */
public class CheckoutCli {

    private final ConsoleIO io;
    private final CheckoutService checkoutService;
    private final AddressService addressService;
    private final PaymentCli paymentCli;
    private final OrderFormatter orderFormatter;
    private final UserFormatter userFormatter;
    private final SessionContext sessionContext;

    public CheckoutCli(ConsoleIO io, CheckoutService checkoutService, AddressService addressService,
                       PaymentCli paymentCli, OrderFormatter orderFormatter, UserFormatter userFormatter,
                       SessionContext sessionContext) {
        this.io = io;
        this.checkoutService = checkoutService;
        this.addressService = addressService;
        this.paymentCli = paymentCli;
        this.orderFormatter = orderFormatter;
        this.userFormatter = userFormatter;
        this.sessionContext = sessionContext;
    }

    public void startCheckout() {
        io.printHeader("Checkout");
        String customerId = sessionContext.getCurrentUserId();
        Optional<String> addressId = chooseShippingAddress();
        if (addressId.isEmpty()) {
            return;
        }
        CheckoutSummary summary = checkoutService.previewCheckout(customerId, addressId.get());
        io.printLine(orderFormatter.formatCheckoutSummary(summary));
        if (!io.readYesNo("Place this order?")) {
            io.printLine("Order cancelled. Your cart is unchanged.");
            return;
        }
        Order order = checkoutService.placeOrder(customerId, addressId.get());
        io.printSuccess(orderFormatter.formatOrderPlaced(order));
        if (io.readYesNo("Pay now?")) {
            paymentCli.payForOrder(order.getId());
        }
    }

    private Optional<String> chooseShippingAddress() {
        Optional<Address> address = io.chooseFrom("Choose a shipping address",
                addressService.getAddresses(sessionContext.getCurrentUserId()), userFormatter::formatAddress);
        if (address.isEmpty()) {
            io.printLine("A shipping address is required (add one under 'My addresses').");
        }
        return address.map(Address::getId);
    }
}
