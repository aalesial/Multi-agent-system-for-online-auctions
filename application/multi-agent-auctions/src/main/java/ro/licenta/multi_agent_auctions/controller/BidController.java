package ro.licenta.multi_agent_auctions.controller;

import org.springframework.web.bind.annotation.*;
import ro.licenta.multi_agent_auctions.model.*;
import ro.licenta.multi_agent_auctions.service.BidService;
import java.util.List;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/bids") //adresa de baza controller
public class BidController {
        private final BidService bidService;

        public BidController(BidService bidService) {
            this.bidService = bidService;
        }

        //CREATE
        @PostMapping("/auctions/{auctionId}")
        public Bid placeBid(@PathVariable Long auctionId, @Valid @RequestBody Bid bid) {
            return bidService.placeBid(auctionId, bid);
        }

        //READ
        @GetMapping("/auctions/{auctionId}")
        public List<Bid> getBidsByAuction(@PathVariable Long auctionId) {
            return bidService.getBidsByAuction(auctionId);
            }

        //READ
        @GetMapping("/user/{userId}")
        public List<Bid> getBidsByUser(@PathVariable Long userId) {
            return bidService.getBidsByUser(userId);
        }
    }

