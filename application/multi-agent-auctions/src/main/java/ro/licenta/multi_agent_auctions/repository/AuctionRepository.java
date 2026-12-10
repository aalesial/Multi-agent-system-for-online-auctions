package ro.licenta.multi_agent_auctions.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.licenta.multi_agent_auctions.model.Auction;

public interface AuctionRepository extends  JpaRepository<Auction, Long>
{

}
