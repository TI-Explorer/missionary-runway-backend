/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.missonary.runway_backend;

/**
 *
 * @author eman
 */

import org.springframework.stereotype.Service;

@Service
public class RunwayService {
    
    
    private final double[][] currencyData = {
        {1.0, 1.0},
        {129.50, 0.95},
        {0.92, 0.99},
        {34.50, 0.97}
    };
    
    public int calculateMonthsRemaining(Missionary missionary){
        if (missionary.getMonthlyCostIndex() == null || missionary.getMonthlyCostIndex() == 0){
            return 999;
        }
        
        int index;
        
        if (missionary.getCurrencyIndex() != null){
            index = missionary.getCurrencyIndex();
        }else{
            index = 0;
        }
        
        double exchangeRate = currencyData[index][0];
        double safteyBuffer = currencyData[index][1];
        
        double effectiveBalance = missionary.getCurrentBalance() * exchangeRate * safteyBuffer;
        double months = effectiveBalance / missionary.getMonthlyCostIndex();
        
        return (int) months;
    }
    
    
    public double calcualteInflationImpact(double startAmount){
        double currentAmount = startAmount;
        int year = 1;
        double inflationRate = 0.03;
        
        while(year<=5){
            for (int month =0; month <12; month++){
                currentAmount += (currentAmount * (inflationRate/12));
            }
            year++;
        }
        return currentAmount;
    }
    
    public double adjustBalance(double current, double adjustment){
        return current + adjustment;
    }
    
    public double adjustBalance(double current, double adjustment, boolean isDeduction){
        if(isDeduction){
            return current - adjustment;
        }
        else{
            return current + adjustment;
        }
    }
}
