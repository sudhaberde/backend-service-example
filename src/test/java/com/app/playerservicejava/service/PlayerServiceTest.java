package com.app.playerservicejava.service;

import com.app.playerservicejava.model.Player;
import com.app.playerservicejava.model.PlayerAge;
import com.app.playerservicejava.repository.PlayerRepository;
import org.assertj.core.api.Assert;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    @Mock
    private PlayerRepository playerRepository;

    @InjectMocks
    private PlayerService playerService;


    @Test
    void validRequestForAdminApiSuccessWithParamSetFalse(){

        Player player1 = createTestPlayer("1", "sam", null, "CA", "12-01-2007", "12-01-2008");
        Player player2 = createTestPlayer("1", "sam1", null, "CA", "12-01-2009", "12-01-2010");
        List<Player> list = new ArrayList<>();
        list.add(player1);
        list.add(player2);
        when(playerRepository.findAllFirstName()).thenReturn(Arrays.asList(player1, player2));
        Optional<List<Player>> players = playerService.getAllPlayers(false);
        assertNotNull(players);
        assertEquals(players.get().size(), 2);
        assertEquals(players.get().get(0).getFirstName(), "sam");
        assertNull(players.get().get(0).getLastName());
    }

    @Test
    void validRequestForAdminApiSuccessWithParamSetTrue(){

        Player player1 = createTestPlayer("1", "sam", "intuit", "CA", "12-01-2007", "12-01-2008");
        Player player2 = createTestPlayer("1", "sam1", "intuit1", "CA", "12-01-2009", "12-01-2010");
        List<Player> list = new ArrayList<>();
        list.add(player1);
        list.add(player2);
        when(playerRepository.findAllLastNameFirstName()).thenReturn(Arrays.asList(player1, player2));
        Optional<List<Player>> players = playerService.getAllPlayers(true);
        assertNotNull(players);
        assertEquals(players.get().size(), 2);
        assertEquals(players.get().get(0).getFirstName(), "sam");
        assertEquals(players.get().get(0).getLastName(), "intuit");
    }

    @Test
    void validRequestForAdminApiSuccessWithParamSetTrueExceptiionUsecase(){

        Player player1 = createTestPlayer("1", "sam", "intuit", "CA", "12-01-2007", "12-01-2008");
        Player player2 = createTestPlayer("1", "sam1", "intuit1", "CA", "12-01-2009", "12-01-2010");
        List<Player> list = new ArrayList<>();
        list.add(player1);
        list.add(player2);
        when(playerRepository.findAllLastNameFirstName()).thenThrow( new RuntimeException("Database connection error"));

        Optional<List<Player>> result = playerService.getAllPlayers(true);
        
        assertNull(result);
    }

    @Test
    void getAllPlayersAge_Success() {
        Player player1 = createTestPlayerWithAge("1", "John", "1980", "2020");
        Player player2 = createTestPlayerWithAge("2", "Jane", "1990", null);
        
        when(playerRepository.findAllAge()).thenReturn(Arrays.asList(player1, player2));
        
        Optional<List<PlayerAge>> result = playerService.getAllPlayersAge();
        
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(2, result.get().size());
        
        PlayerAge playerAge1 = result.get().get(0);
        assertEquals("1", playerAge1.getId());
        assertEquals(40, playerAge1.getAge());
        
        PlayerAge playerAge2 = result.get().get(1);
        assertEquals("2", playerAge2.getId());
        assertTrue(playerAge2.getAge() > 30);
    }

    @Test
    void getAllPlayersAge_NullBirthYear() {
        Player player = createTestPlayerWithAge("1", "John", null, "2020");
        
        when(playerRepository.findAllAge()).thenReturn(Arrays.asList(player));
        
        Optional<List<PlayerAge>> result = playerService.getAllPlayersAge();
        
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(1, result.get().size());
        assertEquals("1", result.get().get(0).getId());
    }

    @Test
    void getAllPlayersAge_EmptyList() {
        when(playerRepository.findAllAge()).thenReturn(new ArrayList<>());
        
        Optional<List<PlayerAge>> result = playerService.getAllPlayersAge();
        
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertTrue(result.get().isEmpty());
    }

    @Test
    void getAllPlayersAge_RepositoryException() {
        when(playerRepository.findAllAge()).thenThrow(new RuntimeException("Database error"));
        
        Optional<List<PlayerAge>> result = playerService.getAllPlayersAge();
        
        assertNull(result);
    }

    @Test
    void getAllPlayersAge_NullBirthAndDeathYear() {
        Player player = createTestPlayerWithAge("1", "John", null, null);
        
        when(playerRepository.findAllAge()).thenReturn(Arrays.asList(player));
        
        Optional<List<PlayerAge>> result = playerService.getAllPlayersAge();
        
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertEquals(1, result.get().size());
        assertEquals("1", result.get().get(0).getId());
        assertTrue(result.get().get(0).getAge() >= 0);
    }

    private Player createTestPlayer(String id, String firstName, String lastName, String birthState, String debut, String finalGame) {
        Player player = new Player();
        player.setPlayerId(id);
        player.setFirstName(firstName);
        player.setLastName(lastName);
        player.setBirthState(birthState);
        player.setDebut(debut);
        player.setFinalGame(finalGame);
        return player;
    }

    private Player createTestPlayerWithAge(String id, String firstName, String birthYear, String deathYear) {
        Player player = new Player();
        player.setPlayerId(id);
        player.setFirstName(firstName);
        player.setBirthYear(birthYear);
        player.setDeathYear(deathYear);
        return player;
    }
}