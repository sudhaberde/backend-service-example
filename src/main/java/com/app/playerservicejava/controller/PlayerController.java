package com.app.playerservicejava.controller;

import com.app.playerservicejava.model.Player;
import com.app.playerservicejava.model.PlayerAge;
import com.app.playerservicejava.model.Players;
import com.app.playerservicejava.service.PlayerService;
import jakarta.annotation.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

import static org.springframework.http.ResponseEntity.ok;

/**
 * Our service receives requests from a client that includes the query param `isAdmin=true` or `isAdmin=false`
 *
 * - As an Admin user, I should see the first and last names of all players.
 * - As a regular user, I should only see the first names of all players.
 *
 * Scope:
 *
 * - Plan and implement a new feature in your service
 *
 *
 * AI Story: As a User, I'd like to generate a player nickname based on a given country.
 *
 * Scope:
 * Leverage provided LLM to generate nickname
 * Leverage given model (tinyllama) to implement the functionality under CHAT mode by making use of SYSTEM & USER prompts
 * Create a new API to wrap this functionality
 * Create the output either in text/valid JSON as part of this API
 * Add 1 unit test : variate the prompt to test few scenarios
 * Dataset assumptio
 */
/*As a User, when I make a request to /v1/player or v1/players/{id}, I would like to see the players' ages in the response.
Scope:
Plan and implement given feature in your service.
Add test coverage*/

@RestController
@RequestMapping(value = "v1/players", produces = { MediaType.APPLICATION_JSON_VALUE })
public class PlayerController {
    @Resource
    private PlayerService playerService;

    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<Players> getPlayers() {
        Players players = playerService.getPlayers();
        return ok(players);
    }

    @GetMapping("/adminApi")
    public ResponseEntity<Page<Player>> getAllPlayersPaginated(@RequestParam(value = "isAdmin", required = false, defaultValue = "false") boolean isAdmin,
                                                @RequestParam(value = "pageNumber", required = false, defaultValue = "0") int pageNumber,
                                                @RequestParam(value = "pageSize", required = false, defaultValue = "10") int pageSize,
                                                @RequestParam(value = "sortBy", required = false, defaultValue = "firstName") String sortBy,
                                                @RequestParam(value = "sortDirection", required = false, defaultValue = "ASC") String sortDirection) {

        Sort sort = sortDirection.equalsIgnoreCase("DESC") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

        Page<Player> page = playerService.getAllPlayers(isAdmin, pageable);

        if (page != null && page.hasContent()) {
            return ResponseEntity.ok(page);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/admin")
    public ResponseEntity<List<Player>> getAllPlayers(@RequestParam(value = "isAdmin", required = false, defaultValue = "false") boolean isAdmin){

        Optional<List<Player>> players = playerService.getAllPlayers(isAdmin);

        if (players.isPresent() && !players.get().isEmpty()) {
            return ResponseEntity.ok(players.get());
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/age")
    public ResponseEntity<List<PlayerAge>> getAllPlayers(){

        Optional<List<PlayerAge>> players = playerService.getAllPlayersAge();

        if (players.isPresent() && !players.get().isEmpty()) {
            return ResponseEntity.ok(players.get());
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /*@GetMapping("/age/{id}")
    public ResponseEntity<List<PlayerAge>> getAllPlayers(){

        Optional<List<PlayerAge>> players = playerService.getAllPlayersAge();

        if (players.isPresent() && !players.get().isEmpty()) {
            return ResponseEntity.ok(players.get());
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }*/

    @GetMapping("/{id}")
    public ResponseEntity<Player> getPlayerById(@PathVariable("id") String id) {
        Optional<Player> player = playerService.getPlayerById(id);

        if (player.isPresent()) {
            return new ResponseEntity<>(player.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
