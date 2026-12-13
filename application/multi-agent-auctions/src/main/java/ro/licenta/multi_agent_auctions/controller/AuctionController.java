package ro.licenta.multi_agent_auctions.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import ro.licenta.multi_agent_auctions.model.Auction;
import ro.licenta.multi_agent_auctions.service.AuctionService;
import java.util.List;

@RestController
@RequestMapping("/auctions") //adresa de baza controller

public class AuctionController {
    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    //CREATE
    @PostMapping //cereri POST
    public Auction createAuction(@Valid @RequestBody Auction auction) {
        return auctionService.createAuction(auction);
    }

    //READ
    @GetMapping //cereri GET
    public List<Auction> getAllAuctions() {
        return auctionService.getAllAuctions();
    }

    //READ
    @GetMapping("/{id}")
    public Auction getAuctionById(@PathVariable Long id) {
        return auctionService.getAuctionById(id);
    }

    //READ
    @DeleteMapping("/{id}")
    public void deleteAuction(@PathVariable Long id) {
        auctionService.deleteAuction(id);
    }


    //UPDATE
    @PutMapping("/{id}")
    public  Auction updateAuction(@PathVariable Long id, @Valid @RequestBody Auction auction) {
        return auctionService.updateAuction(id, auction);
    }
}
