package com.example.seveneleventest.controller;

import com.example.seveneleventest.dtos.ProductCreate;
import com.example.seveneleventest.dtos.ProductResponse;
import com.example.seveneleventest.dtos.ProductUpdate;
import com.example.seveneleventest.services.IServices.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String listProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        Page<ProductResponse> productPage = productService.getAllManagedProducts(page, size);
        model.addAttribute("productPage", productPage);
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", productPage.getTotalPages());
        return "admin/products/product-list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("productCreate", new ProductCreate());
        return "admin/products/product-form";
    }

    @PostMapping
    public String createProduct(
            @Valid @ModelAttribute("productCreate") ProductCreate productCreate,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "admin/products/product-form";
        }
        productService.save(productCreate);
        return "redirect:/admin/products";
    }

    @GetMapping("/{productCode}")
    public String viewProductDetail(@PathVariable String productCode, Model model) {
        ProductResponse product = productService.findByProductCode(productCode);
        model.addAttribute("product", product);
        return "admin/products/product-detail";
    }

    @GetMapping("/{productCode}/edit")
    public String showEditForm(@PathVariable String productCode, Model model) {
        ProductResponse product = productService.findByProductCode(productCode);
        ProductUpdate productUpdate = ProductUpdate.builder()
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .imageUrl(product.getImageUrl())
                .build();
        model.addAttribute("productCode", productCode);
        model.addAttribute("productUpdate", productUpdate);
        return "admin/products/product-edit-form";
    }

    @PostMapping("/{productCode}/update")
    public String updateProduct(
            @PathVariable String productCode,
            @Valid @ModelAttribute("productUpdate") ProductUpdate productUpdate,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("productCode", productCode);
            return "admin/products/product-edit-form";
        }

        productService.updateByProductCode(productCode, productUpdate);
        return "redirect:/admin/products";
    }

    @PostMapping("/{productCode}/delete")
    public String deleteProduct (@PathVariable String productCode) {
        productService.deleteByProductCode(productCode);
        return "redirect:/admin/products";
    }
}
