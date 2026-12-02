package kz.automarket.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;
import java.util.List;

@Document(collection = "cars")
@CompoundIndex(name="catalog_filter_idx", def="{'condition':1,'brand':1,'price':1}")
public class Car {
    @Id private String id;
    private String brand;
    private String model;
    private int year;
    private int mileage;
    private String fuelType;
    private String transmission;
    private String bodyType;
    private CarCondition condition;
    private double price;
    private String currency = "KZT";
    private String description;
    private String location;
    private List<String> imageUrls;
    private Instant createdAt = Instant.now();

    public Car() {}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getBrand(){return brand;} public void setBrand(String v){brand=v;}
    public String getModel(){return model;} public void setModel(String v){model=v;}
    public int getYear(){return year;} public void setYear(int v){year=v;}
    public int getMileage(){return mileage;} public void setMileage(int v){mileage=v;}
    public String getFuelType(){return fuelType;} public void setFuelType(String v){fuelType=v;}
    public String getTransmission(){return transmission;} public void setTransmission(String v){transmission=v;}
    public String getBodyType(){return bodyType;} public void setBodyType(String v){bodyType=v;}
    public CarCondition getCondition(){return condition;} public void setCondition(CarCondition v){condition=v;}
    public double getPrice(){return price;} public void setPrice(double v){price=v;}
    public String getCurrency(){return currency;} public void setCurrency(String v){currency=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public List<String> getImageUrls(){return imageUrls;} public void setImageUrls(List<String> v){imageUrls=v;}
    public Instant getCreatedAt(){return createdAt;}
}
