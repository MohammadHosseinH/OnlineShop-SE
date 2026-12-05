package org.example.cli;

import java.util.Optional;

import org.example.model.Address;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.service.AddressService;
import org.example.service.CheckoutService;
import org.example.service.PaymentService;
import org.example.service.dto.CheckoutSummary;

/**
 * Terminal screens for checkout and payment.
 */
public class CheckoutCli {

    private final ConsoleIO io;
    private final CheckoutService checkoutService;
    private final PaymentService paymentService;
    private final AddressService addressService;
    private final ConsoleFormatter formatter;
    private final SessionContext sessionContext;

    public CheckoutCli(ConsoleIO io, CheckoutService checkoutService, PaymentService paymentService,
                       AddressService addressService, ConsoleFormatter formatter,
                       SessionContext sessionContext) {
        this.io = io;
        this.checkoutService = checkoutService;
        this.paymentService = paymentService;
        this.addressService = addressService;
        this.formatter = formatter;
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
        io.printLine(formatter.formatCheckoutSummary(summary));
        if (!io.readYesNo("Place this order?")) {
            io.printLine("Order cancelled. Your cart is unchanged.");
            return;
        }
        Order order = checkoutService.placeOrder(customerId, addressId.get());
        io.printSuccess("Order #" + formatter.shortId(order.getId()) + " placed. Total: "
                + formatter.formatMoney(order.getTotalAmount()));
        if (io.readYesNo("Pay now?")) {
            payForOrder(order.getId());
        }
    }

    public void payForOrder(String orderId) {
        Payment payment = paymentService.payOrder(sessionContext.getCurrentUserId(), orderId);
        if (payment.isSuccessful()) {
            io.printSuccess("Payment confirmed. Reference: " + payment.getMaskedTransactionId());
        } else {
            io.printError("Payment failed: " + payment.getFailureReason()
                    + ". You can try again from 'Order details / pay'.");
        }
    }

    private Optional<String> chooseShippingAddress() {
        Optional<Address> address = io.chooseFrom("Choose a shipping address",
                addressService.getAddresses(sessionContext.getCurrentUserId()), formatter::formatAddress);
        if (address.isEmpty()) {
            io.printLine("A shipping address is required (add one under 'My addresses').");
        }
        return address.map(Address::getId);
    }
}
