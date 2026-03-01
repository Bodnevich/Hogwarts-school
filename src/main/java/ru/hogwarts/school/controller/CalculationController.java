package ru.hogwarts.school.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.hogwarts.school.service.CalculationService;

@RestController
@RequestMapping("/calculate")
@Tag(name = "Calculation Controller", description = "Различные вычисления")
public class CalculationController {

    private final CalculationService calculationService;

    public CalculationController(CalculationService calculationService) {
        this.calculationService = calculationService;
    }

    @GetMapping("/sum-slow")
    @Operation(
            summary = "Медленное вычисление суммы",
            description = "Вычисляет сумму чисел от 1 до 1_000_000 последовательно"
    )
    public ResponseEntity<Integer> calculateSumSlow() {
        Integer result = calculationService.calculateSumSlow();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/sum-fast")
    @Operation(
            summary = "Быстрое вычисление суммы",
            description = "Вычисляет сумму чисел от 1 до 1_000_000 с использованием параллельных потоков"
    )
    public ResponseEntity<Integer> calculateSumFast() {
        Integer result = calculationService.calculateSumFast();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/sum-optimized")
    @Operation(
            summary = "Оптимизированное вычисление суммы",
            description = "Вычисляет сумму чисел от 1 до 1_000_000 по формуле арифметической прогрессии"
    )
    public ResponseEntity<Integer> calculateSumOptimized() {
        Integer result = calculationService.calculateSumOptimized();
        return ResponseEntity.ok(result);
    }
}