package kz.automarket.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Document(collection="interactions")
@CompoundIndexes({
 @CompoundIndex(name="user_car_type_idx", def="{'userId':1,'carId':1,'type':1}"),
 @CompoundIndex(name="car_user_type_idx", def="{'carId':1,'userId':1,'type':1}"),
 @CompoundIndex(name="user_created_idx", def="{'userId':1,'createdAt':-1}")
})
public class Interaction {
    @Id private String id;
    private String userId;
    private String carId;
    private InteractionType type;
    private Instant createdAt=Instant.now();
    public Interaction() {}
    public Interaction(String userId,String carId,InteractionType type){this.userId=userId;this.carId=carId;this.type=type;}
    public String getId(){return id;} public String getUserId(){return userId;}
    public String getCarId(){return carId;} public InteractionType getType(){return type;}
    public Instant getCreatedAt(){return createdAt;}
}
