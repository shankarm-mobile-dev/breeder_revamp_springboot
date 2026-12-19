package com.suguna.breeder_revamp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BodyWtReportRequest {
    @JsonProperty("branchid")
    private String branchid;

    @JsonProperty("location")
    private String location;

    @JsonProperty("age")
    private String age;

    @JsonProperty("filter_by")
    private String filterBy;

    @JsonProperty("m_std")
    private String mStd;

    @JsonProperty("f_std")
    private String fStd;
}
