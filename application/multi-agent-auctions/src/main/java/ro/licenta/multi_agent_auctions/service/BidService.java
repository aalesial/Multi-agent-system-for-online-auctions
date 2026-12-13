package ro.licenta.multi_agent_auctions.service;

import org.springframework.stereotype.Service;
import ro.licenta.multi_agent_auctions.model.*;
import ro.licenta.multi_agent_auctions.repository.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BidService {
    private final BidRepository bidRepository;
    private final AuctionRepository auctionRepository;

    public BidService(BidRepository bidRepository, AuctionRepository auctionRepository) {
        this.bidRepository = bidRepository;
        this.auctionRepository = auctionRepository;
    }

    public Bid placeBid(Long auctionId, Bid bid) {
        Auction auction = auctionRepository.findById(auctionId).orElseThrow(()-> new RuntimeException("Licitatia nu a fost gasita"));

        if(auction.getStatus() != AuctionStatus.ACTIVE)
            throw new RuntimeException("Licitatia nu este activa");

        if(bid.getAmount() == null || auction.getCurrentPrice() == null)
            throw new RuntimeException("Oferta si pretul curente trebuie sa fie definite");

        if(bid.getAmount().compareTo(auction.getCurrentPrice()) <= 0)
            throw new RuntimeException("Oferta nu este mai mare decat pretul curent");

        bid.setBidTime(LocalDateTime.now());
        bid.setAuction(auction);
        auction.setCurrentPrice(bid.getAmount());
        auctionRepository.save(auction);

        return bidRepository.save(bid);
    }

    public List<Bid> getBidsByAuction(Long auctionId) {
        return bidRepository.findByAuctionId(auctionId);
    }

    public List<Bid> getBidsByUser(Long userId) {
        return bidRepository.findByUserId(userId);
    }
}
