package org.example.Controller;

import lombok.AllArgsConstructor;
import org.example.DTO.ProductListResponseDTO;
import org.example.DTO.ProductMapper;
import org.example.DTO.ProductRequestDTO;
import org.example.DTO.ProductResponseDTO;
import org.example.Products;
import org.example.Service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/product")
@AllArgsConstructor
public class ProductController {

    private ProductService productService;
    private ProductMapper productMapper;

    @PostMapping
    public ResponseEntity<Products> createProduct(@RequestBody ProductRequestDTO productRequestDTO){
        Products product = productService.createProduct(productRequestDTO);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/details")
    @Cacheable()
    public ResponseEntity<ProductResponseDTO> getAProduct(@RequestParam Integer productId){
        return ResponseEntity.ok(productMapper.toProductResponseDTO(productService.findById(productId)));
    }

    @GetMapping
    public ResponseEntity<List<ProductListResponseDTO>> getAllProduct(){
        List<Products> products = productService.findAll();

        List<ProductListResponseDTO> productListResponseDTOs = products.stream()
                .map(ProductMapper::toProductListResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(productListResponseDTOs);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ProductListResponseDTO>> searchProduct(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            Pageable pageable
    ){
        Page<Products> productsPage = productService.searchProducts(name, category, brand, minPrice, maxPrice, pageable);

        Page<ProductListResponseDTO> dtoPage = productsPage.map(ProductMapper::toProductListResponseDTO);

        return ResponseEntity.ok(dtoPage);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(@PathVariable int id, @RequestBody ProductRequestDTO updateData){
        Products products = productService.updateProduct(id,updateData);
        return ResponseEntity.ok(productMapper.toProductResponseDTO(products));
    }
}
