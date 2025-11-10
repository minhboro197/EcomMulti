package org.example.Service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import org.example.DTO.*;
import org.example.ProductImage;
import org.example.ProductVariant;
import org.example.Products;
import org.example.Repository.ProductImageRepository;
import org.example.Repository.ProductRepository;
import org.example.Repository.ProductVariantRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import product.ListReduceStockRequestGrpc;
import product.ReduceStockRequestGrpc;
import product.ReduceStockResponseGrpc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final FlashSaleService flashSaleService;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductMapper productMapper;

    @CacheEvict(value = {"product", "productSearch"}, allEntries = true)
    public Products createProduct(ProductRequestDTO productRequestDTO){
        Products product = productMapper.toProductEntity(productRequestDTO);
        return productRepository.save(product);
    }

    public List<Products> findAll(){
        return productRepository.findAll();
    }

    @Cacheable(value = "product", key = "#productId")
    public ProductResponseDTO findById(Integer productId){
        Products product = productRepository.findById(productId).orElseThrow(()-> new EntityNotFoundException("No product found"));
        return productMapper.toProductResponseDTO(product);
    }

    @Cacheable(value = "productSearch", key = "#category + '_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort.toString()")
    public PageResponse<ProductListResponseDTO> searchProducts(String name, String category, String brand, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable){
        Specification<Products> specs = ProductSpecification.withFilters(name, category, brand, minPrice, maxPrice);
        Page<Products> pageProduct = productRepository.findAll(specs,pageable);
        Page<ProductListResponseDTO> dtoPage = pageProduct.map(ProductMapper::toProductListResponseDTO);

        return new PageResponse<>(dtoPage);
    }

    @CacheEvict(value = "product", key = "#id")
    public void deleteProduct(Integer productId) {
        Products product = productRepository.findById(productId).orElseThrow(()-> new EntityNotFoundException("No product found"));
        productRepository.delete(product);
    }

    @Transactional
    public void reduceStock(ListReduceStockRequestGrpc listReduceStockRequestGrpc){
        List<Integer> ids =  listReduceStockRequestGrpc.getItemsList()
                .stream()
                .map(item -> Integer.valueOf(item.getProductVariantId()))
                .toList();

        List<ReduceStockRequestGrpc> reduceStockRequestGrpcs = listReduceStockRequestGrpc.getItemsList();

        List<ProductVariant> productVariants = productVariantRepository.findAllByIdIn(ids);

        Map<Integer, ReduceStockRequestGrpc> reduceStockMap = reduceStockRequestGrpcs.stream()
                .collect(Collectors.toMap(item -> Integer.valueOf(item.getProductVariantId()), item -> item));

        for(int i = 0; i < productVariants.size(); i++){
            ReduceStockRequestGrpc reduceStockRequestGrpc = reduceStockMap.get(productVariants.get(i).getId());
            if(reduceStockRequestGrpc != null){
                if(productVariants.get(i).getStockQuantity() < reduceStockRequestGrpc.getAmount()){
                    throw new IllegalArgumentException("Not enough stock");
                }
                productVariants.get(i).setStockQuantity(productVariants.get(i).getStockQuantity() - reduceStockRequestGrpc.getAmount());
                productVariants.get(i).setReservedStock(productVariants.get(i).getReservedStock() + reduceStockRequestGrpc.getAmount());
            }
        }
        productVariantRepository.saveAll(productVariants);
    }

    @Transactional
    public void safeReduceStock(ListReduceStockRequestGrpc listReduceStockRequestGrpc){
        List<Integer> ids =  listReduceStockRequestGrpc.getItemsList()
                .stream()
                .map(item -> Integer.valueOf(item.getProductVariantId()))
                .sorted()
                .toList();

        List<ProductVariant> flashSaleProductVariant = productVariantRepository.findAllActiveFlashSaleByIdForUpdate(ids);
        ListReduceStockRequestGrpc filteredReduceStockRequestGrpc = listReduceStockRequestGrpc;

        if (!flashSaleProductVariant.isEmpty()){
            // Get flashSale products from grpc list
            Set<Integer> flashSaleIds = flashSaleProductVariant.stream()
                    .map(ProductVariant::getId)
                    .collect(Collectors.toSet());
            List<ReduceStockRequestGrpc> flashSaleItems = listReduceStockRequestGrpc.getItemsList()
                    .stream()
                    .filter(item -> flashSaleIds.contains(Integer.valueOf(item.getProductVariantId())))
                    .toList();
            ListReduceStockRequestGrpc listFlashSlashGrpc = ListReduceStockRequestGrpc.newBuilder().addAllItems(flashSaleItems).build();
            flashSaleService.reduceFlashSaleStock(listFlashSlashGrpc,flashSaleProductVariant);

            // Get normal products from grpc list
            List<ReduceStockRequestGrpc> normalItems = listReduceStockRequestGrpc.getItemsList()
                    .stream()
                    .filter(item -> !flashSaleIds.contains(Integer.valueOf(item.getProductVariantId())))
                    .toList();

            filteredReduceStockRequestGrpc = ListReduceStockRequestGrpc.newBuilder()
                    .addAllItems(normalItems)
                    .build();
        }

        int retries = 3;
        while (retries-- > 0) {
            System.out.println(retries);
            try {
                reduceStock(filteredReduceStockRequestGrpc);
                return;
            } catch (OptimisticLockException e) {
                if (retries == 0) throw e;
                System.out.println("Retrying due to concurrent update...");
            }
        }
    }

    @Transactional
    @CacheEvict(value = "product", key = "#id")
    public Products updateProduct(int id,ProductRequestDTO productRequestDTO){
        Products existingProduct = productRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("No product found"));
        //System.out.println(existingProduct.getProductVariants().get(0).getName());

        existingProduct.setName(productRequestDTO.getName());
        existingProduct.setDescription(productRequestDTO.getDescription());
        existingProduct.setPrice(productRequestDTO.getPrice());
        existingProduct.setStockQuantity(productRequestDTO.getStockQuantity());
        existingProduct.setProductBrand(productRequestDTO.getProductBrand());
        existingProduct.setProductCategory(productRequestDTO.getProductCategory());

        for (ProductVariantRequestDTO variantRequest: productRequestDTO.getVariants()){
            if(variantRequest.getId() == null){
                existingProduct.addProductVariant(productMapper.toVariantEntity(variantRequest));
            }else{
                ProductVariant existingVariant = productVariantRepository.findById(variantRequest.getId()).orElseThrow(() -> new EntityNotFoundException("No product variant found"));
                existingVariant.setName(variantRequest.getName());
                existingVariant.setDescription(variantRequest.getDescription());
                existingVariant.setPrice(variantRequest.getPrice());
                existingVariant.setStockQuantity(variantRequest.getStockQuantity());
                for(ProductImageRequestDTO imageRequestDTO: variantRequest.getVariantImages()){
                    if(imageRequestDTO.getId() == null){
                        existingVariant.addProductImage(productMapper.toImageEntity(imageRequestDTO));
                    }else{
                        ProductImage existingImage = productImageRepository.findById(imageRequestDTO.getId()).orElseThrow(() -> new EntityNotFoundException("No product image found"));
                        existingImage.setIsPrimary(imageRequestDTO.getIsPrimary());
                        existingImage.setImageUrl(imageRequestDTO.getImageUrl());
                    }
                }
            }
        }
        return productRepository.save(existingProduct);
    }
}
