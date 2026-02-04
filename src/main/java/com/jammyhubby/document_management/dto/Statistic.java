package com.jammyhubby.document_management.dto;

import com.jammyhubby.document_management.entity.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Statistic {
    private Long successAttempts;
    private Long notSuccessAttempts;
    private Status finalStatus;
}
