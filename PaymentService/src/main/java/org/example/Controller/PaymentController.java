package org.example.Controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import order.GetPaymentCompleteResponseGrpc;
import order.GetPaymentRefResponseGrpc;
import org.example.Config.PaymentConfig;
import org.example.Dto.OrderPaymentCompleteRequest;
import org.example.Dto.OrderPaymentRefRequest;
import org.example.Grpc.OrderClientService;
import org.example.Kafka.PaymentConsumer;
import org.example.Kafka.PaymentProducer;
import org.example.Service.PaymentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;
    private final OrderClientService orderClientService;

    @PostMapping("/testOrderPaymentRef")
    public String setOrderPaymentRef(@RequestBody OrderPaymentRefRequest orderPaymentRef){
        return orderClientService.setOrderPaymentRef(orderPaymentRef.getOrderId(), orderPaymentRef.getPaymentRef()).toString();
    }

    @PostMapping("/testOrderPaymentComplete")
    public String setOrderPaymentComplete(@RequestBody OrderPaymentCompleteRequest orderPaymentComplete){
        return orderClientService.setOrderTransactionNo(orderPaymentComplete.getPaymentRef(), orderPaymentComplete.getTransactionNo()).toString();
    }



    @GetMapping("/testkafka")
    public void sendOrder(){
        paymentService.sendPaymentCreated("payment create sent from payment service");
    }

    @GetMapping("/payment_complete")
    public ResponseEntity<String> paymentComplete(@RequestParam Map<String, String> allParams) {
        // allParams contains every query param
        System.out.println("VNPay return params: " + allParams);

        // Example: access individual values
        String amount = allParams.get("vnp_Amount");
        String responseCode = allParams.get("vnp_ResponseCode");
        String transactionNo = allParams.get("vnp_TransactionNo");
        String referenceCode = allParams.get("vnp_TxnRef");
        GetPaymentCompleteResponseGrpc getPaymentCompleteResponseGrpc = orderClientService.setOrderTransactionNo(referenceCode,transactionNo);
        if(getPaymentCompleteResponseGrpc.getResult().equals("succeed")){
            return new ResponseEntity<>(
                    "Payment processed: amount=" + amount + ", code=" + responseCode + ", trans=" + transactionNo + ", vnp_TxnRef=" + responseCode,
                    HttpStatus.ACCEPTED
            );
        }else{
            return new ResponseEntity<>(
                    "Payment paid but error occurred",
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    @PostMapping("create_payment")
    public ResponseEntity<String> createPayment(HttpServletRequest req, @RequestBody OrderPaymentRefRequest orderPaymentRef){

        String vnp_Version = "2.1.0";
        String vnp_Command = "pay";
        String orderType = "other";
        //long amount = Integer.parseInt(req.getParameter("amount"))*100;
        long amount = 100000*100;
        //String bankCode = req.getParameter("bankCode");

        String vnp_TxnRef = PaymentConfig.getRandomNumber(8);
        String vnp_IpAddr = PaymentConfig.getIpAddress(req);

        String vnp_TmnCode = PaymentConfig.vnp_TmnCode;

        Map<String, String> vnp_Params = new HashMap<>();
        vnp_Params.put("vnp_Version", vnp_Version);
        vnp_Params.put("vnp_Command", vnp_Command);
        vnp_Params.put("vnp_TmnCode", vnp_TmnCode);
        vnp_Params.put("vnp_Amount", String.valueOf(amount));
        vnp_Params.put("vnp_CurrCode", "VND");

        //if (bankCode != null && !bankCode.isEmpty()) {
        //    vnp_Params.put("vnp_BankCode", bankCode);
        //}

        vnp_Params.put("vnp_TxnRef", vnp_TxnRef);
        vnp_Params.put("vnp_OrderInfo", "Thanh toan don hang:" + vnp_TxnRef);
        vnp_Params.put("vnp_OrderType", orderType);

        //String locate = req.getParameter("language");
        //if (locate != null && !locate.isEmpty()) {
        //    vnp_Params.put("vnp_Locale", locate);
       // } else {
        vnp_Params.put("vnp_Locale", "vn");
        //}
        vnp_Params.put("vnp_ReturnUrl", PaymentConfig.vnp_ReturnUrl);
        vnp_Params.put("vnp_IpAddr", vnp_IpAddr);

        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        String vnp_CreateDate = formatter.format(cld.getTime());
        vnp_Params.put("vnp_CreateDate", vnp_CreateDate);

        cld.add(Calendar.MINUTE, 15);
        String vnp_ExpireDate = formatter.format(cld.getTime());
        vnp_Params.put("vnp_ExpireDate", vnp_ExpireDate);

        List fieldNames = new ArrayList(vnp_Params.keySet());
        Collections.sort(fieldNames);
        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();
        Iterator itr = fieldNames.iterator();
        while (itr.hasNext()) {
            String fieldName = (String) itr.next();
            String fieldValue = (String) vnp_Params.get(fieldName);
            if ((fieldValue != null) && (fieldValue.length() > 0)) {
                //Build hash data
                hashData.append(fieldName);
                hashData.append('=');
                try {
                    hashData.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()));
                } catch (UnsupportedEncodingException e) {
                    throw new RuntimeException(e);
                }
                //Build query
                try {
                    query.append(URLEncoder.encode(fieldName, StandardCharsets.US_ASCII.toString()));
                } catch (UnsupportedEncodingException e) {
                    throw new RuntimeException(e);
                }
                query.append('=');
                try {
                    query.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()));
                } catch (UnsupportedEncodingException e) {
                    throw new RuntimeException(e);
                }
                if (itr.hasNext()) {
                    query.append('&');
                    hashData.append('&');
                }
            }
        }
        String queryUrl = query.toString();
        String vnp_SecureHash = PaymentConfig.hmacSHA512(PaymentConfig.secretKey, hashData.toString());
        queryUrl += "&vnp_SecureHash=" + vnp_SecureHash;
        String paymentUrl = PaymentConfig.vnp_PayUrl + "?" + queryUrl;
        GetPaymentRefResponseGrpc getPaymentRefResponseGrpc = orderClientService.setOrderPaymentRef(orderPaymentRef.getOrderId(), vnp_TxnRef);
        if(getPaymentRefResponseGrpc.getResult().equals("succeed")){
            //HttpHeaders headers = new HttpHeaders();
            //headers.setLocation(URI.create(paymentUrl));
            return new ResponseEntity<>(paymentUrl, HttpStatus.FOUND);
        }else{
            return new ResponseEntity<>(
                    "Error: Could not save payment reference to the order. Please try again later.",
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }
}
