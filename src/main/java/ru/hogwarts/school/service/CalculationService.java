package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.stream.Stream;

@Service
public class CalculationService {
    private static final Logger logger = LoggerFactory.getLogger(CalculationService.class);
    private static final int LIMIT = 1_000_000;

    public Integer calculateSumOptimized() {
        logger.info("Starting optimized calculation (math formula)...");
        long startTime = System.currentTimeMillis();

        long result = (long) LIMIT * (LIMIT + 1) / 2;

        long endTime = System.currentTimeMillis();
        logger.info("Optimized calculation completed in {} ms. Result: {}",
                (endTime - startTime), result);

        return (int) result;
    }

    public Integer calculateSumFast() {
        logger.info("Starting fast calculation (parallel)...");
        long startTime = System.currentTimeMillis();

        Integer result = Stream.iterate(1, a -> a + 1)
                .parallel()
                .limit(LIMIT)
                .reduce(0, Integer::sum);

        long endTime = System.currentTimeMillis();
        logger.info("Fast calculation completed in {} ms. Result: {}",
                (endTime - startTime), result);

        return result;
    }

    public Integer calculateSumSlow() {
        logger.info("Starting slow calculation...");
        long startTime = System.currentTimeMillis();

        Integer result = Stream.iterate(1, a -> a + 1)
                .limit(LIMIT)
                .reduce(0, Integer::sum);

        long endTime = System.currentTimeMillis();
        logger.info("Slow calculation completed in {} ms. Result: {}",
                (endTime - startTime), result);

        return result;
    }
}
