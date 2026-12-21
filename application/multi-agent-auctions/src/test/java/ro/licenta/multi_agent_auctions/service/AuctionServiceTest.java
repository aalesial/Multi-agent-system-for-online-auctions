
package ro.licenta.multi_agent_auctions.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ro.licenta.multi_agent_auctions.model.*;
import ro.licenta.multi_agent_auctions.repository.AuctionRepository;
import ro.licenta.multi_agent_auctions.exception.ResourceNotFoundException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuctionServiceTest {

    @Mock
    private AuctionRepository auctionRepository;

    @InjectMocks
    private AuctionService auctionService;

    private Auction auction;

    @BeforeEach
    void setUp() {
        auction = new Auction();

        auction.setId(1L);
        auction.setTitle("Telefon");
        auction.setDescription("Telefon de test");
        auction.setStartingPrice(new BigDecimal("1000"));
        auction.setCurrentPrice(new BigDecimal("1000"));
        auction.setStartTime(LocalDateTime.now().plusHours(1));
        auction.setEndTime(LocalDateTime.now().plusDays(2));
        auction.setStatus(AuctionStatus.PENDING);
    }

    @Test
    void createAuction_shouldSaveAuction() {

        when(auctionRepository.save(auction))
                .thenReturn(auction);

        Auction result = auctionService.createAuction(auction);

        assertEquals(new BigDecimal("1000"), result.getCurrentPrice());
        assertSame(auction, result);

        verify(auctionRepository).save(auction);
    }

    @Test
    void getAllAuctions_shouldReturnAllAuctions() {

        when(auctionRepository.findAll())
                .thenReturn(List.of(auction));

        List<Auction> result = auctionService.getAllAuctions();

        assertEquals(1, result.size());
        assertSame(auction, result.get(0));

        verify(auctionRepository).findAll();
    }

    @Test
    void getAuctionById_shouldReturnAuction() {

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        Auction result = auctionService.getAuctionById(1L);

        assertSame(auction, result);
        assertEquals(1L, result.getId());

        verify(auctionRepository).findById(1L);
    }

    @Test
    void getAuctionById_shouldThrowExceptionWhenAuctionDoesNotExist() {

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> auctionService.getAuctionById(1L));

        verify(auctionRepository).findById(1L);
    }

    @Test
    void updateAuction_shouldUpdateAuction() {

        Auction updatedAuction = new Auction();

        updatedAuction.setTitle("Laptop");
        updatedAuction.setDescription("Laptop de test");
        updatedAuction.setStartingPrice(new BigDecimal("2000"));
        updatedAuction.setCurrentPrice(new BigDecimal("2200"));
        updatedAuction.setStartTime(LocalDateTime.now().plusHours(2));
        updatedAuction.setEndTime(LocalDateTime.now().plusDays(3));
        updatedAuction.setStatus(AuctionStatus.ACTIVE);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        when(auctionRepository.save(auction))
                .thenReturn(auction);

        Auction result = auctionService.updateAuction(1L, updatedAuction);

        assertEquals("Laptop", result.getTitle());
        assertEquals("Laptop de test", result.getDescription());
        assertEquals(new BigDecimal("2000"), result.getStartingPrice());
        assertEquals(new BigDecimal("2200"), result.getCurrentPrice());
        assertEquals(AuctionStatus.ACTIVE, result.getStatus());

        verify(auctionRepository).findById(1L);
        verify(auctionRepository).save(auction);
    }

    @Test
    void updateAuction_shouldThrowExceptionWhenAuctionDoesNotExist() {

        Auction updatedAuction = new Auction();

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> auctionService.updateAuction(1L, updatedAuction));

        verify(auctionRepository, never()).save(any(Auction.class));
    }

    @Test
    void deleteAuction_shouldDeleteAuction() {

        doNothing().when(auctionRepository).deleteById(1L);

        auctionService.deleteAuction(1L);

        verify(auctionRepository).deleteById(1L);
    }
}
