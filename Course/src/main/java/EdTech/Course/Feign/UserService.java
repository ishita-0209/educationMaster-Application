package EdTech.Course.Feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import EdTech.Course.dto.UserDTO;


@FeignClient(
        name = "user-service",
        configuration = Config.class
)
public interface UserService {
	@GetMapping("/user/{id}")
	UserDTO getUserById(@PathVariable("id") Long id);
}
