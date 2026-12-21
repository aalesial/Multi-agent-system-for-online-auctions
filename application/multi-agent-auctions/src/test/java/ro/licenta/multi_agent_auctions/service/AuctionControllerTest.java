package ro.licenta.multi_agent_auctions.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import ro.licenta.multi_agent_auctions.controller.AuctionController;
import ro.licenta.multi_agent_auctions.model.*;
import ro.licenta.multi_agent_auctions.service.AuctionService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuctionControllerTest {

    @Mock
    private AuctionService auctionService;

    @InjectMocks
    private AuctionController auctionController;

    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    private Auction auction;

    @BeforeEach
    void setUp() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(auctionController)
                .setValidator(validator)
                .build();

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
    void createAuction_shouldReturnCreatedAuction() throws Exception {

        when(auctionService.createAuction(any(Auction.class)))
                .thenReturn(auction);

        mockMvc.perform(post("/auctions")
                        .contentType("application/json")
                        .content("""
                                {
                                    "title": "Telefon",
                                    "description": "Telefon de test",
                                    "startingPrice": 1000,
                                    "currentPrice": 1000,
                                    "startTime": "2027-01-10T10:00:00",
                                    "endTime": "2027-01-12T10:00:00",
                                    "status": "PENDING"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Telefon"));

        verify(auctionService).createAuction(any(Auction.class));
    }

    @Test
    void getAllAuctions_shouldReturnAuctionList() throws Exception {

        when(auctionService.getAllAuctions())
                .thenReturn(List.of(auction));

        mockMvc.perform(get("/auctions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Telefon"));

        verify(auctionService).getAllAuctions();
    }

    @Test
    void getAuctionById_shouldReturnAuction() throws Exception {

        when(auctionService.getAuctionById(1L))
                .thenReturn(auction);

        mockMvc.perform(get("/auctions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Telefon"));

        verify(auctionService).getAuctionById(1L);
    }

    @Test
    void updateAuction_shouldReturnUpdatedAuction() throws Exception {

        when(auctionService.updateAuction(eq(1L), any(Auction.class)))
                .thenReturn(auction);

        mockMvc.perform(put("/auctions/1")
                        .contentType("application/json")
                        .content("""
                                {
                                    "title": "Telefon",
                                    "description": "Telefon actualizat",
                                    "startingPrice": 1000,
                                    "currentPrice": 1200,
                                    "startTime": "2027-01-10T10:00:00",
                                    "endTime": "2027-01-12T10:00:00",
                                    "status": "ACTIVE"
                                }
                                """))
                .andExpect(status().isOk());

        verify(auctionService).updateAuction(eq(1L), any(Auction.class));
    }

    @Test
    void deleteAuction_shouldReturnOk() throws Exception {

        mockMvc.perform(delete("/auctions/1"))
                .andExpect(status().isOk());

        verify(auctionService).deleteAuction(1L);
    }

    @Test
    void createAuction_shouldRejectInvalidData() throws Exception {

        mockMvc.perform(post("/auctions")
                        .contentType("application/json")
                        .content("""
                                {
                                    "title": "",
                                    "description": "Telefon de test",
                                    "startingPrice": 1000,
                                    "currentPrice": 1000,
                                    "startTime": "2027-01-10T10:00:00",
                                    "endTime": "2027-01-12T10:00:00",
                                    "status": "PENDING"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(auctionService, never()).createAuction(any(Auction.class));
    }
}
