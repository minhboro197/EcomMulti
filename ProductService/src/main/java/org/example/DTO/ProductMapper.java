package org.example.DTO;

import org.example.ProductImage;
import org.example.ProductVariant;
import org.example.Products;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProductMapper {

    public static ProductListResponseDTO toProductListResponseDTO(Products products){
        ProductListResponseDTO productListResponseDTO = new ProductListResponseDTO();
        ProductVariantResponseDTO productVariantResponseDTO = new ProductVariantResponseDTO();
        ProductImageResponseDTO productImageResponseDTO = new ProductImageResponseDTO();
        if(products.getProductVariants() != null && !products.getProductVariants().isEmpty()){
            ProductVariant firstVariant = products.getProductVariants().get(0);
            ProductImage firstImage = firstVariant.getProductImageList().get(0);

            productImageResponseDTO = ProductImageResponseDTO.builder()
                    .isPrimary(firstImage.getIsPrimary())
                    .imageUrl(firstImage.getImageUrl())
                    .build();

            productVariantResponseDTO = ProductVariantResponseDTO.builder()
                    .name(firstVariant.getName())
                    .price(firstVariant.getPrice())
                    .description(firstVariant.getDescription())
                    .stockQuantity(firstVariant.getStockQuantity())
                    //.variantImages(productImageResponseDTO)
                    .variantImage(productImageResponseDTO)
                    .build();
        }
        return ProductListResponseDTO.builder()
                .id(products.getId())
                .name(products.getName())
                .description(products.getDescription())
                .price(products.getPrice())
                .stockQuantity(products.getStockQuantity())
                .productCategory(products.getProductCategory())
                .productBrand(products.getProductBrand())
                .variant(productVariantResponseDTO)
                .build();

    }

    public Products updateProductEntity(Products product,ProductRequestDTO productRequestDTO) {
        if (productRequestDTO == null) {
            return null;
        }
        product.setName(productRequestDTO.getName());
        product.setDescription(productRequestDTO.getDescription());
        product.setPrice(productRequestDTO.getPrice());
        product.setStockQuantity(productRequestDTO.getStockQuantity());
        product.setProductCategory(productRequestDTO.getProductCategory());
        product.setProductBrand(productRequestDTO.getProductBrand());

        if (productRequestDTO.getVariants() != null){
            List<ProductVariant> variants = productRequestDTO.getVariants().stream()
                    .map(this::toVariantEntity)
                    .collect(Collectors.toList());
            variants.forEach(v -> v.setProductVariant(product)); // set the parent
            product.setProductVariants(variants);
        }
        return product;
    }

    public Products toProductEntity(ProductRequestDTO productRequestDTO) {
        if (productRequestDTO == null) {
            return null;
        }
        Products product = new Products();
        product.setName(productRequestDTO.getName());
        product.setDescription(productRequestDTO.getDescription());
        product.setPrice(productRequestDTO.getPrice());
        product.setStockQuantity(productRequestDTO.getStockQuantity());
        product.setProductCategory(productRequestDTO.getProductCategory());
        product.setProductBrand(productRequestDTO.getProductBrand());

        if (productRequestDTO.getVariants() != null){
            List<ProductVariant> variants = productRequestDTO.getVariants().stream()
                    .map(this::toVariantEntity)
                    .collect(Collectors.toList());
            variants.forEach(v -> v.setProductVariant(product)); // set the parent
            product.setProductVariants(variants);
        }
        return product;
    }

    public ProductResponseDTO toProductResponseDTO(Products product) {
        if (product == null) {
            return null;
        }

        ProductResponseDTO productResponseDTO = new ProductResponseDTO();
        productResponseDTO.setId(product.getId());
        productResponseDTO.setName(product.getName());
        productResponseDTO.setDescription(product.getDescription());
        productResponseDTO.setPrice(product.getPrice());
        productResponseDTO.setStockQuantity(product.getStockQuantity());
        productResponseDTO.setProductCategory(product.getProductCategory());
        productResponseDTO.setProductBrand(product.getProductBrand());

        if (product.getProductVariants() != null){
            List<ProductVariantResponseDTO> variants = product.getProductVariants().stream()
                    .map(this::toVariantResponseDTO)
                    .collect(Collectors.toList());
            productResponseDTO.setVariants(variants);
        }
        return productResponseDTO;
    }

    public ProductVariant toVariantEntity(ProductVariantRequestDTO variantRequestDTO){
        if(variantRequestDTO == null){
            return null;
        }

        ProductVariant variant = new ProductVariant();
        variant.setName(variantRequestDTO.getName());
        variant.setDescription(variantRequestDTO.getDescription());
        variant.setPrice(variantRequestDTO.getPrice());
        variant.setStockQuantity(variantRequestDTO.getStockQuantity());

        if(variantRequestDTO.getVariantImages() != null){
            List<ProductImage> images = variantRequestDTO.getVariantImages().stream()
                    .map(this::toImageEntity)
                    .collect(Collectors.toList());
            images.forEach(i -> i.setProductVariant(variant)); // set parent
            variant.setProductImageList(images);
        }
        return variant;
    }

    public ProductVariantResponseDTO toVariantResponseDTO(ProductVariant variant){
        if(variant == null){
            return null;
        }

        ProductVariantResponseDTO productVariantResponseDTO = new ProductVariantResponseDTO();
        productVariantResponseDTO.setId(variant.getId());
        productVariantResponseDTO.setName(variant.getName());
        productVariantResponseDTO.setDescription(variant.getDescription());
        productVariantResponseDTO.setPrice(variant.getPrice());
        productVariantResponseDTO.setStockQuantity(variant.getStockQuantity());

        if(variant.getProductImageList() != null){
            List<ProductImageResponseDTO> images = variant.getProductImageList().stream()
                    .map(this::toImageResponseDTO)
                    .collect(Collectors.toList());
            productVariantResponseDTO.setVariantImages(images);
        }
        return productVariantResponseDTO;
    }

    public ProductImage toImageEntity(ProductImageRequestDTO imageRequestDTO){
        if(imageRequestDTO == null){
            return null;
        }

        ProductImage productImage = new ProductImage();
        productImage.setIsPrimary(imageRequestDTO.getIsPrimary());
        productImage.setImageUrl(imageRequestDTO.getImageUrl());

        return productImage;
    }

    public ProductImageResponseDTO toImageResponseDTO(ProductImage productImage){
        if(productImage == null){
            return null;
        }

        ProductImageResponseDTO productImageResponseDTO = new ProductImageResponseDTO();
        productImageResponseDTO.setId(productImage.getId());
        productImageResponseDTO.setIsPrimary(productImage.getIsPrimary());
        productImageResponseDTO.setImageUrl(productImage.getImageUrl());

        return productImageResponseDTO;
    }
}
