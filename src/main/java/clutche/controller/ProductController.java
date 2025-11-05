package clutche.controller;

import clutche.model.Product;
import clutche.repository.ProductRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepo;

    public ProductController(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }

    // 🛍️ Show all or filtered products
    @GetMapping
    public String listProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            Model model) {

        // ✅ Fix: If "All Brands" is selected, brand is "", convert it to null
        if (brand != null && brand.isBlank()) {
            brand = null;
        }

        List<Product> products;

        // Filter only when at least one non-empty condition exists
        if ((keyword != null && !keyword.isEmpty()) || brand != null || minPrice != null || maxPrice != null) {
            products = productRepo.searchProducts(keyword, brand, minPrice, maxPrice);
        } else {
            products = productRepo.findAll();
        }

        // ✅ Populate dropdown list of brands
        List<String> brands = productRepo.findAllBrands();

        model.addAttribute("products", products);
        model.addAttribute("brands", brands);
        model.addAttribute("selectedBrand", brand);
        model.addAttribute("keyword", keyword);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);

        return "product-list";
    }

    // 📦 Show product details
    @GetMapping("/{id}")
    public String productDetails(@PathVariable Long id, Model model) {
        Optional<Product> productOpt = productRepo.findById(id);
        if (productOpt.isPresent()) {
            model.addAttribute("product", productOpt.get());
            return "product-details";
        } else {
            return "redirect:/products";
        }
    }

    // (Optional for admin)
    @GetMapping("/add")
    public String addProductForm(Model model) {
        model.addAttribute("product", new Product());
        return "product-details";
    }

    @PostMapping("/save")
    public String saveProduct(@ModelAttribute Product product) {
        productRepo.save(product);
        return "redirect:/products";
    }
}
