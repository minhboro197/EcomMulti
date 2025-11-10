package org.example.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.DTO.FlashSaleProductRequestDto;
import org.example.FlashSale;
import org.example.ProductVariant;
import org.example.Repository.FlashSaleRepository;
import org.example.Repository.ProductVariantRepository;
import org.springframework.scheduling.annotation.Scheduled;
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
        return flashSaleRepository.findTopByOrderByCreateAtDesc().orElseThrow(()-> new EntityNotFoundException("No Flash Sale"));
    }

    public FlashSale createFlashSaleCampaign(List<FlashSaleProductRequestDto> flashSaleProductRequestDtoList){
        FlashSale flashSale = new FlashSale();
        List<Integer> ids = flashSaleProductRequestDtoList.stream().map(FlashSaleProductRequestDto::getId).toList();
        List<ProductVariant> flashSaleProducts = productVariantRepository.findAllByIdIn(ids);
        for(ProductVariant fsp: flashSaleProducts){
            fsp.setFlashSaleActive(true);
            LocalDateTime start =  LocalDateTime.now();
            fsp.setStartTime(start);
            fsp.setEndTime(start.plusHours(1));
            fsp.setFlashPrice(fsp.getPrice().multiply(BigDecimal.valueOf(0.8))); // 80 percent off
            fsp.setFlashSaleQuantity((int) (fsp.getStockQuantity() * 0.1));
            fsp.setFlashSale(flashSale);
        }
        flashSale.setFlashSaleProducts(flashSaleProducts);
        FlashSale savedFlashSale = flashSaleRepository.save(flashSale);
        productVariantRepository.saveAll(flashSaleProducts);
        return savedFlashSale;
    }

    @Transactional
    public void reduceFlashSaleStock(ListReduceStockRequestGrpc listFlashSaleGrpc,List<ProductVariant> flashSaleProductVariant) {
        List<ReduceStockRequestGrpc> flashSaleReduceQuantities = listFlashSaleGrpc.getItemsList();
        Map<Integer, Integer> flashSaleQuantitiesMap = flashSaleReduceQuantities.stream()
                .collect(Collectors.toMap(
                        item -> Integer.valueOf(item.getProductVariantId()),
                        ReduceStockRequestGrpc::getAmount
                ));

        for(ProductVariant fsp: flashSaleProductVariant){
            int reduceStock = flashSaleQuantitiesMap.get(fsp.getId());
            if(fsp.getStockQuantity() < reduceStock){
                throw new RuntimeException("Not enough stock for a flash sale product");
            }
            fsp.setStockQuantity(fsp.getStockQuantity() - reduceStock);
            fsp.setReservedStock(fsp.getReservedStock() + reduceStock);
        }
        productVariantRepository.saveAll(flashSaleProductVariant);
    }

//    @Transactional
//    public void reduceFlashSaleStockBot(Map<Integer, Integer> flashSaleProductReduceQuantities) {
//        List<Integer> sortedIds = flashSaleProductReduceQuantities.keySet().stream().sorted().toList();
//        List<ProductVariant> flashSaleProducts = productVariantRepository.findAllActiveFlashSaleByIdForUpdate(sortedIds);
//
//        for(ProductVariant fsp: flashSaleProducts){
//            int reduceStock = flashSaleProductReduceQuantities.get(fsp.getId());
//            if(fsp.getStockQuantity() < reduceStock){
//                throw new RuntimeException("Not enough stock for a flash sale product");
//            }
//            fsp.setStockQuantity(fsp.getStockQuantity() - reduceStock);
//            fsp.setReservedStock(fsp.getReservedStock() + reduceStock);
//        }
//        productVariantRepository.saveAll(flashSaleProducts);
//    }

    // Run every minute
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void deactivateExpiredFlashSales() {
        int updated = productVariantRepository.deactivateExpiredFlashSales();
        if (updated > 0) {
            System.out.println("Deactivated " + updated + " expired flash sales.");
        }
    }
}
