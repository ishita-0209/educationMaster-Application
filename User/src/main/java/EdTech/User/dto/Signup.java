package EdTech.User.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import lombok.Data;

@Data
public class Signup {
	@NotNull
    private String name;
	@NotNull
    private String username;
    @Email
    private String email;
    private Long contact;
    private String address;
    private String role;
    @Size(min = 8)
    private String password;
}
