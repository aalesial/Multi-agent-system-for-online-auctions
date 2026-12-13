package ro.licenta.multi_agent_auctions.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.licenta.multi_agent_auctions.model.Bid;
import java.util.List;

public interface BidRepository extends JpaRepository<Bid, Long> {
    List<Bid> findByAuctionId(Long auctionId);
    List<Bid> findByUserId(long userId);
}
