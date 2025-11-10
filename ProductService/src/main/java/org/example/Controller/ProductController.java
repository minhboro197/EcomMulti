package org.example.Controller;

import lombok.AllArgsConstructor;
import org.example.DTO.*;
import org.example.FlashSale;
import org.example.Products;
import org.example.Service.FlashSaleService;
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
    private FlashSaleService flashSaleService;
    private ProductMapper productMapper;

    @PostMapping
    public ResponseEntity<Products> createProduct(@RequestBody ProductRequestDTO productRequestDTO){
        Products product = productService.createProduct(productRequestDTO);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/details")
    public ResponseEntity<ProductResponseDTO> getAProduct(@RequestParam Integer productId){
        return ResponseEntity.ok(productService.findById(productId));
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
    public ResponseEntity<PageResponse<ProductListResponseDTO>> searchProduct(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            Pageable pageable
    ){

        PageResponse<ProductListResponseDTO> dtoPage = productService.searchProducts(name, category, brand, minPrice, maxPrice, pageable);

        return ResponseEntity.ok(dtoPage);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(@PathVariable int id, @RequestBody ProductRequestDTO updateData){
        Products products = productService.updateProduct(id,updateData);
        return ResponseEntity.ok(productMapper.toProductResponseDTO(products));
    }
    @GetMapping("/flash")
    public ResponseEntity<FlashSale> createFlashSale(){
        FlashSale flashSale = flashSaleService.getLatestFlashSaleCampaign();
        return ResponseEntity.ok(flashSale);
    }
    @PostMapping("/flash")
    public ResponseEntity<FlashSale> createFlashSale(@RequestBody List<FlashSaleProductRequestDto> flashSaleProductRequestDtoList){
        FlashSale flashSale = flashSaleService.createFlashSaleCampaign(flashSaleProductRequestDtoList);
        return ResponseEntity.ok(flashSale);
    }

}
