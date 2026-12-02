package kz.automarket.service;

import kz.automarket.dto.RecommendationItem;
import kz.automarket.model.*;
import kz.automarket.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {
 @Mock UserRepository users;
 @Mock InteractionRepository interactions;
 @Mock CarRepository cars;
 @InjectMocks RecommendationService service;

 @Test
 void recommendsCarsInteractedWithBySimilarUsersAndExcludesOwnItems() {
  User current = new User("Current User","current@example.test","hash");
  current.setId("user-a");
  when(users.findByEmail("current@example.test")).thenReturn(Optional.of(current));
  when(interactions.findByUserIdOrderByCreatedAtDesc("user-a"))
    .thenReturn(List.of(new Interaction("user-a","car-1",InteractionType.FAVORITE)));
  when(interactions.findByCarIdIn(List.of("car-1")))
    .thenReturn(List.of(new Interaction("user-a","car-1",InteractionType.FAVORITE),
                        new Interaction("user-b","car-1",InteractionType.VIEW)));
  when(interactions.findByUserIdIn(List.of("user-b")))
    .thenReturn(List.of(new Interaction("user-b","car-1",InteractionType.VIEW),
                        new Interaction("user-b","car-2",InteractionType.FAVORITE)));
  Car candidate = new Car(); candidate.setId("car-2"); candidate.setBrand("Toyota");
  when(cars.findAllById(List.of("car-2"))).thenReturn(List.of(candidate));

  List<RecommendationItem> result = service.recommend("current@example.test");

  assertEquals(1,result.size());
  assertEquals("car-2",result.get(0).car().getId());
  assertTrue(result.get(0).reason().contains("Collaborative filtering"));
  verify(cars,never()).findAll();
 }
}
