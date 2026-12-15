package com.edupack.parameters.uom.context;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UpdateUnitOfMeasurementCommand extends CreateUnitOfMeasurementCommand {

    private long id;
}
