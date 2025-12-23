package EdTech.Course.Feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import EdTech.Course.dto.Payment;
import EdTech.Course.dto.PaymentRequest;

@FeignClient(name = "payment-service")
public interface PaymentService {

	@PostMapping("/payment")
	Payment createPayment(@RequestBody PaymentRequest paymentRequest);
}
