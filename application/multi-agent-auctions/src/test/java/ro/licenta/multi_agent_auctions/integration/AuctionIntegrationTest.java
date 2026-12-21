
package ro.licenta.multi_agent_auctions.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import ro.licenta.multi_agent_auctions.model.*;
import ro.licenta.multi_agent_auctions.repository.*;
import ro.licenta.multi_agent_auctions.service.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AuctionIntegrationTest {

    @Autowired
    private AuctionService auctionService;

    @Autowired
    private BidService bidService;

    @Autowired
    private AuctionRepository auctionRepository;

    @Autowired
    private BidRepository bidRepository;

    @Test
    void auctionFlow_shouldCreateAuctionAcceptBidAndUpdatePrice() {

        // 1. Cream o licitatie
        Auction auction = new Auction();

        auction.setTitle("Telefon Samsung");
        auction.setDescription("Telefon pentru test de integrare");
        auction.setStartingPrice(new BigDecimal("1000"));
        auction.setStartTime(LocalDateTime.now().minusHours(1));
        auction.setEndTime(LocalDateTime.now().plusHours(2));
        auction.setStatus(AuctionStatus.ACTIVE);

        Auction savedAuction = auctionService.createAuction(auction);

        assertNotNull(savedAuction.getId());
        assertEquals(new BigDecimal("1000"), savedAuction.getCurrentPrice());

        // 2. Verificam daca licitatia exista in baza de date
        Auction foundAuction = auctionRepository
                .findById(savedAuction.getId())
                .orElseThrow();

        assertEquals("Telefon Samsung", foundAuction.getTitle());

        // 3. Plasam o oferta
        Bid bid = new Bid();
        bid.setAmount(new BigDecimal("1200"));
        bid.setUserId(10L);

        Bid savedBid = bidService.placeBid(savedAuction.getId(), bid);

        // 4. Verificam oferta salvata
        assertNotNull(savedBid.getId());
        assertEquals(new BigDecimal("1200"), savedBid.getAmount());
        assertEquals(10L, savedBid.getUserId());
        assertNotNull(savedBid.getBidTime());

        // 5. Verificam actualizarea pretului licitatiei
        Auction updatedAuction = auctionRepository
                .findById(savedAuction.getId())
                .orElseThrow();

        assertEquals(new BigDecimal("1200"), updatedAuction.getCurrentPrice());

        // 6. Verificam daca oferta apare in lista ofertelor
        List<Bid> bids = bidRepository.findByAuctionId(savedAuction.getId());

        assertEquals(1, bids.size());
        assertEquals(new BigDecimal("1200"), bids.get(0).getAmount());
    }
}
