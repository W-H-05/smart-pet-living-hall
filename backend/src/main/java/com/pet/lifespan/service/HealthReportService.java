package com.pet.lifespan.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pet.lifespan.dto.HealthReportDTO;
import com.pet.lifespan.dto.HealthReportQueryDTO;
import com.pet.lifespan.vo.HealthReportVO;

public interface HealthReportService {

    Page<HealthReportVO> page(HealthReportQueryDTO query);

    HealthReportVO getById(Long id);

    HealthReportVO create(HealthReportDTO dto);

    HealthReportVO update(Long id, HealthReportDTO dto);

    void delete(Long id);
}