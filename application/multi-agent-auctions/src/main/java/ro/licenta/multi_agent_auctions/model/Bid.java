package ro.licenta.multi_agent_auctions.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Bids")

public class Bid {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal amount;

    @NotNull
    private LocalDateTime bidTime;

    @NotNull
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY) //ob Auction e incarcat doar la accesare
    @JoinColumn(name = "auction_id", nullable = false)
    private Auction auction;

    public Bid() {}
    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}
    public BigDecimal getAmount() {return amount;}
    public void setAmount(BigDecimal amount) {this.amount = amount;}
    public LocalDateTime getBidTime() {return bidTime;}
    public void setBidTime(LocalDateTime bidTime) {this.bidTime = bidTime;}
    public Long getUserId() {return userId;}
    public void setUserId(Long userId) {this.userId = userId;}
    public Auction getAuction() {return auction;}
    public void setAuction(Auction auction) {this.auction = auction;}


}
