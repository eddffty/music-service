package ru.kirich.musicservice.web;

import java.util.UUID;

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

    @GetMapping("/{id}")
    public String artistDetails(@PathVariable UUID id, Model model) {
        model.addAttribute("artistDetails", artistService.findArtist(id));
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

    @GetMapping("/{id}/edit")
    public String editArtistForm(@PathVariable UUID id, Model model) {
        Artist artist = artistService.findArtist(id);
        ArtistForm form = new ArtistForm();
        form.setNickname(artist.getNickname());
        form.setCountry(artist.getCountry());
        form.setListenersQuantity(artist.getListenersQuantity());
        form.setGenre(artist.getGenre());
        model.addAttribute("artistModel", form);
        prepareForm(model, true, id);
        return "artist-add";
    }

    @PostMapping("/{id}")
    public String updateArtist(@PathVariable UUID id,
                               @Valid @ModelAttribute("artistModel") ArtistForm form,
                               BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareForm(model, true, id);
            return "artist-add";
        }
        try {
            artistService.updateArtistById(id, form);
        } catch (ArtistAlreadyExistsException exception) {
            bindingResult.rejectValue("nickname", "duplicate", exception.getMessage());
            prepareForm(model, true, id);
            return "artist-add";
        } catch (DataIntegrityViolationException exception) {
            bindingResult.reject("integrity", "Изменения не сохранены. Проверьте значения полей");
            prepareForm(model, true, id);
            return "artist-add";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Артист успешно изменён");
        redirectAttributes.addAttribute("id", id);
        return "redirect:/artists/{id}";
    }

    @PostMapping("/{id}/delete")
    public String deleteArtist(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        artistService.deleteArtist(id);
        redirectAttributes.addFlashAttribute("successMessage", "Артист удалён");
        return "redirect:/artists";
    }

    private void prepareForm(Model model, boolean editing, UUID artistId) {
        model.addAttribute("editing", editing);
        model.addAttribute("artistId", artistId);
        model.addAttribute("genreTypes", GenreType.values());
        model.addAttribute("formHeading", editing ? "Изменение артиста" : "Новый артист");
        model.addAttribute("submitLabel", editing ? "Сохранить изменения" : "Создать артиста");
    }
}
