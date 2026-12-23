
package ma.inpt.mlmodelregistry.service;

import ma.inpt.mlmodelregistry.dto.*;
import ma.inpt.mlmodelregistry.model.Evaluation;
import ma.inpt.mlmodelregistry.model.User;
import ma.inpt.mlmodelregistry.model.MLModel;
import ma.inpt.mlmodelregistry.repository.EvaluationRepository;
import ma.inpt.mlmodelregistry.repository.UserRepository;
import ma.inpt.mlmodelregistry.repository.ModelRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final UserRepository userRepository;
    private final ModelRepository modelRepository;

    public EvaluationService(EvaluationRepository evaluationRepository,
                             UserRepository userRepository,
                             ModelRepository modelRepository) {
        this.evaluationRepository = evaluationRepository;
        this.userRepository = userRepository;
        this.modelRepository = modelRepository;
    }

    // Afficher toutes les évaluations avec pagination
    public ListResponse<EvaluationDTO> getAllEvaluations(int page, int limit) {

        List<Evaluation> evaluations = evaluationRepository.findAll();

        evaluations.sort(Comparator.comparing(
                Evaluation::getPublishDate,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));

        return paginateEvaluations(evaluations, page, limit);
    }

    // Afficher les évaluations d'un modèle
    public ListResponse<EvaluationDTO> getEvaluationsByModel(
            String modelId, int page, int limit) {

        if (!modelRepository.existsById(modelId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Modèle introuvable");
        }

        List<Evaluation> evaluations =
                evaluationRepository.findByModelId(modelId);

        evaluations.sort(Comparator.comparing(
                Evaluation::getPublishDate,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));

        return paginateEvaluations(evaluations, page, limit);
    }

    // Afficher les évaluations d'un utilisateur
    public ListResponse<EvaluationDTO> getEvaluationsByUser(
            String userId, int page, int limit) {

        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Utilisateur introuvable");
        }

        List<Evaluation> evaluations =
                evaluationRepository.findByAuthorId(userId);

        evaluations.sort(Comparator.comparing(
                Evaluation::getPublishDate,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));

        return paginateEvaluations(evaluations, page, limit);
    }

    // Créer une évaluation
    public EvaluationDTO createEvaluation(EvaluationCreateDTO dto) {

        User author = userRepository.findById(dto.getAuthor())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Auteur introuvable"));

        MLModel model = modelRepository.findById(dto.getModel())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Modèle introuvable"));

        // Vérifier les valeurs des métriques
        if ((dto.getMetric().equals("accuracy")
                || dto.getMetric().equals("f1")
                || dto.getMetric().equals("auc"))
                && dto.getValue() > 1) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La valeur de cette métrique doit être comprise entre 0 et 1");
        }

        Evaluation evaluation = new Evaluation();

        evaluation.setMetric(dto.getMetric());
        evaluation.setValue(dto.getValue());
        evaluation.setDatasetName(dto.getDatasetName());
        evaluation.setComment(dto.getComment());
        evaluation.setAuthor(author);
        evaluation.setModel(model);
        evaluation.setPublishDate(LocalDateTime.now());

        return toDTO(evaluationRepository.save(evaluation));
    }

    // Supprimer une évaluation
    public void deleteEvaluation(String id) {

        Evaluation evaluation = evaluationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Évaluation introuvable"));

        evaluationRepository.delete(evaluation);
    }

    // Pagination des évaluations
    private ListResponse<EvaluationDTO> paginateEvaluations(
            List<Evaluation> evaluations, int page, int limit) {

        List<EvaluationDTO> data = evaluations.stream()
                .skip((long) page * limit)
                .limit(limit)
                .map(this::toDTO)
                .toList();

        return new ListResponse<>(data, evaluations.size(), page, limit);
    }

    // Conversion User vers UserPreviewDTO
    private UserPreviewDTO toUserPreviewDTO(User user) {

        UserPreviewDTO dto = new UserPreviewDTO();

        dto.setId(user.getId());
        dto.setTitle(user.getTitle());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setPicture(user.getPicture());

        return dto;
    }

    // Conversion Evaluation vers EvaluationDTO
    private EvaluationDTO toDTO(Evaluation evaluation) {

        EvaluationDTO dto = new EvaluationDTO();

        dto.setId(evaluation.getId());
        dto.setMetric(evaluation.getMetric());
        dto.setValue(evaluation.getValue());
        dto.setDatasetName(evaluation.getDatasetName());
        dto.setComment(evaluation.getComment());
        dto.setAuthor(toUserPreviewDTO(evaluation.getAuthor()));
        dto.setModel(evaluation.getModel().getId());
        dto.setPublishDate(evaluation.getPublishDate());

        return dto;
    }
}
