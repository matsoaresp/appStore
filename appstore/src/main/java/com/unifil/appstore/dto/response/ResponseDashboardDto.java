package com.unifil.appstore.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseDashboardDto {

    private long totalProfessores;
    private long totalAlunos;
    private long totalAlunosAtivos;
    private long totalProjetosAtivos;
}
