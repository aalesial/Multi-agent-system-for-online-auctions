package ro.licenta.multi_agent_auctions.service;

import org.springframework.stereotype.Service;
import ro.licenta.multi_agent_auctions.model.*;
import ro.licenta.multi_agent_auctions.repository.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import ro.licenta.multi_agent_auctions.exception.BusinessException;
import ro.licenta.multi_agent_auctions.exception.ResourceNotFoundException;

@Service
public class BidService {
    private final BidRepository bidRepository;
    private final AuctionRepository auctionRepository;

    public BidService(BidRepository bidRepository, AuctionRepository auctionRepository) {
        this.bidRepository = bidRepository;
        this.auctionRepository = auctionRepository;
    }

    @Transactional
    public Bid placeBid(Long auctionId, Bid bid) {
        Auction auction = auctionRepository.findById(auctionId).orElseThrow(()-> new ResourceNotFoundException("Licitatia nu a fost gasita"));

        if(auction.getStatus() != AuctionStatus.ACTIVE)
            throw new BusinessException("Licitatia nu este activa");

        LocalDateTime now = LocalDateTime.now();
        if(now.isBefore(auction.getStartTime()))
            throw  new BusinessException("Licitatia nu a inceput");

        if(!now.isBefore(auction.getEndTime()))
            throw new BusinessException("Licitatia s-a incheiat");

        if(bid.getAmount() == null || auction.getCurrentPrice() == null)
            throw new BusinessException("Oferta si pretul curente trebuie sa fie definite");

        if(bid.getAmount().compareTo(auction.getCurrentPrice()) <= 0)
            throw new BusinessException("Oferta nu este mai mare decat pretul curent");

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
