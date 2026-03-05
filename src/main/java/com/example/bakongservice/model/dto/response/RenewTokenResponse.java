package com.example.bakongservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RenewTokenResponse {

    private DataWrapper data;
    private Integer errorCode;
    private Integer responseCode;
    private String responseMessage;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DataWrapper {
        private String token;
    }
}
