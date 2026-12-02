package kz.automarket.repository;
import kz.automarket.model.Interaction;
import kz.automarket.model.InteractionType;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;
public interface InteractionRepository extends MongoRepository<Interaction,String> {
    List<Interaction> findByUserIdOrderByCreatedAtDesc(String userId);
    List<Interaction> findByUserIdAndType(String userId, InteractionType type);
    Optional<Interaction> findFirstByUserIdAndCarIdAndType(String userId,String carId,InteractionType type);
    List<Interaction> findByCarIdIn(List<String> carIds);
    List<Interaction> findByUserIdIn(List<String> userIds);
    List<Interaction> findByUserIdInAndCarIdNotIn(List<String> userIds, List<String> excludedCarIds);
    void deleteByUserIdAndCarIdAndType(String userId,String carId,InteractionType type);
}
