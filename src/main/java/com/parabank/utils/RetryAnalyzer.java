package com.parabank.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log =
            LogManager.getLogger(RetryAnalyzer.class);
    private int retryCount = 0;
    private static final int MAX_RETRY = 2;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY) {
            retryCount++;
            log.warn("[RETRY] Retrying test '{}' - attempt {}/{}",
                    result.getName(), retryCount, MAX_RETRY);
            return true;
        }
        log.error("[RETRY] Max retries reached for: {}",
                result.getName());
        return false;
    }
}