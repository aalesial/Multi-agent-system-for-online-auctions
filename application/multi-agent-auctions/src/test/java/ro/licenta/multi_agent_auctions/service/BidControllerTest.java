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
import ro.licenta.multi_agent_auctions.controller.BidController;
import ro.licenta.multi_agent_auctions.model.Bid;
import ro.licenta.multi_agent_auctions.service.BidService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BidControllerTest {

    @Mock
    private BidService bidService;

    @InjectMocks
    private BidController bidController;

    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    private Bid bid;

    @BeforeEach
    void setUp() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(bidController)
                .setValidator(validator)
                .build();

        bid = new Bid();
        bid.setId(1L);
        bid.setAmount(new BigDecimal("1200"));
        bid.setBidTime(LocalDateTime.now());
        bid.setUserId(10L);
    }

    @Test
    void placeBid_shouldReturnCreatedBid() throws Exception {

        when(bidService.placeBid(eq(1L), any(Bid.class)))
                .thenReturn(bid);

        mockMvc.perform(post("/bids/auctions/1")
                        .contentType("application/json")
                        .content("""
                                {
                                    "amount": 1200,
                                    "bidTime": "2026-12-21T15:30:00",
                                    "userId": 10
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(1200))
                .andExpect(jsonPath("$.userId").value(10));

        verify(bidService).placeBid(eq(1L), any(Bid.class));
    }

    @Test
    void getBidsByAuction_shouldReturnBidList() throws Exception {

        when(bidService.getBidsByAuction(1L))
                .thenReturn(List.of(bid));

        mockMvc.perform(get("/bids/auctions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].amount").value(1200))
                .andExpect(jsonPath("$[0].userId").value(10));

        verify(bidService).getBidsByAuction(1L);
    }

    @Test
    void getBidsByUser_shouldReturnBidList() throws Exception {

        when(bidService.getBidsByUser(10L))
                .thenReturn(List.of(bid));

        mockMvc.perform(get("/bids/user/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(10));

        verify(bidService).getBidsByUser(10L);
    }

    @Test
    void placeBid_shouldRejectInvalidAmount() throws Exception {

        mockMvc.perform(post("/bids/auctions/1")
                        .contentType("application/json")
                        .content("""
                                {
                                    "amount": 0,
                                    "bidTime": "2026-12-21T15:30:00",
                                    "userId": 10
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(bidService, never()).placeBid(anyLong(), any(Bid.class));
    }
}
