package com.app.playerservicejava.controller;

import com.app.playerservicejava.model.Player;
import com.app.playerservicejava.model.PlayerAge;
import com.app.playerservicejava.service.PlayerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PlayerController.class)
class PlayerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PlayerService playerService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllPlayersAdminWithPagination_Success() throws Exception {
        Player player1 = createTestPlayer("1", "sam", "intuit", "CA", "12-01-2007", "12-01-2008");
        Player player2 = createTestPlayer("2", "sam1", "intuit1", "CA", "12-01-2009", "12-01-2010");
        List<Player> players = Arrays.asList(player1, player2);
        when(playerService.getAllPlayers(eq(true), any(Pageable.class))).thenReturn( new PageImpl<>(players,PageRequest.of(0,10),2));
        
        mockMvc.perform(get("/v1/players/adminApi?isAdmin=true"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].playerId").value("1"))
                .andExpect(jsonPath("$.content[0].firstName").value("sam"))
                .andExpect(jsonPath("$.content[1].playerId").value("2"))
                .andExpect(jsonPath("$.content[1].firstName").value("sam1"));
    }

    @Test
    void getAllPlayersAge_Success() throws Exception {
        PlayerAge playerAge1 = new PlayerAge("1", 25);
        PlayerAge playerAge2 = new PlayerAge("2", 30);
        List<PlayerAge> playerAges = Arrays.asList(playerAge1, playerAge2);

        when(playerService.getAllPlayersAge()).thenReturn(Optional.of(playerAges));

        mockMvc.perform(get("/v1/players/age"))
                .andExpect(status().isOk());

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
}