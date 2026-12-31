package com.docIntell.backend.repository;

import com.docIntell.backend.entity.Conversations;
import com.docIntell.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversations,String> {

   List<Conversations> findByUserOrderByUpdatedAtDesc(User user);
   Optional<Conversations> findByIdAndUser(String id, User user);
   void deleteByIdAndUser(String id, User user);

}
