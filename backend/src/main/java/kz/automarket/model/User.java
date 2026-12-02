package kz.automarket.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "users")
public class User {
    @Id private String id;
    private String name;
    @Indexed(unique = true) private String email;
    private String password;
    private List<String> preferredBrands = new ArrayList<>();
    private Instant createdAt = Instant.now();

    public User() {}
    public User(String name, String email, String password) {
        this.name=name; this.email=email; this.password=password;
    }
    public String getId(){return id;} public void setId(String id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
    public String getPassword(){return password;} public void setPassword(String password){this.password=password;}
    public List<String> getPreferredBrands(){return preferredBrands;} public void setPreferredBrands(List<String> v){this.preferredBrands=v;}
    public Instant getCreatedAt(){return createdAt;}
}
