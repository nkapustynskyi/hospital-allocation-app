package pl.lodz.p.edu.hospitalweb.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.lodz.p.edu.hospitalweb.client.HospitalApiClient;
import pl.lodz.p.edu.hospitalweb.form.PatientRegistrationForm;

@Controller
public class RegistrationController {
    private final HospitalApiClient hospitalApiClient;

    public RegistrationController(HospitalApiClient hospitalApiClient){
        this.hospitalApiClient = hospitalApiClient;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model){
        model.addAttribute("patientForm", new PatientRegistrationForm());
        return "register";
    }


    @PostMapping("/register")
    public String registerPatient(@Valid @ModelAttribute("patientForm") PatientRegistrationForm form, BindingResult bindingResult, RedirectAttributes redirectAttributes){
        if(bindingResult.hasErrors()){
            return "register";
        }

        try{
            hospitalApiClient.registerPatient(form);
        }catch (RestClientResponseException exception){
            String code = exception.getStatusCode().value() == 409 ? "registration.conflict" : "registration.failed";
            bindingResult.reject(code);
            return "register";
        }catch (RestClientException exception) {
            
            bindingResult.reject("registration.connection");
            return "register";
        
        }

        redirectAttributes.addFlashAttribute("successMessage", "registration.success");

        return "redirect:/";

    }


}
