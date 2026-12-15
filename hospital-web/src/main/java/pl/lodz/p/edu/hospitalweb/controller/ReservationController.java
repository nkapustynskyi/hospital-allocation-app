package pl.lodz.p.edu.hospitalweb.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.lodz.p.edu.hospitalweb.client.HospitalApiClient;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import pl.lodz.p.edu.hospitalweb.form.ReservationForm;

import java.util.UUID;
import java.util.List;

@Controller
@RequestMapping("/reservations")
public class ReservationController {
    private final HospitalApiClient hospitalApiClient;

    public ReservationController(HospitalApiClient hospitalApiClient){
        this.hospitalApiClient = hospitalApiClient;
    }

    @GetMapping
    public String showReservations(@RequestParam(defaultValue = "") String login, Model model) {
        model.addAttribute("login", login);
        try {
            model.addAttribute("reservations", hospitalApiClient.getReservations(login));
        } catch (RestClientException exception) {
            model.addAttribute("loadError", true);
        }
        return "reservations";
    }

    @GetMapping("/results")
    public String filterReservations(@RequestParam(defaultValue = "") String login, Model model) {
        try {
            model.addAttribute("reservations", hospitalApiClient.getReservations(login));
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, null, exception);
        }
        return "reservations :: results";
    }

        @PostMapping("/{id}/end")
    public String endReservation(@PathVariable UUID id, RedirectAttributes redirectAttributes){
        try {
            hospitalApiClient.endReservation(id);
            redirectAttributes.addFlashAttribute("successMessage", "reservation.ended");
        }catch(RestClientResponseException exception){
            redirectAttributes.addFlashAttribute("errorMessage", getErrorMessage(exception));
        }catch(RestClientException exception){
            redirectAttributes.addFlashAttribute("errorMessage", "reservation.operation.connection");
        }

        return "redirect:/reservations";
    }


    @PostMapping("/{id}/delete")
    public String deleteReservation(@PathVariable UUID id, RedirectAttributes redirectAttributes){

        try{
            hospitalApiClient.deleteReservation(id);

            redirectAttributes.addFlashAttribute("successMessage", "reservation.deleted");
        }catch (RestClientResponseException exception){
            redirectAttributes.addFlashAttribute("errorMessage", getErrorMessage(exception));
        }catch (RestClientException exception){
            redirectAttributes.addFlashAttribute("errorMessage", "reservation.operation.connection");
        }

        return "redirect:/reservations";

    }

    @GetMapping("/new")
    public String showReservationForm(Model model){
        model.addAttribute("reservationForm", new ReservationForm());
        loadReservationOptions(model);

        return "reservation-form";
    }

    @PostMapping("/new")
    public String createReservation(@Valid @ModelAttribute("reservationForm") ReservationForm form, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes){
        if(bindingResult.hasErrors()){
            loadReservationOptions(model);
            return "reservation-form";
        }

        try{
            hospitalApiClient.createReservation(form);
        }catch(RestClientResponseException exception){
            bindingResult.reject(getErrorMessage(exception));

            loadReservationOptions(model);
            return "reservation-form";
        }catch (RestClientException exception){
            bindingResult.reject("reservation.connection");
            loadReservationOptions(model);
            return "reservation-form";
        }

        redirectAttributes.addFlashAttribute("successMessage", "reservation.created");

        return "redirect:/reservations";
    }

    private void loadReservationOptions(Model model){
        try{
            model.addAttribute("patients", hospitalApiClient.getActivePatients());
            model.addAttribute("equipment", hospitalApiClient.getEquipment());
        }catch (RestClientException exception){
            model.addAttribute("patients", List.of());
            model.addAttribute("equipment", List.of());

            model.addAttribute("selectionError", true);
        }
    }

    private String getErrorMessage(RestClientResponseException exception) {
        return switch (exception.getStatusCode().value()) {
            case 404 -> "reservation.missing";
            case 409 -> "reservation.conflict";
            default -> "reservation.failed";
        };
    }
}