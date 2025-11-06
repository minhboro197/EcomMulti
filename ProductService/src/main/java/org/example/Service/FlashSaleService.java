package org.example.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.FlashSale;
import org.example.ProductVariant;
import org.example.Repository.FlashSaleRepository;
import org.example.Repository.ProductVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import product.ListReduceStockRequestGrpc;
import product.ReduceStockRequestGrpc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlashSaleService {
    private final ProductVariantRepository productVariantRepository;
    private final FlashSaleRepository flashSaleRepository;

    public FlashSale getLatestFlashSaleCampaign(){
        return flashSaleRepository.findTopByOrderByCreatedAtDesc().orElseThrow(()-> new EntityNotFoundException("No Flash Sale"));
    }

    public void createFlashSaleCampaign(Map<Integer, Integer> flashSaleProductQuantities){
        FlashSale flashSale = new FlashSale();
        List<Integer> ids = flashSaleProductQuantities.keySet().stream().toList();
        List<ProductVariant> flashSaleProducts = productVariantRepository.findAllByIdIn(ids);
        for(ProductVariant fsp: flashSaleProducts){
            fsp.setFlashSaleActive(true);
            LocalDateTime start =  LocalDateTime.now();
            fsp.setStartTime(start);
            fsp.setEndTime(start.plusHours(1));
            fsp.setFlashPrice(fsp.getPrice().multiply(BigDecimal.valueOf(0.8))); // 80 percent off
            fsp.setFlashSaleQuantity((int) (fsp.getStockQuantity() * 0.1));
        }
        flashSale.setFlashSaleProducts(flashSaleProducts);
        flashSaleRepository.save(flashSale);
    }

    @Transactional
    public void reduceFlashSaleStock(ListReduceStockRequestGrpc listReduceStockRequestGrpc) {
        List<Integer> sortedIds =  listReduceStockRequestGrpc.getItemsList()
                .stream()
                .map(item -> Integer.valueOf(item.getProductVariantId()))
                .sorted()
                .toList();
        List<ProductVariant> flashSaleProducts = productVariantRepository.findAllByIdForUpdate(sortedIds);

        List<ReduceStockRequestGrpc> reduceStockRequestGrpcs = listReduceStockRequestGrpc.getItemsList();

        Map<Integer, ReduceStockRequestGrpc> reduceStockMap = reduceStockRequestGrpcs.stream()
                .collect(Collectors.toMap(item -> Integer.valueOf(item.getProductVariantId()), item -> item));

        for(ProductVariant fsp: flashSaleProducts){
            int reduceStock = reduceStockMap.get(fsp.getId()).getAmount();
            if(fsp.getStockQuantity() < reduceStock){
                throw new RuntimeException("Not enough stock for a flash sale product");
            }
            fsp.setStockQuantity(fsp.getStockQuantity() - reduceStock);
            fsp.setReservedStock(fsp.getReservedStock() + reduceStock);
        }
        productVariantRepository.saveAll(flashSaleProducts);
    }


}
