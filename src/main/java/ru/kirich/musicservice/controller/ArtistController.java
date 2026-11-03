package ru.kirich.musicservice.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import ru.kirich.musicservice.model.ArtistSummary;
import ru.kirich.musicservice.service.ArtistService;

import java.util.stream.Collectors;

@Controller
@RequestMapping("/artists")
public class ArtistController {

    private final ArtistService artistService;

    public ArtistController(ArtistService artistService) {
        this.artistService = artistService;
    }

    @GetMapping
    public String allArtists(Model model) {
        model.addAttribute("artistInfos", artistService.allArtists());
        return "artist-all";
    }

    @GetMapping("/{artistNickname}")
    public String artistDetails(@PathVariable String artistNickname, Model model) {
        model.addAttribute("artistDetails", artistService.artistDetails(artistNickname));
        return "artist-details";
    }

//    private String formatArtist(ArtistSummary artist){
//        return artist.nickname() + " | " + artist.listenersQuantity() + " слушателей в месяц";
//    }

}
