package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutoringOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TutoringOfferRepository extends JpaRepository<TutoringOffer, Long> {

    @Query("select distinct o from TutoringOffer o join o.tags t where lower(t) = lower(:tag) order by o.id")
    List<TutoringOffer> findDistinctByTag(@Param("tag") String tag);

    // Spring Data reads this as: where owner.id = ownerId
    List<TutoringOffer> findByOwner_Id(Long ownerId);
}
