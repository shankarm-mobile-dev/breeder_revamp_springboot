package com.suguna.breeder_revamp.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShedLineTransferRequest {
    @JsonProperty("branchID")
    String branchID;
    @JsonProperty("userCode")
    String userCode;
    @JsonProperty("txnDate")
    String txnDate;
    @JsonProperty("transferReason")
    @JsonAlias({"TRANS_REASON"})
    String transferReason;
    @JsonProperty("fromFarmId")
    String fromFarmId;
    /**
     * When true (bird transfer IN / merge placement), only shed-line stock moves run;
     * GPPS TRANS_HDR OUT and TRANSFER_ALL daily rows are skipped — IN is posted via saveTransOut.
     */
    @JsonProperty("forTransferIn")
    @JsonAlias({"for_transfer_in", "skipGppsTransHdr"})
    boolean forTransferIn;
    @JsonProperty("lines")
    ArrayList<LineMove> lines;

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LineMove {
        @JsonProperty("flockNo")
        @JsonAlias({"flockId", "FLOCK_NO"})
        String flockId;
        @JsonProperty("sex")
        String sex;
        @Setter(AccessLevel.NONE)
        @JsonProperty("qty")
        String qty;
        @JsonProperty("fromShed")
        String fromShed;
        @JsonProperty("fromLine")
        String fromLine;
        @JsonProperty("fromSide")
        String fromSide;
        @JsonProperty("toShed")
        String toShed;
        @JsonProperty("toLine")
        String toLine;
        @JsonProperty("toSide")
        String toSide;
        @JsonProperty("age")
        String age;
        @JsonProperty("batchId")
        String batchId;

        @JsonSetter("qty")
        public void setQty(Object value) {
            if (value == null) {
                this.qty = null;
                return;
            }
            if (value instanceof Number number) {
                double d = number.doubleValue();
                this.qty = (d == Math.rint(d)) ? String.valueOf((long) d) : String.valueOf(d);
                return;
            }
            this.qty = String.valueOf(value).trim();
        }
    }
}