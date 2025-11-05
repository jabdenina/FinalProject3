package clutche.controller;

import clutche.model.CartItem;
import clutche.model.Order;
import clutche.model.OrderItem;
import clutche.model.Product;
import clutche.repository.OrderRepository;
import clutche.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public CheckoutController(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public String showCheckoutPage(Model model, HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            return "redirect:/cart";
        }

        double total = cart.stream().mapToDouble(item -> item.getTotal().doubleValue()).sum();
        model.addAttribute("cart", cart);
        model.addAttribute("total", total);

        return "checkout";
    }

    @PostMapping("/process")
    public String processCheckout(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String address,
            @RequestParam String payment,
            Model model,
            HttpSession session
    ) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            return "redirect:/cart";
        }

        double total = cart.stream().mapToDouble(item -> item.getTotal().doubleValue()).sum();

        // Create order
        Order order = new Order();
        order.setCustomerName(name);
        order.setEmail(email);
        order.setAddress(address);
        order.setPaymentMethod(payment);
        order.setTotal(total);

        // Convert cart items ➜ order items
        for (CartItem c : cart) {
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(c.getProductId());
            item.setName(c.getName());
            item.setImageUrl(c.getImageUrl());
            item.setPrice(c.getPrice().doubleValue());
            item.setQuantity(c.getQuantity());

            order.getItems().add(item);

            // Reduce stock
            productRepository.findById(c.getProductId()).ifPresent(product -> {
                product.setStock(product.getStock() - c.getQuantity());
                productRepository.save(product);
            });
        }

        // Save order + items (cascade handles items)
        orderRepository.save(order);

        // Clear cart
        session.removeAttribute("cart");

        // Pass info to confirmation page
        model.addAttribute("name", name);
        model.addAttribute("email", email);
        model.addAttribute("address", address);
        model.addAttribute("total", total);

        return "order-confirmation";
    }
}
