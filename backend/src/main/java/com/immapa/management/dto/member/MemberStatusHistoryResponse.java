package com.immapa.management.dto.member;

import com.immapa.management.enums.MemberStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberStatusHistoryResponse {

    private Long id;
    private Long memberId;
    private String memberName;
    private MemberStatus previousStatus;
    private MemberStatus newStatus;
    private String reason;
    private Long changedByUserId;
    private String changedByName;
    private LocalDateTime changedAt;
}
