package com.example.bakongservice.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CheckBakongAccountResponse {

    private Integer errorCode;
    private Integer responseCode;
    private String responseMessage;
    private Object data;
}
