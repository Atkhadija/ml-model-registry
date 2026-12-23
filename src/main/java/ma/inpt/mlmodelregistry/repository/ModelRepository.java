package ma.inpt.mlmodelregistry.repository;

import ma.inpt.mlmodelregistry.model.MLModel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ModelRepository
        extends JpaRepository<MLModel, String> {

    List<MLModel> findByOwnerId(String ownerId);

    List<MLModel> findByTagsContaining(String tag);
}