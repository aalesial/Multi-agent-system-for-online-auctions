package ro.licenta.multi_agent_auctions.service;

import org.springframework.stereotype.Service;
import ro.licenta.multi_agent_auctions.exception.ResourceNotFoundException;
import ro.licenta.multi_agent_auctions.model.Auction;
import ro.licenta.multi_agent_auctions.repository.AuctionRepository;
import java.util.List;

@Service //logica aplicatiei

public class AuctionService {
    private final AuctionRepository auctionRepository;

    public AuctionService(AuctionRepository auctionRepository) {
        this.auctionRepository = auctionRepository;
    }

    public Auction createAuction(Auction auction) {
        auction.setCurrentPrice(auction.getStartingPrice());
        return auctionRepository.save(auction);
    }

    public List<Auction> getAllAuctions() {
        return auctionRepository.findAll();
    }

    public Auction getAuctionById(Long id) {
        return  auctionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Licitatia nu a fost gasita"));
    }

    public void deleteAuction(Long id) {
        auctionRepository.deleteById(id);
    }

    public Auction updateAuction(Long id, Auction updatedAuction) {
        Auction auction = getAuctionById(id);

        auction.setTitle(updatedAuction.getTitle());
        auction.setDescription(updatedAuction.getDescription());
        auction.setStartingPrice(updatedAuction.getStartingPrice());
        auction.setCurrentPrice(updatedAuction.getCurrentPrice());
        auction.setStartTime(updatedAuction.getStartTime());
        auction.setEndTime(updatedAuction.getEndTime());
        auction.setStatus(updatedAuction.getStatus());

        return auctionRepository.save(auction);
    }
}
