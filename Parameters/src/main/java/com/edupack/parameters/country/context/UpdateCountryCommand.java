package com.edupack.parameters.country.context;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateCountryCommand extends CreateCountryCommand {

    private long id;

}
