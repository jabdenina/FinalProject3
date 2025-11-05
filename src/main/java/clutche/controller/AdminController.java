package clutche.controller;

import clutche.model.Product;
import clutche.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ProductRepository productRepository;

    // ✅ Redirect /admin to the products dashboard (if logged in)
    @GetMapping
    public String adminHome(HttpSession session) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }
        return "redirect:/admin/products";
    }

    // ✅ List all products
    @GetMapping("/products")
    public String listProducts(Model model, HttpSession session) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }
        model.addAttribute("products", productRepository.findAll());
        return "admin-products";
    }

    // ✅ Show add product form
    @GetMapping("/products/add")
    public String showAddForm(Model model, HttpSession session) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }
        model.addAttribute("product", new Product());
        return "admin-product-form";
    }

    // ✅ Save new or updated product
    @PostMapping("/products/save")
    public String saveProduct(@ModelAttribute Product product, HttpSession session) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }
        productRepository.save(product);
        return "redirect:/admin/products";
    }

    // ✅ Show edit form
    @GetMapping("/products/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, HttpSession session) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid product Id: " + id));
        model.addAttribute("product", product);
        return "admin-product-form";
    }

    // ✅ Delete product
    @GetMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id, HttpSession session) {
        if (!isAdminLoggedIn(session)) {
            return "redirect:/login";
        }
        productRepository.deleteById(id);
        return "redirect:/admin/products";
    }

    // 🔒 Utility method to check if an admin is logged in
    private boolean isAdminLoggedIn(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return role != null && role.equals("ADMIN");
    }
}
