package com.edupack.commons.transactions;

import java.io.Serializable;

public interface ICustomer extends Serializable {

    String getEmail();

    String getPhoneNumber();

}
