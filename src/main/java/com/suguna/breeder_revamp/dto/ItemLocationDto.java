package com.suguna.breeder_revamp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.suguna.breeder_revamp.utils.Column;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemLocationDto {

    @Column(name = "inventory_location_id", type = BigDecimal.class)
    @JsonProperty("inventoryLocationId")
    private BigDecimal inventoryLocationId;

    @Column(name = "segment1", type = String.class)
    @JsonProperty("segment1")
    private String segment1;
}
