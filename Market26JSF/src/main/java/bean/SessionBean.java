package bean;

import java.io.Serializable;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("userSession")
@SessionScoped
public class SessionBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private String email;
	private String name;

	public boolean isLoggedIn() {
		return email != null;
	}

	public void login(String email, String name) {
		this.email = email;
		this.name = name;
	}

	public String logout() {
		FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
		return "Hasiera?faces-redirect=true";
	}

	public String requireLogin() {
		return isLoggedIn() ? null : "Login?faces-redirect=true";
	}

	public String getEmail() {
		return email;
	}

	public String getName() {
		return name;
	}
}