package com.pet.lifespan.service;

import java.util.Map;

public interface FinanceService {

    Map<String, Object> getOverview();

    Map<String, Object> getMonthlyTrend();

    Map<String, Object> getCategoryRevenue();
}