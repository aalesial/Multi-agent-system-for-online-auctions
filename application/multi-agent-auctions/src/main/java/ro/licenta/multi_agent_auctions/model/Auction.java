package ro.licenta.multi_agent_auctions.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.validation.constraints.*;


@Entity //entitate ce urmeaza a fi salvata in BD
@Table (name = "Auctions")

public class Auction {
    @Id //primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) //generare identificator

    private Long id;

    @NotBlank
    @Size(min = 3, max = 100)
    private String title;

    @NotBlank
    private String description;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal startingPrice;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal currentPrice;

    @NotNull
    private LocalDateTime startTime;

    @NotNull
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    private AuctionStatus status;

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
    public AuctionStatus getStatus() {return status;}
    public void setStatus(AuctionStatus status) {this.status = status;}

    @AssertTrue(message = "Data de sfarsit trebuie sa fie ulterioara datei de inceput")
    public boolean isEndTimeAfterStartTime() {
        if (startTime == null || endTime == null)
            return true;
        return endTime.isAfter(startTime);
    }

}
