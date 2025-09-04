package com.app.playerservicejava.service;

import com.app.playerservicejava.model.Player;
import com.app.playerservicejava.model.PlayerAge;
import com.app.playerservicejava.model.Players;
import com.app.playerservicejava.repository.PlayerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class PlayerService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PlayerService.class);

    @Autowired
    private PlayerRepository playerRepository;

    public Players getPlayers() {
        Players players = new Players();
        playerRepository.findAll()
                .forEach(players.getPlayers()::add);
        return players;
    }

    public Optional<Player> getPlayerById(String playerId) {
        Optional<Player> player = null;

        /* simulated network delay */
        try {
            player = playerRepository.findById(playerId);
            Thread.sleep((long)(Math.random() * 2000));
        } catch (Exception e) {
            LOGGER.error("message=Exception in getPlayerById; exception={}", e.toString());
            return Optional.empty();
        }
        return player;
    }


    public Page<Player> getAllPlayers(boolean isAdmin, Pageable pageable) {

        Page<Player> playersList = null;

        /* simulated network delay */
        try {
            if(isAdmin) {
                playersList = playerRepository.findAllLastNameFirstName(pageable);
            }
            else{
                playersList = playerRepository.findAllFirstName(pageable);
            }

            Thread.sleep((long)(Math.random() * 2000));
        } catch (Exception e) {
            LOGGER.error("message=Exception in getAllPlayers; exception={}", e.toString());
            return null;
        }
        return playersList;
    }

    public Optional<List<Player>> getAllPlayers(boolean isAdmin) {

        List<Player> playersList = null;

        /* simulated network delay */
        try {
            if(isAdmin) {
                playersList = playerRepository.findAllLastNameFirstName();
            }
            else{
                playersList = playerRepository.findAllFirstName();
            }

            Thread.sleep((long)(Math.random() * 2000));
        } catch (Exception e) {
            LOGGER.error("message=Exception in getAllPlayers; exception={}", e.toString());
            return null;
        }
        return Optional.of(playersList);
    }


    public Optional<List<PlayerAge>> getAllPlayersAge() {

        List<Player> playersList = null;

        List<PlayerAge> playerAges  = new ArrayList<>();

        /* simulated network delay */
        try {

                playersList = playerRepository.findAllAge();
                Thread.sleep((long)(Math.random() * 2000));
        } catch (Exception e) {
            LOGGER.error("message=Exception in getAllPlayers; exception={}", e.toString());
            return null;
        }

        for(Player p: playersList){
            int diff =0;
            int deathYear =0, birthYear =0;

          if( p.getDeathYear() != null) {
              deathYear = Integer.parseInt(p.getDeathYear().substring(0, 4));
          }
          else if(p.getDeathYear() == null){
              deathYear = new Date().getYear()+1900;
          }
          if( p.getBirthYear() != null) {
                 birthYear  = Integer.parseInt(p.getBirthYear().substring(0, 4));
          }

          diff = deathYear- birthYear;

            PlayerAge playerAge = new PlayerAge(p.getPlayerId(), diff);
            playerAges.add(playerAge);

        }


        return Optional.of(playerAges);
    }

}
