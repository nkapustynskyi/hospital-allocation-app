package pl.lodz.p.edu.hospitalweb.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PatientRegistrationForm {
    @NotBlank
    @Size(min = 3, max = 50)
    private String login;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;


    public String getLogin(){
        return login;
    }

    public void setLogin(String login){
        this.login = login;
    }

    public String getFirstName(){
        return firstName;
    }

    public void setFirstName(String firstName){
        this.firstName = firstName;
    }


    public String getLastName(){
        return lastName;
    }


    public void setLastName(String lastName){
        this.lastName = lastName;
    }

}
