package ru.kirich.musicservice.web;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.kirich.musicservice.models.dto.ArtistForm;
import ru.kirich.musicservice.models.entities.Artist;
import ru.kirich.musicservice.models.enums.GenreType;
import ru.kirich.musicservice.service.ArtistService;
import ru.kirich.musicservice.service.exceptions.ArtistAlreadyExistsException;

@Controller
@RequestMapping("/artists")
public class ArtistController {
    private final ArtistService artistService;

    public ArtistController(ArtistService artistService) { this.artistService = artistService; }

    @ModelAttribute("artistModel")
    public ArtistForm artistForm() { return new ArtistForm(); }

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

    @GetMapping("/add")
    public String addArtistForm(Model model) {
        prepareForm(model, false, null);
        return "artist-add";
    }

    @PostMapping
    public String addArtist(@Valid @ModelAttribute("artistModel") ArtistForm form,
                            BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareForm(model, false, null);
            return "artist-add";
        }
        try {
            artistService.addArtist(form);
        } catch (ArtistAlreadyExistsException exception) {
            bindingResult.rejectValue("nickname", "duplicate", exception.getMessage());
            prepareForm(model, false, null);
            return "artist-add";
        } catch (DataIntegrityViolationException exception) {
            bindingResult.reject("integrity", "Данные не сохранены. Проверьте значения полей");
            prepareForm(model, false, null);
            return "artist-add";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Артист успешно добавлен");
        return "redirect:/artists";
    }

    @GetMapping("/{artistNickname}/edit")
    public String editArtistForm(@PathVariable String artistNickname, Model model) {
        Artist artist = artistService.artistDetails(artistNickname);
        ArtistForm form = new ArtistForm();
        form.setNickname(artist.getNickname());
        form.setCountry(artist.getCountry());
        form.setListenersQuantity(artist.getListenersQuantity());
        form.setGenre(artist.getGenre());
        model.addAttribute("artistModel", form);
        prepareForm(model, true, artistNickname);
        return "artist-add";
    }

    @PostMapping("/{artistNickname}")
    public String updateArtist(@PathVariable String artistNickname,
                               @Valid @ModelAttribute("artistModel") ArtistForm form,
                               BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareForm(model, true, artistNickname);
            return "artist-add";
        }
        try {
            artistService.updateArtist(artistNickname, form);
        } catch (ArtistAlreadyExistsException exception) {
            bindingResult.rejectValue("nickname", "duplicate", exception.getMessage());
            prepareForm(model, true, artistNickname);
            return "artist-add";
        } catch (DataIntegrityViolationException exception) {
            bindingResult.reject("integrity", "Изменения не сохранены. Проверьте значения полей");
            prepareForm(model, true, artistNickname);
            return "artist-add";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Артист успешно изменён");
        redirectAttributes.addAttribute("artistNickname", form.getNickname().trim());
        return "redirect:/artists/{artistNickname}";
    }

    @PostMapping("/{artistNickname}/delete")
    public String deleteArtist(@PathVariable String artistNickname, RedirectAttributes redirectAttributes) {
        artistService.removeArtist(artistNickname);
        redirectAttributes.addFlashAttribute("successMessage", "Артист удалён");
        return "redirect:/artists";
    }

    private void prepareForm(Model model, boolean editing, String originalNickname) {
        model.addAttribute("editing", editing);
        model.addAttribute("originalNickname", originalNickname);
        model.addAttribute("genreTypes", GenreType.values());
        model.addAttribute("formHeading", editing ? "Изменение артиста" : "Новый артист");
        model.addAttribute("submitLabel", editing ? "Сохранить изменения" : "Создать артиста");
    }
}
