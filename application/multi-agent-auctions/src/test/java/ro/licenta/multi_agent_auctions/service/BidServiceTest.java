
package ro.licenta.multi_agent_auctions.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.licenta.multi_agent_auctions.model.*;
import ro.licenta.multi_agent_auctions.repository.*;
import ro.licenta.multi_agent_auctions.exception.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BidServiceTest {

    @Mock
    private BidRepository bidRepository;

    @Mock
    private AuctionRepository auctionRepository;

    @InjectMocks
    private BidService bidService;

    private Auction auction;

    @BeforeEach
    void setUp() {
        auction = new Auction();

        auction.setId(1L);
        auction.setTitle("Telefon");
        auction.setDescription("Telefon de test");
        auction.setStartingPrice(new BigDecimal("1000"));
        auction.setCurrentPrice(new BigDecimal("1000"));

        auction.setStartTime(LocalDateTime.now().minusHours(1));
        auction.setEndTime(LocalDateTime.now().plusHours(1));

        auction.setStatus(AuctionStatus.ACTIVE);
    }

    @Test
    void placeBid_shouldAcceptValidBid() {

        Bid bid = new Bid();
        bid.setAmount(new BigDecimal("1200"));
        bid.setUserId(10L);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        when(bidRepository.save(any(Bid.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Bid result = bidService.placeBid(1L, bid);

        assertEquals(new BigDecimal("1200"), result.getAmount());
        assertEquals(new BigDecimal("1200"), auction.getCurrentPrice());
        assertNotNull(result.getBidTime());
        assertSame(auction, result.getAuction());

        verify(auctionRepository).save(auction);
        verify(bidRepository).save(bid);
    }

    @Test
    void placeBid_shouldRejectBidWhenAuctionIsNotActive() {

        auction.setStatus(AuctionStatus.PENDING);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        Bid bid = new Bid();
        bid.setAmount(new BigDecimal("1200"));
        bid.setUserId(10L);

        assertThrows(BusinessException.class,
                () -> bidService.placeBid(1L, bid));

        verify(bidRepository, never()).save(any());
    }

    @Test
    void placeBid_shouldRejectBidLowerThanCurrentPrice() {

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        Bid bid = new Bid();
        bid.setAmount(new BigDecimal("900"));
        bid.setUserId(10L);

        assertThrows(BusinessException.class,
                () -> bidService.placeBid(1L, bid));

        verify(bidRepository, never()).save(any());
    }

    @Test
    void placeBid_shouldRejectBidEqualToCurrentPrice() {

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        Bid bid = new Bid();
        bid.setAmount(new BigDecimal("1000"));
        bid.setUserId(10L);

        assertThrows(BusinessException.class,
                () -> bidService.placeBid(1L, bid));

        verify(bidRepository, never()).save(any());
    }

    @Test
    void placeBid_shouldRejectBidBeforeAuctionStarts() {

        auction.setStartTime(LocalDateTime.now().plusHours(1));

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        Bid bid = new Bid();
        bid.setAmount(new BigDecimal("1200"));
        bid.setUserId(10L);

        assertThrows(BusinessException.class,
                () -> bidService.placeBid(1L, bid));

        verify(bidRepository, never()).save(any());
    }

    @Test
    void placeBid_shouldRejectBidAfterAuctionEnds() {

        auction.setEndTime(LocalDateTime.now().minusHours(1));

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        Bid bid = new Bid();
        bid.setAmount(new BigDecimal("1200"));
        bid.setUserId(10L);

        assertThrows(BusinessException.class,
                () -> bidService.placeBid(1L, bid));

        verify(bidRepository, never()).save(any());
    }

    @Test
    void placeBid_shouldThrowExceptionWhenAuctionDoesNotExist() {

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.empty());

        Bid bid = new Bid();
        bid.setAmount(new BigDecimal("1200"));
        bid.setUserId(10L);

        assertThrows(ResourceNotFoundException.class,
                () -> bidService.placeBid(1L, bid));

        verify(bidRepository, never()).save(any());
    }
}
