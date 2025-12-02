package com.haui.controller.client;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.haui.model.Product;
import com.haui.service.ProductService;
import com.haui.service.ReviewService;

@Controller
public class ProductDetailController {

    @Autowired
    private ProductService productService;

    @Autowired
    private ReviewService reviewService; // thêm service

    @GetMapping("/product/{id}")
    public String getProductDetailPage(Model model, @PathVariable long id) {

        Optional<Product> products = this.productService.fetchProductById(id);
        if (products.isEmpty()) {
            return "redirect:/error";
        }

        model.addAttribute("product", products.get());

        //Lấy danh sách review đã được admin duyệt
        model.addAttribute("comments", reviewService.getApprovedReviews((int) id));
        return "client/product-detail";
    }
}
