package ma.inpt.mlmodelregistry.repository;

import ma.inpt.mlmodelregistry.model.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EvaluationRepository
        extends JpaRepository<Evaluation, String> {

    List<Evaluation> findByModelId(String modelId);

    List<Evaluation> findByAuthorId(String authorId);
}