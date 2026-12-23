
package ma.inpt.mlmodelregistry.controller;

import ma.inpt.mlmodelregistry.dto.*;
import ma.inpt.mlmodelregistry.service.EvaluationService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/evaluations")
@Validated
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @GetMapping
    public ResponseEntity<ListResponse<EvaluationDTO>> getAllEvaluations(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int limit) {

        return ResponseEntity.ok(
                evaluationService.getAllEvaluations(page, limit));
    }

    @GetMapping("/model/{modelId}")
    public ResponseEntity<ListResponse<EvaluationDTO>> getEvaluationsByModel(
            @PathVariable String modelId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int limit) {

        return ResponseEntity.ok(
                evaluationService.getEvaluationsByModel(
                        modelId, page, limit));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ListResponse<EvaluationDTO>> getEvaluationsByUser(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int limit) {

        return ResponseEntity.ok(
                evaluationService.getEvaluationsByUser(
                        userId, page, limit));
    }

    @PostMapping
    public ResponseEntity<EvaluationDTO> createEvaluation(
            @Valid @RequestBody EvaluationCreateDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(evaluationService.createEvaluation(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvaluation(
            @PathVariable String id) {

        evaluationService.deleteEvaluation(id);

        return ResponseEntity.noContent().build();
    }
}
