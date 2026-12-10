package ro.licenta.multi_agent_auctions.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity //entitate ce urmeaza a fi salvata in BD
@Table (name = "auctions")

public class Auction {
    @Id //primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) //generare identificator

    private Long id;
    private String title;
    private String description;
    private BigDecimal startingPrice;
    private BigDecimal currentPrice;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status = "ACTIVE";

    public Auction() {}
    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}
    public String getTitle() {return title;}
    public void setTitle(String title) {this.title = title;}
    public String getDescription() {return description;}
    public void setDescription(String description) {this.description = description;}
    public BigDecimal getStartingPrice() {return startingPrice;}
    public  void setStartingPrice(BigDecimal startingPrice) {this.startingPrice = startingPrice;}
    public BigDecimal getCurrentPrice() {return currentPrice;}
    public void setCurrentPrice(BigDecimal currentPrice) {this.currentPrice = currentPrice;}
    public LocalDateTime getStartTime() {return startTime;}
    public void setStartTime(LocalDateTime startTime) {this.startTime = startTime;}
    public LocalDateTime getEndTime() {return endTime;}
    public void setEndTime(LocalDateTime endTime) {this.endTime = endTime;}
    public String getStatus() {return status;}
    public void setStatus(String status) {this.status = status;}

}
