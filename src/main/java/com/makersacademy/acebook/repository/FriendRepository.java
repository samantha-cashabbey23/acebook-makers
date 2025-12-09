package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Friend;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface FriendRepository extends CrudRepository<Friend, Long> {
    Optional<Friend> findByUserA_IdAndUserB_Id(Long userAId, Long userBId);

    @Query("SELECT f FROM Friend f WHERE (f.userA.id = :userId OR f.userB.id = :userId) AND f.status = 1")
    List<Friend> findAllFriendsByUserId(Long userId);

    @Query("SELECT f FROM Friend f WHERE ((f.userA.id = :userId AND f.initiator.id != :userId) OR (f.userB.id = :userId AND f.initiator.id != :userId)) AND f.status = 0")
    List<Friend> findPendingReceivedRequests(Long userId);

    @Query("SELECT f FROM Friend f WHERE f.initiator.id = :userId AND f.status = 0")
    List<Friend> findPendingSentRequests(Long userId);
}
