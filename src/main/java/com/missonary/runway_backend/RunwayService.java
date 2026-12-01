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
    private static final int COL_EXCHANGE_RATE = 0;
    private static final int COL_VOLATILITY_BUFFER = 1;
    //2D array that has the currency rates and conversions
    //the first number is the exchange rate
    //the second number is the percent that is expected to be lost in fees and transfers
    //this allows for a more accurate calculation
    private final double[][] currencyData = {
        {1.0, 1.0},
        {129.50, 0.95},
        {0.92, 0.99},
        {34.50, 0.97}
    };
    
    public int calculateMonthsRemaining(Missionary missionary){
        int currencyId = missionary.getCurrencyIndex();

        // Prevents the app from crashing if an invalid currency ID is used.
        if (currencyId < 0 || currencyId >= currencyData.length) {
            System.err.println("Error: Invalid Currency ID " + currencyId);
            return -1; 
        }

        double usdBalance = missionary.getCurrentBalance();
        double monthlyCost = missionary.getMonthlyCostIndex();

        //making sure no dividing by zero
        if (monthlyCost <= 0) {
            return 999; 
        }

        // Retrieve data 
        double exchangeRate = currencyData[currencyId][COL_EXCHANGE_RATE];
        double safetyBuffer = currencyData[currencyId][COL_VOLATILITY_BUFFER];

        
        // the balance is in USD so multiply by the exchange rate to get the local currency amount
        double balanceInLocal = usdBalance * exchangeRate;
        
        // calcualte the amount that is including the saftey buffer
        double safeBalance = balanceInLocal * safetyBuffer;

        return (int) (safeBalance / monthlyCost);
    }
    
    //this calculates the impact inflation will have on a certain amount of money
    //this is used when generating financial reports for the missionaries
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
    
    //these are helper functions capeable of adjusting the balance in any way that is needed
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
