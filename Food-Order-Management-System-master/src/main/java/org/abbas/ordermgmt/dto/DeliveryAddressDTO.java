package org.abbas.ordermgmt.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryAddressDTO {
    private String street;
    private String city;
    private String postalCode;
    private Double latitude;
    private Double longitude;
}
