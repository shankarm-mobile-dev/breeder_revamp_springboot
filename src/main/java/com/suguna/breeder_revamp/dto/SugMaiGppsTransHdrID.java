package com.suguna.breeder_revamp.dto;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class SugMaiGppsTransHdrID implements Serializable {
    private static final long serialVersionUID = 1L;

    long TXN_HEADER_ID;
    String TRANS_TYPE;
}
