
package ma.inpt.mlmodelregistry.service;

import ma.inpt.mlmodelregistry.dto.*;
import ma.inpt.mlmodelregistry.model.MLModel;
import ma.inpt.mlmodelregistry.model.User;
import ma.inpt.mlmodelregistry.repository.ModelRepository;
import ma.inpt.mlmodelregistry.repository.UserRepository;
import ma.inpt.mlmodelregistry.repository.EvaluationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class ModelService {

    private final ModelRepository modelRepository;
    private final UserRepository userRepository;
    private final EvaluationRepository evaluationRepository;

    public ModelService(ModelRepository modelRepository,
                        UserRepository userRepository,
                        EvaluationRepository evaluationRepository) {
        this.modelRepository = modelRepository;
        this.userRepository = userRepository;
        this.evaluationRepository = evaluationRepository;
    }

    // Afficher tous les modèles avec pagination
    public ListResponse<ModelPreviewDTO> getAllModels(int page, int limit) {

        List<MLModel> models = modelRepository.findAll();

        models.sort(Comparator.comparing(
                MLModel::getPublishDate,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));

        return paginateModels(models, page, limit);
    }

    // Afficher les modèles d'un utilisateur
    public ListResponse<ModelPreviewDTO> getModelsByUser(
            String userId, int page, int limit) {

        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Utilisateur introuvable");
        }

        List<MLModel> models = modelRepository.findByOwnerId(userId);

        models.sort(Comparator.comparing(
                MLModel::getPublishDate,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));

        return paginateModels(models, page, limit);
    }

    // Afficher les modèles selon un tag
    public ListResponse<ModelPreviewDTO> getModelsByTag(
            String tag, int page, int limit) {

        List<MLModel> models = modelRepository.findByTagsContaining(tag);

        models.sort(Comparator.comparing(
                MLModel::getPublishDate,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));

        return paginateModels(models, page, limit);
    }

    // Récupérer tous les tags distincts
    public List<String> getAllTags() {

        return modelRepository.findAll()
                .stream()
                .filter(model -> model.getTags() != null)
                .flatMap(model -> model.getTags().stream())
                .distinct()
                .sorted()
                .toList();
    }

    // Consulter un modèle par son ID
    public ModelDTO getModelById(String id) {

        MLModel model = modelRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Modèle introuvable"));

        return toFullDTO(model);
    }

    // Créer un modèle
    public ModelDTO createModel(ModelCreateDTO dto) {

        User owner = userRepository.findById(dto.getOwner())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Propriétaire introuvable"));

        MLModel model = new MLModel();

        model.setName(dto.getName());
        model.setDescription(dto.getDescription());
        model.setFramework(dto.getFramework());
        model.setVersion(dto.getVersion());
        model.setArtifactUrl(dto.getArtifactUrl());
        model.setDownloads(0);
        model.setTags(dto.getTags() != null
                ? dto.getTags() : new ArrayList<>());
        model.setPublishDate(LocalDateTime.now());
        model.setOwner(owner);

        return toFullDTO(modelRepository.save(model));
    }

    // Modifier partiellement un modèle
    public ModelDTO updateModel(String id, ModelUpdateDTO dto) {

        MLModel model = modelRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Modèle introuvable"));

        if (dto.getName() != null) model.setName(dto.getName());
        if (dto.getDescription() != null) model.setDescription(dto.getDescription());
        if (dto.getFramework() != null) model.setFramework(dto.getFramework());
        if (dto.getVersion() != null) model.setVersion(dto.getVersion());
        if (dto.getArtifactUrl() != null) model.setArtifactUrl(dto.getArtifactUrl());
        if (dto.getTags() != null) model.setTags(dto.getTags());

        return toFullDTO(modelRepository.save(model));
    }

    // Supprimer un modèle et ses évaluations
    public void deleteModel(String id) {

        MLModel model = modelRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Modèle introuvable"));

        List<ma.inpt.mlmodelregistry.model.Evaluation> evaluations =
                evaluationRepository.findByModelId(id);

        evaluationRepository.deleteAll(evaluations);
        modelRepository.delete(model);
    }

    // Pagination des modèles
    private ListResponse<ModelPreviewDTO> paginateModels(
            List<MLModel> models, int page, int limit) {

        List<ModelPreviewDTO> data = models.stream()
                .skip((long) page * limit)
                .limit(limit)
                .map(this::toPreviewDTO)
                .toList();

        return new ListResponse<>(data, models.size(), page, limit);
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

    // Conversion MLModel vers ModelPreviewDTO
    private ModelPreviewDTO toPreviewDTO(MLModel model) {

        ModelPreviewDTO dto = new ModelPreviewDTO();

        dto.setId(model.getId());
        dto.setName(model.getName());

        String description = model.getDescription();

        if (description != null && description.length() > 50) {
            description = description.substring(0, 50);
        }

        dto.setDescription(description);
        dto.setFramework(model.getFramework());
        dto.setVersion(model.getVersion());
        dto.setDownloads(model.getDownloads());
        dto.setTags(model.getTags());
        dto.setPublishDate(model.getPublishDate());
        dto.setOwner(toUserPreviewDTO(model.getOwner()));

        return dto;
    }

    // Conversion MLModel vers ModelDTO complet
    private ModelDTO toFullDTO(MLModel model) {

        ModelDTO dto = new ModelDTO();

        dto.setId(model.getId());
        dto.setName(model.getName());
        dto.setDescription(model.getDescription());
        dto.setFramework(model.getFramework());
        dto.setVersion(model.getVersion());
        dto.setArtifactUrl(model.getArtifactUrl());
        dto.setDownloads(model.getDownloads());
        dto.setTags(model.getTags());
        dto.setPublishDate(model.getPublishDate());
        dto.setOwner(toUserPreviewDTO(model.getOwner()));

        return dto;
    }
}
