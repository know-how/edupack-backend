package com.edupack.commons.transactions;

import lombok.*;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Email;
//import jakarta.validation.constraints.Email;
import java.io.Serializable;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.commons
 * @Date 7/11/2022
 */

@Embeddable
@Data
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class BasicCustomerDetails implements ICustomer, Serializable {

    @Email(message = "A valid email address should be provided")
    private String email;

    private String phoneNumber;

    private String name;

}
