package com.app.playerservicejava.repository;
import com.app.playerservicejava.model.Player;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlayerRepository extends JpaRepository<Player, String> {

    @Query("SELECT new Player(p.playerId, p.firstName, p.lastName) FROM Player p")
    Page<Player> findAllLastNameFirstName(Pageable pageable);

    @Query("SELECT new Player(p.playerId, p.firstName) FROM Player p")
    Page<Player> findAllFirstName(Pageable pageable);

    @Query("SELECT new Player(p.playerId, p.firstName, p.lastName) FROM Player p")
    List<Player> findAllLastNameFirstName();


    @Query("SELECT new Player(p.playerId, p.firstName) FROM Player p")
    List<Player> findAllFirstName();

    @Query("SELECT  p  FROM Player p")
    List<Player> findAllAge();

   // @Query("SELECT new Player(p.playerId, p.birthDay, p.deathDay)) FROM Player p where id = :id")
   // List<Player> findAllAgeById(@Param("id") int id);

}



